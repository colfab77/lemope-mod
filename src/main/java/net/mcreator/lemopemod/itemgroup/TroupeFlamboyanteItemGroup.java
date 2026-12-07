package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif du peuple des Flamboyants : leurs oeufs d apparition. */
@Lemopemodv2ModElements.ModElement.Tag
public class TroupeFlamboyanteItemGroup extends Lemopemodv2ModElements.ModElement {
	public TroupeFlamboyanteItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1100);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabtroupe_flamboyante") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(IconesOnglets.flamboyants != null ? IconesOnglets.flamboyants : Items.BLAZE_POWDER);
			}
		};
	}

	public static ItemGroup tab;
}
