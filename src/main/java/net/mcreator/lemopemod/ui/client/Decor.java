package net.mcreator.lemopemod.ui.client;

import org.lwjgl.opengl.GL11;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.Util;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Les ornements des grands menus : cadres ouvrages, plaques de titre, parchemin, sceaux, icones, portrait en 3D.
 * L'image vient de outils/menus/fabriquer.py (256x256 unites d'interface, 2 pixels par unite).
 */
@OnlyIn(Dist.CLIENT)
public final class Decor {
	private static final ResourceLocation PLANCHE = new ResourceLocation("lemopemodv2:textures/screens/menus.png");
	/** Les cadres des autres univers. */
	private static final ResourceLocation PLANCHE2 = new ResourceLocation("lemopemodv2:textures/screens/menus2.png");
	private static ResourceLocation courante = PLANCHE;
	/** Ordre des cadres sur les planches (4 sur la premiere, les autres sur la seconde). */
	private static final Theme[] CADRES = {Theme.GUILDE, Theme.DRAGON, Theme.PAPILLON, Theme.COMPAGNON, Theme.NECROMANCIE, Theme.TORTUES, Theme.ALCHIMIE,
			Theme.DESERT, Theme.VIDE, Theme.FORGE, Theme.HERBIER};

	/** Les icones de la planche, dans l'ordre ou l'outil les dessine. */
	public enum Icone {
		BOTTE, AILE, RESTER, BOUSSOLE, COLOMBE, BOUCLIER, EPEES, CRANE, COR, SAC, TENUE, PLASTRON, CROIX, COCHE, CADENAS, SABLIER, GAUCHE, DROITE,
		COEUR, POING, ECLAIR, ETOILE, HACHE, PIOCHE, BLE, COFFRE, FANION, MAIN, SOLEIL, CUBE, CIBLE, ROUAGE, OEIL, PAPILLON, DRAGON, PLUME, PLUS
	}

	private Decor() {
	}

	/** Place du cadre de cet univers sur sa planche {colonne, haut} ; choisit la planche (a remettre avec {@link #fini}). */
	private static int[] place(Theme t) {
		int k = 0;
		for (int i = 0; i < CADRES.length; i++)
			if (CADRES[i] == t)
				k = i;
		courante = k < 4 ? PLANCHE : PLANCHE2;
		return k < 4 ? new int[]{k, 0} : new int[]{(k - 4) % 4, (k - 4) / 4 * 120};
	}

	private static void fini() {
		courante = PLANCHE;
	}

	/** Un morceau de la planche, etire a w x h et teinte (couleur 0xAARRGGBB). */
	private static void morceau(MatrixStack ms, int x, int y, int w, int h, int u, int v, int uw, int vh, int couleur) {
		if (w <= 0 || h <= 0)
			return;
		Minecraft.getInstance().getTextureManager().bindTexture(courante);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.color4f(((couleur >> 16) & 255) / 255f, ((couleur >> 8) & 255) / 255f, (couleur & 255) / 255f, (couleur >>> 24) / 255f);
		AbstractGui.blit(ms, x, y, w, h, u, v, uw, vh, 256, 256);
		RenderSystem.color4f(1, 1, 1, 1);
	}

	/** Neuf morceaux : coins intacts (taille c), bords et milieu etires. */
	private static void neuf(MatrixStack ms, int x, int y, int w, int h, int u, int v, int taille, int c, boolean milieu, int couleur) {
		int m = taille - 2 * c;
		int[] px = {x, x + c, x + w - c}, pw = {c, w - 2 * c, c}, pu = {u, u + c, u + c + m}, lu = {c, m, c};
		int[] py = {y, y + c, y + h - c}, ph = {c, h - 2 * c, c}, pv = {v, v + c, v + c + m};
		for (int i = 0; i < 3; i++)
			for (int j = 0; j < 3; j++)
				if (milieu || i != 1 || j != 1)
					morceau(ms, px[i], py[j], pw[i], ph[j], pu[i], pv[j], lu[i], lu[j], couleur);
	}

	/** Un motif de la planche repete dans un rectangle. */
	private static void motif(MatrixStack ms, int x, int y, int w, int h, int u, int v, int uw, int vh, int couleur) {
		for (int i = 0; i < w; i += uw)
			for (int j = 0; j < h; j += vh) {
				int a = Math.min(uw, w - i), b = Math.min(vh, h - j);
				morceau(ms, x + i, y + j, a, b, u, v, a, b, couleur);
			}
	}

	// ------------------------------------------------------------ fenetre

