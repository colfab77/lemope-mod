package net.mcreator.lemopemod.stockage;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.Capability;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.network.NetworkManager;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.BlockState;

import javax.annotation.Nullable;

import java.util.UUID;

/** Contenu d'un tiroir : pour chaque case, le type d'objet et son nombre. */
public class TiroirTE extends TileEntity {
	public int cases;
	public final ItemStack[] type = new ItemStack[4];
	public final int[] nombre = new int[4];
	public int multiplicateur = 1;
	public boolean verrou, videTout;
	/** Amelioration « Acces du fermier » : le squelette fermier peut y prendre ses graines (pas d'amelioration de capacite avec). */
	public boolean fermier;
	public String bois = "";
	private long dernierClic;
	private UUID dernierJoueur;
	private final LazyOptional<IItemHandler> cap = LazyOptional.of(() -> new Poignee());

	public TiroirTE() {
		this(1);
	}

	public TiroirTE(int cases) {
		super(Stockage.tiroirTE);
		this.cases = cases;
		for (int i = 0; i < 4; i++)
			type[i] = ItemStack.EMPTY;
	}

	/** Piles par case : 8 pour le simple, 4 pour le double, 2 pour le quadruple, fois l'amelioration. */
	public int capacite(int c) {
		int piles = cases == 1 ? 8 : cases == 2 ? 4 : 2;
		int pile = type[c].isEmpty() ? 64 : type[c].getMaxStackSize();
		return piles * pile * multiplicateur;
	}

	public boolean vide() {
		for (int n : nombre)
			if (n > 0)
				return false;
		return true;
	}

	public boolean accepte(int c, ItemStack s) {
		return !s.isEmpty() && (type[c].isEmpty() || ItemStack.areItemsEqual(type[c], s) && ItemStack.areItemStackTagsEqual(type[c], s));
	}

	/** Range s dans la case c ; rend ce qui ne rentre pas. */
	public ItemStack inserer(int c, ItemStack s, boolean simuler) {
		if (!accepte(c, s))
			return s;
		int place = capacite(c) - nombre[c];
		int n = Math.min(place, s.getCount());
		if (!simuler && n > 0) {
			if (type[c].isEmpty()) {
				type[c] = s.copy();
				type[c].setCount(1);
			}
			nombre[c] += n;
			changer();
		}
		if (videTout && !simuler)
			return ItemStack.EMPTY; // le surplus est detruit
		if (n >= s.getCount())
			return ItemStack.EMPTY;
		ItemStack r = s.copy();
		r.shrink(n);
		return r;
	}

	public ItemStack extraire(int c, int n, boolean simuler) {
		if (type[c].isEmpty() || nombre[c] <= 0)
			return ItemStack.EMPTY;
		n = Math.min(n, Math.min(nombre[c], type[c].getMaxStackSize()));
		ItemStack r = type[c].copy();
		r.setCount(n);
		if (!simuler) {
			nombre[c] -= n;
			if (nombre[c] <= 0 && !verrou)
				type[c] = ItemStack.EMPTY;
			changer();
		}
		return r;
	}

