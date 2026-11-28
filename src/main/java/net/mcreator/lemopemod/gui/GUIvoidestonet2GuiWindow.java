package net.mcreator.lemopemod.gui;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;

import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class GUIvoidestonet2GuiWindow extends LemopeScreen<GUIvoidestonet2Gui.GuiContainerMod> {
	public GUIvoidestonet2GuiWindow(GUIvoidestonet2Gui.GuiContainerMod container, PlayerInventory inventory, ITextComponent text) {
		super(container, inventory, text, Theme.VIDE, "Pierre du Vide · T2", 182, 189);
		hint(0, "Tout objet posé ici disparaît aussitôt");
		highlight(0);
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		GUIvoidestoneGuiWindow.drawVoid(ms, 91, 42, container.world.getGameTime());
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		LemopeUI.smallCentered(ms, font, "le vide avale tout ce que tu poses ici", 91, 14, theme.muted);
		LemopeUI.smallCentered(ms, font, "sans retour possible", 91, 62, Theme.DANGER);
	}
}
