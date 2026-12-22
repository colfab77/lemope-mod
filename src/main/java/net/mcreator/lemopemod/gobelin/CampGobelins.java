package net.mcreator.lemopemod.gobelin;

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
import net.minecraft.block.StairsBlock;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.FourWayBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Random;
import java.util.List;
import java.util.Arrays;
import java.util.ArrayList;

/**
 * Les camps de la Foret des Spores : palissade, tentes, tour de guet, cage, feu et garnison qui ne disparait pas. Un camp ordinaire
 * cache une taniere sous terre avec son tresor ; un camp sur quatre est royal, avec un trone et le Roi des gobelins.
 * <p>
 * Au plus un camp par carre de {@link #MAILLE} troncons, a une place tiree de la graine du monde : la vegetation peut donc savoir
 * ou sont les camps et s'en ecarter. Tout tient a moins de 14 blocs du centre, donc dans les troncons voisins.
 */
public final class CampGobelins {
	static final int MAILLE = 8;
	private static final int RAYON = 10, BORD = 13;
	private static final ResourceLocation TENTE = new ResourceLocation("lemopemodv2", "chests/camp_gobelin"),
			TRESOR = new ResourceLocation("lemopemodv2", "chests/tresor_gobelin");

	private CampGobelins() {
	}

	/** {x, z, orientation, royal (0 ou 1)} du camp prevu dans le carre de ce troncon. */
	public static int[] plan(long graine, int cx, int cz) {
		int gx = Math.floorDiv(cx, MAILLE), gz = Math.floorDiv(cz, MAILLE);
		Random r = new Random(graine ^ gx * 341873128712L ^ gz * 132897987541L ^ 0x60B11AL);
		r.nextInt();
		int tx = gx * MAILLE + 1 + r.nextInt(MAILLE - 2), tz = gz * MAILLE + 1 + r.nextInt(MAILLE - 2);
		return new int[]{tx * 16 + 4 + r.nextInt(8), tz * 16 + 4 + r.nextInt(8), r.nextInt(4), r.nextInt(4) == 0 ? 1 : 0};
	}

	/** Un camp est-il prevu a moins de d blocs (d < 20) ? */
	static boolean proche(long graine, int x, int z, int d) {
		int[] p = plan(graine, x >> 4, z >> 4);
		int dx = x - p[0], dz = z - p[1];
		return dx * dx + dz * dz < d * d;
	}

	static boolean generer(ISeedReader w, int cx, int cz) {
		int[] p = plan(w.getSeed(), cx, cz);
		if (p[0] >> 4 != cx || p[1] >> 4 != cz)
			return false;
		return new Chantier(w, new Random(w.getSeed() ^ p[0] * 31L ^ p[1] * 1009L), p[0], p[1], p[2]).batir(p[3] == 1);
	}

	/** Un camp en construction. Coordonnees locales : le portail est au sud (z positif), le tout tourne de « tour » quarts. */
	static final class Chantier {
		private final ISeedReader w;
		private final Random r;
		private final int cx, cz, tour;
		/** Niveau du dernier bloc de sol dans le camp. */
		private int y0;
		private final List<BlockPos> grilles = new ArrayList<>();

		Chantier(ISeedReader w, Random r, int cx, int cz, int tour) {
			this.w = w;
			this.r = r;
			this.cx = cx;
			this.cz = cz;
			this.tour = tour;
		}

		private BlockPos p(int x, int y, int z) {
			for (int i = 0; i < this.tour; i++) {
				int t = x;
				x = -z;
				z = t;
			}
			return new BlockPos(this.cx + x, this.y0 + y, this.cz + z);
		}

		private Direction dir(Direction d) {
			for (int i = 0; i < this.tour; i++)
				d = d.rotateY();
			return d;
		}

		private void set(int x, int y, int z, BlockState s) {
			this.w.setBlockState(p(x, y, z), s, 2);
		}

		private void set(int x, int y, int z, Block b) {
			set(x, y, z, b.getDefaultState());
		}