	public void clicDroit(PlayerEntity j, int c) {
		long t = world.getGameTime();
		boolean double_ = t - dernierClic < 10 && j.getUniqueID().equals(dernierJoueur);
		dernierClic = t;
		dernierJoueur = j.getUniqueID();
		ItemStack tenu = j.getHeldItemMainhand();
		if (double_) {
			int range = 0;
			for (int i = 0; i < j.inventory.mainInventory.size(); i++) {
				ItemStack s = j.inventory.mainInventory.get(i);
				if (!s.isEmpty() && !type[c].isEmpty() && accepte(c, s)) {
					int avant = s.getCount();
					ItemStack r = inserer(c, s, false);
					range += avant - r.getCount();
					j.inventory.mainInventory.set(i, r);
				}
			}
			if (range > 0)
				world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.4f, 1.3f);
			return;
		}
		if (tenu.isEmpty()) {
			if (type[c].isEmpty())
				TiroirBlock.dire(j, TextFormatting.GRAY + "Clic droit avec un objet pour le ranger. Double clic : tous les mêmes. Clic gauche : prendre.");
			else
				TiroirBlock.dire(j, TextFormatting.GOLD + type[c].getDisplayName().getString() + TextFormatting.GRAY + " : " + nombre[c] + " / " + capacite(c));
			return;
		}
		ItemStack r = inserer(c, tenu, false);
		if (r.getCount() != tenu.getCount()) {
			j.setHeldItem(net.minecraft.util.Hand.MAIN_HAND, r);
			world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.3f, 1.5f);
		} else if (!accepte(c, tenu))
			TiroirBlock.dire(j, TextFormatting.RED + "Cette case garde déjà un autre objet.");
		else
			TiroirBlock.dire(j, TextFormatting.RED + "Case pleine : ajoute une amélioration de capacité.");
	}

	public void prendre(PlayerEntity j, int c, boolean un) {
		ItemStack s = extraire(c, un ? 1 : 64, false);
		if (s.isEmpty())
			return;
		if (!j.inventory.addItemStackToInventory(s))
			j.dropItem(s, false);
		world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.3f, 1f);
	}

	public void installer(PlayerEntity j, ItemStack s) {
		AmeliorationItem a = (AmeliorationItem) s.getItem();
		if (a.fermier()) {
			if (fermier)
				return;
			if (multiplicateur > 1) {
				TiroirBlock.dire(j, TextFormatting.RED + "Retire d'abord l'amélioration de capacité : l'accès du fermier ne marche qu'avec un tiroir de base.");
				return;
			}
			fermier = true;
			TiroirBlock.dire(j, TextFormatting.GREEN + "Accès du fermier : le squelette fermier (totem à " + net.mcreator.lemopemod.invocation.TiroirsFermier.PORTEE
					+ " blocs) peut prendre ses graines ici.");
		} else if (a.multiplicateur > 0) {
			if (fermier) {
				TiroirBlock.dire(j, TextFormatting.RED + "Ce tiroir a l'accès du fermier : pas d'amélioration de capacité avec.");
				return;
			}
			if (a.multiplicateur <= multiplicateur) {
				TiroirBlock.dire(j, TextFormatting.GRAY + "Ce tiroir a déjà une amélioration aussi bonne (×" + multiplicateur + ").");
				return;
			}
			ItemStack ancienne = AmeliorationItem.capacite(multiplicateur);
			multiplicateur = a.multiplicateur;
			if (!ancienne.isEmpty() && !j.inventory.addItemStackToInventory(ancienne))
				j.dropItem(ancienne, false);
			TiroirBlock.dire(j, TextFormatting.GREEN + "Capacité ×" + multiplicateur);
		} else if (a.verrou) {
			if (verrou)
				return;
			verrou = true;
			TiroirBlock.dire(j, TextFormatting.GREEN + "Verrou : les cases gardent leur objet, même vides.");
		} else {
			if (videTout)
				return;
			videTout = true;
			TiroirBlock.dire(j, TextFormatting.GREEN + "Vide-tout : le surplus est détruit.");
		}
		if (!j.abilities.isCreativeMode)
			s.shrink(1);
		changer();
	}

	public void retirerAmeliorations(PlayerEntity j) {
		int ancien = multiplicateur;
		multiplicateur = 1;
		for (int c = 0; c < cases; c++)
			if (nombre[c] > capacite(c)) {
				multiplicateur = ancien;
				TiroirBlock.dire(j, TextFormatting.RED + "Trop d'objets dedans pour retirer l'amélioration de capacité.");
				return;
			}
		java.util.List<ItemStack> rendu = new java.util.ArrayList<>();
		rendu.add(AmeliorationItem.capacite(ancien));
		if (verrou)
			rendu.add(AmeliorationItem.objet("amelioration_verrou"));
		if (videTout)
			rendu.add(AmeliorationItem.objet("amelioration_vide_tout"));
		if (fermier)
			rendu.add(AmeliorationItem.objet("amelioration_fermier"));
		verrou = videTout = fermier = false;
		for (int c = 0; c < cases; c++)
			if (nombre[c] <= 0)
				type[c] = ItemStack.EMPTY;
		for (ItemStack s : rendu)
			if (!s.isEmpty() && !j.inventory.addItemStackToInventory(s))
				j.dropItem(s, false);
		changer();
	}

	public void changer() {
		markDirty();
		if (world != null && !world.isRemote)
			world.notifyBlockUpdate(pos, getBlockState(), getBlockState(), 3);
	}

	// ------------------------------------------------------------------ sauvegarde

	public CompoundNBT ecrireContenu(CompoundNBT n) {
		ListNBT l = new ListNBT();
		for (int c = 0; c < cases; c++) {
			CompoundNBT e = new CompoundNBT();
			if (!type[c].isEmpty())
				e.put("type", type[c].write(new CompoundNBT()));
			e.putInt("n", nombre[c]);
			l.add(e);
		}
		n.put("cases", l);
		n.putInt("nbCases", cases);
		n.putInt("mult", multiplicateur);
		n.putBoolean("verrou", verrou);
		n.putBoolean("videTout", videTout);
		n.putBoolean("fermier", fermier);
		return n;
	}

	public void lireContenu(CompoundNBT n) {
		if (n.contains("nbCases"))
			cases = Math.max(1, Math.min(4, n.getInt("nbCases")));
		ListNBT l = n.getList("cases", 10);
		for (int c = 0; c < cases && c < l.size(); c++) {
			CompoundNBT e = l.getCompound(c);
			type[c] = e.contains("type") ? ItemStack.read(e.getCompound("type")) : ItemStack.EMPTY;
			nombre[c] = e.getInt("n");
		}
		multiplicateur = Math.max(1, n.getInt("mult"));
		verrou = n.getBoolean("verrou");
		videTout = n.getBoolean("videTout");
		fermier = n.getBoolean("fermier");
	}

	@Override
	public void read(BlockState state, CompoundNBT n) {
		super.read(state, n);
		lireContenu(n);
		bois = n.getString("bois");
	}

	@Override
	public CompoundNBT write(CompoundNBT n) {
		super.write(n);
		ecrireContenu(n);
		n.putString("bois", bois);
		return n;
	}

	@Override
	public CompoundNBT getUpdateTag() {
		return write(new CompoundNBT());
	}

	@Override
	public SUpdateTileEntityPacket getUpdatePacket() {
		return new SUpdateTileEntityPacket(pos, 0, getUpdateTag());
	}

	@Override
	public void onDataPacket(NetworkManager net, SUpdateTileEntityPacket pkt) {
		read(getBlockState(), pkt.getNbtCompound());
		if (world != null)
			world.notifyBlockUpdate(pos, getBlockState(), getBlockState(), 8); // recolore le bois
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

	/** Pour les entonnoirs et le controleur. */
	private class Poignee implements IItemHandler {
		@Override
		public int getSlots() {
			return cases;
		}

		@Override
		public ItemStack getStackInSlot(int slot) {
			if (type[slot].isEmpty() || nombre[slot] <= 0)
				return ItemStack.EMPTY;
			ItemStack s = type[slot].copy();
			s.setCount(Math.min(nombre[slot], s.getMaxStackSize()));
			return s;
		}

		@Override
		public ItemStack insertItem(int slot, ItemStack s, boolean simuler) {
			return inserer(slot, s, simuler);
		}

		@Override
		public ItemStack extractItem(int slot, int n, boolean simuler) {
			return extraire(slot, n, simuler);
		}

		@Override
		public int getSlotLimit(int slot) {
			return capacite(slot);
		}

		@Override
		public boolean isItemValid(int slot, ItemStack s) {
			return accepte(slot, s);
		}
	}
}
