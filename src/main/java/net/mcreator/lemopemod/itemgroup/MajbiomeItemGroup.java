
package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.item.GivrelitheitemItem;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class MajbiomeItemGroup extends Lemopemodv2ModElements.ModElement {
	public MajbiomeItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 934);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabmajbiome") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(GivrelitheitemItem.block);
			}

			@OnlyIn(Dist.CLIENT)
			public boolean hasSearchBar() {
				return false;
			}
		};
	}

	public static ItemGroup tab;
}
