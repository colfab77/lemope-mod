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
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.quete.QuetesServeur;
import net.mcreator.lemopemod.quete.QuetesReseau;
import net.mcreator.lemopemod.guilde.Guilde;

import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Le tableau des quetes de la Grande Guilde : les affiches classees par rang (F a SS+), et le bouton pour en prendre une. */
@OnlyIn(Dist.CLIENT)
public class TableauScreen extends Screen {
	private static final int W = 340, H = 214, LISTE_W = 130, LIGNE = 16;
	private CompoundNBT d;
	private String selection = "";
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

	private ListNBT liste() {
		return d.getList("affiches", 10);
	}

	private CompoundNBT choisie() {
		ListNBT l = liste();
		for (int i = 0; i < l.size(); i++)
			if (l.getCompound(i).getString("id").equals(selection))
				return l.getCompound(i);
		if (l.size() > 0) {
			selection = l.getCompound(0).getString("id");
			return l.getCompound(0);
		}
		return null;
	}

	private int lignesVisibles() {
		return (H - 44) / LIGNE;
	}

	@Override
	protected void init() {
		x = (width - W) / 2;
		y = (height - H) / 2;
		CompoundNBT q = choisie();
		if (q != null && q.getInt("etat") == QuetesServeur.AFFICHE_LIBRE) {
			final String id = q.getString("id");
			addButton(new LemopeButton(x + W - 112, y + H - 26, 100, 16, "Prendre l'affiche", LemopeButton.Style.OR, Theme.GUILDE,
					b -> QuetesReseau.action(id, QuetesReseau.ACCEPTER, -1)));
		}
	}

