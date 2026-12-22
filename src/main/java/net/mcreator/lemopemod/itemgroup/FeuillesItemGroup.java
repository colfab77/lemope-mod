package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif du peuple des feuilles et du clan des champignons : oeufs et objets. */
@Lemopemodv2ModElements.ModElement.Tag
public class FeuillesItemGroup extends Lemopemodv2ModElements.ModElement {
	public FeuillesItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1175);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabfeuilles") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(IconesOnglets.feuilles != null ? IconesOnglets.feuilles : Items.OAK_LEAVES);
			}
		};
	}

	public static ItemGroup tab;
}
