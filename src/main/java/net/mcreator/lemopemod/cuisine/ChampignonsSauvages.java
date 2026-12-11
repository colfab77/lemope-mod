package net.mcreator.lemopemod.cuisine;

import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.ISeedReader;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Direction;
import net.minecraft.fluid.Fluids;
import net.minecraft.block.material.Material;
import net.minecraft.block.BlockState;

import java.util.Random;

/**
 * Les champignons sauvages, une fois par tronçon de monde :
 * - en surface : cepes (et faux-cepes) dans les forets, girolles dans les forets de sapins, trompettes dans les forets
 *   sombres et les terres du necromancien, morilles rares dans les savanes et les terres brulees ;
 * - sous terre : pieds-de-mouton pres de l'eau, champignons lumineux des profondeurs tout en bas.
 */
public class ChampignonsSauvages extends Feature<NoFeatureConfig> {
	public ChampignonsSauvages() {
		super(NoFeatureConfig.field_236558_a_);
	}

	@Override
	public boolean generate(ISeedReader w, ChunkGenerator g, Random r, BlockPos origine, NoFeatureConfig config) {
		int x0 = (origine.getX() >> 4) << 4, z0 = (origine.getZ() >> 4) << 4;
		boolean pose = false;
		// --- surface
		if (r.nextInt(3) == 0) {
			int x = x0 + 2 + r.nextInt(12), z = z0 + 2 + r.nextInt(12);
			BlockPos p = new BlockPos(x, w.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x, z), z);
			Champignon c = surface(w, p, r);
			if (c != null)
				pose |= groupe(w, p, c, r, false);
		}
		// --- sous terre
		for (int i = 0; i < 4; i++) {
			int x = x0 + r.nextInt(16), z = z0 + r.nextInt(16), y = 6 + r.nextInt(46);
			BlockPos p = sol(w, new BlockPos(x, y, z));
			if (p == null)
				continue;
			Champignon c = p.getY() < 24 ? Champignon.PROFONDEURS : eauProche(w, p) ? Champignon.PIED_MOUTON : null;
			if (c != null && r.nextInt(c == Champignon.PROFONDEURS ? 3 : 2) == 0)
				pose |= groupe(w, p, c, r, true);
		}
		return pose;
	}

	private static String nomBiome(ISeedReader w, Biome b) {
		try {
			ResourceLocation id = w.func_241828_r().getRegistry(Registry.BIOME_KEY).getKey(b);
			return id == null ? "" : id.getPath();
		} catch (Exception e) {
			return "";
		}
	}

	private static Champignon surface(ISeedReader w, BlockPos p, Random r) {
		Biome b = w.getBiome(p);
		String n = nomBiome(w, b);
		Biome.Category c = b.getCategory();
		if (n.contains("dark_forest") || n.contains("macabre") || n.contains("necro") || n.contains("squelet"))
			return Champignon.TROMPETTE;
		if (c == Biome.Category.TAIGA)
			return r.nextInt(5) < 3 ? Champignon.GIROLLE : r.nextBoolean() ? Champignon.CEPE : Champignon.FAUX_CEPE;
		if (c == Biome.Category.FOREST) {
			int t = r.nextInt(10);
			return t < 5 ? Champignon.CEPE : t < 8 ? Champignon.FAUX_CEPE : t < 9 ? Champignon.GIROLLE : Champignon.MORILLE;
		}
		if ((c == Biome.Category.SAVANNA || c == Biome.Category.MESA || n.contains("braise") || n.contains("secheresse")) && r.nextInt(4) == 0)
			return Champignon.MORILLE;
		return null;
	}

	/** Descend jusqu'a trouver de l'air pose sur de la roche (une grotte), ou null. */
	private static BlockPos sol(ISeedReader w, BlockPos p) {
		if (!w.isAirBlock(p))
			return null;
		for (int i = 0; i < 12 && p.getY() > 2; i++) {
			BlockState s = w.getBlockState(p.down());
			if (s.getMaterial() == Material.ROCK && s.isSolidSide(w, p.down(), Direction.UP))
				return p;
			if (!w.isAirBlock(p.down()))
				return null;
			p = p.down();
		}
		return null;
	}

	private static boolean eauProche(ISeedReader w, BlockPos p) {
		for (BlockPos q : BlockPos.getAllInBoxMutable(p.add(-3, -1, -3), p.add(3, 1, 3)))
			if (w.getFluidState(q).getFluid() == Fluids.WATER || w.getFluidState(q).getFluid() == Fluids.FLOWING_WATER)
				return true;
		return false;
	}

	/** Pose 2 a 5 champignons autour de p. */
	private static boolean groupe(ISeedReader w, BlockPos p, Champignon c, Random r, boolean grotte) {
		BlockState etat = c.bloc().getDefaultState();
		boolean pose = false;
		int n = 2 + r.nextInt(4);
		for (int i = 0; i < n * 3 && n > 0; i++) {
			BlockPos q = p.add(r.nextInt(5) - 2, r.nextInt(3) - 1, r.nextInt(5) - 2);
			if (!w.isAirBlock(q))
				continue;
			BlockState sol = w.getBlockState(q.down());
			boolean bon = grotte ? sol.getMaterial() == Material.ROCK
					: sol.getMaterial() == Material.EARTH || sol.getMaterial() == Material.ORGANIC;
			if (bon && sol.isSolidSide(w, q.down(), Direction.UP)) {
				w.setBlockState(q, etat, 2);
				pose = true;
				n--;
			}
		}
		return pose;
	}
}
