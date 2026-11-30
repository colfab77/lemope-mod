package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;

import net.mcreator.lemopemod.legendes.DragonsLegendaires;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif "Dragons" : dragons legendaires, Dromaxe, Wylkroms et le Baton du Dompteur. */
@Lemopemodv2ModElements.ModElement.Tag
public class DragonsItemGroup extends Lemopemodv2ModElements.ModElement {
	public DragonsItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 935);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabdragons") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				SpawnEggItem oeuf = SpawnEggItem.getEgg(DragonsLegendaires.dragon_feu);
				return new ItemStack(oeuf != null ? oeuf : Items.DRAGON_HEAD);
			}
		};
	}

	public static ItemGroup tab;
}
