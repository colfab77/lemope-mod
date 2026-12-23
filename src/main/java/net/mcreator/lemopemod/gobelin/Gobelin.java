package net.mcreator.lemopemod.gobelin;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.GameRules;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.outils.MeleeSur;
import net.mcreator.lemopemod.lezard.HommeLezard;
import net.mcreator.lemopemod.feuille.Champignon;

import javax.annotation.Nullable;

import java.util.List;
import java.util.EnumSet;

/**
 * Le clan de la Main Rouge : quatre castes de gobelins (laches et nombreux) et trois de hobgobelins (disciplines), plus leur roi
 * ({@link RoiGobelin}). Ils attaquent a vue. Trois teintes de peau par caste. Modeles : outils/gobelins/fabriquer.py.
 */
public abstract class Gobelin extends RatTribuEntity {
	public static final int NB_TEINTES = 3;

	protected Gobelin(EntityType<? extends MonsterEntity> type, World world, int experience) {
		super(type, world);
		this.experienceValue = experience;
		this.stepHeight = 1.0F;
	}

	@Override
	protected int nbVariantes() {
		return NB_TEINTES;
	}

	@Override
	public String nomFamilier() {
		return "Ton gobelin";
	}

	// ------------------------------------------------------------------ clan
	/** Part des coups des champignons qui blesse un gobelin : sans cela leur guerre viderait les camps avant l'arrivee du joueur. */
	private static final float GUERRE_DES_CLANS = 0.35F;

	/** La garnison d'un camp : elle garde son poste et ne part pas en guerre, et les champignons la laissent tranquille. */
	public boolean garnison() {
		return sauvage() && this.isNoDespawnRequired();
	}

