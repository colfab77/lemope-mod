package net.mcreator.lemopemod.gui;

import net.minecraftforge.fml.DeferredWorkQueue;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.network.PacketBuffer;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.procedures.BoutonguibatonnecromencienvalideProcedure;
import net.mcreator.lemopemod.item.Batonnecromancien1Item;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Autel du necromancien : on lie deux livres de sort au baton.
 * Case 0 = sort du maj + clic droit, case 1 = sort du clic droit, case 2 = le baton.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class GuibatonnecromancienGui extends Lemopemodv2ModElements.ModElement {
	public static final int CASE_SORT_MAJ = 0, CASE_SORT_CLIC = 1, CASE_BATON = 2;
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
			super(containerType, id, inv, extraData, 3, true);
			slot(CASE_SORT_MAJ, 138, 28);
			slot(CASE_SORT_CLIC, 28, 28);
			filtered(CASE_BATON, 83, 38, stack -> stack.getItem() == Batonnecromancien1Item.block);
			playerInventory(inv, 11, 102);
		}

		/** Case de la barre rapide d'où vient le bâton : il y retourne à la fermeture. */
		private final int caseOrigine;

		{
			caseOrigine = entity != null ? entity.inventory.currentItem : 0;
		}

		@Override
		public void onContainerClosed(net.minecraft.entity.player.PlayerEntity player) {
			if (player instanceof ServerPlayerEntity && player.isAlive()) {
				net.minecraft.item.ItemStack baton = internal.getStackInSlot(CASE_BATON);
				if (!baton.isEmpty() && player.inventory.getStackInSlot(caseOrigine).isEmpty()) {
					player.inventory.setInventorySlotContents(caseOrigine, internal.extractItem(CASE_BATON, baton.getCount(), false));
					player.inventory.currentItem = caseOrigine;
				}
			}
			super.onContainerClosed(player);
		}

		@Override
		public void onButton(ServerPlayerEntity player, int buttonId) {
			if (buttonId == BOUTON_LIER)
				BoutonguibatonnecromencienvalideProcedure.executeProcedure(deps(player));
		}
	}
}
