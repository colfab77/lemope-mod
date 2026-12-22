package net.mcreator.lemopemod.stockage.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeScreen;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.stockage.Stockage;
import net.mcreator.lemopemod.stockage.Coffre;

/** Fenetre des coffres du mod, avec le bouton « Trier ». */
@OnlyIn(Dist.CLIENT)
public class CoffreScreen extends LemopeScreen<Stockage.CoffreMenu> {
	public CoffreScreen(Stockage.CoffreMenu menu, PlayerInventory inv, ITextComponent title) {
		super(menu, inv, title, menu.coffre == Coffre.GARDE_MANGER || menu.coffre == Coffre.GUILDE ? Theme.HERBIER : Theme.ALCHIMIE,
				menu.coffre.nom, menu.coffre.colonnes() * 18 + 16, 18 + menu.coffre.lignes() * 18 + 18 + 76 + 8);
	}

	@Override
	protected void addWidgets() {
		button(0, container.playerInvX + 119, container.playerInvY - 13, 42, 11, "Trier", LemopeButton.Style.SECONDAIRE);
	}
}