	@Override
	public boolean mouseClicked(double mx, double my, int button) {
		if (super.mouseClicked(mx, my, button))
			return true;
		ListNBT l = liste();
		int lx = x + 10, ly = y + 20;
		for (int i = defil; i < l.size() && i < defil + lignesVisibles(); i++) {
			int ry = ly + (i - defil) * LIGNE;
			if (mx >= lx && mx < lx + LISTE_W && my >= ry && my < ry + LIGNE - 1) {
				selection = l.getCompound(i).getString("id");
				init(minecraft, width, height);
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double delta) {
		int max = Math.max(0, liste().size() - lignesVisibles());
		defil = Math.max(0, Math.min(max, defil - (int) Math.signum(delta)));
		return true;
	}

	/** Petit sceau de couleur avec la lettre du rang. */
	private void sceau(MatrixStack ms, String rang, int sx, int sy, boolean terne) {
		int c = Guilde.COULEURS[Guilde.indexRang(rang)];
		if (terne)
			c = LemopeUI.mix(c, 0xFF303030, 0.6f);
		int w = Math.max(14, font.getStringWidth(rang) + 6);
		LemopeUI.rect(ms, sx, sy, w, 12, 0xFF000000);
		LemopeUI.rect(ms, sx + 1, sy + 1, w - 2, 10, c);
		font.drawStringWithShadow(ms, rang, sx + (w - font.getStringWidth(rang)) / 2f, sy + 2, 0xFFFFFFFF);
	}

	private static String etatTexte(int e) {
		switch (e) {
			case QuetesServeur.AFFICHE_EN_COURS :
				return "En cours : regarde ton journal (J).";
			case QuetesServeur.AFFICHE_RANG :
				return "Rang trop bas pour cette affiche.";
			case QuetesServeur.AFFICHE_DEMAIN :
				return "Déjà faite : nouvelle affiche demain.";
			case QuetesServeur.AFFICHE_FAITE :
				return "✔ Déjà accomplie.";
			case QuetesServeur.AFFICHE_INSCRIPTION :
				return "Présente-toi d'abord à la maîtresse de guilde.";
			default :
				return "";
		}
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		QueteRendu.survol = ItemStack.EMPTY;
		Theme t = Theme.GUILDE;
		LemopeUI.panel(ms, x, y, W, H, t);
		LemopeUI.titlePlate(ms, font, x + W / 2, y - 6, "Tableau des quêtes", t);
		LemopeUI.textRight(ms, font, "Ton rang : " + d.getString("rangJoueur"), x + W - 12, y + 8, Theme.OR_CLAIR);
		// ---- liste des affiches
		ListNBT l = liste();
		int lx = x + 10, ly = y + 20;
		LemopeUI.rect(ms, lx - 1, ly - 1, LISTE_W + 2, lignesVisibles() * LIGNE + 2, 0xFF000000);
		LemopeUI.rect(ms, lx, ly, LISTE_W, lignesVisibles() * LIGNE, t.slotBg);
		for (int i = defil; i < l.size() && i < defil + lignesVisibles(); i++) {
			CompoundNBT q = l.getCompound(i);
			int ry = ly + (i - defil) * LIGNE;
			boolean sel = q.getString("id").equals(selection);
			boolean survole = mx >= lx && mx < lx + LISTE_W && my >= ry && my < ry + LIGNE - 1;
			int e = q.getInt("etat");
			boolean terne = e != QuetesServeur.AFFICHE_LIBRE && e != QuetesServeur.AFFICHE_EN_COURS;
			if (sel)
				LemopeUI.rect(ms, lx, ry, LISTE_W, LIGNE - 1, LemopeUI.mix(t.slotBg, t.accent, 0.3f));
			else if (survole)
				LemopeUI.rect(ms, lx, ry, LISTE_W, LIGNE - 1, LemopeUI.mix(t.slotBg, 0xFFFFFFFF, 0.08f));
			sceau(ms, q.getString("rang"), lx + 2, ry + 2, terne);
			String titre = q.getString("titre");
			while (font.getStringWidth(titre) > LISTE_W - 30 && titre.length() > 3)
				titre = titre.substring(0, titre.length() - 4) + "...";
			font.drawString(ms, titre, lx + 26, ry + 4, terne ? 0xFF6A7080 : (sel ? 0xFFFFFFFF : 0xFFD8D8D8));
			if (e == QuetesServeur.AFFICHE_EN_COURS)
				font.drawStringWithShadow(ms, "●", lx + LISTE_W - 8, ry + 4, Theme.OR_CLAIR);
		}
		if (l.size() > lignesVisibles())
			LemopeUI.small(ms, font, "molette pour défiler", lx, ly + lignesVisibles() * LIGNE + 4, t.muted);
		// ---- affiche choisie
		CompoundNBT q = choisie();
		int dx = lx + LISTE_W + 12, dw = x + W - 12 - dx, dy = y + 22;
		if (q != null) {
			sceau(ms, q.getString("rang"), dx, dy - 2, false);
			String titre = q.getString("titre");
			font.drawString(ms, titre, dx + 26, dy, Theme.OR_CLAIR);
			dy += 14;
			LemopeUI.rect(ms, dx, dy, dw, 1, Theme.OR);
			dy += 5;
			for (String s : LemopeUI.wrap(font, q.getString("resume"), dw)) {
				font.drawString(ms, s, dx, dy, t.text);
				dy += 10;
				if (dy > y + 96)
					break;
			}
			dy += 3;
			LemopeUI.small(ms, font, "OBJECTIFS", dx, dy, t.muted);
			dy += 9;
			dy += QueteRendu.objectifs(ms, font, itemRenderer, q, dx, dy, dw, t, false, mx, my);
			LemopeUI.small(ms, font, "RÉCOMPENSES", dx, dy + 2, t.muted);
			QueteRendu.recompenses(ms, font, itemRenderer, q, dx, dy + 10, t, mx, my);
			if (q.getInt("pg") > 0) {
				int n = q.getList("recomp", 10).size();
				font.drawStringWithShadow(ms, "+" + q.getInt("pg") + " pts", dx + n * 20 + 2, dy + 15, 0xFF8AD8FF);
			}
			String et = etatTexte(q.getInt("etat"));
			if (!et.isEmpty()) {
				List<String> lignes = LemopeUI.wrap(font, et, dw);
				int ey = y + H - 26;
				for (String s : lignes) {
					font.drawString(ms, s, dx, ey, q.getInt("etat") == QuetesServeur.AFFICHE_EN_COURS ? Theme.OR_CLAIR : t.muted);
					ey += 10;
				}
			}
		}
		super.render(ms, mx, my, pt);
		if (!QueteRendu.survol.isEmpty())
			renderTooltip(ms, QueteRendu.survol, mx, my);
	}
}
