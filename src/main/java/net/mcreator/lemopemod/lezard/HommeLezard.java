package net.mcreator.lemopemod.lezard;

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
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.grenouille.PeupleGrenouille;
import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.outils.MeleeSur;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Un membre du peuple des lezards : guerriers-pretres du marais. Ils defendent leur territoire : ils previennent d'abord
 * (cri de guerre), puis attaquent si on reste. Frapper l'un d'eux retourne tout le peuple autour contre l'agresseur.
 * Ils venerent l'Hydre du Marais, qui ne les attaque pas. Trois robes par rang.
 */
public abstract class HommeLezard extends RatTribuEntity {
	public static final int NB_ROBES = 3;
	private static final double TERRITOIRE = 9;
	/** Hauteur du bassin (blocs) : elle pose le cavalier juste sur l'assise de sa monture. */
	private final double hanche;
	/** Secondes passees par un voyageur sur leur territoire. */
	private int patience;
	private long dernierCri = -1000;

	protected HommeLezard(EntityType<? extends MonsterEntity> type, World world, double hanche) {
		super(type, world);
		this.hanche = hanche;
		this.experienceValue = 8;
		this.stepHeight = 1.0F;
	}

	@Override
	protected int nbVariantes() {
		return NB_ROBES;
	}

	@Override
	public String nomFamilier() {
		return "Ton homme-lézard";
	}

	@Override
	public double getYOffset() {
		return this.getRidingEntity() instanceof MontureTribu ? MontureLezard.ASSISE - this.hanche : super.getYOffset();
	}

	// ------------------------------------------------------------------ camps
	/** Un lezard ou sa monture. Les grenouilles partagent le meme code, mais forment un autre peuple. */
	public static boolean duPeuple(@Nullable Entity e) {
		return (e instanceof HommeLezard || e instanceof MontureLezard) && !(e instanceof PeupleGrenouille);
	}

	/** Lezards et grenouilles sont freres : entre sauvages, ils ne se battent pas (mais ils ne s'entraident pas non plus). */
	public static boolean duMarais(@Nullable Entity e) {
		return e instanceof HommeLezard || e instanceof MontureLezard;
	}

	/** Meme camp entre membres du peuple : deux sauvages, ou deux serviteurs du meme maitre. */
	public static boolean allies(RatTribuEntity a, RatTribuEntity b) {
		if (a.sauvage() || b.sauvage())
			return a.sauvage() && b.sauvage();
		PlayerEntity m = a.getMaitre();
		return m != null && b.isOwner(m);
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (sauvage() && e instanceof HydreMarais)
			return true;
		if (duMarais(e))
			return allies(this, (RatTribuEntity) e);
		if (e instanceof RatTribuEntity && sauvage())
			return false;
		return super.memeCamp(e);
	}

	/** Pas d'attaque a vue : voir {@link #surveiller}. */
	@Override
	protected boolean agressif() {
		return false;
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		appeler(agresseur, 32);
	}

	/** Fait venir les siens contre l'agresseur. */
	protected void appeler(LivingEntity agresseur, double rayon) {
		appelerLePeuple(this, agresseur, rayon);
	}

