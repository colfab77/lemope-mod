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

/** Table diplomatique des tortues (voir {@link TableDiplomatique}). */
@Lemopemodv2ModElements.ModElement.Tag
public class GUItribuetortuetablediplomatique3Gui extends Lemopemodv2ModElements.ModElement {
	private static ContainerType<GuiContainerMod> containerType = null;

	public GUItribuetortuetablediplomatique3Gui(Lemopemodv2ModElements instance) {
		super(instance, 560);
		containerType = LemopeMenu.register("gu_itribuetortuetablediplomatique_3", GuiContainerMod::new);
	}

	@OnlyIn(Dist.CLIENT)
	public void initElements() {
		DeferredWorkQueue.runLater(() -> ScreenManager.registerFactory(containerType, GUItribuetortuetablediplomatique3GuiWindow::new));
	}

	public static class GuiContainerMod extends TableDiplomatique.MenuMembre {
		public GuiContainerMod(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(containerType, id, inv, extraData);
		}
	}
}
