package net.mcreator.lemopemod.elfe.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.elfe.AutelMenu;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Fenetre de l'autel de la Sylve : l'arc au centre, trois encoches reliees par des racines. */
@OnlyIn(Dist.CLIENT)
public class AutelScreen extends LemopeScreen<AutelMenu> {
	private static final int RACINE = 0xFF5A3E22, SEVE = 0xFF8FE36A;

	public AutelScreen(AutelMenu menu, PlayerInventory inv, ITextComponent title) {
		super(menu, inv, title, Theme.HERBIER, "Autel de la Sylve", 176, 180);
		hint(AutelMenu.ARC, "Arc de la Sylve");
		for (int i : AutelMenu.ENCOCHES)
			hint(i, "Glyphe à graver (pose d'abord l'arc)");
		highlight(AutelMenu.ARC);
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		int c = container.aUnArc() ? SEVE : RACINE;
		// racines de l'arc vers les encoches
		LemopeUI.rect(ms, 87, 33, 2, 12, c);
		LemopeUI.rect(ms, 61, 53, 18, 2, c);
		LemopeUI.rect(ms, 97, 53, 18, 2, c);
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		String s = container.aUnArc() ? "Pose ou reprends un glyphe" : "Pose l'arc au centre";
		LemopeUI.smallCentered(ms, font, s, 88, 72, theme.muted);
	}
}
