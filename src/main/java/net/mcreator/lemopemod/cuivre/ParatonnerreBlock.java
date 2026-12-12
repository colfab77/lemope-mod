package net.mcreator.lemopemod.cuivre;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.state.StateContainer;
import net.minecraft.state.BooleanProperty;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Random;
import java.util.List;
import java.util.Collections;

/**
 * Paratonnerre : la foudre a 48 blocs tombe dessus (voir Cuivre.foudre). Frappe : signal de redstone d'une seconde
 * et le cuivre taille a 3 blocs perd une etape de vert. Le petit TE sert seulement a retrouver les paratonnerres.
 */
public class ParatonnerreBlock extends Block {
	public static final BooleanProperty POWERED = BooleanProperty.create("powered");
	private static final VoxelShape FORME = Block.makeCuboidShape(6, 0, 6, 10, 16, 10);

	public ParatonnerreBlock() {
		super(Block.Properties.create(Material.IRON).hardnessAndResistance(3f, 6f).sound(SoundType.METAL).notSolid());
		setDefaultState(stateContainer.getBaseState().with(POWERED, false));
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(POWERED);
	}

	@Override
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos pos, ISelectionContext c) {
		return FORME;
	}

	@Override
	public boolean hasTileEntity(BlockState s) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(BlockState s, IBlockReader w) {
		return new TE();
	}

	void frappe(ServerWorld w, BlockPos pos, BlockState s) {
		w.setBlockState(pos, s.with(POWERED, true), 3);
		w.getPendingBlockTicks().scheduleTick(pos, this, 20);
		w.spawnParticle(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5,
				20, 0.3, 0.5, 0.3, 0.2);
		for (BlockPos p : BlockPos.getAllInBoxMutable(pos.add(-3, -3, -3), pos.add(3, 3, 3)))
			CuivreTailleBlock.gratter(w, p.toImmutable(), w.getBlockState(p));
	}

	@Override
	public void tick(BlockState s, ServerWorld w, BlockPos pos, Random r) {
		if (s.get(POWERED))
			w.setBlockState(pos, s.with(POWERED, false), 3);
	}

	@Override
	public boolean canProvidePower(BlockState s) {
		return true;
	}

	@Override
	public int getWeakPower(BlockState s, IBlockReader w, BlockPos pos, Direction d) {
		return s.get(POWERED) ? 15 : 0;
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		return Collections.singletonList(new ItemStack(this));
	}

	public static class TE extends TileEntity {
		public TE() {
			super(Cuivre.paratonnerreTE);
		}
	}
}
