package net.mcreator.lemopemod.village;

import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.StateContainer;
import net.minecraft.state.BooleanProperty;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.itemgroup.Onglets;
import net.mcreator.lemopemod.guilde.Territoires;

import javax.annotation.Nullable;

import java.util.List;

/** La lampe des rues. Dans une cite, le Veilleur l'allume le soir et l'eteint le matin ; partout, un clic droit fait pareil. */
public class Reverbere extends Block {
	public static final BooleanProperty ALLUME = BlockStateProperties.LIT;
	private static final VoxelShape FORME = VoxelShapes.or(Block.makeCuboidShape(4, 0, 4, 12, 11, 12), Block.makeCuboidShape(2.5, 11, 2.5, 13.5, 16, 13.5));

	public Reverbere() {
		super(Block.Properties.create(Material.IRON).hardnessAndResistance(1.5f, 6f).sound(SoundType.LANTERN).setLightLevel(s -> s.get(ALLUME) ? 15 : 0).notSolid());
		setRegistryName("reverbere");
		setDefaultState(getStateContainer().getBaseState().with(ALLUME, true));
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(ALLUME);
	}

	@Override
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext c) {
		return FORME;
	}

	static void regler(World w, BlockPos p, BlockState s, boolean allume) {
		w.setBlockState(p, s.with(ALLUME, allume), 3);
		w.playSound(null, p, allume ? SoundEvents.ITEM_FLINTANDSTEEL_USE : SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, allume ? 0.6F : 0.25F, allume ? 1 : 1.6F);
	}

	@Override
	public ActionResultType onBlockActivated(BlockState s, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult r) {
		if (!w.isRemote)
			regler(w, pos, s, !s.get(ALLUME));
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	/** Pose par un joueur dans une cite : le Veilleur s'en occupera aussi. */
	@Override
	public void onBlockPlacedBy(World w, BlockPos pos, BlockState s, @Nullable LivingEntity qui, ItemStack pile) {
		super.onBlockPlacedBy(w, pos, s, qui, pile);
		Territoires.Cite c = w.isRemote ? null : Territoires.citeA(w, pos);
		if (c != null) {
			c.registre.rues.ajouter(pos);
			Territoires.garder(w.getServer());
		}
	}

	public static class Objet extends BlockItem {
		public Objet(Block b) {
			super(b, new Item.Properties().group(Onglets.AVENTURE));
			setRegistryName(b.getRegistryName());
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			t.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : allumer ou éteindre."));
			t.add(new StringTextComponent(TextFormatting.GRAY + "Dans ta cité, le Veilleur s'en charge."));
		}
	}
}
