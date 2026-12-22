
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
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.RandomWalkingGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.Pose;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.block.material.Material;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.itemgroup.MajbiomeItemGroup;
import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;
import net.mcreator.lemopemod.nord.PasLourd;
import net.mcreator.lemopemod.nord.ActionAnimee;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class HippodesableEntity extends Lemopemodv2ModElements.ModElement {
	public static EntityType entity = (EntityType.Builder.<CustomEntity>create(CustomEntity::new, EntityClassification.MONSTER)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(CustomEntity::new)
			.size(4.0f, 3.2f)).build("hippodesable").setRegistryName("hippodesable");

	public HippodesableEntity(Lemopemodv2ModElements instance) {
		super(instance, 1056);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EntityAttributesRegisterHandler());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
		elements.items.add(() -> new SpawnEggItem(entity, -6711040, -10066432, new Item.Properties().group(CreaturesItemGroup.tab))
				.setRegistryName("hippodesable_spawn_egg"));
	}

	@SubscribeEvent
	public void addFeatureToBiomes(BiomeLoadingEvent event) {
		boolean biomeCriteria = false;
		if (new ResourceLocation("lemopemodv2:le_desertde_braises_blanches").equals(event.getName()))
			biomeCriteria = true;
		if (new ResourceLocation("lemopemodv2:le_lacdela_desolation").equals(event.getName()))
			biomeCriteria = true;
		if (new ResourceLocation("lemopemodv2:les_terres_de_secheresse").equals(event.getName()))
			biomeCriteria = true;
		if (!biomeCriteria)
			return;
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(entity, 5, 1, 1));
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
			ammma = ammma.createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.2);
			ammma = ammma.createMutableAttribute(Attributes.MAX_HEALTH, 150);
			ammma = ammma.createMutableAttribute(Attributes.ARMOR, 8);
			ammma = ammma.createMutableAttribute(Attributes.ATTACK_DAMAGE, 12);
			ammma = ammma.createMutableAttribute(Attributes.FOLLOW_RANGE, 24);
			ammma = ammma.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.9);
			event.put(entity, ammma.create());
		}
	}

	public static class CustomEntity extends MonsterEntity implements IAnimatable {
		private AnimationFactory factory = new AnimationFactory(this);
		public String animationprocedure = "empty";
		private boolean swinging;
		private long lastSwing;

		/** Enfoui dans le sable : seuls ses yeux, ses cornes et la ruine de son dos depassent. */
		private static final DataParameter<Boolean> ENFOUI = EntityDataManager.createKey(CustomEntity.class, DataSerializers.BOOLEAN);
		private static final byte SURGIT = 60;
		private final ActionAnimee action = new ActionAnimee();
		private int calme;

		public CustomEntity(FMLPlayMessages.SpawnEntity packet, World world) {
			this(entity, world);
		}

		public CustomEntity(EntityType<CustomEntity> type, World world) {
			super(type, world);
			experienceValue = 40;
			setNoAI(false);
			this.stepHeight = 1.2F;
			this.moveController = new PasLourd(this, 6F, 3.6);
		}

		@Override
		public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
			return net.mcreator.lemopemod.outils.Cadrage.large(this);
		}

		@Override
		public IPacket<?> createSpawnPacket() {
			return NetworkHooks.getEntitySpawningPacket(this);
		}

		@Override
		protected void registerData() {
			super.registerData();
			this.dataManager.register(ENFOUI, false);
		}

		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			nbt.putBoolean("Enfoui", this.estEnfoui());
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			this.dataManager.set(ENFOUI, nbt.getBoolean("Enfoui"));
		}

		public boolean estEnfoui() {
			return this.dataManager.get(ENFOUI);
		}

		@Override
		public void notifyDataManagerChange(DataParameter<?> cle) {
			if (ENFOUI.equals(cle))
				this.recalculateSize();
			super.notifyDataManagerChange(cle);
		}

		@Override
		public EntitySize getSize(Pose pose) {
			return this.estEnfoui() ? EntitySize.flexible(4.0F, 0.9F) : super.getSize(pose);
		}

		@Override
		public boolean canBePushed() {
			return !this.estEnfoui() && super.canBePushed();
		}

		private BlockState sol() {
			return this.world.getBlockState(new BlockPos(this.getPosX(), this.getPosY() - 0.4, this.getPosZ()));
		}

		private boolean surSable() {
			return this.isOnGround() && !this.isInWater() && sol().getMaterial() == Material.SAND;
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote())
				return;
			boolean tranquille = this.getAttackTarget() == null && this.hurtTime == 0 && surSable();
			if (this.estEnfoui()) {
				this.navigator.clearPath();
				if (!tranquille || this.rand.nextInt(2400) == 0)
					surgir();
			} else if (tranquille && this.navigator.noPath()) {
				if (++this.calme > 80) {
					this.calme = 0;
					this.dataManager.set(ENFOUI, true);
					this.playSound(SoundEvents.BLOCK_SAND_BREAK, 1.5F, 0.5F);
				}
			} else
				this.calme = 0;
		}

		/** Il jaillit du sable : ceux qui sont tout pres sont mordus et projetes en l'air. */
		private void surgir() {
			this.calme = -200;
			this.dataManager.set(ENFOUI, false);
			this.world.setEntityState(this, SURGIT);
			this.playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 2.0F, 0.6F);
			this.playSound(SoundEvents.BLOCK_SAND_BREAK, 2.0F, 0.5F);
			if (this.getAttackTarget() == null)
				return;
			for (PlayerEntity p : this.world.getEntitiesWithinAABB(PlayerEntity.class, this.getBoundingBox().grow(3.0, 2.0, 3.0))) {
				if (p.isSpectator() || p.isCreative())
					continue;
				if (p.attackEntityFrom(DamageSource.causeMobDamage(this), 8.0F)) {
					p.setMotion(p.getMotion().add(0, 0.7, 0));
					p.velocityChanged = true;
				}
			}
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void handleStatusUpdate(byte id) {
			if (id != SURGIT) {
				super.handleStatusUpdate(id);
				return;
			}
			this.action.lancer("surgit", 26, this.ticksExisted);
			BlockState sol = sol();
			if (sol.getMaterial() == Material.AIR)
				return;
			for (int i = 0; i < 90; i++)
				this.world.addParticle(new BlockParticleData(ParticleTypes.BLOCK, sol), this.getPosX() + (this.rand.nextDouble() - 0.5) * 6,
						this.getPosY() + 0.2 + this.rand.nextDouble(), this.getPosZ() + (this.rand.nextDouble() - 0.5) * 6, 0, 0.4, 0);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(1, new net.mcreator.lemopemod.outils.MeleeSur(this, 1.2, false) {
				@Override
				protected double getAttackReachSqr(LivingEntity entity) {
					return 5.0 * 5.0; // la gueule est loin devant le centre du corps
				}
			});
			this.goalSelector.addGoal(2, new RandomWalkingGoal(this, 1) {
				@Override
				public boolean shouldExecute() {
					return !CustomEntity.this.estEnfoui() && super.shouldExecute();
				}
			});
			this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
			this.goalSelector.addGoal(4, new LookRandomlyGoal(this) {
				@Override
				public boolean shouldExecute() {
					return !CustomEntity.this.estEnfoui() && CustomEntity.this.rand.nextInt(6) == 0 && super.shouldExecute();
				}
			});
			this.goalSelector.addGoal(5, new SwimGoal(this));
			this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<PlayerEntity>(this, PlayerEntity.class, 5, true, false,
					p -> CustomEntity.this.getDistanceSq(p) < (CustomEntity.this.estEnfoui() ? 7.0 * 7.0 : 20.0 * 20.0)));
		}

		@Override
		public CreatureAttribute getCreatureAttribute() {
			return CreatureAttribute.UNDEFINED;
		}

		@Override
		public net.minecraft.util.SoundEvent getAmbientSound() {
			return (net.minecraft.util.SoundEvent) ForgeRegistries.SOUND_EVENTS.getValue(
					new ResourceLocation(this.estEnfoui() ? "block.sand.step" : "entity.hoglin.ambient"));
		}

		@Override
		protected float getSoundPitch() {
			return (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 0.6F;
		}

		@Override
		public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
			return (net.minecraft.util.SoundEvent) ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.hoglin.hurt"));
		}

		@Override
		public net.minecraft.util.SoundEvent getDeathSound() {
			return (net.minecraft.util.SoundEvent) ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.hoglin.death"));
		}

		private <E extends IAnimatable> PlayState movementPredicate(AnimationEvent<E> event) {
			String nom;
			if (this.getHealth() <= 0)
				nom = "death";
			else if (this.estEnfoui())
				nom = "sleep";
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

		private <E extends IAnimatable> PlayState actionPredicate(AnimationEvent<E> event) {
			return this.action.jouer(event, this.ticksExisted);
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
			data.addAnimationController(new AnimationController<>(this, "action", 0, this::actionPredicate));
			data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 4, this::attackingPredicate));
			data.addAnimationController(new AnimationController<>(this, "procedure", 4, this::procedurePredicate));
		}

		@Override
		public AnimationFactory getFactory() {
			return this.factory;
		}
	}
}
