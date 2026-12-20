package net.mcreator.lemopemod.elfe;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.itemgroup.ElfesSylveItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Les elfes de la Sylve et leurs biches.
 * Sentinelle des Sylves (archere), Gardien des Ronces, Semeuse (druidesse de la plante), Chevalier-Cerf (sur sa biche),
 * la Dame de la Sylve (souveraine). Oeufs dans l'onglet « Elfes de la Sylve ».
 * Ils n'apparaissent plus seuls dans le monde normal (les créatures du mod vivent dans la dimension du mod) :
 * En attendant la Forêt d'Argentfeuille (biomes.md), on ne les obtient que par les oeufs.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class ElfesSylve extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<ElfeEntity.Sentinelle> sentinelle = type("elfe_sentinelle", ElfeEntity.Sentinelle::new, 0.6F, 2.0F);
	public static final EntityType<ElfeEntity.Gardien> gardien = type("elfe_gardien", ElfeEntity.Gardien::new, 0.7F, 2.1F);
	public static final EntityType<ElfeEntity.Semeuse> semeuse = type("elfe_semeuse", ElfeEntity.Semeuse::new, 0.6F, 2.0F);
	public static final EntityType<ElfeEntity.Chevalier> chevalier = type("elfe_chevalier", ElfeEntity.Chevalier::new, 0.7F, 2.1F);
	public static final EntityType<ElfeEntity.Dame> dame = type("elfe_dame", ElfeEntity.Dame::new, 0.7F, 2.4F);
	public static final EntityType<BicheSylve> biche = type("biche_sylve", BicheSylve::new, 1.1F, 2.3F);

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64)
				.setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public ElfesSylve(Lemopemodv2ModElements instance) {
		super(instance, 9420);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
	}

	@Override
	public void initElements() {
		ajouter(sentinelle, "elfe_sentinelle", 0x78C454, 0x8C6A40);
		ajouter(gardien, "elfe_gardien", 0x624C38, 0x78C454);
		ajouter(semeuse, "elfe_semeuse", 0xE8F0DE, 0xFAAAC8);
		ajouter(chevalier, "elfe_chevalier", 0xCED6CE, 0xD6C4A0);
		ajouter(dame, "elfe_dame", 0xE8F0DE, 0xAAFFAA);
		ajouter(biche, "biche_sylve", 0xBE804C, 0xF8EEDE);
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(ElfesSylveItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	// Plus d'apparition naturelle dans le monde normal : les créatures du mod
	// ne vivent que dans la dimension du mod (future Forêt d'Argentfeuille).

	@Override
	public void init(FMLCommonSetupEvent event) {
		placer(sentinelle);
		placer(gardien);
		placer(semeuse);
		placer(chevalier);
		placer(biche);
		// la Dame est tres rare : encore une chance sur 4
		EntitySpawnPlacementRegistry.register(dame, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(tt, w, r, p, rnd) -> rnd.nextInt(4) == 0 && MobEntity.canSpawnOn(tt, w, r, p, rnd));
	}

	/** De jour comme de nuit, sur l'herbe des bois. */
	private static <T extends MonsterEntity> void placer(EntityType<T> t) {
		EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				MobEntity::canSpawnOn);
	}

	private static class Attributs {
		private static AttributeModifierMap.MutableAttribute base(double vitesse, double vie, double armure, double degats) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			// agiles et rapides, peu d'armure (sauf le gardien et le chevalier)
			event.put(sentinelle, base(0.33, 26, 2, 4).createMutableAttribute(Attributes.FOLLOW_RANGE, 48).create());
			event.put(gardien, base(0.3, 44, 9, 7).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.5).create());
			event.put(semeuse, base(0.3, 30, 2, 3).create());
			event.put(chevalier, base(0.31, 60, 12, 9).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.5).create());
			event.put(dame, base(0.3, 200, 10, 10).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(biche, MontureTribu.attributs(0.34, 34, 2, 4).createMutableAttribute(Attributes.FOLLOW_RANGE, 24).create());
		}
	}
}
