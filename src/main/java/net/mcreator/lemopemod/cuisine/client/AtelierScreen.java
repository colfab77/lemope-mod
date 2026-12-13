package net.mcreator.lemopemod.cuisine.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.cuisine.AtelierMenu;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Fenetre de l'atelier de cuisine : la grille, une fleche, le plat. */
@OnlyIn(Dist.CLIENT)
public class AtelierScreen extends LemopeScreen<AtelierMenu> {
	public AtelierScreen(AtelierMenu menu, PlayerInventory inv, ITextComponent title) {
		super(menu, inv, title, Theme.ALCHIMIE, "Atelier de cuisine", 176, 166);
		hint(AtelierMenu.RESULTAT, "Le plat (recettes : livre de cuisine)");
		highlight(AtelierMenu.RESULTAT);
	}

	@Override
	protected void drawBackground(MatrixStack ms, int mouseX, int mouseY) {
		// fleche entre la grille et le plat
		LemopeUI.rect(ms, 90, 42, 22, 3, 0xFF9A8A78);
		LemopeUI.rect(ms, 108, 39, 3, 9, 0xFF9A8A78);
		LemopeUI.rect(ms, 111, 41, 2, 5, 0xFF9A8A78);
	}

	@Override
	protected void drawForeground(MatrixStack ms, int mouseX, int mouseY) {
	}
}
