package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.StateContainer;
import net.minecraft.state.EnumProperty;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Random;
import java.util.List;
import java.util.Collections;

/**
 * Une grande plante (mais, houblon, vigne, haricot, coton) : a partir du 3e stade elle monte sur deux blocs.
 * La moitie du bas porte les qualites et la recolte ; celle du haut suit et renvoie tout vers le bas.
 */
public class PlanteHauteBlock extends PlanteBlock {
	public static final EnumProperty<DoubleBlockHalf> MOITIE = BlockStateProperties.DOUBLE_BLOCK_HALF;
	private static final VoxelShape[] BAS = {Block.makeCuboidShape(0, 0, 0, 16, 4, 16), Block.makeCuboidShape(0, 0, 0, 16, 10, 16),
			Block.makeCuboidShape(0, 0, 0, 16, 16, 16), Block.makeCuboidShape(0, 0, 0, 16, 16, 16)};
	private static final VoxelShape[] HAUT = {Block.makeCuboidShape(0, 0, 0, 16, 4, 16), Block.makeCuboidShape(0, 0, 0, 16, 4, 16),
			Block.makeCuboidShape(0, 0, 0, 16, 9, 16), Block.makeCuboidShape(0, 0, 0, 16, 15, 16)};

	public PlanteHauteBlock(Espece e) {
		super(e);
		this.setDefaultState(this.getDefaultState().with(MOITIE, DoubleBlockHalf.LOWER));
	}

	public static boolean haut(BlockState s) {
		return s.get(MOITIE) == DoubleBlockHalf.UPPER;
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> builder) {
		super.fillStateContainer(builder);
		builder.add(MOITIE);
	}

	@Override
	public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
		return (haut(state) ? HAUT : BAS)[state.get(STADE)];
	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return !haut(state);
	}

	@Override
	public TileEntity createTileEntity(BlockState state, IBlockReader world) {
		return haut(state) ? null : new PlanteTE();
	}

	/** Le haut ne tient que sur le bas de la meme plante, a partir du 3e stade. */
	@Override
	public boolean isValidPosition(BlockState state, IWorldReader w, BlockPos pos) {
		if (!haut(state))
			return super.isValidPosition(state, w, pos);
		BlockState bas = w.getBlockState(pos.down());
		return bas.getBlock() == this && !haut(bas) && bas.get(STADE) >= 2;
	}

	/** Pour passer au 3e stade il faut de la place au-dessus. */
	@Override
	public boolean peutPousser(IBlockReader w, BlockPos pos, BlockState state) {
		if (haut(state) || state.get(STADE) >= 3)
			return false;
		if (state.get(STADE) == 1) {
			BlockState dessus = w.getBlockState(pos.up());
			return dessus.isAir() || dessus.getBlock() == this;
		}
		return true;
	}

	/** Chaque fois que le bas change de stade, le haut suit (apparait, grandit ou disparait). */
	@Override
	public void onBlockAdded(BlockState state, World w, BlockPos pos, BlockState ancien, boolean bouge) {
		super.onBlockAdded(state, w, pos, ancien, bouge);
		if (w.isRemote || haut(state))
			return;
		BlockPos h = pos.up();
		BlockState dessus = w.getBlockState(h);
		boolean hautPresent = dessus.getBlock() == this && haut(dessus);
		if (state.get(STADE) >= 2) {
			BlockState voulu = getDefaultState().with(MOITIE, DoubleBlockHalf.UPPER).with(STADE, state.get(STADE));
			if ((hautPresent || dessus.isAir()) && dessus != voulu)
				w.setBlockState(h, voulu, 3);
		} else if (hautPresent)
			w.setBlockState(h, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
	}

	@Override
	public void randomTick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
		if (haut(state))
			return;
		// le haut a ete detruit (explosion...) : il repousse
		if (state.get(STADE) >= 2 && w.isAirBlock(pos.up())) {
			onBlockAdded(state, w, pos, state, false);
			return;
		}
		super.randomTick(state, w, pos, r);
	}

	@Override
	public boolean canGrow(IBlockReader w, BlockPos pos, BlockState state, boolean client) {
		BlockPos b = haut(state) ? pos.down() : pos;
		BlockState s = haut(state) ? w.getBlockState(b) : state;
		return s.getBlock() == this && peutPousser(w, b, s);
	}

	@Override
	public void grow(World w, BlockPos pos, BlockState state) {
		if (haut(state)) {
			BlockState bas = w.getBlockState(pos.down());
			if (bas.getBlock() == this)
				super.grow(w, pos.down(), bas);
			return;
		}
		super.grow(w, pos, state);
	}

	/** Un clic sur le haut cueille la plante comme un clic sur le bas. */
	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity joueur, Hand main, BlockRayTraceResult hit) {
		if (haut(state)) {
			BlockState bas = w.getBlockState(pos.down());
			if (bas.getBlock() != this)
				return ActionResultType.PASS;
			return super.onBlockActivated(bas, w, pos.down(), joueur, main, hit);
		}
		return super.onBlockActivated(state, w, pos, joueur, main, hit);
	}

	/** Casser le haut casse toute la plante (et donne la recolte du bas). */
	@Override
	public void onBlockHarvested(World w, BlockPos pos, BlockState state, PlayerEntity joueur) {
		if (!w.isRemote && haut(state)) {
			BlockState bas = w.getBlockState(pos.down());
			if (bas.getBlock() == this && !haut(bas))
				w.destroyBlock(pos.down(), !joueur.abilities.isCreativeMode, joueur);
		}
		super.onBlockHarvested(w, pos, state, joueur);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		if (haut(state))
			return Collections.emptyList();
		return super.getDrops(state, builder);
	}
}
