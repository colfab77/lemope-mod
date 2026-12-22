package net.mcreator.lemopemod.exsangue;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.util.math.AxisAlignedBB;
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

import java.util.Arrays;

/**
 * Enregistrement des Exsangues. Ils ne vivent que dans la dimension du mod : la Valse Macabre, le Lac de la Desolation, et Froidhiver
 * pour les goules et les veilleurs. Le Premier-Ne et le Maitre naissent avec le terrain, comme les autres boss de zone (Bestiaire.placeDeBoss).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Exsangues extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<RampantEntity> rampant = type("exsangue_rampant", RampantEntity::new, EntityClassification.MONSTER, 1.6F, 1.7F);
	public static final EntityType<VeilleurEntity> veilleur = type("exsangue_veilleur", VeilleurEntity::new, EntityClassification.MONSTER, 1.3F, 4.2F);
	public static final EntityType<PleureuseEntity> pleureuse = type("exsangue_pleureuse", PleureuseEntity::new, EntityClassification.MONSTER, 1.4F, 4.6F);
	public static final EntityType<PremierNeEntity> premier_ne = type("exsangue_premier_ne", PremierNeEntity::new, EntityClassification.CREATURE, 3.4F, 6.8F);
	public static final EntityType<SeigneurEntity> seigneur_maitre = seigneur("seigneur_maitre", SeigneurEntity.Titre.MAITRE, EntityClassification.CREATURE, 0.9F, 2.7F);
	public static final EntityType<SeigneurEntity> seigneur_duc = seigneur("seigneur_duc", SeigneurEntity.Titre.DUC, EntityClassification.MONSTER, 1.1F, 2.8F);
	public static final EntityType<SeigneurEntity> seigneur_comte = seigneur("seigneur_comte", SeigneurEntity.Titre.COMTE, EntityClassification.MONSTER, 0.8F, 2.8F);
	public static final EntityType<SeigneurEntity> seigneur_vicomte = seigneur("seigneur_vicomte", SeigneurEntity.Titre.VICOMTE, EntityClassification.MONSTER, 0.7F, 2.4F);
	public static final EntityType<SeigneurEntity> seigneur_marquise = seigneur("seigneur_marquise", SeigneurEntity.Titre.MARQUISE, EntityClassification.MONSTER, 0.9F, 2.5F);

	public static Item pieu_premier_ne, medaillon_du_maitre, canne_epee;

	private static EntityType<SeigneurEntity> seigneur(String nom, SeigneurEntity.Titre titre, EntityClassification classe, float largeur, float hauteur) {
		return type(nom, (t, w) -> new SeigneurEntity(t, w, titre), classe, largeur, hauteur);
	}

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
		creature(seigneur_maitre, 0x16101A, 0xB01424);
		creature(seigneur_duc, 0x7A1018, 0x4A4A52);
		creature(seigneur_comte, 0x1C1A20, 0xD8D2BC);
		creature(seigneur_vicomte, 0x1C2A48, 0xB01424);
		creature(seigneur_marquise, 0x3A1430, 0xC01838);
		elements.items.add(() -> medaillon_du_maitre = new MedaillonDuMaitre());
		elements.items.add(() -> canne_epee = new CanneEpee());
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
				seigneurs(event, 3);
				break;
			case "le_lacdela_desolation" :
				monstre(event, rampant, 10, 2, 3);
				monstre(event, veilleur, 6, 1, 1);
				monstre(event, pleureuse, 2, 1, 1);
				event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(premier_ne, 1, 1, 1));
				seigneurs(event, 2);
				break;
			case "froidhiver" :
				monstre(event, rampant, 6, 1, 2);
				monstre(event, veilleur, 5, 1, 1);
				break;
			default :
				break;
		}
	}

	/** Les quatre seigneurs passent, rares, avec leurs betes ; le Maitre nait avec le terrain. */
	private static void seigneurs(BiomeLoadingEvent event, int poids) {
		for (EntityType<?> t : Arrays.asList(seigneur_duc, seigneur_comte, seigneur_vicomte, seigneur_marquise))
			monstre(event, t, poids, 1, 1);
		event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(seigneur_maitre, 1, 1, 1));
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
		for (EntityType<SeigneurEntity> t : Arrays.asList(seigneur_duc, seigneur_comte, seigneur_vicomte, seigneur_marquise))
			EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
					(type, monde, raison, pos, hasard) -> hasard.nextInt(4) == 0 && MonsterEntity.canMonsterSpawnInLight(type, monde, raison, pos, hasard)
							&& monde.getEntitiesWithinAABB(SeigneurEntity.class, new AxisAlignedBB(pos).grow(64)).isEmpty());
		boss(premier_ne);
		boss(seigneur_maitre);
	}

	private static <T extends ExsangueEntity> void boss(EntityType<T> t) {
		EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(type, monde, raison, pos, hasard) -> Bestiaire.placeDeBoss(type, raison, pos) && monde.getBlockState(pos.down()).getMaterial().isSolid());
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			mettre(event, rampant, 0.35, 44, 3, 6, 0.2);
			mettre(event, veilleur, 0.29, 130, 5, 9, 0.6);
			mettre(event, pleureuse, 0.27, 170, 4, 9, 0.8);
			mettre(event, premier_ne, 0.29, 850, 12, 16, 1);
			mettre(event, seigneur_maitre, 0.30, 900, 10, 14, 1);
			mettre(event, seigneur_duc, 0.29, 320, 12, 12, 0.8);
			mettre(event, seigneur_comte, 0.29, 240, 5, 10, 0.4);
			mettre(event, seigneur_vicomte, 0.33, 200, 5, 9, 0.3);
			mettre(event, seigneur_marquise, 0.30, 220, 4, 8, 0.3);
		}

		private static void mettre(EntityAttributeCreationEvent event, EntityType<? extends ExsangueEntity> t, double vitesse, double vie, double armure, double degats, double ancrage) {
			event.put(t, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats).createMutableAttribute(Attributes.FOLLOW_RANGE, 32)
					.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, ancrage).create());
		}
	}
}
