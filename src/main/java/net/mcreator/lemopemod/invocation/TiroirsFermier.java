package net.mcreator.lemopemod.invocation;

import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.IInventory;

import net.mcreator.lemopemod.stockage.TiroirTE;

import java.util.List;
import java.util.ArrayList;

/**
 * Les tiroirs qui ont l'amelioration « Acces du fermier », pres du totem : le squelette fermier peut y prendre ses graines,
 * ses outils et ses tuteurs, comme dans la reserve du totem. Chaque tiroir est vu comme un petit inventaire (une case par
 * case du tiroir, au plus une pile) ; ce que le fermier retire est enleve du tiroir quand on appelle markDirty().
 */
public final class TiroirsFermier {
	/** Distance maximale entre le totem et un tiroir (en blocs). */
	public static final int PORTEE = 12;

	private TiroirsFermier() {
	}

	/** Les tiroirs « Acces du fermier » charges a moins de PORTEE blocs du centre. */
	public static List<TiroirTE> autour(World w, BlockPos centre) {
		List<TiroirTE> l = new ArrayList<>();
		int cx0 = (centre.getX() - PORTEE) >> 4, cx1 = (centre.getX() + PORTEE) >> 4;
		int cz0 = (centre.getZ() - PORTEE) >> 4, cz1 = (centre.getZ() + PORTEE) >> 4;
		double max = (double) PORTEE * PORTEE;
		for (int cx = cx0; cx <= cx1; cx++)
			for (int cz = cz0; cz <= cz1; cz++) {
				if (!w.getChunkProvider().isChunkLoaded(new net.minecraft.util.math.ChunkPos(cx, cz)))
					continue;
				Chunk c = w.getChunk(cx, cz);
				for (TileEntity te : c.getTileEntityMap().values())
					if (te instanceof TiroirTE && ((TiroirTE) te).fermier && !te.isRemoved() && te.getPos().distanceSq(centre) <= max)
						l.add((TiroirTE) te);
			}
		return l;
	}

	/** Les tiroirs autour, sous forme d'inventaires. */
	public static List<IInventory> vues(World w, BlockPos centre) {
		List<IInventory> l = new ArrayList<>();
		for (TiroirTE t : autour(w, centre))
			l.add(new Vue(t));
		return l;
	}

	/** Un tiroir vu comme un inventaire. Les retraits sont reportes dans le tiroir a markDirty(). */
	public static class Vue extends Inventory {
		private final TiroirTE tiroir;
		private final int[] avant;

		Vue(TiroirTE t) {
			super(Math.max(1, t.cases));
			this.tiroir = t;
			this.avant = new int[getSizeInventory()];
			for (int c = 0; c < t.cases; c++) {
				ItemStack s = t.type[c].isEmpty() || t.nombre[c] <= 0 ? ItemStack.EMPTY : t.type[c].copy();
				if (!s.isEmpty())
					s.setCount(Math.min(t.nombre[c], s.getMaxStackSize()));
				avant[c] = s.getCount();
				super.setInventorySlotContents(c, s);
			}
		}

		@Override
		public void markDirty() {
			super.markDirty();
			for (int c = 0; c < tiroir.cases; c++) {
				ItemStack s = getStackInSlot(c);
				int maintenant = s.isEmpty() ? 0 : s.getCount();
				if (maintenant < avant[c])
					tiroir.extraire(c, avant[c] - maintenant, false);
				else if (maintenant > avant[c] && !s.isEmpty()) {
					ItemStack plus = s.copy();
					plus.setCount(maintenant - avant[c]);
					tiroir.inserer(c, plus, false);
				}
				avant[c] = maintenant;
			}
		}
	}
}
