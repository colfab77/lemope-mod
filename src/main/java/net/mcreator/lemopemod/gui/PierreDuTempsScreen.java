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
public class PierreDuTempsScreen extends LemopeScreen<PierreDuTempsGui.Menu> {
	public PierreDuTempsScreen(PierreDuTempsGui.Menu menu, PlayerInventory inv, ITextComponent title) {
		super(menu, inv, title, Theme.VIDE, "Pierre du temps", 196, 150);
	}

	@Override
	protected void addWidgets() {
		for (int i = 0; i < PierreDuTempsGui.MOMENTS.length; i++) {
			int col = i % 2, row = i / 2;
			button(i, 10 + col * 90, 48 + row * 20, 86, PierreDuTempsGui.MOMENTS[i], LemopeButton.Style.SECONDAIRE);
		}
		button(PierreDuTempsGui.BTN_MOINS_H, 10, 130, 40, "-1 h", LemopeButton.Style.SECONDAIRE);
		button(PierreDuTempsGui.BTN_MOINS_10, 54, 130, 40, "-10 min", LemopeButton.Style.SECONDAIRE);
		button(PierreDuTempsGui.BTN_PLUS_10, 102, 130, 40, "+10 min", LemopeButton.Style.SECONDAIRE);
		button(PierreDuTempsGui.BTN_PLUS_H, 146, 130, 40, "+1 h", LemopeButton.Style.PRINCIPAL);
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		long t = container.world.getDayTime();
		LemopeUI.textCentered(ms, font, PierreDuTempsGui.heure(t), xSize / 2, 14, theme.accent);
		LemopeUI.smallCentered(ms, font, "Jour " + (t / 24000 + 1) + " · choisis le moment voulu", xSize / 2, 28, theme.muted);
	}
}
