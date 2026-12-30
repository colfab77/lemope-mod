package net.mcreator.lemopemod.utilitaires;

import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.CapabilityItemHandler;

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ShulkerBoxTileEntity;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.tileentity.BarrelTileEntity;
import net.minecraft.state.properties.ChestType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.stockage.TiroirTE;
import net.mcreator.lemopemod.stockage.CoffreBlock;

import java.util.function.Predicate;
import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Comparator;
import java.util.ArrayList;

/**
 * Les rangements autour d'un bloc : coffres, tonneaux, boites de Shulker, coffres et tiroirs du mod. Jamais les machines, ni les coffres de
 * tri, ni les etablis. Tout se fait sur le serveur, d'un seul coup : un objet n'est jamais a deux endroits.
 */
public final class Voisins {
	/** Portee sur les cotes, et vers le haut et le bas. */
	public static final int LARGE = 8, HAUT = 4;

	private Voisins() {
	}

	/** Un rangement : un coffre double n'en fait qu'un. */
	public static class Rangement {
		private final List<TileEntity> blocs = new ArrayList<>();
		private final List<IItemHandler> cases = new ArrayList<>();
		private double distance;

		private boolean la() {
			for (TileEntity t : blocs)
				if (t.isRemoved())
					return false;
			return true;
		}

		/** Garde-t-il deja cet objet ? (un tiroir verrouille compte, meme vide) */
		private boolean garde(Item objet) {
			if (blocs.get(0) instanceof TiroirTE) {
				TiroirTE t = (TiroirTE) blocs.get(0);
				for (int c = 0; c < t.cases; c++)
					if (!t.type[c].isEmpty() && t.type[c].getItem() == objet)
						return true;
				return false;
			}
			for (IItemHandler h : cases)
				for (int i = 0; i < h.getSlots(); i++)
					if (h.getStackInSlot(i).getItem() == objet)
						return true;
			return false;
		}

		private ItemStack ajouter(ItemStack s) {
			if (blocs.get(0) instanceof TiroirTE) {
				TiroirTE t = (TiroirTE) blocs.get(0);
				// seulement les cases qui ont deja cet objet, et jamais au-dela de leur place : un vide-tout detruirait le surplus
				for (int c = 0; c < t.cases && !s.isEmpty(); c++) {
					if (t.type[c].isEmpty() || !t.accepte(c, s))
						continue;
					int n = Math.min(s.getCount(), t.capacite(c) - t.nombre[c]);
					if (n > 0)
						t.inserer(c, s.split(n), false);
				}
				return s;
			}
			for (IItemHandler h : cases)
				if (!s.isEmpty())
					s = ItemHandlerHelper.insertItemStacked(h, s, false);
			return s;
		}
	}