		/** Barriere ou barreaux : reliee a ses voisins une fois le camp fini. */
		private void grille(int x, int y, int z, Block b) {
			set(x, y, z, b);
			this.grilles.add(p(x, y, z));
		}

		private BlockState buche(Block b, Direction.Axis axe) {
			boolean tourne = this.tour % 2 == 1;
			return b.getDefaultState().with(RotatedPillarBlock.AXIS,
					axe == Direction.Axis.Y ? axe : (axe == Direction.Axis.X) != tourne ? Direction.Axis.X : Direction.Axis.Z);
		}

		boolean batir(boolean royal) {
			if (!terrasser())
				return false;
			palissade();
			foyer();
			tente(-4, -1, -1, 0, Blocks.BROWN_WOOL, true);
			tente(4, -1, 1, 0, Blocks.RED_WOOL, false);
			tourDeGuet(5, 6);
			cage(-5, 6);
			if (royal)
				trone();
			else
				taniere();
			for (BlockPos g : this.grilles)
				relier(g);
			garnison(royal);
			return true;
		}

		// -------------------------------------------------------------- terrain
		/** Aplanit le camp et adoucit le bord. Refuse les pentes trop fortes et les lacs. */
		private boolean terrasser() {
			int n = BORD * 2 + 1;
			int[][] h = new int[n][n];
			int[] tri = new int[n * n];
			int k = 0, eau = 0;
			for (int dx = -BORD; dx <= BORD; dx++)
				for (int dz = -BORD; dz <= BORD; dz++) {
					if (dx * dx + dz * dz > (BORD + 0.5) * (BORD + 0.5))
						continue;
					int y = ForetSpores.sol(this.w, this.cx + dx, this.cz + dz);
					h[dx + BORD][dz + BORD] = y;
					if (dx * dx + dz * dz <= RAYON * RAYON) {
						tri[k++] = y;
						if (this.w.getBlockState(new BlockPos(this.cx + dx, y + 1, this.cz + dz)).getMaterial().isLiquid())
							eau++;
					}
				}
			Arrays.sort(tri, 0, k);
			if (eau > k / 5 || tri[k * 9 / 10] - tri[k / 10] > 10 || tri[k / 2] < 24)
				return false;
			this.y0 = Math.max(tri[k / 2], this.w.getSeaLevel());
			for (int dx = -BORD; dx <= BORD; dx++)
				for (int dz = -BORD; dz <= BORD; dz++) {
					double d = Math.sqrt(dx * dx + dz * dz);
					if (d > BORD + 0.5)
						continue;
					int y = h[dx + BORD][dz + BORD], marge = d <= RAYON + 0.8 ? 0 : (int) Math.ceil((d - RAYON - 0.8) * 2.5);
					int but = Math.max(this.y0 - marge, Math.min(this.y0 + marge, y));
					int x = this.cx + dx, z = this.cz + dz;
					for (int v = Math.min(y, but - 2) + 1; v < but; v++)
						combler(x, v, z);
					this.w.setBlockState(new BlockPos(x, but, z), marge == 0 ? pietine() : Blocks.MYCELIUM.getDefaultState(), 2);
					int haut = marge == 0 ? this.y0 + 15 : Math.max(y, but);
					for (int v = but + 1; v <= haut; v++)
						if (!this.w.isAirBlock(new BlockPos(x, v, z)))
							this.w.setBlockState(new BlockPos(x, v, z), Blocks.AIR.getDefaultState(), 2);
				}
			return true;
		}

		private void combler(int x, int y, int z) {
			BlockPos p = new BlockPos(x, y, z);
			if (!this.w.getBlockState(p).isSolid())
				this.w.setBlockState(p, Blocks.DIRT.getDefaultState(), 2);
		}

		/** Un sol sale et pietine. */
		private BlockState pietine() {
			int n = this.r.nextInt(20);
			return (n < 9 ? Blocks.COARSE_DIRT : n < 13 ? Blocks.PODZOL : n < 17 ? Blocks.GRAVEL : Blocks.MYCELIUM).getDefaultState();
		}

