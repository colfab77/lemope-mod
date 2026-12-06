package net.mcreator.lemopemod.magie.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.client.gui.screen.Screen;

import net.mcreator.lemopemod.magie.Sort;
import net.mcreator.lemopemod.magie.MagieReseau;
import net.mcreator.lemopemod.magie.MagieJoueur;
import net.mcreator.lemopemod.magie.Element;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Le Grimoire des Arcanes : un onglet par élément, les 10 sorts (appris ou non, rang, coût, réactif),
 * l'affinité du joueur, et la roue en bas. Cliquer un sort appris puis une case de la roue pour l'y ranger
 * (ou survoler un sort et taper 1 à 8). Clic droit sur une case : la vider.
 */
@OnlyIn(Dist.CLIENT)
public class GrimoireScreen extends Screen {
	private static final int W = 320, H = 230;
	private int element;
	private int choisi = -1;

	public GrimoireScreen(int element) {
		super(new StringTextComponent("Grimoire des Arcanes"));
		this.element = element;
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
		return (height - H) / 2;
	}

	private int ligne(double my) {
		int y = (int) my - (y0() + 46);
		return y >= 0 && y < 10 * 13 ? y / 13 : -1;
	}

	private int caseRoue(double mx, double my) {
		int y = y0() + H - 26;
		if (my < y || my > y + 20)
			return -1;
		int x = (int) mx - (x0() + 70);
		return x >= 0 && x < 8 * 24 && x % 24 < 21 ? x / 24 : -1;
	}

