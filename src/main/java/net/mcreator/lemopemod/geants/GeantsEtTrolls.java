package net.mcreator.lemopemod.geants;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.Difficulty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.nord.EpiqueRendu;
import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Random;
import java.util.Map;
import java.util.EnumMap;

/** Enregistrement des geants vikings et des trolls. Ils ne vivent que dans les biomes du mod. */
@Lemopemodv2ModElements.ModElement.Tag
public class GeantsEtTrolls extends Lemopemodv2ModElements.ModElement {
	private static final int[][] OEUFS = {{0x3B4A63, 0xD8662A}, {0xB9BEC8, 0xB02A2A}, {0x5A3B26, 0x7CC8F0}, {0x6B7046, 0xC23A2E}, {0x77747E, 0xB4552A}, {0x2F6660, 0x8FE8F8}};
	public static final Map<Colosse, EntityType<GeantEntity>> TYPES = new EnumMap<>(Colosse.class);

	static {
		for (Colosse c : Colosse.values()) {
			EntityType<GeantEntity> t = EntityType.Builder.<GeantEntity>create((type, w) -> new GeantEntity(type, w, c), EntityClassification.MONSTER)
					.setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(3).size(c.largeur, c.hauteur).build(c.nom);
			t.setRegistryName(c.nom);
			TYPES.put(c, t);
		}
	}

	public GeantsEtTrolls(Lemopemodv2ModElements instance) {
		super(instance, 9780);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		for (Colosse c : Colosse.values()) {
			int[] o = OEUFS[c.ordinal()];
			elements.entities.add(() -> TYPES.get(c));
			elements.items.add(() -> new SpawnEggItem(TYPES.get(c), o[0], o[1], new Item.Properties().group(CreaturesItemGroup.tab)).setRegistryName(c.nom + "_spawn_egg"));
		}
	}

	@SubscribeEvent
	public void apparitions(BiomeLoadingEvent event) {
		if (event.getName() == null || !"lemopemodv2".equals(event.getName().getNamespace()))
			return;
		switch (event.getName().getPath()) {
			case "montblizard" :
				ajouter(event, Colosse.JARL, 2);
				ajouter(event, Colosse.GUERRIERE, 5);
				ajouter(event, Colosse.BERSERKER, 4);
				break;
			case "valleedu_blizzard" :
				ajouter(event, Colosse.JARL, 1);
				ajouter(event, Colosse.GUERRIERE, 4);
				ajouter(event, Colosse.BERSERKER, 3);
				ajouter(event, Colosse.DEUX_TETES, 8);
				break;
			case "givrelame" :
				ajouter(event, Colosse.BERSERKER, 4);
				ajouter(event, Colosse.DEUX_TETES, 10);
				break;
			case "froidhiver" :
			case "sanctuaire_verdoyant" :
				ajouter(event, Colosse.MOUSSU, 16);
				break;
			case "le_lacdela_desolation" :
			case "lacde_cristalfige" :
				ajouter(event, Colosse.PASSEUR, 16);
				break;
			default :
				break;
		}
	}

	private static void ajouter(BiomeLoadingEvent event, Colosse c, int poids) {
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(TYPES.get(c), poids, 1, 1));
	}

	/** Les geants de jour comme de nuit ; les trolls dans le noir seulement. Jamais de foule : chacun garde ses distances avec son espece. */
	private static boolean place(Colosse c, EntityType<GeantEntity> type, IServerWorld monde, SpawnReason raison, BlockPos pos, Random alea) {
		if (monde.getDifficulty() == Difficulty.PEACEFUL)
			return false;
		if (raison == SpawnReason.SPAWN_EGG || raison == SpawnReason.COMMAND)
			return true;
		if (!monde.getBlockState(pos.down()).getMaterial().isSolid() || !monde.canSeeSky(pos))
			return false;
		if (c.troll && !MonsterEntity.canMonsterSpawnInLight(type, monde, raison, pos, alea))
			return false;
		double r = c == Colosse.JARL ? 128 : c == Colosse.MOUSSU || c == Colosse.PASSEUR ? 40 : 56;
		return monde.getEntitiesWithinAABB(GeantEntity.class, new AxisAlignedBB(pos).grow(r, 64, r), g -> g.colosse == c).isEmpty();
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		for (Colosse c : Colosse.values())
			EntitySpawnPlacementRegistry.register(TYPES.get(c), EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
					(type, monde, raison, pos, alea) -> place(c, type, monde, raison, pos, alea));
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			for (Colosse c : Colosse.values())
				event.put(TYPES.get(c), MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, c.vitesse)
						.createMutableAttribute(Attributes.MAX_HEALTH, c.vie).createMutableAttribute(Attributes.ARMOR, c.armure)
						.createMutableAttribute(Attributes.ATTACK_DAMAGE, c.degats).createMutableAttribute(Attributes.FOLLOW_RANGE, 32)
						.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, c == Colosse.PASSEUR ? 0.4 : 1).create());
		}
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Rendus {
		@SubscribeEvent
		public static void rendus(final FMLClientSetupEvent event) {
			for (Colosse c : Colosse.values())
				RenderingRegistry.registerEntityRenderingHandler(TYPES.get(c),
						m -> new EpiqueRendu<GeantEntity>(m, c.nom, c.largeur * 0.6F, 0.6F, e -> "", e -> e.petrifie() ? "_pierre" : ""));
		}
	}
}
