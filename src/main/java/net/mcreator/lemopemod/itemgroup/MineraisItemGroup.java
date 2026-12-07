package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.nain.MineraisNains;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif « Minerais et metaux » : minerais, lingots, gemmes, blocs et combustible (MineraisNains). */
@Lemopemodv2ModElements.ModElement.Tag
public class MineraisItemGroup extends Lemopemodv2ModElements.ModElement {
	public MineraisItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 1171);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabminerais") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				return new ItemStack(MineraisNains.Minerai.MITHRIL.lingot != null ? MineraisNains.Minerai.MITHRIL.lingot : Items.IRON_INGOT);
			}
		};
	}

	public static ItemGroup tab;
}
