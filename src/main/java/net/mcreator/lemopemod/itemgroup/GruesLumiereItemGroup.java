package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif des Grues de lumiere : leurs oeufs d apparition. */
@Lemopemodv2ModElements.ModElement.Tag
public class GruesLumiereItemGroup extends Lemopemodv2ModElements.ModElement {
	public GruesLumiereItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1110);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabgrues_lumiere") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(IconesOnglets.grues != null ? IconesOnglets.grues : Items.GOLD_INGOT);
			}
		};
	}

	public static ItemGroup tab;
}
