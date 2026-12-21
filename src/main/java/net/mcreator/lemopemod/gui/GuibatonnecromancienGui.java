package net.mcreator.lemopemod.gui;

import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.fml.DeferredWorkQueue;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.network.PacketBuffer;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.sort.RoueSorts;
import net.mcreator.lemopemod.item.Batonnecromancien1Item;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Autel du necromancien : on pose jusqu'a 4 livres (les 4 emplacements de la roue des sorts), puis on lie. Le baton n'a plus besoin d'etre pose :
 * les sorts sont lies au joueur. Les livres sont rendus a la fermeture.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class GuibatonnecromancienGui extends Lemopemodv2ModElements.ModElement {
	/** Cases 0 a 3 = les 4 emplacements de la roue des sorts. */
	public static final int[] CASE_ROUE = {0, 1, 2, 3};
	public static final int[][] POS_ROUE = {{64, 14}, {90, 40}, {64, 66}, {38, 40}};
	public static final int BOUTON_LIER = 0, BOUTON_FORGER = 1;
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
			super(containerType, id, inv, extraData, 4, true);
			// roue : 1 = haut, 2 = droite, 3 = bas, 4 = gauche (comme la roue de sélection en jeu)
			// seules les pages de sort entrent (maj + clic sur le bâton ne le met plus dans une case de sort)
			for (int i = 0; i < 4; i++)
				filtered(CASE_ROUE[i], POS_ROUE[i][0], POS_ROUE[i][1], stack -> RoueSorts.idDuLivre(stack) > 0);
			playerInventory(inv, 11, 102);
		}

		@Override
		public void onButton(ServerPlayerEntity player, int buttonId) {
			if (buttonId == BOUTON_FORGER) {
				net.mcreator.lemopemod.sort.forge.ForgeGui.ouvrir(player, new net.minecraft.util.math.BlockPos(x, y, z));
				return;
			}
			if (buttonId != BOUTON_LIER)
				return;
			net.minecraft.item.ItemStack[] livres = new net.minecraft.item.ItemStack[RoueSorts.TAILLE];
			for (int i = 0; i < RoueSorts.TAILLE; i++)
				livres[i] = internal.getStackInSlot(CASE_ROUE[i]);
			RoueSorts.lier(player, livres);
		}
	}
}
