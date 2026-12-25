package net.mcreator.lemopemod.decouverte.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.decouverte.Lieu;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Le nom d'un lieu en haut de l'ecran, dans le cadre HudPlace.LIEUX (260 x 84). Images : outils/lieux/fabriquer.py.
 * Premiere fois : blason, ornements, lettres une a une et grains qui volent. Ensuite : le nom et un filet.
 */
@OnlyIn(Dist.CLIENT)
final class Bandeau {
	static final float DUREE = 6.2F, DUREE_PASSAGE = 3.6F;
	private static final int W = 260, H = 84, CX = W / 2;
	private static final ResourceLocation PLANCHE = Trait.image("lieux"), VOILE = Trait.image("voile");

	private Bandeau() {
	}

	private static void blason(MatrixStack ms, Lieu l, float cx, float cy, float cote, float alpha) {
		int i = l.ordinal();
		float u = i % 8 / 8F, v = i / 8 / 8F;
		Trait.image(ms, PLANCHE, cx - cote / 2, cy - cote / 2, cote, cote, u, v, u + 0.125F, v + 0.125F, 0xFFFFFF, alpha);
	}

	private static void anneau(MatrixStack ms, float cx, float cy, float cote, int rgb, float alpha) {
		Trait.image(ms, PLANCHE, cx - cote / 2, cy - cote / 2, cote, cote, 0, 0.5F, 44 / 256F, 0.5F + 44 / 256F, rgb, alpha);
	}

	/** La plus grande taille de lettres (2, 1.5 ou 1) qui tient dans le cadre. */
	private static float taille(String s) {
		int w = Minecraft.getInstance().fontRenderer.getStringWidth(s);
		return w * 2 <= W - 8 ? 2 : w * 1.5F <= W ? 1.5F : 1;
	}

	static void decouverte(MatrixStack ms, Lieu l, int n, float t) {
		float fin = 1 - Trait.lisse(DUREE - 0.9F, DUREE, t);
		float voile = Trait.lisse(0, 0.5F, t) * fin;
		Trait.image(ms, VOILE, -20, -8, W + 40, H + 20, 0, 0, 1, 1, 0xFFFFFF, voile);
		grains(ms, l, t, Trait.lisse(0.3F, 1.2F, t) * fin);
		// le medaillon jaillit, avec une onde
		float e = Math.min(1, t / 0.45F) - 1;
		float saut = 1 + 2.7F * e * e * e + 1.7F * e * e;
		float onde = Trait.lisse(0.15F, 1.1F, t);
		if (onde < 1)
			anneau(ms, CX, 21, 44 * (1 + onde * 1.1F), l.vif, (1 - onde) * 0.7F * Trait.lisse(0.1F, 0.2F, t));
		anneau(ms, CX, 21, 44 * saut, l.clair, fin);
		blason(ms, l, CX, 21, 32 * saut, fin);
		// les ornements s'etirent des deux cotes
		float o = Trait.lisse(0.25F, 1.05F, t);
		float u0 = 48 / 256F, u1 = u0 + 100 / 256F * o, v0 = 0.5F, v1 = 0.5F + 11 / 256F;
		Trait.image(ms, PLANCHE, CX + 25, 15.5F, 100 * o, 11, u0, v0, u1, v1, l.vif, fin);
		Trait.image(ms, PLANCHE, CX - 25 - 100 * o, 15.5F, 100 * o, 11, u1, v0, u0, v1, l.vif, fin);
		lettres(ms, l, t, fin);
		Trait.texte(ms, l.phrase, CX, 65, 1, 0xE8E4EE, Trait.lisse(1.5F, 2.1F, t) * fin);
		Trait.texte(ms, "Lieu découvert · " + n + " / " + Lieu.values().length, CX, 77, 0.75F, melange(l.vif, 0xFFFFFF, 0.55F), Trait.lisse(2, 2.6F, t) * fin);
	}

