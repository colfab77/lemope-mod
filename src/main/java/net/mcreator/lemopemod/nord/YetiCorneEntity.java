package net.mcreator.lemopemod.nord;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import java.util.EnumSet;

/**
 * Le deuxieme « yeti » : un rodeur solitaire a un oeil et une corne. Il observe le joueur de loin et lui tourne autour ;
 * il n'attaque que si on s'approche trop (moins si on marche accroupi) ou si on le frappe. Deux attaques : un grand coup de
 * griffes, et la saisie (il souleve sa proie a deux mains et la jette ; s'accroupir permet de se degager).
 */
public class YetiCorneEntity extends MonsterEntity implements IAnimatable {
	private static final DataParameter<Boolean> GUETTE = EntityDataManager.createKey(YetiCorneEntity.class, DataSerializers.BOOLEAN);
	private static final byte GRIFFE_G = 70, GRIFFE_D = 71, SAISIE = 72, CRI = 73;
	/** Distances (en blocs) : il voit de loin, attaque de pres, abandonne au-dela. */
	private static final double VUE = 40, COLERE = 9, COLERE_ACCROUPI = 5, ABANDON = 48;
	private static final int PRISE = 10, JET = 24, FIN_SAISIE = 32;

	private final AnimationFactory factory = new AnimationFactory(this);
	private final ActionAnimee action = new ActionAnimee();
	private int cri, prochainCri;
	/** Temps passe depuis la prise : place la proie dans les mains (des deux cotes, client et serveur). */
	private int tenue;

	public YetiCorneEntity(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.2F;
		this.experienceValue = 40;
	}

