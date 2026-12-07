package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif du clan porcin : leurs oeufs d apparition (troupes, sanglier de guerre, mastodonte, traineau). */
@Lemopemodv2ModElements.ModElement.Tag
public class ClanPorcinItemGroup extends Lemopemodv2ModElements.ModElement {
	public ClanPorcinItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1101);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabclan_porcin") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(IconesOnglets.porcins != null ? IconesOnglets.porcins : Items.PORKCHOP);
			}
		};
	}

	public static ItemGroup tab;
}
