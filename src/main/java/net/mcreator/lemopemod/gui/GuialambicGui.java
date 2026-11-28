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
import net.mcreator.lemopemod.procedures.ProcedurealambicProcedure;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Alambic : deux ingredients, deux resultats, bouton "Distiller" (il faut un feu ou un feu de camp dessous). */
@Lemopemodv2ModElements.ModElement.Tag
public class GuialambicGui extends Lemopemodv2ModElements.ModElement {
	public static final int BOUTON_DISTILLER = 0;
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
		public GuiContainerMod(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(containerType, id, inv, extraData, 4, true);
			slot(0, 25, 18);
			slot(1, 25, 52);
			output(2, 101, 35);
			output(3, 125, 35);
			playerInventory(inv, 11, 102);
		}

		@Override
		public void onButton(ServerPlayerEntity player, int buttonId) {
			if (buttonId == BOUTON_DISTILLER)
				ProcedurealambicProcedure.executeProcedure(deps(player));
		}

		/** Vrai s'il y a un feu ou un feu de camp sous l'alambic (affiche dans l'ecran). */
		public boolean hasFire() {
			net.minecraft.block.Block b = world.getBlockState(new net.minecraft.util.math.BlockPos(x, y - 1, z)).getBlock();
			return b == net.minecraft.block.Blocks.FIRE || b == net.minecraft.block.Blocks.CAMPFIRE;
		}
	}
}
