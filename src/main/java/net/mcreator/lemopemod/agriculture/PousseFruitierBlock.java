package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.StateContainer;
import net.minecraft.state.IntegerProperty;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.IGrowable;
import net.minecraft.block.BushBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Random;

/** Pousse d'arbre fruitier : grandit comme une pousse vanilla puis devient un petit arbre rond. */
public class PousseFruitierBlock extends BushBlock implements IGrowable {
	public static final IntegerProperty STAGE = BlockStateProperties.STAGE_0_1;
	private static final VoxelShape FORME = Block.makeCuboidShape(2, 0, 2, 14, 12, 14);
	public final Arbre arbre;

	public PousseFruitierBlock(Arbre a) {
		super(Block.Properties.create(Material.PLANTS).doesNotBlockMovement().tickRandomly().zeroHardnessAndResistance().sound(SoundType.PLANT));
		this.arbre = a;
		this.setDefaultState(this.stateContainer.getBaseState().with(STAGE, 0));
		setRegistryName("pousse_" + a.id);
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> builder) {
		builder.add(STAGE);
	}

	@Override
	public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
		return FORME;
	}

	@Override
	public void randomTick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
		if (w.getLight(pos.up()) >= 9 && r.nextInt(7) == 0)
			grandir(w, pos, state, r);
	}

	private void grandir(ServerWorld w, BlockPos pos, BlockState state, Random r) {
		if (state.get(STAGE) == 0)
			w.setBlockState(pos, state.with(STAGE, 1), 4);
		else
			planterArbre(w, pos, r);
	}

	/** Pose le tronc et une couronne arrondie ; renvoie false (et ne touche a rien) si la place manque. */
	public boolean planterArbre(ServerWorld w, BlockPos pos, Random r) {
		int h = arbre.hauteur + r.nextInt(2);
		for (int y = 1; y <= h + 1; y++)
			for (int dx = -2; dx <= 2; dx++)
				for (int dz = -2; dz <= 2; dz++) {
					BlockPos q = pos.add(dx, y, dz);
					BlockState s = w.getBlockState(q);
					if (!s.isAir() && !(s.getBlock() instanceof LeavesBlock) && !s.getMaterial().isReplaceable())
						return false;
				}
		w.setBlockState(pos, arbre.tronc.get().getDefaultState(), 3);
		for (int y = 1; y < h; y++)
			w.setBlockState(pos.up(y), arbre.tronc.get().getDefaultState(), 3);
		int haut = h - 1; // dernier bloc de tronc
		for (int y = haut - 2; y <= haut + 1; y++) {
			int rayon = y >= haut + 1 ? 1 : 2;
			for (int dx = -rayon; dx <= rayon; dx++)
				for (int dz = -rayon; dz <= rayon; dz++) {
					if (rayon == 2 && Math.abs(dx) == 2 && Math.abs(dz) == 2 && (y != haut - 1 || r.nextBoolean()))
						continue; // coins arrondis
					if (dx == 0 && dz == 0 && y <= haut)
						continue; // le tronc
					BlockPos q = pos.add(dx, y, dz);
					if (!w.getBlockState(q).isAir() && !w.getBlockState(q).getMaterial().isReplaceable())
						continue;
					int d = Math.max(1, Math.min(7, Math.abs(dx) + Math.abs(dz) + Math.max(0, y - haut)));
					w.setBlockState(q, arbre.feuilles().getDefaultState().with(LeavesBlock.DISTANCE, d)
							.with(FeuillesFruitierBlock.FRUIT, r.nextInt(4) == 0 ? 1 : 0), 2);
				}
		}
		return true;
	}

	@Override
	public boolean canGrow(IBlockReader w, BlockPos pos, BlockState state, boolean client) {
		return true;
	}

	@Override
	public boolean canUseBonemeal(World w, Random r, BlockPos pos, BlockState state) {
		return r.nextFloat() < 0.45f;
	}

	@Override
	public void grow(ServerWorld w, Random r, BlockPos pos, BlockState state) {
		grandir(w, pos, state, r);
	}
}
