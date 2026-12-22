package net.mcreator.lemopemod.quete.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.screen.Screen;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.ui.client.BoutonDecor;
import net.mcreator.lemopemod.quete.QuetesServeur;
import net.mcreator.lemopemod.quete.QuetesReseau;
import net.mcreator.lemopemod.guilde.Guilde;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Le tableau des quetes de la Grande Guilde : des affiches clouees sur du bois, un filtre par rang (F a SS+),
 * et l'affiche choisie en grand a droite, avec le bouton pour la prendre.
 */
@OnlyIn(Dist.CLIENT)
public class TableauScreen extends Screen {
	private static final int W = 404, H = 214;
	/** Tableau de bois (par rapport au cadre), et taille d'une affiche. */
	private static final int BX = 13, BY = 37, BW = 200, BH = 164, AW = 94, AH = 38, RANGEES = 4;
	/** Grande affiche. */
	private static final int PX = 220, PY = 35, PW = 172, PH = 168;
	private static final Theme ENCRE = Theme.PARCHEMIN;
	private CompoundNBT d;
	private String selection = "";
	/** -1 : tous les rangs. */
	private int filtre = -1;
	private int x, y, defil = 0;

	public TableauScreen(CompoundNBT d) {
		super(new StringTextComponent("Tableau des quêtes"));
		this.d = d;
	}

