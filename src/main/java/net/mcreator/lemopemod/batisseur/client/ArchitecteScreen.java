package net.mcreator.lemopemod.batisseur.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItem;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.ui.client.BoutonDecor;
import net.mcreator.lemopemod.batisseur.Batisseur;
import net.mcreator.lemopemod.batisseur.Architecte;

import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Le menu du baton d'architecte : outils, operations sur la selection, palette et plans enregistres. */
@OnlyIn(Dist.CLIENT)
public class ArchitecteScreen extends Screen {
	private static final int L = 336, H = 216, PAS = 64;
	private static final Theme T = Theme.GUILDE;
	private static String dernierNom = "";
	private final BoutonDecor[] outils = new BoutonDecor[Architecte.OUTILS.length], filtres = new BoutonDecor[Architecte.FILTRES.length];
	private BoutonDecor air;
	private TextFieldWidget nom;
	private int gx, gy;

	public ArchitecteScreen() {
		super(new StringTextComponent("Bâton d'architecte"));
	}

	private BoutonDecor bouton(int col, int y, String mot, String aide, Button.IPressable fait) {
		return addButton(new BoutonDecor(BoutonDecor.Genre.ACTION, gx + 8 + col * PAS, gy + y, PAS - 2, 14, null, mot, aide, T.accent, T, fait));
	}

	@Override
	protected void init() {
		gx = (width - L) / 2;
		gy = Math.max(10, (height - H) / 2 + 3);
		for (int i = 0; i < outils.length; i++) {
			int k = i;
			outils[i] = bouton(i % 5, 23 + i / 5 * 15, Architecte.OUTILS[i], Architecte.AIDES[i], b -> Batisseur.demander(Batisseur.OUTIL, k));
		}
		for (int i = 0; i < Architecte.OPERATIONS.length; i++) {
			int k = i;
			bouton(i % 5, 67 + i / 5 * 15, Architecte.OPERATIONS[i], Architecte.AIDES_OPERATIONS[i], b -> {
				Batisseur.demander(Batisseur.OPERATION, k);
				closeScreen();
			});
		}
		bouton(1, 97, "Tourner", "Tourne la copie d'un quart de tour.", b -> Batisseur.demander(Batisseur.TOURNER, 0));
		bouton(2, 97, "Miroir", "Retourne la copie comme dans un miroir.", b -> Batisseur.demander(Batisseur.MIROIR, 0));
		bouton(3, 97, "Annuler", "Annule le dernier travail (touche N).", b -> Batisseur.demander(Batisseur.ANNULER, 0));
		bouton(4, 97, "Refaire", "Refait ce qui vient d'être annulé (accroupi + N).", b -> Batisseur.demander(Batisseur.REFAIRE, 0));
		String[] aides = {"Change tous les blocs.", "Ne pose que là où il n'y a rien.", "Ne change que ce qui est déjà construit.", "Ne change que le bloc cible."};
		for (int i = 0; i < filtres.length; i++) {
			int k = i;
			filtres[i] = bouton(i, 126, Architecte.FILTRES[i], aides[i], b -> Batisseur.demander(Batisseur.FILTRE, k));
		}
		air = bouton(4, 126, "Avec l'air", "La copie vide aussi sa place : pratique dans une colline.", b -> Batisseur.demander(Batisseur.AIR, 0));
		String texte = nom == null ? dernierNom : nom.getText();
		nom = new TextFieldWidget(font, gx + 9, gy + 177, 128, 12, new StringTextComponent("Nom du plan"));
		nom.setMaxStringLength(48);
		nom.setText(texte);
		children.add(nom);
		addButton(new BoutonDecor(BoutonDecor.Genre.ACTION, gx + 8, gy + 192, 64, 14, null, "Enregistrer", "Range la copie dans un fichier .nbt du monde.", T.accent, T,
				b -> plan(Batisseur.SAUVER)));
		addButton(new BoutonDecor(BoutonDecor.Genre.ACTION, gx + 74, gy + 192, 64, 14, null, "Ouvrir", "Reprend un plan enregistré (ou une structure du jeu).", T.accent, T,
				b -> plan(Batisseur.OUVRIR)));
	}

	private void plan(int code) {
		dernierNom = nom.getText();
		if (dernierNom.trim().isEmpty())
			return;
		Batisseur.demander(code, BlockPos.ZERO, Direction.UP, 0, dernierNom);
		closeScreen();
	}

	/** La case de l'inventaire sous la souris, ou -1. */
	private int caseSac(double mx, double my) {
		int c = (int) Math.floor((mx - gx - 164) / 18), l = (int) Math.floor((my - gy - 141) / 17);
		return c < 0 || c > 8 || l < 0 || l > 3 ? -1 : l == 3 ? c : 9 + l * 9 + c;
	}

	private int casePalette(double mx, double my) {
		int c = (int) Math.floor((mx - gx - 8) / 18);
		return my < gy + 155 || my >= gy + 173 || c < 0 || c >= Architecte.PALETTE_MAX ? -1 : c;
	}

