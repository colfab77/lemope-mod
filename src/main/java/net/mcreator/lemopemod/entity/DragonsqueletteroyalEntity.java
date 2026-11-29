package net.mcreator.lemopemod.entity;

import net.minecraftforge.fml.network.FMLPlayMessages;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.world.World;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Ancien nom du nouveau dragon pendant la comparaison. Le Dragon Squelette utilise maintenant
 * le nouveau modele ; cette entite est gardee pour ne pas casser les mondes ou elle existe deja.
 * Elle se comporte exactement comme le Dragon Squelette.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class DragonsqueletteroyalEntity extends Lemopemodv2ModElements.ModElement {
	public static EntityType entity = (EntityType.Builder.<RoyalEntity>create(RoyalEntity::new, EntityClassification.MONSTER)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).setCustomClientFactory(RoyalEntity::new).immuneToFire()
			.size(8.5f, 6f)).build("dragonsqueletteroyal").setRegistryName("dragonsqueletteroyal");

	public DragonsqueletteroyalEntity(Lemopemodv2ModElements instance) {
		super(instance, 1140);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EntityAttributesRegisterHandler());
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
	}

	private static class EntityAttributesRegisterHandler {
		@SubscribeEvent
		public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
			event.put(entity, DragonsqueletteEntity.attributs().create());
		}
	}

	public static class RoyalEntity extends DragonsqueletteEntity.CustomEntity {
		public RoyalEntity(FMLPlayMessages.SpawnEntity packet, World world) {
			this(entity, world);
		}

		@SuppressWarnings({"unchecked", "rawtypes"})
		public RoyalEntity(EntityType type, World world) {
			super(type, world);
		}
	}
}
