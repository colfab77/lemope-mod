package net.mcreator.lemopemod.village;

import net.minecraft.world.IWorldReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.Direction;
import net.minecraft.state.StateContainer;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.DirectionProperty;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

/** Une tenture de soie contre un mur. Plusieurs l'une sous l'autre n'en font qu'une, longue. */
public class Tenture extends Block {
	/** La partie du dessin, selon ce qu'il y a au-dessus et au-dessous. */
	public enum Part implements IStringSerializable {
		SEUL, HAUT, MILIEU, BAS;

		@Override
		public String getString() {
			return name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	public static final DirectionProperty COTE = HorizontalBlock.HORIZONTAL_FACING;
	public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
	private static final VoxelShape N = Block.makeCuboidShape(0, 0, 14, 16, 16, 16), S = Block.makeCuboidShape(0, 0, 0, 16, 16, 2), O = Block.makeCuboidShape(14, 0, 0, 16, 16, 16),
			E = Block.makeCuboidShape(0, 0, 0, 2, 16, 16);

	public Tenture(String nom) {
		super(Block.Properties.create(Material.CARPET).hardnessAndResistance(0.3f).sound(SoundType.CLOTH).doesNotBlockMovement().notSolid());
		setDefaultState(stateContainer.getBaseState().with(COTE, Direction.NORTH).with(PART, Part.SEUL));
		setRegistryName(nom);
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(COTE, PART);
	}

	@Override
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext c) {
		switch (s.get(COTE)) {
			case SOUTH :
				return S;
			case WEST :
				return O;
			case EAST :
				return E;
			default :
				return N;
		}
	}

	private boolean suite(IBlockReader w, BlockPos p, BlockState s) {
		BlockState x = w.getBlockState(p);
		return x.getBlock() == this && x.get(COTE) == s.get(COTE);
	}

	private BlockState part(IBlockReader w, BlockPos p, BlockState s) {
		boolean haut = suite(w, p.up(), s), bas = suite(w, p.down(), s);
		return s.with(PART, haut ? bas ? Part.MILIEU : Part.BAS : bas ? Part.HAUT : Part.SEUL);
	}

	@Override
	public BlockState getStateForPlacement(BlockItemUseContext c) {
		for (Direction d : c.getNearestLookingDirections())
			if (d.getAxis().isHorizontal()) {
				BlockState s = getDefaultState().with(COTE, d.getOpposite());
				if (s.isValidPosition(c.getWorld(), c.getPos()))
					return part(c.getWorld(), c.getPos(), s);
			}
		return null;
	}

	@Override
	public boolean isValidPosition(BlockState s, IWorldReader w, BlockPos p) {
		BlockPos q = p.offset(s.get(COTE).getOpposite());
		return w.getBlockState(q).isSolidSide(w, q, s.get(COTE)) || suite(w, p.up(), s);
	}

	@Override
	public BlockState updatePostPlacement(BlockState s, Direction d, BlockState autre, IWorld w, BlockPos p, BlockPos q) {
		return s.isValidPosition(w, p) ? part(w, p, s) : Blocks.AIR.getDefaultState();
	}
}
