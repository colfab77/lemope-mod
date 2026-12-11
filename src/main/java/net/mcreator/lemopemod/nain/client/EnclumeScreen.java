package net.mcreator.lemopemod.nain.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.Util;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.LemopeUiNetwork;
import net.mcreator.lemopemod.nain.Runes;
import net.mcreator.lemopemod.nain.EnclumeMenu;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Fenetre de l'enclume runique, avec le mini-jeu du marteau : un curseur va et vient sur la barre,
 * on frappe (bouton ou barre d'espace) quand il passe dans la zone doree. Trois coups par rune.
 */
@OnlyIn(Dist.CLIENT)
public class EnclumeScreen extends LemopeScreen<EnclumeMenu> {
	private static final int BX = 14, BY = 66, BW = 148, BH = 10;
	private static final float PARFAIT = 0.05F, BON = 0.14F;
	private final Random hasard = new Random();
	private final long debut = Util.milliTime();
	private float cible = 0.5F;
	private final int[] resultats = {-1, -1, -1};
	private long dernierCoup = 0;
	private LemopeButton frappe;

	public EnclumeScreen(EnclumeMenu menu, PlayerInventory inv, ITextComponent title) {
		super(menu, inv, title, Theme.FORGE, "Enclume runique", 176, 206);
		hint(EnclumeMenu.OBJET, "Arme, outil ou armure");
		hint(EnclumeMenu.RUNE, "Rune à graver");
		hint(EnclumeMenu.RENFORT, "2 lingots de ferrocendre (2 runes) ou de mithril (3 runes)");
		highlight(EnclumeMenu.OBJET, EnclumeMenu.RUNE);
		cible = 0.2F + hasard.nextFloat() * 0.6F;
	}

	@Override
	protected void addWidgets() {
		LemopeButton r = button(EnclumeMenu.B_RETIRER, 8, 96, 50, "Retirer", LemopeButton.Style.DANGER);
		r.tooltip = "Retire la dernière rune (elle revient, son niveau est perdu)";
		frappe = new LemopeButton(guiLeft + 62, guiTop + 94, 52, 20, "Frapper", LemopeButton.Style.PRINCIPAL, theme, b -> frapper());
		frappe.tooltip = "Frappe quand le curseur est dans la zone dorée (ou barre d'espace)";
		addButton(frappe);
		LemopeButton f = button(EnclumeMenu.B_RENFORCER, 118, 96, 50, "Renforcer", LemopeButton.Style.OR);
		f.tooltip = "Renforce l'objet avec 2 lingots : plus d'emplacements de runes";
	}

	private int coups() {
		return container.data.get(0);
	}

	private String refus() {
		return Runes.refus(container.stackIn(EnclumeMenu.OBJET), container.stackIn(EnclumeMenu.RUNE));
	}

	private float curseur() {
		long periode = Math.max(500, 1300 - 280 * coups());
		double t = ((Util.milliTime() - debut) % (2 * periode)) / (double) periode;
		return (float) (t <= 1 ? t : 2 - t);
	}

	private void frapper() {
		long maintenant = Util.milliTime();
		if (refus() != null || maintenant - dernierCoup < 250)
			return;
		dernierCoup = maintenant;
		float d = Math.abs(curseur() - cible);
		int q = d <= PARFAIT ? 2 : d <= BON ? 1 : 0;
		int c = coups();
		if (c >= 0 && c < 3)
			resultats[c] = q;
		LemopeUiNetwork.sendButton(container.windowId, EnclumeMenu.B_FRAPPE + q);
		cible = 0.15F + hasard.nextFloat() * 0.7F;
	}

	@Override
	public boolean keyPressed(int key, int scan, int mods) {
		if (key == 32) {
			frapper();
			return true;
		}
		return super.keyPressed(key, scan, mods);
	}

	@Override
	public void tick() {
		super.tick();
		if (frappe != null)
			frappe.active = refus() == null;
		if (coups() == 0 && Util.milliTime() - dernierCoup > 400)
			resultats[0] = resultats[1] = resultats[2] = -1;
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		// fleches entre les cases
		LemopeUI.rect(ms, 48, 37, 26, 2, theme.frameDark);
		LemopeUI.rect(ms, 102, 37, 26, 2, theme.frameDark);
		// barre du marteau
		LemopeUI.rect(ms, BX - 1, BY - 1, BW + 2, BH + 2, 0xFF000000);
		LemopeUI.rect(ms, BX, BY, BW, BH, 0xFF231C18);
		boolean pret = refus() == null;
		if (pret) {
			int bon0 = BX + Math.round((cible - BON) * BW), bon1 = BX + Math.round((cible + BON) * BW);
			LemopeUI.rect(ms, Math.max(BX, bon0), BY, Math.min(BX + BW, bon1) - Math.max(BX, bon0), BH, 0xFF7A4A1C);
			int p0 = BX + Math.round((cible - PARFAIT) * BW), p1 = BX + Math.round((cible + PARFAIT) * BW);
			LemopeUI.rect(ms, Math.max(BX, p0), BY, Math.min(BX + BW, p1) - Math.max(BX, p0), BH, Theme.OR_CLAIR);
			int cx = BX + Math.round(curseur() * (BW - 2));
			LemopeUI.rect(ms, cx - 1, BY - 3, 4, BH + 6, 0xFF000000);
			LemopeUI.rect(ms, cx, BY - 2, 2, BH + 4, 0xFFFFFFFF);
		}
		// les trois coups
		for (int i = 0; i < 3; i++) {
			int r = i < coups() || resultats[i] >= 0 ? resultats[i] : -1;
			int c = r == 2 ? Theme.OR_CLAIR : r == 1 ? 0xFFC0813F : r == 0 ? 0xFF6A6A6A : 0xFF2A2224;
			LemopeUI.rect(ms, 74 + i * 10, 80, 8, 8, 0xFF000000);
			LemopeUI.rect(ms, 75 + i * 10, 81, 6, 6, c);
		}
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		LemopeUI.smallCentered(ms, font, "Objet", 34, 20, theme.muted);
		LemopeUI.smallCentered(ms, font, "Rune", 88, 20, theme.muted);
		LemopeUI.smallCentered(ms, font, "Renfort", 142, 20, theme.muted);
		ItemStack objet = container.stackIn(EnclumeMenu.OBJET);
		String r = refus();
		List<String> lignes = new ArrayList<>();
		int couleur = theme.text;
		if (r != null) {
			lignes = LemopeUI.wrap(font, r, 210);
			couleur = 0xFFFFC870;
		} else {
			lignes.add("Frappe 3 fois au bon moment !");
		}
		for (int i = 0; i < lignes.size() && i < 2; i++)
			LemopeUI.smallCentered(ms, font, lignes.get(i), 88, 50 + i * 7, couleur);
		if (Runes.categorie(objet) != null) {
			int m = Runes.metal(objet);
			LemopeUI.small(ms, font, Runes.gravures(objet).size() + "/" + m + " runes", 8, 82, theme.accent);
		}
		int d = container.data.get(2);
		if (coups() > 0 && d >= 0)
			LemopeUI.small(ms, font, d == 2 ? "Parfait !" : d == 1 ? "Bien" : "Raté", 110, 82, d == 2 ? Theme.OR_CLAIR : d == 1 ? 0xFFC0813F : 0xFF9A9A9A);
	}

	@Override
	protected void drawOverlay(MatrixStack ms, int mouseX, int mouseY) {
		if (isOver(mouseX, mouseY, BX, BY - 3, BW, BH + 6)) {
			List<ITextComponent> l = new ArrayList<>();
			l.add(new StringTextComponent("§6Le marteau du forgeron"));
			l.add(new StringTextComponent("§7Frappe quand le curseur blanc passe dans la zone dorée."));
			l.add(new StringTextComponent("§73 coups par rune. Chaque coup va plus vite."));
			l.add(new StringTextComponent("§e3 coups parfaits : rune niveau III."));
			l.add(new StringTextComponent("§e3 points ou plus : niveau II. Sinon : niveau I."));
			l.add(new StringTextComponent("§8Parfait = 2 points, bien = 1, raté = 0."));
			net.minecraftforge.fml.client.gui.GuiUtils.drawHoveringText(ms, l, mouseX, mouseY, width, height, 240, font);
		}
	}
}
