package net.mcreator.lemopemod.cuisine.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.ItemStack;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.agriculture.Agriculture;

/** Petits outils cote joueur pour la cuisine. */
@OnlyIn(Dist.CLIENT)
public final class CuisineClientOutils {
	private CuisineClientOutils() {
	}

	/** Le joueur a-t-il une loupe d'herboriste sur lui ? (pour reconnaitre le faux-cepe) */
	public static boolean joueurALoupe() {
		Minecraft mc = Minecraft.getInstance();
		return mc.player != null && Agriculture.loupe != null && mc.player.inventory.hasItemStack(new ItemStack(Agriculture.loupe));
	}
}
