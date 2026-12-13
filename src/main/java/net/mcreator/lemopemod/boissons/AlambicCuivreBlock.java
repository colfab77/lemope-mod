package net.mcreator.lemopemod.boissons;

import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.Capability;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.IIntArray;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.state.StateContainer;
import net.minecraft.state.DirectionProperty;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.agriculture.Recettes;

import javax.annotation.Nullable;

import java.util.List;
import java.util.ArrayList;

/**
 * Alambic de cuivre (grand, different de l'alambic d'herboriste) : sur un feu, il chauffe une boisson fermentee et en tire un alcool fort.
 * Vin ou cidre -> eau-de-vie ; mout de racine -> alcool de racine ; biere des profondeurs -> whisky ; eau-de-vie + cendre de dragon -> feu de dragon.
 */
public class AlambicCuivreBlock extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	public static final int DUREE = 600;
	private static final VoxelShape FORME = Block.makeCuboidShape(1, 0, 1, 15, 16, 15);

	public AlambicCuivreBlock() {
		super(Block.Properties.create(Material.IRON).hardnessAndResistance(3f).sound(SoundType.METAL).notSolid());
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
		setRegistryName("alambic_cuivre");
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING);
	}

	@Nullable
	@Override
	public BlockState getStateForPlacement(BlockItemUseContext ctx) {
		if (!ctx.getWorld().isAirBlock(ctx.getPos().up()))
			return null; // il est grand : il faut de la place au-dessus
		return getDefaultState().with(FACING, ctx.getPlacementHorizontalFacing().getOpposite());
	}

	@Override
	public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
		return FORME;
	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(BlockState state, IBlockReader world) {
		return new TE();
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		if (!w.isRemote && j instanceof ServerPlayerEntity && w.getTileEntity(pos) instanceof TE)
			LemopeMenu.open((ServerPlayerEntity) j, new StringTextComponent("Alambic de cuivre"), pos, Boissons.AlambicMenu::new);
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	@Override
	public void onReplaced(BlockState state, World w, BlockPos pos, BlockState nouveau, boolean moving) {
		if (state.getBlock() != nouveau.getBlock()) {
			TileEntity t = w.getTileEntity(pos);
			if (t instanceof TE)
				for (int i = 0; i < 3; i++)
					InventoryHelper.spawnItemStack(w, pos.getX(), pos.getY(), pos.getZ(), ((TE) t).inv.getStackInSlot(i));
		}
		super.onReplaced(state, w, pos, nouveau, moving);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		List<ItemStack> l = new ArrayList<>();
		l.add(new ItemStack(this));
		return l;
	}

	/** Cases : 0 boisson a distiller, 1 additif, 2 sortie. */
	public static class TE extends TileEntity implements ITickableTileEntity {
		public static final int ENTREE = 0, ADDITIF = 1, SORTIE = 2;
		public int progres;
		public final ItemStackHandler inv = new ItemStackHandler(3) {
			@Override
			protected void onContentsChanged(int slot) {
				markDirty();
			}
		};
		private final LazyOptional<IItemHandler> cap = LazyOptional.of(() -> inv);
		public final IIntArray data = new IIntArray() {
			@Override
			public int get(int i) {
				return i == 0 ? progres : i == 1 ? DUREE : world != null && Recettes.chaud(world, pos) ? 1 : 0;
			}

			@Override
			public void set(int i, int v) {
			}

			@Override
			public int size() {
				return 3;
			}
		};

		public TE() {
			super(Boissons.alambicTE);
		}

		@Override
		public void tick() {
			if (world == null || world.isRemote)
				return;
			String r = Brassage.alambic(inv.getStackInSlot(ENTREE), inv.getStackInSlot(ADDITIF));
			Item sortie = r == null ? null : Brassage.item(r);
			if (sortie == null || !Recettes.chaud(world, pos) || !inv.insertItem(SORTIE, new ItemStack(sortie), true).isEmpty()) {
				if (progres > 0) {
					progres = 0;
					markDirty();
				}
				return;
			}
			progres += Recettes.rapide(world, pos) ? 2 : 1;
			if (progres % 40 < 2)
				((ServerWorld) world).spawnParticle(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.8, pos.getZ() + 0.5, 1, 0.05, 0.05, 0.05, 0.01);
			if (progres >= DUREE) {
				progres = 0;
				inv.extractItem(ENTREE, 1, false);
				if (!inv.getStackInSlot(ADDITIF).isEmpty())
					inv.extractItem(ADDITIF, 1, false);
				inv.insertItem(SORTIE, new ItemStack(sortie), false);
				world.playSound(null, pos, SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.BLOCKS, 0.7f, 1f);
			}
			markDirty();
		}

		@Override
		public void read(BlockState state, CompoundNBT n) {
			super.read(state, n);
			inv.deserializeNBT(n.getCompound("inv"));
			progres = n.getInt("progres");
		}

		@Override
		public CompoundNBT write(CompoundNBT n) {
			super.write(n);
			n.put("inv", inv.serializeNBT());
			n.putInt("progres", progres);
			return n;
		}

		@Override
		public <T> LazyOptional<T> getCapability(Capability<T> c, @Nullable Direction side) {
			if (c == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
				return cap.cast();
			return super.getCapability(c, side);
		}

		@Override
		public void remove() {
			super.remove();
			cap.invalidate();
		}
	}
}
