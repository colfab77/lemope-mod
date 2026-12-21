package net.mcreator.lemopemod.vampire;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.pathfinding.FlyingPathNavigator;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.controller.FlyingMovementController;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import java.util.EnumSet;

/**
 * Le Chuchoteur des Ombres : le grand-duc violet de Vladislav Sombreflamme, ses yeux et ses oreilles a la cour.
 * Il vole sans cesse, fond en pique sur sa cible, la griffe, l'aveugle un instant et la fait briller (on la voit a
 * travers les murs : plus moyen de se cacher). Lache par Vladislav, il repart en fumee au bout d'une minute.
 */
public class ChuchoteurOmbres extends MonsterEntity implements IAnimatable {
	static final byte ANIM_PIQUE = 74;
	private final AnimationFactory factory = new AnimationFactory(this);
	/** Duree de vie restante (ticks) quand il est appele par Vladislav ; -1 = pour toujours (oeuf). */
	private int reste = -1;
	private int piqueFin;

	public ChuchoteurOmbres(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.moveController = new FlyingMovementController(this, 20, true);
		this.setNoGravity(true);
		this.experienceValue = 8;
	}

	static AttributeModifierMap.MutableAttribute attributs() {
		return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MAX_HEALTH, 24).createMutableAttribute(Attributes.FLYING_SPEED, 0.7)
				.createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3).createMutableAttribute(Attributes.ATTACK_DAMAGE, 3)
				.createMutableAttribute(Attributes.FOLLOW_RANGE, 40);
	}

	/** Appele par Vladislav : il ne reste qu'une minute. */
	public void lache() {
		this.reste = 1200;
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected PathNavigator createNavigator(World world) {
		FlyingPathNavigator n = new FlyingPathNavigator(this, world);
		n.setCanOpenDoors(false);
		n.setCanSwim(false);
		n.setCanEnterDoors(true);
		return n;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new Pique(this));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 1.0));
		this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, VampireNoble.class));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, 10, true, false,
				e -> e.isPotionActive(Effects.GLOWING)));
	}

	@Override
	public boolean isOnSameTeam(Entity other) {
		return other instanceof VampireNoble || other instanceof ChuchoteurOmbres || super.isOnSameTeam(other);
	}

	@Override
	public boolean onLivingFall(float distance, float multiplier) {
		return false;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote)
			return;
		if (this.reste > 0 && --this.reste == 0) {
			((ServerWorld) this.world).spawnParticle(ParticleTypes.LARGE_SMOKE, this.getPosX(), this.getPosYHeight(0.5), this.getPosZ(), 20, 0.3, 0.3,
					0.3, 0.02);
			this.remove();
		}
	}

	@Override
	public boolean attackEntityAsMob(Entity cible) {
		boolean ok = super.attackEntityAsMob(cible);
		if (ok && cible instanceof LivingEntity) {
			((LivingEntity) cible).addPotionEffect(new EffectInstance(Effects.BLINDNESS, 40, 0));
			((LivingEntity) cible).addPotionEffect(new EffectInstance(Effects.GLOWING, 200, 0));
		}
		this.world.setEntityState(this, ANIM_PIQUE);
		return ok;
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Reste", this.reste);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		if (nbt.contains("Reste"))
			this.reste = nbt.getInt("Reste");
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_PHANTOM_AMBIENT;
	}

	@Override
	protected float getSoundPitch() {
		return 1.6F;
	}

	@Override
	protected float getSoundVolume() {
		return 0.4F;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_PARROT_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PHANTOM_DEATH;
	}

	/** Il tourne au-dessus de sa cible, puis fond dessus serres en avant. */
	static class Pique extends Goal {
		private final ChuchoteurOmbres h;
		private int attente;

		Pique(ChuchoteurOmbres h) {
			this.h = h;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			LivingEntity c = this.h.getAttackTarget();
			return c != null && c.isAlive();
		}

		@Override
		public void tick() {
			LivingEntity c = this.h.getAttackTarget();
			if (c == null)
				return;
			this.h.getLookController().setLookPositionWithEntity(c, 30F, 30F);
			if (this.attente > 0) {
				this.attente--;
				double a = this.h.ticksExisted * 0.12;
				this.h.getMoveHelper().setMoveTo(c.getPosX() + Math.cos(a) * 4, c.getPosY() + 3.5, c.getPosZ() + Math.sin(a) * 4, 1.0);
				return;
			}
			Vector3d p = c.getPositionVec().add(0, c.getHeight() * 0.6, 0);
			this.h.getMoveHelper().setMoveTo(p.x, p.y, p.z, 1.6);
			if (this.h.getDistanceSq(c) < 2.4) {
				this.h.attackEntityAsMob(c);
				this.attente = 50 + this.h.rand.nextInt(30);
			}
		}
	}

	// ------------------------------------------------------------------ animations
	@Override
	public void handleStatusUpdate(byte id) {
		if (id == ANIM_PIQUE)
			this.piqueFin = this.ticksExisted + 16;
		else
			super.handleStatusUpdate(id);
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		if (this.dead || this.getHealth() <= 0)
			event.getController().setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
		else if (this.ticksExisted < this.piqueFin)
			event.getController().setAnimation(new AnimationBuilder().addAnimation("attack", EDefaultLoopTypes.PLAY_ONCE));
		else if (this.onGround && !event.isMoving())
			event.getController().setAnimation(new AnimationBuilder().addAnimation("idle", EDefaultLoopTypes.LOOP));
		else
			event.getController().setAnimation(new AnimationBuilder().addAnimation("fly", EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 4, this::mouvement));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
