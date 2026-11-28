package net.mcreator.lemopemod.gui;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;

@OnlyIn(Dist.CLIENT)
public class Guitradeempereursquelette3GuiWindow extends EmpereurCommerceScreen<Guitradeempereursquelette3Gui.GuiContainerMod> {
	public Guitradeempereursquelette3GuiWindow(Guitradeempereursquelette3Gui.GuiContainerMod container, PlayerInventory inventory, ITextComponent text) {
		super(container, inventory, text);
	}
}
