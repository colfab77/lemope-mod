package net.mcreator.lemopemod.gui;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;

@OnlyIn(Dist.CLIENT)
public class Guitradeempereursquelette1GuiWindow extends EmpereurCommerceScreen<Guitradeempereursquelette1Gui.GuiContainerMod> {
	public Guitradeempereursquelette1GuiWindow(Guitradeempereursquelette1Gui.GuiContainerMod container, PlayerInventory inventory, ITextComponent text) {
		super(container, inventory, text);
	}
}
