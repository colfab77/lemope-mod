package net.mcreator.lemopemod.compagnon;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.common.Tags;

import net.minecraft.util.ResourceLocation;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.deco.SolsBiomes;

import java.util.Map;
import java.util.LinkedHashMap;

/**
 * La reserve de pierre : un simple compteur par sorte de bloc, qui ne prend aucune case (ni dans le sac du compagnon, ni chez
 * le joueur). Elle sert aussi a faire les ponts et a boucher l'eau et la lave. A reutiliser pour la void stone et les mineurs.
 */
public final class ReservePierre {
	/** 64 piles. */
	public static final int MAX = 4096;
	private final Map<Item, Integer> blocs = new LinkedHashMap<>();

	/** La roche commune, brute : ni les blocs tailles, ni les minerais. */
	public static boolean pierre(Item i) {
		if (!(i instanceof BlockItem) || i.getRegistryName() == null || i.getRegistryName().getPath().startsWith("polished"))
			return false;
		return Tags.Items.STONE.contains(i) || Tags.Items.COBBLESTONE.contains(i) || Tags.Items.NETHERRACK.contains(i) || i == Items.BLACKSTONE
				|| i == Items.BASALT || i == Items.END_STONE;
	}

	/** Tout ce qu'une galerie donne sans valeur : la roche, et aussi la terre, le sable et le gravier. */
	public static boolean deblai(Item i) {
		return pierre(i) || i == Items.DIRT || i == Items.COARSE_DIRT || i == Items.GRAVEL || Tags.Items.SAND.contains(i) || Tags.Items.SANDSTONE.contains(i)
				|| i instanceof BlockItem && SolsBiomes.naturel(((BlockItem) i).getBlock().getDefaultState());
	}

	public int total() {
		int n = 0;
		for (int k : this.blocs.values())
			n += k;
		return n;
	}

	/** Prend ce qui tient dans la reserve ; la pile garde le reste. */
	public void ajouter(ItemStack st) {
		int n = Math.min(st.getCount(), MAX - total());
		if (n <= 0)
			return;
		this.blocs.merge(st.getItem(), n, Integer::sum);
		st.shrink(n);
	}

	private Item plusGros(boolean pourPoser) {
		Item best = null;
		int n = 0;
		for (Map.Entry<Item, Integer> e : this.blocs.entrySet())
			if (e.getValue() > n && !(pourPoser && ((BlockItem) e.getKey()).getBlock() instanceof FallingBlock)) {
				best = e.getKey();
				n = e.getValue();
			}
		return best;
	}

	private void retirer(Item i, int n) {
		int reste = this.blocs.get(i) - n;
		if (reste > 0)
			this.blocs.put(i, reste);
		else
			this.blocs.remove(i);
	}

	/** Un bloc plein a poser (pont, bouchon) ; null si la reserve est vide. */
	BlockState prendreBloc() {
		Item i = plusGros(true);
		if (i == null)
			return null;
		retirer(i, 1);
		return ((BlockItem) i).getBlock().getDefaultState();
	}

	/** Une pile de la pierre la plus abondante. */
	public ItemStack pile() {
		Item i = plusGros(false);
		if (i == null)
			return ItemStack.EMPTY;
		ItemStack st = new ItemStack(i, Math.min(64, this.blocs.get(i)));
		retirer(i, st.getCount());
		return st;
	}

	ListNBT ecrire() {
		ListNBT l = new ListNBT();
		for (Map.Entry<Item, Integer> e : this.blocs.entrySet()) {
			CompoundNBT t = new CompoundNBT();
			t.putString("id", e.getKey().getRegistryName().toString());
			t.putInt("n", e.getValue());
			l.add(t);
		}
		return l;
	}

	void lire(ListNBT l) {
		this.blocs.clear();
		for (int k = 0; k < l.size(); k++) {
			Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(l.getCompound(k).getString("id")));
			if (i instanceof BlockItem && ((BlockItem) i).getBlock() != null && l.getCompound(k).getInt("n") > 0)
				this.blocs.put(i, l.getCompound(k).getInt("n"));
		}
	}
}