	/** Le grand cadre ouvrage d'un menu. Les coins debordent de 6 pixels autour du rectangle. */
	public static void cadre(MatrixStack ms, int x, int y, int w, int h, Theme t) {
		int[] k = place(t);
		// ombre portee
		for (int i = 3; i > 0; i--)
			LemopeUI.rect(ms, x - i, y - i + 2, w + 2 * i, h + 2 * i, 0x22000000);
		LemopeUI.gradient(ms, x + 2, y + 2, w - 4, h - 4, t.bgTop, t.bgBottom);
		motif(ms, x + 3, y + 3, w - 6, h - 6, k[0] * (courante == PLANCHE ? 32 : 64), k[1] + 88, 32, 32, (t.frame & 0x00FFFFFF) | 0x12000000);
		// lueur en haut de la fenetre
		LemopeUI.gradient(ms, x + 3, y + 3, w - 6, 34, (t.accent & 0x00FFFFFF) | 0x26000000, t.accent & 0x00FFFFFF);
		neuf(ms, x - 6, y - 6, w + 12, h + 12, k[0] * 64, k[1], 64, 28, false, 0xFFFFFFFF);
		fini();
	}

	/** La plaque de titre, a cheval sur le haut du cadre (y = haut du cadre). */
	public static void titre(MatrixStack ms, FontRenderer font, int cx, int y, String texte, Theme t) {
		int[] k = place(t);
		int u = k[0] * 64, v = k[1] + 64;
		int w = Math.max(96, font.getStringWidth(texte) + 40), x = cx - w / 2, py = y - 11;
		morceau(ms, x, py, 24, 24, u, v, 24, 24, 0xFFFFFFFF);
		morceau(ms, x + 24, py, w - 48, 24, u + 24, v, 16, 24, 0xFFFFFFFF);
		morceau(ms, x + w - 24, py, 24, 24, u + 40, v, 24, 24, 0xFFFFFFFF);
		fini();
		font.drawStringWithShadow(ms, texte, cx - font.getStringWidth(texte) / 2f, py + 8, couleurTitre(t));
	}

	/** Le coeur des plaques est sombre : le texte doit etre clair. */
	private static int couleurTitre(Theme t) {
		switch (t) {
			case GUILDE :
			case NECROMANCIE :
				return Theme.OR_CLAIR;
			case ALCHIMIE :
			case DESERT :
			case FORGE :
				return t.text;
			default :
				return t.plateText;
		}
	}

	/** Un titre de rubrique : icone, mot, et un filet qui s'efface vers la droite. */
	public static void rubrique(MatrixStack ms, FontRenderer font, Icone ic, String texte, int x, int y, int w, int couleur) {
		icone(ms, ic, x, y - 1, 10, couleur);
		font.drawStringWithShadow(ms, texte, x + 13, y, couleur);
		int fx = x + 18 + font.getStringWidth(texte), n = x + w - fx, pas = Math.max(1, n / 16);
		for (int i = 0; i < 16; i++)
			LemopeUI.rect(ms, fx + i * pas, y + 4, pas, 1, (couleur & 0x00FFFFFF) | ((0xB0 - i * 11) << 24));
	}

	/** Rectangle aux coins coupes : bord, puis fond en degrade. */
	public static void plaque(MatrixStack ms, int x, int y, int w, int h, int bord, int haut, int bas) {
		LemopeUI.rect(ms, x + 2, y, w - 4, h, 0xFF000000);
		LemopeUI.rect(ms, x, y + 2, w, h - 4, 0xFF000000);
		LemopeUI.rect(ms, x + 1, y + 1, w - 2, h - 2, bord);
		LemopeUI.gradient(ms, x + 2, y + 2, w - 4, h - 4, haut, bas);
		LemopeUI.rect(ms, x + 2, y + 2, 1, 1, bord);
		LemopeUI.rect(ms, x + w - 3, y + 2, 1, 1, bord);
		LemopeUI.rect(ms, x + 2, y + h - 3, 1, 1, bord);
		LemopeUI.rect(ms, x + w - 3, y + h - 3, 1, 1, bord);
	}

	/** Un encart sombre (explications, etat). */
	public static void encart(MatrixStack ms, int x, int y, int w, int h, Theme t) {
		plaque(ms, x, y, w, h, t.slotEdge, t.slotBg, LemopeUI.mix(t.slotBg, t.bgTop, 0.5f));
	}

	/** Jauge avec son texte au milieu. */
	public static void jauge(MatrixStack ms, FontRenderer font, int x, int y, int w, double part, int couleur, String texte) {
		LemopeUI.bar(ms, x + 1, y + 1, w - 2, 9, part, LemopeUI.mix(couleur, 0xFFFFFFFF, 0.45f), couleur, LemopeUI.mix(couleur, 0xFF000000, 0.45f), 0xFF15100F);
		font.drawStringWithShadow(ms, texte, x + (w - font.getStringWidth(texte)) / 2f, y + 2, 0xFFFFFFFF);
	}

	// ------------------------------------------------------------ icones, parchemin, sceaux

	public static void icone(MatrixStack ms, Icone ic, int x, int y, int taille, int couleur) {
		int n = ic.ordinal();
		morceau(ms, x, y, taille, taille, (n % 16) * 16, 120 + (n / 16) * 16, 16, 16, couleur);
	}

