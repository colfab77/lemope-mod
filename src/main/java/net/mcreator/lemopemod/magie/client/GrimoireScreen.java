package net.mcreator.lemopemod.magie.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.Util;
import net.minecraft.client.gui.screen.Screen;

import net.mcreator.lemopemod.ui.client.Livre;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.magie.Sort;
import net.mcreator.lemopemod.magie.MagieReseau;
import net.mcreator.lemopemod.magie.MagieJoueur;
import net.mcreator.lemopemod.magie.Element;

import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Le Grimoire des Arcanes, un livre ouvert. À gauche du livre, les onglets : l'accueil puis un par élément ;
 * à droite, les cases de la roue. Page de gauche : les sorts de l'élément. Page de droite : le sort choisi.
 * Ranger un sort : le glisser sur une case, ou le cliquer puis cliquer la case, ou le survoler et taper 1 à 9 (0 pour la 10e).
 * Clic droit sur une case : la vider.
 * Rien n'est écrit en dur : les éléments viennent de Element.values(), les sorts de Sort.de(element). Onglets et liste défilent
 * quand ils ne tiennent plus.
 */
@OnlyIn(Dist.CLIENT)
public class GrimoireScreen extends Screen {
	private static final Livre L = Livre.GRIMOIRE;
	private static final int ACCUEIL = -2;
	/** Place prise avec les onglets et la roue : le tout se réduit si l'écran est plus petit. */
	private static final int TOUT_L = Livre.W + 46, TOUT_H = Livre.H + 12;
	private static final int ONGLETS = 10, H_ONGLET = 20, LIGNES = 10, LIGNE = 13, LISTE = 57;
	private static final int G = Livre.GAUCHE + Livre.PAGE_W / 2, D = Livre.DROITE + Livre.PAGE_W / 2;
	private static final int ROUGE = 0xFFFF9A86, BLEU = 0xFF8FC8FF, VERT = 0xFF9BE08A;

	private int element;
	private int choisi = -1;
	private int premiereLigne, premierOnglet;
	private float k = 1F;
	private int vw, vh;
	private double dernierX, dernierY;
	/** Le sort tenu par la souris (-1 : aucun) et si la souris a bougé depuis le clic. */
	private int tenu = -1;
	private boolean glisse;
	private double departX, departY;
	private long tourneDepuis;
	private boolean versDroite;

	public GrimoireScreen(int element) {
		super(new StringTextComponent("Grimoire des Arcanes"));
		this.element = element;
	}

	/** Ouvre le livre sur un sort déjà choisi. */
	public GrimoireScreen(int element, int choisi) {
		this(element);
		this.choisi = choisi;
	}

	@Override
	protected void init() {
		mesurer();
		if (element == -1) {
			Sort a = MagieClient.actif();
			element = a != null ? a.element.ordinal() : ACCUEIL;
		}
		montrerOnglet();
	}

