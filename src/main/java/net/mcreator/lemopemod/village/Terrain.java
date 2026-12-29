package net.mcreator.lemopemod.village;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.block.material.Material;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.guilde.HotelDeVilleBlock;

import java.util.List;
import java.util.Arrays;

/** Lecture du terrain, pareille pour le joueur (fantome) et pour le serveur (chantier). */
public final class Terrain {
	/** Au-dela de cette difference de hauteur, le terrain est annonce « difficile » (mais on peut construire). */
	public static final int DIFFICILE = 4;

	private Terrain() {
	}

	/** Un bloc qu'on ne prend pas pour le sol : arbres, plantes, constructions en bois, neige fine. */
	public static boolean pasLeSol(BlockState s) {
		Material m = s.getMaterial();
		return m == Material.AIR || m == Material.WOOD || m == Material.NETHER_WOOD || m == Material.LEAVES || m == Material.PLANTS || m == Material.TALL_PLANTS || m == Material.BAMBOO
				|| m == Material.BAMBOO_SAPLING || m == Material.CACTUS || m == Material.GOURD || m == Material.SNOW || m == Material.WOOL || m == Material.CARPET
				|| m == Material.MISCELLANEOUS || m == Material.FIRE || m == Material.GLASS || m == Material.WEB || s.isIn(BlockTags.LEAVES) || s.isIn(BlockTags.LOGS)
				|| s.getBlock() instanceof HotelDeVilleBlock || s.getBlock() instanceof Reverbere || !m.blocksMovement() && !m.isLiquid();
	}

	/** Hauteur du sol (le bloc sur lequel on marche, ou la surface de l'eau). */
	public static int sol(World w, int x, int z) {
		BlockPos.Mutable p = new BlockPos.Mutable(x, 0, z);
		for (int y = w.getHeight(Heightmap.Type.MOTION_BLOCKING, x, z); y > 0; y--) {
			p.setY(y);
			if (!pasLeSol(w.getBlockState(p)))
				return y;
		}
		return 0;
	}

	public static boolean charge(World w, Chantier c) {
		int x1 = c.coin.getX() + c.largeur() - 1, z1 = c.coin.getZ() + c.profondeur() - 1;
		for (int cx = c.coin.getX() >> 4; cx <= x1 >> 4; cx++)
			for (int cz = c.coin.getZ() >> 4; cz <= z1 >> 4; cz++)
				if (!w.isBlockLoaded(new BlockPos(cx << 4, 64, cz << 4)))
					return false;
		return true;
	}

	/** { hauteur a donner au terrain, plus gros ecart avec cette hauteur }. Pilotis : le niveau de l'eau, s'il y en a. */
	public static int[] niveau(World w, Chantier c) {
		int l = c.largeur(), p = c.profondeur();
		int[] h = new int[l * p];
		int eau = -1;
		for (int i = 0; i < h.length; i++) {
			int x = c.coin.getX() + i % l, z = c.coin.getZ() + i / l;
			h[i] = sol(w, x, z);
			if (c.bat.pilotis() && w.getBlockState(new BlockPos(x, h[i], z)).getMaterial().isLiquid())
				eau = Math.max(eau, h[i]);
		}
		Arrays.sort(h);
		int y = eau >= 0 ? eau : h[h.length / 2];
		return new int[]{y, Math.max(h[h.length - 1] - y, y - h[0])};
	}

	/** Pourquoi ce batiment ne peut pas aller la, ou null si c'est bon. */
	public static String refus(World w, BlockPos hotel, int rayon, int age, List<Chantier> autres, Chantier c) {
		if (c.bat.age > age)
			return "Se débloque à l'âge « " + net.mcreator.lemopemod.guilde.Territoires.AGES[c.bat.age - 1] + " ».";
		if (c.modele() == null)
			return "Ce plan n'existe plus.";
		int n = 0;
		for (Chantier o : autres)
			if (o.bat == c.bat)
				n++;
		if (c.bat.max > 0 && n >= c.bat.max)
			return "Ta cité en a déjà un.";
		if (c.coin.getX() < hotel.getX() - rayon || c.coin.getZ() < hotel.getZ() - rayon || c.coin.getX() + c.largeur() - 1 > hotel.getX() + rayon
				|| c.coin.getZ() + c.profondeur() - 1 > hotel.getZ() + rayon)
			return "En dehors du territoire.";
		if (c.bat != Batiment.HOTEL_DE_VILLE && c.couvre(hotel.getX(), hotel.getZ()))
			return "Le bloc de l'hôtel de ville est ici.";
		for (Chantier o : autres)
			if (c.chevauche(o))
				return "Trop près : " + o.titre() + ".";
		if (!charge(w, c))
			return "Trop loin de toi : approche-toi à pied.";
		if (c.coin.getY() < 6 || c.coin.getY() > 220)
			return "Trop haut ou trop bas.";
		// un coffre, un four ou une machine sur le terrain : on n'y touche pas
		for (int cx = c.coin.getX() >> 4; cx <= (c.coin.getX() + c.largeur() - 1) >> 4; cx++)
			for (int cz = c.coin.getZ() >> 4; cz <= (c.coin.getZ() + c.profondeur() - 1) >> 4; cz++) {
				Chunk k = w.getChunk(cx, cz);
				for (BlockPos p : k.getTileEntityMap().keySet())
					if (c.couvre(p.getX(), p.getZ()) && p.getY() >= c.coin.getY() - c.sol())
						return "Il y a un coffre ou une machine à toi ici : enlève-le d'abord.";
			}
		return null;
	}
}
