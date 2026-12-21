package net.mcreator.lemopemod.nord;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;

/**
 * Pelages des loups licornes et des Volfs : quatre robes courantes et une robe rare (« chroma », environ 1 sur 25).
 * Le choix vient de l'identifiant de la bete : toujours le meme pour elle, et sans rien a synchroniser.
 */
public final class Robes {
	private Robes() {
	}

	public static ResourceLocation texture(String base, Entity e) {
		int h = (e.getUniqueID().hashCode() * 31 + 7) & 0x7fffffff;
		int i = h % 100;
		if (i < 4)
			return new ResourceLocation("lemopemodv2", "textures/entities/" + base + "_rare.png");
		int r = (h / 100) % 4;
		return new ResourceLocation("lemopemodv2", "textures/entities/" + base + (r == 0 ? "" : "_" + r) + ".png");
	}
}
