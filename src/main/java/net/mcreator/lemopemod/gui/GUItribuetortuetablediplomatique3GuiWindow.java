package net.mcreator.lemopemod.gui;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;

@OnlyIn(Dist.CLIENT)
public class GUItribuetortuetablediplomatique3GuiWindow extends TableDiplomatiqueScreen<GUItribuetortuetablediplomatique3Gui.GuiContainerMod> {
	public GUItribuetortuetablediplomatique3GuiWindow(GUItribuetortuetablediplomatique3Gui.GuiContainerMod container, PlayerInventory inventory, ITextComponent text) {
		super(container, inventory, text);
	}
}
