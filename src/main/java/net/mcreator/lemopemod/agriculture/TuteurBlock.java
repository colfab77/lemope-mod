package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.state.StateContainer;
import net.minecraft.state.BooleanProperty;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Random;
import java.util.List;
import java.util.Collections;
import java.util.ArrayList;

/**
 * Le tuteur (les « crop sticks » d'Agricraft) : pose sur une terre labouree. Un deuxieme tuteur le transforme en tuteur croise :
 * entre deux plantes mures, une nouvelle pousse finit par y apparaitre.
 */
public class TuteurBlock extends Block implements net.minecraftforge.common.IPlantable {
	public static final BooleanProperty CROISE = BooleanProperty.create("croise");
	private static final VoxelShape FORME = Block.makeCuboidShape(2, 0, 2, 14, 13, 14);

	public TuteurBlock() {
		super(Block.Properties.create(Material.PLANTS).doesNotBlockMovement().tickRandomly().hardnessAndResistance(0f, 0f).sound(SoundType.WOOD)
				.notSolid());
		setDefaultState(stateContainer.getBaseState().with(CROISE, false));
		setRegistryName("tuteur");
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(CROISE);
	}

	/** Pour la terre labouree, le tuteur compte comme une culture : elle ne se desseche pas en terre sous lui. */
	@Override
	public BlockState getPlant(IBlockReader w, BlockPos pos) {
		return w.getBlockState(pos);
	}

	@Override
	public net.minecraftforge.common.PlantType getPlantType(IBlockReader w, BlockPos pos) {
		return net.minecraftforge.common.PlantType.CROP;
	}

	@Override
	public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
		return FORME;
	}

	@Override
	public boolean isValidPosition(BlockState state, IWorldReader w, BlockPos pos) {
		return w.getBlockState(pos.down()).getBlock() instanceof FarmlandBlock;
	}

	@Override
	public BlockState updatePostPlacement(BlockState state, Direction dir, BlockState voisin, IWorld w, BlockPos pos, BlockPos posVoisin) {
		return dir == Direction.DOWN && !isValidPosition(state, w, pos) ? Blocks.AIR.getDefaultState()
				: super.updatePostPlacement(state, dir, voisin, w, pos, posVoisin);
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity joueur, Hand main, BlockRayTraceResult hit) {
		ItemStack tenu = joueur.getHeldItem(main);
		if (!state.get(CROISE) && tenu.getItem() == Agriculture.tuteurItem) {
			if (!w.isRemote) {
				w.setBlockState(pos, state.with(CROISE, true), 3);
				if (!joueur.abilities.isCreativeMode)
					tenu.shrink(1);
				w.playSound(null, pos, SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.BLOCKS, 1f, 1.2f);
			}
			return ActionResultType.func_233537_a_(w.isRemote);
		}
		if (state.get(CROISE) && tenu.isEmpty() && joueur.isSneaking()) {
			if (!w.isRemote) {
				w.setBlockState(pos, state.with(CROISE, false), 3);
				if (!joueur.inventory.addItemStackToInventory(new ItemStack(Agriculture.tuteurItem)))
					spawnAsEntity(w, pos, new ItemStack(Agriculture.tuteurItem));
			}
			return ActionResultType.func_233537_a_(w.isRemote);
		}
		return ActionResultType.PASS;
	}

	@Override
	public void randomTick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
		if (!state.get(CROISE) || r.nextFloat() > 0.4f)
			return;
		if (Croisements.essayer(w, pos, r))
			w.spawnParticle(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 10, 0.3, 0.2, 0.3, 0.02);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		if (Agriculture.tuteurItem == null)
			return Collections.emptyList();
		List<ItemStack> l = new ArrayList<>();
		l.add(new ItemStack(Agriculture.tuteurItem, state.get(CROISE) ? 2 : 1));
		return l;
	}
}
