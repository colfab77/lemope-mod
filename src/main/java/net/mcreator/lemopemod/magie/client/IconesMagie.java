package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.Livre;
import net.mcreator.lemopemod.magie.Sort;
import net.mcreator.lemopemod.magie.Element;

import java.util.Map;
import java.util.HashMap;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Les images de la magie : une icône par sort, un blason par élément (outils/livres/sorts.py).
 * Un sort ajouté sans icône prend le blason de son élément ; un élément sans blason prend sa petite icône.
 */
@OnlyIn(Dist.CLIENT)
public final class IconesMagie {
	private static final String D = "textures/screens/magie/";
	private static final Map<String, ResourceLocation> TROUVEES = new HashMap<>();

	private IconesMagie() {
	}

	private static ResourceLocation image(String nom, String secours) {
		return TROUVEES.computeIfAbsent(nom, n -> {
			ResourceLocation rl = new ResourceLocation("lemopemodv2", D + n + ".png");
			return Minecraft.getInstance().getResourceManager().hasResource(rl) ? rl : new ResourceLocation("lemopemodv2", D + secours + ".png");
		});
	}

	public static ResourceLocation blason(Element e) {
		return image("blason_" + e.id, e.id);
	}

	public static ResourceLocation sort(Sort s) {
		ResourceLocation b = blason(s.element);
		String chemin = b.getPath();
		return image("sorts/" + s.name().toLowerCase(java.util.Locale.ROOT), chemin.substring(D.length(), chemin.length() - 4));
	}

	public static void blason(MatrixStack ms, Element e, int x, int y, int taille, int teinte) {
		Livre.entiere(ms, blason(e), x, y, taille, taille, teinte);
	}

	public static void sort(MatrixStack ms, Sort s, int x, int y, int taille, int teinte) {
		Livre.entiere(ms, sort(s), x, y, taille, taille, teinte);
	}
}
