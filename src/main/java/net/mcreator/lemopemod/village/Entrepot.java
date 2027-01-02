package net.mcreator.lemopemod.village;

import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.CapabilityItemHandler;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ShulkerBoxTileEntity;
import net.minecraft.tileentity.BarrelTileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;

import net.mcreator.lemopemod.stockage.TiroirTE;
import net.mcreator.lemopemod.stockage.CoffreBlock;
import net.mcreator.lemopemod.stockage.Coffre;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.ArrayList;

/**
 * Le rangement de l'entrepot, a tous ses etages : la nourriture au garde-manger, les grandes quantites dans les tiroirs, le reste dans les
 * coffres avec ses pareils. Rien d'autre que de la nourriture n'entre dans le garde-manger.
 */
final class Entrepot {
	private Entrepot() {
	}

	/** Un tiroir vu comme une suite de piles : tout son contenu se compte et se prend. La derniere pile visible est la plus basse. */
	private static final class Piles implements IItemHandler {
		private final TiroirTE t;

		Piles(TiroirTE t) {
			this.t = t;
		}

		private int piles(int c) {
			return t.capacite(c) / max(c);
		}

		private int max(int c) {
			return t.type[c].isEmpty() ? 64 : t.type[c].getMaxStackSize();
		}

		/** { case, pile dans cette case }. */
		private int[] ou(int slot) {
			for (int c = 0; c < t.cases; c++) {
				if (slot < piles(c))
					return new int[]{c, slot};
				slot -= piles(c);
			}
			return new int[]{0, 0};
		}

		@Override
		public int getSlots() {
			int n = 0;
			for (int c = 0; c < t.cases; c++)
				n += piles(c);
			return n;
		}

		@Override
		public ItemStack getStackInSlot(int slot) {
			int[] o = ou(slot);
			int c = o[0], n = Math.min(max(c), t.nombre[c] - (piles(c) - 1 - o[1]) * max(c));
			if (t.type[c].isEmpty() || n <= 0)
				return ItemStack.EMPTY;
			ItemStack s = t.type[c].copy();
			s.setCount(n);
			return s;
		}

		@Override
		public ItemStack insertItem(int slot, ItemStack s, boolean simuler) {
			return tiroir(t, ou(slot)[0], s, simuler);
		}

		@Override
		public ItemStack extractItem(int slot, int n, boolean simuler) {
			return t.extraire(ou(slot)[0], Math.min(n, getStackInSlot(slot).getCount()), simuler);
		}

		@Override
		public int getSlotLimit(int slot) {
			return 64;
		}

		@Override
		public boolean isItemValid(int slot, ItemStack s) {
			return t.accepte(ou(slot)[0], s);
		}
	}

	/** Dans cette case du tiroir, jamais au-dela de sa place : un vide-tout detruirait le surplus. */
	private static ItemStack tiroir(TiroirTE t, int c, ItemStack s, boolean simuler) {
		int n = t.accepte(c, s) ? Math.min(s.getCount(), (t.type[c].isEmpty() ? t.capacite(c) / 64 * s.getMaxStackSize() : t.capacite(c)) - t.nombre[c]) : 0;
		if (n <= 0)
			return s;
		ItemStack mis = s.copy(), reste = s.copy();
		mis.setCount(n);
		reste.shrink(n);
		if (!simuler)
			t.inserer(c, mis, false);
		return reste;
	}

	/** Tous les rangements, les vrais coffres avant les tonneaux, puis du rez-de-chaussee vers le haut. */
	private static List<TileEntity> meubles(ServerWorld w, Chantier ch) {
		List<TileEntity> l = Habitants.rangements(w, ch, t -> t instanceof TiroirTE || t instanceof ShulkerBoxTileEntity);
		l.sort((a, b) -> {
			int x = Boolean.compare(a instanceof BarrelTileEntity, b instanceof BarrelTileEntity);
			return x != 0 ? x : a.getPos().compareTo(b.getPos());
		});
		return l;
	}

