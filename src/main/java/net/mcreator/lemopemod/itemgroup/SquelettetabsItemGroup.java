
package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.item.Pieceempereurdessquelettes2Item;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class SquelettetabsItemGroup extends Lemopemodv2ModElements.ModElement {
	public SquelettetabsItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 563);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabsquelettetabs") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(Pieceempereurdessquelettes2Item.block);
			}

			@OnlyIn(Dist.CLIENT)
			public boolean hasSearchBar() {
				return false;
			}
		};
	}

	public static ItemGroup tab;
}
