package net.mcreator.lemopemod.utilitaires;

import net.minecraftforge.items.wrapper.PlayerMainInvWrapper;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.common.crafting.IShapedRecipe;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.network.play.server.SSetSlotPacket;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ICraftingRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.container.Slot;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.inventory.Inventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;
import java.util.function.Predicate;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

/** La fenetre des deux etablis. Le joueur voit et demande ; tout ce qui bouge des objets se passe sur le serveur. */
public class EtabliMenu extends LemopeMenu {
	public static final int RESULTAT = 9;
	private final Etabli.TE te;
	public final boolean relie;
	private static final int MAX_SORTES = 500;
	/** Ce que contiennent les coffres relies (une ligne par sorte), et combien il y en a : le serveur l'envoie au joueur. */
	public final List<ItemStack> proches = new ArrayList<>();
	public int coffresRelies;
	private List<Voisins.Rangement> coffres;
	private int faits;
	private boolean envoye;

	public EtabliMenu(int id, PlayerInventory inv, PacketBuffer b) {
		super(Utilitaires.etabliMenu, id, inv, b, 9, false);
		TileEntity t = world.getTileEntity(new BlockPos(x, y, z));
		te = t instanceof Etabli.TE ? (Etabli.TE) t : new Etabli.TE();
		relie = te.hasWorld() && te.getBlockState().getBlock() instanceof Etabli && ((Etabli) te.getBlockState().getBlock()).relie;
		lier(te.cases, te);
		for (int i = 0; i < 9; i++)
			slot(i, 30 + i % 3 * 18, 18 + i / 3 * 18);
		custom(RESULTAT, new CaseResultat(124, 36));
		playerInventory(inv, 8, 94);
	}

	private class CaseResultat extends Slot {
		CaseResultat(int x, int y) {
			super(new Inventory(1), 0, x, y);
		}

		@Override
		public ItemStack getStack() {
			return te.resultat();
		}

		@Override
		public boolean getHasStack() {
			return !getStack().isEmpty();
		}

		@Override
		public void putStack(ItemStack s) {
			te.resultat(s);
		}

		@Override
		public ItemStack decrStackSize(int n) {
			return te.sortir();
		}

		@Override
		public boolean isItemValid(ItemStack s) {
			return false;
		}

		@Override
		public ItemStack onTake(PlayerEntity p, ItemStack pris) {
			if (!p.world.isRemote)
				te.consommer(p, pris, coffres());
			return pris;
		}
	}

	/** Les coffres autour, cherches une fois par clic ; null pour l'etabli simple. */
	private List<Voisins.Rangement> coffres() {
		if (relie && coffres == null)
			coffres = Voisins.autour(world, te.getPos());
		return coffres;
	}

	@Override
	public ItemStack slotClick(int slotId, int dragType, ClickType type, PlayerEntity player) {
		coffres = null;
		faits = 0;
		// le bloc vient d'etre casse : sa grille est deja par terre
		if (!world.isRemote && !canInteractWith(player))
			return ItemStack.EMPTY;
		ItemStack s = super.slotClick(slotId, dragType, type, player);
		if (slotId == RESULTAT && player instanceof ServerPlayerEntity) {
			// le joueur a devine de son cote ce qui allait se passer : on lui renvoie la verite
			((ServerPlayerEntity) player).sendContainerToPlayer(this);
			envoyerStock((ServerPlayerEntity) player);
		} else if (player instanceof ServerPlayerEntity) // pendant un clic, Minecraft tait les autres cases qui changent : ici, le resultat
			((ServerPlayerEntity) player).connection.sendPacket(new SSetSlotPacket(windowId, RESULTAT, te.resultat()));
		coffres = null;
		return s;
	}

	/** Un double clic ne ramasse pas le resultat. */
	@Override
	public boolean canMergeSlot(ItemStack s, Slot c) {
		return c.slotNumber != RESULTAT && super.canMergeSlot(s, c);
	}

