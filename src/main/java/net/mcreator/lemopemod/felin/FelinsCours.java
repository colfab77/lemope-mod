package net.mcreator.lemopemod.felin;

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

import net.mcreator.lemopemod.itemgroup.CoursFelinesItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import static net.mcreator.lemopemod.felin.FelinEntity.ONYX;
import static net.mcreator.lemopemod.felin.FelinEntity.ALBATRE;

/**
 * Les deux cours felines rivales (premiere etape : les modeles en jeu, par les oeufs de l'onglet « Cours felines »).
 * Cour d'Onyx : Garde de Suie (tigre noir), Rodeuse (panthere noire), Augure des Cendres (lynx noir),
 * Lame du Serment (tigresse noire, reine de guerre), le Roi-Sombre.
 * Cour d'Albatre : Hallebardier (tigre blanc), Archere de l'Aube (guepard blanc), Oracle de Givre (panthere des neiges),
 * Paladin (lion blanc), la Reine-Pale.
 * A venir : reputation par cour, grades du joueur, cites.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class FelinsCours extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<FelinEntity.Guerrier> onyxGarde = type("felin_onyx_garde",
			(t, w) -> new FelinEntity.Guerrier(t, w, ONYX, 2.6, "attack_marteau"), 0.9F, 2.3F);
	public static final EntityType<FelinEntity.Tireur> onyxRodeuse = type("felin_onyx_rodeuse", (t, w) -> new FelinEntity.Tireur(t, w, ONYX), 0.7F, 2.0F);
	public static final EntityType<FelinEntity.Mystique> onyxAugure = type("felin_onyx_augure", (t, w) -> new FelinEntity.Mystique(t, w, ONYX), 0.7F, 2.0F);
	public static final EntityType<FelinEntity.Guerrier> onyxChevalier = type("felin_onyx_chevalier",
			(t, w) -> new FelinEntity.Guerrier(t, w, ONYX, 2.8, "attack_sabre"), 0.8F, 2.4F);
	public static final EntityType<FelinEntity.Guerrier> onyxRoi = type("felin_onyx_roi",
			(t, w) -> new FelinEntity.Guerrier(t, w, ONYX, 3.0, "attack_marteau"), 1.1F, 2.7F);
	public static final EntityType<FelinEntity.Guerrier> albatreHallebardier = type("felin_albatre_hallebardier",
			(t, w) -> new FelinEntity.Guerrier(t, w, ALBATRE, 3.2, "attack_naginata"), 0.8F, 2.4F);
	public static final EntityType<FelinEntity.Tireur> albatreArchere = type("felin_albatre_archere", (t, w) -> new FelinEntity.Tireur(t, w, ALBATRE), 0.7F,
			2.3F);
	public static final EntityType<FelinEntity.Mystique> albatreOracle = type("felin_albatre_oracle", (t, w) -> new FelinEntity.Mystique(t, w, ALBATRE),
			0.7F, 2.3F);
	public static final EntityType<FelinEntity.Guerrier> albatrePaladin = type("felin_albatre_paladin",
			(t, w) -> new FelinEntity.Guerrier(t, w, ALBATRE, 2.6, "attack"), 0.9F, 2.5F);
	public static final EntityType<FelinEntity.Guerrier> albatreReine = type("felin_albatre_reine",
			(t, w) -> new FelinEntity.Guerrier(t, w, ALBATRE, 3.4, "attack_naginata"), 0.9F, 2.7F);

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64)
				.setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public FelinsCours(Lemopemodv2ModElements instance) {
		super(instance, 9340);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
	}

	@Override
	public void initElements() {
		ajouter(onyxGarde, "felin_onyx_garde", 0x28242C, 0x701A1E);
		ajouter(onyxRodeuse, "felin_onyx_rodeuse", 0x28242C, 0x5C3C26);
		ajouter(onyxAugure, "felin_onyx_augure", 0x28242C, 0xFF6E1E);
		ajouter(onyxChevalier, "felin_onyx_chevalier", 0x28242C, 0xA86E3A);
		ajouter(onyxRoi, "felin_onyx_roi", 0x161418, 0xFF9628);
		ajouter(albatreHallebardier, "felin_albatre_hallebardier", 0xECEAE6, 0x263860);
		ajouter(albatreArchere, "felin_albatre_archere", 0xECEAE6, 0x8C6A40);
		ajouter(albatreOracle, "felin_albatre_oracle", 0xECEAE6, 0x6EDCFF);
		ajouter(albatrePaladin, "felin_albatre_paladin", 0xECEAE6, 0xDEBE70);
		ajouter(albatreReine, "felin_albatre_reine", 0xFFFFFF, 0xDEBE70);
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(CoursFelinesItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	private static class Attributs {
		private static AttributeModifierMap.MutableAttribute base(double vitesse, double vie, double armure, double degats) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			// Onyx : plus de force et d'armure, plus lents ; Albatre : plus rapides, plus d'allonge
			event.put(onyxGarde, base(0.25, 60, 12, 10).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.7).create());
			event.put(onyxRodeuse, base(0.32, 34, 4, 5).create());
			event.put(onyxAugure, base(0.26, 36, 3, 4).create());
			event.put(onyxChevalier, base(0.28, 80, 14, 12).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.6).create());
			event.put(onyxRoi, base(0.26, 260, 18, 18).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(albatreHallebardier, base(0.29, 48, 9, 8).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.4).create());
			event.put(albatreArchere, base(0.34, 30, 3, 4).createMutableAttribute(Attributes.FOLLOW_RANGE, 52).create());
			event.put(albatreOracle, base(0.27, 38, 4, 4).create());
			event.put(albatrePaladin, base(0.30, 76, 13, 11).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.6).create());
			event.put(albatreReine, base(0.29, 240, 14, 16).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
		}
	}
}
