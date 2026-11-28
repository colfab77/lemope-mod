
package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.item.HouseStoneItem;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class PierresMagiquesItemGroup extends Lemopemodv2ModElements.ModElement {
	public PierresMagiquesItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1095);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabpierres_magiques") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(HouseStoneItem.block);
			}

			@OnlyIn(Dist.CLIENT)
			public boolean hasSearchBar() {
				return false;
			}
		};
	}

	public static ItemGroup tab;
}
