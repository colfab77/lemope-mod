package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.gui.FontRenderer;

import java.util.List;
import java.util.ArrayList;

/** Couper un texte en lignes qui tiennent dans une largeur. */
@OnlyIn(Dist.CLIENT)
public final class Texte {
	private Texte() {
	}

	public static List<String> couper(FontRenderer f, String texte, int largeur) {
		List<String> lignes = new ArrayList<>();
		StringBuilder l = new StringBuilder();
		for (String mot : texte.split(" ")) {
			String essai = l.length() == 0 ? mot : l + " " + mot;
			if (f.getStringWidth(essai) > largeur && l.length() > 0) {
				lignes.add(l.toString());
				l = new StringBuilder(mot);
			} else {
				l = new StringBuilder(essai);
			}
		}
		if (l.length() > 0)
			lignes.add(l.toString());
		return lignes;
	}
}
