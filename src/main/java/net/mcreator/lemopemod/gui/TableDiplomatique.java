package net.mcreator.lemopemod.gui;

import net.minecraft.network.PacketBuffer;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.tortue.ReputationTortue;
import net.mcreator.lemopemod.procedures.ProcedurepassagedetrueafalseProcedure;
import net.mcreator.lemopemod.procedures.ProcedurepassagedefalseatrueProcedure;
import net.mcreator.lemopemod.procedures.ProcedureaffichagerecompencetributdestortueProcedure;

/** Logique commune des fenetres de la table diplomatique des tortues (membre ou non). */
public final class TableDiplomatique {
	private TableDiplomatique() {
	}

	public static final int OFFRIR = 0, QUITTER = 1, MON_RANG = 2, RECOMPENSES = 3, REJOINDRE = 0;

	/** Fenetre d'un membre de la tribu : une case d'offrande. */
	public static class MenuMembre extends LemopeMenu {
		public MenuMembre(ContainerType<?> type, int id, PlayerInventory inv, PacketBuffer extraData) {
			super(type, id, inv, extraData, 1, false);
			this.checkDistanceToPos = true;
			slot(0, 31, 63);
			playerInventory(inv, 17, 118);
		}

		@Override
		public void onButton(ServerPlayerEntity player, int buttonId) {
			switch (buttonId) {
				case OFFRIR :
					ReputationTortue.offrir(player);
					break;
				case QUITTER :
					ProcedurepassagedetrueafalseProcedure.executeProcedure(deps(player));
					break;
				case MON_RANG :
					ReputationTortue.afficherRang(player);
					break;
				case RECOMPENSES :
					ProcedureaffichagerecompencetributdestortueProcedure.executeProcedure(deps(player));
					break;
			}
		}
	}

	/** Fenetre de quelqu'un qui n'est pas encore membre : un seul bouton pour rejoindre. */
	public static class MenuVisiteur extends LemopeMenu {
		public MenuVisiteur(ContainerType<?> type, int id, PlayerInventory inv, PacketBuffer extraData) {
			super(type, id, inv, extraData, 0, false);
			this.checkDistanceToPos = true;
		}

		@Override
		public void onButton(ServerPlayerEntity player, int buttonId) {
			if (buttonId == REJOINDRE)
				ProcedurepassagedefalseatrueProcedure.executeProcedure(deps(player));
		}
	}
}
