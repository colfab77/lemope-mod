package net.mcreator.lemopemod.cuisine;

import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.Direction;
import net.minecraft.util.Rotation;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.state.StateContainer;
import net.minecraft.state.IntegerProperty;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.agriculture.Recettes;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;

/**
 * Buche de culture (buche + fumier) : clic droit avec un champignon pour l'ensemencer. A l'ombre (lumiere 12 ou moins),
 * les champignons poussent en 2 stades ; clic droit quand ils sont grands pour les cueillir (2 a 4), ils repoussent.
 * Du fumier fait gagner un stade.
 */
public class BucheCultureBlock extends Block {
	/** 0 = pas ensemencee, sinon numero du champignon + 1. */
	public static final IntegerProperty TYPE = IntegerProperty.create("type", 0, 6);
	public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 2);
	/** Sens de la buche couchee, selon le regard du joueur (comme une buche). */
	public static final EnumProperty<Direction.Axis> AXE = BlockStateProperties.HORIZONTAL_AXIS;
	private static final VoxelShape FORME = Block.makeCuboidShape(0, 0, 2, 16, 12, 14), FORME_Z = Block.makeCuboidShape(2, 0, 0, 14, 12, 16);

	public BucheCultureBlock() {
		super(Block.Properties.create(Material.WOOD).hardnessAndResistance(1.5f).sound(SoundType.WOOD).tickRandomly().notSolid());
		setDefaultState(stateContainer.getBaseState().with(TYPE, 0).with(AGE, 0).with(AXE, Direction.Axis.X));
		setRegistryName("buche_culture");
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(TYPE, AGE, AXE);
	}

	/** Le bout de la buche fait face au joueur quand il la pose. */
	@Override
	public BlockState getStateForPlacement(BlockItemUseContext ctx) {
		return getDefaultState().with(AXE, ctx.getPlacementHorizontalFacing().getAxis());
	}

	@Override
	public BlockState rotate(BlockState s, Rotation rot) {
		return rot == Rotation.CLOCKWISE_90 || rot == Rotation.COUNTERCLOCKWISE_90
				? s.with(AXE, s.get(AXE) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X)
				: s;
	}

	@Override
	public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
		return state.get(AXE) == Direction.Axis.X ? FORME : FORME_Z;
	}

	public static Champignon champignon(BlockState s) {
		int t = s.get(TYPE);
		return t == 0 ? null : Champignon.values()[t - 1];
	}

	private static boolean ombre(World w, BlockPos pos) {
		return w.getLightSubtracted(pos.up(), 0) <= 12;
	}

	@Override
	public void randomTick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
		if (state.get(TYPE) == 0 || state.get(AGE) >= 2 || !ombre(w, pos) || r.nextInt(3) != 0)
			return;
		w.setBlockState(pos, state.with(AGE, state.get(AGE) + 1), 2);
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		ItemStack tenu = j.getHeldItem(main);
		Champignon c = Champignon.de(tenu.getItem());
		Champignon dessus = champignon(state);
		if (dessus == null) {
			if (c == null || !c.cultivable()) {
				if (!w.isRemote && main == Hand.MAIN_HAND)
					j.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Clic droit avec un champignon pour ensemencer la bûche (à l'ombre)."), true);
				return ActionResultType.func_233537_a_(w.isRemote);
			}
			if (!w.isRemote) {
				w.setBlockState(pos, state.with(TYPE, c.ordinal() + 1).with(AGE, 0), 3);
				if (!j.abilities.isCreativeMode)
					tenu.shrink(1);
				w.playSound(null, pos, SoundEvents.BLOCK_FUNGUS_PLACE, SoundCategory.BLOCKS, 1f, 1f);
			}
			return ActionResultType.func_233537_a_(w.isRemote);
		}
		if (state.get(AGE) >= 2) {
			if (!w.isRemote) {
				spawnAsEntity(w, pos.up(), new ItemStack(dessus.objet(), 2 + w.rand.nextInt(3)));
				w.setBlockState(pos, state.with(AGE, 0), 3);
				w.playSound(null, pos, SoundEvents.BLOCK_FUNGUS_BREAK, SoundCategory.BLOCKS, 1f, 1f);
			}
			return ActionResultType.func_233537_a_(w.isRemote);
		}
		if (!tenu.isEmpty() && tenu.getItem() == Recettes.item("fumier")) {
			if (!w.isRemote) {
				w.setBlockState(pos, state.with(AGE, state.get(AGE) + 1), 3);
				if (!j.abilities.isCreativeMode)
					tenu.shrink(1);
				((ServerWorld) w).spawnParticle(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 6, 0.3, 0.2, 0.3, 0);
			}
			return ActionResultType.func_233537_a_(w.isRemote);
		}
		if (!w.isRemote && main == Hand.MAIN_HAND)
			j.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + dessus.nom + " : " + (ombre(w, pos) ? "ça pousse..." : TextFormatting.RED
					+ "trop de lumière, mets la bûche à l'ombre") + TextFormatting.GRAY + " (du fumier accélère)."), true);
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		List<ItemStack> l = new ArrayList<>();
		l.add(new ItemStack(this));
		Champignon c = champignon(state);
		if (c != null)
			l.add(new ItemStack(c.objet(), 1 + state.get(AGE)));
		return l;
	}
}
