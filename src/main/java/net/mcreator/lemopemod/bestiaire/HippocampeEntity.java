package net.mcreator.lemopemod.bestiaire;

import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.tags.FluidTags;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.pathfinding.SwimmerPathNavigator;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.outils.MeleeSur;
import net.mcreator.lemopemod.dragon.DragonTouches;

import java.util.EnumSet;

/**
 * Hippocampe des lacs de la dimension : sauvage et paisible, il s'apprivoise avec des algues, puis se selle.
 * Monte : il nage vers ou on regarde, sprint = pointe de vitesse, et le cavalier respire et voit sous l'eau. A terre, il se traine.
 */
public class HippocampeEntity extends MontureBete {
	public HippocampeEntity(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.moveController = new Nage(this);
		this.setPathPriority(PathNodeType.WATER, 0F);
	}

	@Override
	protected void registerGoals() {
		// ni flottaison ni promenade a terre : ses propres buts, dans l'eau
		this.goalSelector.addGoal(1, new MeleeSur(this, 1.3, true));
		this.goalSelector.addGoal(3, new Suivre());
		this.goalSelector.addGoal(5, new RandomSwimmingGoal(this, 1.0, 20) {
			@Override
			public boolean shouldExecute() {
				return (sauvage() || getMode() == 3) && !isBeingRidden() && super.shouldExecute();
			}
		});
		this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 8F));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
			@Override
			public boolean shouldExecute() {
				return !memeCamp(getRevengeTarget()) && (sauvage() || getCombat() > 0) && super.shouldExecute();
			}
		});
	}

	@Override
	protected PathNavigator createNavigator(World monde) {
		return new SwimmerPathNavigator(this, monde);
	}

	@Override
	protected int nbVariantes() {
		return 3;
	}

	/** Royal, des abysses, nacre (rare). */
	@Override
	protected int robeAuHasard() {
		int x = this.rand.nextInt(100);
		return x < 55 ? 0 : x < 92 ? 1 : 2;
	}

	@Override
	protected int duree() {
		return 0;
	}

	@Override
	protected float tailleAdulte() {
		return 1F;
	}

	@Override
	protected double vieAdulte() {
		return 60;
	}

	@Override
	protected double siegeHaut() {
		return 3.6;
	}

	@Override
	protected double siegeRecul() {
		return 0.3;
	}

	@Override
	protected int aliment(ItemStack s) {
		return 0;
	}

	@Override
	protected String conseilAliment() {
		return "";
	}

	private static boolean algue(ItemStack s) {
		Item i = s.getItem();
		return i == Items.KELP || i == Items.DRIED_KELP || i == Items.SEAGRASS || i == Items.SEA_PICKLE;
	}

	@Override
	protected String nomEspece() {
		return "hippocampe";
	}

	@Override
	public String nomFamilier() {
		return "Ton hippocampe";
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack s = joueur.getHeldItem(main);
		boolean serveur = !this.world.isRemote;
		if (sauvage()) {
			if (!algue(s)) {
				if (serveur)
					dire(joueur, TextFormatting.AQUA + "L'hippocampe attend… Il aime les algues.");
				return ActionResultType.func_233537_a_(!serveur);
			}
			if (serveur) {
				if (!joueur.abilities.isCreativeMode)
					s.shrink(1);
				if (this.rand.nextInt(s.getItem() == Items.SEA_PICKLE ? 1 : 3) == 0) {
					apprivoiser(joueur);
					particules(ParticleTypes.HEART, 12);
					dire(joueur, TextFormatting.GREEN + "Hippocampe apprivoisé ! " + TextFormatting.WHITE + "Pose-lui une selle, puis clic droit pour plonger.");
				} else {
					particules(ParticleTypes.BUBBLE, 10);
					dire(joueur, TextFormatting.YELLOW + "Il grignote l'algue… et hésite encore.");
				}
			}
			return ActionResultType.func_233537_a_(!serveur);
		}
		if (isOwner(joueur) && algue(s) && this.getHealth() < this.getMaxHealth()) {
			if (serveur) {
				this.heal(5F);
				if (!joueur.abilities.isCreativeMode)
					s.shrink(1);
				particules(ParticleTypes.HAPPY_VILLAGER, 5);
			}
			return ActionResultType.func_233537_a_(!serveur);
		}
		return super.func_230254_b_(joueur, main);
	}

	// ------------------------------------------------------------------ vie dans l'eau
	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean canBeRiddenInWater() {
		return true;
	}

	@Override
	public boolean isPushedByWater() {
		return false;
	}

	@Override
	public boolean isNotColliding(IWorldReader monde) {
		return monde.checkNoEntityCollision(this);
	}

	@Override
	public boolean canDespawn(double distance) {
		return sauvage() && !aSelle() && !this.isBeingRidden() && distance > 96 * 96;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isInWater() || this.ticksExisted % 20 != 0)
			return;
		for (Entity p : this.getPassengers())
			if (p instanceof LivingEntity) {
				((LivingEntity) p).addPotionEffect(new EffectInstance(Effects.WATER_BREATHING, 220, 0, false, false));
				((LivingEntity) p).addPotionEffect(new EffectInstance(Effects.NIGHT_VISION, 260, 0, false, false));
			}
	}

	@Override
	public void travel(Vector3d mouvement) {
		if (!this.isAlive() || !this.isInWater()) {
			super.travel(mouvement);
			return;
		}
		this.fallDistance = 0;
		Entity e = this.getControllingPassenger();
		if (!(e instanceof LivingEntity) || !this.canBeSteered()) {
			// seul : meme nage que les dauphins
			if (this.isServerWorld()) {
				this.moveRelative(this.getAIMoveSpeed(), mouvement);
				this.move(MoverType.SELF, this.getMotion());
				this.setMotion(this.getMotion().scale(0.9));
			} else
				super.travel(mouvement);
			return;
		}
		LivingEntity c = (LivingEntity) e;
		this.rotationYaw = c.rotationYaw;
		this.prevRotationYaw = this.rotationYaw;
		this.rotationPitch = c.rotationPitch * 0.5F;
		this.setRotation(this.rotationYaw, this.rotationPitch);
		this.renderYawOffset = this.rotationYaw;
		this.rotationYawHead = this.rotationYaw;
		if (!this.canPassengerSteer()) {
			this.setMotion(Vector3d.ZERO);
			return;
		}
		boolean monter = this.world.isRemote && DragonTouches.monter();
		float avant = c.moveForward < 0 ? c.moveForward * 0.4F : c.moveForward, cote = c.moveStrafing * 0.5F;
		double v = c.isSprinting() || this.world.isRemote && DragonTouches.descendre() ? 0.95 : 0.55;
		double vy = monter ? 0.4 : avant > 0 ? c.getLookVec().y * v * avant : 0;
		// a la surface il reste a fleur d'eau, sauf contre la berge ou il peut sortir
		if (vy > 0 && !this.world.getFluidState(new BlockPos(this.getPosX(), this.getPosY() + 2.4, this.getPosZ())).isTagged(FluidTags.WATER))
			vy = this.collidedHorizontally ? 0.4 : 0;
		float yaw = this.rotationYaw * ((float) Math.PI / 180F);
		double fx = -MathHelper.sin(yaw), fz = MathHelper.cos(yaw);
		Vector3d m = this.getMotion();
		this.setMotion(m.x * 0.8 + (fx * avant + fz * cote) * v * 0.2, m.y * 0.75 + vy * 0.25, m.z * 0.8 + (fz * avant - fx * cote) * v * 0.2);
		this.move(MoverType.SELF, this.getMotion());
	}

	// a terre, il avance par petits bonds
	@Override
	protected boolean estEnVol() {
		double dx = this.getPosX() - this.prevPosX, dz = this.getPosZ() - this.prevPosZ;
		return !this.isInWater() && dx * dx + dz * dz > 1.0E-5;
	}

	@Override
	protected String animVol() {
		return "sneak";
	}

	/** Suit son maitre a la nage quand celui-ci est dans l'eau ou au bord. */
	private class Suivre extends Goal {
		private int recalcul;

		Suivre() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean shouldExecute() {
			PlayerEntity m = getMaitre();
			return !sauvage() && getMode() <= 1 && !isBeingRidden() && getAttackTarget() == null && m != null && m.isAlive() && !m.isSpectator() && getDistance(m) > 6
					&& getDistance(m) < 48;
		}

		@Override
		public void tick() {
			PlayerEntity m = getMaitre();
			if (m != null && --this.recalcul <= 0) {
				this.recalcul = 10;
				getNavigator().tryMoveToEntityLiving(m, 1.6);
			}
		}

		@Override
		public void resetTask() {
			getNavigator().clearPath();
		}
	}

	/** Deplacement en trois dimensions vers le prochain point du chemin. */
	private static class Nage extends MovementController {
		private final HippocampeEntity h;

		Nage(HippocampeEntity h) {
			super(h);
			this.h = h;
		}

		@Override
		public void tick() {
			if (this.action != MovementController.Action.MOVE_TO || this.h.getNavigator().noPath()) {
				this.h.setAIMoveSpeed(0F);
				this.h.setMoveForward(0F);
				this.h.setMoveVertical(0F);
				return;
			}
			double dx = this.posX - this.h.getPosX(), dy = this.posY - this.h.getPosY(), dz = this.posZ - this.h.getPosZ();
			if (dx * dx + dy * dy + dz * dz < 2.5E-7) {
				this.h.setMoveForward(0F);
				return;
			}
			float cap = (float) (MathHelper.atan2(dz, dx) * (180D / Math.PI)) - 90F;
			this.h.rotationYaw = this.limitAngle(this.h.rotationYaw, cap, 10F);
			this.h.renderYawOffset = this.h.rotationYaw;
			this.h.rotationYawHead = this.h.rotationYaw;
			float v = (float) (this.speed * this.h.getAttributeValue(Attributes.MOVEMENT_SPEED));
			if (!this.h.isInWater()) {
				this.h.setAIMoveSpeed(v * 0.5F);
				return;
			}
			this.h.setAIMoveSpeed(v * 0.1F);
			float pente = (float) -MathHelper.atan2(dy, MathHelper.sqrt(dx * dx + dz * dz));
			this.h.setMoveForward(MathHelper.cos(pente));
			this.h.setMoveVertical(-MathHelper.sin(pente));
		}
	}

	// ------------------------------------------------------------------ sons
	@Override
	protected SoundEvent getAmbientSound() {
		return this.isInWater() ? SoundEvents.ENTITY_DOLPHIN_AMBIENT_WATER : SoundEvents.ENTITY_DOLPHIN_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_DOLPHIN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_DOLPHIN_DEATH;
	}

	@Override
	protected SoundEvent getSwimSound() {
		return SoundEvents.ENTITY_DOLPHIN_SWIM;
	}

	@Override
	protected float getSoundPitch() {
		return 0.6F + this.rand.nextFloat() * 0.1F;
	}
}
