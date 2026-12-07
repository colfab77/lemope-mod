package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif des elfes de la Sylve et de leurs biches. */
@Lemopemodv2ModElements.ModElement.Tag
public class ElfesSylveItemGroup extends Lemopemodv2ModElements.ModElement {
	public ElfesSylveItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1109);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabelfes_sylve") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(IconesOnglets.elfes != null ? IconesOnglets.elfes : Items.OAK_SAPLING);
			}
		};
	}

	public static ItemGroup tab;
}
