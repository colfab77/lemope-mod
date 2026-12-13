
package net.mcreator.lemopemod.block;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.block.material.Material;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.itemgroup.ClanKoboldsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.List;
import java.util.Collections;

@Lemopemodv2ModElements.ModElement.Tag
public class PackedicestairsBlock extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:packedicestairs")
	public static final Block block = null;

	public PackedicestairsBlock(Lemopemodv2ModElements instance) {
		super(instance, 162);
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> new CustomBlock());
		elements.items.add(() -> new BlockItem(block, new Item.Properties().group(ClanKoboldsItemGroup.tab)).setRegistryName(block.getRegistryName()));
	}

	public static class CustomBlock extends StairsBlock {
		public CustomBlock() {
			super(() -> new Block(Block.Properties.create(Material.ICE).sound(SoundType.GLASS).hardnessAndResistance(3f, 2f).setLightLevel(s -> 0)
					.slipperiness(0.8f)).getDefaultState(),
					Block.Properties.create(Material.ICE).sound(SoundType.GLASS).hardnessAndResistance(3f, 2f).setLightLevel(s -> 0)
							.slipperiness(0.8f));
			setRegistryName("packedicestairs");
		}

		@Override
		public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
			List<ItemStack> dropsOriginal = super.getDrops(state, builder);
			if (!dropsOriginal.isEmpty())
				return dropsOriginal;
			return Collections.singletonList(new ItemStack(this, 1));
		}
	}
}
