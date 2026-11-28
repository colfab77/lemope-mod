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
import net.mcreator.lemopemod.procedures.ProcedurechangementitemdansguiaffichagerecompenceProcedure;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Fenetre "Recompenses de la tribu" (affichage seulement).
 * Cases 0 a 5 : offrandes qui valent 500, 15, 8, 7, 3 et 1 points.
 * Cases 6 a 11 : recompense des rangs Elu de la Reine, Heros, Champion, Gardien, Allie, Ami des tortues.
 * Les objets montres changent regulierement (procedure changementitemdansguiaffichagerecompence).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class GuiaffichagerecompencetortueGui extends Lemopemodv2ModElements.ModElement {
	/** Valeur en points des offrandes montrees dans les cases 0 a 5. */
	public static final int[] VALEURS_OFFRANDES = {500, 15, 8, 7, 3, 1};
	private static ContainerType<GuiContainerMod> containerType = null;

	public GuiaffichagerecompencetortueGui(Lemopemodv2ModElements instance) {
		super(instance, 793);
		containerType = LemopeMenu.register("guiaffichagerecompencetortue", GuiContainerMod::new);
	}

	@OnlyIn(Dist.CLIENT)
	public void initElements() {
		DeferredWorkQueue.runLater(() -> ScreenManager.registerFactory(containerType, GuiaffichagerecompencetortueGuiWindow::new));
	}

	/** Position de la case de recompense du rang donne (0 = Ami des tortues ... 5 = Elu de la Reine). */
	public static int carteX(int rang) {
		return 8 + (rang % 2) * 118;
	}

	public static int carteY(int rang) {
		return 24 + (rang / 2) * 32;
	}

	/** Position de la case d'offrande qui vaut VALEURS_OFFRANDES[i] (rangees de la moins chere a la plus chere). */
	public static int offrandeX(int i) {
		return 16 + (5 - i) * 36;
	}

	public static final int OFFRANDE_Y = 138;

	public static class GuiContainerMod extends LemopeMenu {
		public GuiContainerMod(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(containerType, id, inv, extraData, 12, false);
			for (int i = 0; i < 6; i++)
				display(i, offrandeX(i) + 9, OFFRANDE_Y);
			for (int rang = 0; rang < 6; rang++)
				display(11 - rang, carteX(rang) + 6, carteY(rang) + 6);
		}

		@Override
		public void serverTick(ServerPlayerEntity player) {
			ProcedurechangementitemdansguiaffichagerecompenceProcedure.executeProcedure(deps(player));
		}
	}
}