	/** En guerre contre le clan des champignons, qui leur dispute la Foret des Spores. */
	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(3, new net.minecraft.entity.ai.goal.NearestAttackableTargetGoal<>(this, Champignon.class, 10, true, false,
				e -> sauvage() && !garnison()));
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		return e instanceof Gobelin;
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		appelerLeClan(agresseur, 24);
	}

	protected void appelerLeClan(LivingEntity agresseur, double rayon) {
		if (memeCamp(agresseur) || agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		for (Gobelin g : autour(rayon))
			if (peutAider(g, agresseur) && !(agresseur instanceof Champignon && g.garnison()))
				aider(g, agresseur);
	}

	/** Venu aider au loin, il se retourne contre celui qui le frappe de plus pres. */
	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (sauvage() && source.getTrueSource() instanceof Champignon && ((Champignon) source.getTrueSource()).sauvage())
			amount *= GUERRE_DES_CLANS;
		boolean ok = super.attackEntityFrom(source, amount);
		if (ok)
			HommeLezard.riposter(this, source);
		return ok;
	}

	/** Les autres membres du clan, vivants, dans ce rayon. */
	protected List<Gobelin> autour(double rayon) {
		return this.world.getEntitiesWithinAABB(Gobelin.class, this.getBoundingBox().grow(rayon, 8, rayon), g -> g != this && g.isAlive());
	}

	protected void crier(float hauteur) {
		this.world.setEntityState(this, ANIM_CRI);
		this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 1.2F, hauteur);
	}

	// ------------------------------------------------------------------ gestes : l'effet part au bon moment de l'animation
	@Nullable
	private LivingEntity cibleGeste;
	private int delaiGeste, finGeste;
	private byte geste;

	/** Lance un geste special : son effet part apres « delai » ticks, et il ne frappe pas avant la fin. */
	protected void preparer(LivingEntity cible, byte anim, int delai) {
		this.world.setEntityState(this, anim);
		programmer(cible, anim, delai, dureeSpeciale(anim));
	}

	private void programmer(LivingEntity cible, byte anim, int delai, int duree) {
		this.geste = anim;
		this.cibleGeste = cible;
		this.delaiGeste = delai;
		this.finGeste = this.ticksExisted + duree;
	}

	protected boolean enGeste() {
		return this.ticksExisted < this.finGeste;
	}

	/** L'effet d'un geste special (fleche, sort, seisme...). */
	protected void lacher(byte anim, LivingEntity cible) {
	}

	/** Ticks entre le debut de l'animation d'attaque et l'impact : une arme lourde se voit venir et s'esquive. */
	protected int delaiCoup() {
		return 6;
	}

	/** Pause entre deux coups (ticks). */
	protected int cadence() {
		return 22;
	}

	protected double allonge() {
		return 2.0;
	}

	boolean aPortee(LivingEntity cible, double marge) {
		double p = allonge() + marge + cible.getWidth() / 2;
		return this.getDistanceSq(cible.getPosX(), cible.getPosY(), cible.getPosZ()) <= p * p;
	}

	@Override
	protected int dureeSpeciale(byte id) {
		return id == ANIM_TIR_ARC || id == ANIM_SORT ? 24 : id == ANIM_CRI ? 28 : id == ANIM_BLOQUE ? 12 : super.dureeSpeciale(id);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive() || this.delaiGeste <= 0 || --this.delaiGeste > 0)
			return;
		LivingEntity c = this.cibleGeste;
		this.cibleGeste = null;
		if (c == null || !c.isAlive())
			return;
		if (this.geste != 0)
			lacher(this.geste, c);
		else if (aPortee(c, 0.9))
			this.attackEntityAsMob(c);
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
		if (reason == SpawnReason.STRUCTURE)
			this.enablePersistence(); // la garnison d'un camp ne disparait pas
		return r;
	}

	// ------------------------------------------------------------------ sons : ricanements aigus, ou grognements graves des hobgobelins
	protected boolean hobgobelin() {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return hobgobelin() ? SoundEvents.ENTITY_HOGLIN_AMBIENT : SoundEvents.ENTITY_WITCH_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return hobgobelin() ? SoundEvents.ENTITY_HOGLIN_HURT : SoundEvents.ENTITY_WITCH_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return hobgobelin() ? SoundEvents.ENTITY_HOGLIN_DEATH : SoundEvents.ENTITY_WITCH_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return (hobgobelin() ? 1.15F : 1.5F) + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.15F;
	}

	// ------------------------------------------------------------------ buts communs
	/** Corps a corps dont le coup porte au moment de l'impact, pas au debut du geste. */
	static class Frapper extends MeleeSur {
		private final Gobelin g;
		private int prochain;

		Frapper(Gobelin g, double vitesse) {
			super(g, vitesse, true);
			this.g = g;
		}

		@Override
		protected void checkAndPerformAttack(LivingEntity cible, double distance) {
			if (this.g.ticksExisted < this.prochain || this.g.enGeste() || !this.g.aPortee(cible, 0))
				return;
			this.prochain = this.g.ticksExisted + this.g.cadence();
			this.g.swingArm(Hand.MAIN_HAND);
			this.g.programmer(cible, (byte) 0, this.g.delaiCoup(), this.g.delaiCoup() + 1);
		}
	}

	// ================================================================== Larbin : lache tout seul, teigneux en bande, voleur
	/** Il n'ose attaquer un joueur qu'a trois ou plus, fuit quand il est blesse, et detale avec ce qu'il a vole (rendu a sa mort). */
	public static class Larbin extends Gobelin {
		private ItemStack butin = ItemStack.EMPTY;

		public Larbin(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 4);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(1, new Fuir());
			this.goalSelector.addGoal(2, new Frapper(this, 1.25));
		}

		public boolean aVole() {
			return !this.butin.isEmpty();
		}

		/** Celui qui lui fait peur en ce moment (null = il se sent brave). */
		@Nullable
		private LivingEntity peur() {
			if (aVole())
				return this.world.getClosestPlayer(this, 20);
			LivingEntity c = this.getAttackTarget();
			if (c == null || !c.isAlive() || this.getDistanceSq(c) > 14 * 14)
				return null;
			if (this.getHealth() < this.getMaxHealth() * 0.35F)
				return c;
			boolean faible = c.getHealth() < c.getMaxHealth() * 0.35F;
			return c instanceof PlayerEntity && !faible && autour(14).size() < 2 ? c : null;
		}

		class Fuir extends Goal {
			private LivingEntity danger;
			private int duree;

			Fuir() {
				this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
			}

			@Override
			public boolean shouldExecute() {
				if (ticksExisted % 5 != 0)
					return false;
				this.danger = peur();
				return this.danger != null && !accule(this.danger) && courir();
			}

			/** Le dos au mur, meme un lache mord. */
			private boolean accule(LivingEntity d) {
				return !aVole() && getDistanceSq(d) < 2.2 * 2.2 && getNavigator().noPath();
			}

			private boolean courir() {
				Vector3d v = RandomPositionGenerator.findRandomTargetBlockAwayFrom(Larbin.this, 16, 7, this.danger.getPositionVec());
				return v != null && getNavigator().tryMoveToXYZ(v.x, v.y, v.z, 1.45);
			}

			@Override
			public void startExecuting() {
				this.duree = 80;
			}

			@Override
			public boolean shouldContinueExecuting() {
				return --this.duree > 0 && this.danger.isAlive() && !getNavigator().noPath();
			}
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok && !aVole() && cible instanceof PlayerEntity && this.rand.nextInt(6) == 0)
				voler((PlayerEntity) cible);
			return ok;
		}

		/** Il prend un seul objet dans le sac, jamais dans la barre d'objets ni sur l'armure. */
		private void voler(PlayerEntity p) {
			if (p.isCreative() || !this.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING))
				return;
			for (int essai = 0; essai < 8; essai++) {
				ItemStack s = p.inventory.mainInventory.get(9 + this.rand.nextInt(27));
				if (s.isEmpty())
					continue;
				this.butin = s.split(1);
				this.enablePersistence();
				this.setAttackTarget(null);
				this.playSound(SoundEvents.ENTITY_ITEM_PICKUP, 1F, 0.8F);
				p.sendStatusMessage(new TranslationTextComponent("message.lemopemodv2.larbin_vol", this.butin.getDisplayName()), true);
				return;
			}
		}

		/** Rendu a sa mort, meme si le butin des monstres est coupe. */
		@Override
		public void onDeath(DamageSource cause) {
			if (!this.world.isRemote && aVole()) {
				this.entityDropItem(this.butin);
				this.butin = ItemStack.EMPTY;
			}
			super.onDeath(cause);
		}

		/** On ne perd pas un objet vole en passant le jeu en paisible. */
		@Override
		protected boolean isDespawnPeaceful() {
			return !aVole();
		}

		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			if (aVole())
				nbt.put("Butin", this.butin.write(new CompoundNBT()));
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			this.butin = nbt.contains("Butin") ? ItemStack.read(nbt.getCompound("Butin")) : ItemStack.EMPTY;
		}
	}

	// ================================================================== Rodeur : archer, il recule quand on approche
	public static class Rodeur extends Gobelin implements IRangedAttackMob {
		public Rodeur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 6);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(1, new Reculer());
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.1, 40, 18F));
		}

		class Reculer extends Goal {
			private int prochain;

			Reculer() {
				this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
			}

			@Override
			public boolean shouldExecute() {
				LivingEntity c = getAttackTarget();
				if (c == null || ticksExisted < this.prochain || getDistanceSq(c) > 5 * 5)
					return false;
				this.prochain = ticksExisted + 60;
				Vector3d v = RandomPositionGenerator.findRandomTargetBlockAwayFrom(Rodeur.this, 10, 5, c.getPositionVec());
				return v != null && getNavigator().tryMoveToXYZ(v.x, v.y, v.z, 1.4);
			}

			@Override
			public boolean shouldContinueExecuting() {
				return !getNavigator().noPath();
			}
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			preparer(cible, ANIM_TIR_ARC, 15);
		}

		@Override
		protected void lacher(byte anim, LivingEntity cible) {
			if (!this.canEntityBeSeen(cible))
				return;
			ArrowEntity a = new ArrowEntity(this.world, this);
			a.setDamage(1.8);
			a.pickupStatus = AbstractArrowEntity.PickupStatus.DISALLOWED;
			double dx = cible.getPosX() - this.getPosX(), dy = cible.getPosYHeight(0.4) - a.getPosY(), dz = cible.getPosZ() - this.getPosZ();
			a.shoot(dx, dy + MathHelper.sqrt(dx * dx + dz * dz) * 0.2, dz, 1.6F, 6.0F);
			this.world.addEntity(a);
			this.playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1F, 1.3F);
		}
	}

	// ================================================================== Egorgeur : bond, poison, coup dans le dos
	public static class Egorgeur extends Gobelin {
		public Egorgeur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 7);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.44F));
			this.goalSelector.addGoal(2, new Frapper(this, 1.35));
		}

		@Override
		protected int delaiCoup() {
			return 4;
		}

		@Override
		protected int cadence() {
			return 18;
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean dos = cible instanceof LivingEntity && estDansLeDos((LivingEntity) cible);
			boolean ok = super.attackEntityAsMob(cible);
			if (ok && cible instanceof LivingEntity) {
				((LivingEntity) cible).addPotionEffect(new EffectInstance(Effects.POISON, dos ? 100 : 60, dos ? 1 : 0));
				if (dos) {
					cible.hurtResistantTime = 0;
					cible.attackEntityFrom(DamageSource.causeMobDamage(this), 3.0F);
					this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, 1F, 0.9F);
				}
			}
			return ok;
		}
	}

	// ================================================================== Chamane : boule de feu follet qu'on peut esquiver, soins au clan
	public static class Chamane extends Gobelin implements IRangedAttackMob {
		private static final RedstoneParticleData VERT = new RedstoneParticleData(0.25F, 1.0F, 0.45F, 1.6F);
		@Nullable
		private Vector3d boule;
		private Vector3d elan = Vector3d.ZERO;
		private int vie;
		private int prochainSoin = 60;

		public Chamane(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 12);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 0.95, 60, 15F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			preparer(cible, ANIM_SORT, 14);
			this.playSound(SoundEvents.ENTITY_EVOKER_PREPARE_ATTACK, 0.8F, 1.6F);
		}

		@Override
		protected void lacher(byte anim, LivingEntity cible) {
			this.boule = this.getPositionVec().add(0, 1.6, 0);
			this.elan = cible.getPositionVec().add(0, cible.getHeight() * 0.55, 0).subtract(this.boule).normalize().scale(0.7);
			this.vie = 34;
			this.playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 1F, 0.8F);
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (!(this.world instanceof ServerWorld) || !this.isAlive())
				return;
			ServerWorld sw = (ServerWorld) this.world;
			if (this.boule != null)
				avancerBoule(sw);
			if (--this.prochainSoin <= 0) {
				this.prochainSoin = 80;
				soigner(sw);
			}
		}

		private void avancerBoule(ServerWorld sw) {
			for (int pas = 0; pas < 2 && this.boule != null; pas++) {
				this.boule = this.boule.add(this.elan.scale(0.5));
				Vector3d b = this.boule;
				sw.spawnParticle(VERT, b.x, b.y, b.z, 4, 0.12, 0.12, 0.12, 0);
				sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, b.x, b.y, b.z, 1, 0.05, 0.05, 0.05, 0.01);
				boolean mur = !sw.getBlockState(new net.minecraft.util.math.BlockPos(b)).getCollisionShape(sw, new net.minecraft.util.math.BlockPos(b)).isEmpty();
				List<LivingEntity> touches = sw.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(b, b).grow(0.45),
						e -> e.isAlive() && !memeCamp(e) && !e.isSpectator());
				if (mur || !touches.isEmpty())
					eclater(sw, b);
			}
			if (this.boule != null && --this.vie <= 0)
				this.boule = null;
		}

		private void eclater(ServerWorld sw, Vector3d b) {
			this.boule = null;
			sw.spawnParticle(VERT, b.x, b.y, b.z, 30, 0.6, 0.6, 0.6, 0);
			sw.playSound(null, b.x, b.y, b.z, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.HOSTILE, 0.8F, 1.4F);
			for (LivingEntity e : sw.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(b, b).grow(1.4), e -> e.isAlive() && !memeCamp(e)))
				if (e.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 6.0F))
					e.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 120, 0));
		}

		private void soigner(ServerWorld sw) {
			for (Gobelin g : autour(12))
				if (g.getHealth() < g.getMaxHealth() && !(g instanceof RoiGobelin)) {
					g.heal(4.0F);
					sw.spawnParticle(ParticleTypes.HAPPY_VILLAGER, g.getPosX(), g.getPosYHeight(0.7), g.getPosZ(), 6, 0.4, 0.4, 0.4, 0);
				}
		}
	}

	// ================================================================== Hobgobelin legionnaire : mur de boucliers
	public static class Soldat extends Gobelin {
		public Soldat(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 10);
		}

		@Override
		protected boolean hobgobelin() {
			return true;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.1));
		}

		@Override
		protected double allonge() {
			return 2.4;
		}

		/** Chance de parer un coup venu de face : la formation serree le rend plus solide. */
		private float parade() {
			int freres = 0;
			for (Gobelin g : autour(4))
				if (g instanceof Soldat)
					freres++;
			return Math.min(0.75F, 0.45F + freres * 0.15F);
		}

		/** Son grand bouclier arrete les coups et les fleches de face, sauf pendant qu'il frappe. De dos, rien ne le protege. */
		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			Vector3d d = source.getDamageLocation();
			if (!this.world.isRemote && this.isAlive() && d != null && !source.isUnblockable() && !source.isMagicDamage() && !memeCamp(source.getTrueSource())
					&& !enGeste() && this.hurtResistantTime <= 10 && this.rand.nextFloat() < parade()) {
				Vector3d v = new Vector3d(d.x - this.getPosX(), 0, d.z - this.getPosZ()).normalize();
				float r = this.renderYawOffset * ((float) Math.PI / 180F);
				if (-MathHelper.sin(r) * v.x + MathHelper.cos(r) * v.z > 0.3) {
					this.world.setEntityState(this, ANIM_BLOQUE);
					this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1F, 0.8F);
					amount *= 0.2F;
				}
			}
			return super.attackEntityFrom(source, amount);
		}
	}

	// ================================================================== Hobgobelin broyeur : marteau de siege
	public static class Broyeur extends Gobelin {
		public Broyeur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 20);
		}

		@Override
		protected boolean hobgobelin() {
			return true;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.1));
		}

		@Override
		protected int dureeAttaque() {
			return 22;
		}

		@Override
		protected int delaiCoup() {
			return 11;
		}

		@Override
		protected int cadence() {
			return 40;
		}

		@Override
		protected double allonge() {
			return 3.0;
		}

		/** Le marteau brise la garde du bouclier et renverse tous ceux qui sont pres du point d'impact. */
		@Override
		public boolean attackEntityAsMob(Entity cible) {
			if (cible instanceof PlayerEntity && ((PlayerEntity) cible).isActiveItemStackBlocking()) {
				PlayerEntity p = (PlayerEntity) cible;
				p.getCooldownTracker().setCooldown(Items.SHIELD, 100);
				p.resetActiveHand();
				this.world.setEntityState(p, (byte) 30);
			}
			boolean ok = super.attackEntityAsMob(cible);
			ebranler(this, cible.getPositionVec(), 2.8, ok ? 0.6 : 0.4);
			return ok;
		}

		@Override
		protected float getSoundPitch() {
			return super.getSoundPitch() * 0.7F;
		}
	}

	/** Onde de choc au sol : souleve et repousse tous ceux qui ne sont pas du clan. */
	static void ebranler(Gobelin g, Vector3d ou, double rayon, double force) {
		for (LivingEntity l : g.world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(ou, ou).grow(rayon, 1.5, rayon), l -> l.isAlive() && !g.memeCamp(l))) {
			if (l instanceof PlayerEntity && (((PlayerEntity) l).isCreative() || l.isSpectator()))
				continue;
			Vector3d d = new Vector3d(l.getPosX() - g.getPosX(), 0, l.getPosZ() - g.getPosZ()).normalize();
			l.setMotion(d.x * force, force * 0.7, d.z * force);
			l.velocityChanged = true;
		}
		if (g.world instanceof ServerWorld)
			((ServerWorld) g.world).spawnParticle(ParticleTypes.POOF, ou.x, ou.y + 0.2, ou.z, (int) (rayon * 8), rayon / 2, 0.1, rayon / 2, 0.05);
		g.playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 1.3F, 0.5F);
	}

	// ================================================================== Chef de guerre : son cri enrage le clan
	public static class Capitaine extends Gobelin {
		private int prochainOrdre;

		public Capitaine(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 30);
		}

		@Override
		protected boolean hobgobelin() {
			return true;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.2));
		}

		@Override
		protected int dureeAttaque() {
			return 18;
		}

		@Override
		protected int delaiCoup() {
			return 8;
		}

		@Override
		protected int cadence() {
			return 28;
		}

		@Override
		protected double allonge() {
			return 3.0;
		}

		@Override
		protected void appelerLaTribu(LivingEntity agresseur) {
			appelerLeClan(agresseur, 40);
		}

		/** Toutes les quinze secondes de combat : force et vitesse pour tout le clan, qui se jette sur sa cible. */
		@Override
		public void livingTick() {
			super.livingTick();
			LivingEntity c = this.getAttackTarget();
			if (this.world.isRemote || c == null || !this.isAlive() || this.ticksExisted < this.prochainOrdre || enGeste())
				return;
			this.prochainOrdre = this.ticksExisted + 300;
			crier(1.1F);
			appelerLeClan(c, 32);
			for (Gobelin g : autour(20)) {
				g.addPotionEffect(new EffectInstance(Effects.STRENGTH, 160, 0));
				g.addPotionEffect(new EffectInstance(Effects.SPEED, 160, 0));
			}
		}

		@Override
		protected float getSoundPitch() {
			return super.getSoundPitch() * 0.85F;
		}
	}
}
