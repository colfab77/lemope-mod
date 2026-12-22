package net.mcreator.lemopemod.feuille;

import net.minecraft.world.ISeedReader;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Direction;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.gobelin.CampGobelins;

/**
 * Les bastions du clan des champignons, dans la Foret des Spores : rempart de boue et de pieux, tonneaux, broche, et un donjon creuse
 * dans le pied d'un champignon colossal. Un bastion sur deux est le quartier general du Marechal des Moisissures.
 */
public final class Bastion extends Batisseur {
	public static final int MAILLE = 10;
	private static final int RAYON = 12, BORD = 15;
	/** Rayon exterieur du pied du donjon, hauteur sous le chapeau, centre du donjon. */
	private static final int PIED = 6, HAUT = 10, DZ = -4;
	private static final ResourceLocation RESERVE = new ResourceLocation("lemopemodv2", "chests/bastion_champignon"),
			TRESOR = new ResourceLocation("lemopemodv2", "chests/tresor_champignon");

	private Bastion(ISeedReader w, int[] plan) {
		super(w, plan);
	}

	static int[] plan(long graine, int cx, int cz) {
		return plan(graine, cx, cz, MAILLE, 0xC4A9166L, 2);
	}

	/** Un camp de gobelins trop pres : le clan n'a pas construit ici. */
	private static boolean libre(long graine, int[] p) {
		for (int dx = -1; dx <= 1; dx++)
			for (int dz = -1; dz <= 1; dz++)
				if (proche(CampGobelins.plan(graine, (p[0] >> 4) + dx * 3, (p[1] >> 4) + dz * 3), p[0], p[1], 34))
					return false;
		return true;
	}

	/** Un bastion est-il prevu a moins de d blocs (d < 20) ? */
	public static boolean proche(long graine, int x, int z, int d) {
		int[] p = plan(graine, x >> 4, z >> 4);
		return proche(p, x, z, d) && libre(graine, p);
	}

	static boolean generer(ISeedReader w, int cx, int cz) {
		int[] p = plan(w.getSeed(), cx, cz);
		return p[0] >> 4 == cx && p[1] >> 4 == cz && libre(w.getSeed(), p) && new Bastion(w, p).batir(p[3] == 1);
	}

	@Override
	protected BlockState dalle(int x, int z) {
		int n = this.r.nextInt(20);
		return (n < 8 ? Blocks.COARSE_DIRT : n < 12 ? Blocks.SOUL_SOIL : n < 16 ? Blocks.PODZOL : n < 18 ? Blocks.BROWN_CONCRETE_POWDER : Blocks.MYCELIUM)
				.getDefaultState();
	}

	private boolean batir(boolean marechal) {
		if (!terrasser(RAYON, BORD, 26, Blocks.MYCELIUM))
			return false;
		rempart();
		donjon(marechal);
		cour();
		garnison(marechal);
		return true;
	}

	/** Talus de boue seche herisse de pieux, porte au sud entre deux petits champignons rouges. */
	private void rempart() {
		for (int x = -RAYON - 1; x <= RAYON + 1; x++)
			for (int z = -RAYON - 1; z <= RAYON + 1; z++) {
				double d = Math.sqrt(x * x + z * z);
				if (d < RAYON - 1.5 || d >= RAYON + 0.5 || z > 0 && Math.abs(x) <= 3)
					continue;
				boolean dehors = d >= RAYON - 0.5;
				int h = dehors ? 3 + this.r.nextInt(2) : 1;
				for (int y = 1; y <= h; y++) {
					int n = this.r.nextInt(6);
					set(x, y, z, n < 3 ? Blocks.BROWN_TERRACOTTA : n < 5 ? Blocks.MUSHROOM_STEM : Blocks.COARSE_DIRT);
				}
				if (dehors && this.r.nextInt(3) == 0)
					set(x, h + 1, z, Blocks.DARK_OAK_FENCE);
				else if (!dehors && this.r.nextInt(9) == 0)
					set(x, 2, z, this.r.nextBoolean() ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM);
			}
		for (int s = -1; s <= 1; s += 2) {
			for (int y = 1; y <= 6; y++)
				set(s * 4, y, RAYON - 1, Blocks.MUSHROOM_STEM);
			for (int dx = -2; dx <= 2; dx++)
				for (int dz = -2; dz <= 2; dz++) {
					int d2 = dx * dx + dz * dz;
					if (d2 <= 5)
						set(s * 4 + dx, d2 > 2 ? 6 : 7, RAYON - 1 + dz, Blocks.RED_MUSHROOM_BLOCK);
				}
			set(s * 4, 5, RAYON, Blocks.BROWN_WALL_BANNER.getDefaultState().with(BlockStateProperties.HORIZONTAL_FACING, dir(Direction.SOUTH)));
			set(s * 3, 5, RAYON - 1, lanterne());
		}
	}