	@Override
	public boolean mouseClicked(double mx, double my, int bouton) {
		int c = caseSac(mx, my);
		if (c >= 0 && minecraft.player.inventory.getStackInSlot(c).getItem() instanceof BlockItem) {
			Batisseur.demander(Batisseur.PALETTE_PLUS, c);
			return true;
		}
		c = casePalette(mx, my);
		if (c >= 0) {
			Batisseur.demander(Batisseur.PALETTE_MOINS, c);
			return true;
		}
		nom.mouseClicked(mx, my, bouton);
		return super.mouseClicked(mx, my, bouton);
	}

	@Override
	public boolean keyPressed(int key, int scan, int mods) {
		if (key != 256 && nom.isFocused()) {
			nom.keyPressed(key, scan, mods);
			return true;
		}
		if (key != 256 && minecraft.gameSettings.keyBindInventory.matchesKey(key, scan)) {
			closeScreen();
			return true;
		}
		return super.keyPressed(key, scan, mods);
	}

	@Override
	public boolean charTyped(char c, int mods) {
		return nom.isFocused() ? nom.charTyped(c, mods) : super.charTyped(c, mods);
	}

	@Override
	public void tick() {
		nom.tick();
		if (!(BatisseurClient.tenu().getItem() instanceof Architecte))
			closeScreen();
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		ItemStack s = BatisseurClient.tenu();
		renderBackground(ms);
		Decor.cadre(ms, gx, gy, L, H, T);
		Decor.titre(ms, font, width / 2, gy, "Bâton d'architecte", T);
		for (int i = 0; i < outils.length; i++)
			outils[i].choisie = Architecte.outil(s) == i;
		for (int i = 0; i < filtres.length; i++)
			filtres[i].choisie = Architecte.filtre(s) == i;
		air.choisie = Architecte.air(s);
		Decor.rubrique(ms, font, Decor.Icone.ROUAGE, "Outil du clic droit", gx + 8, gy + 13, L - 16, T.accent);
		Decor.rubrique(ms, font, Decor.Icone.CUBE, "Sur la sélection", gx + 8, gy + 57, L - 16, T.accent);
		Decor.rubrique(ms, font, Decor.Icone.CIBLE, "Où changer les blocs", gx + 8, gy + 116, L - 16, T.accent);
		font.drawStringWithShadow(ms, "Palette", gx + 8, gy + 145, T.accent);
		font.drawStringWithShadow(ms, "Cible", gx + 124, gy + 145, T.accent);
		String aide = null;
		List<BlockState> palette = Architecte.palette(s);
		for (int i = 0; i < Architecte.PALETTE_MAX; i++) {
			LemopeUI.slot(ms, gx + 8 + i * 18, gy + 155, T, false);
			if (i < palette.size()) {
				ItemStack o = new ItemStack(palette.get(i).getBlock());
				itemRenderer.renderItemAndEffectIntoGUI(o, gx + 9 + i * 18, gy + 156);
				if (Architecte.part(s, i) > 1)
					itemRenderer.renderItemOverlayIntoGUI(font, o, gx + 9 + i * 18, gy + 156, String.valueOf(Architecte.part(s, i)));
				if (casePalette(mx, my) == i)
					aide = palette.get(i).getBlock().getTranslatedName().getString() + " (clic : retirer)";
			}
		}
		LemopeUI.slot(ms, gx + 127, gy + 155, T, true);
		BlockState cible = Architecte.cible(s);
		if (cible != null)
			itemRenderer.renderItemAndEffectIntoGUI(new ItemStack(cible.getBlock()), gx + 128, gy + 156);
		if (mx >= gx + 127 && mx < gx + 145 && my >= gy + 155 && my < gy + 173)
			aide = "Bloc à remplacer : Ctrl + clic molette dessus, dans le monde.";
		for (int i = 0; i < 36; i++) {
			int x = gx + 165 + i % 9 * 18, y = gy + 142 + (i < 9 ? 3 : i / 9 - 1) * 17;
			LemopeUI.rect(ms, x, y, 16, 16, T.slotBg);
			ItemStack o = minecraft.player.inventory.getStackInSlot(i);
			if (!(o.getItem() instanceof BlockItem))
				continue;
			itemRenderer.renderItemAndEffectIntoGUI(o, x, y);
			if (caseSac(mx, my) == i)
				aide = o.getDisplayName().getString() + " (clic : ajouter à la palette, reclique pour en mettre plus)";
		}
		super.render(ms, mx, my, pt);
		nom.render(ms, mx, my, pt);
		if (nom.getText().isEmpty() && !nom.isFocused())
			font.drawStringWithShadow(ms, "nom du plan", gx + 13, gy + 179, T.muted);
		for (Widget w : buttons)
			if (w.isHovered() && w instanceof BoutonDecor)
				aide = ((BoutonDecor) w).aide;
		if (aide != null)
			renderTooltip(ms, new StringTextComponent(aide), mx, my);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
