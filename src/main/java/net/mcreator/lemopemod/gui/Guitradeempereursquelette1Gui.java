package net.mcreator.lemopemod.gui;

import net.minecraftforge.fml.DeferredWorkQueue;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.network.PacketBuffer;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Commerce de l'Empereur des Squelettes, ouvert sur l'onglet 1 (voir {@link EmpereurCommerce}). */
@Lemopemodv2ModElements.ModElement.Tag
public class Guitradeempereursquelette1Gui extends Lemopemodv2ModElements.ModElement {
	private static ContainerType<GuiContainerMod> containerType = null;

	public Guitradeempereursquelette1Gui(Lemopemodv2ModElements instance) {
		super(instance, 806);
		containerType = LemopeMenu.register("guitradeempereursquelette_1", GuiContainerMod::new);
	}

	@OnlyIn(Dist.CLIENT)
	public void initElements() {
		DeferredWorkQueue.runLater(() -> ScreenManager.registerFactory(containerType, Guitradeempereursquelette1GuiWindow::new));
	}

	public static class GuiContainerMod extends EmpereurCommerce.Menu {
		public GuiContainerMod(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(containerType, id, inv, extraData, 0);
		}
	}
}
