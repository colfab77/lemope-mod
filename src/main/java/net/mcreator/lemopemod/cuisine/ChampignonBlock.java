package net.mcreator.lemopemod.cuisine;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BushBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Random;

/**
 * Un champignon pose : sur n'importe quel bloc plein, a l'ombre (lumiere 12 ou moins). Comme les champignons de Minecraft,
 * il se repand doucement autour de lui tant qu'il n'y en a pas trop.
 */
public class ChampignonBlock extends BushBlock {
	private static final VoxelShape FORME = Block.makeCuboidShape(4, 0, 4, 12, 7, 12);
	public final Champignon espece;

	public ChampignonBlock(Champignon c) {
		super(Block.Properties.create(Material.PLANTS).doesNotBlockMovement().tickRandomly().zeroHardnessAndResistance().sound(SoundType.PLANT)
				.setLightLevel(s -> c.lumiere));
		this.espece = c;
		setRegistryName(c.id);
	}

	@Override
	public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
		return FORME;
	}

	@Override
	protected boolean isValidGround(BlockState state, IBlockReader w, BlockPos pos) {
		return state.isSolidSide(w, pos, Direction.UP);
	}

	/** Le joueur ne peut le poser qu'a l'ombre (lumiere 12 ou moins). */
	@Override
	public BlockState getStateForPlacement(BlockItemUseContext ctx) {
		return ctx.getWorld().getLightSubtracted(ctx.getPos(), 0) <= 12 ? super.getStateForPlacement(ctx) : null;
	}

	@Override
	public void randomTick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
		if (r.nextInt(30) != 0)
			return;
		int n = 0;
		for (BlockPos p : BlockPos.getAllInBoxMutable(pos.add(-4, -1, -4), pos.add(4, 1, 4)))
			if (w.getBlockState(p).getBlock() == this && ++n >= 4)
				return;
		BlockPos c = pos.add(r.nextInt(3) - 1, r.nextInt(2) - r.nextInt(2), r.nextInt(3) - 1);
		if (w.isAirBlock(c) && state.isValidPosition(w, c) && w.getLightSubtracted(c, 0) <= 12)
			w.setBlockState(c, state, 2);
	}
}
