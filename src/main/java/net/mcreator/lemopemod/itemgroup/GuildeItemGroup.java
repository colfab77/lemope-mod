package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.guilde.GuildeModule;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif de la Grande Guilde : carte d'aventurier, pieces, tableau des quetes, hotel de ville. */
@Lemopemodv2ModElements.ModElement.Tag
public class GuildeItemGroup extends Lemopemodv2ModElements.ModElement {
	public GuildeItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1172);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabgrande_guilde") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(GuildeModule.carte != null ? GuildeModule.carte : Items.PAPER);
			}
		};
	}

	public static ItemGroup tab;
}
