package net.mcreator.lemopemod.utilitaires;

import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.Capability;

import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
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
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.ui.LemopeMenu;

import javax.annotation.Nullable;

import java.util.Set;
import java.util.List;
import java.util.HashSet;

/**
 * Coffre de tri : ce qu'on y met part tout seul dans les coffres voisins qui gardent deja le meme objet (voir Voisins). Ce qui n'a pas de
 * place reste dedans. Il attend que la fenetre soit fermee ; les deux boutons rangent tout de suite.
 */
public class CoffreTri extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	/** Boutons de la fenetre. */
	public static final int RANGER = 0, VIDER_LE_SAC = 1;

	public CoffreTri() {
		super(Block.Properties.create(Material.WOOD).hardnessAndResistance(2.5f, 6f).sound(SoundType.WOOD));
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
		setRegistryName("coffre_tri");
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
		return new TE();
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		if (!w.isRemote && j instanceof ServerPlayerEntity && w.getTileEntity(pos) instanceof TE) {
			LemopeMenu.open((ServerPlayerEntity) j, new StringTextComponent("Coffre de tri"), pos, Menu::new);
			w.playSound(null, pos, SoundEvents.BLOCK_BARREL_OPEN, SoundCategory.BLOCKS, 0.5f, 1.1f);
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	@Override
	public void onReplaced(BlockState state, World w, BlockPos pos, BlockState nouveau, boolean moving) {
		if (state.getBlock() != nouveau.getBlock()) {
			TileEntity t = w.getTileEntity(pos);
			if (t instanceof TE)
				Utilitaires.repandre(w, pos, ((TE) t).inv);
		}
		super.onReplaced(state, w, pos, nouveau, moving);
	}

	/** Le compte rendu d'un rangement. */
	private static class Bilan {
		int ranges;
		final Set<Item> restes = new HashSet<>();

		/** Range cette pile ; rend ce qui reste. */
		ItemStack ranger(List<Voisins.Rangement> l, ItemStack s) {
			ItemStack r = Voisins.ranger(l, s);
			ranges += s.getCount() - r.getCount();
			if (!r.isEmpty())
				restes.add(r.getItem());
			return r;
		}
	}

	public static class TE extends TileEntity implements ITickableTileEntity {
		final ItemStackHandler inv = new ItemStackHandler(27) {
			@Override
			protected void onContentsChanged(int slot) {
				markDirty();
				attente = Math.min(attente, 20);
			}
		};
		private final LazyOptional<ItemStackHandler> cap = LazyOptional.of(() -> inv);
		private int attente = 20;

		public TE() {
			super(Utilitaires.coffreTriTE);
		}

		private boolean vide() {
			for (int i = 0; i < inv.getSlots(); i++)
				if (!inv.getStackInSlot(i).isEmpty())
					return false;
			return true;
		}

		private boolean ouvert() {
			for (PlayerEntity p : world.getPlayers())
				if (p.openContainer instanceof Menu && ((Menu) p.openContainer).x == pos.getX() && ((Menu) p.openContainer).y == pos.getY()
						&& ((Menu) p.openContainer).z == pos.getZ())
					return true;
			return false;
		}

		private Bilan ranger() {
			Bilan b = new Bilan();
			List<Voisins.Rangement> l = Voisins.autour(world, pos);
			for (int i = 0; i < inv.getSlots(); i++) {
				ItemStack s = inv.getStackInSlot(i);
				if (s.isEmpty())
					continue;
				ItemStack r = b.ranger(l, s);
				if (r.getCount() != s.getCount())
					inv.setStackInSlot(i, r);
			}
			return b;
		}

		@Override
		public void tick() {
			if (world == null || world.isRemote || --attente > 0)
				return;
			attente = 20;
			if (vide() || ouvert())
				return;
			if (ranger().ranges > 0)
				world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.3f, 0.8f);
			else
				attente = 200; // rien n'a trouve de place : on reessaie moins souvent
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

		@Override
		public <T> LazyOptional<T> getCapability(Capability<T> c, @Nullable Direction side) {
			return c == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY ? cap.cast() : super.getCapability(c, side);
		}

		@Override
		public void remove() {
			super.remove();
			cap.invalidate();
		}
	}

	public static class Menu extends LemopeMenu {
		public Menu(int id, PlayerInventory inv, PacketBuffer b) {
			super(Utilitaires.coffreTriMenu, id, inv, b, 27, true);
			for (int i = 0; i < 27; i++)
				slot(i, 8 + i % 9 * 18, 18 + i / 9 * 18);
			playerInventory(inv, 8, 112);
		}

		@Override
		public void onButton(ServerPlayerEntity j, int bouton) {
			TileEntity t = world.getTileEntity(new BlockPos(x, y, z));
			if (!(t instanceof TE) || j.isSpectator())
				return;
			Bilan b;
			if (bouton == RANGER)
				b = ((TE) t).ranger();
			else if (bouton == VIDER_LE_SAC) {
				b = new Bilan();
				List<Voisins.Rangement> l = Voisins.autour(world, t.getPos());
				for (int i = 9; i < 36; i++) { // jamais la barre rapide
					ItemStack s = j.inventory.mainInventory.get(i);
					if (!s.isEmpty())
						j.inventory.mainInventory.set(i, b.ranger(l, s));
				}
				j.inventory.markDirty();
			} else
				return;
			detectAndSendChanges();
			if (b.ranges > 0)
				world.playSound(null, t.getPos(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.4f, 1.2f);
			String texte = b.ranges > 0 ? b.ranges + (b.ranges > 1 ? " objets rangés." : " objet rangé.") : "Rien à ranger.";
			if (bouton == RANGER && !b.restes.isEmpty())
				texte += " " + b.restes.size() + (b.restes.size() > 1 ? " sortes restent" : " sorte reste") + " : mets-en un exemplaire dans le coffre voulu.";
			Utilitaires.dire(j, b.ranges > 0 ? TextFormatting.GREEN : TextFormatting.GRAY, texte);
		}
	}
}
