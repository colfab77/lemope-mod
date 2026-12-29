package net.mcreator.lemopemod.guilde;

import net.minecraft.world.storage.WorldSavedData;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.Direction;
import net.minecraft.state.properties.Half;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.block.FourWayBlock;

/**
 * Construit la salle provisoire de la Grande Guilde, au centre de sa dimension (une seule fois).
 * Salle en bois sombre : comptoir de la maitresse de guilde, tableau des quetes, tables et chaises,
 * coin des trophees et bibliotheque. colfab77 pourra la remplacer plus tard par sa propre construction.
 */
public final class GrandeGuildeConstruction {
	/** Changer ce numero reconstruit la salle au prochain passage (apres une mise a jour de la salle). */
	private static final int VERSION = 3;
	/** Le panneau de guilde en 3D (2 x 2) est-il pose ? Il remplace les trois petits tableaux sans reconstruire la salle. */
	private static final int PANNEAU = 1;
	public static final BlockPos MAITRESSE = new BlockPos(0, 65, -7);
	public static final BlockPos TABLEAU = new BlockPos(-11, 66, 0);
	// interieur : x -11..11, z -9..9, sol a y=64, plafond a y=71
	private static final int X0 = -12, X1 = 12, Z0 = -10, Z1 = 10, SOL = 64, PLAFOND = 71;

	private GrandeGuildeConstruction() {
	}

	/** Les donnees de la dimension de la guilde : la salle est-elle construite ? */
	public static class Etat extends WorldSavedData {
		static final String NOM = "lemope_grande_guilde";
		int version = 0, panneau = 0;

		public Etat() {
			super(NOM);
		}

		@Override
		public void read(CompoundNBT nbt) {
			version = nbt.getInt("version");
			panneau = nbt.getInt("panneau");
		}

		@Override
		public CompoundNBT write(CompoundNBT nbt) {
			nbt.putInt("version", version);
			nbt.putInt("panneau", panneau);
			return nbt;
		}
	}

	private static Etat etat(ServerWorld w) {
		return w.getSavedData().getOrCreate(Etat::new, Etat.NOM);
	}

	public static void verifier(ServerWorld w) {
		if (etat(w).version < VERSION)
			construire(w);
		else if (etat(w).panneau < PANNEAU)
			remplacerTableaux(w);
	}

	/** Salle deja construite : les petits tableaux d'avant laissent la place au panneau, sans toucher au reste. */
	private static void remplacerTableaux(ServerWorld w) {
		boolean anciens = true, libre = true;
		for (int z = -1; z <= 1; z++)
			anciens &= w.getBlockState(TABLEAU.add(0, 0, z)).getBlock() == GuildeModule.tableau;
		for (int z = -1; z <= 0; z++)
			libre &= w.isAirBlock(TABLEAU.add(0, -1, z));
		if (anciens && libre) {
			// 18 : sans prevenir les voisins, sinon les anciens tableaux tomberaient en objets
			for (int z = -1; z <= 1; z++)
				w.setBlockState(TABLEAU.add(0, 0, z), Blocks.AIR.getDefaultState(), 18);
			GuildeModule.tableau.poser(w, TABLEAU.down(), Direction.EAST, 18);
		}
		etat(w).panneau = PANNEAU;
		etat(w).markDirty();
	}

	/** La maitresse de guilde est toujours a son comptoir. */
	public static void verifierMaitresse(ServerWorld w) {
		AxisAlignedBB salle = new AxisAlignedBB(X0, SOL - 4, Z0, X1 + 1, PLAFOND + 8, Z1 + 1);
		if (!w.getEntitiesWithinAABB(MaitresseGuildeEntity.class, salle).isEmpty())
			return;
		MaitresseGuildeEntity m = GuildeModule.maitresse.create(w);
		if (m == null)
			return;
		m.setLocationAndAngles(MAITRESSE.getX() + 0.5, MAITRESSE.getY(), MAITRESSE.getZ() + 0.5, 0f, 0f);
		m.rotationYawHead = 0f;
		m.renderYawOffset = 0f;
		m.enablePersistence();
		w.addEntity(m);
	}

	private static void set(ServerWorld w, int x, int y, int z, BlockState s) {
		w.setBlockState(new BlockPos(x, y, z), s, 2);
	}

