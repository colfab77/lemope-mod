package net.mcreator.lemopemod.feuille;

import net.minecraft.world.ISeedReader;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Direction;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

/**
 * Les cites du peuple des feuilles : une place claire bordee d'une haie en fleurs, quatre tulipes geantes aux coins, des maisons en
 * feuillage, un bassin de rosee, et au fond un kiosque sous une fleur immense. Dans une cite sur trois, la Reine-Fleur y tient sa cour.
 */
final class CiteFeuilles extends Batisseur {
	static final int MAILLE = 9;
	private static final int RAYON = 12, BORD = 15;
	private static final ResourceLocation MAISON = new ResourceLocation("lemopemodv2", "chests/cite_feuilles"),
			TRESOR = new ResourceLocation("lemopemodv2", "chests/tresor_feuilles");

	private CiteFeuilles(ISeedReader w, int[] plan) {
		super(w, plan);
	}

	static int[] plan(long graine, int cx, int cz) {
		return plan(graine, cx, cz, MAILLE, 0xFE0111E5L, 3);
	}

	static boolean generer(ISeedReader w, int cx, int cz) {
		int[] p = plan(w.getSeed(), cx, cz);
		return p[0] >> 4 == cx && p[1] >> 4 == cz && new CiteFeuilles(w, p).batir(p[3] == 1);
	}

	@Override
	protected BlockState dalle(int x, int z) {
		int d2 = x * x + z * z;
		boolean allee = Math.abs(x) <= 1 || d2 < 20 || d2 > 60 && d2 < 74 && z > -6;
		if (!allee)
			return Blocks.GRASS_BLOCK.getDefaultState();
		return (this.r.nextInt(5) == 0 ? Blocks.CHISELED_SANDSTONE : this.r.nextInt(4) == 0 ? Blocks.CUT_SANDSTONE : Blocks.SMOOTH_SANDSTONE).getDefaultState();
	}

	private boolean batir(boolean royale) {
		if (!terrasser(RAYON, BORD, 26, Blocks.GRASS_BLOCK))
			return false;
		haie();
		bassin();
		maison(-7, 1);
		maison(7, 1);
		kiosque(royale);
		tulipe(-6, 8, Blocks.PINK_WOOL, Blocks.MAGENTA_WOOL);
		tulipe(6, 8, Blocks.YELLOW_WOOL, Blocks.ORANGE_WOOL);
		jardin();
		garnison(royale);
		return true;
	}

	/** Haie de feuilles fleurie, et une arche a l'entree. */
	private void haie() {
		Block[] fleurs = {Blocks.PINK_WOOL, Blocks.WHITE_WOOL, Blocks.YELLOW_WOOL, Blocks.MAGENTA_WOOL};
		for (int x = -RAYON - 1; x <= RAYON + 1; x++)
			for (int z = -RAYON - 1; z <= RAYON + 1; z++) {
				double d = Math.sqrt(x * x + z * z);
				if (d < RAYON - 0.5 || d >= RAYON + 0.5 || z > 0 && Math.abs(x) <= 3)
					continue;
				int h = 2 + (Math.floorMod(x + z, 4) == 0 ? 1 : 0);
				for (int y = 1; y <= h; y++)
					set(x, y, z, this.r.nextInt(11) == 0 ? fleurs[this.r.nextInt(4)].getDefaultState() : feuilles(this.r.nextInt(3) == 0 ? Blocks.BIRCH_LEAVES : Blocks.OAK_LEAVES));
			}
		for (int s = -1; s <= 1; s += 2) {
			for (int y = 1; y <= 5; y++)
				set(s * 3, y, RAYON - 1, Blocks.BIRCH_LOG);
			set(s * 3, 6, RAYON - 1, feuilles(Blocks.OAK_LEAVES));
			set(s * 4, 5, RAYON - 1, feuilles(Blocks.OAK_LEAVES));
			set(s * 2, 7, RAYON - 1, feuilles(Blocks.OAK_LEAVES));
			set(s * 2, 6, RAYON - 1, feuilles(Blocks.OAK_LEAVES));
			set(s, 7, RAYON - 1, fleurs[s + 1]);
			set(s * 2, 5, RAYON - 1, lanterne());
		}
		set(0, 7, RAYON - 1, feuilles(Blocks.OAK_LEAVES));
		set(0, 8, RAYON - 1, Blocks.SHROOMLIGHT);
	}

	/** Le bassin de rosee, au milieu de la place. */
	private void bassin() {
		for (int x = -3; x <= 3; x++)
			for (int z = 0; z <= 6; z++) {
				int d2 = x * x + (z - 3) * (z - 3);
				if (d2 > 11)
					continue;
				boolean margelle = d2 > 5;
				set(x, 0, z, margelle ? Blocks.SMOOTH_QUARTZ : Blocks.WATER);
				if (!margelle) {
					set(x, -1, z, d2 == 0 ? Blocks.SEA_LANTERN : Blocks.PRISMARINE_BRICKS);
					if (this.r.nextInt(4) == 0)
						set(x, 1, z, Blocks.LILY_PAD);
				} else if (Math.abs(x) == 3 && z == 3)
					set(x, 1, z, Blocks.POTTED_AZURE_BLUET);
			}
	}

