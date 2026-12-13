package net.mcreator.lemopemod.cuisine;

import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.Capability;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.IIntArray;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tags.ItemTags;
import net.minecraft.state.StateContainer;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.BooleanProperty;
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

import javax.annotation.Nullable;

import java.util.List;
import java.util.ArrayList;

/**
 * Fumoir : briques et bois. Du bois (buches ou planches) en combustible, jusqu'a 4 aliments crus. Fumer prend 2 minutes,
 * mais l'aliment fume nourrit mieux, ne pourrit pas, et garde un petit bonus selon le bois brule (voir {@link Fumage}).
 */
public class FumoirBlock extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	public static final BooleanProperty LIT = BooleanProperty.create("lit");
	public static final int DUREE = 2400;

	public FumoirBlock() {
		super(Block.Properties.create(Material.ROCK).hardnessAndResistance(2f).sound(SoundType.STONE).setRequiresTool()
				.setLightLevel(s -> s.get(LIT) ? 9 : 0));
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH).with(LIT, false));
		setRegistryName("fumoir");
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING, LIT);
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
		return new TE();
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		if (!w.isRemote && j instanceof ServerPlayerEntity && w.getTileEntity(pos) instanceof TE)
			LemopeMenu.open((ServerPlayerEntity) j, new StringTextComponent("Fumoir"), pos, Cuisine.FumoirMenu::new);
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	@Override
	public void onReplaced(BlockState state, World w, BlockPos pos, BlockState nouveau, boolean moving) {
		if (state.getBlock() != nouveau.getBlock()) {
			TileEntity t = w.getTileEntity(pos);
			if (t instanceof TE)
				for (int i = 0; i < TE.TAILLE; i++)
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

	public static boolean bois(ItemStack s) {
		return !s.isEmpty() && (s.getItem().isIn(ItemTags.LOGS) || s.getItem().isIn(ItemTags.PLANKS));
	}

	/** Cases : 0-3 aliments (ils se fument sur place), 4 bois. */
	public static class TE extends TileEntity implements ITickableTileEntity {
		public static final int BOIS = 4, TAILLE = 5;
		public final int[] progres = new int[4];
		public int feu, feuMax = 1;
		/** Le bois qui brule (son nom), pour le bonus des aliments fumes. */
		public String essence = "";
		public final ItemStackHandler inv = new ItemStackHandler(TAILLE) {
			@Override
			protected void onContentsChanged(int slot) {
				markDirty();
			}

			@Override
			public boolean isItemValid(int slot, ItemStack s) {
				return slot == BOIS ? bois(s) : Fumage.fume(s.getItem()) != null || Fumage.estFume(s);
			}

			@Override
			public int getSlotLimit(int slot) {
				return slot == BOIS ? 64 : 16;
			}
		};
		private final LazyOptional<IItemHandler> cap = LazyOptional.of(() -> inv);

		public final IIntArray data = new IIntArray() {
			@Override
			public int get(int i) {
				if (i < 4)
					return progres[i];
				if (i == 4)
					return feu;
				if (i == 5)
					return feuMax;
				return DUREE;
			}

			@Override
			public void set(int i, int v) {
			}

			@Override
			public int size() {
				return 7;
			}
		};

		public TE() {
			super(Cuisine.fumoirTE);
		}

		@Override
		public void tick() {
			if (world == null || world.isRemote)
				return;
			boolean travail = false;
			for (int i = 0; i < 4; i++)
				if (Fumage.fume(inv.getStackInSlot(i).getItem()) != null)
					travail = true;
			if (feu <= 0 && travail && bois(inv.getStackInSlot(BOIS))) {
				ItemStack b = inv.getStackInSlot(BOIS);
				Item it = b.getItem();
				feuMax = feu = it.isIn(ItemTags.LOGS) ? 1600 : 400;
				essence = it.getRegistryName() == null ? "" : it.getRegistryName().toString();
				inv.extractItem(BOIS, 1, false);
			}
			boolean allume = feu > 0;
			if (allume) {
				feu--;
				for (int i = 0; i < 4; i++) {
					ItemStack s = inv.getStackInSlot(i);
					Item r = Fumage.fume(s.getItem());
					if (r == null) {
						progres[i] = 0;
						continue;
					}
					if (++progres[i] >= DUREE) {
						progres[i] = 0;
						ItemStack sortie = new ItemStack(r, s.getCount());
						Fumage.marquer(sortie, essence);
						inv.setStackInSlot(i, sortie);
					}
				}
				if (world.getGameTime() % 30 == 0)
					((ServerWorld) world).spawnParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 1, 0.1, 0,
							0.1, 0.01);
			}
			BlockState st = getBlockState();
			if (st.get(LIT) != allume)
				world.setBlockState(pos, st.with(LIT, allume), 3);
			markDirty();
		}

		@Override
		public void read(BlockState state, CompoundNBT n) {
			super.read(state, n);
			inv.deserializeNBT(n.getCompound("inv"));
			int[] p = n.getIntArray("progres");
			for (int i = 0; i < 4 && i < p.length; i++)
				progres[i] = p[i];
			feu = n.getInt("feu");
			feuMax = Math.max(1, n.getInt("feuMax"));
			essence = n.getString("essence");
		}

		@Override
		public CompoundNBT write(CompoundNBT n) {
			super.write(n);
			n.put("inv", inv.serializeNBT());
			n.putIntArray("progres", progres);
			n.putInt("feu", feu);
			n.putInt("feuMax", feuMax);
			n.putString("essence", essence);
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
