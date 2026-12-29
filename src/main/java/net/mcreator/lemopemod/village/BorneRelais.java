package net.mcreator.lemopemod.village;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.state.StateContainer;
import net.minecraft.state.DirectionProperty;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import javax.annotation.Nullable;

/** Un arret du voyage rapide. Celle du plan du Relais sert de depart ; les autres se posent ou l'on veut (voir Relais). */
public class BorneRelais extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	private static final VoxelShape FORME = VoxelShapes.or(Block.makeCuboidShape(2, 0, 2, 14, 3, 14), Block.makeCuboidShape(3, 3, 3, 13, 16, 13));

	public BorneRelais() {
		super(Block.Properties.create(Material.ROCK).hardnessAndResistance(2f, 12f).sound(SoundType.STONE).setLightLevel(s -> 12).notSolid());
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
		setRegistryName("borne_relais");
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockItemUseContext c) {
		return getDefaultState().with(FACING, c.getPlacementHorizontalFacing().getOpposite());
	}

	@Override
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext c) {
		return FORME;
	}

	@Override
	public void onBlockPlacedBy(World w, BlockPos p, BlockState s, @Nullable LivingEntity e, ItemStack o) {
		if (!w.isRemote && e instanceof ServerPlayerEntity)
			Relais.poser((ServerPlayerEntity) e, (ServerWorld) w, p, o.hasDisplayName() ? o.getDisplayName().getString() : "");
	}

	@Override
	public void onReplaced(BlockState state, World w, BlockPos pos, BlockState nouveau, boolean moving) {
		if (!w.isRemote && state.getBlock() != nouveau.getBlock())
			Relais.oublier((ServerWorld) w, pos);
		super.onReplaced(state, w, pos, nouveau, moving);
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		if (!w.isRemote && j instanceof ServerPlayerEntity)
			Relais.ouvrir((ServerPlayerEntity) j, pos);
		return ActionResultType.func_233537_a_(w.isRemote);
	}
}
