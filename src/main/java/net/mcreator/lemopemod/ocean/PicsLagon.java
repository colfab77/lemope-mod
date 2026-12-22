package net.mcreator.lemopemod.ocean;

import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.ISeedReader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import java.util.Random;

/** Les pics de pierre du lagon : ils partent du fond et percent la surface, par groupes, moussus au-dessus de l'eau. */
public class PicsLagon extends Feature<NoFeatureConfig> {
	private static final int MER = 63;

	public PicsLagon() {
		super(NoFeatureConfig.field_236558_a_);
	}

	@Override
	public boolean generate(ISeedReader world, ChunkGenerator generator, Random r, BlockPos pos, NoFeatureConfig config) {
		if (r.nextInt(5) != 0)
			return false;
		int cx = ((pos.getX() >> 4) << 4) + 8, cz = ((pos.getZ() >> 4) << 4) + 8;
		for (int n = 2 + r.nextInt(3); n > 0; n--)
			pic(world, r, cx + r.nextInt(13) - 6, cz + r.nextInt(13) - 6, 1.8 + r.nextDouble() * 2.2);
		return true;
	}

	private static void pic(ISeedReader w, Random r, int x0, int z0, double rayon) {
		int bas = w.getHeight(Heightmap.Type.OCEAN_FLOOR_WG, x0, z0);
		if (bas > MER - 4)
			return;
		// au moins 3 blocs de haut : un sommet au niveau du fond donnait une division par zero, donc un pic infini et un crash
		int sommet = Math.max(bas + 3, MER + (r.nextInt(3) == 0 ? -4 : 3) + r.nextInt((int) (rayon * 4)));
		double px = (r.nextDouble() - 0.5) * 0.22, pz = (r.nextDouble() - 0.5) * 0.22;   // il penche un peu
		BlockPos.Mutable p = new BlockPos.Mutable();
		for (int y = bas - 2; y <= sommet; y++) {
			double t = Math.max(0, y - bas) / (double) (sommet - bas), e = rayon * (1.25 - 1.1 * t) + 0.25;
			double cx = x0 + px * (y - bas), cz = z0 + pz * (y - bas);
			int m = (int) Math.ceil(e);
			for (int x = -m; x <= m; x++)
				for (int z = -m; z <= m; z++) {
					if (Math.sqrt(x * x + z * z) > e + r.nextDouble() * 0.5 - 0.25)
						continue;
					p.setPos(cx + x, y, cz + z);
					w.setBlockState(p, roche(r, y), 2);
				}
		}
	}

	private static BlockState roche(Random r, int y) {
		int k = r.nextInt(100);
		if (y >= MER)
			return (k < 30 ? Blocks.MOSSY_COBBLESTONE : k < 45 ? Blocks.ANDESITE : Blocks.STONE).getDefaultState();
		return (k < 14 ? Blocks.PRISMARINE : k < 15 ? Blocks.SEA_LANTERN : k < 40 ? Blocks.ANDESITE : Blocks.STONE).getDefaultState();
	}
}
