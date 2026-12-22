package net.mcreator.lemopemod.gui;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.tortue.ReputationTortue;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;

import com.mojang.blaze3d.matrix.MatrixStack;

import static net.mcreator.lemopemod.gui.GuiaffichagerecompencetortueGui.*;

@OnlyIn(Dist.CLIENT)
public class GuiaffichagerecompencetortueGuiWindow extends LemopeScreen<GuiaffichagerecompencetortueGui.GuiContainerMod> {
	public GuiaffichagerecompencetortueGuiWindow(GuiaffichagerecompencetortueGui.GuiContainerMod container, PlayerInventory inventory,
			ITextComponent text) {
		super(container, inventory, text, Theme.TORTUES, "Récompenses de la tribu", 248, 172);
		for (int rang = 0; rang < 6; rang++)
			hint(11 - rang, "Récompense du rang " + ReputationTortue.RANGS[rang]);
	}

	private int rangJoueur() {
		return ReputationTortue.rang(Lemopemodv2ModVariables.pv(playerInventory.player).nv_tortue);
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		int r = rangJoueur();
		for (int rang = 0; rang < 6; rang++) {
			int x = carteX(rang), y = carteY(rang);
			boolean atteint = rang <= r;
			boolean max = rang == r && r == ReputationTortue.SEUILS.length - 1;
			int bord = max ? Theme.OR : rang == r ? 0xFF2E6B58 : atteint ? Theme.OR : 0xFF9B8A5E;
			LemopeUI.rect(ms, x, y, 114, 28, bord);
			if (max || rang == r)
				LemopeUI.outline(ms, x + 1, y + 1, 112, 26, bord);
			LemopeUI.rect(ms, x + (max || rang == r ? 2 : 1), y + (max || rang == r ? 2 : 1), max || rang == r ? 110 : 112, max || rang == r ? 24 : 26,
					max ? 0xFFFFF1B8 : atteint ? 0xFFF3E6BD : 0xFFCDBD8F);
		}
		LemopeUI.rect(ms, 8, 122, 232, 1, theme.slotEdge);
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		int r = rangJoueur();
		for (int rang = 0; rang < 6; rang++) {
			int x = carteX(rang), y = carteY(rang);
			boolean atteint = rang <= r;
			String nom = ReputationTortue.RANGS[rang];
			if (font.getStringWidth(nom) > 82)
				LemopeUI.small(ms, font, nom, x + 27, y + 7, atteint ? theme.text : 0xFF6B5D3B);
			else
				LemopeUI.text(ms, font, nom, x + 27, y + 6, atteint ? theme.text : 0xFF6B5D3B);
			boolean max = rang == r && r == ReputationTortue.SEUILS.length - 1;
			String sous = ReputationTortue.format(ReputationTortue.SEUILS[rang]) + " pts"
					+ (max ? " · rang maximum !" : rang == r ? " · ton rang" : atteint ? " · obtenu" : "");
			LemopeUI.small(ms, font, sous, x + 27, y + 17, max ? 0xFF8A6A00 : rang == r ? 0xFF2E6B58 : atteint ? 0xFF5E7A3A : 0xFF6B5D3B);
			if (!atteint) {
				// voile + cadenas sur la recompense pas encore gagnee
				int sx = x + 6, sy = y + 6;
				LemopeUI.rect(ms, sx, sy, 16, 16, 0x99B9A77A);
				LemopeUI.outline(ms, sx + 5, sy + 3, 6, 6, 0xFF4A3F28);
				LemopeUI.rect(ms, sx + 4, sy + 7, 8, 6, 0xFF4A3F28);
				LemopeUI.rect(ms, sx + 7, sy + 9, 2, 2, 0xFFCDBD8F);
			}
		}
		LemopeUI.text(ms, font, "Ce que les tortues acceptent en offrande", 8, 127, theme.muted);
		for (int i = 0; i < 6; i++) {
			int v = VALEURS_OFFRANDES[i];
			LemopeUI.smallCentered(ms, font, v + (v > 1 ? " pts" : " pt"), offrandeX(i) + 17, OFFRANDE_Y + 19, 0xFF1B4538);
		}
	}
}
