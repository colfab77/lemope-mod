package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif du clan de la Main Rouge : oeufs d apparition et oreille de gobelin. */
@Lemopemodv2ModElements.ModElement.Tag
public class GobelinsItemGroup extends Lemopemodv2ModElements.ModElement {
	public GobelinsItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1174);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabgobelins") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(IconesOnglets.gobelins != null ? IconesOnglets.gobelins : Items.BONE);
			}
		};
	}

	public static ItemGroup tab;
}