	@Override
	public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
		return net.mcreator.lemopemod.outils.Cadrage.large(this);
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(GUETTE, false);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new Combat());
		this.goalSelector.addGoal(2, new Guet());
		this.goalSelector.addGoal(3, new WaterAvoidingRandomWalkingGoal(this, 0.8));
		this.goalSelector.addGoal(4, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
	}

	private static boolean proie(LivingEntity e) {
		return e != null && e.isAlive() && !(e instanceof PlayerEntity && (((PlayerEntity) e).isCreative() || e.isSpectator()));
	}

	/** Il rode de jour comme de nuit : la lumiere ne le gene pas. */
	@Override
	public float getBlockPathWeight(BlockPos pos, IWorldReader monde) {
		return 0.0F;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		this.tenue = this.isBeingRidden() ? this.tenue + 1 : 0;
		if (this.world.isRemote())
			return;
		if (this.prochainCri > 0)
			this.prochainCri--;
		if (this.cri > 0)
			this.cri--;
		LivingEntity cible = this.getAttackTarget();
		if (cible != null && (!proie(cible) || this.getDistanceSq(cible) > ABANDON * ABANDON)) {
			this.setAttackTarget(null);
			cible = null;
		}
		if (this.isSprinting() != (cible != null))
			this.setSprinting(cible != null);
	}

	/** Il hurle avant de charger : le joueur a le temps de reculer ou de se preparer. */
	@Override
	public void setAttackTarget(LivingEntity cible) {
		if (cible != null && this.getAttackTarget() == null && !this.world.isRemote() && this.prochainCri == 0) {
			this.prochainCri = 600;
			this.cri = 30;
			this.world.setEntityState(this, CRI);
			this.playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 3.0F, 0.55F);
		}
		super.setAttackTarget(cible);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void handleStatusUpdate(byte id) {
		if (id == GRIFFE_G || id == GRIFFE_D)
			this.action.lancer(id == GRIFFE_G ? "griffe_l" : "griffe_r", 19, this.ticksExisted);
		else if (id == SAISIE)
			this.action.lancer("saisie", FIN_SAISIE, this.ticksExisted);
		else if (id == CRI)
			this.action.lancer("cri", 32, this.ticksExisted);
		else
			super.handleStatusUpdate(id);
	}

	// ------------------------------------------------------------------ la proie dans ses mains
	@Override
	public void updatePassenger(Entity p) {
		if (!this.isPassenger(p))
			return;
		float t = MathHelper.clamp(this.tenue / 11.0F, 0.0F, 1.0F);
		double devant = 2.6 - 1.0 * t, haut = 2.1 + 1.7 * t;
		float a = this.renderYawOffset * ((float) Math.PI / 180F);
		p.setPosition(this.getPosX() - MathHelper.sin(a) * devant, this.getPosY() + haut, this.getPosZ() + MathHelper.cos(a) * devant);
		p.fallDistance = 0.0F;
	}

	@Override
	public boolean shouldRiderSit() {
		return false;
	}

	@Override
	public boolean canPassengerSteer() {
		return false;
	}

	/** Relachee, la proie reste ou elle est (et non sur la tete du yeti), sauf si elle finirait dans un mur. */
	@Override
	public Vector3d func_230268_c_(LivingEntity p) {
		return this.world.hasNoCollisions(p, p.getBoundingBox()) ? p.getPositionVec() : super.func_230268_c_(p);
	}

	@Override
	public void onDeath(DamageSource source) {
		this.removePassengers();
		super.onDeath(source);
	}

	// ------------------------------------------------------------------ observer
	/** Il fixe le joueur sans bouger, se rapproche s'il est loin, change de place de temps en temps, puis se lasse. */
	private class Guet extends Goal {
		private PlayerEntity joueur;
		private int temps, bouge, repos;

		Guet() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			if (getAttackTarget() != null || ticksExisted < this.repos || (ticksExisted + getEntityId()) % 10 != 0)
				return false;
			this.joueur = world.getClosestPlayer(getPosX(), getPosY(), getPosZ(), VUE, e -> e instanceof LivingEntity && proie((LivingEntity) e));
			return this.joueur != null && canEntityBeSeen(this.joueur);
		}

		@Override
		public boolean shouldContinueExecuting() {
			return getAttackTarget() == null && this.temps < 1600 && proie(this.joueur) && getDistanceSq(this.joueur) < ABANDON * ABANDON;
		}

		@Override
		public void startExecuting() {
			this.temps = 0;
			this.bouge = 80;
			getNavigator().clearPath();
		}

		@Override
		public void resetTask() {
			if (this.temps >= 1600)
				this.repos = ticksExisted + 1200;
			this.joueur = null;
			getNavigator().clearPath();
			dataManager.set(GUETTE, false);
		}

		@Override
		public void tick() {
			this.temps++;
			getLookController().setLookPositionWithEntity(this.joueur, 20.0F, 30.0F);
			double d = getDistance(this.joueur), limite = this.joueur.isSneaking() ? COLERE_ACCROUPI : COLERE;
			if (d < limite && canEntityBeSeen(this.joueur)) {
				setAttackTarget(this.joueur);
				return;
			}
			if (--this.bouge <= 0) {
				this.bouge = 120 + getRNG().nextInt(140);
				// un nouveau poste d'observation, entre 16 et 22 blocs du joueur, un peu plus loin sur le cercle
				double a = Math.atan2(getPosZ() - this.joueur.getPosZ(), getPosX() - this.joueur.getPosX()) + (getRNG().nextDouble() - 0.5) * 1.6;
				double r = 16 + getRNG().nextDouble() * 6;
				int x = MathHelper.floor(this.joueur.getPosX() + Math.cos(a) * r), z = MathHelper.floor(this.joueur.getPosZ() + Math.sin(a) * r);
				BlockPos p = world.getHeight(net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
				if (Math.abs(p.getY() - getPosY()) < 12)
					getNavigator().tryMoveToXYZ(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.85);
			}
			boolean fixe = getNavigator().noPath();
			if (dataManager.get(GUETTE) != fixe)
				dataManager.set(GUETTE, fixe);
		}
	}

	// ------------------------------------------------------------------ se battre
	private class Combat extends Goal {
		private int coup, temps, attente, chemin, saisieDans;
		private LivingEntity cible;

		Combat() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			return proie(getAttackTarget());
		}

		@Override
		public boolean shouldContinueExecuting() {
			return this.coup != 0 || proie(getAttackTarget());
		}

		@Override
		public void startExecuting() {
			this.coup = 0;
			this.attente = 0;
			this.chemin = 0;
			this.saisieDans = 60;
		}

		@Override
		public void resetTask() {
			this.coup = 0;
			this.cible = null;
			removePassengers();
			getNavigator().clearPath();
		}

		@Override
		public void tick() {
			if (this.saisieDans > 0)
				this.saisieDans--;
			if (this.coup != 0) {
				frapper();
				return;
			}
			LivingEntity c = getAttackTarget();
			if (c == null)
				return;
			getLookController().setLookPositionWithEntity(c, 30.0F, 30.0F);
			if (cri > 0) {
				getNavigator().clearPath();
				return;
			}
			double d = getDistanceSq(c), portee = 3.6 + c.getWidth() * 0.5;
			if (this.attente > 0)
				this.attente--;
			if (d < portee * portee && this.attente == 0 && canEntityBeSeen(c)) {
				this.cible = c;
				this.temps = 0;
				boolean petite = c.getWidth() <= 1.0F && c.getHeight() <= 2.4F && !c.isPassenger() && !c.isBeingRidden();
				this.coup = petite && this.saisieDans == 0 ? SAISIE : getRNG().nextBoolean() ? GRIFFE_G : GRIFFE_D;
				world.setEntityState(YetiCorneEntity.this, (byte) this.coup);
				getNavigator().clearPath();
				playSound(SoundEvents.ENTITY_RAVAGER_ATTACK, 1.4F, 0.6F);
			} else if (--this.chemin <= 0) {
				this.chemin = 6 + getRNG().nextInt(5);
				getNavigator().tryMoveToEntityLiving(c, 1.15);
			}
		}

		private void frapper() {
			this.temps++;
			boolean saisie = this.coup == SAISIE;
			if (this.cible != null && this.temps < (saisie ? PRISE : 9)) {
				getLookController().setLookPositionWithEntity(this.cible, 30.0F, 30.0F);
				faceEntity(this.cible, 30.0F, 30.0F);
			}
			boolean touche = proie(this.cible) && getDistanceSq(this.cible) < 4.6 * 4.6;
			if (!saisie && this.temps == 9) {
				if (touche && attackEntityAsMob(this.cible))
					this.cible.applyKnockback(0.8F, getPosX() - this.cible.getPosX(), getPosZ() - this.cible.getPosZ());
			} else if (saisie && this.temps == PRISE) {
				if (touche && this.cible.attackEntityFrom(DamageSource.causeMobDamage(YetiCorneEntity.this), 4.0F) && this.cible.isAlive())
					this.cible.startRiding(YetiCorneEntity.this, true);
			} else if (saisie && this.temps == JET && this.cible != null && isPassenger(this.cible)) {
				this.cible.stopRiding();
				float a = renderYawOffset * ((float) Math.PI / 180F);
				this.cible.attackEntityFrom(DamageSource.causeMobDamage(YetiCorneEntity.this), 6.0F);
				this.cible.setMotion(-MathHelper.sin(a) * 1.15, 0.45, MathHelper.cos(a) * 1.15);
				this.cible.velocityChanged = true;
				playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 1.6F, 0.8F);
			}
			if (this.temps >= (saisie ? FIN_SAISIE : 19)) {
				if (saisie)
					this.saisieDans = 160;
				this.attente = 10;
				this.coup = 0;
				this.cible = null;
				removePassengers();
			}
		}
	}

	// ------------------------------------------------------------------ sons
	@Override
	protected SoundEvent getAmbientSound() {
		return this.dataManager.get(GUETTE) ? null : SoundEvents.ENTITY_RAVAGER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_RAVAGER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_RAVAGER_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.6F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
	}

	// ------------------------------------------------------------------ animations
	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		String nom;
		if (this.getHealth() <= 0)
			nom = "death";
		else if (this.isInWater())
			nom = "swim";
		else if (event.isMoving())
			nom = this.isSprinting() ? "sprint" : "walk";
		else
			nom = this.dataManager.get(GUETTE) ? "guet" : "idle";
		event.getController().setAnimation(new AnimationBuilder().addAnimation(nom, nom.equals("death") ? EDefaultLoopTypes.HOLD_ON_LAST_FRAME : EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState action(AnimationEvent<E> event) {
		return this.getHealth() <= 0 ? PlayState.STOP : this.action.jouer(event, this.ticksExisted);
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 6, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, "action", 2, this::action));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
