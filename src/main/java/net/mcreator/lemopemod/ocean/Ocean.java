package net.mcreator.lemopemod.ocean;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.gen.surfacebuilders.SurfaceBuilderConfig;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilder;
import net.minecraft.world.gen.placement.Placement;
import net.minecraft.world.gen.placement.IPlacementConfig;
import net.minecraft.world.gen.feature.IFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.biome.MoodSoundAmbience;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.biome.DefaultBiomeFeatures;
import net.minecraft.world.biome.BiomeGenerationSettings;
import net.minecraft.world.biome.BiomeAmbience;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.World;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.RegistryKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.nord.EpiqueRendu;
import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * L'ocean de la dimension : le Lagon des sirenes (eau turquoise, coraux, pics de pierre) et, en son coeur, la Fosse du kraken.
 * Modeles, textures, animations : outils/ocean/fabriquer.py. La place des biomes est dans data/.../dimension/arcanum_mortem.json :
 * la carte est la meme dans tous les mondes (graine fixe), et l'ocean est place loin du point 0,0 pour ne pas noyer l'arrivee des joueurs.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Ocean extends Lemopemodv2ModElements.ModElement {
	public static final ResourceLocation LAGON = new ResourceLocation("lemopemodv2", "lagon_sirenes"), FOSSE = new ResourceLocation("lemopemodv2", "fosse_kraken");
	public static final EntityType<SireneEntity> sirene_chanteuse = type("sirene_chanteuse", SireneEntity::new, EntityClassification.WATER_CREATURE, 0.9F, 2.6F);
	public static final EntityType<SireneEntity> sirene_gardienne = type("sirene_gardienne", SireneEntity::new, EntityClassification.WATER_CREATURE, 0.9F, 2.6F);
	public static final EntityType<KrakenEntity> kraken = type("kraken", KrakenEntity::new, EntityClassification.MONSTER, 5.5F, 13F);

	private static ConfiguredFeature<?, ?> pics;
	private static Biome lagon, fosse;

	private static <T extends Entity> EntityType<T> type(String nom, EntityType.IFactory<T> f, EntityClassification classe, float largeur, float hauteur) {
		EntityType<T> t = EntityType.Builder.create(f, classe).setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(2)
				.size(largeur, hauteur).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public Ocean(Lemopemodv2ModElements instance) {
		super(instance, 9780);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Registre());
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, Ocean::onBiome);
	}

	@Override
	public void initElements() {
		creature(sirene_chanteuse, 0x48CEBA, 0xF0683E);
		creature(sirene_gardienne, 0x0E5C6E, 0xF0E8D6);
		creature(kraken, 0x2E1E4A, 0x46F0E2);
	}

	private void creature(EntityType<?> t, int fond, int taches) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, fond, taches, new Item.Properties().group(CreaturesItemGroup.tab))
				.setRegistryName(t.getRegistryName().getPath() + "_spawn_egg"));
	}

	public static boolean dansFosse(World w, BlockPos p) {
		return FOSSE.equals(w.func_241828_r().getRegistry(Registry.BIOME_KEY).getKey(w.getBiome(p)));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		for (EntityType<SireneEntity> t : java.util.Arrays.asList(sirene_chanteuse, sirene_gardienne))
			EntitySpawnPlacementRegistry.register(t, EntitySpawnPlacementRegistry.PlacementType.IN_WATER, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
					(type, monde, raison, pos, hasard) -> monde.getFluidState(pos).isTagged(FluidTags.WATER) && monde.getFluidState(pos.up(2)).isTagged(FluidTags.WATER));
		for (Biome b : new Biome[]{lagon, fosse})
			BiomeDictionary.addTypes(RegistryKey.getOrCreateKey(Registry.BIOME_KEY, WorldGenRegistries.BIOME.getKey(b)), BiomeDictionary.Type.OCEAN,
					BiomeDictionary.Type.WATER, BiomeDictionary.Type.MAGICAL);
	}

	/** Les biomes sont enregistres avant les decors : les pics ne peuvent etre ajoutes qu'ici. */
	private static void onBiome(BiomeLoadingEvent event) {
		if (LAGON.equals(event.getName()))
			event.getGeneration().getFeatures(GenerationStage.Decoration.SURFACE_STRUCTURES).add(() -> pics);
	}

	private static class Registre {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(sirene_chanteuse, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.14).createMutableAttribute(Attributes.MAX_HEALTH, 30)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 24).create());
			event.put(sirene_gardienne, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.16).createMutableAttribute(Attributes.MAX_HEALTH, 50)
					.createMutableAttribute(Attributes.ARMOR, 8).createMutableAttribute(Attributes.ATTACK_DAMAGE, 8).createMutableAttribute(Attributes.FOLLOW_RANGE, 24).create());
			event.put(kraken, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3).createMutableAttribute(Attributes.MAX_HEALTH, 900)
					.createMutableAttribute(Attributes.ARMOR, 10).createMutableAttribute(Attributes.ATTACK_DAMAGE, 14).createMutableAttribute(Attributes.FOLLOW_RANGE, 40)
					.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1).create());
		}

		@SubscribeEvent
		public void decors(RegistryEvent.Register<Feature<?>> event) {
			PicsLagon f = new PicsLagon();
			event.getRegistry().register(f.setRegistryName("pics_lagon"));
			pics = f.withConfiguration(IFeatureConfig.NO_FEATURE_CONFIG).withPlacement(Placement.NOPE.configure(IPlacementConfig.NO_PLACEMENT_CONFIG));
			Registry.register(WorldGenRegistries.CONFIGURED_FEATURE, new ResourceLocation("lemopemodv2:pics_lagon"), pics);
		}

		@SubscribeEvent
		public void biomes(RegistryEvent.Register<Biome> event) {
			lagon = biome(false);
			fosse = biome(true);
			event.getRegistry().register(lagon.setRegistryName(LAGON));
			event.getRegistry().register(fosse.setRegistryName(FOSSE));
		}
	}

	private static void decor(BiomeGenerationSettings.Builder g, String... noms) {
		for (String n : noms) {
			ConfiguredFeature<?, ?> f = WorldGenRegistries.CONFIGURED_FEATURE.getOrDefault(new ResourceLocation(n));
			if (f != null)
				g.withFeature(GenerationStage.Decoration.VEGETAL_DECORATION, f);
		}
	}

	private static Biome biome(boolean abysse) {
		Block sol = abysse ? Blocks.GRAVEL : Blocks.SAND, dessous = abysse ? Blocks.BLACKSTONE : Blocks.SANDSTONE;
		BiomeAmbience.Builder air = new BiomeAmbience.Builder().setFogColor(abysse ? 0x8FA8C8 : 0xBFE8F0).setWaterColor(abysse ? 0x14306E : 0x2CE0D0)
				.setWaterFogColor(abysse ? 0x050A24 : 0x0C6E78).withSkyColor(abysse ? 0x6A8CC0 : 0x7FD4F4)
				.setMoodSound(new MoodSoundAmbience((SoundEvent) ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("ambient.cave")), 6000, 8, 2.0D));
		BiomeGenerationSettings.Builder g = new BiomeGenerationSettings.Builder().withSurfaceBuilder(SurfaceBuilder.DEFAULT
				.func_242929_a(new SurfaceBuilderConfig(sol.getDefaultState(), dessous.getDefaultState(), sol.getDefaultState())));
		DefaultBiomeFeatures.withOverworldOres(g);
		MobSpawnInfo.Builder m = new MobSpawnInfo.Builder();
		if (abysse) {
			decor(g, "seagrass_deep_warm", "kelp_warm");
			m.withSpawner(EntityClassification.MONSTER, new MobSpawnInfo.Spawners(EntityType.DROWNED, 6, 1, 2));
			m.withSpawner(EntityClassification.WATER_CREATURE, new MobSpawnInfo.Spawners(EntityType.SQUID, 4, 1, 3));
			m.withSpawner(EntityClassification.WATER_CREATURE, new MobSpawnInfo.Spawners(sirene_gardienne, 2, 1, 1));
			m.withSpawner(EntityClassification.WATER_AMBIENT, new MobSpawnInfo.Spawners(EntityType.COD, 10, 3, 6));
		} else {
			decor(g, "warm_ocean_vegetation", "seagrass_warm", "sea_pickle", "kelp_warm");
			m.withSpawner(EntityClassification.WATER_CREATURE, new MobSpawnInfo.Spawners(sirene_chanteuse, 6, 1, 2));
			m.withSpawner(EntityClassification.WATER_CREATURE, new MobSpawnInfo.Spawners(sirene_gardienne, 4, 1, 2));
			m.withSpawner(EntityClassification.WATER_AMBIENT, new MobSpawnInfo.Spawners(EntityType.TROPICAL_FISH, 20, 4, 8));
			m.withSpawner(EntityClassification.WATER_AMBIENT, new MobSpawnInfo.Spawners(EntityType.PUFFERFISH, 4, 1, 2));
		}
		return new Biome.Builder().precipitation(Biome.RainType.RAIN).category(Biome.Category.OCEAN).depth(abysse ? -2.3F : -0.9F).scale(abysse ? 0.05F : 0.1F)
				.temperature(0.7F).downfall(0.6F).setEffects(air.build()).withMobSpawnSettings(m.copy()).withGenerationSettings(g.build()).build();
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Rendus {
		private static final String[] ROBE_SIRENE = {"", "_abysses", "_nacre"}, ROBE_KRAKEN = {"", "_corail", "_spectral"};

		@SubscribeEvent
		public static void rendus(final FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(sirene_chanteuse,
					m -> new EpiqueRendu<SireneEntity>(m, "sirene_chanteuse", 0.6F, 0.5F, e -> "", e -> ROBE_SIRENE[Math.floorMod(e.getRobe(), 3)]));
			RenderingRegistry.registerEntityRenderingHandler(sirene_gardienne,
					m -> new EpiqueRendu<SireneEntity>(m, "sirene_gardienne", 0.6F, 0.5F, e -> "", e -> ROBE_SIRENE[Math.floorMod(e.getRobe(), 3)]));
			RenderingRegistry.registerEntityRenderingHandler(kraken,
					m -> new EpiqueRendu<KrakenEntity>(m, "kraken", 4F, 0F, e -> "", e -> ROBE_KRAKEN[Math.floorMod(e.getRobe(), 3)]));
		}
	}
}
