package net.mcreator.lemopemod.magie.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.Screen;

import net.mcreator.lemopemod.magie.Sort;
import net.mcreator.lemopemod.magie.MagieReseau;
import net.mcreator.lemopemod.magie.Element;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Le Grimoire des Arcanes, comme un vrai livre ouvert : des rubans pour les 9 éléments en haut,
 * la page de gauche liste les sorts de l'élément (10 par page, on tourne les pages s'il y en a plus),
 * la page de droite détaille le sort choisi (sous un cercle runique), et les cases de la roue sont serties sous le livre.
 * Cliquer un sort appris puis une case de la roue pour l'y ranger (ou survoler un sort et taper 1 à 9, 0 pour la 10e).
 * Le tout se réduit pour tenir dans l'écran, quelle que soit la taille d'interface choisie.
 * Clic droit sur une case : la vider.
 */
@OnlyIn(Dist.CLIENT)
public class GrimoireScreen extends Screen {
	private static final ResourceLocation LIVRE = new ResourceLocation("lemopemodv2", "textures/screens/magie/livre.png");
	private static final int W = 360, H = 230;
	private static final int ENCRE = 0x3A2616, ENCRE_PALE = 0x8A7656, OR = 0x9A6A1A;
	/** Place prise par le tout (rubans au-dessus, roue en dessous) : sert à réduire le livre s'il ne tient pas. */
	private static final int TOUT_L = 372, TOUT_H = 290, PAR_PAGE = 10, LIGNE = 13;
	private int element;
	private int page;
	private int choisi = -1;
	/** Échelle du livre (1 = taille normale) et taille de l'écran vue à cette échelle. */
	private float k = 1F;
	private int vw, vh;
	private float temps;

	public GrimoireScreen(int element) {
		super(new StringTextComponent("Grimoire des Arcanes"));
		this.element = element;
	}

	/** Ouvre le livre sur un sort déjà choisi (pour l'essai visuel). */
	public GrimoireScreen(int element, int choisi) {
		this(element);
		this.choisi = choisi;
	}

	@Override
	protected void init() {
		mesurer();
		if (element < 0) {
			Sort a = MagieClient.actif();
			element = a != null ? a.element.ordinal() : Math.max(0, MagieClient.etat.coeur);
		}
	}

	private void mesurer() {
		k = Math.min(1F, Math.min((height - 4) / (float) TOUT_H, (width - 4) / (float) TOUT_L));
		vw = (int) (width / k);
		vh = (int) (height / k);
	}

	private java.util.List<Sort> sorts() {
		return Sort.de(Element.values()[element]);
	}

	private int pages() {
		return Math.max(1, (sorts().size() + PAR_PAGE - 1) / PAR_PAGE);
	}

	/** Le sort de la ligne l de la page affichée (null si la ligne est vide). */
	private Sort sortLigne(int l) {
		java.util.List<Sort> t = sorts();
		int i = page * PAR_PAGE + l;
		return l >= 0 && i < t.size() ? t.get(i) : null;
	}