	/** Maj + clic sur le resultat : on fabrique tant qu'il reste de quoi. Relie aux coffres, on s'arrete a une pile. */
	@Override
	public ItemStack transferStackInSlot(PlayerEntity p, int index) {
		if (index != RESULTAT)
			return super.transferStackInSlot(p, index);
		if (p.world.isRemote)
			return ItemStack.EMPTY;
		ItemStack r = te.resultat();
		if (r.isEmpty() || faits >= 64 || relie && faits > 0 && (faits + 1) * r.getCount() > r.getMaxStackSize() || !tient(p.inventory, r))
			return ItemStack.EMPTY;
		faits++;
		r = te.sortir();
		te.consommer(p, r, coffres());
		ItemStack copie = r.copy();
		mergeItemStack(r, customSlotCount(), inventorySlots.size(), true);
		if (!r.isEmpty())
			p.dropItem(r, false);
		return copie;
	}

	private static boolean tient(PlayerInventory inv, ItemStack r) {
		int n = r.getCount();
		for (ItemStack s : inv.mainInventory) {
			if (s.isEmpty())
				return true;
			if (ItemHandlerHelper.canItemStacksStack(s, r))
				n -= s.getMaxStackSize() - s.getCount();
		}
		return n <= 0;
	}

	// ---------------------------------------------------------------- placer une recette depuis le guide des crafts

	/** On ne sacrifie pas un outil use, enchante ou renomme (comme le livre de recettes de Minecraft). */
	private static boolean ordinaire(ItemStack s) {
		return !s.isDamaged() && !s.isEnchanted() && !s.hasDisplayName();
	}

	private void placer(ServerPlayerEntity p, ICraftingRecipe r, boolean tout) {
		Ingredient[] plan = new Ingredient[9];
		int large = r instanceof IShapedRecipe ? ((IShapedRecipe<?>) r).getRecipeWidth() : 3, k = 0;
		boolean rien = true;
		for (Ingredient i : r.getIngredients()) {
			int place = k / large * 3 + k % large;
			k++;
			if (i.hasNoMatchingItems())
				continue;
			if (place >= 9)
				return;
			plan[place] = i;
			rien = false;
		}
		if (rien)
			return;
		// la meme recette est deja en place, aux memes cases : on en ajoute. Sinon on rend d'abord la grille.
		boolean enPlace = te.recette() == r;
		for (int i = 0; i < 9; i++)
			enPlace &= plan[i] == null ? te.cases.getStackInSlot(i).isEmpty() : plan[i].test(te.cases.getStackInSlot(i));
		if (!enPlace && !vider(p)) {
			Utilitaires.dire(p, TextFormatting.GOLD, "Ton sac est plein : vide d'abord la grille.");
			return;
		}
		List<IItemHandler> sources = new ArrayList<>();
		sources.add(new PlayerMainInvWrapper(p.inventory));
		if (relie)
			sources.addAll(Voisins.inventaires(Voisins.autour(world, te.getPos())));
		int fois = 0;
		for (int max = tout ? 64 : 1; fois < max; fois++) {
			// 1. on cherche tout, sans rien prendre
			int[][] choix = new int[9][];
			Map<Long, Integer> pris = new HashMap<>();
			for (int i = 0; i < 9; i++) {
				if (plan[i] == null)
					continue;
				ItemStack deja = te.cases.getStackInSlot(i);
				if (!deja.isEmpty() && deja.getCount() >= deja.getMaxStackSize()) {
					fini(p);
					return;
				}
				Ingredient ing = plan[i];
				choix[i] = Voisins.chercher(sources, pris, s -> deja.isEmpty() ? ing.test(s) && ordinaire(s) : ItemHandlerHelper.canItemStacksStack(deja, s));
				if (choix[i] == null) {
					if (fois == 0)
						Utilitaires.dire(p, TextFormatting.GOLD, "Il manque : " + ing.getMatchingStacks()[0].getDisplayName().getString() + ".");
					fini(p);
					return;
				}
			}
			// 2. chaque objet va directement de son coffre a sa case
			for (int i = 0; i < 9; i++) {
				if (choix[i] == null)
					continue;
				ItemStack x = sources.get(choix[i][0]).extractItem(choix[i][1], 1, false);
				if (x.isEmpty())
					continue;
				ItemStack n = te.cases.getStackInSlot(i).copy();
				if (n.isEmpty())
					n = x;
				else
					n.grow(x.getCount());
				te.cases.setStackInSlot(i, n);
			}
		}
		fini(p);
	}

