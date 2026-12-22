package net.mcreator.lemopemod.ui.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Boite a outils de dessin commune : cadres, plaques de titre, cases, barres.
 * Tout est dessine par le code a partir d'un {@link Theme}, sans image de fond.
 */
@OnlyIn(Dist.CLIENT)
public final class LemopeUI extends AbstractGui {
	private static final LemopeUI I = new LemopeUI();

	private LemopeUI() {
	}

	public static void rect(MatrixStack ms, int x, int y, int w, int h, int color) {
		fill(ms, x, y, x + w, y + h, color);
	}

	public static void outline(MatrixStack ms, int x, int y, int w, int h, int color) {
		fill(ms, x, y, x + w, y + 1, color);
		fill(ms, x, y + h - 1, x + w, y + h, color);
		fill(ms, x, y + 1, x + 1, y + h - 1, color);
		fill(ms, x + w - 1, y + 1, x + w, y + h - 1, color);
	}

	public static void gradient(MatrixStack ms, int x, int y, int w, int h, int top, int bottom) {
		I.fillGradient(ms, x, y, x + w, y + h, top, bottom);
	}

	/** Le grand cadre d'une fenetre : le cadre ouvrage de l'univers, qui deborde un peu pour ne pas toucher le contenu. */
	public static void panel(MatrixStack ms, int x, int y, int w, int h, Theme t) {
		int e = Math.max(0, Math.min(4, (Minecraft.getInstance().getMainWindow().getScaledHeight() - h) / 2 - 6));
		Decor.cadre(ms, x - e, y - e, w + 2 * e, h + 2 * e, t);
	}

	/** Plaque qui porte le titre, centree sur cx, a cheval sur le haut du cadre. */
	public static void titlePlate(MatrixStack ms, FontRenderer font, int cx, int y, String text, Theme t) {
		Decor.titre(ms, font, cx, y + 3, text, t);
	}

	/** Une ligne d'etal ou une offre : bord de la couleur donnee, fond sombre en leger degrade. */
	public static void carte(MatrixStack ms, int x, int y, int w, int h, int bord, Theme t) {
		Decor.plaque(ms, x, y, w, h, bord, mix(t.slotBg, 0xFFFFFFFF, 0.1f), t.slotBg);
	}

	/** Une case de la machine (18x18, x/y = coin haut gauche). */
	public static void slot(MatrixStack ms, int x, int y, Theme t, boolean highlight) {
		rect(ms, x, y, 18, 18, highlight ? t.accent : t.slotEdge);
		rect(ms, x + 1, y + 1, 16, 16, t.slotBg);
		if (highlight)
			outline(ms, x - 1, y - 1, 20, 20, (t.accent & 0x00FFFFFF) | 0x55000000);
	}

	/** Une case de l'inventaire du joueur : creusee dans le bloc, plus sobre que les cases de la machine. */
	public static void invSlot(MatrixStack ms, int x, int y, Theme t) {
		int fond = invFond(t);
		rect(ms, x, y, 18, 18, mix(fond, 0xFFFFFFFF, 0.14f));
		rect(ms, x, y, 17, 17, mix(fond, 0xFF000000, 0.6f));
		rect(ms, x + 1, y + 1, 16, 16, t == Theme.TORTUES ? t.slotBg : mix(fond, 0xFF000000, 0.35f));
	}

	/** Le fond du bloc "Inventaire", a la couleur de l'univers. */
	private static int invFond(Theme t) {
		return t == Theme.TORTUES ? mix(t.bgBottom, 0xFF000000, 0.1f) : mix(t.bgBottom, t.slotEdge, 0.18f);
	}

	/** Le bloc sombre "Inventaire" qui entoure les cases du joueur. */
	public static void invBlock(MatrixStack ms, int x, int y, int w, int h, Theme t) {
		int fond = invFond(t);
		Decor.plaque(ms, x, y, w, h, t.slotEdge, mix(fond, 0xFFFFFFFF, 0.05f), fond);
	}

	/** Barre de progression avec reflet (haut clair, milieu, bas sombre). */
	public static void bar(MatrixStack ms, int x, int y, int w, int h, double frac, int light, int mid, int dark, int bg) {
		rect(ms, x - 1, y - 1, w + 2, h + 2, 0xFF000000);
		rect(ms, x, y, w, h, bg);
		int fw = (int) Math.round(w * Math.max(0, Math.min(1, frac)));
		if (fw <= 0)
			return;
		rect(ms, x, y, fw, h, mid);
		rect(ms, x, y, fw, 1, light);
		if (h > 2)
			rect(ms, x, y + h - 1, fw, 1, dark);
	}

	public static void text(MatrixStack ms, FontRenderer font, String s, int x, int y, int color) {
		font.drawString(ms, s, x, y, color);
	}

	public static void textCentered(MatrixStack ms, FontRenderer font, String s, int cx, int y, int color) {
		font.drawString(ms, s, cx - font.getStringWidth(s) / 2f, y, color);
	}

	public static void textRight(MatrixStack ms, FontRenderer font, String s, int right, int y, int color) {
		font.drawString(ms, s, right - font.getStringWidth(s), y, color);
	}

	/** Petit texte (moitie de taille), pratique pour les legendes sous les cases. */
	public static void smallCentered(MatrixStack ms, FontRenderer font, String s, int cx, int y, int color) {
		ms.push();
		ms.translate(cx, y, 0);
		ms.scale(0.75f, 0.75f, 1f);
		font.drawString(ms, s, -font.getStringWidth(s) / 2f, 0, color);
		ms.pop();
	}

	public static void small(MatrixStack ms, FontRenderer font, String s, int x, int y, int color) {
		ms.push();
		ms.translate(x, y, 0);
		ms.scale(0.75f, 0.75f, 1f);
		font.drawString(ms, s, 0, 0, color);
		ms.pop();
	}

	/** Raccourcit un texte trop long (« ... » a la fin). */
	public static String couper(FontRenderer font, String s, int max) {
		if (font.getStringWidth(s) <= max)
			return s;
		while (s.length() > 1 && font.getStringWidth(s + "...") > max)
			s = s.substring(0, s.length() - 1);
		return s.trim() + "...";
	}

	/** Coupe un texte en lignes de largeur maximale donnee. */
	public static List<String> wrap(FontRenderer font, String s, int maxWidth) {
		List<String> lines = new ArrayList<>();
		StringBuilder line = new StringBuilder();
		for (String word : s.split(" ")) {
			String test = line.length() == 0 ? word : line + " " + word;
			if (font.getStringWidth(test) > maxWidth && line.length() > 0) {
				lines.add(line.toString());
				line = new StringBuilder(word);
			} else {
				line = new StringBuilder(test);
			}
		}
		if (line.length() > 0)
			lines.add(line.toString());
		return lines;
	}

	/** Melange deux couleurs (t = 0 : a, t = 1 : b). */
	public static int mix(int a, int b, float t) {
		int aa = (a >>> 24) & 0xFF, ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
		int ba = (b >>> 24) & 0xFF, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
		return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16) | ((int) (ag + (bg - ag) * t) << 8)
				| (int) (ab + (bb - ab) * t);
	}
}
