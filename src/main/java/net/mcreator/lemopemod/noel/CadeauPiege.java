package net.mcreator.lemopemod.noel;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.Explosion;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkHooks;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

/**
 * Cadeau piege : il a l'air d'un vrai paquet (endormi), ou se promene tout seul sur ses pattes griffues.
 * Ouvert ou frappe, il montre les crocs, court vers sa cible et explose (jamais de blocs casses).
 * Detruit avant l'explosion, il laisse souvent un vrai cadeau. Les lutins artificiers et le Pere Noel en lancent deja allumes.
 */
public class CadeauPiege extends MonsterEntity implements IAnimatable {
	public static final int DODO = 0, EVEILLE = 1, ALLUME = 2;
	private static final DataParameter<Integer> ETAT = EntityDataManager.createKey(CadeauPiege.class, DataSerializers.VARINT);

	private final AnimationFactory factory = new AnimationFactory(this);
	private int meche;
	private boolean lance;

	public CadeauPiege(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 5;
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(ETAT, EVEILLE);
	}

	public int getEtat() {
		return this.dataManager.get(ETAT);
	}

	private void setEtat(int e) {
		this.dataManager.set(ETAT, e);
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new Foncer());
		this.goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.7));
		this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 6.0F));
		this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, NoelEntity.class));
	}

	@Override
	@Nullable
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT nbt) {
		setEtat(this.rand.nextBoolean() ? DODO : EVEILLE);
		return super.onInitialSpawn(world, difficulty, reason, data, nbt);
	}

	/** Lance par un lutin ou par le Pere Noel : deja allume, il explose peu apres. */
	static void lancer(World w, Vector3d depart, Vector3d elan, @Nullable LivingEntity cible, int meche) {
		CadeauPiege c = ClanNoel.cadeauPiege.create(w);
		if (c == null)
			return;
		c.setLocationAndAngles(depart.x, depart.y, depart.z, w.rand.nextFloat() * 360F, 0F);
		c.setMotion(elan);
		c.setAttackTarget(cible);
		c.meche = meche;
		c.lance = true;
		c.setEtat(ALLUME);
		w.addEntity(c);
	}

	/** Endormi, il ne pense a rien : un simple paquet. */
	@Override
	protected boolean isMovementBlocked() {
		return super.isMovementBlocked() || getEtat() == DODO;
	}

	private void reveiller(@Nullable LivingEntity cible) {
		if (getEtat() != DODO)
			return;
		setEtat(EVEILLE);
		this.playSound(SoundEvents.ENTITY_VEX_CHARGE, 1F, 0.7F);
		if (cible != null)
			this.setAttackTarget(cible);
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (getEtat() != DODO)
			return super.func_230254_b_(joueur, main);
		if (!this.world.isRemote) {
			reveiller(joueur.isCreative() ? null : joueur);
			joueur.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Ce cadeau a des dents !"), true);
		}
		return ActionResultType.func_233537_a_(this.world.isRemote);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (source.getTrueSource() instanceof CadeauPiege)
			return false;
		// lance en l'air, il ne se casse pas en touchant le sol
		if (source == DamageSource.FALL)
			return false;
		boolean ok = super.attackEntityFrom(source, amount);
		if (ok && !this.world.isRemote && this.isAlive()) {
			Entity e = source.getTrueSource();
			boolean joueurCreatif = e instanceof PlayerEntity && ((PlayerEntity) e).isCreative();
			reveiller(e instanceof LivingEntity && !joueurCreatif ? (LivingEntity) e : null);
		}
		return ok;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (getEtat() != ALLUME)
			return;
		if (this.world.isRemote) {
			this.world.addParticle(ParticleTypes.FLAME, this.getPosX(), this.getPosY() + 1.25, this.getPosZ(), 0, 0.03, 0);
			this.world.addParticle(ParticleTypes.SMOKE, this.getPosX(), this.getPosY() + 1.3, this.getPosZ(), 0, 0.05, 0);
		} else if (--this.meche <= 0 && this.isAlive())
			exploser();
	}

	private void allumer(int duree) {
		this.meche = duree;
		setEtat(ALLUME);
		this.getNavigator().clearPath();
		this.playSound(SoundEvents.ENTITY_CREEPER_PRIMED, 1F, 1.3F);
	}

	private void exploser() {
		this.dead = true;
		this.world.createExplosion(this, this.getPosX(), this.getPosYHeight(0.4), this.getPosZ(), this.lance ? 1.8F : 2.4F, Explosion.Mode.NONE);
		((ServerWorld) this.world).spawnParticle(ParticleTypes.FIREWORK, this.getPosX(), this.getPosYHeight(0.6), this.getPosZ(), 40, 0.3, 0.3, 0.3, 0.2);
		this.remove();
	}

	@Override
	protected boolean canDropLoot() {
		return !this.lance && super.canDropLoot();
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Etat", getEtat());
		nbt.putInt("Meche", this.meche);
		nbt.putBoolean("Lance", this.lance);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		if (nbt.contains("Etat"))
			setEtat(nbt.getInt("Etat"));
		this.meche = nbt.getInt("Meche");
		this.lance = nbt.getBoolean("Lance");
	}

	@Override
	@Nullable
	protected SoundEvent getAmbientSound() {
		return getEtat() == DODO ? null : SoundEvents.ENTITY_VEX_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.BLOCK_WOOL_BREAK;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_VEX_DEATH;
	}

	/** Il court vers sa cible ; a portee, la meche s'allume. */
	private class Foncer extends Goal {
		Foncer() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			LivingEntity c = getAttackTarget();
			return getEtat() != DODO && c != null && c.isAlive();
		}

		@Override
		public void resetTask() {
			getNavigator().clearPath();
		}

		@Override
		public void tick() {
			LivingEntity c = getAttackTarget();
			if (c == null)
				return;
			getLookController().setLookPositionWithEntity(c, 30F, 30F);
			if (getEtat() == ALLUME)
				return;
			if (getDistanceSq(c) < 2.4 * 2.4)
				allumer(28);
			else if (ticksExisted % 5 == 0)
				getNavigator().tryMoveToEntityLiving(c, 1.35);
		}
	}

	// ================================================================== animations
	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		AnimationController<?> c = event.getController();
		if (getEtat() == ALLUME)
			c.setAnimation(new AnimationBuilder().addAnimation("amorce", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
		else
			c.setAnimation(new AnimationBuilder().addAnimation(getEtat() == DODO ? "dodo" : event.isMoving() ? "walk" : "idle", EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 3, this::mouvement));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
