package net.mcreator.lemopemod.gui;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.client.LemopeButton;

import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class GuibatonnecromancienGuiWindow extends LemopeScreen<GuibatonnecromancienGui.GuiContainerMod> {
	private static final String[] PLACE = {"haut", "droite", "bas", "gauche"};

	public GuibatonnecromancienGuiWindow(GuibatonnecromancienGui.GuiContainerMod container, PlayerInventory inventory, ITextComponent text) {
		super(container, inventory, text, Theme.NECROMANCIE, "Grimoire du Bâton", 182, 189);
		for (int i = 0; i < 4; i++)
			hint(GuibatonnecromancienGui.CASE_ROUE[i], "Roue des sorts : emplacement " + (i + 1) + " (" + PLACE[i] + ")");
		hint(GuibatonnecromancienGui.CASE_SORT_MAJ, "Sort rapide : maj + clic droit");
		net.mcreator.lemopemod.sort.RoueSorts.envoyer(net.mcreator.lemopemod.sort.RoueSorts.DEMANDE);
	}

	@Override
	protected void addWidgets() {
		button(GuibatonnecromancienGui.BOUTON_LIER, 116, 70, 60, "Lier", LemopeButton.Style.PRINCIPAL);
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		// cercle rituel de la roue, qui tourne lentement
		int cx = 72, cy = 48, r = 24;
		long t = container.world.getGameTime();
		for (int i = 0; i < 64; i++) {
			double a = i * Math.PI * 2 / 64 + t / 60.0;
			int px = cx + (int) Math.round(Math.cos(a) * r), py = cy + (int) Math.round(Math.sin(a) * r);
			LemopeUI.rect(ms, px, py, 1, 1, i % 8 == 0 ? Theme.NECROMANCIE.accent : 0xFF7F0000);
		}
		// lien vers le sort rapide
		LemopeUI.rect(ms, 110, 48, 34, 1, 0xFF490000);
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		LemopeUI.smallCentered(ms, font, "roue des sorts (R)", 72, 4, theme.muted);
		LemopeUI.smallCentered(ms, font, "sort rapide", 154, 30, theme.muted);
		LemopeUI.smallCentered(ms, font, "maj + clic", 154, 60, theme.text);
		int actif = net.mcreator.lemopemod.sort.client.RoueSortsClient.actif;
		LemopeUI.smallCentered(ms, font, "✦", 72, 45, theme.accent);
		int[] roue = net.mcreator.lemopemod.sort.client.RoueSortsClient.roue;
		String a = net.mcreator.lemopemod.sort.RoueSorts.nom(roue[Math.floorMod(actif, roue.length)]);
		LemopeUI.smallCentered(ms, font, "actif : " + a, 72, 88, theme.accent);
	}
}
