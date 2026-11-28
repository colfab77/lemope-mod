
package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class LivrenecromanciemonturesquelettiqueItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:livrenecromanciemonturesquelettique")
	public static final Item block = null;

	public LivrenecromanciemonturesquelettiqueItem(Lemopemodv2ModElements instance) {
		super(instance, 269);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new ItemCustom());
	}

	public static class ItemCustom extends Item {
		public ItemCustom() {
			super(new Item.Properties().group(SquelettetabsItemGroup.tab).maxStackSize(1).rarity(Rarity.COMMON));
			setRegistryName("livrenecromanciemonturesquelettique");
		}

		@Override
		public int getItemEnchantability() {
			return 0;
		}

		@Override
		public float getDestroySpeed(ItemStack par1ItemStack, BlockState par2Block) {
			return 1F;
		}
	}
}
