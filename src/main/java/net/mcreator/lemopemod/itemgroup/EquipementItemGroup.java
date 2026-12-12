package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif "Armes et armures" : armes, armures, outils et bâtons hors peuples. */
@Lemopemodv2ModElements.ModElement.Tag
public class EquipementItemGroup extends Lemopemodv2ModElements.ModElement {
	public EquipementItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 939);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabequipement") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", "lame_oricron"));
				return new ItemStack(i != null && i != Items.AIR ? i : Items.IRON_SWORD);
			}
		};
	}

	public static ItemGroup tab;
}
