package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif du peuple des pandas et du tigre blanc : leurs oeufs d apparition. */
@Lemopemodv2ModElements.ModElement.Tag
public class ClanPandasItemGroup extends Lemopemodv2ModElements.ModElement {
	public ClanPandasItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1174);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabclan_pandas") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(IconesOnglets.pandas != null ? IconesOnglets.pandas : Items.BAMBOO);
			}
		};
	}

	public static ItemGroup tab;
}
