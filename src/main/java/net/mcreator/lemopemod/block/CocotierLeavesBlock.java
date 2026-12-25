
package net.mcreator.lemopemod.block;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Rotation;
import net.minecraft.util.Mirror;
import net.minecraft.util.Direction;
import net.minecraft.state.StateContainer;
import net.minecraft.state.DirectionProperty;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.BlockItem;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.List;
import java.util.Collections;

@Lemopemodv2ModElements.ModElement.Tag
public class CocotierLeavesBlock extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:cocotier_leaves")
	public static final Block block = null;

	public CocotierLeavesBlock(Lemopemodv2ModElements instance) {
		super(instance, 51);
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> new CustomBlock());
		elements.items.add(
				() -> new BlockItem(block, new Item.Properties().group(TributdestortuetabsItemGroup.tab)).setRegistryName(block.getRegistryName()));
	}

	@Override
	@net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
	public void clientLoad(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
		net.minecraft.client.renderer.RenderTypeLookup.setRenderLayer(block, net.minecraft.client.renderer.RenderType.getCutoutMipped());
	}

	public static class CustomBlock extends Block {
		public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
		/** Posee par un joueur : elle ne tombe pas quand on abat l'arbre. */
		public static final net.minecraft.state.BooleanProperty POSEE = net.minecraft.state.BooleanProperty.create("posee");

		public CustomBlock() {
			super(Block.Properties.create(Material.LEAVES).sound(SoundType.PLANT).hardnessAndResistance(0.2f, 0.2f).setLightLevel(s -> 0).notSolid());
			this.setDefaultState(this.stateContainer.getBaseState().with(FACING, Direction.NORTH).with(POSEE, false));
			setRegistryName("cocotier_leaves");
		}

		@Override
		public int getOpacity(BlockState state, IBlockReader worldIn, BlockPos pos) {
			return 1;
		}

		@Override
		protected void fillStateContainer(StateContainer.Builder<Block, BlockState> builder) {
			builder.add(FACING, POSEE);
		}

		@Override
		public BlockState getStateForPlacement(BlockItemUseContext context) {
			return this.getDefaultState().with(FACING, context.getPlacementHorizontalFacing().getOpposite()).with(POSEE, true);
		}

		public BlockState rotate(BlockState state, Rotation rot) {
			return state.with(FACING, rot.rotate(state.get(FACING)));
		}

		public BlockState mirror(BlockState state, Mirror mirrorIn) {
			return state.rotate(mirrorIn.toRotation(state.get(FACING)));
		}

		@Override
		public int getFlammability(BlockState state, IBlockReader world, BlockPos pos, Direction face) {
			return 30;
		}

		@Override
		public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
			// comme les feuilles de Minecraft : entiere aux cisailles, sinon parfois une pousse de palmier
			ItemStack outil = builder.get(net.minecraft.loot.LootParameters.TOOL);
			if (state.get(POSEE) || outil != null && outil.getItem() == net.minecraft.item.Items.SHEARS)
				return Collections.singletonList(new ItemStack(this, 1));
			return builder.getWorld().rand.nextInt(20) == 0 ? Collections.singletonList(new ItemStack(PoussepalmierBlock.block)) : Collections.emptyList();
		}
	}
}
