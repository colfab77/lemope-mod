package net.mcreator.lemopemod.feuille;

import net.minecraft.world.ISeedReader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.LockableLootTileEntity;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.gobelin.ForetSpores;

import java.util.Random;
import java.util.Arrays;

/**
 * Outils communs de la cite des feuilles et du bastion des champignons. Coordonnees locales : y = 0 est le sol, l'entree est au sud
 * (z positif), et le tout tourne de « tour » quarts. Rien ne doit depasser 15 blocs du centre (troncons voisins).
 */
abstract class Batisseur {
	protected final ISeedReader w;
	protected final Random r;
	private final int cx, cz, tour;
	private int y0;

	/** plan : {x, z, orientation, chef (0 ou 1)}. */
	Batisseur(ISeedReader w, int[] plan) {
		this.w = w;
		this.r = new Random(w.getSeed() ^ plan[0] * 31L ^ plan[1] * 1009L);
		this.cx = plan[0];
		this.cz = plan[1];
		this.tour = plan[2];
	}

	/**
	 * Emplacement prevu dans le carre de « maille » troncons qui contient ce troncon, tire de la graine du monde : la vegetation peut
	 * donc savoir ou sont les batiments et s'en ecarter.
	 */
	static int[] plan(long graine, int cx, int cz, int maille, long sel, int unSurChef) {
		int gx = Math.floorDiv(cx, maille), gz = Math.floorDiv(cz, maille);
		Random r = new Random(graine ^ gx * 341873128712L ^ gz * 132897987541L ^ sel);
		r.nextInt();
		int tx = gx * maille + 1 + r.nextInt(maille - 2), tz = gz * maille + 1 + r.nextInt(maille - 2);
		return new int[]{tx * 16 + 4 + r.nextInt(8), tz * 16 + 4 + r.nextInt(8), r.nextInt(4), r.nextInt(unSurChef) == 0 ? 1 : 0};
	}

	static boolean proche(int[] p, int x, int z, int d) {
		int dx = x - p[0], dz = z - p[1];
		return dx * dx + dz * dz < d * d;
	}

	protected BlockPos p(int x, int y, int z) {
		for (int i = 0; i < this.tour; i++) {
			int t = x;
			x = -z;
			z = t;
		}
		return new BlockPos(this.cx + x, this.y0 + y, this.cz + z);
	}

	protected Direction dir(Direction d) {
		for (int i = 0; i < this.tour; i++)
			d = d.rotateY();
		return d;
	}

	protected void set(int x, int y, int z, BlockState s) {
		BlockPos q = p(x, y, z);
		if (q.getY() > 1 && q.getY() < 250)
			this.w.setBlockState(q, s, 2);
	}

	protected void set(int x, int y, int z, Block b) {
		set(x, y, z, b.getDefaultState());
	}

	protected boolean vide(int x, int y, int z) {
		return this.w.isAirBlock(p(x, y, z));
	}

	protected static BlockState feuilles(Block b) {
		return b.getDefaultState().with(LeavesBlock.PERSISTENT, true);
	}

	protected BlockState buche(Block b, Direction.Axis axe) {
		boolean tourne = this.tour % 2 == 1;
		return b.getDefaultState().with(RotatedPillarBlock.AXIS,
				axe == Direction.Axis.Y ? axe : (axe == Direction.Axis.X) != tourne ? Direction.Axis.X : Direction.Axis.Z);
	}

	protected static BlockState lanterne() {
		return Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true);
	}

	protected void escalier(int x, int y, int z, Block b, Direction vers) {
		set(x, y, z, b.getDefaultState().with(BlockStateProperties.HORIZONTAL_FACING, dir(vers)));
	}

	/** Coffre tourne vers « face », ou tonneau si face vaut UP. */
	protected void coffre(int x, int y, int z, Direction face, ResourceLocation table) {
		set(x, y, z, face == Direction.UP ? Blocks.BARREL.getDefaultState().with(BlockStateProperties.FACING, face)
				: Blocks.CHEST.getDefaultState().with(BlockStateProperties.HORIZONTAL_FACING, dir(face)));
		TileEntity t = this.w.getTileEntity(p(x, y, z));
		if (t instanceof LockableLootTileEntity)
			((LockableLootTileEntity) t).setLootTable(table, this.r.nextLong());
	}

	protected <T extends MobEntity> T poster(EntityType<T> t, int x, int y, int z) {
		T m = t.create(this.w.getWorld());
		if (m == null)
			return null;
		BlockPos q = p(x, y, z);
		m.setLocationAndAngles(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, this.r.nextFloat() * 360F, 0F);
		m.onInitialSpawn(this.w, this.w.getDifficultyForLocation(q), SpawnReason.STRUCTURE, null, null);
		this.w.addEntity(m);
		return m;
	}

	/** Le bloc de surface de la place. */
	protected abstract BlockState dalle(int x, int z);

	/** Aplanit un disque et adoucit le bord. Refuse les pentes trop fortes et les lacs. */
	protected boolean terrasser(int rayon, int bord, int haut, Block talus) {
		int n = bord * 2 + 1, k = 0, eau = 0;
		int[][] h = new int[n][n];
		int[] tri = new int[n * n];
		for (int dx = -bord; dx <= bord; dx++)
			for (int dz = -bord; dz <= bord; dz++) {
				if (dx * dx + dz * dz > (bord + 0.5) * (bord + 0.5))
					continue;
				int y = ForetSpores.sol(this.w, this.cx + dx, this.cz + dz);
				h[dx + bord][dz + bord] = y;
				if (dx * dx + dz * dz <= rayon * rayon) {
					tri[k++] = y;
					if (this.w.getBlockState(new BlockPos(this.cx + dx, y + 1, this.cz + dz)).getMaterial().isLiquid())
						eau++;
				}
			}
		Arrays.sort(tri, 0, k);
		if (eau > k / 5 || tri[k * 9 / 10] - tri[k / 10] > 10 || tri[k / 2] < 24)
			return false;
		this.y0 = Math.max(tri[k / 2], this.w.getSeaLevel());
		for (int dx = -bord; dx <= bord; dx++)
			for (int dz = -bord; dz <= bord; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz);
				if (d > bord + 0.5)
					continue;
				int y = h[dx + bord][dz + bord], marge = d <= rayon + 0.8 ? 0 : (int) Math.ceil((d - rayon - 0.8) * 2.5);
				int but = Math.max(this.y0 - marge, Math.min(this.y0 + marge, y)), x = this.cx + dx, z = this.cz + dz;
				for (int v = Math.min(y, but - 3) + 1; v < but; v++)
					if (!this.w.getBlockState(new BlockPos(x, v, z)).isSolid())
						this.w.setBlockState(new BlockPos(x, v, z), Blocks.DIRT.getDefaultState(), 2);
				this.w.setBlockState(new BlockPos(x, but, z), talus.getDefaultState(), 2);
				for (int v = but + 1; v <= (marge == 0 ? this.y0 + haut : Math.max(y, but)); v++)
					if (!this.w.isAirBlock(new BlockPos(x, v, z)))
						this.w.setBlockState(new BlockPos(x, v, z), Blocks.AIR.getDefaultState(), 2);
			}
		for (int x = -rayon; x <= rayon; x++)
			for (int z = -rayon; z <= rayon; z++)
				if (x * x + z * z <= (rayon + 0.5) * (rayon + 0.5))
					set(x, 0, z, dalle(x, z));
		return true;
	}
}
