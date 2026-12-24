package net.mcreator.lemopemod.crafts;

import net.minecraft.item.ItemStack;

/** Une façon d'obtenir (ou d'utiliser) un objet sans le fabriquer : butin, coffre, quête, ou conseil écrit à la main. */
public final class Source {
	public final ItemStack icone;
	public final String titre, texte;

	Source(ItemStack icone, String titre, String texte) {
		this.icone = icone;
		this.titre = titre;
		this.texte = texte;
	}
}