		// -------------------------------------------------------------- dehors
		private void palissade() {
			Block[] bois = {Blocks.SPRUCE_LOG, Blocks.STRIPPED_SPRUCE_LOG, Blocks.DARK_OAK_LOG, Blocks.SPRUCE_LOG};
			for (int x = -RAYON - 1; x <= RAYON + 1; x++)
				for (int z = -RAYON - 1; z <= RAYON + 1; z++) {
					double d = Math.sqrt(x * x + z * z);
					if (d < RAYON - 0.5 || d >= RAYON + 0.5 || z > 0 && Math.abs(x) <= 2)
						continue;
					int h = 3 + this.r.nextInt(3) / 2 + this.r.nextInt(2);
					Block b = bois[this.r.nextInt(bois.length)];
					for (int y = 1; y <= h; y++)
						set(x, y, z, b);
					int t = this.r.nextInt(12);
					if (t < 5)
						set(x, h + 1, z, Blocks.SPRUCE_FENCE); // pieu taille en pointe
					else if (t == 5)
						crane(x, h + 1, z);
				}
			// le portail : deux gros poteaux, un linteau et la banniere rouge du clan
			for (int s = -1; s <= 1; s += 2) {
				for (int y = 1; y <= 6; y++)
					set(s * 2, y, RAYON, Blocks.DARK_OAK_LOG);
				crane(s * 2, 7, RAYON);
				set(s * 2, 4, RAYON + 1, Blocks.RED_WALL_BANNER.getDefaultState().with(BlockStateProperties.HORIZONTAL_FACING, dir(Direction.SOUTH)));
				set(s * 3, 1, RAYON + 1, Blocks.BONE_BLOCK);
				crane(s * 3, 2, RAYON + 1);
			}
			for (int x = -1; x <= 1; x++)
				set(x, 6, RAYON, buche(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
			set(0, 5, RAYON, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
		}

		private void crane(int x, int y, int z) {
			set(x, y, z, Blocks.SKELETON_SKULL.getDefaultState().with(BlockStateProperties.ROTATION_0_15, this.r.nextInt(16)));
		}

		private void foyer() {
			set(0, 1, 0, Blocks.CAMPFIRE);
			for (int d = 0; d < 4; d++) {
				Direction c = Direction.byHorizontalIndex(d);
				set(c.getXOffset(), 0, c.getZOffset(), Blocks.COBBLESTONE);
			}
			set(0, 0, 0, Blocks.COBBLESTONE);
			set(-1, 1, 3, buche(Blocks.SPRUCE_LOG, Direction.Axis.X));
			set(0, 1, 3, buche(Blocks.SPRUCE_LOG, Direction.Axis.X));
			set(2, 1, 2, Blocks.CAULDRON);
			set(-2, 1, -2, Blocks.BONE_BLOCK);
			set(3, 1, -3, Blocks.HAY_BLOCK);
			// le totem de la Main Rouge
			set(3, 1, 8, Blocks.BONE_BLOCK);
			set(3, 2, 8, Blocks.DARK_OAK_FENCE);
			set(3, 3, 8, Blocks.RED_WOOL);
			crane(3, 4, 8);
		}

		/** Tente en peaux : l'ouverture est en (x, z), elle s'enfonce de cinq blocs dans la direction (sx, sz). */
		private void tente(int x, int z, int sx, int sz, Block toile, boolean coffre) {
			for (int a = 0; a < 5; a++)
				for (int b = -2; b <= 2; b++) {
					int px = x + sx * a + (sx == 0 ? b : 0), pz = z + sz * a + (sz == 0 ? b : 0);
					int toit = 3 - Math.abs(b);
					Block t = a % 4 == 2 ? Blocks.BLACK_WOOL : toile;
					set(px, toit, pz, a == 0 && b == 0 ? buche(Blocks.STRIPPED_SPRUCE_LOG, sx == 0 ? Direction.Axis.Z : Direction.Axis.X) : t.getDefaultState());
					if (a == 4)
						for (int y = 1; y < toit; y++)
							set(px, y, pz, t);
					else if (Math.abs(b) < 2 && a > 0 && this.r.nextInt(3) > 0)
						set(px, 1, pz, this.r.nextBoolean() ? Blocks.BROWN_CARPET : Blocks.GRAY_CARPET);
				}
			int fx = x + sx * 3, fz = z + sz * 3;
			Direction vers = dir(Direction.getFacingFromVector(-sx, 0, -sz));
			if (coffre)
				coffre(fx, 1, fz, Blocks.CHEST.getDefaultState().with(BlockStateProperties.HORIZONTAL_FACING, vers), TENTE);
			else
				coffre(fx, 1, fz, Blocks.BARREL.getDefaultState().with(BlockStateProperties.FACING, Direction.UP), TENTE);
			set(fx + (sx == 0 ? 1 : 0), 1, fz + (sz == 0 ? 1 : 0), Blocks.HAY_BLOCK);
		}

		private void coffre(int x, int y, int z, BlockState s, ResourceLocation table) {
			set(x, y, z, s);
			TileEntity t = this.w.getTileEntity(p(x, y, z));
			if (t instanceof LockableLootTileEntity)
				((LockableLootTileEntity) t).setLootTable(table, this.r.nextLong());
		}

		private void tourDeGuet(int x, int z) {
			for (int dx = -1; dx <= 1; dx++)
				for (int dz = -1; dz <= 1; dz++) {
					boolean coin = dx != 0 && dz != 0, echelle = dx == 0 && dz == -1;
					for (int y = 1; y <= 6; y++)
						if (coin || dx == 0 && dz == 0 && y < 6)
							set(x + dx, y, z + dz, coin ? Blocks.SPRUCE_LOG : Blocks.STRIPPED_SPRUCE_LOG);
					if (!echelle)
						set(x + dx, 6, z + dz, coin ? Blocks.SPRUCE_LOG : Blocks.SPRUCE_PLANKS);
					if (coin) {
						grille(x + dx, 7, z + dz, Blocks.SPRUCE_FENCE);
						grille(x + dx, 8, z + dz, Blocks.SPRUCE_FENCE);
					} else if (!echelle && (dx != 0 || dz != 0))
						grille(x + dx, 7, z + dz, Blocks.SPRUCE_FENCE);
					set(x + dx, 9, z + dz, dx == 0 && dz == 0 ? Blocks.SPRUCE_PLANKS : Blocks.SPRUCE_SLAB);
				}
			for (int y = 1; y <= 5; y++)
				set(x, y, z - 1, Blocks.LADDER.getDefaultState().with(BlockStateProperties.HORIZONTAL_FACING, dir(Direction.NORTH)));
			crane(x, 10, z);
		}

		private void cage(int x, int z) {
			for (int dx = -1; dx <= 1; dx++)
				for (int dz = -1; dz <= 1; dz++) {
					if (dx != 0 || dz != 0)
						for (int y = 1; y <= 2; y++)
							grille(x + dx, y, z + dz, Blocks.IRON_BARS);
					set(x + dx, 3, z + dz, dx == 0 && dz == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.DARK_OAK_SLAB);
				}
			crane(x, 1, z);
			set(x, 2, z, Blocks.COBWEB);
		}

		private void relier(BlockPos g) {
			BlockState s = this.w.getBlockState(g);
			if (!(s.getBlock() instanceof FourWayBlock))
				return;
			this.w.setBlockState(g, s.with(FourWayBlock.NORTH, tient(s, g.north())).with(FourWayBlock.SOUTH, tient(s, g.south()))
					.with(FourWayBlock.EAST, tient(s, g.east())).with(FourWayBlock.WEST, tient(s, g.west())), 2);
		}

		private boolean tient(BlockState s, BlockPos v) {
			return this.w.getBlockState(v).getBlock() == s.getBlock();
		}

		// -------------------------------------------------------------- taniere
		/** Un tertre face au feu : son escalier s'enfonce vers le nord dans une salle a deux ailes, le dortoir et le tresor de la bande. */
		private void taniere() {
			// parois de la salle, puis du passage
			for (int x = -6; x <= 6; x++)
				for (int z = -12; z <= -2; z++)
					for (int y = -8; y <= -3; y++)
						if (Math.abs(x) == 6 || z == -12 || z == -2 || y == -8 || y == -3)
							paroi(x, y, z);
			for (int z = -9; z <= -3; z++)
				for (int y = -2; y <= 0; y++)
					for (int x = -2; x <= 2; x++)
						if (Math.abs(x) == 2 || y == z + 7)
							paroi(x, y, z);
			for (int x = -5; x <= 5; x++)
				for (int z = -11; z <= -3; z++)
					for (int y = -7; y <= -4; y++)
						set(x, y, z, Blocks.CAVE_AIR);
			for (int i = 0; i < 8; i++)
				for (int x = -1; x <= 1; x++) {
					int z = -3 - i;
					for (int y = 1 - i; y <= Math.min(0, 3 - i); y++)
						set(x, y, z, Blocks.CAVE_AIR);
					for (int y = -7; y < -i; y++)
						set(x, y, z, this.r.nextInt(3) == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE);
					set(x, -i, z, Blocks.COBBLESTONE_STAIRS.getDefaultState().with(StairsBlock.FACING, dir(Direction.SOUTH)));
				}
			// pas de gravier au-dessus du vide
			for (int x = -2; x <= 2; x++)
				for (int z = -9; z <= -3; z++)
					if (this.w.getBlockState(p(x, 0, z)).isIn(Blocks.GRAVEL))
						set(x, 0, z, Blocks.COARSE_DIRT);
			// le tertre
			for (int z = -7; z <= -3; z++)
				for (int x = -2; x <= 2; x++) {
					if (Math.abs(x) == 2 || z == -7)
						for (int y = 1; y <= 2; y++)
							set(x, y, z, z == -3 ? Blocks.DARK_OAK_LOG : y == 1 ? Blocks.COARSE_DIRT : Blocks.PODZOL);
					if (Math.abs(x) < 2 || z == -3)
						set(x, 3, z, z == -3 ? buche(Blocks.DARK_OAK_LOG, Direction.Axis.X) : Blocks.PODZOL.getDefaultState());
				}
			crane(0, 4, -3);
			set(-1, 4, -5, Blocks.BROWN_MUSHROOM);
			set(1, 4, -6, Blocks.RED_MUSHROOM);
			set(0, 2, -5, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
			// l'aile du tresor, a l'est
			coffre(4, -7, -11, Blocks.CHEST.getDefaultState().with(BlockStateProperties.HORIZONTAL_FACING, dir(Direction.SOUTH)), TRESOR);
			for (int s = 3; s <= 5; s += 2) {
				set(s, -7, -11, Blocks.BONE_BLOCK);
				crane(s, -6, -11);
			}
			set(5, -7, -4, Blocks.HAY_BLOCK);
			// le dortoir, a l'ouest
			coffre(-5, -7, -11, Blocks.BARREL.getDefaultState().with(BlockStateProperties.FACING, Direction.UP), TENTE);
			for (int z = -9; z <= -5; z += 2) {
				set(-5, -7, z, Blocks.HAY_BLOCK);
				set(-4, -7, z, Blocks.BROWN_CARPET);
			}
			for (int s = -1; s <= 1; s += 2) {
				set(s * 3, -4, -7, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
				set(s * 5, -4, -11, Blocks.COBWEB);
				set(s * 5, -7, -3, Blocks.SHROOMLIGHT);
			}
		}

		/** Roche brute telle quelle ; vide, eau, terre et gravier remplaces par de la pierre. */
		private void paroi(int x, int y, int z) {
			BlockState s = this.w.getBlockState(p(x, y, z));
			if (y >= -1 && s.isSolid())
				return; // le sol du camp reste tel quel au-dessus
			int n = this.r.nextInt(6);
			if (n < 3 || !s.isSolid() || s.getMaterial() != net.minecraft.block.material.Material.ROCK)
				set(x, y, z, n < 2 ? Blocks.MOSSY_COBBLESTONE : n < 5 ? Blocks.COBBLESTONE : Blocks.CRACKED_STONE_BRICKS);
		}

		// -------------------------------------------------------------- trone
		private void trone() {
			for (int x = -3; x <= 3; x++)
				for (int z = -9; z <= -6; z++)
					if (x * x + z * z < (RAYON - 0.5) * (RAYON - 0.5))
						set(x, 1, z, z == -6 ? Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.getDefaultState().with(StairsBlock.FACING, dir(Direction.NORTH))
								: this.r.nextInt(4) == 0 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.getDefaultState() : Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState());
			set(0, 2, -7, Blocks.NETHER_BRICK_STAIRS.getDefaultState().with(StairsBlock.FACING, dir(Direction.NORTH)));
			for (int x = -1; x <= 1; x++)
				for (int y = 2; y <= (x == 0 ? 6 : 5); y++)
					set(x, y, -8, x == 0 ? y == 6 ? Blocks.GOLD_BLOCK : Blocks.RED_WOOL : Blocks.DARK_OAK_LOG);
			for (int s = -1; s <= 1; s += 2) {
				set(s, 2, -7, Blocks.DARK_OAK_LOG);
				crane(s, 3, -7);
				crane(s, 6, -8);
				set(s * 3, 2, -7, Blocks.POLISHED_BLACKSTONE_WALL);
				set(s * 3, 3, -7, Blocks.CAMPFIRE);
				set(s * 2, 2, -8, Blocks.GOLD_BLOCK);
			}
			coffre(2, 2, -7, Blocks.CHEST.getDefaultState().with(BlockStateProperties.HORIZONTAL_FACING, dir(Direction.SOUTH)), TRESOR);
			for (int z = -5; z <= -2; z++)
				set(0, 1, z, Blocks.RED_CARPET);
		}

		// -------------------------------------------------------------- garnison
		private void garnison(boolean royal) {
			poster(Gobelins.larbin, -2, 1, 5);
			poster(Gobelins.larbin, 2, 1, 5);
			poster(Gobelins.larbin, 5, 1, 3);
			poster(Gobelins.rodeur, 5, 7, 6);
			poster(Gobelins.egorgeur, -3, 1, 4);
			poster(Gobelins.chamane, 1, 1, -2);
			poster(Gobelins.soldat, 0, 1, 7);
			if (royal) {
				poster(Gobelins.roi, 0, 1, -4);
				poster(Gobelins.capitaine, 3, 1, -5);
				poster(Gobelins.soldat, -4, 1, -5);
				poster(Gobelins.soldat, 1, 1, 7);
				poster(Gobelins.broyeur, -4, 1, 2);
				poster(Gobelins.rodeur, 5, 1, -4);
				return;
			}
			if (this.r.nextInt(3) == 0)
				poster(Gobelins.broyeur, -4, 1, 2);
			// la taniere
			poster(Gobelins.larbin, -3, -7, -6);
			poster(Gobelins.larbin, 3, -7, -5);
			poster(Gobelins.egorgeur, -3, -7, -10);
			poster(this.r.nextInt(3) == 0 ? Gobelins.capitaine : Gobelins.soldat, 3, -7, -9);
		}

		private void poster(EntityType<? extends MobEntity> t, int x, int y, int z) {
			MobEntity m = t.create(this.w.getWorld());
			if (m == null)
				return;
			BlockPos p = p(x, y, z);
			m.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, this.r.nextFloat() * 360F, 0F);
			m.onInitialSpawn(this.w, this.w.getDifficultyForLocation(p), SpawnReason.STRUCTURE, null, null);
			this.w.addEntity(m);
		}
	}
}
