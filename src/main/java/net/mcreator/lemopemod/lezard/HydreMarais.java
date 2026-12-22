package net.mcreator.lemopemod.lezard;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.BossInfo;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.AreaEffectCloudEntity;

import javax.annotation.Nullable;

import java.util.Random;
import java.util.EnumSet;

/**
 * L'Hydre du Marais, boss venere par le peuple des lezards (modele : outils/lezards/hydre.py).
 * <ul>
 * <li>Morsures : trois tetes frappent l'une apres l'autre ; souffle d'acide des cinq gueules (il laisse une flaque de poison) ;
 * coup de queue circulaire quand on la contourne ; cri a mi-vie.</li>
 * <li>Ses blessures se referment sans cesse : seul le feu l'en empeche, dix secondes apres chaque brulure.</li>
 * </ul>
 * L'entree en scene, la musique, la deuxieme phase et la mort sont dans LemopeBoss.
 */
public class HydreMarais extends MonsterEntity implements IAnimatable {
	public static final int NB_ROBES = 4;
	static final int RIEN = 0, MORSURE = 1, SOUFFLE = 2, QUEUE = 3, CRI = 4;
	private static final String[] ANIM = {"", "morsure", "souffle", "queue", "cri"};
	private static final int[] DUREE = {0, 30, 60, 32, 52};
	private static final int MORT = 90, BRULURE = 200;
	private static final DataParameter<Integer> ROBE = EntityDataManager.createKey(HydreMarais.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> ATTAQUE = EntityDataManager.createKey(HydreMarais.class, DataSerializers.VARINT);
	private static final RedstoneParticleData ACIDE = new RedstoneParticleData(0.6F, 1.0F, 0.2F, 2.2F);

	private final AnimationFactory factory = new AnimationFactory(this);
	private final ServerBossInfo barre = new net.mcreator.lemopemod.equilibre.BarreBoss(this, BossInfo.Color.GREEN, BossInfo.Overlay.NOTCHED_10);
	private int temps;
	private int repos = 20, reposSouffle = 100, reposQueue = 60;
	/** Ticks pendant lesquels ses blessures ne se referment pas. */
	private int brulee;
	private boolean aCrie;

	public HydreMarais(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 150;
		this.stepHeight = 2.1F;
		this.ignoreFrustumCheck = true;
	}

	/** Rare, a ciel ouvert, jamais deux dans la meme region. */
	public static boolean peutApparaitre(EntityType<HydreMarais> t, IServerWorld w, SpawnReason r, BlockPos p, Random rnd) {
		return rnd.nextInt(8) == 0 && w.getBlockState(p.down()).getMaterial().isSolid() && w.canSeeSky(p)
				&& w.getEntitiesWithinAABB(HydreMarais.class, new AxisAlignedBB(p).grow(128)).isEmpty();
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(ROBE, 0);
		this.dataManager.register(ATTAQUE, RIEN);
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	public int getRobe() {
		return MathHelper.clamp(this.dataManager.get(ROBE), 0, NB_ROBES - 1);
	}

	public int getAttaque() {
		return MathHelper.clamp(this.dataManager.get(ATTAQUE), 0, CRI);
	}

	/** La robe venin est la plus courante. */
	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		this.dataManager.set(ROBE, this.rand.nextInt(5) < 2 ? 0 : 1 + this.rand.nextInt(NB_ROBES - 1));
		return super.onInitialSpawn(world, difficulty, reason, data, tag);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Robe", getRobe());
		nbt.putBoolean("ACrie", this.aCrie);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.dataManager.set(ROBE, nbt.getInt("Robe"));
		this.aCrie = nbt.getBoolean("ACrie");
		if (this.hasCustomName())
			this.barre.setName(this.getDisplayName());
	}

	// ------------------------------------------------------------------ intelligence
	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new Combat());
		this.goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.7));
		this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 20F));
		this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, 10, true, false, null));
	}

	/** Ceux qu'elle epargne : les peuples sauvages du marais (lezards et grenouilles) et leurs montures. */
	private boolean epargne(LivingEntity c) {
		return c == this || !c.isAlive() || c instanceof HydreMarais || HommeLezard.duMarais(c) && ((net.mcreator.lemopemod.rat.RatTribuEntity) c).sauvage()
				|| c instanceof PlayerEntity && (((PlayerEntity) c).isCreative() || c.isSpectator());
	}

	/** Victimes d'une attaque de zone : la cible, les joueurs, et ceux qui l'attaquent. */
	private boolean vise(LivingEntity c) {
		return !epargne(c) && (c == this.getAttackTarget() || c instanceof PlayerEntity || c == this.getRevengeTarget()
				|| c instanceof net.minecraft.entity.MobEntity && ((net.minecraft.entity.MobEntity) c).getAttackTarget() == this);
	}

	/** Distance entre les deux bords. */
	private double ecart(LivingEntity c) {
		double dx = c.getPosX() - this.getPosX(), dz = c.getPosZ() - this.getPosZ();
		return Math.sqrt(dx * dx + dz * dz) - (this.getWidth() + c.getWidth()) / 2;
	}

	/** Cosinus de l'angle entre le regard de l'hydre et cette creature (1 = droit devant). */
	private double devant(LivingEntity c) {
		double dx = c.getPosX() - this.getPosX(), dz = c.getPosZ() - this.getPosZ();
		double n = Math.max(0.001, Math.sqrt(dx * dx + dz * dz));
		float r = this.renderYawOffset * ((float) Math.PI / 180F);
		return (-MathHelper.sin(r) * dx + MathHelper.cos(r) * dz) / n;
	}

	class Combat extends Goal {
		Combat() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			LivingEntity c = getAttackTarget();
			return c != null && c.isAlive() && canAttack(c);
		}

		@Override
		public void startExecuting() {
			setAggroed(true);
		}

		@Override
		public void resetTask() {
			setAggroed(false);
			getNavigator().clearPath();
			LivingEntity c = getAttackTarget();
			if (c != null && !canAttack(c))
				setAttackTarget(null);
		}

		@Override
		public void tick() {
			LivingEntity c = getAttackTarget();
			if (c == null)
				return;
			getLookController().setLookPositionWithEntity(c, 20F, 30F);
			if (getAttaque() != RIEN) {
				getNavigator().clearPath();
				return;
			}
			double d = ecart(c);
			if (repos <= 0) {
				boolean derriere = devant(c) < 0.2;
				if (reposQueue <= 0 && d < 6 && (derriere || rand.nextInt(40) == 0)) {
					lancer(QUEUE);
					return;
				}
				if (reposSouffle <= 0 && d < 15 && !derriere && canEntityBeSeen(c)) {
					lancer(SOUFFLE);
					return;
				}
				if (d < 4.2 && !derriere) {
					lancer(MORSURE);
					return;
				}
			}
			if (d < 1.5)
				getNavigator().clearPath();
			else if (ticksExisted % 10 == 0 || getNavigator().noPath())
				getNavigator().tryMoveToEntityLiving(c, d > 14 ? 1.5 : 1.15);
			if (d < 6)
				faceEntity(c, 6, 30);
		}
	}

	void lancer(int a) {
		this.dataManager.set(ATTAQUE, a);
		this.temps = 0;
		this.getNavigator().clearPath();
		if (a == SOUFFLE) {
			this.reposSouffle = 220;
			this.playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 2.5F, 0.5F);
		} else if (a == QUEUE) {
			this.reposQueue = 120;
			this.playSound(SoundEvents.ENTITY_RAVAGER_ATTACK, 2F, 0.5F);
		} else if (a == CRI)
			this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 3F, 0.7F);
	}

	private float force() {
		return (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
	}

	private void suivreAttaque() {
		int t = ++this.temps, a = getAttaque();
		LivingEntity c = this.getAttackTarget();
		if (a == MORSURE) {
			// chaque tete frappe a son tour : 0,45 s, 0,7 s, 0,95 s
			if (c != null && t < 19)
				this.faceEntity(c, 5, 30);
			if (t == 9 || t == 14 || t == 19)
				mordre(t == 9);
		} else if (a == SOUFFLE) {
			if (c != null)
				this.faceEntity(c, 3, 30);
			if (t >= 20 && t <= 50)
				souffler((ServerWorld) this.world, t);
		} else if (a == QUEUE && t == 17)
			balayer((ServerWorld) this.world);
		else if (a == CRI && t == 16)
			hurler();
		if (t >= DUREE[a]) {
			this.dataManager.set(ATTAQUE, RIEN);
			this.repos = this.getHealth() < this.getMaxHealth() / 2 ? 8 : 18;
		}
	}

	private void mordre(boolean reine) {
		this.playSound(SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, 2F, reine ? 0.5F : 0.7F);
		LivingEntity c = this.getAttackTarget();
		if (c == null || epargne(c) || ecart(c) > 5 || devant(c) < 0.3)
			return;
		c.hurtResistantTime = 0; // trois tetes : trois morsures
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this), force() * (reine ? 0.8F : 0.5F)) && !c.isActiveItemStackBlocking())
			c.addPotionEffect(new EffectInstance(Effects.POISON, 80, 1));
	}

	/** Cinq jets d'acide en eventail devant elle ; ils rongent, empoisonnent et laissent une flaque. */
	private void souffler(ServerWorld sw, int t) {
		float r = this.renderYawOffset * ((float) Math.PI / 180F);
		LivingEntity c = this.getAttackTarget();
		double portee = 15 + this.getWidth() / 2;
		for (int n = -2; n <= 2; n++) {
			double a = r + n * 0.22, sx = -Math.sin(a), sz = Math.cos(a);
			double h = 6.6 - Math.abs(n) * 1.4;
			for (double d = 3.2; d < portee; d += 1.4) {
				double k = (d - 3.2) / (portee - 3.2), e = 0.1 + k * 0.5;
				sw.spawnParticle(ACIDE, this.getPosX() + sx * d, this.getPosY() + h * (1 - k) + 0.4, this.getPosZ() + sz * d, 1, e, e * 0.6, e, 0);
			}
		}
		if (t % 10 == 0) {
			this.playSound(SoundEvents.ENTITY_LLAMA_SPIT, 2F, 0.4F);
			for (LivingEntity l : sw.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(15, 4, 15)))
				if (vise(l) && ecart(l) < 14 && devant(l) > 0.82 && this.canEntityBeSeen(l) && l.attackEntityFrom(DamageSource.causeMobDamage(this).setProjectile(), 6F))
					l.addPotionEffect(new EffectInstance(Effects.POISON, 100, 0));
		}
		if (t == 40 && c != null && c.isAlive()) {
			AreaEffectCloudEntity flaque = new AreaEffectCloudEntity(sw, c.getPosX(), c.getPosY(), c.getPosZ());
			flaque.setOwner(this);
			flaque.setRadius(3.2F);
			flaque.setDuration(160);
			flaque.setWaitTime(10);
			flaque.setRadiusPerTick(-0.01F);
			flaque.addEffect(new EffectInstance(Effects.POISON, 60, 1));
			sw.addEntity(flaque);
		}
	}

	private void balayer(ServerWorld sw) {
		for (LivingEntity l : sw.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(7, 1, 7)))
			if (vise(l) && ecart(l) < 6.5 && devant(l) < 0.6 && l.attackEntityFrom(DamageSource.causeMobDamage(this), force() * 0.8F))
				repousser(l, 1.5, 0.6);
		float r = this.renderYawOffset * ((float) Math.PI / 180F);
		for (int i = -6; i <= 6; i++) {
			double a = r + Math.PI + i * 0.25;
			sw.spawnParticle(ParticleTypes.CLOUD, this.getPosX() - Math.sin(a) * 7, this.getPosY() + 0.5, this.getPosZ() + Math.cos(a) * 7, 3, 0.4, 0.3, 0.4, 0.08);
		}
		this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 2.5F, 0.4F);
	}

	private void hurler() {
		for (LivingEntity l : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(14, 6, 14)))
			if (vise(l)) {
				l.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 160, 0));
				l.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 1));
				if (ecart(l) < 6)
					repousser(l, 1.2, 0.5);
			}
		// le peuple des lezards accourt a l'appel de sa deesse
		LivingEntity c = this.getAttackTarget();
		if (c != null)
			for (HommeLezard h : this.world.getEntitiesWithinAABB(HommeLezard.class, this.getBoundingBox().grow(48, 12, 48), h -> HommeLezard.peutAider(h, c)))
				HommeLezard.aider(h, c);
	}

	private void repousser(LivingEntity l, double loin, double haut) {
		Vector3d d = new Vector3d(l.getPosX() - this.getPosX(), 0, l.getPosZ() - this.getPosZ()).normalize();
		l.setMotion(d.x * loin, haut, d.z * loin);
		l.velocityChanged = true;
	}

	// ------------------------------------------------------------------ vie
	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive())
			return;
		this.repos--;
		this.reposSouffle--;
		this.reposQueue--;
		if (getAttaque() != RIEN)
			suivreAttaque();
		else if (!this.aCrie && this.getHealth() < this.getMaxHealth() / 2) {
			this.aCrie = true;
			lancer(CRI);
		}
		if (this.isBurning())
			this.brulee = BRULURE;
		if (this.brulee > 0) {
			this.brulee--;
			if (this.ticksExisted % 6 == 0)
				((ServerWorld) this.world).spawnParticle(ParticleTypes.LARGE_SMOKE, this.getPosX(), this.getPosY() + 4, this.getPosZ(), 3, 1.4, 1.2, 1.4, 0.01);
		} else if (this.ticksExisted % 10 == 0 && this.getHealth() < this.getMaxHealth()) {
			this.heal(1.5F);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, this.getPosX(), this.getPosY() + 4, this.getPosZ(), 3, 1.8, 1.6, 1.8, 0);
		}
		if (this.collidedHorizontally && this.ticksExisted % 5 == 0 && ForgeEventFactory.getMobGriefingEvent(this.world, this))
			ecarterFeuillage();
	}

	/** Trop grande pour les sous-bois : elle ecrase les feuilles devant elle (rien d'autre). */
	private void ecarterFeuillage() {
		AxisAlignedBB b = this.getBoundingBox().grow(0.6, 0, 0.6);
		for (BlockPos p : BlockPos.getAllInBoxMutable(MathHelper.floor(b.minX), MathHelper.floor(b.minY), MathHelper.floor(b.minZ), MathHelper.floor(b.maxX),
				MathHelper.floor(b.maxY), MathHelper.floor(b.maxZ)))
			if (this.world.getBlockState(p).getBlock().isIn(BlockTags.LEAVES))
				this.world.destroyBlock(p, true, this);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (source.getTrueSource() instanceof LivingEntity && source.getTrueSource() != this && HommeLezard.duMarais(source.getTrueSource())
				&& epargne((LivingEntity) source.getTrueSource()))
			return false;
		if (source.isFireDamage())
			this.brulee = BRULURE;
		boolean ok = super.attackEntityFrom(source, amount);
		if (ok && !this.world.isRemote && source.getImmediateSource() != null && source.getImmediateSource().isBurning())
			this.brulee = BRULURE; // fleche enflammee
		return ok;
	}

	@Override
	protected void updateAITasks() {
		super.updateAITasks();
		this.barre.setPercent(this.getHealth() / this.getMaxHealth());
	}

	@Override
	public void addTrackingPlayer(ServerPlayerEntity p) {
		super.addTrackingPlayer(p);
		this.barre.addPlayer(p);
	}

	@Override
	public void removeTrackingPlayer(ServerPlayerEntity p) {
		super.removeTrackingPlayer(p);
		this.barre.removePlayer(p);
	}

	/** Un cou retombe apres l'autre : la mort dure le temps de l'animation. */
	@Override
	protected void onDeathUpdate() {
		if (++this.deathTime < MORT)
			return;
		this.remove();
		for (int i = 0; i < 40; i++)
			this.world.addParticle(ParticleTypes.POOF, this.getPosXRandom(1.6D), this.getPosYRandom(), this.getPosZRandom(1.6D), 0, 0.04, 0);
	}

	@Override
	public boolean isNonBoss() {
		return false;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean isPushedByWater() {
		return false;
	}

	@Override
	protected boolean canBeRidden(Entity e) {
		return false;
	}

	/** Elle ne disparait qu'intacte et tres loin des joueurs. */
	@Override
	public boolean canDespawn(double distance) {
		return distance > 144 * 144 && this.getHealth() >= this.getMaxHealth();
	}

	@Override
	public boolean isPotionApplicable(EffectInstance e) {
		return e.getPotion() != Effects.POISON && super.isPotionApplicable(e);
	}

	@Override
	public int getHorizontalFaceSpeed() {
		return 20;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_RAVAGER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_RAVAGER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_ENDER_DRAGON_GROWL;
	}

	@Override
	protected float getSoundVolume() {
		return 2.0F;
	}

	@Override
	protected float getSoundPitch() {
		return 0.5F + this.rand.nextFloat() * 0.1F;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(9, 5, 9);
	}

	// ------------------------------------------------------------------ animations
	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		if (this.getHealth() <= 0) {
			event.getController().setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
			return PlayState.CONTINUE;
		}
		event.getController().setAnimation(new AnimationBuilder().addAnimation(!event.isMoving() ? "idle" : this.isAggressive() ? "run" : "walk", EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState attaque(AnimationEvent<E> event) {
		int a = getAttaque();
		if (a == RIEN || this.getHealth() <= 0) {
			event.getController().markNeedsReload();
			return PlayState.STOP;
		}
		event.getController().setAnimation(new AnimationBuilder().addAnimation(ANIM[a], EDefaultLoopTypes.PLAY_ONCE));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 8, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 4, this::attaque));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
