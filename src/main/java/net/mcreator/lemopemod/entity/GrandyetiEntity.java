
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

import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.World;
import net.minecraft.world.BossInfo;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.network.IPacket;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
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
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureAttribute;

import net.mcreator.lemopemod.itemgroup.ClanKoboldsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.stream.Stream;
import java.util.Map;
import java.util.HashMap;
import java.util.AbstractMap;

@Lemopemodv2ModElements.ModElement.Tag
public class GrandyetiEntity extends Lemopemodv2ModElements.ModElement {
	public static EntityType entity = (EntityType.Builder.<CustomEntity>create(CustomEntity::new, EntityClassification.MONSTER)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(CustomEntity::new)
			.size(2.8f, 4.4f)).build("grandyeti").setRegistryName("grandyeti");

	public GrandyetiEntity(Lemopemodv2ModElements instance) {
		super(instance, 9203);
		FMLJavaModLoadingContext.get().getModEventBus().register(new GrandyetiGeckolibEntity());
		FMLJavaModLoadingContext.get().getModEventBus().register(new EntityAttributesRegisterHandler());
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
		elements.items.add(() -> new SpawnEggItem(entity, 0xE8F0FA, 0x5AC8F0, new Item.Properties().group(ClanKoboldsItemGroup.tab))
				.setRegistryName("grandyeti_spawn_egg"));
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
			ammma = ammma.createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.24);
			ammma = ammma.createMutableAttribute(Attributes.MAX_HEALTH, 600);
			ammma = ammma.createMutableAttribute(Attributes.ARMOR, 6);
			ammma = ammma.createMutableAttribute(Attributes.ATTACK_DAMAGE, 13);
			ammma = ammma.createMutableAttribute(Attributes.FOLLOW_RANGE, 24);
			ammma = ammma.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 10);
			event.put(entity, ammma.create());
		}
	}

	public static class CustomEntity extends MonsterEntity implements IAnimatable {
		private AnimationFactory factory = new AnimationFactory(this);
		public String animationprocedure = "empty";

		public CustomEntity(FMLPlayMessages.SpawnEntity packet, World world) {
			this(entity, world);
		}

		public CustomEntity(EntityType<CustomEntity> type, World world) {
			super(type, world);
			experienceValue = 200;
			setNoAI(false);
			enablePersistence();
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
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(1, new net.mcreator.lemopemod.outils.MeleeSur(this, 1.2, true) {
				@Override
				protected double getAttackReachSqr(LivingEntity entity) {
					return (double) (4.0 + entity.getWidth() * entity.getWidth());
				}
			});
			this.goalSelector.addGoal(2, new RandomWalkingGoal(this, 1));
			this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
			this.goalSelector.addGoal(4, new LookRandomlyGoal(this));
			this.goalSelector.addGoal(5, new SwimGoal(this));
			this.targetSelector.addGoal(6, new NearestAttackableTargetGoal(this, PlayerEntity.class, false, false));
		}

		@Override
		public boolean canDespawn(double distanceToClosestPlayer) {
			return false;
		}

		@Override
		public net.minecraft.util.SoundEvent getAmbientSound() {
			return (net.minecraft.util.SoundEvent) ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.polar_bear.ambient"));
		}

		@Override
		protected float getSoundPitch() {
			return (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 0.5F;
		}

		@Override
		protected float getSoundVolume() {
			return 2.0F;
		}

		@Override
		public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
			return (net.minecraft.util.SoundEvent) ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.polar_bear.hurt"));
		}

		@Override
		public net.minecraft.util.SoundEvent getDeathSound() {
			return (net.minecraft.util.SoundEvent) ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.polar_bear.death"));
		}

		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			if (source == DamageSource.FALL)
				return false;
						if (source == DamageSource.ANVIL)
				return false;
			return super.attackEntityFrom(source, amount);
		}

		@Override
		public void onDeath(DamageSource source) {
			super.onDeath(source);
		}

		@Override
		public void baseTick() {
			super.baseTick();
		}

		@Override
		public boolean isNonBoss() {
			return false;
		}

		private final ServerBossInfo bossInfo = new net.mcreator.lemopemod.equilibre.BarreBoss(this, BossInfo.Color.BLUE, BossInfo.Overlay.PROGRESS);

		@Override
		public void addTrackingPlayer(ServerPlayerEntity player) {
			super.addTrackingPlayer(player);
			this.bossInfo.addPlayer(player);
		}

		@Override
		public void removeTrackingPlayer(ServerPlayerEntity player) {
			super.removeTrackingPlayer(player);
			this.bossInfo.removePlayer(player);
		}

		@Override
		public void updateAITasks() {
			super.updateAITasks();
			this.bossInfo.setPercent(this.getHealth() / this.getMaxHealth());
		}

		/** Attaque speciale en cours (cote client), choisie par LemopeBossMMO avec un setEntityState. */
		private String speciale = "";
		private int specialeFin;
		private boolean frappe;
		private long debutFrappe;

		@Override
		public void handleStatusUpdate(byte id) {
			String nom = net.mcreator.lemopemod.LemopeBossMMO.nomAnimation(id);
			if (nom != null) {
				this.speciale = nom;
				this.specialeFin = this.ticksExisted + net.mcreator.lemopemod.LemopeBossMMO.dureeAnimation(id);
			} else
				super.handleStatusUpdate(id);
		}

		/** La mort dure 3 secondes pour laisser jouer l'animation. */
		@Override
		protected void onDeathUpdate() {
			++this.deathTime;
			if (this.deathTime >= 60) {
				this.remove();
				for (int i = 0; i < 30; ++i)
					this.world.addParticle(net.minecraft.particles.ParticleTypes.ITEM_SNOWBALL, this.getPosXRandom(1.0D), this.getPosYRandom(),
							this.getPosZRandom(1.0D), 0, 0.05, 0);
			}
		}

		private <E extends IAnimatable> PlayState movementPredicate(AnimationEvent<E> event) {
			if (this.dead || this.getHealth() <= 0) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
				return PlayState.CONTINUE;
			}
			if (event.isMoving()) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation("walk", EDefaultLoopTypes.LOOP));
				return PlayState.CONTINUE;
			}
			event.getController().setAnimation(new AnimationBuilder().addAnimation("idle", EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}

		private <E extends IAnimatable> PlayState attackingPredicate(AnimationEvent<E> event) {
			if (this.dead || this.ticksExisted < this.specialeFin)
				return PlayState.STOP;
			if (getSwingProgress(event.getPartialTick()) > 0f && !this.frappe) {
				this.frappe = true;
				this.debutFrappe = world.getGameTime();
				event.getController().markNeedsReload();
				event.getController().setAnimation(new AnimationBuilder().addAnimation("attack", EDefaultLoopTypes.PLAY_ONCE));
			}
			if (this.frappe && this.debutFrappe + 20L <= world.getGameTime())
				this.frappe = false;
			return this.frappe ? PlayState.CONTINUE : PlayState.STOP;
		}

		private String joue = "";

		private <E extends IAnimatable> PlayState procedurePredicate(AnimationEvent<E> event) {
			if (this.dead || this.ticksExisted >= this.specialeFin) {
				this.joue = "";
				event.getController().markNeedsReload();
				return PlayState.STOP;
			}
			if (!this.speciale.equals(this.joue)) {
				this.joue = this.speciale;
				event.getController().markNeedsReload();
			}
			event.getController().setAnimation(new AnimationBuilder().addAnimation(this.speciale, EDefaultLoopTypes.PLAY_ONCE));
			return PlayState.CONTINUE;
		}

		@Override
		public void registerControllers(AnimationData data) {
			data.addAnimationController(new AnimationController<>(this, "movement", 5, this::movementPredicate));
			data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 2, this::attackingPredicate));
			data.addAnimationController(new AnimationController<>(this, "procedure", 2, this::procedurePredicate));
		}

		@Override
		public AnimationFactory getFactory() {
			return this.factory;
		}
	}
}
