package net.mcreator.lemopemod.village;

import net.minecraftforge.items.ItemStackHandler;

import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.state.StateContainer;
import net.minecraft.state.DirectionProperty;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.BlockItem;
import net.minecraft.inventory.container.Slot;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.itemgroup.Onglets;

import javax.annotation.Nullable;

import java.util.List;

/**
 * La boite du relais, a poser n'importe ou dans sa cite. Les cinq premieres cases sont des demandes (un modele, rien n'est pris) : le Lievre
 * garde la boite remplie de ces objets. Tout le reste de ce qu'on y met, il l'emporte a l'entrepot.
 */
public class BoiteRelais extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	public static final int DEMANDES = 5, CASES = 18;
	private static final VoxelShape FORME = VoxelShapes.or(Block.makeCuboidShape(5, 0, 5, 11, 6, 11), Block.makeCuboidShape(2.5, 6, 2.5, 13.5, 16, 13.5));

	public BoiteRelais() {
		super(Block.Properties.create(Material.WOOD).hardnessAndResistance(2f, 6f).sound(SoundType.WOOD).notSolid());
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
		setRegistryName("boite_relais");
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockItemUseContext c) {
		return getDefaultState().with(FACING, c.getPlacementHorizontalFacing().getOpposite());
	}

	@Override
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext c) {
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
		if (!w.isRemote && j instanceof ServerPlayerEntity && w.getTileEntity(pos) instanceof TE) {
			LemopeMenu.open((ServerPlayerEntity) j, new StringTextComponent("Boîte du relais"), pos, Menu::new);
			w.playSound(null, pos, SoundEvents.BLOCK_BARREL_OPEN, SoundCategory.BLOCKS, 0.5f, 1.4f);
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	@Override
	public void onReplaced(BlockState state, World w, BlockPos pos, BlockState nouveau, boolean moving) {
		if (state.getBlock() != nouveau.getBlock() && w.getTileEntity(pos) instanceof TE) {
			ItemStackHandler inv = ((TE) w.getTileEntity(pos)).inv;
			for (int i = DEMANDES; i < inv.getSlots(); i++) {
				ItemStack s = inv.getStackInSlot(i);
				inv.setStackInSlot(i, ItemStack.EMPTY);
				if (!w.isRemote)
					InventoryHelper.spawnItemStack(w, pos.getX(), pos.getY(), pos.getZ(), s);
			}
		}
		super.onReplaced(state, w, pos, nouveau, moving);
	}

	public static class TE extends TileEntity {
		final ItemStackHandler inv = new ItemStackHandler(DEMANDES + CASES) {
			@Override
			protected void onContentsChanged(int slot) {
				markDirty();
			}
		};

		public TE() {
			super(VillageModule.boiteTE);
		}

		static boolean pareil(ItemStack a, ItemStack b) {
			return ItemStack.areItemsEqual(a, b) && ItemStack.areItemStackTagsEqual(a, b);
		}

		private int demande(ItemStack s) {
			int n = 0;
			for (int i = 0; i < DEMANDES; i++)
				if (pareil(inv.getStackInSlot(i), s))
					n += inv.getStackInSlot(i).getCount();
			return n;
		}

		private int present(ItemStack s) {
			int n = 0;
			for (int i = DEMANDES; i < inv.getSlots(); i++)
				if (pareil(inv.getStackInSlot(i), s))
					n += inv.getStackInSlot(i).getCount();
			return n;
		}

		/** Ce qu'il manque : un modele et combien. Vide si tout y est. */
		ItemStack manque(int depuis) {
			for (int k = 0; k < DEMANDES; k++) {
				ItemStack s = inv.getStackInSlot((k + depuis) % DEMANDES);
				int n = s.isEmpty() ? 0 : demande(s) - present(s);
				if (n > 0) {
					ItemStack r = s.copy();
					r.setCount(Math.min(n, s.getMaxStackSize()));
					return r;
				}
			}
			return ItemStack.EMPTY;
		}

		boolean aEnvoyer() {
			for (int i = DEMANDES; i < inv.getSlots(); i++)
				if (!inv.getStackInSlot(i).isEmpty() && demande(inv.getStackInSlot(i)) == 0)
					return true;
			return false;
		}

		/** Enleve de la boite ce qui n'est pas demande. */
		ItemStack prendre() {
			for (int i = DEMANDES; i < inv.getSlots(); i++)
				if (!inv.getStackInSlot(i).isEmpty() && demande(inv.getStackInSlot(i)) == 0)
					return inv.extractItem(i, 64, false);
			return ItemStack.EMPTY;
		}

		/** Met cette pile dans la boite ; rend ce qui n'entre pas. */
		ItemStack mettre(ItemStack s) {
			for (int tour = 0; tour < 2; tour++)
				for (int i = DEMANDES; i < inv.getSlots() && !s.isEmpty(); i++)
					if (tour == 1 || !inv.getStackInSlot(i).isEmpty())
						s = inv.insertItem(i, s, false);
			return s;
		}

		@Override
		public void read(BlockState state, CompoundNBT n) {
			super.read(state, n);
			inv.deserializeNBT(n.getCompound("inv"));
		}

		@Override
		public CompoundNBT write(CompoundNBT n) {
			super.write(n);
			n.put("inv", inv.serializeNBT());
			return n;
		}
	}

	public static class Menu extends LemopeMenu {
		public Menu(int id, PlayerInventory inv, PacketBuffer b) {
			super(VillageModule.boiteMenu, id, inv, b, DEMANDES + CASES, false);
			TileEntity t = world.getTileEntity(new BlockPos(x, y, z));
			if (t instanceof TE)
				lier(((TE) t).inv, t);
			for (int i = 0; i < DEMANDES; i++)
				display(i, 44 + i * 18, 30);
			for (int i = 0; i < CASES; i++)
				slot(DEMANDES + i, 8 + i % 9 * 18, 64 + i / 9 * 18);
			playerInventory(inv, 8, 120);
		}

		/** Maj+clic vers la boite : jamais dans les demandes, qui ne sont que des modeles. */
		@Override
		public ItemStack transferStackInSlot(PlayerEntity p, int n) {
			if (n < DEMANDES + CASES)
				return n < DEMANDES ? ItemStack.EMPTY : super.transferStackInSlot(p, n);
			Slot s = inventorySlots.get(n);
			if (s == null || !s.getHasStack())
				return ItemStack.EMPTY;
			ItemStack la = s.getStack(), avant = la.copy();
			if (!mergeItemStack(la, DEMANDES, DEMANDES + CASES, false))
				return ItemStack.EMPTY;
			if (la.isEmpty())
				s.putStack(ItemStack.EMPTY);
			else
				s.onSlotChanged();
			return avant;
		}

		/** Un double-clic ne ramasse pas les modeles. */
		@Override
		public boolean canMergeSlot(ItemStack s, Slot la) {
			return la.slotNumber >= DEMANDES && super.canMergeSlot(s, la);
		}

		/** Une demande : clic avec un objet en main pour le demander, clic a vide pour l'enlever. L'objet reste en main. */
		@Override
		public ItemStack slotClick(int n, int bouton, ClickType type, PlayerEntity p) {
			if (n < 0 || n >= DEMANDES)
				return super.slotClick(n, bouton, type, p);
			if (type != ClickType.PICKUP && type != ClickType.QUICK_MOVE)
				return ItemStack.EMPTY;
			ItemStack tenu = p.inventory.getItemStack(), la = inventorySlots.get(n).getStack();
			ItemStack r = ItemStack.EMPTY;
			if (!tenu.isEmpty()) {
				r = tenu.copy();
				if (bouton == 1) // clic droit : un de plus
					r.setCount(TE.pareil(la, tenu) ? Math.min(la.getMaxStackSize(), la.getCount() + 1) : 1);
			}
			inventorySlots.get(n).putStack(r);
			detectAndSendChanges();
			return ItemStack.EMPTY;
		}
	}

	public static class Objet extends BlockItem {
		private final String[] aide;

		public Objet(Block b, String... aide) {
			super(b, new Item.Properties().group(Onglets.AVENTURE));
			this.aide = aide;
			setRegistryName(b.getRegistryName());
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			for (String l : aide)
				t.add(new StringTextComponent(TextFormatting.GRAY + l));
		}
	}
}
