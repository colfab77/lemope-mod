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

/** Commerce de l'Empereur des Squelettes, ouvert sur l'onglet 2 (voir {@link EmpereurCommerce}). */
@Lemopemodv2ModElements.ModElement.Tag
public class Guitradeempereursquelette2Gui extends Lemopemodv2ModElements.ModElement {
	private static ContainerType<GuiContainerMod> containerType = null;

	public Guitradeempereursquelette2Gui(Lemopemodv2ModElements instance) {
		super(instance, 812);
		containerType = LemopeMenu.register("guitradeempereursquelette_2", GuiContainerMod::new);
	}

	@OnlyIn(Dist.CLIENT)
	public void initElements() {
		DeferredWorkQueue.runLater(() -> ScreenManager.registerFactory(containerType, Guitradeempereursquelette2GuiWindow::new));
	}

	public static class GuiContainerMod extends EmpereurCommerce.Menu {
		public GuiContainerMod(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(containerType, id, inv, extraData, 1);
		}
	}
}
