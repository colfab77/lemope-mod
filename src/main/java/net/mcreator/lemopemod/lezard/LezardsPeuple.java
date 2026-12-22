package net.mcreator.lemopemod.lezard;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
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
import net.mcreator.lemopemod.itemgroup.ClanLezardsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Le peuple des lezards (look inca, maya, azteque) : six rangs, leurs deux montures et l'Hydre du Marais qu'ils venerent.
 * Ils vivent seulement dans la dimension du mod : Lacs de cratere volcanique et Lac de la Desolation.
 * Modeles, textures et animations : outils/lezards/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class LezardsPeuple extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<HommeLezard.Eclaireur> eclaireur = type("lezard_eclaireur", HommeLezard.Eclaireur::new, 0.7F, 1.7F);
	public static final EntityType<HommeLezard.Jaguar> jaguar = type("lezard_jaguar", HommeLezard.Jaguar::new, 0.8F, 1.9F);
	public static final EntityType<HommeLezard.Aigle> aigle = type("lezard_aigle", HommeLezard.Aigle::new, 0.8F, 1.9F);
	public static final EntityType<HommeLezard.Gardien> gardien = type("lezard_gardien", HommeLezard.Gardien::new, 1.2F, 2.4F);
	public static final EntityType<HommeLezard.Pretre> pretre = type("lezard_pretre", HommeLezard.Pretre::new, 0.8F, 1.9F);
	public static final EntityType<HommeLezard.Empereur> empereur = type("lezard_empereur", HommeLezard.Empereur::new, 1.0F, 2.2F);
	public static final EntityType<MontureLezard.LezardDeGuerre> lezardDeGuerre = type("lezard_de_guerre", MontureLezard.LezardDeGuerre::new, 1.5F, 1.4F);
	public static final EntityType<MontureLezard.CrapaudTonnerre> crapaud = type("crapaud_tonnerre", MontureLezard.CrapaudTonnerre::new, 2.4F, 1.9F);
	public static final EntityType<HydreMarais> hydre = type("hydre_du_marais", HydreMarais::new, 4.4F, 5.5F);

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(80)
				.setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public LezardsPeuple(Lemopemodv2ModElements instance) {
		super(instance, 9540);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		ajouter(eclaireur, "lezard_eclaireur", 0x3A8452, 0xE25C28);
		ajouter(jaguar, "lezard_jaguar", 0xB27438, 0x30201C);
		ajouter(aigle, "lezard_aigle", 0x287C8C, 0xE8B448);
		ajouter(gardien, "lezard_gardien", 0x5C683A, 0x808074);
		ajouter(pretre, "lezard_pretre", 0xBE4234, 0xFFC83C);
		ajouter(empereur, "lezard_empereur", 0x3E3A4A, 0x26A8A0);
		ajouter(lezardDeGuerre, "lezard_de_guerre", 0x3E8C5C, 0xE86428);
		ajouter(crapaud, "crapaud_tonnerre", 0x5C683A, 0xFFD23C);
		ajouter(hydre, "hydre_du_marais", 0x283242, 0x96E63C);
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(ClanLezardsItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (event.getName() == null || !"lemopemodv2".equals(event.getName().getNamespace()))
			return;
		String b = event.getName().getPath();
		boolean lacs = "leslacsdecraterevolcanique".equals(b);
		if (!lacs && !"le_lacdela_desolation".equals(b))
			return;
		ajouter(event, eclaireur, 6, 1, 2);
		ajouter(event, jaguar, 6, 1, 3);
		ajouter(event, aigle, 4, 1, 2);
		ajouter(event, gardien, 2, 1, 1);
		ajouter(event, pretre, 2, 1, 1);
		ajouter(event, empereur, 1, 1, 1);
		ajouter(event, crapaud, 3, 1, 2);
		if (!lacs)
			ajouter(event, hydre, 1, 1, 1);
	}

	private static void ajouter(BiomeLoadingEvent event, EntityType<?> t, int poids, int min, int max) {
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(t, poids, min, max));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		placer(eclaireur);
		placer(jaguar);
		placer(aigle);
		placer(gardien);
		placer(pretre);
		placer(empereur);
		placer(lezardDeGuerre);
		placer(crapaud);
		EntitySpawnPlacementRegistry.register(hydre, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				HydreMarais::peutApparaitre);
	}

	/** De nuit comme de jour (un peu moins de jour), comme les autres peuples. */
	private static <T extends MonsterEntity> void placer(EntityType<T> t) {
		EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(tt, w, r, p, rnd) -> MonsterEntity.canMonsterSpawnInLight(tt, w, r, p, rnd) || rnd.nextInt(3) == 0 && MobEntity.canSpawnOn(tt, w, r, p, rnd));
	}

	private static class Attributs {
		private static AttributeModifierMap.MutableAttribute base(double vitesse, double vie, double armure, double degats, double recul) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 36).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, recul);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(eclaireur, base(0.32, 22, 2, 4, 0).create());
			event.put(jaguar, base(0.31, 34, 8, 7, 0.2).create());
			event.put(aigle, base(0.34, 28, 5, 6, 0).create());
			event.put(gardien, base(0.24, 80, 14, 12, 0.9).create());
			event.put(pretre, base(0.28, 30, 4, 4, 0).create());
			event.put(empereur, base(0.29, 130, 14, 12, 0.7).create());
			event.put(lezardDeGuerre, MontureTribu.attributs(0.3, 46, 6, 6).create());
			event.put(crapaud, MontureTribu.attributs(0.27, 60, 6, 8).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.8).create());
			event.put(hydre, base(0.25, 500, 12, 15, 1.0).createMutableAttribute(Attributes.FOLLOW_RANGE, 44).create());
		}
	}
}
