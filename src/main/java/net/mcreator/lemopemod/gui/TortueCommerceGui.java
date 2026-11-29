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

/** Fenetre de commerce de la Tribu des Tortues (marchands et Reine, voir {@link TortueCommerce}). */
@Lemopemodv2ModElements.ModElement.Tag
public class TortueCommerceGui extends Lemopemodv2ModElements.ModElement {
	private static ContainerType<GuiContainerMod> containerType = null;

	public TortueCommerceGui(Lemopemodv2ModElements instance) {
		super(instance, 1141);
		containerType = LemopeMenu.register("commerce_tortue", GuiContainerMod::new);
	}

	@OnlyIn(Dist.CLIENT)
	public void initElements() {
		DeferredWorkQueue.runLater(() -> ScreenManager.registerFactory(containerType, TortueCommerceScreen::new));
	}

	public static class GuiContainerMod extends TortueCommerce.Menu {
		public GuiContainerMod(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(containerType, id, inv, extraData);
		}
	}
}
