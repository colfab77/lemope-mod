package net.mcreator.lemopemod.nain;

import net.minecraftforge.common.ToolType;

import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.StringTextComponent;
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
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.ui.LemopeMenu;

/** L'enclume runique des nains : clic droit = la fenetre de gravure (objet, rune, renfort, mini-jeu du marteau). */
public class EnclumeRuniqueBlock extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	private static final VoxelShape BASE = Block.makeCuboidShape(2, 0, 2, 14, 4, 14);
	/** table longue selon X (enclume tournee vers le nord ou le sud) */
	private static final VoxelShape FORME_X = VoxelShapes.or(BASE, Block.makeCuboidShape(3, 4, 4, 13, 5, 12), Block.makeCuboidShape(4, 5, 6, 12, 10, 10),
			Block.makeCuboidShape(0, 10, 3, 16, 16, 13));
	/** table longue selon Z (vers l'est ou l'ouest) */
	private static final VoxelShape FORME_Z = VoxelShapes.or(BASE, Block.makeCuboidShape(4, 4, 3, 12, 5, 13), Block.makeCuboidShape(6, 5, 4, 10, 10, 12),
			Block.makeCuboidShape(3, 10, 0, 13, 16, 16));

	public EnclumeRuniqueBlock() {
		super(Block.Properties.create(Material.ANVIL).hardnessAndResistance(5F, 1200F).sound(SoundType.ANVIL).setLightLevel(s -> 4).notSolid()
				.harvestLevel(1).harvestTool(ToolType.PICKAXE).setRequiresTool());
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
		setRegistryName("enclume_runique");
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockItemUseContext ctx) {
		return getDefaultState().with(FACING, ctx.getPlacementHorizontalFacing());
	}

	@Override
	public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
		return state.get(FACING).getAxis() == Direction.Axis.X ? FORME_Z : FORME_X;
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		if (!w.isRemote && j instanceof ServerPlayerEntity)
			LemopeMenu.open((ServerPlayerEntity) j, new StringTextComponent("Enclume runique"), pos, EnclumeMenu::new);
		return ActionResultType.func_233537_a_(w.isRemote);
	}
}
