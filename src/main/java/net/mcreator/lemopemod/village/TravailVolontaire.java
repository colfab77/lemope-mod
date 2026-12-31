package net.mcreator.lemopemod.village;

import net.minecraft.item.Items;

import net.mcreator.lemopemod.guilde.Territoires;

/** Un habitant courageux qui prend une arme quand les gardes ne suffisent pas (voir Alerte). */
class TravailVolontaire extends Travail {
	private final Combat combat = new Combat(this);

	TravailVolontaire(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
	}

	@Override
	void tic() {
		outil(Items.IRON_AXE);
		combat.tic(Combat.Art.LAME, 4);
	}

	@Override
	void pas() {
	}
}
