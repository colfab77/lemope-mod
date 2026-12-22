package net.mcreator.lemopemod.fabuleux;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Random;

/**
 * Quatre creatures de legende : le griffon (monture), le loup-garou (et le bucheron qu'il est le reste du mois), le minotaure et la
 * mimique. Modeles et animations : outils/fabuleux/fabriquer.py. Le minotaure et la mimique attendent le donjon : ils n'apparaissent
 * pas seuls, seulement avec leurs oeufs.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Fabuleux extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<GriffonEntity> griffon = nommer("griffon",
			EntityType.Builder.<GriffonEntity>create(GriffonEntity::new, EntityClassification.CREATURE).setTrackingRange(128).setUpdateInterval(1).size(2.0F, 3.1F));
	public static final EntityType<LoupGarouEntity> loup_garou = nommer("loup_garou",
			EntityType.Builder.<LoupGarouEntity>create(LoupGarouEntity::new, EntityClassification.MONSTER).setTrackingRange(80).setUpdateInterval(3).size(1.2F, 2.9F));
	public static final EntityType<BucheronEntity> bucheron = nommer("bucheron",
			EntityType.Builder.<BucheronEntity>create(BucheronEntity::new, EntityClassification.CREATURE).setTrackingRange(64).setUpdateInterval(3).size(0.6F, 1.9F));
	public static final EntityType<MinotaureEntity> minotaure = nommer("minotaure",
			EntityType.Builder.<MinotaureEntity>create(MinotaureEntity::new, EntityClassification.MONSTER).setTrackingRange(80).setUpdateInterval(2).size(1.9F, 3.9F));
	public static final EntityType<MimiqueEntity> mimique = nommer("mimique",
			EntityType.Builder.<MimiqueEntity>create(MimiqueEntity::new, EntityClassification.MONSTER).setTrackingRange(64).setUpdateInterval(3).size(1.2F, 1.7F));

	private static <T extends MobEntity> EntityType<T> nommer(String nom, EntityType.Builder<T> b) {
		EntityType<T> t = b.setShouldReceiveVelocityUpdates(true).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public Fabuleux(Lemopemodv2ModElements instance) {
		super(instance, 9560);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	/** Robe tiree a la naissance : 0 et 1 courantes, 2 moins, 3 rare. */
	static int tirerRobe(Random r) {
		int i = r.nextInt(100);
		return i < 42 ? 0 : i < 70 ? 1 : i < 93 ? 2 : 3;
	}

	/** Une nuit de pleine lune, en ce moment, dans ce monde. */
	static boolean pleineLune(World w) {
		return !w.isDaytime() && w.getDimensionType().getMoonPhase(w.func_241851_ab()) == 0;
	}

	@Override
	public void initElements() {
		ajouter(griffon, 0xF0E6D2, 0x96602F);
		ajouter(loup_garou, 0x2A2A34, 0xBEE2FF);
		ajouter(bucheron, 0x86262A, 0x3A4060);
		ajouter(minotaure, 0x5E3422, 0xF0B050);
		ajouter(mimique, 0xA27232, 0xC03A50);
	}

	private void ajouter(EntityType<? extends MobEntity> t, int fond, int taches) {
		String nom = t.getRegistryName().getPath();
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, fond, taches, new Item.Properties().group(CreaturesItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (event.getName() == null || !"lemopemodv2".equals(event.getName().getNamespace()))
			return;
		switch (event.getName().getPath()) {
			case "sanctuaire_verdoyant" :
				ajouter(event, griffon, 2);
				ajouter(event, bucheron, 2);
				break;
			case "ryujinno_okoku_kingdomofthe_dragon_god" :
			case "montblizard" :
				ajouter(event, griffon, 2);
				break;
			case "hanabirano_hayashi_forestof_petals" :
			case "valse_macabre" :
				ajouter(event, bucheron, 2);
				break;
			default :
				break;
		}
	}

	private static void ajouter(BiomeLoadingEvent event, EntityType<?> t, int poids) {
		event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(t, poids, 1, 1));
	}

	/** Un seul bucheron a la ronde : il vit loin de tout le monde. */
	private static boolean placeBucheron(EntityType<BucheronEntity> type, IServerWorld monde, SpawnReason raison, BlockPos pos, Random alea) {
		return alea.nextInt(6) == 0 && monde.getBlockState(pos.down()).getMaterial().isSolid()
				&& monde.getEntitiesWithinAABB(BucheronEntity.class, new AxisAlignedBB(pos).grow(128)).isEmpty();
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		EntitySpawnPlacementRegistry.register(griffon, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				GriffonEntity::place);
		EntitySpawnPlacementRegistry.register(bucheron, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				Fabuleux::placeBucheron);
	}

	private static class Attributs {
		private static AttributeModifierMap creer(double vie, double vitesse, double degats, double armure, double vue, double recul) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MAX_HEALTH, vie).createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse)
					.createMutableAttribute(Attributes.ATTACK_DAMAGE, degats).createMutableAttribute(Attributes.ARMOR, armure)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, vue).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, recul).create();
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(griffon, creer(100, 0.32, 9, 6, 32, 0.5));
			event.put(loup_garou, creer(130, 0.3, 9, 6, 32, 0.4));
			event.put(bucheron, creer(24, 0.26, 2, 0, 16, 0));
			event.put(minotaure, creer(260, 0.25, 13, 10, 28, 0.9));
			event.put(mimique, creer(80, 0.3, 9, 10, 24, 0.5));
		}
	}
}
