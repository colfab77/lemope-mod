package net.mcreator.lemopemod.gui;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.client.LemopeButton;

import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Table diplomatique pour quelqu'un qui n'est pas encore membre de la tribu. */
@OnlyIn(Dist.CLIENT)
public class TableDiplomatiqueVisiteurScreen<M extends TableDiplomatique.MenuVisiteur> extends LemopeScreen<M> {
	public TableDiplomatiqueVisiteurScreen(M container, PlayerInventory inventory, ITextComponent text) {
		super(container, inventory, text, Theme.TORTUES, "Table diplomatique", 196, 112);
	}

	@Override
	protected void addWidgets() {
		button(TableDiplomatique.REJOINDRE, 38, 80, 120, 18, "Rejoindre la tribu", LemopeButton.Style.OR);
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		LemopeUI.textCentered(ms, font, "Les tortues t'observent...", 98, 16, 0xFF1B4538);
		List<String> lignes = LemopeUI.wrap(font,
				"Rejoins la tribu pour leur faire des offrandes, gagner des points de réputation et monter en rang jusqu'à devenir l'Élu de la Reine.",
				172);
		int y = 32;
		for (String l : lignes) {
			LemopeUI.textCentered(ms, font, l, 98, y, theme.text);
			y += 10;
		}
	}
}
