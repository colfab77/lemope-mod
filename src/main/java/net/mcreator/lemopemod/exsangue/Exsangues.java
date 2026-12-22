package net.mcreator.lemopemod.exsangue;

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
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;
import net.mcreator.lemopemod.bestiaire.Bestiaire;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Enregistrement des Exsangues. Ils ne vivent que dans la dimension du mod : la Valse Macabre, le Lac de la Desolation, et Froidhiver
 * pour les goules et les veilleurs. Le Premier-Ne nait avec le terrain, comme les autres boss de zone (Bestiaire.placeDeBoss).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Exsangues extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<RampantEntity> rampant = type("exsangue_rampant", RampantEntity::new, EntityClassification.MONSTER, 1.6F, 1.7F);
	public static final EntityType<VeilleurEntity> veilleur = type("exsangue_veilleur", VeilleurEntity::new, EntityClassification.MONSTER, 1.3F, 4.2F);
	public static final EntityType<PleureuseEntity> pleureuse = type("exsangue_pleureuse", PleureuseEntity::new, EntityClassification.MONSTER, 1.4F, 4.6F);
	public static final EntityType<PremierNeEntity> premier_ne = type("exsangue_premier_ne", PremierNeEntity::new, EntityClassification.CREATURE, 3.4F, 6.8F);

	public static Item pieu_premier_ne;

	private static <T extends ExsangueEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, EntityClassification classe, float largeur, float hauteur) {
		EntityType<T> t = EntityType.Builder.create(f, classe).setShouldReceiveVelocityUpdates(true).setTrackingRange(80).setUpdateInterval(2).size(largeur, hauteur).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public Exsangues(Lemopemodv2ModElements instance) {
		super(instance, 9780);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		creature(rampant, 0xBDB2B4, 0x8C1420);
		creature(veilleur, 0x6E1420, 0xE8C33A);
		creature(pleureuse, 0xCFC4B0, 0xFF2A24);
		creature(premier_ne, 0x54464E, 0xB8923C);
		elements.items.add(() -> pieu_premier_ne = new PieuPremierNe());
	}

	private void creature(EntityType<?> t, int fond, int taches) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, fond, taches, new Item.Properties().group(CreaturesItemGroup.tab)).setRegistryName(t.getRegistryName().getPath() + "_spawn_egg"));
	}

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (event.getName() == null || !"lemopemodv2".equals(event.getName().getNamespace()))
			return;
		switch (event.getName().getPath()) {
			case "valse_macabre" :
				monstre(event, rampant, 14, 2, 3);
				monstre(event, veilleur, 8, 1, 1);
				monstre(event, pleureuse, 3, 1, 1);
				event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(premier_ne, 2, 1, 1));
				break;
			case "le_lacdela_desolation" :
				monstre(event, rampant, 10, 2, 3);
				monstre(event, veilleur, 6, 1, 1);
				monstre(event, pleureuse, 2, 1, 1);
				event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(premier_ne, 1, 1, 1));
				break;
			case "froidhiver" :
				monstre(event, rampant, 6, 1, 2);
				monstre(event, veilleur, 5, 1, 1);
				break;
			default :
				break;
		}
	}

	private static void monstre(BiomeLoadingEvent event, EntityType<?> t, int poids, int min, int max) {
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(t, poids, min, max));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		EntitySpawnPlacementRegistry.register(rampant, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::canMonsterSpawnInLight);
		// le veilleur n'apparait que la ou il a un plafond pour dormir
		EntitySpawnPlacementRegistry.register(veilleur, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(type, monde, raison, pos, hasard) -> MonsterEntity.canMonsterSpawnInLight(type, monde, raison, pos, hasard) && VeilleurEntity.plafond(monde, pos, 20) > 0);
		EntitySpawnPlacementRegistry.register(pleureuse, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(type, monde, raison, pos, hasard) -> hasard.nextInt(3) == 0 && MonsterEntity.canMonsterSpawnInLight(type, monde, raison, pos, hasard));
		EntitySpawnPlacementRegistry.register(premier_ne, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(type, monde, raison, pos, hasard) -> Bestiaire.placeDeBoss(type, raison, pos) && monde.getBlockState(pos.down()).getMaterial().isSolid());
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			mettre(event, rampant, 0.35, 44, 3, 6, 0.2);
			mettre(event, veilleur, 0.29, 130, 5, 9, 0.6);
			mettre(event, pleureuse, 0.27, 170, 4, 9, 0.8);
			mettre(event, premier_ne, 0.29, 850, 12, 16, 1);
		}

		private static void mettre(EntityAttributeCreationEvent event, EntityType<? extends ExsangueEntity> t, double vitesse, double vie, double armure, double degats, double ancrage) {
			event.put(t, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats).createMutableAttribute(Attributes.FOLLOW_RANGE, 32)
					.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, ancrage).create());
		}
	}
}
