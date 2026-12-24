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
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Coffre squelettique invoque : 18 cases, liees a l'inventaire de la creature. */
@Lemopemodv2ModElements.ModElement.Tag
public class GuicoffreinvocationsquelettiqueGui extends Lemopemodv2ModElements.ModElement {
	private static ContainerType<GuiContainerMod> containerType = null;

	public GuicoffreinvocationsquelettiqueGui(Lemopemodv2ModElements instance) {
		super(instance, 592);
		containerType = LemopeMenu.register("guicoffreinvocationsquelettique", GuiContainerMod::new);
	}

	@OnlyIn(Dist.CLIENT)
	public void initElements() {
		DeferredWorkQueue.runLater(() -> ScreenManager.registerFactory(containerType, GuicoffreinvocationsquelettiqueGuiWindow::new));
	}

	public static class GuiContainerMod extends LemopeMenu {
		public GuiContainerMod(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(containerType, id, inv, extraData, 18, true);
			for (int row = 0; row < 3; row++)
				for (int col = 0; col < 6; col++)
					slot(row * 6 + col, 38 + col * 18, 20 + row * 18);
			playerInventory(inv, 11, 102);
		}

		@Override
		public void onButton(ServerPlayerEntity player, int bouton) {
			if (bouton == 0)
				trierCases();
		}
	}
}
