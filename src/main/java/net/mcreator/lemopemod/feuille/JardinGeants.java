package net.mcreator.lemopemod.feuille;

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
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.ChunkGenerator;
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
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraft.block.material.Material;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.gobelin.ForetSpores;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Random;

/**
 * Le Jardin des Geants : le pays du peuple des feuilles (dimension du mod, voir data/lemopemodv2/dimension/arcanum_mortem.json). Des
 * fleurs hautes comme des arbres sous lesquelles on marche, des brins d'herbe geants, des fraises et des pasteques plus grosses que
 * nous, des gouttes de rosee, et les cites de {@link CiteFeuilles}. Enregistre aussi les bastions de la Foret des Spores.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class JardinGeants extends Lemopemodv2ModElements.ModElement {
	public static final ResourceLocation ID = new ResourceLocation("lemopemodv2", "jardin_des_geants");
	private static ConfiguredFeature<?, ?> jardin, cite, bastion;

	public JardinGeants(Lemopemodv2ModElements instance) {
		super(instance, 9791);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Enregistrement());
		MinecraftForge.EVENT_BUS.register(this);
	}

	/** Un decor qui se place lui-meme, une fois par troncon. */
	private interface Decor {
		boolean poser(ISeedReader w, Random r, int cx, int cz);
	}

	private static class Enregistrement {
		@SubscribeEvent
		public void biomes(RegistryEvent.Register<Biome> event) {
			BiomeAmbience ambiance = new BiomeAmbience.Builder().setFogColor(0xD8F0D0).setWaterColor(0x48C8D8).setWaterFogColor(0x1C6878)
					.withSkyColor(0x7CC8F8).withFoliageColor(0x58C028).withGrassColor(0x70CC38)
					.setMoodSound(new MoodSoundAmbience(ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("ambient.cave")), 6000, 8, 2.0D)).build();
			BiomeGenerationSettings.Builder g = new BiomeGenerationSettings.Builder().withSurfaceBuilder(SurfaceBuilder.DEFAULT.func_242929_a(
					new SurfaceBuilderConfig(Blocks.GRASS_BLOCK.getDefaultState(), Blocks.DIRT.getDefaultState(), Blocks.SAND.getDefaultState())));
			DefaultBiomeFeatures.withCavesAndCanyons(g);
			DefaultBiomeFeatures.withOverworldOres(g);
			MobSpawnInfo.Builder m = new MobSpawnInfo.Builder();
			m.withSpawner(EntityClassification.CREATURE, new MobSpawnInfo.Spawners(EntityType.BEE, 8, 2, 4));
			m.withSpawner(EntityClassification.CREATURE, new MobSpawnInfo.Spawners(EntityType.RABBIT, 5, 2, 3));
			event.getRegistry().register(new Biome.Builder().precipitation(Biome.RainType.RAIN).category(Biome.Category.PLAINS).depth(0.12F).scale(0.1F)
					.temperature(0.8F).downfall(0.7F).setEffects(ambiance).withMobSpawnSettings(m.copy()).withGenerationSettings(g.build()).build()
					.setRegistryName(ID));
		}

		@SubscribeEvent
		public void decors(RegistryEvent.Register<Feature<?>> event) {
			jardin = decor(event, "fleurs_geantes", (w, r, cx, cz) -> planter(w, r, cx << 4, cz << 4));
			cite = decor(event, "cite_feuilles", (w, r, cx, cz) -> CiteFeuilles.generer(w, cx, cz));
			bastion = decor(event, "bastion_champignon", (w, r, cx, cz) -> Bastion.generer(w, cx, cz));
		}

		private static ConfiguredFeature<?, ?> decor(RegistryEvent.Register<Feature<?>> event, String nom, Decor d) {
			Feature<NoFeatureConfig> f = new Feature<NoFeatureConfig>(NoFeatureConfig.field_236558_a_) {
				@Override
				public boolean generate(ISeedReader w, ChunkGenerator generateur, Random r, BlockPos pos, NoFeatureConfig config) {
					return d.poser(w, r, pos.getX() >> 4, pos.getZ() >> 4);
				}
			};
			event.getRegistry().register(f.setRegistryName(nom));
			ConfiguredFeature<?, ?> c = f.withConfiguration(IFeatureConfig.NO_FEATURE_CONFIG)
					.withPlacement(Placement.NOPE.configure(IPlacementConfig.NO_PLACEMENT_CONFIG));
			Registry.register(WorldGenRegistries.CONFIGURED_FEATURE, new ResourceLocation("lemopemodv2", nom), c);
			return c;
		}
	}

	@SubscribeEvent
	public void decorer(BiomeLoadingEvent event) {
		if (ID.equals(event.getName())) {
			event.getGeneration().getFeatures(GenerationStage.Decoration.SURFACE_STRUCTURES).add(() -> cite);
			event.getGeneration().getFeatures(GenerationStage.Decoration.VEGETAL_DECORATION).add(() -> jardin);
		} else if (ForetSpores.ID.equals(event.getName()))
			event.getGeneration().getFeatures(GenerationStage.Decoration.SURFACE_STRUCTURES).add(() -> bastion);
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		BiomeDictionary.addTypes(RegistryKey.getOrCreateKey(Registry.BIOME_KEY, ID), BiomeDictionary.Type.PLAINS, BiomeDictionary.Type.LUSH,
				BiomeDictionary.Type.MAGICAL);
	}

	// ------------------------------------------------------------------ vegetation d'un troncon
	private static final Block[][] ROBES = {{Blocks.WHITE_WOOL, Blocks.WHITE_WOOL}, {Blocks.PINK_WOOL, Blocks.MAGENTA_WOOL}, {Blocks.RED_WOOL, Blocks.ORANGE_WOOL},
			{Blocks.YELLOW_WOOL, Blocks.ORANGE_WOOL}, {Blocks.LIGHT_BLUE_WOOL, Blocks.BLUE_WOOL}, {Blocks.PURPLE_WOOL, Blocks.MAGENTA_WOOL}};

	private static boolean libre(BlockState s) {
		Material m = s.getMaterial();
		return m == Material.AIR || m == Material.LEAVES || m.isReplaceable() && !m.isLiquid();
	}

	private static void poser(ISeedReader w, int x, int y, int z, BlockState s) {
		BlockPos p = new BlockPos(x, y, z);
		if (y < 250 && libre(w.getBlockState(p)))
			w.setBlockState(p, s, 2);
	}

	private static void poser(ISeedReader w, int x, int y, int z, Block b) {
		poser(w, x, y, z, b.getDefaultState());
	}

	static boolean planter(ISeedReader w, Random r, int cx, int cz) {
		int[] cite = CiteFeuilles.plan(w.getSeed(), cx >> 4, cz >> 4);
		int nombre = 3 + r.nextInt(3);
		for (int i = 0; i < nombre; i++) {
			int[] p = place(w, r, cx, cz, cite, 22);
			if (p == null)
				continue;
			if (i == 0 && r.nextInt(3) > 0)
				marguerite(w, r, p[0], p[1], p[2], 15 + r.nextInt(8), 5 + r.nextInt(3));
			else if (r.nextInt(3) == 0)
				clochette(w, r, p[0], p[1], p[2]);
			else if (r.nextInt(2) == 0)
				tulipe(w, r, p[0], p[1], p[2]);
			else
				marguerite(w, r, p[0], p[1], p[2], 8 + r.nextInt(6), 3 + r.nextInt(2));
		}
		for (int i = 0; i < 7; i++) {
			int[] p = place(w, r, cx, cz, cite, 17);
			if (p != null)
				brin(w, r, p[0], p[1], p[2]);
		}
		if (r.nextInt(3) == 0) {
			int[] p = place(w, r, cx, cz, cite, 19);
			if (p != null)
				trefle(w, r, p[0], p[1], p[2]);
		}
		if (r.nextInt(5) == 0) {
			int[] p = place(w, r, cx, cz, cite, 19);
			if (p != null)
				fruit(w, r, p[0], p[1], p[2], r.nextBoolean());
		}
		if (r.nextInt(3) == 0) {
			int[] p = place(w, r, cx, cz, cite, 17);
			if (p != null)
				rosee(w, p[0], p[1], p[2]);
		}
		Block[] petites = {Blocks.GRASS, Blocks.GRASS, Blocks.GRASS, Blocks.OXEYE_DAISY, Blocks.POPPY, Blocks.DANDELION, Blocks.ALLIUM, Blocks.CORNFLOWER, Blocks.PINK_TULIP};
		for (int i = 0; i < 45; i++) {
			int[] p = place(w, r, cx, cz, cite, 16);
			if (p != null)
				poser(w, p[0], p[1], p[2], petites[r.nextInt(petites.length)]);
		}
		return true;
	}

	/** Un point d'herbe libre du troncon, loin de la cite : {x, y du premier bloc d'air, z}. */
	private static int[] place(ISeedReader w, Random r, int cx, int cz, int[] cite, int loin) {
		int x = cx + r.nextInt(16), z = cz + r.nextInt(16);
		if (Batisseur.proche(cite, x, z, loin))
			return null;
		int y = ForetSpores.sol(w, x, z);
		return w.getBlockState(new BlockPos(x, y, z)).isIn(Blocks.GRASS_BLOCK) && libre(w.getBlockState(new BlockPos(x, y + 1, z))) ? new int[]{x, y + 1, z} : null;
	}

	/** Une tige qui ondule, avec ses feuilles. Rend {x, z} du sommet. */
	private static int[] tige(ISeedReader w, Random r, int x, int y, int z, int h, boolean epaisse) {
		int sx = r.nextInt(3) - 1, sz = sx == 0 ? r.nextBoolean() ? 1 : -1 : r.nextInt(3) - 1;
		BlockState vert = Blocks.GREEN_TERRACOTTA.getDefaultState(), clair = Blocks.LIME_TERRACOTTA.getDefaultState();
		for (int i = 0; i < h; i++) {
			if (i > 0 && (i == h / 3 || i == h * 2 / 3)) {
				poser(w, x + sx, y + i - 1, z + sz, vert);
				x += sx;
				z += sz;
			}
			BlockState s = i % 5 == 4 ? clair : vert;
			poser(w, x, y + i, z, s);
			if (epaisse && i < h - 2) {
				poser(w, x + 1, y + i, z, s);
				poser(w, x, y + i, z + 1, s);
				poser(w, x + 1, y + i, z + 1, s);
			}
			if (i > 2 && i < h - 4 && i % 5 == 3)
				feuille(w, r, x, y + i, z, epaisse ? 6 : 4);
		}
		return new int[]{x, z};
	}

	/** Une longue feuille arquee : elle monte puis retombe. */
	private static void feuille(ISeedReader w, Random r, int x, int y, int z, int l) {
		double a = r.nextDouble() * Math.PI * 2, c = Math.cos(a), s = Math.sin(a);
		BlockState f = Batisseur.feuilles(r.nextBoolean() ? Blocks.OAK_LEAVES : Blocks.JUNGLE_LEAVES);
		for (double i = 1; i <= l; i += 0.5) {
			double large = 1.3 * Math.sin(Math.PI * i / (l + 0.6)), dy = 1.6 * Math.sin(Math.PI * 0.85 * i / l);
			for (double b = -large; b <= large; b += 0.5)
				poser(w, (int) Math.round(x + c * i - s * b), y + (int) Math.round(dy), (int) Math.round(z + s * i + c * b), f);
		}
	}

	/** Une marguerite haute comme un arbre : on marche a l'ombre de ses petales. */
	private static void marguerite(ISeedReader w, Random r, int x, int y, int z, int h, int rayon) {
		int[] t = tige(w, r, x, y, z, h, rayon >= 5);
		Block[] robe = ROBES[r.nextInt(ROBES.length)];
		int petales = rayon < 4 ? 5 : 6 + r.nextInt(3);
		double coeur = rayon * 0.34, tourne = r.nextDouble() * Math.PI;
		for (int dx = -rayon; dx <= rayon; dx++)
			for (int dz = -rayon; dz <= rayon; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz), onde = Math.abs(Math.cos((Math.atan2(dz, dx) + tourne) * petales / 2));
				if (d > (rayon + 0.3) * (0.52 + 0.48 * Math.sqrt(onde)))
					continue;
				if (d <= coeur + 0.3) {
					poser(w, t[0] + dx, y + h, t[1] + dz, d < 1 ? Blocks.SHROOMLIGHT : Blocks.YELLOW_TERRACOTTA);
					poser(w, t[0] + dx, y + h + 1, t[1] + dz, robe[0] == Blocks.YELLOW_WOOL ? Blocks.BROWN_WOOL : Blocks.YELLOW_WOOL);
				} else
					poser(w, t[0] + dx, y + h + (d > rayon * 0.78 ? 0 : 1), t[1] + dz, onde < 0.45 ? robe[1] : robe[0]);
			}
	}

	private static void tulipe(ISeedReader w, Random r, int x, int y, int z) {
		int h = 7 + r.nextInt(6);
		int[] t = tige(w, r, x, y, z, h, false);
		Block[] robe = ROBES[r.nextInt(ROBES.length)];
		for (int v = 0; v <= 5; v++)
			for (int dx = -2; dx <= 2; dx++)
				for (int dz = -2; dz <= 2; dz++) {
					int d2 = dx * dx + dz * dz;
					if (v == 0 ? d2 <= 2 : d2 >= 4 && d2 <= 5 && (v < 5 || dx == 0 || dz == 0))
						poser(w, t[0] + dx, y + h + v, t[1] + dz, v < 2 ? robe[1] : robe[0]);
				}
		poser(w, t[0], y + h + 1, t[1], Blocks.SHROOMLIGHT);
	}

	/** Une crosse d'ou pend une clochette allumee. */
	private static void clochette(ISeedReader w, Random r, int x, int y, int z) {
		int h = 10 + r.nextInt(5), sx = r.nextBoolean() ? 1 : -1;
		int[] t = tige(w, r, x, y, z, h, false);
		for (int i = 0; i <= 4; i++)
			poser(w, t[0] + sx * i, y + h + (i == 0 || i == 4 ? 0 : 1), t[1], Blocks.GREEN_TERRACOTTA);
		int bx = t[0] + sx * 4, by = y + h - 1;
		Block laine = r.nextBoolean() ? Blocks.PURPLE_WOOL : Blocks.LIGHT_BLUE_WOOL;
		for (int v = 0; v <= 4; v++) {
			int rayon = v == 0 ? 1 : 2;
			for (int dx = -3; dx <= 3; dx++)
				for (int dz = -3; dz <= 3; dz++) {
					int d2 = dx * dx + dz * dz;
					if (v == 0 ? d2 <= 2 : v < 4 ? d2 >= 4 && d2 <= 5 : d2 > 5 && d2 <= 10 && (dx + dz & 1) == 0)
						poser(w, bx + dx, by - v, t[1] + dz, v == 4 ? Blocks.WHITE_WOOL : laine);
				}
			if (rayon == 2 && v < 3)
				poser(w, bx, by - v, t[1], v == 2 ? Blocks.SHROOMLIGHT : Blocks.YELLOW_TERRACOTTA);
		}
	}

	/** Un brin d'herbe geant, courbe comme sous le vent. */
	private static void brin(ISeedReader w, Random r, int x, int y, int z) {
		int h = 5 + r.nextInt(6);
		double a = r.nextDouble() * Math.PI * 2, loin = 1.5 + r.nextDouble() * 2.5;
		for (int i = 0; i < h; i++) {
			double k = i / (double) h, d = loin * k * k;
			int px = (int) Math.round(x + Math.cos(a) * d), pz = (int) Math.round(z + Math.sin(a) * d);
			BlockState s = (i < h / 2 ? Blocks.GREEN_CONCRETE : Blocks.LIME_CONCRETE).getDefaultState();
			poser(w, px, y + i, pz, s);
			if (i < h / 3)
				poser(w, px + (Math.abs(Math.sin(a)) > 0.7 ? 1 : 0), y + i, pz + (Math.abs(Math.sin(a)) > 0.7 ? 0 : 1), s);
		}
	}

	/** Un trefle (a quatre feuilles une fois sur dix, avec un bloc d'emeraude au coeur). */
	private static void trefle(ISeedReader w, Random r, int x, int y, int z) {
		int h = 4 + r.nextInt(3), n = r.nextInt(10) == 0 ? 4 : 3;
		for (int i = 0; i < h; i++)
			poser(w, x, y + i, z, Blocks.LIME_TERRACOTTA);
		for (int k = 0; k < n; k++) {
			double a = Math.PI * 2 * k / n + 0.4;
			int px = (int) Math.round(x + Math.cos(a) * 2.6), pz = (int) Math.round(z + Math.sin(a) * 2.6);
			for (int dx = -2; dx <= 2; dx++)
				for (int dz = -2; dz <= 2; dz++)
					if (dx * dx + dz * dz <= 5)
						poser(w, px + dx, y + h, pz + dz, dx == 0 && dz == 0 ? Blocks.LIME_WOOL : Blocks.GREEN_WOOL);
		}
		poser(w, x, y + h, z, n == 4 ? Blocks.EMERALD_BLOCK : Blocks.LIME_WOOL);
	}

	/** Une fraise ou une pasteque plus grosse que nous, posee dans l'herbe. */
	private static void fruit(ISeedReader w, Random r, int x, int y, int z, boolean fraise) {
		int h = fraise ? 6 : 5;
		for (int v = 0; v <= h; v++) {
			double k = v / (double) h, rayon = fraise ? 2.9 * Math.sqrt(Math.max(0, 1 - Math.pow(1 - k, 2) * 0.85)) * (k > 0.85 ? 0.8 : 1) : 3.1 * Math.sqrt(1 - Math.pow(2 * k - 1, 2) * 0.75);
			for (int dx = -3; dx <= 3; dx++)
				for (int dz = -3; dz <= 3; dz++)
					if (dx * dx + dz * dz <= rayon * rayon)
						poser(w, x + dx, y + v - 1, z + dz, !fraise ? Blocks.MELON : Math.floorMod(dx * 5 + dz * 3 + v * 7, 11) == 0 ? Blocks.YELLOW_CONCRETE : Blocks.RED_CONCRETE);
		}
		for (int dx = -2; dx <= 2; dx++)
			for (int dz = -2; dz <= 2; dz++)
				if (fraise && (dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz)))
					poser(w, x + dx, y + h, z + dz, Batisseur.feuilles(Blocks.OAK_LEAVES));
		poser(w, x, y + h, z, Blocks.GREEN_TERRACOTTA);
		poser(w, x, y + h + 1, z, Blocks.GREEN_TERRACOTTA);
	}

	/** Une grosse goutte de rosee. */
	private static void rosee(ISeedReader w, int x, int y, int z) {
		for (int dx = -1; dx <= 1; dx++)
			for (int dz = -1; dz <= 1; dz++)
				for (int v = 0; v < 3; v++)
					if (v < 2 || dx == 0 || dz == 0)
						poser(w, x + dx, y + v, z + dz, dx == 0 && dz == 0 && v == 1 ? Blocks.SEA_LANTERN : Blocks.LIGHT_BLUE_STAINED_GLASS);
	}
}
