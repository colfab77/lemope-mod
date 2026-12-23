package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.NonNullList;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;

import java.util.List;
import java.util.Comparator;
import java.util.ArrayList;

/** Un onglet du menu creatif, avec ses objets dans l'ordre ecrit dans Onglets. */
public class Onglet extends ItemGroup {
	private final String icone;
	/** Identifiants ou motifs (« cerisier_* », « *_spawn_egg »), dans l'ordre d'affichage. */
	final List<String> motifs = new ArrayList<>();

	Onglet(String nom, String icone, String... lignes) {
		super(nom);
		this.icone = icone;
		for (String ligne : lignes)
			for (String motif : ligne.trim().split("\\s+"))
				motifs.add(motif);
	}

	static Item objet(String id) {
		Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", id));
		return i == null ? Items.AIR : i;
	}

	/** Place de l'objet dans l'onglet : son nom exact, sinon le motif le plus long (le plus precis) qui lui va, sinon -1. */
	int place(String id) {
		int place = -1;
		for (int i = 0; i < motifs.size(); i++) {
			String motif = motifs.get(i);
			if (motif.equals(id))
				return i;
			if (correspond(motif, id) && (place < 0 || motif.length() > motifs.get(place).length()))
				place = i;
		}
		return place;
	}

	/** Precision du rangement de cet objet ici : 0 s'il n'y est pas ecrit, le plus grand possible si c'est son nom exact. */
	int precision(String id) {
		int place = place(id);
		return place < 0 ? 0 : motifs.get(place).equals(id) ? Integer.MAX_VALUE : motifs.get(place).length();
	}

	private static boolean correspond(String motif, String id) {
		int etoile = motif.indexOf('*');
		if (etoile < 0)
			return false;
		String debut = motif.substring(0, etoile), fin = motif.substring(etoile + 1);
		return id.length() >= debut.length() + fin.length() && id.startsWith(debut) && id.endsWith(fin);
	}

	/** Les objets de l'onglet qui ne sont ecrits nulle part (pour l'essai visuel). */
	public List<String> nonRanges(List<ItemStack> objets) {
		List<String> l = new ArrayList<>();
		for (ItemStack s : objets)
			if (place(s.getItem().getRegistryName().getPath()) < 0)
				l.add(s.getItem().getRegistryName().getPath());
		return l;
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public ItemStack createIcon() {
		Item i = objet(icone);
		return new ItemStack(i == Items.AIR ? Items.CHEST : i);
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public void fill(NonNullList<ItemStack> liste) {
		super.fill(liste);
		// le tri garde l'ordre d'origine a place egale ; les objets non ranges vont a la fin
		liste.sort(Comparator.comparingInt((ItemStack s) -> {
			int p = place(s.getItem().getRegistryName().getPath());
			return p < 0 ? Integer.MAX_VALUE : p;
		}));
	}
}
