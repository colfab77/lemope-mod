package net.mcreator.lemopemod.stockage;

import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.Capability;

import net.minecraft.world.storage.WorldSavedData;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.state.StateContainer;
import net.minecraft.state.DirectionProperty;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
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
import net.mcreator.lemopemod.cuisine.Conservation;

import javax.annotation.Nullable;

import java.util.List;
import java.util.ArrayList;

/**
 * Coffres ameliores (cuivre 36, fer 54, or 81, mithril 108 : resiste aux explosions), coffre de guilde (le meme contenu
 * dans tous les coffres de guilde du monde) et garde-manger (la nourriture n'y rassit pas). Tous ont un tri au clic molette.
 */
public class CoffreBlock extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	public final Coffre coffre;

	public CoffreBlock(Coffre c) {
		super(Block.Properties.create(c == Coffre.GARDE_MANGER || c == Coffre.GUILDE ? Material.WOOD : Material.IRON)
				.hardnessAndResistance(c == Coffre.MITHRIL ? 8f : 3f, c == Coffre.MITHRIL ? 3600000f : 6f)
				.sound(c == Coffre.GARDE_MANGER || c == Coffre.GUILDE ? SoundType.WOOD : SoundType.METAL));
		this.coffre = c;
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
		setRegistryName(c.id);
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
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(BlockState state, IBlockReader world) {
		return new TE(coffre);
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		if (j.getHeldItem(main).getItem() instanceof KitCoffreItem)
			return ActionResultType.PASS; // le kit s'en occupe
		if (!w.isRemote && j instanceof ServerPlayerEntity && w.getTileEntity(pos) instanceof TE) {
			LemopeMenu.open((ServerPlayerEntity) j, new StringTextComponent(coffre.nom), pos, Stockage.CoffreMenu::new);
			w.playSound(null, pos, coffre == Coffre.GARDE_MANGER || coffre == Coffre.GUILDE ? SoundEvents.BLOCK_BARREL_OPEN : SoundEvents.BLOCK_CHEST_OPEN,
					SoundCategory.BLOCKS, 0.5f, 1f);
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	@Override
	public void onReplaced(BlockState state, World w, BlockPos pos, BlockState nouveau, boolean moving) {
		if (state.getBlock() != nouveau.getBlock() && !(nouveau.getBlock() instanceof CoffreBlock) && coffre != Coffre.GUILDE) {
			TileEntity t = w.getTileEntity(pos);
			if (t instanceof TE) {
				ItemStackHandler inv = ((TE) t).inv;
				for (int i = 0; i < inv.getSlots(); i++)
					InventoryHelper.spawnItemStack(w, pos.getX(), pos.getY(), pos.getZ(), inv.getStackInSlot(i));
			}
		}
		super.onReplaced(state, w, pos, nouveau, moving);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		List<ItemStack> l = new ArrayList<>();
		l.add(new ItemStack(this));
		return l;
	}

	public static class TE extends TileEntity implements ITickableTileEntity {
		public Coffre coffre;
		public ItemStackHandler inv;
		private final LazyOptional<IItemHandlerModifiable> cap = LazyOptional.of(() -> new IItemHandlerModifiable() {
			@Override
			public void setStackInSlot(int slot, ItemStack s) {
				poignee().setStackInSlot(slot, s);
			}

			@Override
			public int getSlots() {
				return poignee().getSlots();
			}

			@Override
			public ItemStack getStackInSlot(int slot) {
				return poignee().getStackInSlot(slot);
			}

			@Override
			public ItemStack insertItem(int slot, ItemStack s, boolean simuler) {
				return poignee().insertItem(slot, s, simuler);
			}

			@Override
			public ItemStack extractItem(int slot, int n, boolean simuler) {
				return poignee().extractItem(slot, n, simuler);
			}

			@Override
			public int getSlotLimit(int slot) {
				return poignee().getSlotLimit(slot);
			}

			@Override
			public boolean isItemValid(int slot, ItemStack s) {
				return poignee().isItemValid(slot, s);
			}
		});

		public TE() {
			this(Coffre.CUIVRE);
		}

		public TE(Coffre c) {
			super(Stockage.coffreTE);
			this.coffre = c;
			this.inv = nouveau(c.taille);
		}

		private ItemStackHandler nouveau(int n) {
			return new ItemStackHandler(n) {
				@Override
				protected void onContentsChanged(int slot) {
					markDirty();
				}
			};
		}

		/** Le vrai inventaire : pour le coffre de guilde, celui partage par tout le monde. */
		public IItemHandlerModifiable poignee() {
			if (coffre == Coffre.GUILDE && world instanceof ServerWorld)
				return Guilde.get((ServerWorld) world).inv;
			return inv;
		}

		@Override
		public void tick() {
			if (coffre != Coffre.GARDE_MANGER || world == null || world.isRemote || world.getGameTime() % 200 != 0)
				return;
			for (int i = 0; i < inv.getSlots(); i++)
				Conservation.rafraichir(inv.getStackInSlot(i), world);
		}

		@Override
		public void read(BlockState state, CompoundNBT n) {
			super.read(state, n);
			if (state != null && state.getBlock() instanceof CoffreBlock)
				coffre = ((CoffreBlock) state.getBlock()).coffre;
			inv = nouveau(coffre.taille);
			inv.deserializeNBT(n.getCompound("inv"));
		}

		@Override
		public CompoundNBT write(CompoundNBT n) {
			super.write(n);
			n.put("inv", inv.serializeNBT());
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

	/** Le contenu commun a tous les coffres de guilde (sauve avec le monde). */
	public static class Guilde extends WorldSavedData {
		public final ItemStackHandler inv = new ItemStackHandler(Coffre.GUILDE.taille) {
			@Override
			protected void onContentsChanged(int slot) {
				markDirty();
			}
		};

		public Guilde() {
			super("lemope_coffre_guilde");
		}

		public static Guilde get(ServerWorld w) {
			return w.getServer().getWorld(World.OVERWORLD).getSavedData().getOrCreate(Guilde::new, "lemope_coffre_guilde");
		}

		@Override
		public void read(CompoundNBT n) {
			inv.deserializeNBT(n.getCompound("inv"));
		}

		@Override
		public CompoundNBT write(CompoundNBT n) {
			n.put("inv", inv.serializeNBT());
			return n;
		}
	}
}
