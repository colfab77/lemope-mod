package net.mcreator.lemopemod.confort;

import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.StateContainer;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.BooleanProperty;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.FluidState;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.IWaterLoggable;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Random;

/** La pierre tombale (voir {@link Tombe}) : incassable, ne s'ouvre que pour son mort, et disparait une fois videe. */
public class TombeBlock extends Block implements IWaterLoggable {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	private static final VoxelShape SOCLE = makeCuboidShape(1, 0, 1, 15, 3, 15);
	private static final VoxelShape NORD = VoxelShapes.or(SOCLE, makeCuboidShape(2, 2, 10, 14, 15, 13));
	private static final VoxelShape SUD = VoxelShapes.or(SOCLE, makeCuboidShape(2, 2, 3, 14, 15, 6));
	private static final VoxelShape OUEST = VoxelShapes.or(SOCLE, makeCuboidShape(10, 2, 2, 13, 15, 14));
	private static final VoxelShape EST = VoxelShapes.or(SOCLE, makeCuboidShape(3, 2, 2, 6, 15, 14));

	public TombeBlock() {
		super(Block.Properties.create(Material.ROCK).sound(SoundType.STONE).hardnessAndResistance(-1f, 3600000f).noDrops().notSolid());
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH).with(WATERLOGGED, false));
		setRegistryName("tombe");
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING, WATERLOGGED);
	}

	@Override
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext c) {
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
	public FluidState getFluidState(BlockState s) {
		return s.get(WATERLOGGED) ? Fluids.WATER.getStillFluidState(false) : super.getFluidState(s);
	}

	@Override
	public BlockState updatePostPlacement(BlockState s, Direction d, BlockState voisin, IWorld w, BlockPos p, BlockPos q) {
		if (s.get(WATERLOGGED))
			w.getPendingFluidTicks().scheduleTick(p, Fluids.WATER, Fluids.WATER.getTickRate(w));
		return super.updatePostPlacement(s, d, voisin, w, p, q);
	}

	/** Ni l'Ender Dragon ni le Wither ne l'emportent. */
	@Override
	public boolean canEntityDestroy(BlockState s, IBlockReader w, BlockPos p, Entity e) {
		return false;
	}

	@Override
	public boolean hasTileEntity(BlockState s) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(BlockState s, IBlockReader w) {
		return new TombeTE();
	}

	@Override
	public ActionResultType onBlockActivated(BlockState s, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult r) {
		TileEntity t = w.getTileEntity(pos);
		if (!w.isRemote && main == Hand.MAIN_HAND && j instanceof ServerPlayerEntity && !j.isSpectator() && t instanceof TombeTE) {
			TombeTE tombe = (TombeTE) t;
			if (tombe.estA(j))
				tombe.rendre((ServerPlayerEntity) j);
			else
				j.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Ici repose " + tombe.nom + ". Seul " + tombe.nom + " peut ouvrir sa tombe."), true);
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	/** Si la tombe disparait autrement (joueur en creatif, commande), ce qu'elle garde tombe au sol. */
	@Override
	public void onReplaced(BlockState s, World w, BlockPos pos, BlockState nouveau, boolean moving) {
		if (s.getBlock() != nouveau.getBlock()) {
			TileEntity t = w.getTileEntity(pos);
			if (t instanceof TombeTE)
				((TombeTE) t).repandre();
			Tombe.Registre.retirer(w, pos);
		}
		super.onReplaced(s, w, pos, nouveau, moving);
	}

	/** De petites ames bleues au-dessus de la stele (pas devant l'inscription), pour la reperer de loin. */
	@Override
	public void animateTick(BlockState s, World w, BlockPos p, Random r) {
		if (r.nextInt(4) == 0)
			w.addParticle(ParticleTypes.SOUL_FIRE_FLAME, p.getX() + 0.15 + r.nextDouble() * 0.7, p.getY() + 0.95 + r.nextDouble() * 0.3,
					p.getZ() + 0.15 + r.nextDouble() * 0.7, 0, 0.02, 0);
	}
}
