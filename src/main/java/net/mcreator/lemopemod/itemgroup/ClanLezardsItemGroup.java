package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif du peuple des lezards, de leurs montures et de l hydre : leurs oeufs d apparition. */
@Lemopemodv2ModElements.ModElement.Tag
public class ClanLezardsItemGroup extends Lemopemodv2ModElements.ModElement {
	public ClanLezardsItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1173);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabclan_lezards") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(IconesOnglets.hommesLezards != null ? IconesOnglets.hommesLezards : Items.BONE);
			}
		};
	}

	public static ItemGroup tab;
}