	/** Les rangements autour, du plus proche au plus loin. */
	public static List<Rangement> autour(World w, BlockPos centre) {
		List<Rangement> l = new ArrayList<>();
		Set<BlockPos> vus = new HashSet<>();
		boolean guilde = false;
		for (int cx = centre.getX() - LARGE >> 4; cx <= centre.getX() + LARGE >> 4; cx++)
			for (int cz = centre.getZ() - LARGE >> 4; cz <= centre.getZ() + LARGE >> 4; cz++) {
				if (!w.isBlockLoaded(new BlockPos(cx << 4, centre.getY(), cz << 4)))
					continue;
				for (TileEntity t : new ArrayList<>(w.getChunk(cx, cz).getTileEntityMap().values())) {
					BlockPos p = t.getPos();
					if (t.isRemoved() || Math.abs(p.getX() - centre.getX()) > LARGE || Math.abs(p.getZ() - centre.getZ()) > LARGE
							|| Math.abs(p.getY() - centre.getY()) > HAUT || !vus.add(p))
						continue;
					Rangement r = new Rangement();
					r.blocs.add(t);
					r.distance = p.distanceSq(centre);
					if (t instanceof ChestTileEntity) {
						r.cases.add(new InvWrapper((ChestTileEntity) t));
						TileEntity moitie = moitie(w, t);
						if (moitie != null && vus.add(moitie.getPos())) {
							r.blocs.add(moitie);
							r.cases.add(new InvWrapper((ChestTileEntity) moitie));
						}
					} else if (t instanceof CoffreBlock.TE) {
						// tous les coffres de guilde ont le meme contenu : un seul compte
						boolean g = ((CoffreBlock.TE) t).coffre == net.mcreator.lemopemod.stockage.Coffre.GUILDE;
						if (g && guilde)
							continue;
						guilde |= g;
						r.cases.add(((CoffreBlock.TE) t).poignee());
					} else if (t instanceof BarrelTileEntity || t instanceof ShulkerBoxTileEntity || t instanceof TiroirTE)
						t.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).ifPresent(r.cases::add);
					if (!r.cases.isEmpty())
						l.add(r);
				}
			}
		l.sort(Comparator.comparingDouble(r -> r.distance));
		return l;
	}

	private static TileEntity moitie(World w, TileEntity t) {
		BlockState s = t.getBlockState();
		if (!(s.getBlock() instanceof ChestBlock) || s.get(ChestBlock.TYPE) == ChestType.SINGLE)
			return null;
		Direction d = s.get(ChestBlock.FACING);
		BlockPos p = t.getPos().offset(s.get(ChestBlock.TYPE) == ChestType.LEFT ? d.rotateY() : d.rotateYCCW());
		TileEntity m = w.isBlockLoaded(p) ? w.getTileEntity(p) : null;
		return m instanceof ChestTileEntity && !m.isRemoved() ? m : null;
	}

	/** Range la pile dans les rangements qui gardent deja cet objet ; rend ce qui n'a pas trouve de place. */
	public static ItemStack ranger(List<Rangement> l, ItemStack pile) {
		ItemStack s = pile.copy();
		Item objet = s.getItem();
		for (Rangement r : l)
			if (!s.isEmpty() && r.la() && r.garde(objet))
				s = r.ajouter(s);
		// plus de place nulle part : un tiroir « vide-tout » fait ce pour quoi le joueur l'a mis la
		for (Rangement r : l)
			if (!s.isEmpty() && r.la() && r.blocs.get(0) instanceof TiroirTE && ((TiroirTE) r.blocs.get(0)).videTout) {
				TiroirTE t = (TiroirTE) r.blocs.get(0);
				for (int c = 0; c < t.cases && !s.isEmpty(); c++)
					if (!t.type[c].isEmpty() && t.accepte(c, s))
						s = t.inserer(c, s, false);
			}
		return s;
	}

	/** Les inventaires de ces rangements, pour y chercher des ingredients. */
	public static List<IItemHandler> inventaires(List<Rangement> l) {
		List<IItemHandler> tous = new ArrayList<>();
		for (Rangement r : l)
			if (r.la())
				tous.addAll(r.cases);
		return tous;
	}

	/** Le meme objet pour le joueur : la date des aliments ne compte pas. */
	static boolean pareil(ItemStack a, ItemStack b) {
		return a.getItem() == b.getItem() && (a.getItem().isFood() || ItemStack.areItemsEqual(a, b) && ItemStack.areItemStackTagsEqual(a, b));
	}

	/** Tout ce qu'il y a dans ces rangements, une ligne par sorte d'objet, avec le vrai nombre (il peut depasser une pile). */
	static List<ItemStack> contenu(List<Rangement> l) {
		Map<Item, List<ItemStack>> sortes = new LinkedHashMap<>();
		for (Rangement r : l) {
			if (!r.la())
				continue;
			TiroirTE t = r.blocs.get(0) instanceof TiroirTE ? (TiroirTE) r.blocs.get(0) : null;
			for (IItemHandler h : r.cases)
				for (int i = 0; i < h.getSlots(); i++) {
					ItemStack s = h.getStackInSlot(i);
					if (s.isEmpty())
						continue;
					int n = t == null ? s.getCount() : t.nombre[i];
					ItemStack deja = null;
					for (ItemStack x : sortes.computeIfAbsent(s.getItem(), k -> new ArrayList<>()))
						if (pareil(x, s))
							deja = x;
					if (deja == null) {
						deja = s.copy();
						deja.setCount(n);
						sortes.get(s.getItem()).add(deja);
					} else
						deja.grow(n);
				}
		}
		List<ItemStack> tout = new ArrayList<>();
		sortes.values().forEach(tout::addAll);
		tout.sort(Comparator.comparing(s -> String.valueOf(s.getItem().getRegistryName())));
		return tout;
	}

	/** Prend jusqu'a n de ces objets, en une seule pile. */
	static ItemStack prendre(List<Rangement> l, ItemStack modele, int n) {
		ItemStack pile = ItemStack.EMPTY;
		for (IItemHandler h : inventaires(l))
			for (int i = 0; i < h.getSlots(); i++) {
				int reste = Math.min(n, modele.getMaxStackSize()) - pile.getCount();
				if (reste <= 0)
					return pile;
				ItemStack s = h.getStackInSlot(i);
				if (s.isEmpty() || !pareil(s, modele) || !pile.isEmpty() && !ItemHandlerHelper.canItemStacksStack(pile, s))
					continue;
				ItemStack x = h.extractItem(i, reste, false);
				if (pile.isEmpty())
					pile = x;
				else
					pile.grow(x.getCount());
			}
		return pile;
	}

	/** Ou prendre un objet de plus : {inventaire, case}, ou null. « pris » compte ce qui est deja reserve ; rien ne bouge encore. */
	static int[] chercher(List<IItemHandler> sources, Map<Long, Integer> pris, Predicate<ItemStack> bon) {
		for (int h = 0; h < sources.size(); h++)
			for (int s = 0; s < sources.get(h).getSlots(); s++) {
				ItemStack x = sources.get(h).getStackInSlot(s);
				long cle = (long) h << 32 | s;
				if (!x.isEmpty() && x.getCount() > pris.getOrDefault(cle, 0) && bon.test(x)) {
					pris.merge(cle, 1, Integer::sum);
					return new int[]{h, s};
				}
			}
		return null;
	}

	/**
	 * Remet un objet pareil dans chaque case vide de la grille (la date des aliments ne compte pas). Tout ou rien : une grille a moitie
	 * remplie donnerait une autre recette (deux fers et deux batons qui restent d'une pioche font une houe).
	 */
	static void remplir(List<Rangement> l, IItemHandlerModifiable grille, Map<Integer, ItemStack> modeles) {
		List<IItemHandler> sources = inventaires(l);
		Map<Long, Integer> pris = new HashMap<>();
		Map<Integer, int[]> choix = new HashMap<>();
		for (Map.Entry<Integer, ItemStack> e : modeles.entrySet()) {
			ItemStack m = e.getValue();
			int[] c = chercher(sources, pris, s -> ItemStack.areItemsEqual(s, m) && ItemStack.areItemStackTagsEqual(s, m));
			if (c == null && m.getItem().isFood())
				c = chercher(sources, pris, s -> s.getItem() == m.getItem());
			if (c == null)
				return;
			choix.put(e.getKey(), c);
		}
		choix.forEach((place, c) -> grille.setStackInSlot(place, sources.get(c[0]).extractItem(c[1], 1, false)));
	}
}