	private void mesurer() {
		k = Math.min(1F, Math.min(height / (float) TOUT_H, width / (float) TOUT_L));
		vw = (int) (width / k);
		vh = (int) (height / k);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private int x0() {
		return (vw - Livre.W) / 2;
	}

	private int y0() {
		return (vh - Livre.H) / 2;
	}

	// ------------------------------------------------------------------ navigation

	private Element el() {
		return element >= 0 ? Element.values()[element] : null;
	}

	private List<Sort> sorts() {
		return Sort.de(el());
	}

	/** Rang de l'onglet : 0 = accueil, puis les éléments. */
	private int onglet() {
		return element < 0 ? 0 : element + 1;
	}

	private void allerOnglet(int o) {
		int n = Element.values().length + 1;
		o = Math.floorMod(o, n);
		if (o == onglet())
			return;
		versDroite = o > onglet();
		element = o == 0 ? ACCUEIL : o - 1;
		choisi = -1;
		premiereLigne = 0;
		tourneDepuis = Util.milliTime();
		Livre.sonPage();
		montrerOnglet();
	}

	private void montrerOnglet() {
		int max = Math.max(0, Element.values().length + 1 - ONGLETS);
		premierOnglet = MathHelper.clamp(premierOnglet, onglet() - ONGLETS + 1, onglet());
		premierOnglet = MathHelper.clamp(premierOnglet, 0, max);
	}

	private void defiler(int d) {
		if (element >= 0)
			premiereLigne = MathHelper.clamp(premiereLigne + d, 0, Math.max(0, sorts().size() - LIGNES));
	}

	// ------------------------------------------------------------------ ce qu'il y a sous la souris (coordonnées du livre)

	private int ongletSous(double mx, double my) {
		double x = mx - x0(), y = my - y0() - 10;
		if (x < -22 || x >= 5 || y < 0)
			return -1;
		int i = (int) y / H_ONGLET;
		return i < ONGLETS && premierOnglet + i <= Element.values().length ? premierOnglet + i : -1;
	}

	private int caseSous(double mx, double my) {
		double x = mx - x0() - Livre.W, y = my - y0() - 10;
		if (x < -1 || x > 24 || y < 0)
			return -1;
		int i = (int) y / H_ONGLET;
		return i < MagieJoueur.ROUE ? i : -1;
	}

	private Sort sortSous(double mx, double my) {
		double x = mx - x0() - Livre.GAUCHE, y = my - y0() - LISTE;
		if (element < 0 || x < -2 || x > Livre.PAGE_W + 2 || y < 0)
			return null;
		int l = (int) y / LIGNE;
		return l < LIGNES && premiereLigne + l < sorts().size() ? sorts().get(premiereLigne + l) : null;
	}

	/** Sur l'accueil : taille et place des blasons autour du cercle. */
	private static int tailleBlason() {
		return Math.min(28, (int) (Math.PI * 2 * 55 / Element.values().length * 0.86));
	}

	private static double angle(int i) {
		return i * Math.PI * 2 / Element.values().length;
	}

	private int blasonX(int i) {
		return x0() + G + (int) Math.round(Math.sin(angle(i)) * 55);
	}

	private int blasonY(int i) {
		return y0() + 122 - (int) Math.round(Math.cos(angle(i)) * 55);
	}

	private int blasonSous(double mx, double my) {
		int r = tailleBlason() / 2;
		if (element < 0)
			for (int i = 0; i < Element.values().length; i++)
				if ((mx - blasonX(i)) * (mx - blasonX(i)) + (my - blasonY(i)) * (my - blasonY(i)) <= r * r)
					return i;
		return -1;
	}

	// ------------------------------------------------------------------ souris et clavier

	@Override
	public boolean mouseClicked(double mx, double my, int b) {
		mx /= k;
		my /= k;
		tenu = -1;
		glisse = false;
		departX = mx;
		departY = my;
		int o = ongletSous(mx, my);
		if (o >= 0) {
			allerOnglet(o);
			return true;
		}
		int bl = blasonSous(mx, my);
		if (bl >= 0) {
			allerOnglet(bl + 1);
			return true;
		}
		int c = caseSous(mx, my);
		if (c >= 0) {
			if (b == 1)
				MagieReseau.envoyer(MagieReseau.Action.RANGER, c, -1);
			else if (MagieClient.connait(Sort.de(choisi))) {
				MagieReseau.envoyer(MagieReseau.Action.RANGER, c, choisi);
				choisi = -1;
			} else {
				MagieReseau.envoyer(MagieReseau.Action.CHOISIR, c, 0);
				tenu = MagieClient.etat.roue[c];
			}
			return true;
		}
		Sort s = sortSous(mx, my);
		if (s != null) {
			choisi = s.ordinal();
			if (MagieClient.connait(s))
				tenu = choisi;
			return true;
		}
		return super.mouseClicked(mx, my, b);
	}

	@Override
	public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
		if (tenu < 0)
			return super.mouseDragged(mx, my, b, dx, dy);
		if (Math.abs(mx / k - departX) + Math.abs(my / k - departY) > 4)
			glisse = true;
		return true;
	}

