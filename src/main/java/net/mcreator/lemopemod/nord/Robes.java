package net.mcreator.lemopemod.nord;

import net.minecraft.entity.Entity;

/**
 * Pelages des loups licornes et des Volfs : quatre robes courantes et une robe rare (« chroma », environ 1 sur 25).
 * Le choix vient de l'identifiant de la bete : toujours le meme pour elle, et sans rien a synchroniser.
 */
public final class Robes {
	private Robes() {
	}

	/** Suffixe de la texture : "" (robe de base), "_1", "_2", "_3" ou "_rare". */
	public static String suffixe(Entity e) {
		int h = (e.getUniqueID().hashCode() * 31 + 7) & 0x7fffffff;
		int i = h % 100;
		if (i < 4)
			return "_rare";
		int r = (h / 100) % 4;
		return r == 0 ? "" : "_" + r;
	}
}
