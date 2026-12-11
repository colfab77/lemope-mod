package net.mcreator.lemopemod.cuisine;

import net.minecraftforge.items.ItemStackHandler;

/** Un bloc qui montre 4 objets couches dessus (sechoir, etagere d'affinage). */
public interface Presentoir {
	ItemStackHandler objets();

	/** Hauteur de la surface ou poser les objets, en blocs. */
	double hauteur();
}
