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
	private LemopeButton lier;

	public GuibatonnecromancienGuiWindow(GuibatonnecromancienGui.GuiContainerMod container, PlayerInventory inventory, ITextComponent text) {
		super(container, inventory, text, Theme.NECROMANCIE, "Grimoire du Bâton", 182, 189);
		hint(GuibatonnecromancienGui.CASE_SORT_CLIC, "Livre de sort lancé au clic droit");
		hint(GuibatonnecromancienGui.CASE_SORT_MAJ, "Livre de sort lancé avec maj + clic droit");
		hint(GuibatonnecromancienGui.CASE_BATON, "Bâton du nécromancien");
		highlight(GuibatonnecromancienGui.CASE_BATON);
	}

	@Override
	protected void addWidgets() {
		lier = button(GuibatonnecromancienGui.BOUTON_LIER, 56, 66, 70, "Lier les sorts", LemopeButton.Style.PRINCIPAL);
	}

	@Override
	public void tick() {
		super.tick();
		boolean baton = !container.stackIn(GuibatonnecromancienGui.CASE_BATON).isEmpty();
		lier.active = baton;
		lier.tooltip = baton ? "Le bâton retiendra ces deux sorts" : "Pose d'abord ton bâton au centre";
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		// cercle rituel autour du baton
		int cx = 91, cy = 46, r = 17;
		long t = container.world.getGameTime();
		for (int i = 0; i < 48; i++) {
			double a = i * Math.PI * 2 / 48 + t / 40.0;
			int px = cx + (int) Math.round(Math.cos(a) * r), py = cy + (int) Math.round(Math.sin(a) * r);
			LemopeUI.rect(ms, px, py, 1, 1, i % 6 == 0 ? Theme.NECROMANCIE.accent : 0xFF7F0000);
		}
		// liens des sorts vers le baton
		LemopeUI.rect(ms, 46, 36, 26, 1, 0xFF490000);
		LemopeUI.rect(ms, 110, 36, 27, 1, 0xFF490000);
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		LemopeUI.smallCentered(ms, font, "pose un livre de sort de chaque côté", 91, 12, theme.muted);
		LemopeUI.smallCentered(ms, font, "clic droit", 36, 47, theme.text);
		LemopeUI.smallCentered(ms, font, "maj + clic", 146, 47, theme.text);
		LemopeUI.smallCentered(ms, font, "bâton", 91, 57, theme.accent);
	}
}
