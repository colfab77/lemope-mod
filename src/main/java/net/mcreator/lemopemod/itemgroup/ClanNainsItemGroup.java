package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif du peuple des nains (clan de Forge-Noire) : leurs oeufs d apparition. */
@Lemopemodv2ModElements.ModElement.Tag
public class ClanNainsItemGroup extends Lemopemodv2ModElements.ModElement {
	public ClanNainsItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1170);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabclan_nains") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(IconesOnglets.nains != null ? IconesOnglets.nains : Items.NETHERITE_PICKAXE);
			}
		};
	}

	public static ItemGroup tab;
}
