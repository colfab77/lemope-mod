package net.mcreator.lemopemod.village.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.BoiteRelais;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.guilde.Territoires;

import com.mojang.blaze3d.matrix.MatrixStack;

/** La fenetre d'une borne de relais : la liste des arrets, leur distance et le prix de la course. */
@OnlyIn(Dist.CLIENT)
public class RelaisScreen extends Screen {
	private static final int W = 300, H = 196, LIGNE = 20, HAUT = 56, VISIBLES = 6;
	private static final Theme T = Theme.GUILDE;
	private CompoundNBT d;
	private int x, y, haut;

	private RelaisScreen(CompoundNBT d) {
		super(new StringTextComponent("Relais de poste"));
		this.d = d;
	}

	/** Depuis la vue du dessus. */
	public static void ouvrir() {
		CompoundNBT t = new CompoundNBT();
		t.putString("op", "ouvrir");
		VillageReseau.demander(VillageReseau.RELAIS, t);
	}

	public static void recevoir(CompoundNBT t) {
		Minecraft mc = Minecraft.getInstance();
		if (t.isEmpty()) {
			if (mc.currentScreen instanceof RelaisScreen)
				mc.displayGuiScreen(null);
		} else if (mc.currentScreen instanceof RelaisScreen) {
			((RelaisScreen) mc.currentScreen).d = t;
			mc.currentScreen.init(mc, mc.currentScreen.width, mc.currentScreen.height);
		} else if (t.getBoolean("ouvre"))
			mc.displayGuiScreen(new RelaisScreen(t));
	}

	/** Pour l'essai visuel : partir vers cet arret. */
	public void partir(int i) {
		CompoundNBT a = arrets().getCompound(i), t = new CompoundNBT();
		t.putString("op", "partir");
		t.putLong("de", d.getLong("de"));
		t.putLong("vers", a.getLong("pos"));
		t.putString("dim", a.getString("dim"));
		VillageReseau.demander(VillageReseau.RELAIS, t);
	}

	private ListNBT arrets() {
		return d.getList("arrets", 10);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		x = (width - W) / 2;
		y = (height - H - 20) / 2;
		ListNBT l = arrets();
		haut = Math.max(0, Math.min(haut, l.size() - VISIBLES));
		for (int k = 0; k < VISIBLES && haut + k < l.size(); k++) {
			int i = haut + k;
			CompoundNBT a = l.getCompound(i);
			boolean ici = a.getBoolean("ici");
			LemopeButton b = new LemopeButton(x + W - 74, y + HAUT + k * LIGNE + 2, 60, 15, ici ? "Ici" : "Partir", ici ? LemopeButton.Style.SECONDAIRE : LemopeButton.Style.PRINCIPAL, T, z -> partir(i));
			b.active = !ici && d.getBoolean("pres") && (a.getInt("prix") <= d.getInt("bourse") || minecraft.player.isCreative());
			addButton(b);
		}
		addButton(new LemopeButton(x + W / 2 - 60, y + H + 3, 120, 16, "Fermer", LemopeButton.Style.SECONDAIRE, T, b -> closeScreen()));
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double sens) {
		haut -= (int) Math.signum(sens);
		init(minecraft, width, height);
		return true;
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		Decor.cadre(ms, x, y, W, H, T);
		Decor.titre(ms, font, x + W / 2, y, "Relais de poste", T);
		int x0 = x + 14, large = (W - 28) * 4 / 3;
		LemopeUI.small(ms, font, LemopeUI.couper(font, d.getString("etat"), large), x0, y + 16, Theme.OR_CLAIR);
		if (d.getInt("max") > 0)
			LemopeUI.small(ms, font, "Bornes : " + d.getInt("bornes") + " sur " + d.getInt("max") + "   Boîtes : " + d.getInt("boites") + "   Objets portés : " + d.getInt("livres"), x0, y + 25, T.muted);
		String message = d.getString("message");
		boolean pres = d.getBoolean("pres");
		LemopeUI.small(ms, font, !message.isEmpty() ? message : pres ? "Ta bourse : " + Territoires.montant(d.getInt("bourse")) : "Pour partir, clique sur une borne de relais.", x0, y + 34,
				!message.isEmpty() ? 0xFFE08060 : T.muted);
		ListNBT l = arrets();
		LemopeUI.small(ms, font, "Arrêt", x0, y + HAUT - 9, T.muted);
		LemopeUI.small(ms, font, "Prix", x + W - 134, y + HAUT - 9, T.muted);
		if (l.isEmpty())
			LemopeUI.small(ms, font, "Aucun arrêt ouvert pour l'instant.", x0, y + HAUT + 6, T.text);
		for (int k = 0; k < VISIBLES && haut + k < l.size(); k++) {
			CompoundNBT a = l.getCompound(haut + k);
			int yy = y + HAUT + k * LIGNE;
			if ((k & 1) == 0)
				LemopeUI.rect(ms, x + 10, yy, W - 20, LIGNE, 0x18FFFFFF);
			font.drawString(ms, LemopeUI.couper(font, a.getString("nom"), W - 160), x0, yy + 2, T.text);
			LemopeUI.small(ms, font, a.getBoolean("ici") ? "Tu es ici" : a.getBoolean("ailleurs") ? "Dans un autre monde" : "À " + a.getInt("loin") + " blocs", x0, yy + 12, T.muted);
			if (!a.getBoolean("ici"))
				LemopeUI.small(ms, font, Territoires.montant(a.getInt("prix")), x + W - 134, yy + 7, T.text);
		}
		if (l.size() > VISIBLES)
			LemopeUI.small(ms, font, "Molette : voir les " + l.size() + " arrêts", x0, y + H - 16, T.muted);
		super.render(ms, mx, my, pt);
	}

	/** La fenetre d'une boite du relais. */
	public static class Boite extends LemopeScreen<BoiteRelais.Menu> {
		public Boite(BoiteRelais.Menu menu, PlayerInventory inv, ITextComponent titre) {
			super(menu, inv, titre, Theme.GUILDE, "Boîte du relais", 176, 202);
		}

		@Override
		protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
			LemopeUI.smallCentered(ms, font, "À garder ici (clique avec l'objet en main)", 88, 21, theme.muted);
			LemopeUI.smallCentered(ms, font, "Le reste part à l'entrepôt", 88, 54, theme.muted);
		}
	}
}