	private static void remplir(ServerWorld w, int x0, int y0, int z0, int x1, int y1, int z1, BlockState s) {
		for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++)
			for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++)
				for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++)
					set(w, x, y, z, s);
	}

	private static BlockState marche(BlockState base, Direction d, boolean haut) {
		return base.with(StairsBlock.FACING, d).with(StairsBlock.HALF, haut ? Half.TOP : Half.BOTTOM);
	}

	public static void construire(ServerWorld w) {
		BlockState air = Blocks.AIR.getDefaultState();
		// ---- l'ile sous la salle
		remplir(w, -22, SOL - 12, -20, 22, SOL + 22, 26, air);
		for (int x = -22; x <= 22; x++)
			for (int z = -20; z <= 26; z++) {
				double dx = x / 22.0, dz = (z - 3) / 23.0;
				double r = dx * dx + dz * dz;
				if (r > 1)
					continue;
				int fond = SOL - 2 - (int) ((1 - r) * 9);
				for (int y = fond; y < SOL; y++)
					set(w, x, y, z, y < SOL - 3 ? Blocks.STONE.getDefaultState() : Blocks.DIRT.getDefaultState());
				set(w, x, SOL, z, Blocks.GRASS_BLOCK.getDefaultState());
			}
		// allee de pierre vers l'entree
		remplir(w, -1, SOL, Z1 + 1, 1, SOL, 24, Blocks.STONE_BRICKS.getDefaultState());
		// ---- sol, murs, plafond
		remplir(w, X0, SOL, Z0, X1, SOL, Z1, Blocks.STONE_BRICKS.getDefaultState());
		remplir(w, X0 + 1, SOL, Z0 + 1, X1 - 1, SOL, Z1 - 1, Blocks.DARK_OAK_PLANKS.getDefaultState());
		for (int y = SOL + 1; y < PLAFOND; y++)
			for (int x = X0; x <= X1; x++)
				for (int z = Z0; z <= Z1; z++) {
					boolean bord = x == X0 || x == X1 || z == Z0 || z == Z1;
					if (!bord) {
						set(w, x, y, z, air);
						continue;
					}
					boolean pilier = (x == X0 || x == X1) ? (z - Z0) % 4 == 0 : (x - X0) % 4 == 0;
					BlockState s;
					if (pilier)
						s = Blocks.STRIPPED_DARK_OAK_LOG.getDefaultState();
					else if (y == SOL + 1)
						s = Blocks.STONE_BRICKS.getDefaultState();
					else if (y >= SOL + 3 && y <= SOL + 5)
						s = Blocks.GLASS_PANE.getDefaultState();
					else
						s = Blocks.SPRUCE_PLANKS.getDefaultState();
					set(w, x, y, z, s);
				}
		// les vitres se relient a leurs voisines
		for (int y = SOL + 3; y <= SOL + 5; y++)
			for (int x = X0; x <= X1; x++)
				for (int z = Z0; z <= Z1; z++) {
					BlockPos p = new BlockPos(x, y, z);
					if (w.getBlockState(p).getBlock() != Blocks.GLASS_PANE)
						continue;
					boolean le_long_de_x = z == Z0 || z == Z1;
					w.setBlockState(p, Blocks.GLASS_PANE.getDefaultState().with(FourWayBlock.EAST, le_long_de_x).with(FourWayBlock.WEST, le_long_de_x)
							.with(FourWayBlock.NORTH, !le_long_de_x).with(FourWayBlock.SOUTH, !le_long_de_x), 2);
				}
		remplir(w, X0, PLAFOND, Z0, X1, PLAFOND, Z1, Blocks.SPRUCE_PLANKS.getDefaultState());
		// poutres du plafond
		for (int x = X0 + 4; x < X1; x += 4)
			remplir(w, x, PLAFOND - 1, Z0 + 1, x, PLAFOND - 1, Z1 - 1, Blocks.STRIPPED_DARK_OAK_LOG.getDefaultState()
					.with(net.minecraft.block.RotatedPillarBlock.AXIS, Direction.Axis.Z));
		// ---- toit a deux pentes (faitage est-ouest)
		BlockState marche = Blocks.DARK_OAK_STAIRS.getDefaultState();
		for (int k = 0; k <= 12; k++) {
			int y = PLAFOND + 1 + k;
			int zn = Z0 - 1 + k, zs = Z1 + 1 - k;
			if (zn > zs)
				break;
			for (int x = X0 - 1; x <= X1 + 1; x++) {
				if (zn == zs) {
					set(w, x, y, zn, Blocks.DARK_OAK_SLAB.getDefaultState());
					continue;
				}
				set(w, x, y, zn, marche(marche, Direction.SOUTH, false));
				set(w, x, y, zs, marche(marche, Direction.NORTH, false));
				for (int z = zn + 1; z < zs; z++)
					set(w, x, y, z, (x == X0 - 1 || x == X1 + 1) ? Blocks.SPRUCE_PLANKS.getDefaultState() : air);
			}
		}
		// ---- entree (sud) : grande porte ouverte, lanternes
		remplir(w, -1, SOL + 1, Z1, 1, SOL + 3, Z1, air);
		set(w, -2, SOL + 3, Z1 + 1, Blocks.LANTERN.getDefaultState());
		set(w, 2, SOL + 3, Z1 + 1, Blocks.LANTERN.getDefaultState());
		set(w, -2, SOL + 2, Z1 + 1, Blocks.DARK_OAK_FENCE.getDefaultState());
		set(w, 2, SOL + 2, Z1 + 1, Blocks.DARK_OAK_FENCE.getDefaultState());
		set(w, -2, SOL + 1, Z1 + 1, Blocks.DARK_OAK_FENCE.getDefaultState());
		set(w, 2, SOL + 1, Z1 + 1, Blocks.DARK_OAK_FENCE.getDefaultState());
		// tapis rouge de l'entree au comptoir
		remplir(w, 0, SOL + 1, -4, 0, SOL + 1, Z1 - 1, Blocks.RED_CARPET.getDefaultState());
		// ---- comptoir de la maitresse de guilde (nord)
		for (int x = -4; x <= 4; x++)
			set(w, x, SOL + 1, -5, Blocks.STRIPPED_DARK_OAK_WOOD.getDefaultState());
		set(w, -4, SOL + 1, -6, Blocks.STRIPPED_DARK_OAK_WOOD.getDefaultState());
		set(w, 4, SOL + 1, -6, Blocks.STRIPPED_DARK_OAK_WOOD.getDefaultState());
		remplir(w, -3, SOL + 1, -6, 3, SOL + 1, -9, air);
		set(w, -4, SOL + 2, -5, Blocks.LANTERN.getDefaultState());
		set(w, 4, SOL + 2, -5, Blocks.LANTERN.getDefaultState());
		set(w, 2, SOL + 2, -5, Blocks.BELL.getDefaultState().with(HorizontalBlock.HORIZONTAL_FACING, Direction.SOUTH));
		set(w, -2, SOL + 2, -5, Blocks.POTTED_RED_TULIP.getDefaultState());
		// derriere le comptoir : etageres, tonneaux, lutrin
		for (int x = -10; x <= 10; x++) {
			if (Math.abs(x) <= 3) {
				set(w, x, SOL + 1, -9, Blocks.BARREL.getDefaultState());
				set(w, x, SOL + 2, -9, Blocks.BOOKSHELF.getDefaultState());
				set(w, x, SOL + 3, -9, Blocks.BOOKSHELF.getDefaultState());
			}
		}
		set(w, -2, SOL + 1, -8, Blocks.LECTERN.getDefaultState().with(HorizontalBlock.HORIZONTAL_FACING, Direction.SOUTH));
		set(w, 2, SOL + 1, -8, Blocks.CARTOGRAPHY_TABLE.getDefaultState());
		// grande banniere de la guilde au-dessus du comptoir
		for (int x = -1; x <= 1; x++)
			set(w, x, SOL + 5, -9, Blocks.YELLOW_WOOL.getDefaultState());
		set(w, 0, SOL + 6, -9, Blocks.YELLOW_WOOL.getDefaultState());
		set(w, 0, SOL + 5, -9, Blocks.GOLD_BLOCK.getDefaultState());
		// ---- tableau des quetes (mur ouest)
		for (int z = -2; z <= 2; z++)
			for (int y = SOL + 1; y <= SOL + 4; y++)
				set(w, X0 + 1, y, z, air);
		GuildeModule.tableau.poser(w, TABLEAU.down(), Direction.EAST, 18);
		set(w, X0 + 1, SOL + 1, 1, Blocks.BARREL.getDefaultState().with(net.minecraft.block.BarrelBlock.PROPERTY_FACING, Direction.UP));
		set(w, X0 + 1, SOL + 4, -2, Blocks.WALL_TORCH.getDefaultState().with(WallTorchBlock.HORIZONTAL_FACING, Direction.EAST));
		set(w, X0 + 1, SOL + 4, 2, Blocks.WALL_TORCH.getDefaultState().with(WallTorchBlock.HORIZONTAL_FACING, Direction.EAST));
		// ---- tables et chaises
		int[][] tables = {{-6, 3}, {-6, 7}, {6, 3}, {6, 7}, {6, -1}};
		for (int[] t : tables) {
			int tx = t[0], tz = t[1];
			set(w, tx, SOL + 1, tz, Blocks.DARK_OAK_FENCE.getDefaultState());
			set(w, tx, SOL + 2, tz, Blocks.SPRUCE_PRESSURE_PLATE.getDefaultState());
			set(w, tx - 1, SOL + 1, tz, marche(Blocks.SPRUCE_STAIRS.getDefaultState(), Direction.WEST, false));
			set(w, tx + 1, SOL + 1, tz, marche(Blocks.SPRUCE_STAIRS.getDefaultState(), Direction.EAST, false));
		}
		// ---- coin des trophees (est) : piedestaux vides, en attente des trophees de boss
		for (int z = -6; z <= -2; z += 2) {
			set(w, X1 - 1, SOL + 1, z, Blocks.POLISHED_ANDESITE.getDefaultState());
			set(w, X1 - 1, SOL + 2, z, Blocks.SMOOTH_STONE_SLAB.getDefaultState());
		}
		set(w, X1 - 1, SOL + 3, -4, Blocks.SKELETON_SKULL.getDefaultState());
		// bibliotheque et plantes dans les coins
		for (int y = SOL + 1; y <= SOL + 3; y++) {
			set(w, X0 + 1, y, Z0 + 1, Blocks.BOOKSHELF.getDefaultState());
			set(w, X0 + 2, y, Z0 + 1, Blocks.BOOKSHELF.getDefaultState());
			set(w, X1 - 1, y, Z1 - 1, Blocks.BOOKSHELF.getDefaultState());
		}
		set(w, X0 + 1, SOL + 1, Z1 - 1, Blocks.POTTED_FERN.getDefaultState());
		set(w, X1 - 1, SOL + 1, Z0 + 1, Blocks.POTTED_FERN.getDefaultState());
		// ---- lanternes suspendues
		for (int x = -6; x <= 6; x += 4)
			for (int z = 0; z <= 5; z += 5)
				set(w, x, PLAFOND - 1, z, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
		// lumiere : des pierres lumineuses dans le plafond, des lanternes sur les tables
		for (int x = X0 + 2; x <= X1 - 2; x += 4)
			for (int z = Z0 + 2; z <= Z1 - 2; z += 4)
				set(w, x, PLAFOND, z, Blocks.GLOWSTONE.getDefaultState());
		for (int[] t : tables)
			set(w, t[0], SOL + 2, t[1], Blocks.LANTERN.getDefaultState());
		// lustres : des chaines qui descendent du plafond, avec une lanterne au bout
		int[][] lustres = {{-6, -2}, {6, -2}, {-6, 5}, {6, 5}, {0, 1}, {0, 6}};
		for (int[] l : lustres) {
			for (int y = SOL + 5; y < PLAFOND; y++)
				set(w, l[0], y, l[1], Blocks.CHAIN.getDefaultState());
			set(w, l[0], SOL + 4, l[1], Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
		}
		// la lumiere est recalculee partout dans la salle (les blocs ont ete poses sans mise a jour)
		net.minecraft.world.lighting.WorldLightManager lumiere = w.getChunkProvider().getLightManager();
		for (BlockPos p : BlockPos.getAllInBoxMutable(new BlockPos(X0 - 2, SOL - 2, Z0 - 2), new BlockPos(X1 + 2, PLAFOND + 13, Z1 + 14)))
			lumiere.checkBlock(p.toImmutable());
		etat(w).version = VERSION;
		etat(w).panneau = PANNEAU;
		etat(w).markDirty();
	}
}
