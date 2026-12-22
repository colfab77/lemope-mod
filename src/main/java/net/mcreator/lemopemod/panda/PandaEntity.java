package net.mcreator.lemopemod.panda;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.ZombifiedPiglinEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.monster.EndermanEntity;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureAttribute;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.outils.MeleeSur;

import javax.annotation.Nullable;

/**
 * Le peuple des pandas : soldats paisibles de la foret de bambou. Ils n'attaquent jamais un voyageur les premiers et
 * chassent les monstres de leur foret. Frapper l'un d'eux retourne tout le peuple autour contre l'agresseur.
 * Le coup part au bon moment de l'animation (voir {@link #coups}) ; modeles et animations : outils/pandas.
 */
public abstract class PandaEntity extends RatTribuEntity {
	/** Au-dela, c'est un boss : les pandas ne vont pas le chercher. */
	private static final float VIE_MAX_CHASSEE = 80;
	/** Hauteur du bassin (blocs) : elle pose le cavalier juste sur la selle du tigre. */
	private final double hanche;
	private long dernierCri = -1000;

	protected PandaEntity(EntityType<? extends MonsterEntity> type, World world, double hanche) {
		super(type, world);
		this.hanche = hanche;
		this.experienceValue = 8;
		this.stepHeight = 1.0F;
	}

	@Override
	protected int nbVariantes() {
		return 1;
	}

	@Override
	public String nomFamilier() {
		return "Ton panda";
	}

	@Override
	public double getYOffset() {
		return this.getRidingEntity() instanceof MontureTribu ? TigreBlanc.ASSISE - this.hanche : super.getYOffset();
	}

	// ------------------------------------------------------------------ camps
	static boolean duPeuple(@Nullable Entity e) {
		return e instanceof PandaEntity || e instanceof TigreBlanc;
	}

	/** Meme camp entre membres du peuple : deux sauvages, ou deux serviteurs du meme maitre. */
	static boolean allies(RatTribuEntity a, RatTribuEntity b) {
		if (a.sauvage() || b.sauvage())
			return a.sauvage() && b.sauvage();
		PlayerEntity m = a.getMaitre();
		return m != null && b.isOwner(m);
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (duPeuple(e))
			return allies(this, (RatTribuEntity) e);
		if (e instanceof RatTribuEntity && sauvage())
			return false;
		return super.memeCamp(e);
	}

	@Override
	protected boolean agressif() {
		return false;
	}

	/** On peut dormir pres d'eux, sauf s'ils sont en colere contre le dormeur. */
	@Override
	public boolean func_230292_f_(PlayerEntity joueur) {
		return this.getAttackTarget() == joueur;
	}

