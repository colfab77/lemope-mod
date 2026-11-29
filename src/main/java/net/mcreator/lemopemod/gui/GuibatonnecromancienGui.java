package net.mcreator.lemopemod.gui;

import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.fml.DeferredWorkQueue;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.network.PacketBuffer;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.sort.RoueSorts;
import net.mcreator.lemopemod.item.Batonnecromancien1Item;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Autel du necromancien : on pose jusqu'a 4 livres (les 4 emplacements de la roue des sorts)
 * et un livre pour le maj + clic droit, puis on lie. Le baton n'a plus besoin d'etre pose :
 * les sorts sont lies au joueur. Les livres sont rendus a la fermeture.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class GuibatonnecromancienGui extends Lemopemodv2ModElements.ModElement {
	/** Case 4 = sort du maj + clic droit ; cases 0 a 3 = les 4 emplacements de la roue des sorts. */
	public static final int CASE_SORT_MAJ = 4;
	public static final int[] CASE_ROUE = {0, 1, 2, 3};
	public static final int[][] POS_ROUE = {{64, 14}, {90, 40}, {64, 66}, {38, 40}};
	public static final int BOUTON_LIER = 0;
	private static ContainerType<GuiContainerMod> containerType = null;

	public GuibatonnecromancienGui(Lemopemodv2ModElements instance) {
		super(instance, 568);
		containerType = LemopeMenu.register("guibatonnecromancien", GuiContainerMod::new);
	}

	@OnlyIn(Dist.CLIENT)
	public void initElements() {
		DeferredWorkQueue.runLater(() -> ScreenManager.registerFactory(containerType, GuibatonnecromancienGuiWindow::new));
	}

	public static class GuiContainerMod extends LemopeMenu {
		public GuiContainerMod(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(containerType, id, inv, extraData, 5, true);
			// roue : 1 = haut, 2 = droite, 3 = bas, 4 = gauche (comme la roue de sélection en jeu)
			slot(CASE_ROUE[0], POS_ROUE[0][0], POS_ROUE[0][1]);
			slot(CASE_ROUE[1], POS_ROUE[1][0], POS_ROUE[1][1]);
			slot(CASE_ROUE[2], POS_ROUE[2][0], POS_ROUE[2][1]);
			slot(CASE_ROUE[3], POS_ROUE[3][0], POS_ROUE[3][1]);
			slot(CASE_SORT_MAJ, 146, 40);
			playerInventory(inv, 11, 102);
		}

		@Override
		public void onButton(ServerPlayerEntity player, int buttonId) {
			if (buttonId != BOUTON_LIER)
				return;
			int[] ids = new int[RoueSorts.TAILLE];
			for (int i = 0; i < RoueSorts.TAILLE; i++)
				ids[i] = RoueSorts.idDuLivre(internal.getStackInSlot(CASE_ROUE[i]));
			RoueSorts.lier(player, ids, RoueSorts.idDuLivre(internal.getStackInSlot(CASE_SORT_MAJ)));
		}
	}
}
