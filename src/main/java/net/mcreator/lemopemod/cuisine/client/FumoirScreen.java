package net.mcreator.lemopemod.cuisine.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.cuisine.FumoirBlock;
import net.mcreator.lemopemod.cuisine.Cuisine;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.matrix.MatrixStack;

/** La fenetre du fumoir : 4 aliments qui se fument sur place, le bois dessous, une barre de fumee par aliment. */
@OnlyIn(Dist.CLIENT)
public class FumoirScreen extends LemopeScreen<Cuisine.FumoirMenu> {
	public FumoirScreen(Cuisine.FumoirMenu menu, PlayerInventory inv, ITextComponent title) {
		super(menu, inv, title, Theme.ALCHIMIE, "Fumoir", 176, 186);
		for (int i = 0; i < 4; i++)
			hint(i, "Viande, poisson, champignon...");
		hint(FumoirBlock.TE.BOIS, "Bûches ou planches");
		highlight(0, 1, 2, 3);
	}

	private int d(int i) {
		return container.data.get(i);
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		for (int i = 0; i < 4; i++) {
			int x = 44 + (i % 2) * 22, y = 20 + (i / 2) * 22;
			double p = d(6) > 0 ? d(i) / (double) d(6) : 0;
			LemopeUI.bar(ms, x, y + 17, 16, 2, p, 0xFFD8D0C0, 0xFF9A8A78, 0xFF5A4A3A, 0xFF1C140E);
		}
		// flamme du bois
		double f = d(5) > 0 ? d(4) / (double) d(5) : 0;
		int fx = 116, fy = 28;
		int h = (int) Math.round(18 * f);
		LemopeUI.rect(ms, fx, fy, 16, 18, 0xFF1C140E);
		LemopeUI.rect(ms, fx + 3, fy + 18 - h, 10, h, 0xFFE0602A);
		LemopeUI.rect(ms, fx + 6, fy + 18 - h, 4, Math.max(0, h - 4), 0xFFFFB84D);
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
		boolean feu = d(4) > 0;
		LemopeUI.smallCentered(ms, font, feu ? "Ça fume..." : "Pas de feu", 124, 76, feu ? 0xFFFFB84D : 0xFFFF8A6A);
		LemopeUI.small(ms, font, "2 min", 52, 66, theme.muted);
	}

	@Override
	protected void drawOverlay(MatrixStack ms, int mouseX, int mouseY) {
		if (isOver(mouseX, mouseY, 112, 24, 26, 24)) {
			List<ITextComponent> l = new ArrayList<>();
			l.add(new StringTextComponent("§6Le bois donne un petit bonus"));
			l.add(new StringTextComponent("§dCerisier : §7Régénération courte"));
			l.add(new StringTextComponent("§bCocotier : §7Respiration (1 min)"));
			l.add(new StringTextComponent("§5Bois noir : §7Résistance, petite nausée"));
			l.add(new StringTextComponent("§7Autres bois : rien de plus"));
			l.add(new StringTextComponent("§8Fumé : nourrit plus et ne pourrit pas."));
			net.minecraftforge.fml.client.gui.GuiUtils.drawHoveringText(ms, l, mouseX, mouseY, width, height, 240, font);
		}
	}
}
