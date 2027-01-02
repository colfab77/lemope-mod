package net.mcreator.lemopemod.compagnon;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;

import java.util.List;
import java.util.ArrayList;

/**
 * Le plan d'une mine : un seul chemin continu, calcule une fois au depart. Chaque case touche la precedente par un cote et
 * monte ou descend d'un bloc au plus : elle peut donc toujours marcher de l'une a l'autre.
 *
 * Une galerie de 1 x 2 montre 8 blocs par tranche. Avec une galerie tous les 4 blocs, et l'etage suivant 2 blocs plus haut
 * et decale de 2 sur le cote, chaque bloc est vu exactement une fois : on creuse un bloc sur quatre et on voit tout.
 * Les etages se font de haut en bas.
 */
final class PlanGalerie {
	/** L'escalier tourne autour d'un pilier : 8 cases par tour. */
	private static final int[][] TOUR = {{-1, -1}, {0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}};

	private PlanGalerie() {
	}

	/** Le coin de la zone : le troncon du joueur, celui d'a cote le plus proche (2), ou ceux tout autour (3). */
	static int origine(int v, int cote) {
		int c = v >> 4;
		if (cote == 2 && (v & 15) < 8 || cote == 3)
			c--;
		return c << 4;
	}

	/** La premiere case de l'escalier (sa hauteur ne compte pas). */
	static BlockPos entree(BlockPos depart, int cote) {
		int x0 = origine(depart.getX(), cote), z0 = origine(depart.getZ(), cote), n = cote * 16;
		return new BlockPos(MathHelper.clamp(depart.getX(), x0 + 1, x0 + n - 2) + TOUR[0][0], depart.getY(),
				MathHelper.clamp(depart.getZ(), z0 + 1, z0 + n - 2) + TOUR[0][1]);
	}

	/**
	 * @param depart  la ou le joueur a lance la mission
	 * @param couloir vrai sous terre : un couloir part de ses pieds ; faux : l'escalier s'ouvre a la surface
	 * @param y       la hauteur ou commence l'escalier
	 */
	static List<BlockPos> chemin(BlockPos depart, boolean couloir, int y, int cote, int yMin, int couches) {
		List<BlockPos> l = new ArrayList<>();
		BlockPos e = entree(depart, cote);
		int x0 = origine(depart.getX(), cote), z0 = origine(depart.getZ(), cote), n = cote * 16;
		if (couloir) {
			l.add(new BlockPos(depart.getX(), y, depart.getZ()));
			droit(l, e.getX(), e.getZ());
		} else
			l.add(new BlockPos(e.getX(), y, e.getZ()));
		int haut = yMin + 2 * (couches - 1), k = 0;
		int cx = e.getX() - TOUR[0][0], cz = e.getZ() - TOUR[0][1];
		while (y != haut) {
			y += y < haut ? 1 : -1;
			k = (k + 1) % 8;
			l.add(new BlockPos(cx + TOUR[k][0], y, cz + TOUR[k][1]));
		}
		// les etages, en serpentin
		boolean zBas = true, xBas = l.get(l.size() - 1).getX() < x0 + n / 2;
		droit(l, xBas ? x0 : x0 + n - 1, z0 + (couches % 2 == 1 ? 1 : 3));
		for (int c = couches - 1; c >= 0; c--) {
			int decale = c % 2 == 0 ? 1 : 3;
			for (int j = 0; j < cote * 4; j++) {
				int z = z0 + decale + 4 * (zBas ? j : cote * 4 - 1 - j);
				BlockPos p = l.get(l.size() - 1);
				droit(l, p.getX(), z);
				droit(l, xBas ? x0 + n - 1 : x0, z);
				xBas = !xBas;
			}
			if (c > 0) {
				// deux marches vers l'etage du dessous, decale de deux blocs
				BlockPos p = l.get(l.size() - 1);
				int s = decale == 1 ? 1 : -1;
				l.add(p.add(0, -1, s));
				l.add(p.add(0, -2, 2 * s));
				zBas = !zBas;
			}
		}
		return l;
	}

	/** Un coude a plat jusqu'a cette colonne. */
	private static void droit(List<BlockPos> l, int x, int z) {
		BlockPos p = l.get(l.size() - 1);
		while (p.getX() != x)
			l.add(p = p.add(p.getX() < x ? 1 : -1, 0, 0));
		while (p.getZ() != z)
			l.add(p = p.add(0, 0, p.getZ() < z ? 1 : -1));
	}
}
