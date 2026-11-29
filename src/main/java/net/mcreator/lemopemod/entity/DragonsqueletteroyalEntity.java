package net.mcreator.lemopemod.entity;

import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.network.FMLPlayMessages;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Dragon Squelette Royal : nouvelle version du Dragon Squelette (modele GeckoLib).
 * Il se bat exactement comme l'ancien (il en herite), seul l'aspect change.
 * L'ancien dragon reste dans le jeu pour pouvoir comparer.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class DragonsqueletteroyalEntity extends Lemopemodv2ModElements.ModElement {
	public static EntityType entity = (EntityType.Builder.<RoyalEntity>create(RoyalEntity::new, EntityClassification.MONSTER)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(3).setCustomClientFactory(RoyalEntity::new).immuneToFire()
			.size(7f, 3f)).build("dragonsqueletteroyal").setRegistryName("dragonsqueletteroyal");

	public DragonsqueletteroyalEntity(Lemopemodv2ModElements instance) {
		super(instance, 1140);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EntityAttributesRegisterHandler());
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
		elements.items.add(() -> new SpawnEggItem(entity, 0x2a2233, 0x5cffd8, new Item.Properties().group(SquelettetabsItemGroup.tab))
				.setRegistryName("dragonsqueletteroyal_spawn_egg"));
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
			ammma = ammma.createMutableAttribute(Attributes.MAX_HEALTH, 900);
			ammma = ammma.createMutableAttribute(Attributes.ARMOR, 0);
			ammma = ammma.createMutableAttribute(Attributes.ATTACK_DAMAGE, 0);
			ammma = ammma.createMutableAttribute(Attributes.FOLLOW_RANGE, 32);
			event.put(entity, ammma.create());
		}
	}

	public static class RoyalEntity extends DragonsqueletteEntity.CustomEntity {
		/** Signal envoye au client quand le dragon crache son souffle. */
		private static final byte SOUFFLE = 70;
		private int souffle;
		private boolean frappe;
		private long debutFrappe;

		public RoyalEntity(FMLPlayMessages.SpawnEntity packet, World world) {
			this(entity, world);
		}

		@SuppressWarnings({"unchecked", "rawtypes"})
		public RoyalEntity(EntityType type, World world) {
			super(type, world);
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity target, float flval) {
			super.attackEntityWithRangedAttack(target, flval);
			this.world.setEntityState(this, SOUFFLE);
		}

		@Override
		public void handleStatusUpdate(byte id) {
			if (id == SOUFFLE)
				this.souffle = 40;
			else
				super.handleStatusUpdate(id);
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.souffle > 0)
				this.souffle--;
		}

		/** La mort dure 3 secondes pour laisser jouer l'animation d'effondrement. */
		@Override
		protected void onDeathUpdate() {
			++this.deathTime;
			if (this.deathTime == 60) {
				this.remove();
				for (int i = 0; i < 40; ++i) {
					double dx = this.rand.nextGaussian() * 0.05, dy = this.rand.nextGaussian() * 0.05, dz = this.rand.nextGaussian() * 0.05;
					this.world.addParticle(ParticleTypes.SOUL, this.getPosXRandom(1.0D), this.getPosYRandom(), this.getPosZRandom(1.0D), dx, dy, dz);
				}
			}
		}

		private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
			if (this.dead || this.getHealth() <= 0) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
				return PlayState.CONTINUE;
			}
			if (!this.onGround && !this.isInWater()) {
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
			if (!this.frappe)
				return PlayState.STOP;
			return PlayState.CONTINUE;
		}

		private <E extends IAnimatable> PlayState souffle(AnimationEvent<E> event) {
			if (this.dead || this.souffle <= 0) {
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
	}
}
