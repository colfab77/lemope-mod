package net.mcreator.lemopemod.aliments;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootContext;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.List;

/**
 * Plat pose qui se mange en 4 parts, comme le gateau de Minecraft.
 * Chaque clic droit mange une part (si on a faim) ; le modele change a chaque part.
 * Casse entier, il se ramasse ; entame, il est perdu.
 */
public class BlocAliment extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	public static final IntegerProperty PARTS = IntegerProperty.create("parts_mangees", 0, 3);

	private final int faim;
	private final float saturation;
	private final boolean rendBol;
	private final VoxelShape forme;

	public BlocAliment(String nom, SoundType son, int faim, float saturation, boolean rendBol, double x1, double z1, double x2, double h,
			double z2) {
		super(Block.Properties.create(Material.CAKE).sound(son).hardnessAndResistance(0.4f, 1f).notSolid().setOpaque((bs, br, bp) -> false));
		this.faim = faim;
		this.saturation = saturation;
		this.rendBol = rendBol;
		this.forme = makeCuboidShape(x1, 0, z1, x2, h, z2);
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH).with(PARTS, 0));
		setRegistryName(nom);
	}

	@Override
	public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext context) {
		return forme;
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state, IBlockReader reader, BlockPos pos) {
		return true;
	}

	@Override
	public int getOpacity(BlockState state, IBlockReader worldIn, BlockPos pos) {
		return 0;
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> builder) {
		builder.add(FACING, PARTS);
	}

	@Override
	public BlockState getStateForPlacement(BlockItemUseContext context) {
		return getDefaultState().with(FACING, context.getPlacementHorizontalFacing().getOpposite());
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rot) {
		return state.with(FACING, rot.rotate(state.get(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirrorIn) {
		return state.rotate(mirrorIn.toRotation(state.get(FACING)));
	}

	/** Le plat doit reposer sur quelque chose de solide. */
	@Override
	public boolean isValidPosition(BlockState state, IWorldReader world, BlockPos pos) {
		return world.getBlockState(pos.down()).getMaterial().isSolid();
	}

	@Override
	public BlockState updatePostPlacement(BlockState state, Direction facing, BlockState facingState, IWorld world, BlockPos pos,
			BlockPos facingPos) {
		return facing == Direction.DOWN && !state.isValidPosition(world, pos) ? net.minecraft.block.Blocks.AIR.getDefaultState()
				: super.updatePostPlacement(state, facing, facingState, world, pos, facingPos);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		if (state.get(PARTS) == 0)
			return Collections.singletonList(new ItemStack(this, 1));
		return Collections.emptyList();
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World world, BlockPos pos, PlayerEntity joueur, Hand main, BlockRayTraceResult hit) {
		if (!joueur.canEat(false))
			return ActionResultType.PASS;
		if (!world.isRemote) {
			joueur.getFoodStats().addStats(faim, saturation);
			bonus(joueur);
			world.playSound(null, pos, SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.PLAYERS, 0.8f, 0.9f + world.rand.nextFloat() * 0.2f);
			int parts = state.get(PARTS);
			if (parts < 3) {
				world.setBlockState(pos, state.with(PARTS, parts + 1), 3);
			} else {
				world.removeBlock(pos, false);
				if (rendBol && !joueur.inventory.addItemStackToInventory(new ItemStack(Items.BOWL)))
					joueur.dropItem(new ItemStack(Items.BOWL), false);
			}
		}
		return ActionResultType.func_233537_a_(world.isRemote);
	}

	/** Effet en plus quand on mange une part (a redefinir si besoin). */
	protected void bonus(PlayerEntity joueur) {
	}

	@Override
	public boolean hasComparatorInputOverride(BlockState state) {
		return true;
	}

	@Override
	public int getComparatorInputOverride(BlockState state, World world, BlockPos pos) {
		return (4 - state.get(PARTS)) * 2;
	}
}
