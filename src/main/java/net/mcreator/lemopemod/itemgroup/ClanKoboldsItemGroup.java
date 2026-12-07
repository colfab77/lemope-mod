package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif du clan des kobolds et de leurs smilodons : leurs oeufs d apparition. */
@Lemopemodv2ModElements.ModElement.Tag
public class ClanKoboldsItemGroup extends Lemopemodv2ModElements.ModElement {
	public ClanKoboldsItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1102);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabclan_kobolds") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(IconesOnglets.kobolds != null ? IconesOnglets.kobolds : Items.BONE);
			}
		};
	}

	public static ItemGroup tab;
}
