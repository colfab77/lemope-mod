package net.mcreator.lemopemod.ui.client;

import org.lwjgl.opengl.GL11;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Util;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Les livres ouverts du mod (Guide de Lemope, livre de cuisine, bestiaire, livre de la guilde, Grimoire des Arcanes) : couverture, pages, onglets, médaillon,
 * cases, fleurons et cercle de runes. Les images viennent de outils/livres/fabriquer.py (garder les positions d'accord).
 * Toutes les coordonnées partent du coin de la couverture (W x H).
 */
@OnlyIn(Dist.CLIENT)
public enum Livre {
	GUIDE("guide", 0xFF33231A, 0xFF7A1F26, 0xFF84694A, 0xFF24548A, 0x6A4422),
	CUISINE("cuisine", 0xFF33231A, 0xFF8A3A1A, 0xFF8A6A48, 0xFF24548A, 0x7A3E22),
	BESTIAIRE("bestiaire", 0xFF33231A, 0xFF7A3A12, 0xFF84694A, 0xFF24548A, 0x6A4422), //
	GUILDE("guilde", 0xFF2A2430, 0xFF24407A, 0xFF7C6A52, 0xFF24548A, 0x5A4A2A), //
	GRIMOIRE("grimoire", 0xFFE9E2F6, 0xFFF0D58A, 0xFF9C93BE, 0xFF8FC8FF, 0xD9B45E);

	/** Taille de la couverture, largeur utile d'une page, début du texte de chaque page, haut et bas du texte. */
	public static final int W = 380, H = 220, PAGE_W = 152, GAUCHE = 23, DROITE = 205, HAUT = 28, BAS = 187;

	public final int encre, titre, pale, lien, filet;
	private final ResourceLocation image;

	Livre(String nom, int encre, int titre, int pale, int lien, int filet) {
		this.image = new ResourceLocation("lemopemodv2", "textures/screens/livres/" + nom + ".png");
		this.encre = encre;
		this.titre = titre;
		this.pale = pale;
		this.lien = lien;
		this.filet = filet;
	}

	/** Prépare une image : bords lissés, transparence, teinte (0xAARRGGBB). */
	public static void image(ResourceLocation rl, int couleur) {
		Minecraft.getInstance().getTextureManager().bindTexture(rl);
		RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
		RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.color4f(((couleur >> 16) & 255) / 255f, ((couleur >> 8) & 255) / 255f, (couleur & 255) / 255f, (couleur >>> 24) / 255f);
	}

	/** Une image entière (carrée ou non) dans un rectangle. */
	public static void entiere(MatrixStack ms, ResourceLocation rl, int x, int y, int w, int h, int couleur) {
		image(rl, couleur);
		RenderSystem.disableAlphaTest();
		AbstractGui.blit(ms, x, y, w, h, 0, 0, 1, 1, 1, 1);
		RenderSystem.enableAlphaTest();
		RenderSystem.color4f(1, 1, 1, 1);
	}

	private void morceau(MatrixStack ms, int x, int y, int w, int h, int u, int v, int uw, int vh, int couleur) {
		if (w <= 0 || h <= 0)
			return;
		image(image, couleur);
		RenderSystem.disableAlphaTest();
		AbstractGui.blit(ms, x, y, w, h, u, v, uw, vh, 512, 256);
		RenderSystem.enableAlphaTest();
		RenderSystem.color4f(1, 1, 1, 1);
	}

	/** Le livre ouvert, couverture en x, y. */
	public void fond(MatrixStack ms, int x, int y) {
		for (int i = 4; i > 0; i--)
			LemopeUI.rect(ms, x - i, y + 6 - i, W + 2 * i, H + 2 * i - 2, 0x1C000000);
		morceau(ms, x - 6, y - 6, 392, 232, 0, 0, 392, 232, 0xFFFFFFFF);
	}

	/** Un onglet qui sort du livre (à dessiner avant le livre). sorti = de combien il dépasse (sur 30). */
	public void onglet(MatrixStack ms, int x, int y, boolean aGauche, int sorti, int h, int couleur) {
		if (aGauche)
			morceau(ms, x - sorti, y, 30, h, 400, 0, 30, 20, couleur);
		else
			morceau(ms, x + W + sorti - 30, y, 30, h, 432, 0, 30, 20, couleur);
	}

	/** Médaillon rond de métal, centré. */
	public void medaillon(MatrixStack ms, int cx, int cy, int taille) {
		morceau(ms, cx - taille / 2, cy - taille / 2, taille, taille, 400, 24, 52, 52, 0xFFFFFFFF);
	}

	/** Case de métal, coin haut gauche en x, y. */
	public void caseMetal(MatrixStack ms, int x, int y, int taille, int teinte) {
		morceau(ms, x, y, taille, taille, 456, 24, 24, 24, teinte);
	}

	/** Gemme de rang : 0 bronze, 1 argent, 2 or, 3 améthyste. */
	public void gemme(MatrixStack ms, int rang, int x, int y, int taille) {
		morceau(ms, x, y, taille, taille, 456 + 13 * Math.max(0, Math.min(3, rang)), 52, 12, 12, 0xFFFFFFFF);
	}

	public void fleuron(MatrixStack ms, int cx, int y, int w, int couleur) {
		morceau(ms, cx - w / 2, y, w, Math.max(6, w * 12 / 100), 400, 80, 100, 12, couleur);
	}

	/** Le grand cercle de runes, centré, tourné d'un angle en degrés. */
	public void cercle(MatrixStack ms, float cx, float cy, int rayon, float angle, int couleur) {
		ms.push();
		ms.translate(cx, cy, 0);
		ms.rotate(Vector3f.ZP.rotationDegrees(angle));
		morceau(ms, -rayon, -rayon, 2 * rayon, 2 * rayon, 400, 96, 100, 100, couleur);
		ms.pop();
	}

	/** Un angle qui tourne doucement (en degrés par seconde). */
	public static float tour(float vitesse) {
		return (Util.milliTime() % 3600000L) / 1000f * vitesse % 360f;
	}

	/** Encadré de lettrine 26 x 26 réduit à la taille voulue. */
	public void encadre(MatrixStack ms, int x, int y, int taille, int couleur) {
		morceau(ms, x, y, taille, taille, 400, 200, 26, 26, couleur);
	}

	public void fleche(MatrixStack ms, int x, int y, boolean versDroite, int couleur) {
		morceau(ms, x, y, 16, 12, versDroite ? 430 : 448, 200, 16, 12, couleur);
	}

	public static final int LOUPE = 0, MAISON = 1, SIGNET = 2, ETOILE = 3;

	public void petite(MatrixStack ms, int icone, int x, int y, int taille, int couleur) {
		morceau(ms, x, y, taille, taille, 430 + 14 * icone, 214, 12, 12, couleur);
	}

	/** La page qui se tourne : part va de 0 (à plat) à 1 (dans la reliure). */
	public void pageQuiTourne(MatrixStack ms, int x, int y, boolean droite, float part) {
		int w = (int) (180 * Math.cos(part * Math.PI / 2));
		int px = droite ? x + 191 : x + 189 - w;
		ms.push();
		ms.translate(0, 0, 400);
		morceau(ms, px, y + 7, w, 204, droite ? 197 : 15, 13, 180, 204, 0xFFFFFFFF);
		int ombre = (int) (110 * part) << 24;
		LemopeUI.rect(ms, px, y + 7, w, 204, ombre);
		LemopeUI.rect(ms, droite ? px + w : px - 3, y + 7, 3, 204, 0x40000000);
		ms.pop();
	}

	/** Texte à l'échelle voulue. */
	public static void texte(MatrixStack ms, FontRenderer f, String t, float x, float y, float echelle, int couleur) {
		ms.push();
		ms.translate(x, y, 0);
		ms.scale(echelle, echelle, 1);
		f.drawString(ms, t, 0, 0, couleur);
		ms.pop();
	}

	/** Texte centré, réduit s'il dépasse la largeur donnée. */
	public static void centre(MatrixStack ms, FontRenderer f, String t, float cx, float y, float echelle, int largeur, int couleur) {
		float e = Math.min(echelle, largeur / (float) Math.max(1, f.getStringWidth(t)));
		texte(ms, f, t, cx - f.getStringWidth(t) * e / 2f, y + (echelle - e) * 4, e, couleur);
	}

	public static void sonPage() {
		Minecraft.getInstance().getSoundHandler().play(SimpleSound.master(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.0F));
	}
}
