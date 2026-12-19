package net.mcreator.lemopemod.cuivre;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.CauldronBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.Direction;

import net.mcreator.lemopemod.boissons.CuveBlock;
import net.mcreator.lemopemod.agriculture.ChaudronBlock;

import java.util.Random;
import java.util.List;
import java.util.Collections;

/**
 * Gouttiere de cuivre : posee au-dessus d'un chaudron (normal ou d'herboriste) ou d'une cuve de brassage, elle les remplit d'eau
 * quand il pleut sur elle.
 */
public class GouttiereBlock extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	// retour du 16 decembre : une gouttiere fine et discrete (demi-tuyau en haut du bloc, petit bec au milieu)
	private static final VoxelShape FORME = VoxelShapes.or(Block.makeCuboidShape(0, 13, 6, 16, 16, 10), Block.makeCuboidShape(7.5, 11, 7.5, 8.5, 13, 8.5));
	private static final VoxelShape FORME_X = VoxelShapes.or(Block.makeCuboidShape(6, 13, 0, 10, 16, 16), Block.makeCuboidShape(7.5, 11, 7.5, 8.5, 13, 8.5));

	public GouttiereBlock() {
		super(Block.Properties.create(Material.IRON).hardnessAndResistance(2f, 6f).sound(SoundType.METAL).notSolid().tickRandomly());
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockItemUseContext c) {
		return getDefaultState().with(FACING, c.getPlacementHorizontalFacing());
	}

	@Override
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos pos, ISelectionContext c) {
		return s.get(FACING).getAxis() == Direction.Axis.X ? FORME_X : FORME;
	}

	@Override
	public void randomTick(BlockState s, ServerWorld w, BlockPos pos, Random r) {
		if (!w.isRainingAt(pos.up()))
			return;
		BlockPos bas = pos.down();
		BlockState d = w.getBlockState(bas);
		Block b = d.getBlock();
		boolean rempli = false;
		if (b instanceof CauldronBlock && d.get(CauldronBlock.LEVEL) < 3) {
			((CauldronBlock) b).setWaterLevel(w, bas, d, d.get(CauldronBlock.LEVEL) + 1);
			rempli = true;
		} else if (b instanceof CuveBlock && d.get(CuveBlock.ETAT) == 0) {
			w.setBlockState(bas, d.with(CuveBlock.ETAT, 1), 3);
			rempli = true;
		} else if (b instanceof ChaudronBlock && d.get(ChaudronBlock.CONTENU) == 0) {
			w.setBlockState(bas, d.with(ChaudronBlock.CONTENU, 1), 3);
			rempli = true;
		}
		if (rempli)
			w.playSound(null, bas, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 0.5f, 1.2f);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void animateTick(BlockState s, World w, BlockPos pos, Random r) {
		if (w.isRainingAt(pos.up()) && r.nextInt(3) == 0)
			w.addParticle(ParticleTypes.DRIPPING_WATER, pos.getX() + 0.5, pos.getY() + 0.65, pos.getZ() + 0.5, 0, 0, 0);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		return Collections.singletonList(new ItemStack(this));
	}
}
