package net.mcreator.lemopemod.elfe;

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
import net.minecraft.particles.ParticleTypes;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.ui.LemopeMenu;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;

/** L'autel de la Sylve : une souche taillee aux racines lumineuses. Clic droit = la fenetre de gravure de l'arc. */
public class AutelSylveBlock extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	private static final VoxelShape FORME = VoxelShapes.or(Block.makeCuboidShape(1, 0, 1, 15, 3, 15), Block.makeCuboidShape(3, 3, 3, 13, 11, 13),
			Block.makeCuboidShape(1, 11, 1, 15, 14, 15));

	public AutelSylveBlock() {
		super(Block.Properties.create(Material.WOOD).hardnessAndResistance(2.5F, 6F).sound(SoundType.WOOD).setLightLevel(s -> 7).notSolid());
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
		setRegistryName("autel_sylve");
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockItemUseContext ctx) {
		return getDefaultState().with(FACING, ctx.getPlacementHorizontalFacing().getOpposite());
	}

	@Override
	public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
		return FORME;
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		if (!w.isRemote && j instanceof ServerPlayerEntity)
			LemopeMenu.open((ServerPlayerEntity) j, new StringTextComponent("Autel de la Sylve"), pos, AutelMenu::new);
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	@Override
	public void animateTick(BlockState state, World w, BlockPos pos, Random r) {
		if (r.nextInt(3) == 0)
			w.addParticle(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.2 + r.nextDouble() * 0.6, pos.getY() + 0.95, pos.getZ() + 0.2 + r.nextDouble() * 0.6, 0,
					0.02, 0);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		List<ItemStack> l = new ArrayList<>();
		l.add(new ItemStack(this));
		return l;
	}
}
