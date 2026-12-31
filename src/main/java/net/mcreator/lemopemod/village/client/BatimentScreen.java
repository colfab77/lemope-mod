package net.mcreator.lemopemod.village.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Modele;
import net.mcreator.lemopemod.village.Metier;
import net.mcreator.lemopemod.village.Chantier;
import net.mcreator.lemopemod.village.Batiment;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.guilde.Territoires;

import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.Collections;

/** Les reglages d'un batiment, ouverts sur place : sa pancarte, ou accroupi et mains vides sur un de ses blocs. */
@OnlyIn(Dist.CLIENT)
public class BatimentScreen extends Screen {
	private static final int W = 300, H = 186, LIGNE = 13, GENS = 5, HAUT_GENS = 54, HAUT_NIVEAU = 134;
	private static final Theme T = Theme.GUILDE;
	private CompoundNBT d;
	private Chantier c;
	private int x, y, tics;
	private String message = "";
	private long finMessage;

	private BatimentScreen(CompoundNBT t) {
		super(new StringTextComponent("Bâtiment"));
		lire(t);
	}

	public static void recevoir(CompoundNBT t) {
		Minecraft mc = Minecraft.getInstance();
		if (Chantier.lire(t.getCompound("chantier"), Collections.emptyList()) == null)
			return;
		if (mc.currentScreen instanceof BatimentScreen) {
			BatimentScreen s = (BatimentScreen) mc.currentScreen;
			boolean change = !s.d.equals(t);
			s.lire(t);
			if (change)
				s.init(mc, s.width, s.height);
		} else if (t.getBoolean("ouvre"))
			mc.displayGuiScreen(new BatimentScreen(t));
	}

	/** Les reponses de la cite (« il manque... », « trop loin... ») s'affichent dans la fenetre. */
	public static void message(CompoundNBT t) {
		Screen s = Minecraft.getInstance().currentScreen;
		if (s instanceof BatimentScreen && t.contains("message"))
			((BatimentScreen) s).dire(t.getString("message"));
	}

	private void lire(CompoundNBT t) {
		d = t;
		c = Chantier.lire(t.getCompound("chantier"), Collections.emptyList());
		dire(t.getString("message"));
	}

	private void dire(String m) {
		if (m.isEmpty())
			return;
		message = m;
		finMessage = System.currentTimeMillis() + 5000;
	}

	private void demander(String op, int n) {
		CompoundNBT t = new CompoundNBT();
		t.putString("op", op);
		t.putInt("id", c.id);
		t.putInt("n", n);
		VillageReseau.demander(VillageReseau.BATIMENT, t);
	}

	/** Une demande qui existe deja dans la vue du dessus, puis on relit le batiment. */
	private void agir(String quoi) {
		CompoundNBT t = new CompoundNBT();
		t.putInt("id", c.id);
		VillageReseau.demander(quoi, t);
		demander("lire", 0);
	}