	static void appelerLePeuple(RatTribuEntity source, LivingEntity agresseur, double rayon) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		if (duPeuple(agresseur) && ((RatTribuEntity) agresseur).sauvage() || agresseur instanceof HydreMarais)
			return;
		for (RatTribuEntity r : source.world.getEntitiesWithinAABB(RatTribuEntity.class, source.getBoundingBox().grow(rayon, 10, rayon),
				r -> r != source && duPeuple(r) && peutAider(r, agresseur)))
			aider(r, agresseur);
	}

	/** Frappe de pres alors qu'il visait un ennemi plus lointain (venu aider les siens) : il se retourne contre celui qui le frappe. */
	public static void riposter(RatTribuEntity r, DamageSource source) {
		Entity src = source.getTrueSource();
		if (r.world.isRemote || !r.isAlive() || !r.sauvage() || !(src instanceof LivingEntity) || !src.isAlive() || r.memeCamp(src))
			return;
		if (src instanceof PlayerEntity && (((PlayerEntity) src).isCreative() || src.isSpectator()))
			return;
		LivingEntity c = r.getAttackTarget();
		if (c != null && c != src && r.getDistanceSq(src) < r.getDistanceSq(c))
			r.setAttackTarget((LivingEntity) src);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		boolean ok = super.attackEntityFrom(source, amount);
		if (ok)
			riposter(this, source);
		return ok;
	}

	protected String nomPeuple() {
		return "des lézards";
	}

	/** Un voyageur sur le territoire : un cri pour prevenir, puis l'attaque s'il reste cinq secondes de plus. */
	private void surveiller() {
		PlayerEntity p = this.world.getClosestPlayer(this.getPosX(), this.getPosY(), this.getPosZ(), TERRITOIRE,
				e -> e instanceof PlayerEntity && !((PlayerEntity) e).isCreative() && !e.isSpectator());
		if (p == null || !this.canEntityBeSeen(p)) {
			this.patience = Math.max(0, this.patience - 1);
			return;
		}
		this.getLookController().setLookPositionWithEntity(p, 30F, 30F);
		if (++this.patience == 1) {
			crier();
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Le peuple " + nomPeuple() + " t'observe. " + TextFormatting.WHITE
					+ "Éloigne-toi de leur territoire !"), true);
		} else if (this.patience > 6) {
			this.patience = 0;
			this.setAttackTarget(p);
			appeler(p, 16);
		}
	}

	protected void crier() {
		if (this.world.getGameTime() - this.dernierCri < 200)
			return;
		this.dernierCri = this.world.getGameTime();
		this.world.setEntityState(this, ANIM_CRI);
		sonCri();
	}

	protected void sonCri() {
		this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 0.8F, 1.6F);
	}

	// ------------------------------------------------------------------ gestes puis effet (le coup part au bon moment de l'animation)
	@Nullable
	private LivingEntity cibleGeste;
	private int delaiGeste;

	protected void preparer(LivingEntity cible, byte anim, int delai) {
		this.world.setEntityState(this, anim);
		differer(cible, delai);
	}

	/** L'effet du geste (voir {@link #lacher}) part dans ce nombre de ticks. */
	protected void differer(LivingEntity cible, int delai) {
		this.cibleGeste = cible;
		this.delaiGeste = delai;
	}

	protected void lacher(LivingEntity cible) {
	}

	/** Distance a laquelle un tireur en selle arrete sa monture (0 = il fonce). */
	protected double distanceDeTir() {
		return 0;
	}

	@Override
	protected int dureeSpeciale(byte id) {
		return id == ANIM_TIR ? 22 : id == ANIM_CRI ? 30 : super.dureeSpeciale(id);
	}

	/** En selle, c'est lui qui mene sa monture vers sa cible. */
	protected void piloter() {
		LivingEntity c = this.getAttackTarget();
		if (c == null || !c.isAlive() || !(this.getRidingEntity() instanceof MontureTribu))
			return;
		MontureTribu b = (MontureTribu) this.getRidingEntity();
		if (b.getControllingPassenger() != this)
			return;
		b.getLookController().setLookPositionWithEntity(c, 30F, 30F);
		if (this.ticksExisted % 8 != 0)
			return;
		double garde = distanceDeTir();
		if (garde > 0 && b.getDistanceSq(c) < garde * garde && this.canEntityBeSeen(c))
			b.getNavigator().clearPath();
		else
			b.getNavigator().tryMoveToEntityLiving(c, 1.3);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive())
			return;
		if (this.delaiGeste > 0 && --this.delaiGeste == 0) {
			LivingEntity c = this.cibleGeste;
			this.cibleGeste = null;
			if (c != null && c.isAlive() && c.getDistanceSq(this) < 32 * 32)
				lacher(c);
		}
		piloter();
		if (sauvage() && this.getAttackTarget() == null && this.ticksExisted % 20 == this.getEntityId() % 20)
			surveiller();
	}

	/** Fait apparaitre une monture sellee sous lui. */
	protected void enSelle(IServerWorld world, DifficultyInstance difficulty, EntityType<? extends MontureLezard> type, boolean guerre) {
		MontureLezard b = type.create(world.getWorld());
		if (b == null)
			return;
		b.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0F);
		b.onInitialSpawn(world, difficulty, SpawnReason.JOCKEY, null, null);
		b.poserSelle(guerre);
		world.addEntity(b);
		this.startRiding(b);
	}

	protected static boolean apparitionVivante(SpawnReason r) {
		return r == SpawnReason.NATURAL || r == SpawnReason.STRUCTURE || r == SpawnReason.SPAWN_EGG || r == SpawnReason.COMMAND
				|| r == SpawnReason.MOB_SUMMONED || r == SpawnReason.CHUNK_GENERATION || r == SpawnReason.EVENT;
	}

	// ------------------------------------------------------------------ sons
	@Override
	protected SoundEvent getAmbientSound() {
		return this.rand.nextInt(3) == 0 ? SoundEvents.ENTITY_CAT_HISS : null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_RAVAGER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_RAVAGER_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 1.45F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.12F;
	}

	/** Corps a corps ; plus d'allonge en selle. */
	public static class Frapper extends MeleeSur {
		private final HommeLezard l;
		private final double portee;

		public Frapper(HommeLezard l, double vitesse, double portee) {
			super(l, vitesse, true);
			this.l = l;
			this.portee = portee;
		}

		@Override
		protected double getAttackReachSqr(LivingEntity cible) {
			double p = this.portee + (this.l.isPassenger() ? 1.8 : 0);
			return p * p + cible.getWidth();
		}
	}

	// ================================================================== Oeil-de-Liane : le cameleon a la sarbacane
	/** Il se fond dans le decor (seuls ses yeux luisent) et souffle des flechettes empoisonnees. Tirer ou etre blesse le trahit. */
	public static class Eclaireur extends HommeLezard implements IRangedAttackMob {
		private int visibleJusqua;

		public Eclaireur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.67);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.1, 34, 18F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			preparer(cible, ANIM_TIR, 11);
			seMontrer();
		}

		@Override
		protected void lacher(LivingEntity cible) {
			ArrowEntity a = new ArrowEntity(this.world, this);
			a.addEffect(new EffectInstance(Effects.POISON, 100, 0));
			a.addEffect(new EffectInstance(Effects.SLOWNESS, 60, 0));
			a.setDamage(1.2);
			a.pickupStatus = AbstractArrowEntity.PickupStatus.DISALLOWED;
			double dx = cible.getPosX() - this.getPosX();
			double dy = cible.getPosYHeight(0.4) - a.getPosY();
			double dz = cible.getPosZ() - this.getPosZ();
			double d = MathHelper.sqrt(dx * dx + dz * dz);
			a.shoot(dx, dy + d * 0.12, dz, 2.0F, 3.0F);
			this.world.addEntity(a);
			this.playSound(SoundEvents.ENTITY_PUFFER_FISH_BLOW_OUT, 1F, 1.5F);
		}

		private void seMontrer() {
			this.visibleJusqua = this.ticksExisted + 100;
			this.removePotionEffect(Effects.INVISIBILITY);
		}

		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			boolean ok = super.attackEntityFrom(source, amount);
			if (ok && !this.world.isRemote)
				seMontrer();
			return ok;
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || this.ticksExisted % 20 != 0 || this.ticksExisted < this.visibleJusqua || this.isPassenger())
				return;
			PlayerEntity p = this.world.getClosestPlayer(this, 28);
			if (p != null && p.getDistanceSq(this) > 5 * 5)
				this.addPotionEffect(new EffectInstance(Effects.INVISIBILITY, 50, 0, false, false));
		}
	}

	// ================================================================== Guerrier-Jaguar : bond, macuahuitl et bouclier de plumes
	public static class Jaguar extends HommeLezard {
		public Jaguar(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.77);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.42F) {
				@Override
				public boolean shouldExecute() {
					return !isPassenger() && super.shouldExecute();
				}
			});
			this.goalSelector.addGoal(2, new Frapper(this, 1.25, 2.3));
		}

		/** Un coup sur trois est pare par le bouclier. */
		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			if (!this.world.isRemote && source.getTrueSource() instanceof LivingEntity && !source.isMagicDamage() && this.rand.nextInt(3) == 0) {
				this.world.setEntityState(this, ANIM_BLOQUE);
				this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1F, 0.9F);
				amount *= 0.35F;
			}
			return super.attackEntityFrom(source, amount);
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if (apparitionVivante(reason) && !this.isPassenger() && this.rand.nextInt(4) == 0)
				enSelle(world, difficulty, LezardsPeuple.lezardDeGuerre, this.rand.nextInt(3) == 0);
			return r;
		}
	}

	// ================================================================== Guerrier-Aigle : longue lance, rapide, chute amortie par ses plumes
	public static class Aigle extends HommeLezard {
		public Aigle(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.76);
		}

		@Override
		protected String animAttaque() {
			return "attack_lance";
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.3, 3.3));
		}

		@Override
		public boolean onLivingFall(float distance, float multiplier) {
			return false;
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if (apparitionVivante(reason) && !this.isPassenger() && this.rand.nextInt(3) == 0)
				enSelle(world, difficulty, LezardsPeuple.lezardDeGuerre, false);
			return r;
		}
	}

	// ================================================================== Gardien du Temple : caiman colossal, massue-stele
	public static class Gardien extends HommeLezard {
		public Gardien(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.99);
			this.experienceValue = 18;
		}

		@Override
		protected String animAttaque() {
			return "attack_marteau";
		}

		@Override
		protected int dureeAttaque() {
			return 22;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.15, 3.0));
		}

		/** Sa massue ebranle le sol : la cible s'envole, ceux qui sont autour d'elle trebuchent. */
		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok && cible instanceof LivingEntity) {
				for (LivingEntity l : this.world.getEntitiesWithinAABB(LivingEntity.class, cible.getBoundingBox().grow(2.5, 1, 2.5), l -> l != this && !memeCamp(l))) {
					Vector3d d = l.getPositionVec().subtract(this.getPositionVec()).normalize();
					l.setMotion(d.x * 0.7, l == cible ? 0.55 : 0.3, d.z * 0.7);
					l.velocityChanged = true;
				}
				if (this.world instanceof ServerWorld)
					((ServerWorld) this.world).spawnParticle(ParticleTypes.POOF, cible.getPosX(), cible.getPosY() + 0.2, cible.getPosZ(), 14, 1.2, 0.1, 1.2, 0.05);
				this.playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 1.2F, 0.6F);
			}
			return ok;
		}

		@Override
		protected float getSoundPitch() {
			return super.getSoundPitch() * 0.65F;
		}
	}

	// ================================================================== Pretre du Soleil : rayon brulant et soins
	public static class Pretre extends HommeLezard implements IRangedAttackMob {
		public Pretre(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.77);
			this.experienceValue = 14;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 0.95, 55, 16F));
		}

		@Override
		protected double distanceDeTir() {
			return 11;
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			preparer(cible, ANIM_SORT, 14);
			this.playSound(SoundEvents.BLOCK_BEACON_ACTIVATE, 0.8F, 1.7F);
		}

		/** Le soleil de son baton lance un rayon ; sa lumiere soigne les siens. */
		@Override
		protected void lacher(LivingEntity cible) {
			if (!this.canEntityBeSeen(cible) || !(this.world instanceof ServerWorld))
				return;
			ServerWorld sw = (ServerWorld) this.world;
			Vector3d a = this.getPositionVec().add(0, 2.2, 0), v = cible.getPositionVec().add(0, cible.getHeight() * 0.6, 0).subtract(a);
			for (double k = 0; k <= 1; k += 0.05)
				sw.spawnParticle(ParticleTypes.FLAME, a.x + v.x * k, a.y + v.y * k, a.z + v.z * k, 1, 0.04, 0.04, 0.04, 0);
			if (cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 5.0F))
				cible.setFire(4);
			this.playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 1F, 1.3F);
			for (RatTribuEntity r : sw.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(12, 4, 12),
					r -> r != this && duPeuple(r) && allies(this, r) && r.getHealth() < r.getMaxHealth())) {
				r.heal(4.0F);
				sw.spawnParticle(ParticleTypes.HAPPY_VILLAGER, r.getPosX(), r.getPosYHeight(0.7), r.getPosZ(), 6, 0.4, 0.4, 0.4, 0);
			}
		}
	}

	// ================================================================== Empereur-Serpent : chef, toujours sur un crapaud harnache
	public static class Empereur extends HommeLezard {
		private int prochainOrdre;

		public Empereur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.89);
			this.experienceValue = 45;
		}

		@Override
		protected String animAttaque() {
			return "attack_marteau";
		}

		@Override
		protected int dureeAttaque() {
			return 22;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.2, 2.8));
		}

		@Override
		protected void appelerLaTribu(LivingEntity agresseur) {
			appeler(agresseur, 44);
		}

		/** En combat, son cri exalte tout le peuple autour (force et vitesse). */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || this.getAttackTarget() == null || this.ticksExisted < this.prochainOrdre)
				return;
			this.prochainOrdre = this.ticksExisted + 300;
			crier();
			List<RatTribuEntity> siens = this.world.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(20, 8, 20),
					r -> duPeuple(r) && allies(this, r));
			for (RatTribuEntity r : siens) {
				r.addPotionEffect(new EffectInstance(Effects.STRENGTH, 160, 0));
				r.addPotionEffect(new EffectInstance(Effects.SPEED, 160, 0));
			}
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok && cible instanceof LivingEntity)
				((LivingEntity) cible).addPotionEffect(new EffectInstance(Effects.POISON, 80, 1)); // hache de jade envenimee
			return ok;
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if (apparitionVivante(reason) && !this.isPassenger())
				enSelle(world, difficulty, LezardsPeuple.crapaud, true);
			return r;
		}
	}
}
