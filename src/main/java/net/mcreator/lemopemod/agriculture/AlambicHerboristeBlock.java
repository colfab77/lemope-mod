package net.mcreator.lemopemod.agriculture;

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
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Items;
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

import javax.annotation.Nullable;

import java.util.List;
import java.util.ArrayList;

/**
 * Alambic d'herboriste : pose sur une source de chaleur (feu, feu de camp, lave, magma, four allume), il distille les plantes
 * en essences (vie, feu, givre, arcane, ombre), les ingredients de la magie. Clic droit : sa fenetre (plantes, fioles, essences).
 */
public class AlambicHerboristeBlock extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	private static final VoxelShape FORME = Block.makeCuboidShape(2, 0, 2, 14, 15, 14);
	public static final int DUREE = 200; // 10 secondes par plante
	public static final int MAX = 16;

	public AlambicHerboristeBlock() {
		super(Block.Properties.create(Material.IRON).hardnessAndResistance(2f).sound(SoundType.METAL).notSolid());
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
		setRegistryName("alambic_herboriste");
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
			LemopeMenu.open((ServerPlayerEntity) j, new StringTextComponent("Alambic d'herboriste"), pos, Apiculture.AlambicMenu::new);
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

	/** Cases : 0 plantes, 1 fioles vides, 2 essences. Les plantes distillees remplissent la cuve (16 doses max). */
	public static class TE extends TileEntity implements ITickableTileEntity {
		public static final int PLANTE = 0, FIOLE = 1, SORTIE = 2;
		public String essence = "";
		public int essences;
		public int progres;
		private int compteur;
		public final ItemStackHandler inv = new ItemStackHandler(3) {
			@Override
			protected void onContentsChanged(int slot) {
				markDirty();
			}

			@Override
			public boolean isItemValid(int slot, ItemStack s) {
				if (slot == PLANTE)
					return Recettes.essence(s) != null;
				if (slot == FIOLE)
					return Recettes.fiole(s);
				return false;
			}
		};
		private final IItemHandler automatique = new IItemHandler() {
			@Override
			public int getSlots() {
				return 3;
			}

			@Override
			public ItemStack getStackInSlot(int slot) {
				return inv.getStackInSlot(slot);
			}

			@Override
			public ItemStack insertItem(int slot, ItemStack s, boolean simuler) {
				return slot == SORTIE ? s : inv.insertItem(slot, s, simuler);
			}

			@Override
			public ItemStack extractItem(int slot, int n, boolean simuler) {
				return slot == SORTIE ? inv.extractItem(slot, n, simuler) : ItemStack.EMPTY;
			}

			@Override
			public int getSlotLimit(int slot) {
				return 64;
			}

			@Override
			public boolean isItemValid(int slot, ItemStack s) {
				return slot != SORTIE && inv.isItemValid(slot, s);
			}
		};
		private final LazyOptional<IItemHandler> capTout = LazyOptional.of(() -> inv);
		private final LazyOptional<IItemHandler> capAuto = LazyOptional.of(() -> automatique);

		/** progres, duree, chaud, doses dans la cuve, essence (indice dans ESSENCES, -1 si vide), plante valable. */
		public final IIntArray data = new IIntArray() {
			@Override
			public int get(int i) {
				switch (i) {
					case 0 :
						return progres;
					case 1 :
						return DUREE;
					case 2 :
						return world != null && Recettes.chaud(world, pos) ? 1 : 0;
					case 3 :
						return essences;
					case 4 :
						return essences > 0 ? Recettes.ESSENCES.indexOf(essence) : -1;
					default :
						return 0;
				}
			}

			@Override
			public void set(int i, int v) {
			}

			@Override
			public int size() {
				return 5;
			}
		};

		public TE() {
			super(Potager.alambicTE);
		}

		@Override
		public void tick() {
			if (world == null || world.isRemote)
				return;
			// mise en fiole : une dose toutes les demi-secondes
			if (++compteur % 10 == 0 && essences > 0 && Recettes.fiole(inv.getStackInSlot(FIOLE))) {
				ItemStack e = Recettes.pile(essence, 1);
				if (!e.isEmpty() && inv.insertItem(SORTIE, e, true).isEmpty()) {
					inv.insertItem(SORTIE, e, false);
					inv.extractItem(FIOLE, 1, false);
					essences--;
					markDirty();
					world.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 0.6f, 1.1f);
				}
			}
			ItemStack plante = inv.getStackInSlot(PLANTE);
			String e = Recettes.essence(plante);
			if (e == null || essences >= MAX || essences > 0 && !e.equals(essence) || !Recettes.chaud(world, pos)) {
				if (progres > 0) {
					progres = Math.max(0, progres - 2);
					markDirty();
				}
				return;
			}
			progres += Recettes.rapide(world, pos) ? 2 : 1;
			if (progres % 40 < 2)
				((ServerWorld) world).spawnParticle(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 1, 0.05, 0.05, 0.05, 0.01);
			if (progres >= DUREE) {
				progres = 0;
				essence = e;
				essences++;
				inv.extractItem(PLANTE, 1, false);
				world.playSound(null, pos, SoundEvents.BLOCK_BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundCategory.BLOCKS, 0.6f, 1.4f);
			}
			markDirty();
		}

		@Override
		public void read(BlockState state, CompoundNBT n) {
			super.read(state, n);
			if (n.contains("inv"))
				inv.deserializeNBT(n.getCompound("inv"));
			else if (n.contains("entree")) // ancien alambic : les plantes chargees passent dans la case
				inv.setStackInSlot(PLANTE, ItemStack.read(n.getCompound("entree")));
			essence = n.getString("essence");
			essences = n.getInt("essences");
			progres = n.getInt("progres");
		}

		@Override
		public CompoundNBT write(CompoundNBT n) {
			super.write(n);
			n.put("inv", inv.serializeNBT());
			n.putString("essence", essence);
			n.putInt("essences", essences);
			n.putInt("progres", progres);
			return n;
		}

		@Override
		public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
			if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
				return side == null ? capTout.cast() : capAuto.cast();
			return super.getCapability(cap, side);
		}

		@Override
		public void remove() {
			super.remove();
			capTout.invalidate();
			capAuto.invalidate();
		}
	}
}
