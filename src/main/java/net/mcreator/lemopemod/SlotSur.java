package net.mcreator.lemopemod;

import net.minecraft.inventory.container.Slot;
import net.minecraft.inventory.Inventory;

import java.util.Map;

/**
 * Acces "sans crash" aux cases d'une fenetre : si la case demandee n'existe pas
 * (fenetre fermee ou autre fenetre ouverte entre-temps), on renvoie une case vide factice
 * au lieu de faire planter le jeu.
 */
public final class SlotSur {
	private SlotSur() {
	}

	public static Slot get(Map<?, ?> slots, int id) {
		Object s = slots.get(id);
		if (s instanceof Slot)
			return (Slot) s;
		return new Slot(new Inventory(1), 0, 0, 0);
	}
}
