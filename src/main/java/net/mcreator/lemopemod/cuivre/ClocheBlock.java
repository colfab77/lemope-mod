package net.mcreator.lemopemod.cuivre;

import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.state.StateContainer;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.BooleanProperty;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.List;
import java.util.Collections;

/** Cloche de cuivre : sonne l'alerte (clic droit ou redstone), les monstres a 32 blocs brillent 15 secondes. */
public class ClocheBlock extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	public static final BooleanProperty POWERED = BooleanProperty.create("powered");
	private static final VoxelShape FORME = Block.makeCuboidShape(2, 0, 4, 14, 16, 12);
	private static final VoxelShape FORME_X = Block.makeCuboidShape(4, 0, 2, 12, 16, 14);

	public ClocheBlock() {
		super(Block.Properties.create(Material.IRON).hardnessAndResistance(3f, 6f).sound(SoundType.ANVIL).notSolid());
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH).with(POWERED, false));
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING, POWERED);
	}

	@Override
	public BlockState getStateForPlacement(BlockItemUseContext c) {
		return getDefaultState().with(FACING, c.getPlacementHorizontalFacing().getOpposite());
	}

	@Override
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos pos, ISelectionContext c) {
		return s.get(FACING).getAxis() == Direction.Axis.X ? FORME_X : FORME;
	}

	void sonner(World w, BlockPos pos) {
		w.playSound(null, pos, SoundEvents.BLOCK_BELL_USE, SoundCategory.BLOCKS, 2f, 1.25f);
		if (w.isRemote)
			return;
		for (LivingEntity e : w.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(pos).grow(32)))
			if (net.mcreator.lemopemod.village.Alerte.menace(e))
				e.addPotionEffect(new EffectInstance(Effects.GLOWING, 300, 0, false, false));
	}

	@Override
	public ActionResultType onBlockActivated(BlockState s, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		if (!w.isRemote)
			sonner(w, pos);
		return ActionResultType.SUCCESS;
	}

	@Override
	public void neighborChanged(BlockState s, World w, BlockPos pos, Block b, BlockPos from, boolean moving) {
		boolean p = w.isBlockPowered(pos);
		if (p != s.get(POWERED)) {
			if (p)
				sonner(w, pos);
			w.setBlockState(pos, s.with(POWERED, p), 3);
		}
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		return Collections.singletonList(new ItemStack(this));
	}
}