	private static boolean gardeManger(TileEntity t) {
		return t instanceof CoffreBlock.TE && ((CoffreBlock.TE) t).coffre == Coffre.GARDE_MANGER;
	}

	private static IItemHandler cases(TileEntity t) {
		if (t instanceof TiroirTE)
			return new Piles((TiroirTE) t);
		return t instanceof ShulkerBoxTileEntity ? t.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).orElse(net.minecraftforge.items.wrapper.EmptyHandler.INSTANCE) : Habitants.cases(t);
	}

	static List<IItemHandler> stocks(ServerWorld w, Chantier ch) {
		List<IItemHandler> l = new ArrayList<>();
		for (TileEntity t : meubles(w, ch))
			l.add(cases(t));
		return l;
	}

	private static boolean contient(TileEntity t, Item i) {
		IItemHandler k = cases(t);
		for (int n = 0; n < k.getSlots(); n++)
			if (k.getStackInSlot(n).getItem() == i)
				return true;
		return false;
	}

	private static ItemStack poser(TileEntity t, ItemStack s, boolean simuler) {
		if (s.isEmpty())
			return s;
		ItemStack r = ItemHandlerHelper.insertItemStacked(cases(t), s, simuler);
		if (!simuler && r.getCount() != s.getCount())
			t.markDirty();
		return r;
	}

	/** Range une pile a sa place ; rend ce qui n'en a pas trouve. */
	static ItemStack ranger(ServerWorld w, Chantier ch, ItemStack pile) {
		return ranger(meubles(w, ch), pile, false);
	}

	static boolean place(ServerWorld w, Chantier ch, ItemStack s) {
		return ranger(meubles(w, ch), s, true).getCount() < s.getCount();
	}

	private static ItemStack ranger(List<TileEntity> l, ItemStack pile, boolean simuler) {
		ItemStack s = pile.copy();
		boolean vivres = s.isFood();
		for (TileEntity t : l) // un tiroir qui garde deja cet objet
			for (int c = 0; t instanceof TiroirTE && c < ((TiroirTE) t).cases && !s.isEmpty(); c++)
				if (!((TiroirTE) t).type[c].isEmpty())
					s = tiroir((TiroirTE) t, c, s, simuler);
		for (TileEntity t : l)
			if (vivres && gardeManger(t))
				s = poser(t, s, simuler);
		for (TileEntity t : l) // un coffre qui en a deja
			if (!s.isEmpty() && !(t instanceof TiroirTE) && !gardeManger(t) && contient(t, s.getItem()))
				s = poser(t, s, simuler);
		for (TileEntity t : l) // un tiroir « vide-tout » fait ce pour quoi le joueur l'a mis la
			for (int c = 0; t instanceof TiroirTE && ((TiroirTE) t).videTout && c < ((TiroirTE) t).cases && !s.isEmpty(); c++)
				if (!((TiroirTE) t).type[c].isEmpty() && ((TiroirTE) t).accepte(c, s))
					s = ItemStack.EMPTY;
		for (TileEntity t : l)
			if (!(t instanceof TiroirTE) && !gardeManger(t))
				s = poser(t, s, simuler);
		for (TileEntity t : l) // plus de place : un tiroir vide
			for (int c = 0; t instanceof TiroirTE && c < ((TiroirTE) t).cases && !s.isEmpty(); c++)
				if (((TiroirTE) t).type[c].isEmpty())
					s = tiroir((TiroirTE) t, c, s, simuler);
		return s;
	}

	/** Un petit rangement : ce qui n'est pas a sa place y va. Faux quand tout est en ordre. */
	static boolean enOrdre(ServerWorld w, Chantier ch) {
		List<TileEntity> l = meubles(w, ch), coffres = new ArrayList<>(l);
		coffres.removeIf(t -> t instanceof TiroirTE || gardeManger(t));
		boolean fait = false;
		// la pierre hors du garde-manger, et la nourriture dedans
		List<TileEntity> gm = new ArrayList<>(l);
		gm.removeIf(t -> !gardeManger(t));
		for (TileEntity t : gm)
			fait |= sortir(t, s -> !s.isFood(), s -> ranger(l, s, false), 27);
		for (TileEntity t : gm.isEmpty() ? gm : coffres)
			fait |= sortir(t, ItemStack::isFood, s -> {
				for (TileEntity g : gm)
					s = poser(g, s, false);
				return s;
			}, 8);
		if (fait)
			return true;
		// deux piles ou plus d'un meme objet : un tiroir
		Map<Item, Integer> n = new LinkedHashMap<>();
		Map<Item, Map<TileEntity, Integer>> ou = new LinkedHashMap<>();
		for (TileEntity t : coffres) {
			IItemHandler k = cases(t);
			for (int i = 0; i < k.getSlots(); i++) {
				ItemStack s = k.getStackInSlot(i);
				if (!pourTiroir(s))
					continue;
				n.merge(s.getItem(), s.getCount(), Integer::sum);
				ou.computeIfAbsent(s.getItem(), x -> new LinkedHashMap<>()).merge(t, s.getCount(), Integer::sum);
			}
		}
		List<Map.Entry<Item, Integer>> tri = new ArrayList<>(n.entrySet());
		tri.sort((a, b) -> b.getValue() - a.getValue());
		for (Map.Entry<Item, Integer> x : tri) {
			ItemStack un = new ItemStack(x.getKey());
			for (int vide = 0; vide < 2; vide++)
				for (TileEntity t : l)
					for (int c = 0; t instanceof TiroirTE && c < ((TiroirTE) t).cases; c++) {
						TiroirTE ti = (TiroirTE) t;
						boolean libre = ti.type[c].isEmpty();
						if (libre != (vide == 1) || libre && x.getValue() < 2 * un.getMaxStackSize() || !tiroir(ti, c, un, true).isEmpty())
							continue;
						int cas = c;
						for (TileEntity de : coffres)
							fait |= sortir(de, s -> s.getItem() == x.getKey() && pourTiroir(s), s -> tiroir(ti, cas, s, false), 64);
						if (fait)
							return true;
					}
		}
		// le meme objet dans deux coffres : tout dans celui qui en a le plus
		for (Map.Entry<Item, Map<TileEntity, Integer>> x : ou.entrySet()) {
			Item i = x.getKey();
			TileEntity mieux = null;
			int plus = 0;
			if (x.getValue().size() > 1)
				for (Map.Entry<TileEntity, Integer> t : x.getValue().entrySet())
					if (t.getValue() > plus && poser(t.getKey(), new ItemStack(i), true).isEmpty()) { // il y reste de la place
						plus = t.getValue();
						mieux = t.getKey();
					}
			for (Map.Entry<TileEntity, Integer> t : x.getValue().entrySet())
				if (mieux != null && t.getKey() != mieux && t.getValue() <= plus) {
					TileEntity vers = mieux;
					fait |= sortir(t.getKey(), s -> s.getItem() == i && pourTiroir(s), s -> poser(vers, s, false), 64);
				}
			if (fait)
				return true;
		}
		return false;
	}

	private static boolean pourTiroir(ItemStack s) {
		return !s.isEmpty() && s.getMaxStackSize() > 1 && !s.hasTag() && !s.isFood();
	}

	/** Passe au plus tant de piles de ce rangement ailleurs. Ce qui ne trouve pas de place ne bouge pas. */
	private static boolean sortir(TileEntity de, java.util.function.Predicate<ItemStack> f, java.util.function.UnaryOperator<ItemStack> vers, int piles) {
		IItemHandler k = cases(de);
		boolean fait = false;
		for (int i = 0; i < k.getSlots() && piles > 0; i++) {
			ItemStack la = k.getStackInSlot(i);
			if (la.isEmpty() || !f.test(la))
				continue;
			piles--;
			int n = la.getCount();
			ItemStack reste = vers.apply(la.copy());
			if (reste.getCount() < n) {
				k.extractItem(i, n - reste.getCount(), false);
				fait = true;
			}
		}
		if (fait)
			de.markDirty();
		return fait;
	}
}