	/** Une maison ronde en feuillage, posee sur des troncs de bouleau, porte vers la place. */
	private void maison(int mx, int mz) {
		int s = mx < 0 ? 1 : -1;
		for (int dx = -3; dx <= 3; dx++)
			for (int dz = -3; dz <= 3; dz++) {
				int d2 = dx * dx + dz * dz;
				if (d2 > 11)
					continue;
				boolean mur = d2 > 5;
				set(mx + dx, 0, mz + dz, mur ? Blocks.SMOOTH_SANDSTONE : Blocks.BIRCH_PLANKS);
				if (mur) {
					boolean pilier = Math.abs(dx) == 2 && Math.abs(dz) == 2, porte = dx * s > 2 && dz == 0;
					for (int y = 1; y <= 4; y++)
						if (!porte || y == 4)
							set(mx + dx, y, mz + dz, pilier ? Blocks.BIRCH_LOG.getDefaultState()
									: y == 2 && (dx == 0 || dz == 0) ? Blocks.LIME_STAINED_GLASS.getDefaultState() : feuilles(Blocks.OAK_LEAVES));
				}
				// le toit : une feuille bombee qui deborde
				set(mx + dx, d2 > 5 ? 5 : 6, mz + dz, feuilles(d2 > 5 ? Blocks.JUNGLE_LEAVES : Blocks.BIRCH_LEAVES));
			}
		set(mx, 7, mz, mx < 0 ? Blocks.RED_WOOL : Blocks.LIGHT_BLUE_WOOL);
		set(mx, 5, mz, lanterne());
		coffre(mx - s * 2, 1, mz, dir2(s), MAISON);
		set(mx - s, 1, mz - 2, Blocks.CRAFTING_TABLE);
		set(mx - s, 1, mz + 2, mx < 0 ? Blocks.BREWING_STAND : Blocks.BOOKSHELF);
		set(mx, 1, mz, Blocks.GREEN_CARPET);
		set(mx + s, 1, mz, Blocks.LIME_CARPET);
	}

	private static Direction dir2(int s) {
		return s > 0 ? Direction.EAST : Direction.WEST;
	}

	/** Le kiosque : un perron de quartz sous une fleur haute de vingt blocs, dont les petales font le toit. */
	private void kiosque(boolean royale) {
		for (int x = -4; x <= 4; x++)
			for (int z = -11; z <= -4; z++) {
				if (x * x + z * z > (RAYON - 1) * (RAYON - 1))
					continue;
				if (z == -4) {
					if (Math.abs(x) <= 2)
						escalier(x, 1, z, Blocks.SMOOTH_QUARTZ_STAIRS, Direction.NORTH);
				} else
					set(x, 1, z, (Math.abs(x) == 4 ? Blocks.QUARTZ_PILLAR : Blocks.SMOOTH_QUARTZ).getDefaultState());
			}
		// la grande tige, derriere le trone, qui se penche vers la place
		int hz = -10;
		for (int y = 1; y <= 19; y++) {
			if (y == 9 || y == 14 || y == 17)
				hz++;
			for (int dx = -1; dx <= 1; dx++)
				for (int dz = -1; dz <= 0; dz++)
					if (y < 16 && (dx == 0 || y < 7) || dx == 0 && dz == 0)
						set(dx, y, hz + dz, (y + dx) % 5 == 0 ? Blocks.LIME_TERRACOTTA : Blocks.GREEN_TERRACOTTA);
		}
		corolle(0, 19, hz, royale ? 7 : 6, royale ? new Block[]{Blocks.PINK_WOOL, Blocks.MAGENTA_WOOL, Blocks.WHITE_WOOL}
				: new Block[]{Blocks.LIGHT_BLUE_WOOL, Blocks.BLUE_WOOL, Blocks.WHITE_WOOL});
		// deux grandes feuilles en ailes
		for (int s = -1; s <= 1; s += 2)
			for (int i = 1; i <= 6; i++)
				for (int l = -2; l <= 2; l++)
					if (Math.abs(l) <= (i < 3 ? i - 1 : 6 - i))
						set(s * (i + 1), 7 + (i < 4 ? i : 7 - i) / 2, -10 + l + 1, feuilles(Blocks.JUNGLE_LEAVES));
		// le trone, ou la table du conseil
		if (royale) {
			for (int x = -1; x <= 1; x++)
				for (int y = 2; y <= (x == 0 ? 6 : 5); y++)
					set(x, y, -9, y == 6 ? Blocks.GOLD_BLOCK : x == 0 ? Blocks.PINK_WOOL : Blocks.MAGENTA_WOOL);
			escalier(0, 2, -8, Blocks.SMOOTH_QUARTZ_STAIRS, Direction.NORTH);
			for (int s = -1; s <= 1; s += 2) {
				set(s, 2, -8, Blocks.GOLD_BLOCK);
				set(s, 3, -8, Blocks.POTTED_PINK_TULIP);
			}
			for (int z = -7; z <= -5; z++)
				set(0, 2, z, Blocks.PINK_CARPET);
		} else {
			set(0, 2, -8, Blocks.ENCHANTING_TABLE);
			for (int s = -1; s <= 1; s += 2)
				for (int y = 2; y <= 3; y++)
					set(s * 2, y, -8, Blocks.BOOKSHELF);
		}
		coffre(3, 2, -8, Direction.SOUTH, TRESOR);
		for (int s = -1; s <= 1; s += 2) {
			set(s * 3, 2, -5, Blocks.BIRCH_LOG);
			set(s * 3, 3, -5, Blocks.BIRCH_LOG);
			set(s * 3, 4, -5, Blocks.SHROOMLIGHT);
		}
	}

