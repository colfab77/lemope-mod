package net.mcreator.lemopemod.gui;

import net.minecraftforge.fml.DeferredWorkQueue;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.network.PacketBuffer;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Pierre du vide T1 : on pose un objet, le bouton "Détruire" le fait disparaitre. */
@Lemopemodv2ModElements.ModElement.Tag
public class GUIvoidestoneGui extends Lemopemodv2ModElements.ModElement {
	public static final int BOUTON_DETRUIRE = 0;
	private static ContainerType<GuiContainerMod> containerType = null;

	public GUIvoidestoneGui(Lemopemodv2ModElements instance) {
		super(instance, 439);
		containerType = LemopeMenu.register("gu_ivoidestone", GuiContainerMod::new);
	}

	@OnlyIn(Dist.CLIENT)
	public void initElements() {
		DeferredWorkQueue.runLater(() -> ScreenManager.registerFactory(containerType, GUIvoidestoneGuiWindow::new));
	}

	public static class GuiContainerMod extends LemopeMenu {
		public GuiContainerMod(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(containerType, id, inv, extraData, 1, true);
			slot(0, 83, 30);
			playerInventory(inv, 11, 102);
		}

		@Override
		public void onButton(ServerPlayerEntity player, int buttonId) {
			if (buttonId == BOUTON_DETRUIRE && !stackIn(0).isEmpty()) {
				get().get(0).putStack(ItemStack.EMPTY);
				detectAndSendChanges();
			}
		}
	}
}