	/** Le titre, lettre par lettre : chacune monte a sa place, blanche, puis prend sa couleur. Un reflet passe ensuite. */
	private static void lettres(MatrixStack ms, Lieu l, float t, float fin) {
		FontRenderer f = Minecraft.getInstance().fontRenderer;
		float k = taille(l.titre);
		float x = CX - f.getStringWidth(l.titre) * k / 2, y = 44 + (2 - k) * 4;
		float pas = Math.min(0.05F, 0.9F / l.titre.length());
		for (int i = 0; i < l.titre.length(); i++) {
			String c = l.titre.substring(i, i + 1);
			float w = f.getStringWidth(c) * k;
			float a = Trait.lisse(0, 0.4F, t - 0.5F - i * pas);
			float reflet = Math.max(0, 1 - Math.abs(t - 2.5F - i * pas * 0.8F) / 0.16F);
			float blanc = Math.max(1 - Trait.lisse(0.2F, 0.9F, t - 0.5F - i * pas), reflet * 0.8F);
			Trait.texte(ms, c, x + w / 2, y + (1 - a) * 7, k, melange(l.clair, 0xFFFFFF, blanc), a * fin);
			x += w;
		}
	}

	static void passage(MatrixStack ms, Lieu l, float t) {
		float a = Trait.lisse(0, 0.6F, t) * (1 - Trait.lisse(DUREE_PASSAGE - 0.8F, DUREE_PASSAGE, t));
		float k = Math.min(1.5F, taille(l.titre));
		float demi = Minecraft.getInstance().fontRenderer.getStringWidth(l.titre) * k / 2;
		Trait.image(ms, VOILE, CX - demi - 40, 2, demi * 2 + 80, 48, 0, 0, 1, 1, 0xFFFFFF, a * 0.6F);
		blason(ms, l, CX, 11 - (1 - Trait.lisse(0, 0.6F, t)) * 4, 16, a);
		Trait.texte(ms, l.titre, CX, 23, k, l.clair, a);
		float o = (demi + 14) * Trait.lisse(0.15F, 1, t);
		Trait.rect(ms, CX - o, 38, o * 2, 1, l.vif, a);
		Trait.rect(ms, CX - o * 0.4F, 39, o * 0.8F, 1, l.vif, a * 0.45F);
	}

	private static int melange(int a, int b, float t) {
		int r = 0;
		for (int d = 0; d <= 16; d += 8)
			r |= Math.round((a >> d & 255) + ((b >> d & 255) - (a >> d & 255)) * t) << d;
		return r;
	}

	private static void grains(MatrixStack ms, Lieu l, float t, float force) {
		for (int i = 0; i < 30; i++) {
			float r = Trait.hasard(i, 1), r2 = Trait.hasard(i, 2), r3 = Trait.hasard(i, 3);
			float vie = t * (0.16F + 0.14F * r3) + r;
			vie -= Math.floor(vie);
			float a = (float) Math.sin(Math.PI * vie) * force * (0.5F + 0.5F * r3);
			float balance = (float) Math.sin(t * (1 + r3) + i);
			int c = i % 3 == 0 ? l.clair : l.vif;
			float x = r2 * W, y, w = i % 4 == 0 ? 2 : 1, h = w;
			switch (l.grain) {
				case NEIGE :
					x += balance * 5;
					y = -8 + vie * (H + 12);
					c = i % 2 == 0 ? 0xFFFFFF : l.clair;
					break;
				case CENDRE :
					x += balance * 9;
					y = -8 + vie * (H + 12);
					c = i % 5 == 0 ? l.vif : 0x9A948C;
					break;
				case PETALE :
					x += balance * 10 + vie * 24;
					y = -8 + vie * (H + 12);
					// il se tourne en tombant
					w = 1 + 2 * Math.abs((float) Math.cos(t * 2 + i));
					h = 1 + 1.5F * Math.abs((float) Math.sin(t * 1.6F + i));
					break;
				case SABLE :
					x = -20 + vie * (W + 40);
					y = r2 * H + balance * 2;
					w = 3 + 4 * r3;
					h = 1;
					break;
				case BULLE :
					x += balance * 3;
					y = H - vie * H;
					if (i % 3 == 0) { // une bulle creuse
						Trait.rect(ms, x, y - 1, 2, 1, l.clair, a);
						Trait.rect(ms, x, y + 2, 2, 1, l.clair, a);
						Trait.rect(ms, x - 1, y, 1, 2, l.clair, a);
						Trait.rect(ms, x + 2, y, 1, 2, l.clair, a);
						continue;
					}
					break;
				case BRAISE :
					x += balance * 6;
					y = H - vie * (H + 8);
					break;
				default : // pollen
					x += balance * 12;
					y = H - vie * H * 0.9F;
					a *= 0.6F + 0.4F * (float) Math.sin(t * 5 + i * 2);
					break;
			}
			Trait.rect(ms, x, y, w, h, c, a);
		}
	}
}
