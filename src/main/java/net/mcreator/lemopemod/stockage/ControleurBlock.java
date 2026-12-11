package net.mcreator.lemopemod.stockage;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.Capability;

import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import javax.annotation.Nullable;

import java.util.Set;
import java.util.List;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.UUID;

/**
 * Controleur de tiroirs : relie tous les tiroirs qui se touchent (jusqu'a 64). Clic droit = ranger l'objet tenu dans le bon tiroir ;
 * double clic droit = vider tout l'inventaire (hors barre rapide) dans les tiroirs. Les entonnoirs peuvent aussi le remplir.
 */
public class ControleurBlock extends Block {
	public ControleurBlock() {
		super(Block.Properties.create(Material.ROCK).hardnessAndResistance(3f).sound(SoundType.STONE));
		setRegistryName("controleur_tiroirs");
	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(BlockState state, IBlockReader world) {
		return new TE();
	}

	/** Tous les tiroirs relies a ce controleur. */
	public static List<TiroirTE> tiroirs(World w, BlockPos depart) {
		List<TiroirTE> l = new ArrayList<>();
		Set<BlockPos> vus = new HashSet<>();
		ArrayDeque<BlockPos> file = new ArrayDeque<>();
		file.add(depart);
		vus.add(depart);
		while (!file.isEmpty() && l.size() < 64) {
			BlockPos p = file.poll();
			for (Direction d : Direction.values()) {
				BlockPos q = p.offset(d);
				if (vus.add(q) && w.isBlockLoaded(q)) {
					TileEntity t = w.getTileEntity(q);
					if (t instanceof TiroirTE) {
						l.add((TiroirTE) t);
						file.add(q);
					}
				}
			}
		}
		return l;
	}

	/** Range s dans les tiroirs : d'abord ceux qui gardent deja cet objet, puis les cases vides. */
	public static ItemStack ranger(List<TiroirTE> ts, ItemStack s, boolean simuler) {
		for (int passe = 0; passe < 2 && !s.isEmpty(); passe++)
			for (TiroirTE t : ts)
				for (int c = 0; c < t.cases && !s.isEmpty(); c++)
					if (passe == 0 ? !t.type[c].isEmpty() && t.accepte(c, s) : t.type[c].isEmpty())
						s = t.inserer(c, s, simuler);
		return s;
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		if (main != Hand.MAIN_HAND)
			return ActionResultType.PASS;
		if (w.isRemote)
			return ActionResultType.SUCCESS;
		TileEntity t = w.getTileEntity(pos);
		if (!(t instanceof TE))
			return ActionResultType.PASS;
		TE te = (TE) t;
		List<TiroirTE> ts = tiroirs(w, pos);
		if (ts.isEmpty()) {
			TiroirBlock.dire(j, TextFormatting.GRAY + "Colle des tiroirs au contrôleur (ils se relient de proche en proche).");
			return ActionResultType.SUCCESS;
		}
		long now = w.getGameTime();
		boolean double_ = now - te.dernierClic < 10 && j.getUniqueID().equals(te.dernierJoueur);
		te.dernierClic = now;
		te.dernierJoueur = j.getUniqueID();
		int range = 0;
		if (double_) {
			for (int i = 9; i < j.inventory.mainInventory.size(); i++) {
				ItemStack s = j.inventory.mainInventory.get(i);
				if (s.isEmpty())
					continue;
				// on ne range que ce qu'un tiroir garde deja (pour ne pas remplir les cases vides avec n'importe quoi)
				int avant = s.getCount();
				ItemStack r = s;
				for (TiroirTE tt : ts)
					for (int c = 0; c < tt.cases && !r.isEmpty(); c++)
						if (!tt.type[c].isEmpty() && tt.accepte(c, r))
							r = tt.inserer(c, r, false);
				range += avant - r.getCount();
				j.inventory.mainInventory.set(i, r);
			}
		} else {
			ItemStack s = j.getHeldItemMainhand();
			if (!s.isEmpty()) {
				ItemStack r = ranger(ts, s, false);
				range = s.getCount() - r.getCount();
				j.setHeldItem(Hand.MAIN_HAND, r);
			}
		}
		if (range > 0)
			w.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.4f, 1.2f);
		TiroirBlock.dire(j, TextFormatting.GRAY + "" + ts.size() + " tiroirs reliés" + (range > 0 ? TextFormatting.GREEN + " : " + range + " objets rangés" : "")
				+ TextFormatting.DARK_GRAY + " (double clic : tout l'inventaire)");
		return ActionResultType.SUCCESS;
	}

	public static class TE extends TileEntity {
		long dernierClic;
		UUID dernierJoueur;
		private final LazyOptional<IItemHandler> cap = LazyOptional.of(() -> new IItemHandler() {
			@Override
			public int getSlots() {
				return 1;
			}

			@Override
			public ItemStack getStackInSlot(int slot) {
				return ItemStack.EMPTY;
			}

			@Override
			public ItemStack insertItem(int slot, ItemStack s, boolean simuler) {
				return world == null ? s : ranger(tiroirs(world, pos), s, simuler);
			}

			@Override
			public ItemStack extractItem(int slot, int n, boolean simuler) {
				return ItemStack.EMPTY;
			}

			@Override
			public int getSlotLimit(int slot) {
				return 64;
			}

			@Override
			public boolean isItemValid(int slot, ItemStack s) {
				return true;
			}
		});

		public TE() {
			super(Stockage.controleurTE);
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
