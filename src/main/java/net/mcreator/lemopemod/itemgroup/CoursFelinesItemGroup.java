package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif des cours felines (Onyx et Albatre) : leurs oeufs d apparition. */
@Lemopemodv2ModElements.ModElement.Tag
public class CoursFelinesItemGroup extends Lemopemodv2ModElements.ModElement {
	public CoursFelinesItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1099);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabcours_felines") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(IconesOnglets.felines != null ? IconesOnglets.felines : Items.BLACKSTONE);
			}
		};
	}

	public static ItemGroup tab;
}
