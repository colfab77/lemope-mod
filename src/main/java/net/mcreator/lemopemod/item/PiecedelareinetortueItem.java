
package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class PiecedelareinetortueItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:piecedelareinetortue")
	public static final Item block = null;

	public PiecedelareinetortueItem(Lemopemodv2ModElements instance) {
		super(instance, 1);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new ItemCustom());
	}

	public static class ItemCustom extends Item {
		public ItemCustom() {
			super(new Item.Properties().group(TributdestortuetabsItemGroup.tab).maxStackSize(64).rarity(Rarity.COMMON));
			setRegistryName("piecedelareinetortue");
		}

		@Override
		public void addInformation(net.minecraft.item.ItemStack stack, net.minecraft.world.World world, java.util.List<net.minecraft.util.text.ITextComponent> list, net.minecraft.client.util.ITooltipFlag flag) {
			super.addInformation(stack, world, list, flag);
			list.add(new net.minecraft.util.text.StringTextComponent(net.minecraft.util.text.TextFormatting.GOLD + "Monnaie royale de la Tribu des Tortues"));
			list.add(new net.minecraft.util.text.StringTextComponent(net.minecraft.util.text.TextFormatting.GRAY + "Clic droit sur la Reine : ses trésors"));
			list.add(new net.minecraft.util.text.StringTextComponent(net.minecraft.util.text.TextFormatting.GRAY + "(pierre de téléportation, trident, cœur de la mer...)"));
			list.add(new net.minecraft.util.text.StringTextComponent(net.minecraft.util.text.TextFormatting.DARK_GRAY + "Rang « Allié » requis"));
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
