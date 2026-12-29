package net.mcreator.lemopemod.village;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.itemgroup.Onglets;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Les habitants de la cite du joueur. Leur corps n'est pas sauvegarde (voir Habitant). */
@Lemopemodv2ModElements.ModElement.Tag
public class VillageModule extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<HabitantEntity> habitant = type();

	private static EntityType<HabitantEntity> type() {
		EntityType<HabitantEntity> t = EntityType.Builder.<HabitantEntity>create(HabitantEntity::new, EntityClassification.MISC).setTrackingRange(96).setUpdateInterval(3)
				.setShouldReceiveVelocityUpdates(true).disableSerialization().size(0.6F, 1.8F).build("habitant");
		t.setRegistryName("habitant");
		return t;
	}

	/** Le scarabee de bat du Comptoir caravanier, jamais sauvegarde. */
	public static final EntityType<BeteCaravane> bete = bete();

	private static EntityType<BeteCaravane> bete() {
		EntityType<BeteCaravane> t = EntityType.Builder.<BeteCaravane>create(BeteCaravane::new, EntityClassification.MISC).setTrackingRange(96).setUpdateInterval(3)
				.setShouldReceiveVelocityUpdates(true).disableSerialization().size(1.4F, 1.4F).build("bete_caravane");
		t.setRegistryName("bete_caravane");
		return t;
	}

	public static net.minecraft.block.Block reverbere;

	public VillageModule(Lemopemodv2ModElements instance) {
		super(instance, 9760);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> reverbere = new Reverbere());
		elements.items.add(() -> new Reverbere.Objet(reverbere));
		elements.entities.add(() -> habitant);
		elements.entities.add(() -> bete);
		// un oeuf pour regarder les Aubains en creatif (voir HabitantEntity, « en vitrine »)
		elements.items.add(() -> new SpawnEggItem(habitant, 0x2E5A3C, 0xE0A83C, new Item.Properties().group(Onglets.AVENTURE)).setRegistryName("habitant_spawn_egg"));
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(habitant, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.5).createMutableAttribute(Attributes.MAX_HEALTH, 20)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 64).create());
			event.put(bete, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.25).createMutableAttribute(Attributes.MAX_HEALTH, 70)
					.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1).createMutableAttribute(Attributes.FOLLOW_RANGE, 48).create());
		}
	}
}
