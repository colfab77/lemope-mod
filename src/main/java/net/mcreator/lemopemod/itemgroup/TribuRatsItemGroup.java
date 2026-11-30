package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.rat.RatsTribu;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif "Tribu des rats" : oeufs des rats, montures et vautours de la tribu. */
@Lemopemodv2ModElements.ModElement.Tag
public class TribuRatsItemGroup extends Lemopemodv2ModElements.ModElement {
	public TribuRatsItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 936);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabtriburats") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				SpawnEggItem oeuf = SpawnEggItem.getEgg(RatsTribu.chef);
				return new ItemStack(oeuf != null ? oeuf : Items.RABBIT_HIDE);
			}
		};
	}

	public static ItemGroup tab;
}