	@Override
	public boolean mouseClicked(double mx, double my, int b) {
		int x0 = x0(), y0 = y0();
		// onglets
		if (mx >= x0 + 4 && mx < x0 + 26 && my >= y0 + 24) {
			int i = ((int) my - (y0 + 24)) / 22;
			if (i >= 0 && i < 9) {
				element = i;
				choisi = -1;
				return true;
			}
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
		if (mx >= x0 + 30 && mx < x0 + W - 6) {
			int l = ligne(my);
			if (l >= 0) {
				Sort s = Sort.de(Element.values()[element], l);
				choisi = MagieClient.connait(s) ? s.ordinal() : -1;
				return true;
			}
		}
		return super.mouseClicked(mx, my, b);
	}

	@Override
	public boolean keyPressed(int key, int scan, int mod) {
		if (key >= GLFW.GLFW_KEY_1 && key <= GLFW.GLFW_KEY_8) {
			int l = ligne(dernierY);
			Sort s = l >= 0 ? Sort.de(Element.values()[element], l) : choisi >= 0 ? Sort.de(choisi) : null;
			if (s != null && MagieClient.connait(s))
				MagieReseau.envoyer(MagieReseau.Action.RANGER, key - GLFW.GLFW_KEY_1, s.ordinal());
			return true;
		}
		return super.keyPressed(key, scan, mod);
	}

	private double dernierY;

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		dernierY = my;
		renderBackground(ms);
		int x0 = x0(), y0 = y0();
		Element el = Element.values()[element];
		// le livre
		fill(ms, x0 - 2, y0 - 2, x0 + W + 2, y0 + H + 2, 0xFF2A1A0E);
		fill(ms, x0, y0, x0 + W, y0 + H, 0xF0161018);
		fill(ms, x0, y0, x0 + W, y0 + 2, RoueMagieScreen.couleur(el, 0xFF));
		drawCenteredString(ms, font, "§d§lGrimoire des Arcanes", x0 + W / 2, y0 + 7, 0xFFFFFF);
		String mana = "§b" + (int) MagieClient.etat.mana + "/" + (int) MagieClient.etat.max + " mana §7(+" + String.format("%.1f", MagieClient.etat.regen) + "/s)";
		font.drawStringWithShadow(ms, mana, x0 + W - 6 - font.getStringWidth(mana), y0 + 7, 0xFFFFFF);
		if (!MagieClient.etat.grimoire)
			font.drawStringWithShadow(ms, "§c(grimoire pas sur toi)", x0 + 6, y0 + 7, 0xFFFFFF);
		// onglets
		for (Element e : Element.values()) {
			int y = y0 + 24 + e.ordinal() * 22;
			boolean ouvert = MagieClient.ecole(e);
			fill(ms, x0 + 4, y, x0 + 26, y + 20, e.ordinal() == element ? RoueMagieScreen.couleur(e, 0xFF) : 0xFF302830);
			fill(ms, x0 + 5, y + 1, x0 + 25, y + 19, ouvert ? 0xFF201820 : 0xFF0C0A0C);
			RoueMagieScreen.icone(ms, minecraft, e, x0 + 7, y + 2, 16);
			if (!ouvert)
				fill(ms, x0 + 5, y + 1, x0 + 25, y + 19, 0xA0000000);
		}
		int x = x0 + 32, y = y0 + 24;
		boolean ouvert = MagieClient.ecole(el);
		float red = MagieClient.reduction(el);
		font.drawStringWithShadow(ms, MagieJoueur.couleur(el) + "§l" + el.nom + (ouvert ? "" : " §8(école fermée : lis son grimoire)"), x, y, 0xFFFFFF);
		String aff = "§7Affinité : §a-" + Math.round(red * 100) + "% mana";
		font.drawStringWithShadow(ms, aff, x0 + W - 6 - font.getStringWidth(aff), y, 0xFFFFFF);
		font.drawString(ms, "§8" + el.bonus(), x, y + 11, 0xFFFFFF);
		// les 10 sorts
		int survol = mx >= x0 + 30 && mx < x0 + W - 6 ? ligne(my) : -1;
		for (int i = 0; i < 10; i++) {
			Sort s = Sort.de(el, i);
			int ly = y0 + 46 + i * 13;
			boolean sait = MagieClient.connait(s);
			if (s.ordinal() == choisi)
				fill(ms, x0 + 30, ly - 2, x0 + W - 6, ly + 11, 0x60FFD040);
			else if (i == survol)
				fill(ms, x0 + 30, ly - 2, x0 + W - 6, ly + 11, 0x30FFFFFF);
			String rang = i == 9 ? "§6✦" : i >= 6 ? "§5◆" : i >= 3 ? "§9◆" : "§7◇";
			font.drawStringWithShadow(ms, rang, x, ly, 0xFFFFFF);
			font.drawStringWithShadow(ms, (sait ? MagieJoueur.couleur(el).toString() : "§8") + s.nom, x + 10, ly, 0xFFFFFF);
			int rc = MagieClient.etat.recharges[s.ordinal()];
			String droite = (sait && rc > 0 ? "§7" + (rc + 19) / 20 + "s  " : "") + (sait ? "§b" : "§8") + MagieClient.cout(s) + (s.reactif > 0 ? " §e+" : "");
			font.drawStringWithShadow(ms, droite, x0 + W - 8 - font.getStringWidth(droite), ly, 0xFFFFFF);
		}
		// la description du sort survolé
		Sort d = survol >= 0 ? Sort.de(el, survol) : choisi >= 0 ? Sort.de(choisi) : null;
		int dy = y0 + 46 + 10 * 13 + 2;
		if (d != null) {
			String tete = "§7" + Sort.RANGS[d.rang()] + (d.reactif > 0 ? " · consomme " + d.reactifTexte() : "")
					+ (MagieClient.connait(d) ? "" : " · §8pas encore appris");
			font.drawStringWithShadow(ms, tete, x, dy, 0xFFFFFF);
			dy += 10;
			for (String l : Texte.couper(font, d.description, W - 40)) {
				font.drawString(ms, "§f" + l, x, dy, 0xFFFFFF);
				dy += 9;
			}
		} else
			font.drawString(ms, "§8Clique un sort appris, puis une case de la roue. Ou survole-le et tape 1 à 8.", x, dy, 0xFFFFFF);
		// la roue
		int ry = y0 + H - 26;
		font.drawStringWithShadow(ms, "§7Roue (Z)", x0 + 8, ry + 6, 0xFFFFFF);
		int vise = caseRoue(mx, my);
		for (int i = 0; i < 8; i++) {
			int cx = x0 + 70 + i * 24;
			Sort s = Sort.de(MagieClient.etat.roue[i]);
			int bord = i == vise ? 0xFFFFE9A8 : i == MagieClient.etat.actif ? 0xFFFFD040 : s != null ? RoueMagieScreen.couleur(s.element, 0xFF) : 0xFF404050;
			fill(ms, cx - 1, ry - 1, cx + 21, ry + 21, bord);
			fill(ms, cx, ry, cx + 20, ry + 20, 0xFF0E0A10);
			if (s != null) {
				RoueMagieScreen.icone(ms, minecraft, s.element, cx + 2, ry + 2, 16);
				font.drawStringWithShadow(ms, "" + (s.numero() + 1), cx + 20 - font.getStringWidth("" + (s.numero() + 1)), ry + 12, 0xFFFFFF);
			}
			font.drawString(ms, "§8" + (i + 1), cx + 1, ry - 9, 0xFFFFFF);
			if (i == vise && s != null)
				renderTooltip(ms, new StringTextComponent(s.nom), mx, my);
		}
		super.render(ms, mx, my, pt);
	}
}
