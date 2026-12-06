package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.Entity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Random;
import java.util.List;
import java.util.Collections;

/** Terreau laboure : toujours humide, ne s'abime pas quand on saute dessus, et les plantes du mod y poussent 1,5 fois plus vite. */
public class TerreauLaboureBlock extends FarmlandBlock {
	public TerreauLaboureBlock() {
		super(Block.Properties.create(Material.EARTH).tickRandomly().hardnessAndResistance(0.6f).sound(SoundType.GROUND));
		setDefaultState(stateContainer.getBaseState().with(MOISTURE, 7));
		setRegistryName("terreau_laboure");
	}

	@Override
	public void randomTick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
		if (state.get(MOISTURE) < 7)
			w.setBlockState(pos, state.with(MOISTURE, 7), 2);
	}

	@Override
	public void tick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
		if (!state.isValidPosition(w, pos) && Potager.terreau != null)
			w.setBlockState(pos, Potager.terreau.getDefaultState(), 3);
	}

	@Override
	public void onFallenUpon(World w, BlockPos pos, Entity e, float distance) {
		e.onLivingFall(distance, 1.0F);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		return Potager.terreau == null ? Collections.emptyList() : Collections.singletonList(new ItemStack(Potager.terreau));
	}
}