	/** Fleur ouverte vue d'en bas : huit petales qui retombent, coeur lumineux. */
	private void corolle(int x, int y, int z, int rayon, Block[] laine) {
		for (int dx = -rayon; dx <= rayon; dx++)
			for (int dz = -rayon; dz <= rayon; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz), a = Math.atan2(dz, dx) * 4;
				double bout = rayon * (0.74 + 0.28 * Math.abs(Math.cos(a)));
				if (d > bout)
					continue;
				int dy = d < 2 ? 1 : d < rayon * 0.55 ? 2 : d < rayon * 0.8 ? 1 : 0;
				if (Math.abs(z + dz) > 14 || Math.abs(x + dx) > 14)
					continue;
				set(x + dx, y + dy, z + dz, d < 2 ? Blocks.SHROOMLIGHT : d < 2.9 ? Blocks.YELLOW_WOOL : laine[d < rayon * 0.6 ? 1 : d < rayon * 0.85 ? 0 : 2]);
			}
	}

	/** Une tulipe geante : la coupe luit de l'interieur. */
	private void tulipe(int x, int z, Block laine, Block fonce) {
		int h = 7 + this.r.nextInt(3);
		for (int y = 1; y <= h; y++)
			set(x, y, z, y % 4 == 0 ? Blocks.LIME_TERRACOTTA : Blocks.GREEN_TERRACOTTA);
		for (int d = 0; d < 2; d++) {
			int s = d == 0 ? 1 : -1;
			set(x + s, 2 + d, z, feuilles(Blocks.OAK_LEAVES));
			set(x + s, 3 + d, z, feuilles(Blocks.OAK_LEAVES));
			set(x + s * 2, 4 + d, z, feuilles(Blocks.OAK_LEAVES));
		}
		for (int y = 0; y <= 4; y++)
			for (int dx = -2; dx <= 2; dx++)
				for (int dz = -2; dz <= 2; dz++) {
					int d2 = dx * dx + dz * dz;
					if (y == 0 ? d2 <= 2 : d2 >= 4 && d2 <= 5 && (y < 4 || (dx + dz & 1) == 0))
						set(x + dx, h + 1 + y, z + dz, y < 2 ? fonce : laine);
				}
		set(x, h + 2, z, Blocks.SHROOMLIGHT);
	}

	private void jardin() {
		Block[] fleurs = {Blocks.PINK_TULIP, Blocks.ORANGE_TULIP, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.ALLIUM, Blocks.LILY_OF_THE_VALLEY, Blocks.POPPY};
		for (int i = 0; i < 70; i++) {
			int x = this.r.nextInt(RAYON * 2 + 1) - RAYON, z = this.r.nextInt(RAYON * 2 + 1) - RAYON;
			if (x * x + z * z < (RAYON - 1) * (RAYON - 1) && vide(x, 1, z) && this.w.getBlockState(p(x, 0, z)).isIn(Blocks.GRASS_BLOCK))
				set(x, 1, z, fleurs[this.r.nextInt(fleurs.length)]);
		}
	}

	private void garnison(boolean royale) {
		poster(PeupleFeuilles.lancier, -2, 1, 9);
		poster(PeupleFeuilles.lancier, 2, 1, 9);
		poster(PeupleFeuilles.tireur, -4, 1, 6);
		poster(PeupleFeuilles.duelliste, 4, 1, 6);
		poster(PeupleFeuilles.mage, -4, 1, -2);
		poster(PeupleFeuilles.tireur, 7, 1, 1);
		selle(poster(PeupleFeuilles.moineau, 0, 1, -2));
		if (royale) {
			poster(PeupleFeuilles.reine, 0, 2, -6);
			poster(PeupleFeuilles.lancier, -3, 2, -7);
			poster(PeupleFeuilles.duelliste, 2, 2, -6);
			poster(PeupleFeuilles.mage, 4, 1, -2);
			selle(poster(PeupleFeuilles.araignee, 0, 1, 9));
		} else if (this.r.nextBoolean())
			selle(poster(PeupleFeuilles.scolopendre, 0, 1, 9));
	}

	private static void selle(MontureFeuille m) {
		if (m != null)
			m.poserSelle(false);
	}
}