	private void fini(ServerPlayerEntity p) {
		p.inventory.markDirty();
		detectAndSendChanges();
		envoyerStock(p);
	}

	/** Rend la grille au joueur ; faux si tout ne tient pas dans son sac (le reste ne bouge pas). */
	private boolean vider(ServerPlayerEntity p) {
		for (int i = 0; i < 9; i++) {
			ItemStack s = te.cases.getStackInSlot(i).copy();
			if (s.isEmpty())
				continue;
			// en creatif, un inventaire plein detruirait l'objet
			if (p.isCreative() && p.inventory.getFirstEmptyStack() < 0)
				return false;
			p.inventory.addItemStackToInventory(s);
			te.cases.setStackInSlot(i, s.isEmpty() ? ItemStack.EMPTY : s);
			if (!s.isEmpty())
				return false;
		}
		return true;
	}

	/** Dit au joueur ce que contiennent les coffres relies, si cela a change depuis la derniere fois. */
	void envoyerStock(ServerPlayerEntity p) {
		if (!relie)
			return;
		List<Voisins.Rangement> l = Voisins.autour(world, te.getPos());
		List<ItemStack> tout = Voisins.contenu(l);
		if (tout.size() > MAX_SORTES)
			tout = new ArrayList<>(tout.subList(0, MAX_SORTES));
		boolean pareil = envoye && l.size() == coffresRelies && tout.size() == proches.size();
		for (int i = 0; pareil && i < tout.size(); i++)
			pareil = ItemStack.areItemStacksEqual(tout.get(i), proches.get(i));
		if (pareil)
			return;
		envoye = true;
		coffresRelies = l.size();
		proches.clear();
		proches.addAll(tout);
		Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p), new Stock(windowId, coffresRelies, tout));
	}

	/** Une fois par seconde : un ami ou un entonnoir a pu toucher aux coffres. */
	@Override
	public void serverTick(ServerPlayerEntity p) {
		if (relie && p.ticksExisted % 20 == 0)
			envoyerStock(p);
	}

	/** Clic dans la liste des coffres. Main vide : prendre une pile (ou un seul). Un objet en main : le ranger. */
	private void clicListe(ServerPlayerEntity p, int ligne, Item objet, boolean unSeul, boolean dansLeSac) {
		if (!relie)
			return;
		List<Voisins.Rangement> l = Voisins.autour(world, te.getPos());
		ItemStack main = p.inventory.getItemStack();
		if (!main.isEmpty()) {
			ItemStack reste = Voisins.ranger(l, main);
			if (reste.getCount() == main.getCount())
				Utilitaires.dire(p, TextFormatting.GOLD, "Aucun coffre n'a déjà cet objet, ou il n'y a plus de place.");
			p.inventory.setItemStack(reste);
		} else if (ligne >= 0 && ligne < proches.size() && proches.get(ligne).getItem() == objet) { // sinon la liste vient de changer
			ItemStack modele = proches.get(ligne);
			if (dansLeSac && !tient(p.inventory, ItemHandlerHelper.copyStackWithSize(modele, 1)))
				return;
			ItemStack pris = Voisins.prendre(l, modele, unSeul ? 1 : modele.getMaxStackSize());
			if (dansLeSac) {
				mergeItemStack(pris, customSlotCount(), inventorySlots.size(), false);
				mergeItemStack(pris, customSlotCount(), inventorySlots.size(), false);
			}
			// ce qui ne tient pas dans le sac reste au bout de la souris
			p.inventory.setItemStack(pris);
		}
		p.connection.sendPacket(new SSetSlotPacket(-1, -1, p.inventory.getItemStack()));
		detectAndSendChanges();
		envoyerStock(p);
	}

	/** Serveur vers joueur. */
	public static class Stock {
		public final int fenetre, coffres;
		public final List<ItemStack> stock;

		Stock(int fenetre, int coffres, List<ItemStack> stock) {
			this.fenetre = fenetre;
			this.coffres = coffres;
			this.stock = stock;
		}

		public Stock(PacketBuffer b) {
			fenetre = b.readVarInt();
			coffres = b.readVarInt();
			stock = new ArrayList<>();
			for (int n = b.readVarInt(); n > 0; n--) {
				ItemStack s = b.readItemStack();
				s.setCount(b.readVarInt());
				stock.add(s);
			}
		}

		public static void encode(Stock m, PacketBuffer b) {
			b.writeVarInt(m.fenetre);
			b.writeVarInt(m.coffres);
			b.writeVarInt(m.stock.size());
			for (ItemStack s : m.stock) { // le nombre a part : dans une pile, il tient sur un octet
				b.writeItemStack(ItemHandlerHelper.copyStackWithSize(s, 1));
				b.writeVarInt(s.getCount());
			}
		}

		public static void handle(Stock m, Supplier<NetworkEvent.Context> ctx) {
			ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
					() -> () -> net.mcreator.lemopemod.utilitaires.client.UtilitairesClient.recevoir(m)));
			ctx.get().setPacketHandled(true);
		}
	}

	/** Joueur vers serveur : un clic dans la liste des coffres. */
	public static class ClicListe {
		private final int fenetre, ligne, objet;
		private final boolean unSeul, dansLeSac;

		public ClicListe(int fenetre, int ligne, ItemStack objet, boolean unSeul, boolean dansLeSac) {
			this(fenetre, ligne, Item.getIdFromItem(objet.getItem()), unSeul, dansLeSac);
		}

		private ClicListe(int fenetre, int ligne, int objet, boolean unSeul, boolean dansLeSac) {
			this.fenetre = fenetre;
			this.ligne = ligne;
			this.objet = objet;
			this.unSeul = unSeul;
			this.dansLeSac = dansLeSac;
		}

		public ClicListe(PacketBuffer b) {
			this(b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readBoolean(), b.readBoolean());
		}

		public static void encode(ClicListe m, PacketBuffer b) {
			b.writeVarInt(m.fenetre);
			b.writeVarInt(m.ligne);
			b.writeVarInt(m.objet);
			b.writeBoolean(m.unSeul);
			b.writeBoolean(m.dansLeSac);
		}

		public static void handle(ClicListe m, Supplier<NetworkEvent.Context> ctx) {
			ctx.get().enqueueWork(() -> {
				ServerPlayerEntity p = ctx.get().getSender();
				if (p != null && !p.isSpectator() && p.openContainer instanceof EtabliMenu && p.openContainer.windowId == m.fenetre
						&& p.openContainer.canInteractWith(p))
					((EtabliMenu) p.openContainer).clicListe(p, m.ligne, Item.getItemById(m.objet), m.unSeul, m.dansLeSac);
			});
			ctx.get().setPacketHandled(true);
		}
	}

	/** Joueur vers serveur : mettre cette recette dans la grille. */
	public static class Placer {
		private final int fenetre;
		private final ResourceLocation recette;
		private final boolean tout;

		public Placer(int fenetre, ResourceLocation recette, boolean tout) {
			this.fenetre = fenetre;
			this.recette = recette;
			this.tout = tout;
		}

		public Placer(PacketBuffer b) {
			this(b.readVarInt(), b.readResourceLocation(), b.readBoolean());
		}

		public static void encode(Placer m, PacketBuffer b) {
			b.writeVarInt(m.fenetre);
			b.writeResourceLocation(m.recette);
			b.writeBoolean(m.tout);
		}

		public static void handle(Placer m, Supplier<NetworkEvent.Context> ctx) {
			ctx.get().enqueueWork(() -> {
				ServerPlayerEntity p = ctx.get().getSender();
				if (p == null || p.isSpectator() || !(p.openContainer instanceof EtabliMenu) || p.openContainer.windowId != m.fenetre
						|| !p.openContainer.canInteractWith(p))
					return;
				IRecipe<?> r = p.world.getRecipeManager().getRecipe(m.recette).orElse(null);
				if (r instanceof ICraftingRecipe && r.getType() == IRecipeType.CRAFTING && r.canFit(3, 3))
					((EtabliMenu) p.openContainer).placer(p, (ICraftingRecipe) r, m.tout);
			});
			ctx.get().setPacketHandled(true);
		}
	}
}
