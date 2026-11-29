package net.mcreator.lemopemod.entity;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.fml.network.FMLPlayMessages;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.OwnerHurtTargetGoal;
import net.minecraft.entity.ai.goal.OwnerHurtByTargetGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.Pose;

import net.mcreator.lemopemod.dragon.DragonTouches;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Dragon Squelette Royal apprivoise : ton propre dragon, a la maniere d'Ice and Fire.
 * Il nait d'un oeuf, grandit, se nourrit d'os, se selle, se chevauche et vole.
 * Il ne disparait jamais. Ce n'est PAS le boss (autre entite).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class DragonroyalmontureEntity extends Lemopemodv2ModElements.ModElement {
	public static EntityType entity = (EntityType.Builder.<Monture>create(Monture::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).setCustomClientFactory(Monture::new).immuneToFire()
			.size(3.4f, 2.4f)).build("dragonroyalmonture").setRegistryName("dragonroyalmonture");

	/** Ages en ticks (20 ticks = 1 seconde). */
	public static final int ADULTE = 72000; // 1 heure de jeu (ou moins en le nourrissant)
	public static final int MONTABLE = ADULTE / 2;

	public DragonroyalmontureEntity(Lemopemodv2ModElements instance) {
		super(instance, 1141);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EntityAttributesRegisterHandler());
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
	}

	private static class EntityAttributesRegisterHandler {
		@SubscribeEvent
		public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
			AttributeModifierMap.MutableAttribute a = MobEntity.func_233666_p_();
			a = a.createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3);
			a = a.createMutableAttribute(Attributes.MAX_HEALTH, 250);
			a = a.createMutableAttribute(Attributes.ARMOR, 8);
			a = a.createMutableAttribute(Attributes.ATTACK_DAMAGE, 10);
			a = a.createMutableAttribute(Attributes.FOLLOW_RANGE, 32);
			a = a.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.8);
			event.put(entity, a.create());
		}
	}

	public static class Monture extends TameableEntity implements IAnimatable {
		private static final DataParameter<Integer> AGE = EntityDataManager.createKey(Monture.class, DataSerializers.VARINT);
		private static final DataParameter<Boolean> SELLE = EntityDataManager.createKey(Monture.class, DataSerializers.BOOLEAN);
		private static final DataParameter<Byte> MODE = EntityDataManager.createKey(Monture.class, DataSerializers.BYTE);
		public static final byte SUIVRE = 0, RESTER = 1, LIBRE = 2;
		private static final String[] NOMS_MODE = {"te suit", "reste ici", "se promène librement"};
		private static final byte SOUFFLE = 70;

		private final AnimationFactory factory = new AnimationFactory(this);
		private int souffleAnim;
		private int recharge;
		private boolean frappe;
		private long debutFrappe;

		public Monture(FMLPlayMessages.SpawnEntity packet, World world) {
			this(entity, world);
		}

		@SuppressWarnings({"unchecked", "rawtypes"})
		public Monture(EntityType type, World world) {
			super(type, world);
			this.ignoreFrustumCheck = true;
			this.stepHeight = 1.6F;
			this.experienceValue = 0;
			enablePersistence();
		}

		@Override
		protected void registerData() {
			super.registerData();
			this.dataManager.register(AGE, 0);
			this.dataManager.register(SELLE, false);
			this.dataManager.register(MODE, SUIVRE);
		}

		// ------------------------------------------------------------ age et taille
		public int getAge() {
			return this.dataManager.get(AGE);
		}

		public void setAge(int age) {
			this.dataManager.set(AGE, Math.max(0, Math.min(ADULTE, age)));
		}

		/** 0 = bebe qui sort de l'oeuf, 1 = adulte. */
		public float croissance() {
			return getAge() / (float) ADULTE;
		}

		/** Taille du modele (le boss est a 1.0). */
		public float echelle() {
			return 0.12F + 0.43F * croissance();
		}

		public boolean estMontable() {
			return getAge() >= MONTABLE;
		}

		public boolean estSelle() {
			return this.dataManager.get(SELLE);
		}

		public byte getMode() {
			return this.dataManager.get(MODE);
		}

		@Override
		public void notifyDataManagerChange(DataParameter<?> key) {
			super.notifyDataManagerChange(key);
			if (AGE.equals(key))
				this.recalculateSize();
		}

		@Override
		public EntitySize getSize(Pose pose) {
			float s = echelle() / 0.55F;
			return EntitySize.flexible(3.4F * s, 2.4F * s);
		}

		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			nbt.putInt("DragonAge", getAge());
			nbt.putBoolean("DragonSelle", estSelle());
			nbt.putByte("DragonMode", getMode());
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			setAge(nbt.getInt("DragonAge"));
			this.dataManager.set(SELLE, nbt.getBoolean("DragonSelle"));
			this.dataManager.set(MODE, nbt.getByte("DragonMode"));
		}

		// ------------------------------------------------------------ IA
		@Override
		protected void registerGoals() {
			this.goalSelector.addGoal(1, new SwimGoal(this));
			this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.3, true) {
				@Override
				public boolean shouldExecute() {
					return !isBeingRidden() && getMode() != RESTER && super.shouldExecute();
				}
			});
			this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.2, 12, 4, false) {
				@Override
				public boolean shouldExecute() {
					return getMode() == SUIVRE && super.shouldExecute();
				}

				@Override
				public boolean shouldContinueExecuting() {
					return getMode() == SUIVRE && super.shouldContinueExecuting();
				}
			});
			this.goalSelector.addGoal(7, new WaterAvoidingRandomWalkingGoal(this, 0.8) {
				@Override
				public boolean shouldExecute() {
					return getMode() == LIBRE && super.shouldExecute();
				}
			});
			this.goalSelector.addGoal(8, new LookAtGoal(this, PlayerEntity.class, 12.0F));
			this.goalSelector.addGoal(9, new LookRandomlyGoal(this));
			this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
			this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
			this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
		}

		@Override
		public boolean canDespawn(double distanceToClosestPlayer) {
			return false;
		}

		@Override
		public CreatureAttribute getCreatureAttribute() {
			return CreatureAttribute.UNDEAD;
		}

		@Override
		public boolean isBreedingItem(ItemStack stack) {
			return false;
		}

		@Override
		@Nullable
		public AgeableEntity func_241840_a(ServerWorld world, AgeableEntity other) {
			return null;
		}

		@Override
		public boolean shouldAttackEntity(LivingEntity target, LivingEntity owner) {
			if (target instanceof TameableEntity && ((TameableEntity) target).isTamed() && ((TameableEntity) target).getOwner() == owner)
				return false;
			return target != owner;
		}

		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			if (source == DamageSource.FALL || source == DamageSource.IN_WALL || source == DamageSource.CRAMMING)
				return false;
			Entity src = source.getTrueSource();
			// ni le maitre ni son cavalier ne peuvent le blesser par erreur
			if (src != null && (src == this.getOwner() || this.isPassenger(src)))
				return false;
			return super.attackEntityFrom(source, amount);
		}

		@Override
		public boolean onLivingFall(float distance, float damageMultiplier) {
			return false;
		}

		@Override
		public net.minecraft.util.SoundEvent getAmbientSound() {
			return SoundEvents.ENTITY_ENDER_DRAGON_GROWL;
		}

		@Override
		protected float getSoundVolume() {
			return 0.4F + croissance();
		}

		@Override
		protected float getSoundPitch() {
			return 1.6F - 0.7F * croissance() + (this.rand.nextFloat() - 0.5F) * 0.1F;
		}

		@Override
		public int getTalkInterval() {
			return 400;
		}

		@Override
		public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_ENDER_DRAGON_HURT;
		}

		@Override
		public net.minecraft.util.SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_WITHER_DEATH;
		}

		@Override
		public IPacket<?> createSpawnPacket() {
			return NetworkHooks.getEntitySpawningPacket(this);
		}

		@Override
		protected void dropInventory() {
			super.dropInventory();
			if (estSelle())
				this.entityDropItem(Items.SADDLE);
		}

		// ------------------------------------------------------------ interactions
		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			ItemStack stack = joueur.getHeldItem(main);
			if (!this.isTamed() || !this.isOwner(joueur))
				return super.func_230254_b_(joueur, main);
			if (this.world.isRemote)
				return ActionResultType.SUCCESS;
			// nourrir : os, chair putride, poudre d'os
			int gain = stack.getItem() == Items.BONE ? 1800 : stack.getItem() == Items.ROTTEN_FLESH ? 900 : stack.getItem() == Items.BONE_BLOCK ? 15000 : 0;
			if (gain > 0) {
				if (getAge() >= ADULTE && this.getHealth() >= this.getMaxHealth()) {
					dire(joueur, "Ton dragon n'a plus faim.");
					return ActionResultType.CONSUME;
				}
				boolean montableAvant = estMontable();
				if (!joueur.abilities.isCreativeMode)
					stack.shrink(1);
				this.heal(gain / 300F);
				setAge(getAge() + gain);
				this.world.setEntityState(this, (byte) 7);
				this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1.0F, 0.6F);
				if (!montableAvant && estMontable())
					dire(joueur, TextFormatting.GOLD + "Ton dragon est assez grand pour porter une selle !");
				else
					dire(joueur, "Croissance : " + (int) (croissance() * 100) + " %");
				return ActionResultType.CONSUME;
			}
			if (stack.getItem() == Items.SADDLE && !estSelle()) {
				if (!estMontable()) {
					dire(joueur, "Trop petit pour une selle (croissance " + (int) (croissance() * 100) + " %, il faut 50 %).");
					return ActionResultType.CONSUME;
				}
				if (!joueur.abilities.isCreativeMode)
					stack.shrink(1);
				this.dataManager.set(SELLE, true);
				this.playSound(SoundEvents.ENTITY_HORSE_SADDLE, 1.0F, 0.8F);
				return ActionResultType.CONSUME;
			}
			if (joueur.isSneaking()) {
				byte m = (byte) ((getMode() + 1) % 3);
				this.dataManager.set(MODE, m);
				this.getNavigator().clearPath();
				this.setAttackTarget(null);
				dire(joueur, "Ton dragon " + NOMS_MODE[m] + ".");
				return ActionResultType.CONSUME;
			}
			if (stack.isEmpty() && estSelle() && estMontable() && !this.isBeingRidden()) {
				this.dataManager.set(MODE, SUIVRE);
				joueur.rotationYaw = this.rotationYaw;
				joueur.startRiding(this);
				return ActionResultType.CONSUME;
			}
			if (stack.isEmpty() && !estSelle())
				dire(joueur, estMontable() ? "Il lui faut une selle pour le monter." : "Croissance : " + (int) (croissance() * 100) + " %");
			return ActionResultType.PASS;
		}

		private static void dire(PlayerEntity p, String texte) {
			p.sendStatusMessage(new StringTextComponent(texte), true);
		}

		// ------------------------------------------------------------ chevaucher et voler
		@Override
		@Nullable
		public Entity getControllingPassenger() {
			List<Entity> l = this.getPassengers();
			return l.isEmpty() ? null : l.get(0);
		}

		@Override
		public boolean canBeSteered() {
			Entity e = getControllingPassenger();
			return e instanceof PlayerEntity && this.isOwner((LivingEntity) e);
		}

		@Override
		public double getMountedYOffset() {
			return 70 / 16.0 * echelle() - 0.35;
		}

		@Override
		public void updatePassenger(Entity passager) {
			if (!this.isPassenger(passager))
				return;
			double avant = 18 / 16.0 * echelle();
			float a = this.renderYawOffset * ((float) Math.PI / 180F);
			passager.setPosition(this.getPosX() - MathHelper.sin(a) * avant, this.getPosY() + getMountedYOffset() + passager.getYOffset(),
					this.getPosZ() + MathHelper.cos(a) * avant);
		}

		@Override
		public void travel(Vector3d mouvement) {
			if (this.isAlive() && this.isBeingRidden() && this.canBeSteered()) {
				LivingEntity cavalier = (LivingEntity) this.getControllingPassenger();
				this.rotationYaw = cavalier.rotationYaw;
				this.prevRotationYaw = this.rotationYaw;
				this.rotationPitch = cavalier.rotationPitch * 0.5F;
				this.setRotation(this.rotationYaw, this.rotationPitch);
				this.renderYawOffset = this.rotationYaw;
				this.rotationYawHead = this.renderYawOffset;
				float avant = cavalier.moveForward;
				float cote = cavalier.moveStrafing * 0.5F;
				if (avant < 0)
					avant *= 0.4F;
				if (this.canPassengerSteer()) {
					boolean monter = this.world.isRemote && DragonTouches.monter();
					boolean descendre = this.world.isRemote && DragonTouches.descendre();
					boolean enVol = !this.onGround && !this.isInWater();
					if (monter || enVol) {
						// vol : on avance la ou le cavalier regarde
						this.setNoGravity(true);
						this.fallDistance = 0;
						double vitesse = 0.9;
						Vector3d regard = cavalier.getLookVec();
						double vy = monter ? 0.55 : descendre ? -0.6 : 0;
						if (avant > 0 && !monter && !descendre)
							vy = regard.y * vitesse * avant;
						float yaw = this.rotationYaw * ((float) Math.PI / 180F);
						double fx = -MathHelper.sin(yaw), fz = MathHelper.cos(yaw);
						double vx = fx * vitesse * avant + fz * vitesse * cote;
						double vz = fz * vitesse * avant - fx * vitesse * cote;
						Vector3d m = this.getMotion();
						this.setMotion(m.x * 0.6 + vx * 0.4, m.y * 0.5 + vy * 0.5, m.z * 0.6 + vz * 0.4);
						this.move(net.minecraft.entity.MoverType.SELF, this.getMotion());
					} else {
						this.setNoGravity(false);
						this.setAIMoveSpeed((float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 1.4F);
						super.travel(new Vector3d(cote, mouvement.y, avant));
					}
				} else if (cavalier instanceof PlayerEntity) {
					this.setMotion(Vector3d.ZERO);
				}
				return;
			}
			this.setNoGravity(false);
			super.travel(mouvement);
		}

		/** Souffle d'ames : cone de flammes devant le dragon (ne brule pas les blocs). */
		public void souffler() {
			if (this.world.isRemote || this.recharge > 0 || !estMontable())
				return;
			this.recharge = 50;
			Entity cavalier = this.getControllingPassenger();
			Vector3d dir = (cavalier != null ? cavalier.getLookVec() : this.getLookVec()).normalize();
			souffleVers(dir);
		}

		private void souffleVers(Vector3d dir) {
			ServerWorld sw = (ServerWorld) this.world;
			float s = echelle();
			Vector3d bouche = this.getPositionVec().add(0, 90 / 16.0 * s, 0)
					.add(new Vector3d(dir.x, 0, dir.z).normalize().scale(130 / 16.0 * s));
			double portee = 6 + 12 * croissance();
			for (int i = 0; i < 40; i++) {
				double t = this.rand.nextDouble() * portee;
				Vector3d p = bouche.add(dir.scale(t));
				double r = 0.2 + t * 0.25;
				sw.spawnParticle(i % 3 == 0 ? ParticleTypes.SOUL : ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 2, r * 0.5, r * 0.5, r * 0.5, 0.02);
			}
			this.world.playSound(null, this.getPosX(), this.getPosY(), this.getPosZ(), SoundEvents.ENTITY_ENDER_DRAGON_SHOOT, SoundCategory.NEUTRAL,
					1.5F, 0.7F);
			AxisAlignedBB zone = new AxisAlignedBB(bouche, bouche).grow(portee + 2);
			float degats = 6 + 10 * croissance();
			for (LivingEntity cible : this.world.getEntitiesWithinAABB(LivingEntity.class, zone)) {
				if (cible == this || this.isPassenger(cible) || cible == this.getOwner())
					continue;
				if (cible instanceof TameableEntity && ((TameableEntity) cible).isTamed() && ((TameableEntity) cible).getOwner() == this.getOwner())
					continue;
				Vector3d vers = cible.getPositionVec().add(0, cible.getHeight() / 2, 0).subtract(bouche);
				double d = vers.length();
				if (d > portee || d < 0.01 || vers.normalize().dotProduct(dir) < 0.85)
					continue;
				if (cible.attackEntityFrom(DamageSource.causeMobDamage(this).setFireDamage(), degats))
					cible.setFire(4);
			}
			this.world.setEntityState(this, SOUFFLE);
		}

		@Override
		public void livingTick() {
			super.livingTick();
			this.updateArmSwingProgress();
			if (this.souffleAnim > 0)
				this.souffleAnim--;
			if (this.world.isRemote)
				return;
			if (this.recharge > 0)
				this.recharge--;
			// grandit tout seul avec le temps
			if (getAge() < ADULTE && this.ticksExisted % 20 == 0)
				setAge(getAge() + 20);
			if (getMode() == RESTER && !this.isBeingRidden())
				this.getNavigator().clearPath();
			// crache son souffle sur ses ennemis quand personne ne le monte
			LivingEntity cible = this.getAttackTarget();
			if (!this.isBeingRidden() && cible != null && cible.isAlive() && this.recharge == 0 && estMontable() && getMode() != RESTER
					&& this.getDistanceSq(cible) < 16 * 16 && this.canEntityBeSeen(cible)) {
				this.recharge = 80;
				this.faceEntity(cible, 360, 360);
				souffleVers(cible.getPositionVec().add(0, cible.getHeight() / 2, 0).subtract(this.getPositionVec().add(0, 90 / 16.0 * echelle(), 0))
						.normalize());
			}
		}

		@Override
		public void handleStatusUpdate(byte id) {
			if (id == SOUFFLE)
				this.souffleAnim = 40;
			else
				super.handleStatusUpdate(id);
		}

		// ------------------------------------------------------------ animations
		private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
			if (this.dead || this.getHealth() <= 0) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
				return PlayState.CONTINUE;
			}
			if (!this.onGround && !this.isInWater() && (this.isBeingRidden() || this.getMotion().y < -0.15)) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation("fly", EDefaultLoopTypes.LOOP));
				return PlayState.CONTINUE;
			}
			if (event.isMoving()) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation("walk", EDefaultLoopTypes.LOOP));
				return PlayState.CONTINUE;
			}
			event.getController().setAnimation(new AnimationBuilder().addAnimation("idle", EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}

		private <E extends IAnimatable> PlayState attaque(AnimationEvent<E> event) {
			if (this.dead)
				return PlayState.STOP;
			if (getSwingProgress(event.getPartialTick()) > 0f && !this.frappe) {
				this.frappe = true;
				this.debutFrappe = world.getGameTime();
				event.getController().markNeedsReload();
				event.getController().setAnimation(new AnimationBuilder().addAnimation("attack", EDefaultLoopTypes.PLAY_ONCE));
			}
			if (this.frappe && this.debutFrappe + 24L <= world.getGameTime())
				this.frappe = false;
			return this.frappe ? PlayState.CONTINUE : PlayState.STOP;
		}

		private <E extends IAnimatable> PlayState souffle(AnimationEvent<E> event) {
			if (this.dead || this.souffleAnim <= 0) {
				event.getController().markNeedsReload();
				return PlayState.STOP;
			}
			event.getController().setAnimation(new AnimationBuilder().addAnimation("breath", EDefaultLoopTypes.PLAY_ONCE));
			return PlayState.CONTINUE;
		}

		@Override
		public void registerControllers(AnimationData data) {
			data.addAnimationController(new AnimationController<>(this, "movement", 6, this::mouvement));
			data.addAnimationController(new AnimationController<>(this, "attacking", 3, this::attaque));
			data.addAnimationController(new AnimationController<>(this, "souffle", 3, this::souffle));
		}

		@Override
		public AnimationFactory getFactory() {
			return this.factory;
		}
	}
}