	@Override
	public void tick() {
		if (++tics % 20 == 0)
			demander("lire", 0);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private boolean travail() {
		return Metier.de(c.bat) != null;
	}

	private boolean embauche() {
		return travail() && c.bat != Batiment.GUILDE;
	}

	private boolean plusGrand() {
		return c.fini && c.niveau < c.bat.niveaux();
	}

	@Override
	protected void init() {
		buttons.clear();
		children.clear();
		x = (width - W) / 2;
		y = (height - H - 24) / 2;
		ListNBT g = d.getList("gens", 10);
		if (embauche() && c.sert()) {
			for (int i = 0; i < Math.min(GENS, g.size()); i++) {
				int id = g.getCompound(i).getInt("id");
				addButton(new LemopeButton(x + W - 64, y + HAUT_GENS + 11 + i * LIGNE, 52, 12, "Libérer", LemopeButton.Style.SECONDAIRE, T, b -> demander("liberer", id)));
			}
			if (g.size() < Math.min(GENS, d.getInt("places"))) {
				LemopeButton e = new LemopeButton(x + W - 104, y + HAUT_GENS + 11 + g.size() * LIGNE, 92, 12, d.getBoolean("libre") ? "Embaucher" : "Personne de libre", LemopeButton.Style.OR, T, b -> demander("embaucher", 0));
				e.active = d.getBoolean("libre");
				addButton(e);
			}
		}
		if (plusGrand()) {
			LemopeButton a = new LemopeButton(x + W - 84, y + HAUT_NIVEAU + 12, 72, 14, "Améliorer", LemopeButton.Style.OR, T, b -> agir(VillageReseau.AMELIORER));
			a.active = d.getInt("niveau") > c.niveau;
			addButton(a);
		} else if (!c.fini)
			addButton(new LemopeButton(x + W - 84, y + HAUT_NIVEAU + 12, 72, 14, "Déposer", LemopeButton.Style.OR, T, b -> agir(VillageReseau.DEPOSER)));
		String propre = c.sert() ? VueScreen.bouton(c.bat) : null;
		int by = y + H + 5, bx = x;
		if (propre != null) {
			addButton(new LemopeButton(bx, by, 118, 16, propre, LemopeButton.Style.PRINCIPAL, T, b -> VueScreen.ouvrir(c.bat)));
			bx += 121;
		}
		int l = (x + W - bx - 6) / 3;
		LemopeButton r = new LemopeButton(bx, by, l, 16, "Réparer", LemopeButton.Style.SECONDAIRE, T, b -> agir(VillageReseau.REPARER));
		r.active = c.fini;
		addButton(r);
		addButton(new LemopeButton(bx + l + 3, by, l, 16, propre != null ? "D'en haut" : "Vue du dessus", LemopeButton.Style.SECONDAIRE, T, b -> VueScreen.ouvrirSur(BlockPos.fromLong(d.getLong("hotel")), c)));
		addButton(new LemopeButton(bx + 2 * l + 6, by, l, 16, "Fermer", LemopeButton.Style.SECONDAIRE, T, b -> closeScreen()));
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		Decor.cadre(ms, x, y, W, H, T);
		Decor.titre(ms, font, x + W / 2, y, c.titre(), T);
		int x0 = x + 14, large = (W - 28) * 4 / 3;
		int total = Math.max(1, d.contains("total") ? d.getInt("total") : c.total());
		String etat = c.fini ? "Terminé, niveau " + c.niveau : (c.agrandit ? "Travaux vers le niveau " + c.niveau : c.etape == 0 ? "En attente" : "En construction") + " : " + 100 * c.etape / total + " %";
		LemopeUI.small(ms, font, etat, x0, y + 17, c.fini ? 0xFF70D080 : 0xFFFFA050);
		int ty = y + 27;
		for (String s : LemopeUI.wrap(font, c.bat.apport(c.niveauUtile()), large)) {
			LemopeUI.small(ms, font, s, x0, ty, T.muted);
			ty += 8;
		}
		gens(ms, x0);
		niveau(ms, x0, (W - 28 - 78) * 4 / 3);
		if (System.currentTimeMillis() < finMessage)
			LemopeUI.smallCentered(ms, font, LemopeUI.couper(font, message, W * 4 / 3), x + W / 2, y + H + 25, 0xFFFFFFFF);
		super.render(ms, mx, my, pt);
	}

	private void gens(MatrixStack ms, int x0) {
		ListNBT g = d.getList("gens", 10);
		int places = d.getInt("places"), y0 = y + HAUT_GENS;
		if (!c.sert() || !travail() && places == 0)
			return;
		font.drawStringWithShadow(ms, (travail() ? "Au travail : " : "Y habitent : ") + g.size() + " / " + places, x0, y0, Theme.OR_CLAIR);
		for (int i = 0; i < Math.min(GENS, g.size()); i++) {
			CompoundNBT h = g.getCompound(i);
			int yy = y0 + 13 + i * LIGNE;
			boolean suite = i == GENS - 1 && g.size() > GENS;
			font.drawString(ms, h.getString("nom"), x0, yy, T.text);
			LemopeUI.small(ms, font, LemopeUI.couper(font, suite ? h.getString("fait") + "  (et " + (g.size() - GENS) + " de plus)" : h.getString("fait"), 170), x0 + 84, yy + 1, T.muted);
		}
		if (g.isEmpty())
			LemopeUI.small(ms, font, travail() ? "Personne n'y travaille." : "Personne pour l'instant.", x0, y0 + 14, travail() ? 0xFFFFA050 : T.muted);
	}

	/** En bas : le niveau suivant et son prix, ou ce qui manque au chantier. */
	private void niveau(MatrixStack ms, int x0, int large) {
		int y0 = y + HAUT_NIVEAU;
		if (!c.fini) {
			font.drawStringWithShadow(ms, "Reste à fournir", x0, y0, Theme.OR_CLAIR);
			prix(ms, x0, y0 + 13, d.getIntArray("reste"));
			return;
		}
		if (!plusGrand()) {
			LemopeUI.small(ms, font, c.bat == Batiment.PERSO ? "Ta propre construction : elle ne s'améliore pas." : "Ce bâtiment est à son plus haut niveau.", x0, y0 + 4, T.muted);
			return;
		}
		int n = c.niveau + 1;
		boolean peut = d.getInt("niveau") >= n;
		font.drawStringWithShadow(ms, peut ? "Niveau " + n : "Niveau " + n + ", à l'âge « " + Territoires.AGES[n - 1] + " »", x0, y0, peut ? Theme.OR_CLAIR : 0xFFFFA050);
		int ty = y0 + 12;
		for (String s : LemopeUI.wrap(font, c.bat.apport(n), large)) {
			LemopeUI.small(ms, font, s, x0, ty, T.text);
			ty += 8;
		}
		Modele m = Modele.agrandir(c.bat, n);
		if (m == null)
			return;
		StringBuilder s = new StringBuilder(VueScreen.liste(m.restes[0], 0) + "   " + VueScreen.liste(m.restes[0], 2));
		m.speciaux(0).forEach((i, k) -> s.append("   ").append(new ItemStack(i).getDisplayName().getString()).append(" : ").append(k));
		LemopeUI.small(ms, font, LemopeUI.couper(font, s.toString(), (W - 28) * 4 / 3), x0, y + H - 14, T.muted);
	}

	private void prix(MatrixStack ms, int x0, int y0, int[] n) {
		if (n.length != Modele.FAMILLES)
			return;
		LemopeUI.small(ms, font, VueScreen.liste(n, 0), x0, y0, T.text);
		LemopeUI.small(ms, font, VueScreen.liste(n, 2), x0, y0 + 9, T.text);
	}
}
