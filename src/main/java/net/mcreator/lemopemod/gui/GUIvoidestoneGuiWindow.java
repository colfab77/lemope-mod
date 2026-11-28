package net.mcreator.lemopemod.gui;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.FontRenderer;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.client.LemopeButton;

import java.util.Random;

import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class GUIvoidestoneGuiWindow extends LemopeScreen<GUIvoidestoneGui.GuiContainerMod> {
	public GUIvoidestoneGuiWindow(GUIvoidestoneGui.GuiContainerMod container, PlayerInventory inventory, ITextComponent text) {
		super(container, inventory, text, Theme.VIDE, "Pierre du Vide", 182, 189);
		hint(0, "Pose ici l'objet à faire disparaître");
		highlight(0);
	}

	@Override
	protected void addWidgets() {
		button(GUIvoidestoneGui.BOUTON_DETRUIRE, 61, 58, 60, "Détruire", LemopeButton.Style.DANGER).tooltip = "Définitif : l'objet est perdu";
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		drawVoid(ms, 91, 38, container.world.getGameTime());
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		LemopeUI.smallCentered(ms, font, "ce que tu détruis ici disparaît pour toujours", 91, 14, theme.muted);
	}

	/** Ciel etoile et halo qui pulse autour de la case (partage avec la pierre T2). */
	static void drawVoid(MatrixStack ms, int cx, int cy, long time) {
		Random r = new Random(7);
		for (int i = 0; i < 46; i++) {
			int sx = 7 + r.nextInt(168), sy = 7 + r.nextInt(72);
			int a = 0x40 + (int) (0x9F * (0.5 + 0.5 * Math.sin((time + i * 13) / 9.0)));
			LemopeUI.rect(ms, sx, sy, 1, 1, (a << 24) | 0xFFFFFF);
		}
		float p = (float) (0.5 + 0.5 * Math.sin(time / 6.0));
		for (int k = 3; k >= 1; k--) {
			int s = 9 + k * 3 + (int) (p * 2);
			LemopeUI.rect(ms, cx - s, cy - s, s * 2, s * 2, ((0x18 + (3 - k) * 0x10) << 24) | (Theme.VIDE.accent & 0xFFFFFF));
		}
	}
}