	/** Icone avec son ombre. */
	public static void iconeOmbre(MatrixStack ms, Icone ic, int x, int y, int taille, int couleur) {
		icone(ms, ic, x + 1, y + 1, taille, 0xA0000000);
		icone(ms, ic, x, y, taille, couleur);
	}

	public static void halo(MatrixStack ms, int cx, int cy, int rayon, int couleur) {
		morceau(ms, cx - rayon, cy - rayon, 2 * rayon, 2 * rayon, 64, 168, 64, 64, couleur);
	}

	public static void parchemin(MatrixStack ms, int x, int y, int w, int h, int teinte) {
		neuf(ms, x, y, w, h, 0, 168, 64, 12, true, teinte);
	}

	/** Le bois du tableau d'affichage, dans un cadre sombre. */
	public static void bois(MatrixStack ms, int x, int y, int w, int h) {
		LemopeUI.rect(ms, x - 2, y - 2, w + 4, h + 4, 0xFF000000);
		LemopeUI.rect(ms, x - 1, y - 1, w + 2, h + 2, 0xFF7A5228);
		motif(ms, x, y, w, h, 128, 88, 64, 32, 0xFFFFFFFF);
		LemopeUI.gradient(ms, x, y, w, 8, 0x90000000, 0x00000000);
		LemopeUI.gradient(ms, x, y + h - 6, w, 6, 0x00000000, 0x60000000);
	}

	public static void clou(MatrixStack ms, int cx, int cy) {
		morceau(ms, cx - 4, cy - 4, 8, 8, 216, 168, 8, 8, 0xFFFFFFFF);
	}

	/** Sceau de cire avec une lettre, centre sur cx, cy. */
	public static void sceau(MatrixStack ms, FontRenderer font, String lettre, int cx, int cy, int taille, int couleur) {
		morceau(ms, cx - taille / 2, cy - taille / 2, taille, taille, 192, 168, 24, 24, couleur);
		float e = font.getStringWidth(lettre) > taille * 0.62f ? taille * 0.62f / font.getStringWidth(lettre) : 1f;
		ms.push();
		ms.translate(cx, cy, 0);
		ms.scale(e, e, 1);
		font.drawStringWithShadow(ms, lettre, -font.getStringWidth(lettre) / 2f + 0.5f, -3.5f, 0xFFFFFFFF);
		ms.pop();
	}

	// ------------------------------------------------------------ creatures

	private static void decoupe(int x, int y, int w, int h) {
		Minecraft mc = Minecraft.getInstance();
		double e = mc.getMainWindow().getGuiScaleFactor();
		GL11.glEnable(GL11.GL_SCISSOR_TEST);
		GL11.glScissor((int) (x * e), (int) (mc.getMainWindow().getFramebufferHeight() - (y + h) * e), (int) Math.max(0, w * e), (int) Math.max(0, h * e));
	}

	private static void finDecoupe() {
		GL11.glDisable(GL11.GL_SCISSOR_TEST);
	}

	/** La creature en 3D dans un rectangle (elle ne deborde jamais). zoom 1 = elle remplit la hauteur. */
	public static void creature(LivingEntity e, int x, int y, int w, int h, float zoom, int mx, int my) {
		float taille = Math.max(e.getHeight(), e.getWidth() * 0.9F);
		int echelle = (int) Math.max(2, h * 0.78f / Math.max(0.3f, taille) * zoom);
		int cx = x + w / 2, cy = y + h - Math.max(2, h / 8);
		decoupe(x, y, w, h);
		try {
			InventoryScreen.drawEntityOnScreen(cx, cy, echelle, cx - mx, cy - h / 2f - my, e);
		} catch (Throwable ignored) {
			// un modele qui refuse de se dessiner ne doit pas fermer le menu
		}
		finDecoupe();
		RenderSystem.color4f(1, 1, 1, 1);
	}

	/** Grand portrait : niche sombre, lueur, cercle de runes qui tourne au sol, creature. */
	public static void portrait(MatrixStack ms, LivingEntity e, int x, int y, int w, int h, float zoom, Theme t, int mx, int my) {
		int rgb = t.accent & 0x00FFFFFF;
		plaque(ms, x, y, w, h, t.frame, LemopeUI.mix(t.slotBg, 0xFF000000, 0.3f), LemopeUI.mix(t.slotBg, t.accent, 0.22f));
		decoupe(x + 2, y + 2, w - 4, h - 4);
		halo(ms, x + w / 2, y + h / 2 + 6, h * 2 / 3, rgb | 0x70000000);
		ms.push();
		ms.translate(x + w / 2f, y + h - Math.max(2, h / 8) - 1, 0);
		ms.scale(1.25f, 0.36f, 1f);
		ms.rotate(Vector3f.ZP.rotationDegrees((Util.milliTime() % 40000L) * 0.009f));
		morceau(ms, -36, -36, 72, 72, 128, 168, 64, 64, rgb | 0xC0000000);
		ms.pop();
		finDecoupe();
		if (e != null)
			creature(e, x + 2, y + 2, w - 4, h - 4, zoom, mx, my);
	}
}
