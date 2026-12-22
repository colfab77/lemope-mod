package net.mcreator.lemopemod.gobelin;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.BiomeDictionary;

import net.minecraft.world.gen.surfacebuilders.SurfaceBuilderConfig;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilder;
import net.minecraft.world.gen.placement.Placement;
import net.minecraft.world.gen.placement.IPlacementConfig;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.IFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.biome.ParticleEffectAmbience;
import net.minecraft.world.biome.MoodSoundAmbience;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.biome.DefaultBiomeFeatures;
import net.minecraft.world.biome.BiomeGenerationSettings;
import net.minecraft.world.biome.BiomeAmbience;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.ISeedReader;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.Direction;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraft.block.material.Material;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.feuille.Bastion;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Random;

/**
 * La Foret des Spores : le biome champignon des gobelins (dimension du mod, voir data/lemopemodv2/dimension/arcanum_mortem.json).
 * Sol de mycelium, champignons geants de toutes tailles dont certains luisent, spores en suspension, et les camps de
 * {@link CampGobelins}.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class ForetSpores extends Lemopemodv2ModElements.ModElement {
	public static final ResourceLocation ID = new ResourceLocation("lemopemodv2", "foret_des_spores");
	private static Biome biome;
	private static ConfiguredFeature<?, ?> foret, camp;

	public ForetSpores(Lemopemodv2ModElements instance) {
		super(instance, 9781);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Enregistrement());
		MinecraftForge.EVENT_BUS.register(this);
	}

	private static class Enregistrement {
		@SubscribeEvent
		public void biomes(RegistryEvent.Register<Biome> event) {
			BiomeAmbience ambiance = new BiomeAmbience.Builder().setFogColor(0x6E5A72).setWaterColor(0x4E6A58).setWaterFogColor(0x1C2A22)
					.withSkyColor(0x8A7694).withFoliageColor(0x6E7C34).withGrassColor(0x74803C)
					.setMoodSound(new MoodSoundAmbience(ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("ambient.cave")), 6000, 8, 2.0D))
					.setParticle(new ParticleEffectAmbience(ParticleTypes.CRIMSON_SPORE, 0.012F)).build();
			BiomeGenerationSettings.Builder g = new BiomeGenerationSettings.Builder().withSurfaceBuilder(SurfaceBuilder.DEFAULT.func_242929_a(
					new SurfaceBuilderConfig(Blocks.MYCELIUM.getDefaultState(), Blocks.DIRT.getDefaultState(), Blocks.GRAVEL.getDefaultState())));
			DefaultBiomeFeatures.withCavesAndCanyons(g);
			DefaultBiomeFeatures.withOverworldOres(g);
			MobSpawnInfo.Builder m = new MobSpawnInfo.Builder();
			m.withSpawner(EntityClassification.CREATURE, new MobSpawnInfo.Spawners(EntityType.MOOSHROOM, 6, 2, 4));
			m.withSpawner(EntityClassification.AMBIENT, new MobSpawnInfo.Spawners(EntityType.BAT, 8, 2, 4));
			biome = new Biome.Builder().precipitation(Biome.RainType.RAIN).category(Biome.Category.FOREST).depth(0.15F).scale(0.15F).temperature(0.7F)
					.downfall(0.9F).setEffects(ambiance).withMobSpawnSettings(m.copy()).withGenerationSettings(g.build()).build();
			event.getRegistry().register(biome.setRegistryName(ID));
		}

		@SubscribeEvent
		public void decors(RegistryEvent.Register<Feature<?>> event) {
			foret = decor(event, "champignons_geants", new Feature<NoFeatureConfig>(NoFeatureConfig.field_236558_a_) {
				@Override
				public boolean generate(ISeedReader w, ChunkGenerator generateur, Random r, BlockPos pos, NoFeatureConfig config) {
					planter(w, r, (pos.getX() >> 4) << 4, (pos.getZ() >> 4) << 4);
					return true;
				}
			});
			camp = decor(event, "camp_gobelin", new Feature<NoFeatureConfig>(NoFeatureConfig.field_236558_a_) {
				@Override
				public boolean generate(ISeedReader w, ChunkGenerator generateur, Random r, BlockPos pos, NoFeatureConfig config) {
					return CampGobelins.generer(w, pos.getX() >> 4, pos.getZ() >> 4);
				}
			});
		}

		private static ConfiguredFeature<?, ?> decor(RegistryEvent.Register<Feature<?>> event, String nom, Feature<NoFeatureConfig> f) {
			event.getRegistry().register(f.setRegistryName(nom));
			ConfiguredFeature<?, ?> c = f.withConfiguration(IFeatureConfig.NO_FEATURE_CONFIG)
					.withPlacement(Placement.NOPE.configure(IPlacementConfig.NO_PLACEMENT_CONFIG));
			Registry.register(WorldGenRegistries.CONFIGURED_FEATURE, new ResourceLocation("lemopemodv2", nom), c);
			return c;
		}
	}

	@SubscribeEvent
	public void decorer(BiomeLoadingEvent event) {
		if (!ID.equals(event.getName()))
			return;
		event.getGeneration().getFeatures(GenerationStage.Decoration.SURFACE_STRUCTURES).add(() -> camp);
		event.getGeneration().getFeatures(GenerationStage.Decoration.VEGETAL_DECORATION).add(() -> foret);
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		BiomeDictionary.addTypes(RegistryKey.getOrCreateKey(Registry.BIOME_KEY, ID), BiomeDictionary.Type.MUSHROOM, BiomeDictionary.Type.FOREST,
				BiomeDictionary.Type.MAGICAL, BiomeDictionary.Type.SPOOKY);
	}

	// ------------------------------------------------------------------ sol
	private static boolean terrain(BlockState s) {
		Material m = s.getMaterial();
		if (m == Material.ORGANIC) // les chapeaux en verrue et les champilampes ont la meme matiere que l'herbe
			return s.isIn(Blocks.MYCELIUM) || s.isIn(Blocks.GRASS_BLOCK);
		return m == Material.EARTH || m == Material.ROCK || m == Material.SAND || m == Material.CLAY;
	}

	/** Hauteur du premier bloc de terrain, sous les arbres et les champignons. */
	public static int sol(ISeedReader w, int x, int z) {
		int y = Math.max(w.getHeight(Heightmap.Type.OCEAN_FLOOR, x, z), w.getHeight(Heightmap.Type.WORLD_SURFACE, x, z)) + 1;
		BlockPos.Mutable p = new BlockPos.Mutable(x, y, z);
		while (y > 2 && !terrain(w.getBlockState(p)))
			p.setPos(x, --y, z);
		return y;
	}

	/** Un camp de gobelins ou un bastion de champignons est-il prevu a moins de d blocs ? */
	private static boolean occupe(long graine, int x, int z, int d) {
		return CampGobelins.proche(graine, x, z, d) || Bastion.proche(graine, x, z, d + 2);
	}

	private static boolean libre(BlockState s) {
		return s.getMaterial() == Material.AIR || s.getMaterial().isReplaceable() && !s.getMaterial().isLiquid() || s.isIn(Blocks.RED_MUSHROOM)
				|| s.isIn(Blocks.BROWN_MUSHROOM) || s.isIn(Blocks.WARPED_FUNGUS) || s.isIn(Blocks.CRIMSON_FUNGUS) || s.isIn(Blocks.FERN);
	}

	private static void poser(ISeedReader w, int x, int y, int z, BlockState s) {
		BlockPos p = new BlockPos(x, y, z);
		if (y < 250 && libre(w.getBlockState(p)))
			w.setBlockState(p, s, 2);
	}

	// ------------------------------------------------------------------ vegetation d'un troncon
	static void planter(ISeedReader w, Random r, int cx, int cz) {
		long graine = w.getSeed();
		// des plaques de podzol avec des fougeres
		for (int i = 0; i < 2; i++) {
			int x = cx + r.nextInt(16), z = cz + r.nextInt(16), rayon = 2 + r.nextInt(3);
			for (int dx = -rayon; dx <= rayon; dx++)
				for (int dz = -rayon; dz <= rayon; dz++) {
					if (dx * dx + dz * dz > rayon * rayon - r.nextInt(3) || occupe(graine, x + dx, z + dz, 13))
						continue;
					int y = sol(w, x + dx, z + dz);
					if (!w.getBlockState(new BlockPos(x + dx, y, z + dz)).isIn(Blocks.MYCELIUM))
						continue;
					w.setBlockState(new BlockPos(x + dx, y, z + dz), Blocks.PODZOL.getDefaultState(), 2);
					if (r.nextInt(4) == 0)
						poser(w, x + dx, y + 1, z + dz, Blocks.FERN.getDefaultState());
				}
		}
		// les geants : beaucoup de moyens, quelques colosses
		int nombre = 4 + r.nextInt(4);
		for (int i = 0; i < nombre; i++) {
			int x = cx + r.nextInt(16), z = cz + r.nextInt(16);
			if (occupe(graine, x, z, 15))
				continue;
			int y = sol(w, x, z);
			BlockState s = w.getBlockState(new BlockPos(x, y, z));
			if ((s.isIn(Blocks.MYCELIUM) || s.isIn(Blocks.PODZOL)) && libre(w.getBlockState(new BlockPos(x, y + 1, z))))
				geant(w, r, x, y + 1, z, i == 0 && r.nextInt(3) == 0 ? 2 : r.nextInt(5) < 2 ? 1 : 0);
		}
		// souches couchees
		if (r.nextInt(3) == 0) {
			int x = cx + r.nextInt(16), z = cz + r.nextInt(16), l = 3 + r.nextInt(3);
			boolean ew = r.nextBoolean();
			for (int i = 0; i < l; i++) {
				int px = x + (ew ? i : 0), pz = z + (ew ? 0 : i), y = sol(w, px, pz);
				if (occupe(graine, px, pz, 13) || !libre(w.getBlockState(new BlockPos(px, y + 1, pz))))
					break;
				poser(w, px, y + 1, pz, Blocks.DARK_OAK_LOG.getDefaultState().with(RotatedPillarBlock.AXIS, ew ? Direction.Axis.X : Direction.Axis.Z));
			}
		}
		// petits champignons et fongus
		Block[] petits = {Blocks.RED_MUSHROOM, Blocks.BROWN_MUSHROOM, Blocks.BROWN_MUSHROOM, Blocks.WARPED_FUNGUS, Blocks.CRIMSON_FUNGUS};
		for (int i = 0; i < 22; i++) {
			int x = cx + r.nextInt(16), z = cz + r.nextInt(16), y = sol(w, x, z);
			if (w.getBlockState(new BlockPos(x, y, z)).isIn(Blocks.MYCELIUM) && !occupe(graine, x, z, 11))
				poser(w, x, y + 1, z, petits[r.nextInt(petits.length)].getDefaultState());
		}
	}

	/** taille : 0 petit (4-6 blocs), 1 moyen (7-11), 2 colosse (13-18, pied epais). */
	static void geant(ISeedReader w, Random r, int x, int y, int z, int taille) {
		int h = taille == 0 ? 4 + r.nextInt(3) : taille == 1 ? 7 + r.nextInt(5) : 13 + r.nextInt(6);
		int rayon = taille == 0 ? 2 : taille == 1 ? 3 + r.nextInt(2) : 5 + r.nextInt(2);
		int genre = r.nextInt(8); // 0-2 rouge, 3-5 brun, 6 pourpre luisant, 7 bleu luisant
		BlockState pied = Blocks.MUSHROOM_STEM.getDefaultState();
		BlockState chapeau = (genre < 3 ? Blocks.RED_MUSHROOM_BLOCK : genre < 6 ? Blocks.BROWN_MUSHROOM_BLOCK : genre == 6 ? Blocks.NETHER_WART_BLOCK
				: Blocks.WARPED_WART_BLOCK).getDefaultState();
		BlockState lueur = Blocks.SHROOMLIGHT.getDefaultState();
		boolean luit = genre >= 6;
		Direction penche = Direction.byHorizontalIndex(r.nextInt(4));
		int px = x, pz = z;
		for (int i = 0; i < h; i++) {
			// le pied penche un peu a mi-hauteur
			if (taille > 0 && (i == h / 2 || taille == 2 && i == h * 3 / 4)) {
				poser(w, px + penche.getXOffset(), y + i, pz + penche.getZOffset(), pied);
				px += penche.getXOffset();
				pz += penche.getZOffset();
			}
			poser(w, px, y + i, pz, pied);
			if (taille == 2)
				for (int d = 0; d < 4; d++) {
					Direction c = Direction.byHorizontalIndex(d);
					if (i < h - 2)
						poser(w, px + c.getXOffset(), y + i, pz + c.getZOffset(), pied);
					if (i < 2) {
						Direction e = c.rotateY();
						poser(w, px + c.getXOffset() + e.getXOffset(), y + i, pz + c.getZOffset() + e.getZOffset(), pied);
					}
				}
		}
		int base = y + h - 1;
		if (genre >= 3 && genre < 6) {
			// chapeau plat au bord retombant
			for (int dx = -rayon; dx <= rayon; dx++)
				for (int dz = -rayon; dz <= rayon; dz++) {
					double d = Math.sqrt(dx * dx + dz * dz);
					if (d > rayon + 0.4)
						continue;
					boolean bord = d > rayon - 0.7;
					poser(w, px + dx, base + (bord ? 0 : 1), pz + dz, chapeau);
					if (taille == 2 && d < rayon * 0.5)
						poser(w, px + dx, base + 2, pz + dz, chapeau);
				}
		} else {
			// chapeau en cloche, plus haut pour les luisants
			double haut = rayon * (luit ? 1.1 : 0.8) + 0.6, large = rayon + 0.4;
			for (int dy = 0; dy <= haut; dy++)
				for (int dx = -rayon; dx <= rayon; dx++)
					for (int dz = -rayon; dz <= rayon; dz++) {
						double d2 = dx * dx + dz * dz;
						double dehors = d2 / (large * large) + dy * dy / (haut * haut), dedans = d2 / ((large - 1) * (large - 1)) + dy * dy / ((haut - 1) * (haut - 1));
						if (dehors <= 1 && dedans > 1)
							poser(w, px + dx, base - 1 + dy, pz + dz, luit && r.nextInt(9) == 0 ? lueur : chapeau);
					}
			for (int dy = 0; dy < haut - 1; dy++)
				poser(w, px, base + dy, pz, pied); // le pied monte jusqu'au sommet de la cloche
		}
		if (luit || taille == 2)
			for (int d = 0; d < 4; d++) {
				Direction c = Direction.byHorizontalIndex(d);
				if (luit || d % 2 == 0)
					poser(w, px + c.getXOffset(), base, pz + c.getZOffset(), lueur);
			}
	}
}
