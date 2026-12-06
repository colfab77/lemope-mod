package net.mcreator.lemopemod.flamboyant;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.itemgroup.TroupeFlamboyanteItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Le peuple des Flamboyants (premiere etape : les modeles en jeu, par les oeufs de l'onglet « Troupe flamboyante »).
 * Danseuse de Braise (cardinal rouge), Duelliste Coq-de-Roche, Menestrel aux Six Brins, Voltigeuse aux Rubans,
 * Charmeuse Masquee, la Diva Ecarlate.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class FlamboyantsTroupe extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<FlamboyantEntity.Danseur> danseuse = type("flamboyant_danseuse",
			(t, w) -> new FlamboyantEntity.Danseur(t, w, 2.8, "attack_tour"), 0.7F, 2.4F);
	public static final EntityType<FlamboyantEntity.Danseur> duelliste = type("flamboyant_duelliste",
			(t, w) -> new FlamboyantEntity.Danseur(t, w, 3.4, "attack_estoc"), 0.7F, 2.5F);
	public static final EntityType<FlamboyantEntity.Musicien> musicien = type("flamboyant_musicien", FlamboyantEntity.Musicien::new, 0.7F, 2.4F);
	public static final EntityType<FlamboyantEntity.Danseur> voltigeuse = type("flamboyant_voltigeuse",
			(t, w) -> new FlamboyantEntity.Danseur(t, w, 3.8, "attack_tour"), 0.7F, 2.4F);
	public static final EntityType<FlamboyantEntity.Charmeuse> charmeuse = type("flamboyant_charmeuse", FlamboyantEntity.Charmeuse::new, 0.7F, 2.5F);
	public static final EntityType<FlamboyantEntity.Danseur> diva = type("flamboyant_diva", (t, w) -> new FlamboyantEntity.Danseur(t, w, 3.2, "attack"),
			0.9F, 2.8F);

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).immuneToFire().setShouldReceiveVelocityUpdates(true)
				.setTrackingRange(64).setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public FlamboyantsTroupe(Lemopemodv2ModElements instance) {
		super(instance, 9345);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
	}

	@Override
	public void initElements() {
		ajouter(danseuse, "flamboyant_danseuse", 0xC81E24, 0x18121A);
		ajouter(duelliste, "flamboyant_duelliste", 0xFA7614, 0xE8B646);
		ajouter(musicien, "flamboyant_musicien", 0x1E1A1E, 0xF0C83C);
		ajouter(voltigeuse, "flamboyant_voltigeuse", 0x241A1E, 0xFAF4E8);
		ajouter(charmeuse, "flamboyant_charmeuse", 0x1C161C, 0xAA0E28);
		ajouter(diva, "flamboyant_diva", 0xC41420, 0xFAD246);
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(TroupeFlamboyanteItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	private static class Attributs {
		private static AttributeModifierMap.MutableAttribute base(double vitesse, double vie, double armure, double degats) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			// peu d'armure (des robes, pas des cuirasses), mais rapides et vifs
			event.put(danseuse, base(0.33, 40, 3, 6).create());
			event.put(duelliste, base(0.34, 46, 5, 9).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.3).create());
			event.put(musicien, base(0.30, 32, 2, 3).create());
			event.put(voltigeuse, base(0.36, 36, 2, 6).create());
			event.put(charmeuse, base(0.30, 34, 2, 4).create());
			event.put(diva, base(0.32, 220, 8, 14).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.8).create());
		}
	}
}
