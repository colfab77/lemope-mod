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
public class GuicoffreinvocationsquelettiqueGuiWindow extends LemopeScreen<GuicoffreinvocationsquelettiqueGui.GuiContainerMod> {
	public GuicoffreinvocationsquelettiqueGuiWindow(GuicoffreinvocationsquelettiqueGui.GuiContainerMod container, PlayerInventory inventory,
			ITextComponent text) {
		super(container, inventory, text, Theme.NECROMANCIE, "Ossuaire d'invocation", 182, 189);
	}

	@Override
	protected void addWidgets() {
		button(0, container.playerInvX + 119, container.playerInvY - 13, 42, 11, "Trier", LemopeButton.Style.SECONDAIRE);
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		// cotes d'os de part et d'autre de la grille
		for (int i = 0; i < 5; i++) {
			LemopeUI.rect(ms, 16, 22 + i * 11, 14, 2, 0xFF7F6A00);
			LemopeUI.rect(ms, 152, 22 + i * 11, 14, 2, 0xFF7F6A00);
		}
		LemopeUI.rect(ms, 22, 20, 2, 52, 0xFFCCAA00);
		LemopeUI.rect(ms, 158, 20, 2, 52, 0xFFCCAA00);
	}
}
