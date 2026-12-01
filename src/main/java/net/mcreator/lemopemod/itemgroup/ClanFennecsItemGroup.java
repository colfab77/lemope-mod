package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.fennec.FennecsClan;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif du clan des fennecs : leurs oeufs d'apparition, les cages de capture, les oeufs de scorpion. */
@Lemopemodv2ModElements.ModElement.Tag
public class ClanFennecsItemGroup extends Lemopemodv2ModElements.ModElement {
	public ClanFennecsItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1098);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabclan_fennecs") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(IconesOnglets.fennecs != null ? IconesOnglets.fennecs : Items.SAND);
			}
		};
	}

	public static ItemGroup tab;
}
