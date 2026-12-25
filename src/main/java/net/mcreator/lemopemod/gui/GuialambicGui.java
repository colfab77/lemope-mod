package net.mcreator.lemopemod.gui;

import net.minecraftforge.fml.DeferredWorkQueue;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.IntArray;
import net.minecraft.util.IIntArray;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.block.AlambicBlock;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Alambic : ingredient et contenant, resultat et sous-produit. Il distille tout seul sur un feu, comme un four. */
@Lemopemodv2ModElements.ModElement.Tag
public class GuialambicGui extends Lemopemodv2ModElements.ModElement {
	private static ContainerType<GuiContainerMod> containerType = null;

	public GuialambicGui(Lemopemodv2ModElements instance) {
		super(instance, 493);
		containerType = LemopeMenu.register("guialambic", GuiContainerMod::new);
	}

	@OnlyIn(Dist.CLIENT)
	public void initElements() {
		DeferredWorkQueue.runLater(() -> ScreenManager.registerFactory(containerType, GuialambicGuiWindow::new));
	}

	public static class GuiContainerMod extends LemopeMenu {
		public final IIntArray data;

		public GuiContainerMod(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(containerType, id, inv, extraData, 4, true);
			TileEntity t = world.getTileEntity(new BlockPos(x, y, z));
			data = !world.isRemote && t instanceof AlambicBlock.CustomTileEntity ? ((AlambicBlock.CustomTileEntity) t).data : new IntArray(3);
			slot(0, 25, 18);
			slot(1, 25, 52);
			output(2, 101, 35);
			output(3, 125, 35);
			playerInventory(inv, 11, 110);
			trackIntArray(data);
		}

		/** Avancement de la distillation, de 0 a 1. */
		public float progres() {
			return data.get(1) <= 0 ? 0 : data.get(0) / (float) data.get(1);
		}

		/** Vrai s'il y a de la chaleur (feu, feu de camp allume, lave...) sous l'alambic (affiche dans l'ecran). */
		public boolean hasFire() {
			return data.get(2) == 1;
		}
	}
}
