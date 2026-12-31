
package net.mcreator.lemopemod.entity;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.fml.network.FMLPlayMessages;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.RandomWalkingGoal;
import net.minecraft.entity.ai.goal.OwnerHurtTargetGoal;
import net.minecraft.entity.ai.goal.OwnerHurtByTargetGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.AgeableEntity;

import net.mcreator.lemopemod.itemgroup.ClanKoboldsItemGroup;
import net.mcreator.lemopemod.nord.Conduite;
import net.mcreator.lemopemod.kobold.KoboldEntity;
import net.mcreator.lemopemod.Lemopemodv2ModElements;


@Lemopemodv2ModElements.ModElement.Tag
public class LouplicornEntity extends Lemopemodv2ModElements.ModElement {
	public static EntityType entity = (EntityType.Builder.<CustomEntity>create(CustomEntity::new, EntityClassification.MONSTER)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(CustomEntity::new)
			.size(1.9f, 2.8f)).build("louplicorn").setRegistryName("louplicorn");

	public LouplicornEntity(Lemopemodv2ModElements instance) {
		super(instance, 170);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EntityAttributesRegisterHandler());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
		elements.items.add(() -> new SpawnEggItem(entity, -12107720, -9739164, new Item.Properties().group(ClanKoboldsItemGroup.tab))
				.setRegistryName("louplicorn_spawn_egg"));
	}

	@SubscribeEvent
	public void addFeatureToBiomes(BiomeLoadingEvent event) {
		boolean biomeCriteria = false;
		if (new ResourceLocation("lemopemodv2:froidhiver").equals(event.getName()))
			biomeCriteria = true;
		if (new ResourceLocation("lemopemodv2:givrelame").equals(event.getName()))
			biomeCriteria = true;
		if (new ResourceLocation("lemopemodv2:lacde_cristalfige").equals(event.getName()))
			biomeCriteria = true;
		if (new ResourceLocation("lemopemodv2:montblizard").equals(event.getName()))
			biomeCriteria = true;
		if (new ResourceLocation("lemopemodv2:valleedu_blizzard").equals(event.getName()))
			biomeCriteria = true;
		if (!biomeCriteria)
			return;
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(entity, 12, 2, 3));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		EntitySpawnPlacementRegistry.register(entity, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				MonsterEntity::canMonsterSpawn);
	}

	private static class EntityAttributesRegisterHandler {
		@SubscribeEvent
		public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
			AttributeModifierMap.MutableAttribute ammma = MobEntity.func_233666_p_();
			ammma = ammma.createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3);
			ammma = ammma.createMutableAttribute(Attributes.MAX_HEALTH, 40);
			ammma = ammma.createMutableAttribute(Attributes.ARMOR, 0);
			ammma = ammma.createMutableAttribute(Attributes.ATTACK_DAMAGE, 6);
			ammma = ammma.createMutableAttribute(Attributes.FOLLOW_RANGE, 16);
			event.put(entity, ammma.create());
		}
	}

	public static class CustomEntity extends TameableEntity implements IAnimatable {
		private AnimationFactory factory = new AnimationFactory(this);
		public String animationprocedure = "empty";
		private boolean swinging;
		private long lastSwing;
		private boolean faisaitJour;

		public CustomEntity(FMLPlayMessages.SpawnEntity packet, World world) {
			this(entity, world);
		}

		public CustomEntity(EntityType<CustomEntity> type, World world) {
			super(type, world);
			experienceValue = 0;
			setNoAI(false);
			this.stepHeight = 1.1F;
		}

		/** Les sauvages s'en vont quand on est loin (sinon ils s'accumulent) ; ceux du joueur restent. */
		@Override
		public boolean canDespawn(double distance) {
			return !this.isTamed() && !this.deFenrir() && !this.isBeingRidden() && !this.getLeashed() && distance > 96 * 96;
		}

		@Override
		public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
			return net.mcreator.lemopemod.outils.Cadrage.large(this);
		}

		@Override
		public void livingTick() {
			super.livingTick();
			this.updateArmSwingProgress();
			PlayerEntity cavalier = Conduite.cavalier(this);
			boolean galop = cavalier != null ? cavalier.isSprinting() : this.getAttackTarget() != null;
			if (!this.world.isRemote() && this.isSprinting() != galop)
				this.setSprinting(galop); // quand il chasse, ou quand son cavalier sprinte
			if (!this.world.isRemote() && this.isTamed()) {
				if (this.isSneaking() != this.couche())
					this.setSneaking(this.couche());
				if (this.ticksExisted % 60 == 0 && this.getAttackTarget() == null)
					this.heal(1);
			}
			boolean aube = !this.faisaitJour && this.world.isDaytime();
			this.faisaitJour = this.world.isDaytime();
			if (!this.world.isRemote() && this.getAttackTarget() instanceof PlayerEntity && this.getRevengeTarget() == null && !this.isTamed()
					&& !this.deFenrir() && !this.isBeingRidden() && (aube || this.montrePoisson((PlayerEntity) this.getAttackTarget())))
				this.setAttackTarget(null); // le lever du jour ou un poisson tendu le calme
		}

		/** Appele par le hurlement de Fenrir : il se bat a ses cotes et ne s'apprivoise pas. */
		public static final String DE_FENRIR = "loup_de_fenrir";

		public boolean deFenrir() {
			return this.getPersistentData().getBoolean(DE_FENRIR);
		}

		private boolean montrePoisson(PlayerEntity p) {
			return this.isBreedingItem(p.getHeldItemMainhand()) || this.isBreedingItem(p.getHeldItemOffhand());
		}

		/**
		 * Sauvage, il attaque les joueurs la nuit, sauf celui qui lui tend un poisson.
		 * Monte par un kobold, il suit l'humeur de son cavalier ; appele par Fenrir, il attaque toujours.
		 */
		private boolean chasse(LivingEntity e) {
			if (this.isTamed() || !(e instanceof PlayerEntity) || this.world.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL)
				return false;
			for (Entity c : this.getPassengers())
				if (c instanceof KoboldEntity)
					return ((KoboldEntity) c).sauvage() && !KoboldEntity.porteLeCoeur(e);
			return this.deFenrir() || !this.world.isDaytime() && !this.montrePoisson((PlayerEntity) e);
		}

		/** Un cavalier kobold s'assied sur son dos ; son maitre aussi, un peu plus en arriere, derriere la criniere. */
		@Override
		public double getMountedYOffset() {
			return Conduite.cavalier(this) != null ? 3.0D - Conduite.ASSISE : 3.4D;
		}

		@Override
		public void updatePassenger(Entity passager) {
			if (passager instanceof PlayerEntity && this.isPassenger(passager))
				Conduite.asseoir(this, this.renderYawOffset, passager, 0.5);
			else
				super.updatePassenger(passager);
		}

		@Override
		public Entity getControllingPassenger() {
			return Conduite.cavalier(this);
		}

		@Override
		public boolean canBeSteered() {
			return Conduite.cavalier(this) != null;
		}

		/** Monte, il galope ou regarde son maitre ; sa gueule continue de mordre ce qui les menace. */
		@Override
		public void travel(net.minecraft.util.math.vector.Vector3d mouvement) {
			PlayerEntity c = Conduite.cavalier(this);
			if (this.isAlive() && c != null) {
				mouvement = Conduite.pas(this, c, mouvement, 1.15, 0.75);
				if (mouvement == null)
					return;
			}
			super.travel(mouvement);
		}

		@Override
		public IPacket<?> createSpawnPacket() {
			return NetworkHooks.getEntitySpawningPacket(this);
		}

		/** Couche sur ordre de son maitre (accroupi + clic droit). */
		public boolean couche() {
			return this.getPersistentData().getBoolean("mob_accroupi");
		}

		private void coucher(boolean c) {
			this.getPersistentData().putBoolean("mob_accroupi", c);
			this.setSneaking(c);
			if (c) {
				this.navigator.clearPath();
				this.setAttackTarget(null);
			}
		}

		@Override
		protected void registerGoals() {
			this.goalSelector.addGoal(0, new SwimGoal(this));
			this.goalSelector.addGoal(1, new Goal() {
				{
					this.setMutexFlags(java.util.EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
				}

				@Override
				public boolean shouldExecute() {
					return CustomEntity.this.isTamed() && CustomEntity.this.couche();
				}
			});
			this.goalSelector.addGoal(2, new net.mcreator.lemopemod.outils.MeleeSur(this, 1.3, true) {
				@Override
				protected double getAttackReachSqr(LivingEntity entity) {
					return 3.4 * 3.4; // la gueule est loin devant le centre du corps
				}
			});
			this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.3, 8F, 3F, false));
			this.goalSelector.addGoal(4, new BreedGoal(this, 1));
			this.goalSelector.addGoal(5, new RandomWalkingGoal(this, 1));
			this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 8F));
			this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
			this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this) {
				@Override
				public boolean shouldExecute() {
					return !CustomEntity.this.couche() && super.shouldExecute();
				}
			});
			this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this) {
				@Override
				public boolean shouldExecute() {
					return !CustomEntity.this.couche() && super.shouldExecute();
				}
			});
			this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setCallsForHelp());
			this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<MobEntity>(this, MobEntity.class, 5, true, false, this::menaceLeMaitre));
			this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<PlayerEntity>(this, PlayerEntity.class, 10, true, false, this::chasse));
		}

		/** Un monstre s'en prend a son maitre (ou a lui) : il n'attend pas le premier coup. */
		private boolean menaceLeMaitre(LivingEntity e) {
			if (!this.isTamed() || this.couche() || !(e instanceof MobEntity))
				return false;
			LivingEntity vise = ((MobEntity) e).getAttackTarget();
			return vise != null && (vise == this || vise == this.getOwner()) && this.shouldAttackEntity(e, vise);
		}

		/** Ni les creepers, ni les compagnons de son maitre. */
		@Override
		public boolean shouldAttackEntity(LivingEntity cible, LivingEntity maitre) {
			if (cible instanceof CreeperEntity)
				return false;
			return !(cible instanceof TameableEntity) || !((TameableEntity) cible).isTamed() || ((TameableEntity) cible).getOwner() != this.getOwner();
		}

		/** Apprivoise, il est mieux nourri : deux fois plus de vie, et il mord plus fort. */
		@Override
		public void setTamed(boolean tamed) {
			super.setTamed(tamed);
			this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(tamed ? 80 : 40);
			this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(tamed ? 10 : 6);
			this.getAttribute(Attributes.ARMOR).setBaseValue(tamed ? 8 : 0);
			if (tamed)
				this.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(24);
		}

		@Override
		public CreatureAttribute getCreatureAttribute() {
			return CreatureAttribute.UNDEFINED;
		}

		@Override
		public net.minecraft.util.SoundEvent getAmbientSound() {
			return (net.minecraft.util.SoundEvent) ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.wolf.ambient"));
		}

		@Override
		protected float getSoundPitch() {
			return (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 0.9F;
		}

		@Override
		public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
			return (net.minecraft.util.SoundEvent) ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.wolf.hurt"));
		}

		@Override
		public net.minecraft.util.SoundEvent getDeathSound() {
			return (net.minecraft.util.SoundEvent) ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.wolf.death"));
		}

		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			if (source == DamageSource.FALL)
				return false;
			if (!this.world.isRemote() && this.couche() && source.getTrueSource() instanceof LivingEntity)
				this.coucher(false); // il se releve pour se defendre
			return super.attackEntityFrom(source, amount);
		}

		private static boolean viande(ItemStack s) {
			return s.isFood() && s.getItem().getFood().isMeat();
		}

		@Override
		public ActionResultType func_230254_b_(PlayerEntity p, Hand main) {
			ItemStack s = p.getHeldItem(main);
			boolean client = this.world.isRemote();
			if (!this.isTamed()) {
				if (!this.isBreedingItem(s) || this.deFenrir())
					return super.func_230254_b_(p, main);
				if (!client) {
					this.consumeItemFromStack(p, s);
					this.enablePersistence();
					if (this.rand.nextInt(3) == 0 && !net.minecraftforge.event.ForgeEventFactory.onAnimalTame(this, p)) {
						this.setTamedBy(p);
						this.setHealth(this.getMaxHealth());
						this.setRevengeTarget(null);
						this.setAttackTarget(null);
						this.coucher(false);
						this.world.setEntityState(this, (byte) 7);
						dire(p, "Il est à toi : il te suit et se bat pour toi. Main vide : monter. Accroupi + clic droit : couché ou debout. Viande ou poisson : le soigner.");
					} else
						this.world.setEntityState(this, (byte) 6);
				}
				return ActionResultType.func_233537_a_(client);
			}
			if (!this.isOwner(p) || main != Hand.MAIN_HAND)
				return super.func_230254_b_(p, main);
			if ((viande(s) || this.isBreedingItem(s)) && this.getHealth() < this.getMaxHealth()) {
				if (!client) {
					this.heal(s.getItem().getFood().getHealing() * 2);
					this.consumeItemFromStack(p, s);
				}
				return ActionResultType.func_233537_a_(client);
			}
			if (this.isBreedingItem(s))
				return super.func_230254_b_(p, main);
			if (!client && s.isEmpty() && !p.isSecondaryUseActive() && !this.isChild()) {
				if (!this.isBeingRidden()) {
					this.coucher(false);
					this.getNavigator().clearPath();
					p.rotationYaw = this.rotationYaw;
					p.startRiding(this);
				}
			} else if (!client) {
				this.coucher(!this.couche());
				dire(p, this.couche() ? "Il se couche et t'attend ici." : "Il te suit.");
			}
			return ActionResultType.func_233537_a_(client);
		}

		private static void dire(PlayerEntity p, String texte) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.AQUA + texte), true);
		}

		@Override
		public AgeableEntity func_241840_a(ServerWorld serverWorld, AgeableEntity ageable) {
			CustomEntity retval = (CustomEntity) entity.create(serverWorld);
			retval.onInitialSpawn(serverWorld, serverWorld.getDifficultyForLocation(new BlockPos(retval.getPosition())), SpawnReason.BREEDING,
					(ILivingEntityData) null, (CompoundNBT) null);
			if (this.isTamed() && this.getOwnerId() != null) {
				retval.setTamed(true);
				retval.setOwnerId(this.getOwnerId());
				retval.enablePersistence();
			}
			return retval;
		}

		@Override
		public boolean isBreedingItem(ItemStack stack) {
			if (stack == null)
				return false;
			if (Items.COD == stack.getItem())
				return true;
			if (Items.SALMON == stack.getItem())
				return true;
			return false;
		}

		private <E extends IAnimatable> PlayState movementPredicate(AnimationEvent<E> event) {
			String nom;
			if (this.getHealth() <= 0)
				nom = "death";
			else if (this.isInWaterOrBubbleColumn())
				nom = "swim";
			else if (event.isMoving())
				nom = this.isSprinting() ? "sprint" : "walk";
			else
				nom = this.isSneaking() ? "sneak" : "idle";
			event.getController().setAnimation(
					new AnimationBuilder().addAnimation(nom, nom.equals("death") ? EDefaultLoopTypes.HOLD_ON_LAST_FRAME : EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}

		private <E extends IAnimatable> PlayState attackingPredicate(AnimationEvent<E> event) {
			if (this.dead || this.getHealth() <= 0)
				return PlayState.STOP;
			if (getSwingProgress(event.getPartialTick()) > 0f && !this.swinging) {
				this.swinging = true;
				this.lastSwing = world.getGameTime();
			}
			if (this.swinging && this.lastSwing + 15L <= world.getGameTime()) {
				this.swinging = false;
			}
			if (this.swinging && event.getController().getAnimationState().equals(software.bernie.geckolib3.core.AnimationState.Stopped)) {
				event.getController().markNeedsReload();
				event.getController().setAnimation(new AnimationBuilder().addAnimation("attack", EDefaultLoopTypes.PLAY_ONCE));
				return PlayState.CONTINUE;
			}
			return PlayState.CONTINUE;
		}

		private <E extends IAnimatable> PlayState procedurePredicate(AnimationEvent<E> event) {
			if (!(this.animationprocedure.equals("empty"))
					&& event.getController().getAnimationState().equals(software.bernie.geckolib3.core.AnimationState.Stopped)) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation(this.animationprocedure, EDefaultLoopTypes.PLAY_ONCE));
				if (event.getController().getAnimationState().equals(software.bernie.geckolib3.core.AnimationState.Stopped)) {
					this.animationprocedure = "empty";
					event.getController().markNeedsReload();
				}
			}
			return PlayState.CONTINUE;
		}

		@Override
		public void registerControllers(AnimationData data) {
			data.addAnimationController(new AnimationController<>(this, "movement", 4, this::movementPredicate));
			data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 4, this::attackingPredicate));
			data.addAnimationController(new AnimationController<>(this, "procedure", 4, this::procedurePredicate));
		}

		@Override
		public AnimationFactory getFactory() {
			return this.factory;
		}
	}
}
