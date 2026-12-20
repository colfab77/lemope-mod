package net.mcreator.lemopemod.guilde;

import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Rotation;
import net.minecraft.util.Mirror;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.state.StateContainer;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.quete.QuetesServeur;

/** Le tableau des quetes de la Grande Guilde : clic droit pour voir les affiches (rang F a SS+) et en prendre une. */
public class TableauQuetesBlock extends Block {
	public static final net.minecraft.state.DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	private static final VoxelShape NORD = Block.makeCuboidShape(0, 0, 14, 16, 16, 16);
	private static final VoxelShape SUD = Block.makeCuboidShape(0, 0, 0, 16, 16, 2);
	private static final VoxelShape OUEST = Block.makeCuboidShape(14, 0, 0, 16, 16, 16);
	private static final VoxelShape EST = Block.makeCuboidShape(0, 0, 0, 2, 16, 16);

	public TableauQuetesBlock() {
		super(Block.Properties.create(Material.WOOD).hardnessAndResistance(2F, 1200F).sound(SoundType.WOOD).notSolid());
		setRegistryName("tableau_quetes");
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockItemUseContext ctx) {
		Direction d = ctx.getFace().getAxis().isHorizontal() ? ctx.getFace() : ctx.getPlacementHorizontalFacing().getOpposite();
		return getDefaultState().with(FACING, d);
	}

	@Override
	public BlockState rotate(BlockState s, Rotation r) {
		return s.with(FACING, r.rotate(s.get(FACING)));
	}

	@Override
	public BlockState mirror(BlockState s, Mirror m) {
		return s.rotate(m.toRotation(s.get(FACING)));
	}

	/** Le tableau est plaque contre le mur, du cote oppose a la direction ou il regarde. */
	@Override
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
		switch (s.get(FACING)) {
			case SOUTH :
				return SUD;
			case WEST :
				return OUEST;
			case EAST :
				return EST;
			default :
				return NORD;
		}
	}

	@Override
	public ActionResultType onBlockActivated(BlockState s, World w, BlockPos pos, PlayerEntity p, Hand main, BlockRayTraceResult hit) {
		if (!w.isRemote() && p instanceof ServerPlayerEntity)
			QuetesServeur.envoyerTableau((ServerPlayerEntity) p);
		return ActionResultType.func_233537_a_(w.isRemote());
	}

	/** Le joueur est-il devant un tableau des quetes ? */
	public static boolean procheDe(PlayerEntity p) {
		BlockPos c = p.getPosition();
		for (BlockPos q : BlockPos.getAllInBoxMutable(c.add(-6, -3, -6), c.add(6, 4, 6)))
			if (p.world.getBlockState(q).getBlock() instanceof TableauQuetesBlock)
				return true;
		return false;
	}
}
