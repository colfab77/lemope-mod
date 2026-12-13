package net.mcreator.lemopemod.entity;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.itemgroup.PierresMagiquesItemGroup;
import net.mcreator.lemopemod.compagnon.Aetheria;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Enregistrement d'Aetheria, l'Automate Royale (le compagnon lui-meme est dans compagnon/Aetheria.java). */
@Lemopemodv2ModElements.ModElement.Tag
public class AetheriaEntity extends Lemopemodv2ModElements.ModElement {
	public static EntityType<Aetheria> entity = (EntityType.Builder.<Aetheria>create(Aetheria::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(Aetheria::new)
			.size(0.6f, 1.9f)).build("aetheria");

	static {
		entity.setRegistryName("aetheria");
	}

	public AetheriaEntity(Lemopemodv2ModElements instance) {
		super(instance, 1129);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
		elements.items.add(() -> new SpawnEggItem(entity, 0xEDEBE6, 0xC27040, new Item.Properties().group(PierresMagiquesItemGroup.tab))
				.setRegistryName("aetheria_spawn_egg"));
	}

	private static class Attributs {
		@SubscribeEvent
		public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
			event.put(entity, Aetheria.attributs().create());
		}
	}
}
