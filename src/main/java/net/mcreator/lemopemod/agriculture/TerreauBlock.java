package net.mcreator.lemopemod.agriculture;

import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.List;
import java.util.Collections;

/** Terreau fertile : de la terre enrichie au compost. A la houe, il devient du terreau laboure. */
public class TerreauBlock extends Block {
	public TerreauBlock() {
		super(Block.Properties.create(Material.EARTH).hardnessAndResistance(0.6f).sound(SoundType.GROUND));
		setRegistryName("terreau");
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		return Collections.singletonList(new ItemStack(this));
	}
}
