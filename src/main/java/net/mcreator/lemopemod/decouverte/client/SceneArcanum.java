package net.mcreator.lemopemod.decouverte.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.ResourceLocation;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * La toute premiere entree dans Arcanum Mortem : dans le noir, une eclipse s'embrase, le nom de la dimension apparait, puis le disque noir
 * s'ouvre comme un oeil sur le monde. Les temps sont ceux du son lieu_arcanum (outils/lieux/sons.py) : changer les deux ensemble.
 */
@OnlyIn(Dist.CLIENT)
final class SceneArcanum {
	static final float OUVERTURE = 5, RETOUR_HUD = 8.3F, DUREE = 9.2F;
	private static final int AME = 0x6FF0DC;
	private static final ResourceLocation COURONNE = Trait.image("couronne"), TROU = Trait.image("trou"), RUNES = Trait.image("runes"), TITRE = Trait.image("titre"),
			VOILE = Trait.image("voile");

	private SceneArcanum() {
	}

	static void dessiner(MatrixStack ms, int lw, int lh, float t) {
		float cx = lw / 2F, cy = lh / 2F;
		// sur les images, le disque a un rayon de 64 pour un cote de 256
		float cote = Math.min(lh * 0.98F, lw * 0.6F);
		float x = Math.max(0, Math.min(1, (t - OUVERTURE) / 1.7F));
		float coin = (float) Math.sqrt(cx * cx + cy * cy) / (cote / 4) * 1.15F;
		float ouvert = 1 + (coin - 1) * x * x * x;
		float bat = 1 + 0.012F * (float) Math.sin(t * 4.2F);
		float grand = cote * ouvert;

		if (t < OUVERTURE)
			Trait.rect(ms, 0, 0, lw, lh, 0x000000, 1);
		else if (x < 1) {
			// noir tout autour, le monde dans le disque
			float g = cx - grand / 2, h = cy - grand / 2;
			Trait.image(ms, TROU, g, h, grand, grand, 0, 0, 1, 1, 0xFFFFFF, 1);
			Trait.rect(ms, 0, 0, g, lh, 0x000000, 1);
			Trait.rect(ms, lw - g, 0, g, lh, 0x000000, 1);
			Trait.rect(ms, 0, 0, lw, h, 0x000000, 1);
			Trait.rect(ms, 0, lh - h, lw, h, 0x000000, 1);
			Trait.rect(ms, 0, 0, lw, lh, 0x000000, 1 - Trait.lisse(OUVERTURE, OUVERTURE + 0.35F, t));
			// un eclair quand il s'ouvre
			Trait.rect(ms, 0, 0, lw, lh, AME, 0.35F * Math.max(0, 1 - (t - OUVERTURE) / 0.35F));
		}

		// les ames montent dans le noir
		float ames = Trait.lisse(0.2F, 1.5F, t) * (1 - Trait.lisse(5.4F, 6.4F, t));
		for (int i = 0; i < 46 && ames > 0; i++) {
			float r = Trait.hasard(i, 4), r2 = Trait.hasard(i, 5), r3 = Trait.hasard(i, 6);
			float vie = t * (0.07F + 0.09F * r3) + r;
			vie -= Math.floor(vie);
			float px = r2 * lw + (float) Math.sin(t * (0.6F + r3) + i) * 10, py = lh * (1.02F - vie * 1.04F), s = i % 5 == 0 ? 2 : 1;
			float a = (float) Math.sin(Math.PI * vie) * ames * (0.25F + 0.6F * r3);
			Trait.rect(ms, px, py, s, s, AME, a);
			Trait.rect(ms, px, py + s, s, s * 3, AME, a * 0.3F);
		}

		ms.push();
		ms.translate(cx, cy, 0);
		float feu = Trait.lisse(0.6F, 2.4F, t);
		ms.push();
		ms.scale(ouvert * bat, ouvert * bat, 1);
		Trait.eventail(ms, COURONNE, cote, feu, 0xFFFFFF, Trait.lisse(0.6F, 1, t) * (0.9F + 0.1F * (float) Math.sin(t * 9)) * (1 - Trait.lisse(5.9F, 6.7F, t)));
		ms.pop();
		ms.push();
		ms.scale(ouvert, ouvert, 1);
		ms.rotate(Vector3f.ZP.rotationDegrees(t * 7 + 60 * x));
		Trait.image(ms, RUNES, -cote / 2, -cote / 2, cote, cote, 0, 0, 1, 1, 0xC8A860, 0.6F * Trait.lisse(1.4F, 2.8F, t) * (1 - Trait.lisse(5.6F, 6.4F, t)));
		ms.pop();
		ms.pop();

		// bandes noires de cinema, qui se retirent a la fin
		if (t >= OUVERTURE) {
			float bande = lh * 0.1F * (1 - Trait.lisse(7.7F, 8.4F, t));
			Trait.rect(ms, 0, 0, lw, bande, 0x000000, 1);
			Trait.rect(ms, 0, lh - bande, lw, bande, 0x000000, 1);
		}

		// le titre se revele de gauche a droite
		float fin = 1 - Trait.lisse(7.4F, 8.2F, t);
		float w = Math.min(lw * 0.72F, 460), h = w / 8;
		// un voile sombre, pour lire le titre par-dessus les runes et le paysage
		Trait.image(ms, VOILE, cx - w * 0.62F, cy - h * 1.3F, w * 1.24F, h * 3.2F, 0, 0, 1, 1, 0xFFFFFF, Trait.lisse(2.2F, 3.4F, t) * fin);
		int n = 64;
		for (int i = 0; i < n; i++) {
			float a = Trait.lisse(0, 0.5F, t - 2.4F - i * 0.014F);
			Trait.image(ms, TITRE, cx - w / 2 + w * i / n, cy - h / 2 + (1 - a) * 3, w / n, h, i / (float) n, 0, (i + 1) / (float) n, 1, 0xFFFFFF, a * fin);
		}
		Trait.texte(ms, "Là où la mort garde ses secrets", cx, cy + h / 2 + 4, 1, 0xCFEFE8, Trait.lisse(3.5F, 4.2F, t) * fin);
		Trait.texte(ms, "S'accroupir : passer", lw - 52, lh - 14, 0.75F, 0x6A8A86, Trait.lisse(1, 1.6F, t) * (1 - Trait.lisse(4.4F, 4.9F, t)));
	}
}
