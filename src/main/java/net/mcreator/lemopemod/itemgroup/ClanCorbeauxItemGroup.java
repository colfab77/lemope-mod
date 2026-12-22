package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif des corbeaux pillards : leurs oeufs d apparition et la plume d augure. */
@Lemopemodv2ModElements.ModElement.Tag
public class ClanCorbeauxItemGroup extends Lemopemodv2ModElements.ModElement {
	public ClanCorbeauxItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1176);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabclan_corbeaux") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(IconesOnglets.corbeaux != null ? IconesOnglets.corbeaux : Items.FEATHER);
			}
		};
	}

	public static ItemGroup tab;
}