	public void actualiser(CompoundNBT d) {
		this.d = d;
		init(minecraft, width, height);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	/** Les affiches du rang choisi. */
	private List<CompoundNBT> liste() {
		ListNBT l = d.getList("affiches", 10);
		List<CompoundNBT> r = new ArrayList<>();
		for (int i = 0; i < l.size(); i++)
			if (filtre < 0 || Guilde.indexRang(l.getCompound(i).getString("rang")) == filtre)
				r.add(l.getCompound(i));
		return r;
	}

	private CompoundNBT choisie() {
		List<CompoundNBT> l = liste();
		for (CompoundNBT q : l)
			if (q.getString("id").equals(selection))
				return q;
		if (l.isEmpty())
			return null;
		selection = l.get(0).getString("id");
		return l.get(0);
	}

	private int defilMax() {
		return Math.max(0, (liste().size() + 1) / 2 - RANGEES);
	}

	@Override
	protected void init() {
		x = (width - W) / 2;
		y = (height - H) / 2 + 3;
		defil = Math.max(0, Math.min(defilMax(), defil));
		addButton(new BoutonDecor(BoutonDecor.Genre.ACTION, x + W - 25, y + 9, 15, 15, Decor.Icone.CROIX, "", "", Theme.GUILDE.accent, Theme.GUILDE,
				b -> closeScreen()));
		CompoundNBT q = choisie();
		if (q != null && q.getInt("etat") == QuetesServeur.AFFICHE_LIBRE) {
			final String id = q.getString("id");
			addButton(new BoutonDecor(BoutonDecor.Genre.PRINCIPAL, x + PX + 26, y + PY + PH - 26, PW - 52, 18, Decor.Icone.PLUME, "Prendre l'affiche", "",
					0xFFA8321E, Theme.GUILDE, b -> QuetesReseau.action(id, QuetesReseau.ACCEPTER, -1)));
		}
	}

	// ------------------------------------------------------------ filtre par rang

	private int filtreX(int i) {
		return x + BX - 1 + (i < 0 ? 0 : 29 + i * 21);
	}

	private int filtreW(int i) {
		return i < 0 ? 27 : i == Guilde.RANGS.length - 1 ? 25 : 19;
	}

	private int filtreSous(double mx, double my) {
		if (my >= y + 16 && my < y + 31)
			for (int i = -1; i < Guilde.RANGS.length; i++)
				if (mx >= filtreX(i) && mx < filtreX(i) + filtreW(i))
					return i;
		return -2;
	}

	private void filtres(MatrixStack ms, int mx, int my) {
		int sous = filtreSous(mx, my), rang = Guilde.indexRang(d.getString("rangJoueur"));
		for (int i = -1; i < Guilde.RANGS.length; i++) {
			int c = i < 0 ? Theme.OR : Guilde.COULEURS[i];
			boolean ferme = i > rang + 1, choisi = i == filtre;
			if (ferme)
				c = LemopeUI.mix(c, 0xFF2A3040, 0.65f);
			Decor.plaque(ms, filtreX(i), y + 16, filtreW(i), 15, choisi ? 0xFFFFFFFF : sous == i ? LemopeUI.mix(c, 0xFFFFFFFF, 0.5f) : c,
					LemopeUI.mix(c, 0xFF0B111E, choisi ? 0.15f : 0.55f), LemopeUI.mix(c, 0xFF0B111E, choisi ? 0.5f : 0.82f));
			String s = i < 0 ? "Tout" : Guilde.RANGS[i];
			font.drawStringWithShadow(ms, s, filtreX(i) + (filtreW(i) - font.getStringWidth(s)) / 2f + 0.5f, y + 20,
					ferme && !choisi ? 0xFF8A90A0 : 0xFFFFFFFF);
		}
	}

	// ------------------------------------------------------------ souris

	private int afficheX(int k) {
		return x + BX + 2 + (k % 2) * (AW + 3);
	}

	private int afficheY(int k) {
		return y + BY + 3 + (k / 2) * (AH + 2);
	}

	/** Numero de l'affiche sous la souris, ou -1. */
	private int sous(double mx, double my) {
		int n = liste().size();
		for (int k = 0; k < RANGEES * 2 && k + defil * 2 < n; k++)
			if (mx >= afficheX(k) && mx < afficheX(k) + AW && my >= afficheY(k) && my < afficheY(k) + AH)
				return k + defil * 2;
		return -1;
	}

	@Override
	public boolean mouseClicked(double mx, double my, int button) {
		if (super.mouseClicked(mx, my, button))
			return true;
		int f = filtreSous(mx, my), i = sous(mx, my);
		if (f == -2 && i < 0)
			return false;
		if (f != -2) {
			filtre = f;
			defil = 0;
		} else {
			selection = liste().get(i).getString("id");
		}
		minecraft.getSoundHandler().play(net.minecraft.client.audio.SimpleSound.master(
				f != -2 ? net.minecraft.util.SoundEvents.UI_BUTTON_CLICK : net.minecraft.util.SoundEvents.ITEM_BOOK_PAGE_TURN, 1.0F));
		init(minecraft, width, height);
		return true;
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double delta) {
		defil = Math.max(0, Math.min(defilMax(), defil - (int) Math.signum(delta)));
		return true;
	}

	// ------------------------------------------------------------ dessin

	private static String etatTexte(int e) {
		switch (e) {
			case QuetesServeur.AFFICHE_EN_COURS :
				return "En cours : suis-la dans ton journal (J).";
			case QuetesServeur.AFFICHE_RANG :
				return "Ton rang est trop bas pour cette affiche.";
			case QuetesServeur.AFFICHE_DEMAIN :
				return "Déjà faite. Elle revient demain.";
			case QuetesServeur.AFFICHE_FAITE :
				return "Quête accomplie.";
			case QuetesServeur.AFFICHE_INSCRIPTION :
				return "Inscris-toi chez la maîtresse de guilde.";
			default :
				return "";
		}
	}

	/** Icone d'etat : sablier, cadenas, coche, fanion (null si l'affiche est libre). */
	private static Decor.Icone etatIcone(int e) {
		switch (e) {
			case QuetesServeur.AFFICHE_EN_COURS :
				return Decor.Icone.FANION;
			case QuetesServeur.AFFICHE_DEMAIN :
				return Decor.Icone.SABLIER;
			case QuetesServeur.AFFICHE_FAITE :
				return Decor.Icone.COCHE;
			case QuetesServeur.AFFICHE_RANG :
			case QuetesServeur.AFFICHE_INSCRIPTION :
				return Decor.Icone.CADENAS;
			default :
				return null;
		}
	}

	/** Dessine ce que demande la quete : l'objet a apporter, sinon deux epees (chasse) ou une boussole. */
	private void sujet(MatrixStack ms, CompoundNBT q, int sx, int sy) {
		ListNBT objs = q.getList("objs", 10);
		CompoundNBT o = objs.size() > 0 ? objs.getCompound(0) : new CompoundNBT();
		ItemStack st = o.contains("objet") ? QueteRendu.objet(o.getString("objet"), 1) : ItemStack.EMPTY;
		if (!st.isEmpty())
			itemRenderer.renderItemAndEffectIntoGUI(st, sx, sy);
		else
			Decor.icone(ms, "tuer".equals(o.getString("type")) ? Decor.Icone.EPEES : Decor.Icone.BOUSSOLE, sx + 1, sy + 1, 14, 0xFF6E2418);
	}

	private void affiche(MatrixStack ms, CompoundNBT q, int ax, int ay, boolean choisie, boolean survol) {
		int e = q.getInt("etat");
		boolean libre = e == QuetesServeur.AFFICHE_LIBRE, cours = e == QuetesServeur.AFFICHE_EN_COURS, terne = !libre && !cours;
		LemopeUI.rect(ms, ax + 2, ay + 3, AW - 2, AH - 2, 0x70000000);
		if (choisie)
			LemopeUI.outline(ms, ax - 1, ay - 1, AW + 2, AH + 2, Theme.OR_CLAIR);
		Decor.parchemin(ms, ax, ay, AW, AH, terne ? 0xFFB4ACA2 : choisie || survol ? 0xFFFFFFFF : 0xFFE9E2D8);
		sujet(ms, q, ax + 5, ay + 4);
		int c = Guilde.COULEURS[Guilde.indexRang(q.getString("rang"))];
		Decor.sceau(ms, font, q.getString("rang"), ax + 13, ay + 28, 18, terne ? LemopeUI.mix(c, 0xFF555555, 0.55f) : c);
		List<String> l = LemopeUI.wrap(font, q.getString("titre"), AW - 32);
		int n = Math.min(3, l.size()), ty = ay + 2 + (AH - n * 10) / 2;
		for (int i = 0; i < n; i++)
			font.drawString(ms, LemopeUI.couper(font, l.get(i), AW - 28), ax + 25, ty + i * 10, terne ? 0xFF32281A : ENCRE.text);
		Decor.clou(ms, ax + AW / 2, ay + 2);
		Decor.Icone ic = etatIcone(e);
		if (ic != null)
			Decor.iconeOmbre(ms, ic, ax + AW - 13, ay + AH - 13, 10, cours ? 0xFFFFC94A : e == QuetesServeur.AFFICHE_FAITE ? 0xFF8CE070 : 0xFFE0DCD0);
	}

	private void grandeAffiche(MatrixStack ms, CompoundNBT q, int mx, int my) {
		int px = x + PX, py = y + PY, dx = px + 11, dw = PW - 22, dy = py + 11;
		LemopeUI.rect(ms, px + 3, py + 4, PW, PH, 0x70000000);
		Decor.parchemin(ms, px, py, PW, PH, 0xFFFFFFFF);
		Decor.clou(ms, px + 6, py + 6);
		Decor.clou(ms, px + PW - 6, py + 6);
		int rang = Guilde.indexRang(q.getString("rang"));
		Decor.sceau(ms, font, q.getString("rang"), px + PW - 21, py + 21, 28, Guilde.COULEURS[rang]);
		List<String> titre = LemopeUI.wrap(font, q.getString("titre"), dw - 28);
		for (int i = 0; i < titre.size() && i < 2; i++)
			font.drawString(ms, titre.get(i), dx, dy + (titre.size() == 1 ? 5 : 0) + i * 10, ENCRE.accent);
		dy += 23;
		LemopeUI.rect(ms, dx, dy, dw, 1, 0x907A5A2E);
		dy += 5;
		// place prise par le bas de l'affiche : objectifs, recompenses, bouton
		int hObj = QueteRendu.hauteurObjectifs(q);
		boolean entete = hObj < 40;
		int bas = py + PH - 26, hBas = (entete ? 11 : 0) + hObj + 23;
		List<String> resume = LemopeUI.wrap(font, q.getString("resume"), dw);
		int place = bas - hBas - dy, pas = resume.size() * 10 > place ? 9 : 10, n = Math.min(resume.size(), Math.max(1, place / pas));
		for (int i = 0; i < n; i++) {
			String s = resume.get(i);
			font.drawString(ms, i == n - 1 && n < resume.size() ? LemopeUI.couper(font, s + " ...", dw) : s, dx, dy, ENCRE.text);
			dy += pas;
		}
		dy = Math.min(dy + 4, bas - hBas + 1);
		if (entete) {
			font.drawString(ms, "Objectifs", dx, dy, ENCRE.muted);
			dy += 11;
		}
		dy += QueteRendu.objectifs(ms, font, itemRenderer, q, dx, dy, dw, ENCRE, false, mx, my);
		// recompenses : des cases, puis les points de guilde et l'experience
		ListNBT l = q.getList("recomp", 10);
		int rx = dx, ry = Math.min(dy + 2, bas - 20);
		for (int i = 0; i < l.size() && i < 4; i++) {
			ItemStack st = QueteRendu.objet(l.getCompound(i).getString("id"), l.getCompound(i).getInt("n"));
			if (st.isEmpty())
				continue;
			LemopeUI.slot(ms, rx, ry, Theme.GUILDE, false);
			itemRenderer.renderItemAndEffectIntoGUI(st, rx + 1, ry + 1);
			itemRenderer.renderItemOverlayIntoGUI(font, st, rx + 1, ry + 1, st.getCount() > 1 ? String.valueOf(st.getCount()) : null);
			if (mx >= rx && my >= ry && mx < rx + 18 && my < ry + 18)
				QueteRendu.survol = st;
			rx += 20;
		}
		rx += 4;
		if (q.getInt("pg") > 0) {
			Decor.icone(ms, Decor.Icone.ETOILE, rx, ry + 3, 11, 0xFFB07818);
			String s = "+" + q.getInt("pg");
			font.drawString(ms, s, rx + 13, ry + 5, ENCRE.text);
			if (mx >= rx && my >= ry && mx < rx + 13 + font.getStringWidth(s) && my < ry + 18)
				survolTexte = "Points de guilde";
			rx += 20 + font.getStringWidth(s);
		}
		if (q.getInt("xp") > 0)
			font.drawString(ms, "+" + q.getInt("xp") + " XP", rx, ry + 5, 0xFF2F6A1E);
		// etat
		int e = q.getInt("etat");
		String et = etatTexte(e);
		if (!et.isEmpty()) {
			List<String> lignes = LemopeUI.wrap(font, et, dw - 18);
			int ey = py + PH - 18 - lignes.size() * 5;
			Decor.icone(ms, etatIcone(e), dx, py + PH - 24, 12, ENCRE.accent);
			for (int i = 0; i < lignes.size(); i++)
				font.drawString(ms, lignes.get(i), dx + 17, ey + i * 10, ENCRE.accent);
		}
	}

	private String survolTexte;

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		QueteRendu.survol = ItemStack.EMPTY;
		survolTexte = null;
		Theme t = Theme.GUILDE;
		Decor.cadre(ms, x, y, W, H, t);
		filtres(ms, mx, my);
		// ---- ton rang et ta progression
		int rang = Guilde.indexRang(d.getString("rangJoueur")), pts = d.getInt("points"), seuil = d.getInt("seuil"), base = d.getInt("seuilActuel");
		Decor.sceau(ms, font, Guilde.RANGS[rang], x + PX + 10, y + 22, 22, Guilde.COULEURS[rang]);
		font.drawStringWithShadow(ms, seuil > 0 ? "Ton rang : " + pts + " / " + seuil + " pts" : "Ton rang : " + pts + " pts", x + PX + 25, y + 13, Theme.OR_CLAIR);
		LemopeUI.bar(ms, x + PX + 26, y + 25, 116, 4, seuil > 0 ? (pts - base) / (double) Math.max(1, seuil - base) : 1, Theme.OR_CLAIR, Theme.OR,
				Theme.OR_SOMBRE, t.slotBg);
		// ---- le tableau
		Decor.bois(ms, x + BX, y + BY, BW, BH);
		List<CompoundNBT> l = liste();
		CompoundNBT q = choisie();
		int dessus = sous(mx, my);
		for (int k = 0; k < RANGEES * 2 && k + defil * 2 < l.size(); k++) {
			CompoundNBT a = l.get(k + defil * 2);
			affiche(ms, a, afficheX(k), afficheY(k), a == q, dessus == k + defil * 2);
		}
		if (l.isEmpty())
			LemopeUI.textCentered(ms, font, "Aucune affiche de ce rang", x + BX + BW / 2, y + BY + BH / 2 - 4, 0xFFE8D8B8);
		int max = defilMax();
		if (max > 0) {
			int h = BH - 6, c = Math.max(14, h * RANGEES / (RANGEES + max));
			LemopeUI.rect(ms, x + BX + BW - 4, y + BY + 3, 3, h, 0xA0000000);
			LemopeUI.rect(ms, x + BX + BW - 4, y + BY + 3 + (h - c) * defil / max, 3, c, Theme.OR);
		}
		// ---- l'affiche choisie
		if (q != null)
			grandeAffiche(ms, q, mx, my);
		super.render(ms, mx, my, pt);
		Decor.titre(ms, font, x + W / 2, y, "Tableau des quêtes", t);
		if (!QueteRendu.survol.isEmpty())
			renderTooltip(ms, QueteRendu.survol, mx, my);
		else if (survolTexte != null)
			renderTooltip(ms, new StringTextComponent(survolTexte), mx, my);
	}
}
