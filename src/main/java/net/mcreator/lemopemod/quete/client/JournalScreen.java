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
import net.mcreator.lemopemod.quete.QuetesReseau;

import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Le journal de quetes (touche J) : quetes en cours a gauche, details a droite, onglet des quetes terminees. */
@OnlyIn(Dist.CLIENT)
public class JournalScreen extends Screen {
	private static final int W = 330, H = 206, LISTE_W = 112, LIGNE = 15;
	private static boolean ongletFinies = false;
	private static String selection = "";
	private int x, y, defil = 0;
	private boolean confirmerAbandon = false;

	public JournalScreen() {
		super(new StringTextComponent("Journal de quêtes"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private ListNBT liste() {
		return QuetesClient.etat.getList(ongletFinies ? "finies" : "actives", 10);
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

	private Theme theme() {
		CompoundNBT q = choisie();
		return QuetesClient.theme(q == null ? "tortues" : q.getString("faction"));
	}

	/** Appele quand le serveur envoie un nouvel etat. */
	public void actualiser() {
		init(minecraft, width, height);
	}

	@Override
	protected void init() {
		x = (width - W) / 2;
		y = (height - H) / 2;
		Theme t = theme();
		int na = QuetesClient.etat.getList("actives", 10).size(), nf = QuetesClient.etat.getList("finies", 10).size();
		addButton(new LemopeButton(x + 9, y + 16, 62, 14, "En cours (" + na + ")", ongletFinies ? LemopeButton.Style.ONGLET : LemopeButton.Style.ONGLET_ACTIF,
				t, b -> changerOnglet(false)));
		addButton(new LemopeButton(x + 73, y + 16, 50, 14, "Finies (" + nf + ")", ongletFinies ? LemopeButton.Style.ONGLET_ACTIF : LemopeButton.Style.ONGLET,
				t, b -> changerOnglet(true)));
		CompoundNBT q = choisie();
		if (!ongletFinies && q != null) {
			if (confirmerAbandon) {
				addButton(new LemopeButton(x + W - 160, y + H - 26, 86, 16, "Oui, abandonner", LemopeButton.Style.DANGER, t, b -> {
					QuetesReseau.action(selection, QuetesReseau.ABANDONNER, -1);
					confirmerAbandon = false;
				}));
				addButton(new LemopeButton(x + W - 70, y + H - 26, 60, 16, "Non", LemopeButton.Style.SECONDAIRE, t, b -> {
					confirmerAbandon = false;
					init(minecraft, width, height);
				}));
			} else {
				addButton(new LemopeButton(x + W - 80, y + H - 26, 70, 16, "Abandonner", LemopeButton.Style.DANGER, t, b -> {
					confirmerAbandon = true;
					init(minecraft, width, height);
				}));
			}
		}
	}

	private void changerOnglet(boolean finies) {
		ongletFinies = finies;
		selection = "";
		defil = 0;
		confirmerAbandon = false;
		init(minecraft, width, height);
	}

	private int lignesVisibles() {
		return (H - 60) / LIGNE;
	}

	@Override
	public boolean mouseClicked(double mx, double my, int button) {
		if (super.mouseClicked(mx, my, button))
			return true;
		ListNBT l = liste();
		int lx = x + 10, ly = y + 36;
		for (int i = defil; i < l.size() && i < defil + lignesVisibles(); i++) {
			int ry = ly + (i - defil) * LIGNE;
			if (mx >= lx && mx < lx + LISTE_W && my >= ry && my < ry + LIGNE - 1) {
				selection = l.getCompound(i).getString("id");
				if (!ongletFinies)
					QuetesClient.suivie = selection;
				confirmerAbandon = false;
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

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		QueteRendu.survol = ItemStack.EMPTY;
		Theme t = theme();
		LemopeUI.panel(ms, x, y, W, H, t);
		LemopeUI.titlePlate(ms, font, x + W / 2, y - 6, "Journal de quêtes", t);

		// ---- liste
		ListNBT l = liste();
		int lx = x + 10, ly = y + 36;
		LemopeUI.rect(ms, lx - 1, ly - 1, LISTE_W + 2, lignesVisibles() * LIGNE + 2, 0xFF000000);
		LemopeUI.rect(ms, lx, ly, LISTE_W, lignesVisibles() * LIGNE, t.slotBg);
		if (l.size() == 0) {
			List<String> vide = LemopeUI.wrap(font, ongletFinies ? "Aucune quête terminée pour l'instant." : "Aucune quête en cours.", LISTE_W - 8);
			int vy = ly + 6;
			for (String s : vide) {
				font.drawString(ms, s, lx + 4, vy, t.muted);
				vy += 10;
			}
		}
		for (int i = defil; i < l.size() && i < defil + lignesVisibles(); i++) {
			CompoundNBT q = l.getCompound(i);
			int ry = ly + (i - defil) * LIGNE;
			boolean sel = q.getString("id").equals(selection);
			boolean survole = mx >= lx && mx < lx + LISTE_W && my >= ry && my < ry + LIGNE - 1;
			Theme qt = QuetesClient.theme(q.getString("faction"));
			if (sel)
				LemopeUI.rect(ms, lx, ry, LISTE_W, LIGNE - 1, LemopeUI.mix(t.slotBg, qt.accent, 0.35f));
			else if (survole)
				LemopeUI.rect(ms, lx, ry, LISTE_W, LIGNE - 1, LemopeUI.mix(t.slotBg, 0xFFFFFFFF, 0.08f));
			// pastille de l'univers + etoile si prete
			LemopeUI.rect(ms, lx + 3, ry + 4, 5, 5, qt.accent);
			String titre = q.getString("titre");
			while (font.getStringWidth(titre) > LISTE_W - 22 && titre.length() > 3)
				titre = titre.substring(0, titre.length() - 4) + "...";
			int couleur = t == Theme.TORTUES && !sel ? t.frameDark : (sel ? 0xFFFFFFFF : 0xFFD8D8D8);
			if (ongletFinies)
				couleur = LemopeUI.mix(couleur, 0xFF808080, 0.4f);
			font.drawString(ms, titre, lx + 11, ry + 3, couleur);
			if (q.getBoolean("pret"))
				font.drawStringWithShadow(ms, "!", lx + LISTE_W - 8, ry + 3, Theme.OR_CLAIR);
		}
		if (l.size() > lignesVisibles())
			LemopeUI.small(ms, font, "molette pour défiler", lx, ly + lignesVisibles() * LIGNE + 4, t.muted);

		// ---- details
		CompoundNBT q = choisie();
		int dx = x + LISTE_W + 22, dw = x + W - 12 - dx, dy = y + 18;
		if (q != null) {
			font.drawString(ms, q.getString("titre"), dx, dy, t == Theme.TORTUES ? t.frameDark : Theme.OR_CLAIR);
			dy += 11;
			String nom = QuetesClient.nomPnj(q);
			if (!nom.isEmpty()) {
				LemopeUI.small(ms, font, (ongletFinies ? "Rendue à : " : "À rendre à : ") + nom, dx, dy, t.muted);
				dy += 9;
			}
			LemopeUI.rect(ms, dx, dy, dw, 1, t == Theme.TORTUES ? Theme.OR : t.frame);
			dy += 5;
			if (!q.getString("resume").isEmpty()) {
				for (String s : LemopeUI.wrap(font, q.getString("resume"), dw)) {
					font.drawString(ms, s, dx, dy, t.text);
					dy += 10;
					if (dy > y + 100)
						break;
				}
				dy += 4;
			}
			if (!ongletFinies) {
				LemopeUI.small(ms, font, "OBJECTIFS", dx, dy, t.muted);
				dy += 9;
				dy += QueteRendu.objectifs(ms, font, itemRenderer, q, dx, dy, dw, t, true, mx, my);
				if (q.getBoolean("pret")) {
					QueteRendu.vif(ms, font, "✦ Prête ! Va voir " + (nom.isEmpty() ? "le PNJ" : nom), dx, dy, Theme.OR_CLAIR, 0xFF8A5A00, t);
					dy += 12;
				}
				boolean recomp = q.getList("recomp", 10).size() > 0 || q.getInt("xp") > 0 || q.getDouble("rep") > 0;
				if (recomp && dy < y + H - 54) {
					LemopeUI.small(ms, font, "RÉCOMPENSES", dx, dy + 2, t.muted);
					QueteRendu.recompenses(ms, font, itemRenderer, q, dx, dy + 10, t, mx, my);
				}
			} else {
				QueteRendu.vif(ms, font, "✔ Quête accomplie", dx, dy, Theme.OR_CLAIR, 0xFF8A5A00, t);
			}
		}
		LemopeUI.small(ms, font, "Clic sur une quête : la suivre à la boussole", x + 10, y + H - 14, t.muted);

		super.render(ms, mx, my, pt);
		if (!QueteRendu.survol.isEmpty())
			renderTooltip(ms, QueteRendu.survol, mx, my);
	}
}
