package net.mcreator.lemopemod.gui;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;

@OnlyIn(Dist.CLIENT)
public class GuitributdetortuetablediplomatiquetrueGuiWindow extends TableDiplomatiqueScreen<GuitributdetortuetablediplomatiquetrueGui.GuiContainerMod> {
	public GuitributdetortuetablediplomatiquetrueGuiWindow(GuitributdetortuetablediplomatiquetrueGui.GuiContainerMod container, PlayerInventory inventory, ITextComponent text) {
		super(container, inventory, text);
	}
}