	/** Les monstres du jeu de base et les morts-vivants ; pas ceux qui explosent, se teleportent ou appellent une horde. */
	private boolean aChasser(LivingEntity e) {
		return sauvage() && e instanceof IMob && !(e instanceof RatTribuEntity) && !(e instanceof CreeperEntity) && !(e instanceof EndermanEntity)
				&& !(e instanceof ZombifiedPiglinEntity) && e.getMaxHealth() <= VIE_MAX_CHASSEE
				&& (e.getCreatureAttribute() == CreatureAttribute.UNDEAD || "minecraft".equals(EntityType.getKey(e.getType()).getNamespace()));
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, MobEntity.class, 10, true, false, this::aChasser));
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		appelerLePeuple(this, agresseur, 28);
	}

	static void appelerLePeuple(RatTribuEntity source, LivingEntity agresseur, double rayon) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		if (duPeuple(agresseur) && ((RatTribuEntity) agresseur).sauvage())
			return;
		for (RatTribuEntity r : source.world.getEntitiesWithinAABB(RatTribuEntity.class, source.getBoundingBox().grow(rayon, 10, rayon),
				r -> r != source && duPeuple(r) && peutAider(r, agresseur)))
			aider(r, agresseur);
	}

	protected void crier() {
		if (this.world.getGameTime() - this.dernierCri < 200)
			return;
		this.dernierCri = this.world.getGameTime();
		this.world.setEntityState(this, ANIM_CRI);
		this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.NEUTRAL, 0.8F, 1.3F);
	}

	// ------------------------------------------------------------------ corps a corps : les coups portent au bon moment du geste
	@Nullable
	private LivingEntity cibleCoup;
	private int ticCoup, prochainCoup;

	/** Instants (ticks) ou le geste touche. */
	protected int[] coups() {
		return new int[]{8};
	}

	/** Temps entre deux gestes (ticks) : au moins la duree de l'animation. */
	protected int cadence() {
		return 24;
	}

	/** Allonge (blocs), sans monture. */
	protected double allonge() {
		return 2.2;
	}

	private boolean aPortee(LivingEntity cible, double marge) {
		double p = allonge() + marge + (this.isPassenger() ? 1.8 : 0);
		return this.getDistanceSq(cible) <= p * p + cible.getWidth();
	}

	protected void debuterCoup(LivingEntity cible) {
		if (this.ticksExisted < this.prochainCoup)
			return;
		this.prochainCoup = this.ticksExisted + cadence();
		this.cibleCoup = cible;
		this.ticCoup = 0;
		this.swingArm(Hand.MAIN_HAND);
	}

	private void suivreCoup() {
		if (this.cibleCoup == null)
			return;
		int[] instants = coups();
		this.ticCoup++;
		for (int i = 0; i < instants.length; i++)
			if (instants[i] == this.ticCoup && this.cibleCoup.isAlive() && aPortee(this.cibleCoup, 1.0))
				porter(this.cibleCoup, i);
		if (this.ticCoup >= instants[instants.length - 1])
			this.cibleCoup = null;
	}

	/** Le coup numero « rang » du geste touche. */
	protected void porter(LivingEntity cible, int rang) {
		this.attackEntityAsMob(cible);
	}

	protected float degats() {
		return (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
	}

	protected void repousser(LivingEntity l, double loin, double haut) {
		Vector3d d = l.getPositionVec().subtract(this.getPositionVec());
		d = new Vector3d(d.x, 0, d.z).normalize();
		double k = 1 - l.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
		l.setMotion(d.x * loin * k, haut * k, d.z * loin * k);
		l.velocityChanged = true;
	}

	/** Un ennemi que ses coups larges peuvent toucher : sa cible, un monstre, ou celui qui le vise. */
	protected boolean ennemi(LivingEntity l) {
		return l != this && l.isAlive() && !memeCamp(l)
				&& (l == getAttackTarget() || aChasser(l) || l instanceof MobEntity && ((MobEntity) l).getAttackTarget() == this);
	}

	// ------------------------------------------------------------------ gestes a distance
	@Nullable
	private LivingEntity cibleGeste;
	private int delaiGeste;

	protected void preparer(LivingEntity cible, byte anim, int delai) {
		this.world.setEntityState(this, anim);
		this.cibleGeste = cible;
		this.delaiGeste = delai;
	}

	protected void lacher(LivingEntity cible) {
	}

	@Override
	protected int dureeSpeciale(byte id) {
		return id == ANIM_SORT ? 26 : id == ANIM_CRI ? 30 : id == ANIM_RECHARGE ? 24 : id == ANIM_BLOQUE ? 12 : super.dureeSpeciale(id);
	}

	/** En selle, c'est lui qui mene sa monture vers sa cible. */
	private void piloter() {
		LivingEntity c = this.getAttackTarget();
		if (c == null || !c.isAlive() || !(this.getRidingEntity() instanceof MontureTribu))
			return;
		MontureTribu b = (MontureTribu) this.getRidingEntity();
		if (b.getControllingPassenger() != this)
			return;
		b.getLookController().setLookPositionWithEntity(c, 30F, 30F);
		if (this.ticksExisted % 8 == 0)
			b.getNavigator().tryMoveToEntityLiving(c, 1.3);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive())
			return;
		suivreCoup();
		if (this.delaiGeste > 0 && --this.delaiGeste == 0) {
			LivingEntity c = this.cibleGeste;
			this.cibleGeste = null;
			if (c != null && c.isAlive() && c.getDistanceSq(this) < 32 * 32)
				lacher(c);
		}
		piloter();
	}

	protected static boolean apparitionVivante(SpawnReason r) {
		return r == SpawnReason.NATURAL || r == SpawnReason.STRUCTURE || r == SpawnReason.SPAWN_EGG || r == SpawnReason.COMMAND
				|| r == SpawnReason.MOB_SUMMONED || r == SpawnReason.CHUNK_GENERATION || r == SpawnReason.EVENT;
	}

	// ------------------------------------------------------------------ sons
	@Override
	protected SoundEvent getAmbientSound() {
		return enCombat() ? SoundEvents.ENTITY_PANDA_AGGRESSIVE_AMBIENT : SoundEvents.ENTITY_PANDA_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_PANDA_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PANDA_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.85F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.12F;
	}

	/** Corps a corps : il approche, puis lance le geste de son rang. */
	static class Frapper extends MeleeSur {
		private final PandaEntity p;

		Frapper(PandaEntity p, double vitesse) {
			super(p, vitesse, true);
			this.p = p;
		}

		@Override
		protected void checkAndPerformAttack(LivingEntity cible, double distance) {
			if (this.p.aPortee(cible, 0))
				this.p.debuterCoup(cible);
		}
	}

	// ================================================================== Sentinelle : longue lance, forte en formation
	public static class Sentinelle extends PandaEntity {
		public Sentinelle(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.58);
		}

		@Override
		protected String animAttaque() {
			return "attack_lance";
		}

		@Override
		protected int dureeAttaque() {
			return 16;
		}

		@Override
		protected double allonge() {
			return 3.2;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.15));
		}

		/** Cote a cote, les sentinelles se couvrent : elles encaissent bien moins. */
		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			if (!this.world.isRemote && source.getTrueSource() instanceof LivingEntity && !source.isMagicDamage() && !memeCamp(source.getTrueSource())
					&& !this.world.getEntitiesWithinAABB(Sentinelle.class, this.getBoundingBox().grow(5, 2, 5), s -> s != this && s.isAlive() && allies(this, s))
							.isEmpty()) {
				amount *= 0.6F;
				this.world.setEntityState(this, ANIM_BLOQUE);
				this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 0.7F, 1.3F);
			}
			return super.attackEntityFrom(source, amount);
		}
	}

	// ================================================================== Lutteur : droite, gauche, puis les deux poings au sol
	public static class Lutteur extends PandaEntity {
		public Lutteur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.62);
			this.experienceValue = 14;
		}

		@Override
		protected String animAttaque() {
			return "attack_poings";
		}

		@Override
		protected int dureeAttaque() {
			return 24;
		}

		@Override
		protected int[] coups() {
			return new int[]{5, 9, 16};
		}

		@Override
		protected int cadence() {
			return 34;
		}

		@Override
		protected double allonge() {
			return 2.5;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.2));
		}

		@Override
		protected void porter(LivingEntity cible, int rang) {
			DamageSource d = DamageSource.causeMobDamage(this);
			if (rang < 2) {
				cible.hurtResistantTime = 0;
				cible.attackEntityFrom(d, degats() * 0.4F);
				this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 1F, 0.8F);
				return;
			}
			// l'onde de jade : tous les ennemis autour de l'impact s'envolent
			for (LivingEntity l : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(3.2, 1, 3.2), this::ennemi)) {
				l.hurtResistantTime = 0;
				if (l.attackEntityFrom(d, degats() * (l == cible ? 1F : 0.6F)))
					repousser(l, 0.9, 0.5);
			}
			if (this.world instanceof ServerWorld) {
				ServerWorld sw = (ServerWorld) this.world;
				Vector3d v = Vector3d.fromPitchYaw(0, this.renderYawOffset).scale(1.6).add(this.getPositionVec());
				for (int i = 0; i < 20; i++) {
					double a = Math.PI * 2 * i / 20;
					sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, v.x, v.y + 0.15, v.z, 0, Math.cos(a), 0.05, Math.sin(a), 0.2);
				}
				sw.spawnParticle(ParticleTypes.POOF, v.x, v.y + 0.2, v.z, 10, 1.0, 0.1, 1.0, 0.03);
			}
			this.playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 1.2F, 0.6F);
		}

		@Override
		protected float getSoundPitch() {
			return super.getSoundPitch() * 0.75F;
		}
	}

	// ================================================================== Maitre du the : soigne les siens, ebouillante les monstres, offre le the
	public static class MaitreThe extends PandaEntity implements IRangedAttackMob {
		private static final String DERNIER_THE = "lemope_the_de_jade";
		private static final int ATTENTE_THE = 20 * 60 * 5;
		private boolean soinSeul;

		public MaitreThe(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.55);
			this.experienceValue = 14;
		}

		@Override
		protected int dureeAttaque() {
			return 16;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 0.95, 60, 13F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			if (cible.getDistanceSq(this) < 2.4 * 2.4) {
				debuterCoup(cible);
				return;
			}
			this.soinSeul = false;
			preparer(cible, ANIM_SORT, 12);
		}

		/** La vapeur de sa theiere brule et ralentit l'ennemi, et soigne les siens. */
		@Override
		protected void lacher(LivingEntity cible) {
			if (!(this.world instanceof ServerWorld))
				return;
			ServerWorld sw = (ServerWorld) this.world;
			this.playSound(SoundEvents.BLOCK_FIRE_EXTINGUISH, 0.7F, 1.4F);
			if (!this.soinSeul && this.canEntityBeSeen(cible)) {
				Vector3d a = this.getPositionVec().add(0, 1.9, 0), v = cible.getPositionVec().add(0, cible.getHeight() * 0.6, 0).subtract(a);
				for (double k = 0; k <= 1; k += 0.05)
					sw.spawnParticle(ParticleTypes.CLOUD, a.x + v.x * k, a.y + v.y * k + Math.sin(k * Math.PI) * 0.8, a.z + v.z * k, 1, 0.08, 0.08, 0.08, 0);
				if (cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 5.0F))
					cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 80, 1));
			}
			for (RatTribuEntity r : sw.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(12, 4, 12), this::aSoigner)) {
				r.heal(5.0F);
				sw.spawnParticle(ParticleTypes.HAPPY_VILLAGER, r.getPosX(), r.getPosYHeight(0.7), r.getPosZ(), 8, 0.5, 0.4, 0.5, 0);
			}
		}

		private boolean aSoigner(RatTribuEntity r) {
			return duPeuple(r) && r.isAlive() && allies(this, r) && r.getHealth() < r.getMaxHealth();
		}

		/** Au calme, il soigne les blesses autour de lui. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || !this.isAlive() || this.getAttackTarget() != null || this.ticksExisted % 100 != 0)
				return;
			if (!this.world.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(12, 4, 12), this::aSoigner).isEmpty()) {
				this.soinSeul = true;
				preparer(this, ANIM_SORT, 12);
			}
		}

		/** Clic droit a main vide : il offre un bol de the de jade (toutes les cinq minutes). */
		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			if (!sauvage() || !joueur.getHeldItem(main).isEmpty() || main != Hand.MAIN_HAND || !this.isAlive())
				return super.func_230254_b_(joueur, main);
			if (!this.world.isRemote)
				offrir(joueur);
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}

		private void offrir(PlayerEntity joueur) {
			CompoundNBT memoire = joueur.getPersistentData();
			long temps = this.world.getGameTime(), ecoule = temps - memoire.getLong(DERNIER_THE);
			String texte;
			if (this.getAttackTarget() != null)
				texte = TextFormatting.GOLD + "Le maître du thé se bat. " + TextFormatting.WHITE + "Reviens quand ce sera calme.";
			else if (memoire.contains(DERNIER_THE) && ecoule >= 0 && ecoule < ATTENTE_THE)
				texte = TextFormatting.GOLD + "Le thé infuse encore. " + TextFormatting.WHITE + "Reviens dans " + (1 + (ATTENTE_THE - ecoule) / 1200) + " min.";
			else {
				memoire.putLong(DERNIER_THE, temps);
				this.getLookController().setLookPositionWithEntity(joueur, 60F, 60F);
				this.world.setEntityState(this, ANIM_RECHARGE);
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.NEUTRAL, 1F, 0.9F);
				joueur.addPotionEffect(new EffectInstance(Effects.REGENERATION, 200, 1));
				joueur.addPotionEffect(new EffectInstance(Effects.ABSORPTION, 1200, 0));
				if (this.world instanceof ServerWorld)
					((ServerWorld) this.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, joueur.getPosX(), joueur.getPosYHeight(0.6), joueur.getPosZ(), 10, 0.4, 0.5, 0.4, 0);
				texte = TextFormatting.GREEN + "Le maître du thé t'offre un bol de thé de jade. " + TextFormatting.WHITE + "Tu te sens mieux !";
			}
			joueur.sendStatusMessage(new StringTextComponent(texte), true);
		}
	}

	// ================================================================== Eclaireuse : panda roux, grand arc de bambou
	public static class Eclaireuse extends PandaEntity implements IRangedAttackMob {
		public Eclaireuse(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.52);
		}

		@Override
		protected int[] coups() {
			return new int[]{7};
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.15, 36, 18F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			if (cible.getDistanceSq(this) < 2.2 * 2.2)
				debuterCoup(cible);
			else
				preparer(cible, ANIM_TIR_ARC, 14);
		}

		/** Un coup de pied qui repousse l'ennemi trop proche. */
		@Override
		protected void porter(LivingEntity cible, int rang) {
			super.porter(cible, rang);
			repousser(cible, 0.9, 0.3);
		}

		@Override
		protected void lacher(LivingEntity cible) {
			ArrowEntity a = new ArrowEntity(this.world, this);
			a.setDamage(2.2);
			a.pickupStatus = AbstractArrowEntity.PickupStatus.DISALLOWED;
			double dx = cible.getPosX() - this.getPosX();
			double dy = cible.getPosYHeight(0.4) - a.getPosY();
			double dz = cible.getPosZ() - this.getPosZ();
			double d = MathHelper.sqrt(dx * dx + dz * dz);
			a.shoot(dx, dy + d * 0.1, dz, 2.2F, 2.0F);
			this.world.addEntity(a);
			this.playSound(SoundEvents.ENTITY_ARROW_SHOOT, 1F, 1.1F);
		}

		@Override
		public boolean onLivingFall(float distance, float multiplier) {
			return super.onLivingFall(Math.max(0, distance - 5), multiplier);
		}

		@Override
		protected float getSoundPitch() {
			return super.getSoundPitch() * 1.6F;
		}
	}

	// ================================================================== General : grande fauche, cri de ralliement, toujours sur un tigre blanc
	public static class General extends PandaEntity {
		private int prochainOrdre;

		public General(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.61);
			this.experienceValue = 45;
		}

		@Override
		protected String animAttaque() {
			return "attack_fauchard";
		}

		@Override
		protected int dureeAttaque() {
			return 22;
		}

		@Override
		protected int[] coups() {
			return new int[]{11};
		}

		@Override
		protected int cadence() {
			return 30;
		}

		@Override
		protected double allonge() {
			return 3.4;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.15));
		}

		/** La lame balaie tout l'arc de cercle devant lui. */
		@Override
		protected void porter(LivingEntity cible, int rang) {
			double p = allonge() + 1 + (this.isPassenger() ? 1.8 : 0);
			Vector3d devant = cible.getPositionVec().subtract(this.getPositionVec());
			for (LivingEntity l : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(p, 2, p), this::ennemi)) {
				Vector3d v = l.getPositionVec().subtract(this.getPositionVec());
				if (l == cible || l.getDistanceSq(this) < p * p && v.x * devant.x + v.z * devant.z > 0) {
					if (l.attackEntityFrom(DamageSource.causeMobDamage(this), degats() * (l == cible ? 1F : 0.7F)))
						repousser(l, 0.7, 0.3);
				}
			}
			this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.2F, 0.7F);
			if (this.world instanceof ServerWorld) {
				Vector3d v = devant.normalize().scale(2.2);
				((ServerWorld) this.world).spawnParticle(ParticleTypes.SWEEP_ATTACK, this.getPosX() + v.x, cible.getPosYHeight(0.6), this.getPosZ() + v.z, 3, 0.8, 0.1, 0.8, 0);
			}
		}

		@Override
		protected void appelerLaTribu(LivingEntity agresseur) {
			appelerLePeuple(this, agresseur, 44);
		}

		/** En combat, son cri de ralliement exalte tout le peuple autour (force et vitesse). */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || !this.isAlive() || this.getAttackTarget() == null || this.ticksExisted < this.prochainOrdre)
				return;
			this.prochainOrdre = this.ticksExisted + 300;
			crier();
			for (RatTribuEntity r : this.world.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(20, 8, 20),
					r -> duPeuple(r) && allies(this, r))) {
				r.addPotionEffect(new EffectInstance(Effects.STRENGTH, 160, 0));
				r.addPotionEffect(new EffectInstance(Effects.SPEED, 160, 0));
			}
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if (apparitionVivante(reason) && !this.isPassenger())
				enSelle(world, difficulty);
			return r;
		}

		private void enSelle(IServerWorld world, DifficultyInstance difficulty) {
			// un general sur huit a merite un tigre aux ailes de feu
			TigreBlanc b = (this.rand.nextInt(8) == 0 ? PandasPeuple.tigreFeu : PandasPeuple.tigreBlanc).create(world.getWorld());
			if (b == null)
				return;
			b.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0F);
			b.onInitialSpawn(world, difficulty, SpawnReason.JOCKEY, null, null);
			b.poserSelle(true);
			world.addEntity(b);
			this.startRiding(b);
		}

		@Override
		protected float getSoundPitch() {
			return super.getSoundPitch() * 0.8F;
		}
	}
}