	private void changerElement(int e) {
		element = Math.floorMod(e, 9);
		page = 0;
		choisi = -1;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private int x0() {
		return (vw - W) / 2;
	}

	private int y0() {
		return (vh - TOUT_H) / 2 + 30;
	}

	private static final int L_HAUT = 47;

	/** La ligne de sort sous la souris (page de gauche). */
	private int ligne(double mx, double my) {
		int x0 = x0(), y = (int) my - (y0() + L_HAUT - 2);
		if (mx < x0 + 26 || mx > x0 + 166)
			return -1;
		int l = y >= 0 && y < PAR_PAGE * LIGNE ? y / LIGNE : -1;
		return sortLigne(l) != null ? l : -1;
	}

	/** Les flèches pour tourner les pages (-1 / +1), ou 0. */
	private int fleche(double mx, double my) {
		int y = y0() + L_HAUT + PAR_PAGE * LIGNE + 1;
		if (pages() <= 1 || my < y - 2 || my > y + 10)
			return 0;
		int g = x0() + 96;
		return mx >= g - 44 && mx < g - 30 ? -1 : mx > g + 30 && mx <= g + 44 ? 1 : 0;
	}

	private int caseRoue(double mx, double my) {
		int y = y0() + H + 2;
		if (my < y || my > y + 22)
			return -1;
		int x = (int) mx - caseX(0);
		return x >= 0 && x < MagieJoueurRoue() * 28 && x % 28 < 22 ? x / 28 : -1;
	}

	private static int MagieJoueurRoue() {
		return net.mcreator.lemopemod.magie.MagieJoueur.ROUE;
	}

	private int caseX(int i) {
		return x0() + W / 2 - MagieJoueurRoue() * 14 + 3 + i * 28;
	}

	private int ruban(double mx, double my) {
		int y0 = y0();
		if (my < y0 - 20 || my > y0 + 6)
			return -1;
		for (int i = 0; i < 9; i++) {
			int x = rubanX(i);
			if (mx >= x && mx < x + 16)
				return i;
		}
		return -1;
	}

	private int rubanX(int i) {
		return x0() + 30 + i * 34 + (i >= 5 ? 6 : 0);
	}

	@Override
	public boolean mouseClicked(double mx, double my, int b) {
		mx /= k;
		my /= k;
		int r = ruban(mx, my);
		if (r >= 0) {
			changerElement(r);
			return true;
		}
		int f = fleche(mx, my);
		if (f != 0) {
			page = Math.floorMod(page + f, pages());
			return true;
		}
		int c = caseRoue(mx, my);
		if (c >= 0) {
			if (b == 1)
				MagieReseau.envoyer(MagieReseau.Action.RANGER, c, -1);
			else if (choisi >= 0)
				MagieReseau.envoyer(MagieReseau.Action.RANGER, c, choisi);
			else
				MagieReseau.envoyer(MagieReseau.Action.CHOISIR, c, 0);
			return true;
		}
		int l = ligne(mx, my);
		if (l >= 0) {
			Sort s = sortLigne(l);
			choisi = MagieClient.connait(s) ? s.ordinal() : -1;
			return true;
		}
		return super.mouseClicked(mx, my, b);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double d) {
		changerElement(element + (d < 0 ? 1 : -1));
		return true;
	}

	@Override
	public boolean keyPressed(int key, int scan, int mod) {
		if (key >= GLFW.GLFW_KEY_0 && key <= GLFW.GLFW_KEY_9) {
			int c = key == GLFW.GLFW_KEY_0 ? 9 : key - GLFW.GLFW_KEY_1;
			int l = ligne(dernierX, dernierY);
			Sort s = l >= 0 ? sortLigne(l) : choisi >= 0 ? Sort.de(choisi) : null;
			if (c < MagieJoueurRoue() && s != null && MagieClient.connait(s))
				MagieReseau.envoyer(MagieReseau.Action.RANGER, c, s.ordinal());
			return true;
		}
		if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT) {
			changerElement(element + (key == GLFW.GLFW_KEY_RIGHT ? 1 : -1));
			return true;
		}
		if ((key == GLFW.GLFW_KEY_PAGE_UP || key == GLFW.GLFW_KEY_PAGE_DOWN || key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_DOWN) && pages() > 1) {
			page = Math.floorMod(page + (key == GLFW.GLFW_KEY_PAGE_DOWN || key == GLFW.GLFW_KEY_DOWN ? 1 : -1), pages());
			return true;
		}
		return super.keyPressed(key, scan, mod);
	}

	private double dernierX, dernierY;

	/** La couleur d'un élément, foncée pour l'encre sur le parchemin. */
	private static int encre(Element e) {
		int c = e.couleur;
		float k = e == Element.AIR || e == Element.GLACE || e == Element.LUMIERE ? 0.45F : 0.62F;
		int r = (int) (((c >> 16) & 255) * k), g = (int) (((c >> 8) & 255) * k), b = (int) ((c & 255) * k);
		return r << 16 | g << 8 | b;
	}

