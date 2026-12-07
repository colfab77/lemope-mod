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
 * la page de gauche liste les 10 sorts de l'élément, la page de droite détaille le sort choisi
 * (sous un cercle runique), et les 8 cases de la roue sont serties sous le livre.
 * Cliquer un sort appris puis une case de la roue pour l'y ranger (ou survoler un sort et taper 1 à 8).
 * Clic droit sur une case : la vider.
 */
@OnlyIn(Dist.CLIENT)
public class GrimoireScreen extends Screen {
	private static final ResourceLocation LIVRE = new ResourceLocation("lemopemodv2", "textures/screens/magie/livre.png");
	private static final int W = 360, H = 230;
	private static final int ENCRE = 0x3A2616, ENCRE_PALE = 0x8A7656, OR = 0x9A6A1A;
	private int element;
	private int choisi = -1;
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
		if (element < 0) {
			Sort a = MagieClient.actif();
			element = a != null ? a.element.ordinal() : Math.max(0, MagieClient.etat.coeur);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private int x0() {
		return (width - W) / 2;
	}

	private int y0() {
		return (height - H) / 2 - 6;
	}

	/** La ligne de sort sous la souris (page de gauche). */
	private int ligne(double mx, double my) {
		int x0 = x0(), y = (int) my - (y0() + 46);
		if (mx < x0 + 16 || mx > x0 + 176)
			return -1;
		return y >= 0 && y < 10 * 16 ? y / 16 : -1;
	}

	private int caseRoue(double mx, double my) {
		int y = y0() + H + 2;
		if (my < y || my > y + 22)
			return -1;
		int x = (int) mx - caseX(0);
		return x >= 0 && x < 8 * 28 && x % 28 < 22 ? x / 28 : -1;
	}

	private int caseX(int i) {
		return x0() + W / 2 - 4 * 28 + 3 + i * 28;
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
		int r = ruban(mx, my);
		if (r >= 0) {
			element = r;
			choisi = -1;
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
			Sort s = Sort.de(Element.values()[element], l);
			choisi = MagieClient.connait(s) ? s.ordinal() : -1;
			return true;
		}
		return super.mouseClicked(mx, my, b);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double d) {
		element = Math.floorMod(element + (d < 0 ? 1 : -1), 9);
		choisi = -1;
		return true;
	}

	@Override
	public boolean keyPressed(int key, int scan, int mod) {
		if (key >= GLFW.GLFW_KEY_1 && key <= GLFW.GLFW_KEY_8) {
			int l = ligne(dernierX, dernierY);
			Sort s = l >= 0 ? Sort.de(Element.values()[element], l) : choisi >= 0 ? Sort.de(choisi) : null;
			if (s != null && MagieClient.connait(s))
				MagieReseau.envoyer(MagieReseau.Action.RANGER, key - GLFW.GLFW_KEY_1, s.ordinal());
			return true;
		}
		if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT) {
			element = Math.floorMod(element + (key == GLFW.GLFW_KEY_RIGHT ? 1 : -1), 9);
			choisi = -1;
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
		dernierX = mx;
		dernierY = my;
		temps += pt;
		renderBackground(ms);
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
		for (int i = 0; i < 10; i++) {
			Sort s = Sort.de(el, i);
			int ly = y0 + 46 + i * 16;
			boolean sait = MagieClient.connait(s);
			if (s.ordinal() == choisi)
				fill(ms, x0 + 18, ly - 3, x0 + 175, ly + 12, 0x40C08A20);
			else if (i == survol)
				fill(ms, x0 + 18, ly - 3, x0 + 175, ly + 12, 0x20603010);
			// la gemme du rang
			int gemme = i == 9 ? 0xFFB040E0 : i >= 6 ? 0xFFD0A020 : i >= 3 ? 0xFF8090A8 : 0xFFA06030;
			int gx = x0 + 22, gy = ly + 1;
			fill(ms, gx + 2, gy, gx + 5, gy + 7, gemme);
			fill(ms, gx, gy + 2, gx + 7, gy + 5, gemme);
			fill(ms, gx + 2, gy + 2, gx + 4, gy + 4, 0xFFFFFFFF);
			String nom = sait ? s.nom : "· · · " + Sort.RANGS[s.rang()] + " · · ·";
			texte(ms, nom, x0 + 33, ly, sait ? (i == 9 ? 0x5A1A70 : encre(el)) : 0xA89878);
			if (sait) {
				int rc = MagieClient.etat.recharges[s.ordinal()];
				String droite = rc > 0 ? (rc + 19) / 20 + "s" : "" + MagieClient.cout(s);
				texte(ms, droite, x0 + 172 - font.getStringWidth(droite), ly, rc > 0 ? 0x8A3020 : 0x1A4A8A);
			}
		}
		// le mana, en bas de la page de gauche
		int by = y0 + H - 30;
		float m = MagieClient.etat.max > 0 ? MagieClient.etat.mana / MagieClient.etat.max : 0;
		fill(ms, x0 + 24, by, x0 + 168, by + 6, 0xFF4A3420);
		fill(ms, x0 + 25, by + 1, x0 + 25 + (int) (142 * MathHelper.clamp(m, 0, 1)), by + 5, 0xFF3A8AE0);
		fill(ms, x0 + 25, by + 1, x0 + 25 + (int) (142 * MathHelper.clamp(m, 0, 1)), by + 2, 0xFF9AD0FF);
		centre(ms, (int) MagieClient.etat.mana + " / " + (int) MagieClient.etat.max + " mana  (+" + String.format("%.1f", MagieClient.etat.regen) + "/s)", g,
				by + 9, MagieClient.etat.grimoire ? 0x1A4A8A : 0x8A3020);

		// ---------------- page de droite : le sort
		int d = x0 + 266;
		Sort s = survol >= 0 ? Sort.de(el, survol) : choisi >= 0 ? Sort.de(choisi) : null;
		// un cercle runique qui tourne doucement derrière le texte
		ResourceLocation cercle = new ResourceLocation("lemopemodv2", "textures/entities/magie/cercle_" + el.id + ".png");
		minecraft.getTextureManager().bindTexture(cercle);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.color4f(((encre(el) >> 16) & 255) / 255F, ((encre(el) >> 8) & 255) / 255F, (encre(el) & 255) / 255F, 0.16F);
		ms.push();
		ms.translate(d, y0 + 112, 0);
		ms.rotate(net.minecraft.util.math.vector.Vector3f.ZP.rotationDegrees(temps * 0.3F));
		blit(ms, -70, -70, 140, 140, 0, 0, 256, 256, 256, 256);
		ms.pop();
		RenderSystem.color4f(1F, 1F, 1F, 1F);
		if (s == null) {
			grand(ms, "Grimoire", d, y0 + 22, OR, 1.4F);
			grand(ms, "des Arcanes", d, y0 + 36, OR, 1.1F);
			int ty = y0 + 66;
			for (String l : Texte.couper(font, el.bonus(), 150)) {
				centre(ms, l, d, ty, ENCRE);
				ty += 10;
			}
			ty += 8;
			for (String l : Texte.couper(font, "Clique un sort appris, puis une case de la roue sous le livre. Ou survole-le et tape 1 à 8.", 150)) {
				centre(ms, l, d, ty, ENCRE_PALE);
				ty += 10;
			}
			centre(ms, "Molette ou flèches : changer d'élément", d, y0 + H - 34, ENCRE_PALE);
		} else {
			boolean sait = MagieClient.connait(s);
			grand(ms, s.nom, d, y0 + 20, s.rang() == 3 ? 0x5A1A70 : encre(el), s.nom.length() > 18 ? 1.05F : 1.3F);
			int rangC = s.rang() == 3 ? 0x7A2A90 : s.rang() == 2 ? 0x9A6A10 : s.rang() == 1 ? 0x4A5A70 : 0x7A4A20;
			centre(ms, "— " + Sort.RANGS[s.rang()] + " —", d, y0 + 34, rangC);
			int ty = y0 + 50;
			texte(ms, "Mana", d - 70, ty, ENCRE_PALE);
			String c = "" + MagieClient.cout(s);
			texte(ms, c, d + 70 - font.getStringWidth(c), ty, 0x1A4A8A);
			ty += 11;
			texte(ms, "Recharge", d - 70, ty, ENCRE_PALE);
			float sec = s.recharge / 20F;
			String rc = sec >= 60 ? Math.round(sec / 60) + " min" : (sec < 10 ? String.format("%.1f", sec) : "" + Math.round(sec)) + " s";
			texte(ms, rc, d + 70 - font.getStringWidth(rc), ty, ENCRE);
			ty += 11;
			if (s.reactif > 0) {
				texte(ms, "Consomme", d - 70, ty, ENCRE_PALE);
				String r = s.reactifTexte();
				texte(ms, r, d + 70 - font.getStringWidth(r), ty, 0x7A4A10);
				ty += 11;
			}
			ty += 4;
			fill(ms, d - 60, ty, d + 60, ty + 1, 0x60906030);
			ty += 7;
			for (String l : Texte.couper(font, s.description, 148)) {
				centre(ms, l, d, ty, ENCRE);
				ty += 10;
			}
			if (!sait) {
				ty += 6;
				for (String l : Texte.couper(font, comment(s), 148)) {
					centre(ms, l, d, ty, 0x8A3020);
					ty += 10;
				}
			}
		}

		// ---------------- la roue, sertie sous le livre
		int ry = y0 + H + 2;
		int vise = caseRoue(mx, my);
		for (int i = 0; i < 8; i++) {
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
			font.drawStringWithShadow(ms, "" + (i + 1), cx + 1, ry + 1, 0xA0A0A0);
			if (i == vise && rs != null)
				renderTooltip(ms, new StringTextComponent(rs.nom), mx, my);
		}
		if (survolRuban >= 0)
			renderTooltip(ms, new StringTextComponent(Element.values()[survolRuban].nom), mx, my);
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
