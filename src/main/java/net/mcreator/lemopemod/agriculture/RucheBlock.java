package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.state.StateContainer;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.DirectionProperty;
import net.minecraft.loot.LootContext;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.ui.LemopeMenu;

import java.util.List;
import java.util.Collections;

/**
 * Ruche d'herboriste : on y installe une colonie d'insectes (reine + male) attrapes au filet.
 * Clic droit : la fenetre de la ruche (colonie, cadres, produits et ce qui va ou ne va pas).
 */
public class RucheBlock extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	public static final IntegerProperty MIEL = IntegerProperty.create("miel", 0, 5);

	public RucheBlock() {
		this("ruche_herboriste", Block.Properties.create(Material.WOOD).hardnessAndResistance(0.6f).sound(SoundType.WOOD));
	}

	protected RucheBlock(String nom, Block.Properties p) {
		super(p);
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH).with(MIEL, 0));
		setRegistryName(nom);
	}

	/** Le titre de la fenetre. */
	public String titre() {
		return "Ruche";
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING, MIEL);
	}

	@Override
	public BlockState getStateForPlacement(BlockItemUseContext ctx) {
		return getDefaultState().with(FACING, ctx.getPlacementHorizontalFacing().getOpposite());
	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(BlockState state, IBlockReader world) {
		return new RucheTE();
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		if (!w.isRemote && j instanceof ServerPlayerEntity && w.getTileEntity(pos) instanceof RucheTE)
			LemopeMenu.open((ServerPlayerEntity) j, new StringTextComponent(titre()), pos, Apiculture.RucheMenu::new);
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	@Override
	public void onReplaced(BlockState state, World w, BlockPos pos, BlockState nouveau, boolean moving) {
		if (state.getBlock() != nouveau.getBlock()) {
			TileEntity t = w.getTileEntity(pos);
			if (t instanceof RucheTE) {
				RucheTE te = (RucheTE) t;
				for (int i = 0; i < RucheTE.TAILLE; i++)
					InventoryHelper.spawnItemStack(w, pos.getX(), pos.getY(), pos.getZ(), te.inv.getStackInSlot(i));
			}
		}
		super.onReplaced(state, w, pos, nouveau, moving);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		return Collections.singletonList(new ItemStack(this));
	}
}