	private void texte(MatrixStack ms, String t, int x, int y, int c) {
		font.drawString(ms, t, x, y, c);
	}

	private void centre(MatrixStack ms, String t, int x, int y, int c) {
		font.drawString(ms, t, x - font.getStringWidth(t) / 2F, y, c);
	}

	private void grand(MatrixStack ms, String t, int x, int y, int c, float k) {
		ms.push();
		ms.translate(x, y, 0);
		ms.scale(k, k, 1);
		font.drawString(ms, t, -font.getStringWidth(t) / 2F, 0, c);
		ms.pop();
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		temps += pt;
		renderBackground(ms);
		mesurer();
		ms.push();
		ms.scale(k, k, 1F);
		mx = (int) (mx / k);
		my = (int) (my / k);
		dernierX = mx;
		dernierY = my;
		int x0 = x0(), y0 = y0();
		Element el = Element.values()[element];
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();

		// les rubans des éléments, derrière le livre
		int survolRuban = ruban(mx, my);
		minecraft.getTextureManager().bindTexture(LIVRE);
		for (Element e : Element.values()) {
			int i = e.ordinal();
			int x = rubanX(i);
			int sort = i == element ? 8 : i == survolRuban ? 4 : 0;
			float k = MagieClient.ecole(e) ? 1F : 0.45F;
			RenderSystem.color4f(e.r() * k, e.g() * k, e.b() * k, 1F);
			blit(ms, x, y0 - 18 - sort, 16, 34, 820, 0, 28, 60, 1024, 512);
		}
		RenderSystem.color4f(1F, 1F, 1F, 1F);
		for (Element e : Element.values()) {
			int i = e.ordinal();
			int sort = i == element ? 8 : i == survolRuban ? 4 : 0;
			RoueMagieScreen.icone(ms, minecraft, e, rubanX(i) + 2, y0 - 16 - sort, 12);
		}

		// le livre
		minecraft.getTextureManager().bindTexture(LIVRE);
		RenderSystem.color4f(1F, 1F, 1F, 1F);
		blit(ms, x0, y0, W, H, 0, 0, 720, 460, 1024, 512);

		// ---------------- page de gauche : l'élément et ses 10 sorts
		int g = x0 + 96;
		boolean ouvert = MagieClient.ecole(el);
		RoueMagieScreen.icone(ms, minecraft, el, g - 8 - font.getStringWidth(el.nom) / 2 - 12, y0 + 17, 12);
		grand(ms, el.nom, g + 4, y0 + 18, encre(el), 1.25F);
		float red = MagieClient.reduction(el);
		centre(ms, ouvert ? "Affinité : -" + Math.round(red * 100) + " % de mana" : "École fermée : lis son grimoire", g, y0 + 32, ENCRE_PALE);
		int survol = ligne(mx, my);
		for (int i = 0; i < PAR_PAGE; i++) {
			Sort s = sortLigne(i);
			if (s == null)
				break;
			int ly = y0 + L_HAUT + i * LIGNE;
			boolean sait = MagieClient.connait(s);
			if (s.ordinal() == choisi)
				fill(ms, x0 + 26, ly - 2, x0 + 166, ly + 10, 0x40C08A20);
			else if (i == survol)
				fill(ms, x0 + 26, ly - 2, x0 + 166, ly + 10, 0x20603010);
			// la gemme du rang
			int rg = s.rang();
			int gemme = rg == 3 ? 0xFFB040E0 : rg == 2 ? 0xFFD0A020 : rg == 1 ? 0xFF8090A8 : 0xFFA06030;
			int gx = x0 + 29, gy = ly;
			fill(ms, gx + 2, gy, gx + 5, gy + 7, gemme);
			fill(ms, gx, gy + 2, gx + 7, gy + 5, gemme);
			fill(ms, gx + 2, gy + 2, gx + 4, gy + 4, 0xFFFFFFFF);
			String nom = sait ? s.nom : "· · · " + Sort.RANGS[s.rang()] + " · · ·";
			String droite = sait ? "" + MagieClient.cout(s) : "";
			// un nom trop long est resserré pour ne pas toucher le coût
			int place = 162 - 40 - font.getStringWidth(droite) - 5, lg = font.getStringWidth(nom);
			int coul = sait ? (rg == 3 ? 0x5A1A70 : encre(el)) : 0xA89878;
			if (lg > place) {
				ms.push();
				ms.translate(x0 + 40, ly + 1, 0);
				ms.scale(place / (float) lg, 0.9F, 1F);
				font.drawString(ms, nom, 0, 0, coul);
				ms.pop();
			} else
				texte(ms, nom, x0 + 40, ly, coul);
			if (sait)
				texte(ms, droite, x0 + 162 - font.getStringWidth(droite), ly, 0x1A4A8A);
		}
		if (pages() > 1) {
			int fy = y0 + L_HAUT + PAR_PAGE * LIGNE + 1, fl = fleche(mx, my);
			centre(ms, "Page " + (page + 1) + " / " + pages(), g, fy, ENCRE_PALE);
			texte(ms, "◀", g - 42, fy, fl < 0 ? OR : ENCRE_PALE);
			texte(ms, "▶", g + 34, fy, fl > 0 ? OR : ENCRE_PALE);
		}
		// le mana, en bas de la page de gauche
		int by = y0 + H - 40;
		float m = MagieClient.etat.max > 0 ? MagieClient.etat.mana / MagieClient.etat.max : 0;
		fill(ms, x0 + 34, by, x0 + 158, by + 6, 0xFF4A3420);
		fill(ms, x0 + 35, by + 1, x0 + 35 + (int) (122 * MathHelper.clamp(m, 0, 1)), by + 5, 0xFF3A8AE0);
		fill(ms, x0 + 35, by + 1, x0 + 35 + (int) (122 * MathHelper.clamp(m, 0, 1)), by + 2, 0xFF9AD0FF);
		centre(ms, (int) MagieClient.etat.mana + " / " + (int) MagieClient.etat.max + " mana  (+" + String.format("%.1f", MagieClient.etat.regen) + "/s)", g,
				by + 9, MagieClient.etat.grimoire ? 0x1A4A8A : 0x8A3020);

		// ---------------- page de droite : le sort
		int d = x0 + 266;
		Sort s = survol >= 0 ? sortLigne(survol) : choisi >= 0 ? Sort.de(choisi) : null;
		// un cercle runique qui tourne doucement derrière le texte
		ResourceLocation cercle = new ResourceLocation("lemopemodv2", "textures/entities/magie/cercle_" + el.id + ".png");
		minecraft.getTextureManager().bindTexture(cercle);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.color4f(((encre(el) >> 16) & 255) / 255F, ((encre(el) >> 8) & 255) / 255F, (encre(el) & 255) / 255F, 0.16F);
		ms.push();
		ms.translate(d, y0 + 110, 0);
		ms.rotate(net.minecraft.util.math.vector.Vector3f.ZP.rotationDegrees(temps * 0.3F));
		blit(ms, -62, -62, 124, 124, 0, 0, 256, 256, 256, 256);
		ms.pop();
		RenderSystem.color4f(1F, 1F, 1F, 1F);
		if (s == null) {
			grand(ms, "Grimoire", d, y0 + 24, OR, 1.4F);
			grand(ms, "des Arcanes", d, y0 + 38, OR, 1.1F);
			int ty = y0 + 66;
			for (String l : Texte.couper(font, el.bonus(), 128)) {
				centre(ms, l, d, ty, ENCRE);
				ty += 10;
			}
			ty += 8;
			for (String l : Texte.couper(font, "Clique un sort appris, puis une case de la roue sous le livre. Ou survole-le et tape 1 à 9 (0 pour la 10e).", 128)) {
				centre(ms, l, d, ty, ENCRE_PALE);
				ty += 10;
			}
			for (String l : Texte.couper(font, "Molette ou ◀ ▶ : changer d'élément", 128)) {
				centre(ms, l, d, ty + 6, ENCRE_PALE);
				ty += 10;
			}
		} else {
			boolean sait = MagieClient.connait(s);
			grand(ms, s.nom, d, y0 + 22, s.rang() == 3 ? 0x5A1A70 : encre(el), s.nom.length() > 16 ? 1F : 1.25F);
			int rangC = s.rang() == 3 ? 0x7A2A90 : s.rang() == 2 ? 0x9A6A10 : s.rang() == 1 ? 0x4A5A70 : 0x7A4A20;
			centre(ms, "— " + Sort.RANGS[s.rang()] + " —", d, y0 + 36, rangC);
			int ty = y0 + 52;
			texte(ms, "Mana", d - 60, ty, ENCRE_PALE);
			String c = "" + MagieClient.cout(s);
			texte(ms, c, d + 60 - font.getStringWidth(c), ty, 0x1A4A8A);
			ty += 15;
			fill(ms, d - 50, ty, d + 50, ty + 1, 0x60906030);
			ty += 7;
			for (String l : Texte.couper(font, s.description, 128)) {
				centre(ms, l, d, ty, ENCRE);
				ty += 10;
			}
			if (!sait) {
				ty += 6;
				for (String l : Texte.couper(font, comment(s), 128)) {
					centre(ms, l, d, ty, 0x8A3020);
					ty += 10;
				}
			}
		}

		// ---------------- la roue, sertie sous le livre
		int ry = y0 + H + 2;
		int vise = caseRoue(mx, my);
		for (int i = 0; i < MagieJoueurRoue(); i++) {
			int cx = caseX(i);
			Sort rs = Sort.de(MagieClient.etat.roue[i]);
			minecraft.getTextureManager().bindTexture(LIVRE);
			if (i == vise)
				RenderSystem.color4f(1F, 1F, 0.75F, 1F);
			else if (i == MagieClient.etat.actif)
				RenderSystem.color4f(1F, 0.9F, 0.5F, 1F);
			else
				RenderSystem.color4f(0.85F, 0.85F, 0.85F, 1F);
			blit(ms, cx, ry, 22, 22, 740, 0, 64, 64, 1024, 512);
			RenderSystem.color4f(1F, 1F, 1F, 1F);
			if (rs != null) {
				RoueMagieScreen.icone(ms, minecraft, rs.element, cx + 4, ry + 4, 14);
				String n = "" + (rs.numero() + 1);
				font.drawStringWithShadow(ms, n, cx + 20 - font.getStringWidth(n), ry + 13, 0xFFFFFF);
			}
			font.drawStringWithShadow(ms, "" + (i + 1) % 10, cx + 1, ry + 1, 0xA0A0A0);
			if (i == vise && rs != null)
				renderTooltip(ms, new StringTextComponent(rs.nom), mx, my);
		}
		if (survolRuban >= 0)
			renderTooltip(ms, new StringTextComponent(Element.values()[survolRuban].nom), mx, my);
		ms.pop();
		super.render(ms, mx, my, pt);
	}

	/** Comment apprendre un sort qu'on ne connaît pas. */
	private static String comment(Sort s) {
		switch (s.rang()) {
			case 0 :
				return "S'apprend avec un parchemin de cet élément (papier, encre et essence).";
			case 1 :
			case 2 :
				return "S'apprend avec un parchemin ancien : élémentaires, peuples, coffres. Il faut 2 sorts du rang d'avant.";
			default :
				return "S'apprend avec une page légendaire, sur un grand boss.";
		}
	}
}
