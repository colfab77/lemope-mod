package net.mcreator.lemopemod.guilde;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.shapes.VoxelShapes;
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
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.List;

/**
 * Le coeur de l'hotel de ville : il fonde la cite du joueur et son territoire.
 * Se pose seulement dans Arcanum Mortem (la dimension du mod), une seule cite par joueur.
 * Clic droit : la fenetre de la cite (niveau, age, territoire, agrandir).
 */
public class HotelDeVilleBlock extends Block {
	public static final net.minecraft.state.DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	private static final VoxelShape FORME = VoxelShapes.or(Block.makeCuboidShape(0, 0, 0, 16, 4, 16), Block.makeCuboidShape(2, 4, 2, 14, 12, 14),
			Block.makeCuboidShape(1, 12, 1, 15, 15, 15));

	public HotelDeVilleBlock() {
		super(Block.Properties.create(Material.ROCK).hardnessAndResistance(6F, 1200F).sound(SoundType.STONE).notSolid().setLightLevel(s -> 9));
		setRegistryName("hotel_de_ville");
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockItemUseContext ctx) {
		return getDefaultState().with(FACING, ctx.getPlacementHorizontalFacing().getOpposite());
	}

	@Override
	public BlockState rotate(BlockState s, Rotation r) {
		return s.with(FACING, r.rotate(s.get(FACING)));
	}

	@Override
	public BlockState mirror(BlockState s, Mirror m) {
		return s.rotate(m.toRotation(s.get(FACING)));
	}

	@Override
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
		return FORME;
	}

	@Override
	public ActionResultType onBlockActivated(BlockState s, World w, BlockPos pos, PlayerEntity p, Hand main, BlockRayTraceResult hit) {
		if (!w.isRemote() && p instanceof ServerPlayerEntity)
			Territoires.ouvrir((ServerPlayerEntity) p, pos);
		return ActionResultType.func_233537_a_(w.isRemote());
	}

	/** Le bloc disparait (casse, explosion, commande) : la cite et son territoire aussi. */
	@Override
	public void onReplaced(BlockState s, World w, BlockPos pos, BlockState nouveau, boolean bouge) {
		if (!w.isRemote() && nouveau.getBlock() != this && w instanceof ServerWorld)
			Territoires.retirer((ServerWorld) w, pos);
		super.onReplaced(s, w, pos, nouveau, bouge);
	}

	@Override
	public void addInformation(ItemStack s, IBlockReader w, List<ITextComponent> l, ITooltipFlag f) {
		l.add(new StringTextComponent(TextFormatting.GOLD + "Le cœur de ta cité."));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Se pose dans Arcanum Mortem. Une cité par joueur."));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Il crée ton territoire : personne d'autre"));
		l.add(new StringTextComponent(TextFormatting.GRAY + "ne peut y casser ni y poser de blocs."));
	}
}