	@Override
	public boolean mouseReleased(double mx, double my, int b) {
		int s = tenu;
		boolean g = glisse;
		tenu = -1;
		glisse = false;
		int c = caseSous(mx / k, my / k);
		if (s >= 0 && g && c >= 0) {
			MagieReseau.envoyer(MagieReseau.Action.RANGER, c, s);
			choisi = -1;
			return true;
		}
		return super.mouseReleased(mx, my, b);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double d) {
		int sens = d < 0 ? 1 : -1;
		if (sortSous(mx / k, my / k) != null && sorts().size() > LIGNES)
			defiler(sens);
		else
			allerOnglet(onglet() + sens);
		return true;
	}

	@Override
	public boolean keyPressed(int key, int scan, int mod) {
		if (key >= GLFW.GLFW_KEY_0 && key <= GLFW.GLFW_KEY_9) {
			int c = key == GLFW.GLFW_KEY_0 ? 9 : key - GLFW.GLFW_KEY_1;
			Sort s = sortSous(dernierX, dernierY);
			if (s == null)
				s = Sort.de(choisi);
			if (c < MagieJoueur.ROUE && MagieClient.connait(s))
				MagieReseau.envoyer(MagieReseau.Action.RANGER, c, s.ordinal());
			return true;
		}
		if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_PAGE_UP || key == GLFW.GLFW_KEY_PAGE_DOWN) {
			allerOnglet(onglet() + (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_PAGE_DOWN ? 1 : -1));
			return true;
		}
		if (key == GLFW.GLFW_KEY_HOME) {
			allerOnglet(0);
			return true;
		}
		if ((key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_DOWN) && element >= 0 && !sorts().isEmpty()) {
			// de sort en sort dans la liste
			int i = sorts().indexOf(Sort.de(choisi));
			i = i < 0 ? 0 : MathHelper.clamp(i + (key == GLFW.GLFW_KEY_DOWN ? 1 : -1), 0, sorts().size() - 1);
			choisi = sorts().get(i).ordinal();
			if (i < premiereLigne || i >= premiereLigne + LIGNES)
				defiler(i < premiereLigne ? i - premiereLigne : i - premiereLigne - LIGNES + 1);
			return true;
		}
		return super.keyPressed(key, scan, mod);
	}

	// ------------------------------------------------------------------ dessin

	/** La couleur d'un élément, éclaircie pour se lire sur la page de nuit. */
	private static int clair(Element e) {
		return 0xFF000000 | LemopeUI.mix(0xFF000000 | e.couleur, 0xFFFFFFFF, e == Element.OBSCUR || e == Element.TERRE ? 0.5F : 0.3F);
	}

	private static int voile(int couleur, int alpha) {
		return (couleur & 0xFFFFFF) | alpha << 24;
	}

	/** Un paragraphe centré, réduit s'il est trop haut ; rend le bas du texte. */
	private int paragraphe(MatrixStack ms, String t, int cx, int y, int hauteur, int couleur) {
		float e = 1F;
		List<String> l = Texte.couper(font, t, Livre.PAGE_W - 4);
		while (l.size() * 10 * e > hauteur && e > 0.65F) {
			e -= 0.1F;
			l = Texte.couper(font, t, (int) ((Livre.PAGE_W - 4) / e));
		}
		float ly = y;
		for (String s : l) {
			Livre.texte(ms, font, s, cx - font.getStringWidth(s) * e / 2F, ly, e, couleur);
			ly += 10 * e;
		}
		return (int) Math.ceil(ly);
	}

	@Override
	public void render(MatrixStack ms, int sx, int sy, float pt) {
		renderBackground(ms);
		mesurer();
		ms.push();
		ms.scale(k, k, 1F);
		int mx = (int) (sx / k), my = (int) (sy / k);
		dernierX = mx;
		dernierY = my;
		int x0 = x0(), y0 = y0();
		int ongletVise = ongletSous(mx, my), caseVisee = caseSous(mx, my), blasonVise = blasonSous(mx, my);

		for (int i = 0; i < ONGLETS && premierOnglet + i <= Element.values().length; i++) {
			int o = premierOnglet + i, sorti = o == onglet() ? 23 : 21, y = y0 + 10 + i * H_ONGLET;
			Element e = o == 0 ? null : Element.values()[o - 1];
			boolean ouvert = e == null || MagieClient.ecole(e);
			int c = e == null ? (o == onglet() || o == ongletVise ? 0xFFD8AE50 : 0xFF8A6C2C) : 0xFF000000 | LemopeUI.mix(0xFF000000, 0xFF000000 | e.couleur, !ouvert ? 0.3F : o == onglet() || o == ongletVise ? 1F : 0.65F);
			L.onglet(ms, x0, y, true, sorti, 20, c);
			if (e == null)
				L.petite(ms, Livre.MAISON, x0 - sorti + 3, y + 4, 12, 0xFFFFF4D0);
			else
				IconesMagie.blason(ms, e, x0 - sorti + 2, y + 3, 13, ouvert ? 0xFFFFFFFF : 0xFF808080);
		}
		if (premierOnglet > 0)
			LemopeUI.textCentered(ms, font, "▲", x0 - 9, y0, L.filet | 0xFF000000);
		if (premierOnglet + ONGLETS <= Element.values().length)
			LemopeUI.textCentered(ms, font, "▼", x0 - 9, y0 + 11 + ONGLETS * H_ONGLET, L.filet | 0xFF000000);

		L.fond(ms, x0, y0);
		if (element < 0)
			accueil(ms, x0, y0, blasonVise);
		else {
			Sort vise = sortSous(mx, my);
			pageElement(ms, x0, y0, vise);
			Sort s = vise != null ? vise : Sort.de(choisi);
			if (s != null)
				pageSort(ms, x0, y0, s);
			else
				pageAffinite(ms, x0, y0);
		}
		mana(ms, x0, y0);
		roue(ms, x0, y0, caseVisee);

		float t = (Util.milliTime() - tourneDepuis) / 260F;
		if (t < 1F)
			L.pageQuiTourne(ms, x0, y0, versDroite, versDroite ? t : 1F - t);
		if (glisse && tenu >= 0) {
			ms.push();
			ms.translate(0, 0, 420);
			IconesMagie.sort(ms, Sort.de(tenu), mx - 10, my - 10, 20, 0xE8FFFFFF);
			ms.pop();
		} else if (ongletVise >= 0)
			renderTooltip(ms, new StringTextComponent(ongletVise == 0 ? "Accueil du grimoire" : Element.values()[ongletVise - 1].nom), mx, my);
		else if (caseVisee >= 0) {
			Sort rs = Sort.de(MagieClient.etat.roue[caseVisee]);
			renderTooltip(ms, new StringTextComponent(rs == null ? "Case vide : glisse un sort ici" : rs.nom), mx, my);
		} else if (blasonVise >= 0)
			renderTooltip(ms, new StringTextComponent(Element.values()[blasonVise].nom + " : " + connus(Element.values()[blasonVise]) + " / "
					+ Sort.de(Element.values()[blasonVise]).size() + " sorts"), mx, my);
		ms.pop();
		super.render(ms, sx, sy, pt);
	}

	private static int connus(Element e) {
		int n = 0;
		for (Sort s : Sort.de(e))
			if (MagieClient.connait(s))
				n++;
		return n;
	}

	private void accueil(MatrixStack ms, int x0, int y0, int vise) {
		int cx = x0 + G, cy = y0 + 122;
		Livre.centre(ms, font, "Grimoire des Arcanes", cx, y0 + 26, 1.3F, Livre.PAGE_W, L.titre);
		L.fleuron(ms, cx, y0 + 40, 90, 0xFF000000 | L.filet);
		Element v = vise >= 0 ? Element.values()[vise] : null;
		L.cercle(ms, cx, cy, 41, Livre.tour(6), voile(v != null ? clair(v) : L.titre, 0xB0));
		int t = tailleBlason();
		int total = 0, sais = 0, ecoles = 0;
		for (Element e : Element.values()) {
			int i = e.ordinal();
			int a = i == vise ? t + 4 : t;
			boolean ouvert = MagieClient.ecole(e);
			IconesMagie.blason(ms, e, blasonX(i) - a / 2, blasonY(i) - a / 2, a, ouvert || i == vise ? 0xFFFFFFFF : 0xFF6A6A78);
			total += Sort.de(e).size();
			sais += connus(e);
			ecoles += ouvert ? 1 : 0;
		}
		if (v != null) {
			Livre.centre(ms, font, v.nom, cx, cy - 9, 1.1F, 58, clair(v));
			Livre.centre(ms, font, connus(v) + " / " + Sort.de(v).size(), cx, cy + 3, 1F, 50, L.encre);
		} else {
			Livre.centre(ms, font, sais + " / " + total, cx, cy - 9, 1.1F, 58, L.titre);
			Livre.centre(ms, font, "sorts", cx, cy + 3, 1F, 50, L.pale);
		}

		int d = x0 + D, g = x0 + Livre.DROITE, y = y0 + 26;
		Livre.centre(ms, font, "Ta magie", d, y, 1.3F, Livre.PAGE_W, L.titre);
		L.fleuron(ms, d, y + 14, 90, 0xFF000000 | L.filet);
		y += 32;
		Element coeur = MagieClient.etat.coeur >= 0 && MagieClient.etat.coeur < Element.values().length ? Element.values()[MagieClient.etat.coeur] : null;
		ligne(ms, g, y, "Écoles ouvertes", ecoles + " / " + Element.values().length, L.encre);
		ligne(ms, g, y + 12, "Élément de cœur", coeur == null ? "aucun" : coeur.nom, coeur == null ? L.pale : clair(coeur));
		ligne(ms, g, y + 24, "Mana", (int) MagieClient.etat.max + "  (+" + String.format("%.1f", MagieClient.etat.regen) + "/s)", BLEU);
		y += 42;
		for (int r = 0; r < Sort.RANGS.length; r++) {
			int n = 0, sait = 0;
			for (Sort s : Sort.TOUS)
				if (s.rang() == r) {
					n++;
					sait += MagieClient.connait(s) ? 1 : 0;
				}
			L.gemme(ms, r, g, y - 1, 9);
			font.drawString(ms, Sort.RANGS[r], g + 13, y, L.encre);
			String c = sait + " / " + n;
			font.drawString(ms, c, g + Livre.PAGE_W - font.getStringWidth(c), y, L.pale);
			y += 11;
		}
		paragraphe(ms, "Ouvre un élément, puis glisse un sort sur une case de ta roue, à droite du livre.", d, y + 6, 32, L.pale);
	}

	private void ligne(MatrixStack ms, int x, int y, String nom, String valeur, int couleur) {
		font.drawString(ms, nom, x, y, L.pale);
		font.drawString(ms, valeur, x + Livre.PAGE_W - font.getStringWidth(valeur), y, couleur);
		LemopeUI.rect(ms, x, y + 9, Livre.PAGE_W, 1, voile(L.filet, 0x30));
	}

	private void pageElement(MatrixStack ms, int x0, int y0, Sort vise) {
		Element el = el();
		int g = x0 + Livre.GAUCHE, coul = clair(el);
		boolean ouvert = MagieClient.ecole(el);
		IconesMagie.blason(ms, el, g - 1, y0 + 23, 29, ouvert ? 0xFFFFFFFF : 0xFF808088);
		Livre.texte(ms, font, el.nom, g + 34, y0 + 27, 1.4F, coul);
		int red = Math.round(MagieClient.reduction(el) * 100);
		String affinite = !ouvert ? "École fermée" : red > 0 ? "Affinité : -" + red + " % de mana" : "École ouverte";
		font.drawString(ms, affinite, g + 34, y0 + 41, ouvert ? L.pale : ROUGE);
		LemopeUI.rect(ms, g, y0 + 54, Livre.PAGE_W, 1, voile(L.filet, 0x70));
		List<Sort> t = sorts();
		boolean defile = t.size() > LIGNES;
		int large = Livre.PAGE_W - (defile ? 6 : 0);
		for (int i = 0; i < LIGNES && premiereLigne + i < t.size(); i++) {
			Sort s = t.get(premiereLigne + i);
			int y = y0 + LISTE + i * LIGNE;
			boolean sait = MagieClient.connait(s);
			if (s.ordinal() == choisi) {
				LemopeUI.rect(ms, g - 2, y, large + 4, LIGNE, voile(el.couleur, 0x58));
				LemopeUI.rect(ms, g - 2, y, 1, LIGNE, coul);
			} else if (s == vise)
				LemopeUI.rect(ms, g - 2, y, large + 4, LIGNE, 0x26FFFFFF);
			IconesMagie.sort(ms, s, g, y, 12, sait ? 0xFFFFFFFF : 0xFF50505C);
			String cout = sait ? "" + MagieClient.cout(s) : "";
			int droite = g + large;
			L.gemme(ms, s.rang(), droite - 9, y + 2, 9);
			font.drawString(ms, cout, droite - 12 - font.getStringWidth(cout), y + 3, BLEU);
			int place = large - 16 - 14 - 19;
			float e = Math.min(1F, place / (float) font.getStringWidth(s.nom));
			Livre.texte(ms, font, s.nom, g + 16, y + 3 + (1 - e) * 4, e, sait ? s.ordinal() == choisi || s == vise ? 0xFFFFFFFF : L.encre : 0xFF726C8C);
		}
		if (defile) {
			int h = LIGNES * LIGNE, b = Math.max(10, h * LIGNES / t.size());
			LemopeUI.rect(ms, g + Livre.PAGE_W - 2, y0 + LISTE, 2, h, 0x30FFFFFF);
			LemopeUI.rect(ms, g + Livre.PAGE_W - 2, y0 + LISTE + (h - b) * premiereLigne / (t.size() - LIGNES), 2, b, 0xFF000000 | L.filet);
		}
		Livre.centre(ms, font, connus(el) + "/" + t.size(), x0 + G, y0 + 193, 0.8F, 26, L.pale);
	}

	private void pageAffinite(MatrixStack ms, int x0, int y0) {
		Element el = el();
		int d = x0 + D;
		L.cercle(ms, d, y0 + 66, 42, Livre.tour(6), voile(clair(el), 0xC0));
		IconesMagie.blason(ms, el, d - 21, y0 + 45, 42, 0xFFFFFFFF);
		int y = y0 + 113;
		L.fleuron(ms, d, y, 80, 0xFF000000 | L.filet);
		y = paragraphe(ms, el.bonus(), d, y + 13, 42, L.encre) + 4;
		if (!MagieClient.ecole(el))
			paragraphe(ms, "Lis le Grimoire " + MagieJoueur.de(el) + " pour ouvrir cette école.", d, y, 24, ROUGE);
		else
			paragraphe(ms, "Clique un sort pour le lire, ou glisse-le sur ta roue.", d, y, 24, L.pale);
	}

	private void pageSort(MatrixStack ms, int x0, int y0, Sort s) {
		Element el = s.element;
		int d = x0 + D, g = x0 + Livre.DROITE;
		boolean sait = MagieClient.connait(s);
		L.cercle(ms, d, y0 + 54, 34, Livre.tour(s.rang() == 3 ? 20 : 8), voile(clair(el), sait ? 0xD0 : 0x60));
		L.medaillon(ms, d, y0 + 54, 50);
		IconesMagie.sort(ms, s, d - 14, y0 + 40, 28, sait ? 0xFFFFFFFF : 0xFF6A6A74);
		Livre.centre(ms, font, s.nom, d, y0 + 90, 1.3F, Livre.PAGE_W, clair(el));
		String rang = Sort.RANGS[s.rang()];
		int l = font.getStringWidth(rang);
		L.gemme(ms, s.rang(), d - l / 2 - 7, y0 + 103, 9);
		font.drawString(ms, rang, d - l / 2 + 5, y0 + 104, L.pale);
		LemopeUI.rect(ms, g, y0 + 116, Livre.PAGE_W, 1, voile(L.filet, 0x60));
		String mana = MagieClient.cout(s) + " mana";
		font.drawString(ms, mana, g + 2, y0 + 120, BLEU);
		float p = minecraft.player == null ? 1F : el.puissance(minecraft.player);
		int pc = Math.round(p * 100) - 100;
		String force = p <= 0 ? "Impossible ici" : pc == 0 ? "Force normale" : (pc > 0 ? "+" : "") + pc + " % ici";
		font.drawString(ms, force, g + Livre.PAGE_W - 2 - font.getStringWidth(force), y0 + 120, p <= 0 || pc < 0 ? ROUGE : pc > 0 ? VERT : L.pale);
		LemopeUI.rect(ms, g, y0 + 130, Livre.PAGE_W, 1, voile(L.filet, 0x60));
		int y = paragraphe(ms, s.description, d, y0 + 135, sait ? 52 : 30, L.encre);
		if (!sait)
			paragraphe(ms, comment(s), d, y + 3, y0 + 190 - y - 3, ROUGE);
	}

	/** La réserve de mana, en bas de la page de droite. */
	private void mana(MatrixStack ms, int x0, int y0) {
		int g = x0 + Livre.DROITE + 6, w = Livre.PAGE_W - 12, y = y0 + 194;
		float m = MagieClient.etat.max > 0 ? MathHelper.clamp(MagieClient.etat.mana / MagieClient.etat.max, 0, 1) : 0;
		LemopeUI.rect(ms, g - 1, y - 1, w + 2, 9, 0xFF000000 | L.filet);
		LemopeUI.rect(ms, g, y, w, 7, 0xFF0C0A1E);
		LemopeUI.gradient(ms, g, y, (int) (w * m), 7, 0xFF7CC4FF, 0xFF2A5CC8);
		String t = MagieClient.etat.grimoire ? (int) MagieClient.etat.mana + " / " + (int) MagieClient.etat.max : "Garde ton grimoire sur toi";
		Livre.centre(ms, font, t, x0 + D, y + 0.5F, 0.8F, w, 0xFFFFFFFF);
	}

	private void roue(MatrixStack ms, int x0, int y0, int vise) {
		for (int i = 0; i < MagieJoueur.ROUE; i++) {
			int x = x0 + Livre.W + 4, y = y0 + 10 + i * H_ONGLET;
			boolean actif = i == MagieClient.etat.actif;
			Sort s = Sort.de(MagieClient.etat.roue[i]);
			if (i == vise || actif)
				LemopeUI.rect(ms, x - 1, y - 1, 21, 21, i == vise ? 0xFFFFF0B0 : 0xFFE0A830);
			L.caseMetal(ms, x, y, 19, 0xFFFFFFFF);
			if (s != null)
				IconesMagie.sort(ms, s, x + 2, y + 2, 15, 0xFFFFFFFF);
			ms.push();
			ms.translate(x + 2, y + 2, 0);
			ms.scale(0.7F, 0.7F, 1F);
			font.drawStringWithShadow(ms, "" + (i + 1) % 10, 0, 0, actif ? 0xFFFFD860 : 0xFFD0D0D8);
			ms.pop();
		}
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
