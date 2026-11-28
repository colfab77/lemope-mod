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

/** Pierre du vide T2 : tout objet pose dans la case disparait aussitot. */
@Lemopemodv2ModElements.ModElement.Tag
public class GUIvoidestonet2Gui extends Lemopemodv2ModElements.ModElement {
	private static ContainerType<GuiContainerMod> containerType = null;

	public GUIvoidestonet2Gui(Lemopemodv2ModElements instance) {
		super(instance, 441);
		containerType = LemopeMenu.register("gu_ivoidestonet_2", GuiContainerMod::new);
	}

	@OnlyIn(Dist.CLIENT)
	public void initElements() {
		DeferredWorkQueue.runLater(() -> ScreenManager.registerFactory(containerType, GUIvoidestonet2GuiWindow::new));
	}

	public static class GuiContainerMod extends LemopeMenu {
		public GuiContainerMod(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(containerType, id, inv, extraData, 1, true);
			slot(0, 83, 34);
			keepOnClose(0);
			playerInventory(inv, 11, 102);
		}

		@Override
		public void serverTick(ServerPlayerEntity player) {
			if (!stackIn(0).isEmpty()) {
				get().get(0).putStack(ItemStack.EMPTY);
				detectAndSendChanges();
			}
		}
	}
}
