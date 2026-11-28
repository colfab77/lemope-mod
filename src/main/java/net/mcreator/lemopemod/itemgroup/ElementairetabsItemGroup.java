
package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.item.TabiconeelementaireItem;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class ElementairetabsItemGroup extends Lemopemodv2ModElements.ModElement {
	public ElementairetabsItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 476);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabelementairetabs") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(TabiconeelementaireItem.block);
			}

			@OnlyIn(Dist.CLIENT)
			public boolean hasSearchBar() {
				return false;
			}
		};
	}

	public static ItemGroup tab;
}