	/** Le pied creux fait une salle ronde ; le chapeau, large et tachete, couvre la moitie de la cour. */
	private void donjon(boolean marechal) {
		for (int dx = -PIED; dx <= PIED; dx++)
			for (int dz = -PIED; dz <= PIED; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz);
				if (d > PIED + 0.4)
					continue;
				boolean mur = d > PIED - 0.7;
				set(dx, 0, DZ + dz, this.r.nextInt(3) == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS);
				for (int y = 1; y <= HAUT; y++)
					if (mur && !(dz > 0 && Math.abs(dx) <= 1 && y <= 5))
						set(dx, y, DZ + dz, y == 7 && (dx == 0 || dz == 0) ? Blocks.IRON_BARS : Blocks.MUSHROOM_STEM);
			}
		int large = 10;
		double haut = 6.5;
		for (int y = 0; y <= haut; y++)
			for (int dx = -large; dx <= large; dx++)
				for (int dz = -large; dz <= large; dz++) {
					double d2 = dx * dx + dz * dz, a = d2 / (large * large + 4.0) + y * y / (haut * haut), b = d2 / ((large - 1.2) * (large - 1.2)) + y * y / ((haut - 1.2) * (haut - 1.2));
					if (a > 1 || b <= 1 || Math.abs(DZ + dz) > 14)
						continue;
					boolean tache = Math.floorMod(dx * 7 + dz * 13 + y * 5, 23) < 3 && y > 0;
					set(dx, HAUT + y, DZ + dz, tache ? Blocks.MUSHROOM_STEM : Blocks.RED_MUSHROOM_BLOCK);
				}
		// le plafond de la salle : les lamelles, et leur lueur
		for (int dx = -PIED; dx <= PIED; dx++)
			for (int dz = -PIED; dz <= PIED; dz++)
				if (dx * dx + dz * dz <= PIED * PIED)
					set(dx, HAUT, DZ + dz, dx * dx + dz * dz == 9 ? Blocks.SHROOMLIGHT : Blocks.BROWN_MUSHROOM_BLOCK);
		coffre(3, 1, DZ - 3, Direction.SOUTH, TRESOR);
		coffre(-3, 1, DZ - 3, Direction.UP, RESERVE);
		set(-4, 1, DZ - 1, Blocks.HAY_BLOCK);
		set(4, 1, DZ - 1, Blocks.CAULDRON);
		for (int s = -1; s <= 1; s += 2) {
			set(s * 4, 1, DZ + 2, Blocks.SOUL_CAMPFIRE);
			set(s * 2, 1, DZ - 4, Blocks.BONE_BLOCK);
		}
		if (marechal) {
			escalier(0, 1, DZ - 4, Blocks.DARK_OAK_STAIRS, Direction.NORTH);
			for (int s = -1; s <= 1; s += 2)
				set(s, 1, DZ - 4, Blocks.STRIPPED_DARK_OAK_LOG);
			for (int y = 2; y <= 5; y++)
				set(0, y, DZ - 5, y == 5 ? Blocks.IRON_BLOCK : Blocks.BROWN_WOOL);
		} else
			set(0, 1, DZ - 4, Blocks.ANVIL);
	}

	private void cour() {
		set(0, 0, 6, Blocks.COBBLESTONE);
		set(0, 1, 6, Blocks.CAMPFIRE);
		set(-2, 1, 6, buche(Blocks.DARK_OAK_LOG, Direction.Axis.Z));
		set(2, 1, 7, buche(Blocks.DARK_OAK_LOG, Direction.Axis.Z));
		// une tente de toile grise et la reserve
		for (int a = 0; a < 4; a++)
			for (int b = -2; b <= 2; b++) {
				set(-9 + a, 3 - Math.abs(b), 3 + b, a % 2 == 0 ? Blocks.BROWN_WOOL : Blocks.GRAY_WOOL);
				if (a == 0 && b == 0)
					for (int y = 1; y < 3; y++)
						set(-9, y, 3, Blocks.BROWN_WOOL);
			}
		coffre(-8, 1, 3, Direction.EAST, RESERVE);
		coffre(8, 1, 3, Direction.UP, RESERVE);
		int[][] tas = {{9, 1, 3}, {8, 1, 2}, {8, 2, 2}, {9, 1, 2}, {8, 1, 5}};
		for (int[] t : tas)
			set(t[0], t[1], t[2], Blocks.BARREL.getDefaultState().with(BlockStateProperties.FACING, this.r.nextBoolean() ? Direction.UP : Direction.NORTH));
		// mannequin d'entrainement
		set(6, 1, 7, Blocks.DARK_OAK_FENCE);
		set(6, 2, 7, Blocks.HAY_BLOCK);
		set(6, 3, 7, Blocks.CARVED_PUMPKIN.getDefaultState().with(BlockStateProperties.HORIZONTAL_FACING, dir(Direction.WEST)));
		for (int i = 0; i < 14; i++) {
			int x = this.r.nextInt(17) - 8, z = this.r.nextInt(14) - 4;
			if (x * x + z * z < 90 && vide(x, 1, z) && vide(x, 2, z) && !vide(x, 0, z))
				set(x, 1, z, this.r.nextInt(3) == 0 ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM);
		}
	}

	private void garnison(boolean marechal) {
		poster(PeupleFeuilles.piquier, -2, 1, 9);
		poster(PeupleFeuilles.piquier, 2, 1, 9);
		poster(PeupleFeuilles.trouffion, -4, 1, 6);
		poster(PeupleFeuilles.trouffion, 4, 1, 5);
		poster(PeupleFeuilles.trouffion, 5, 1, 8);
		poster(PeupleFeuilles.grenadier, 7, 1, 0);
		poster(PeupleFeuilles.chamane, -2, 1, DZ);
		if (marechal) {
			poster(PeupleFeuilles.marechal, 0, 1, DZ - 1);
			poster(PeupleFeuilles.brute, 0, 1, 4);
			poster(PeupleFeuilles.trouffion, 2, 1, DZ);
		} else
			poster(PeupleFeuilles.brute, 0, 1, DZ - 1);
	}
}
