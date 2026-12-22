package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif du peuple des grenouilles et de leur libellule : leurs oeufs d apparition. */
@Lemopemodv2ModElements.ModElement.Tag
public class ClanGrenouillesItemGroup extends Lemopemodv2ModElements.ModElement {
	public ClanGrenouillesItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1174);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabclan_grenouilles") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(IconesOnglets.hommesGrenouilles != null ? IconesOnglets.hommesGrenouilles : Items.LILY_PAD);
			}
		};
	}

	public static ItemGroup tab;
}
