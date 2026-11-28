
package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.item.PiecetortueItem;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class TributdestortuetabsItemGroup extends Lemopemodv2ModElements.ModElement {
	public TributdestortuetabsItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 474);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabtributdestortuetabs") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(PiecetortueItem.block);
			}

			@OnlyIn(Dist.CLIENT)
			public boolean hasSearchBar() {
				return false;
			}
		};
	}

	public static ItemGroup tab;
}
