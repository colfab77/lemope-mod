package net.mcreator.lemopemod.crafts;

import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;

import java.util.List;
import java.util.Collections;
import java.util.Arrays;
import java.util.ArrayList;

/** Une façon de fabriquer quelque chose : où, avec quoi, ce que ça donne, et une petite note. */
public final class Fiche {
	/** Une case de la fiche : les objets possibles (ils défilent) et sa place dans la grille. */
	public static final class Case {
		public final int colonne, ligne;
		public final List<ItemStack> choix;

		Case(int colonne, int ligne, List<ItemStack> choix) {
			this.colonne = colonne;
			this.ligne = ligne;
			this.choix = choix;
		}

		public boolean contient(Item i) {
			for (ItemStack s : choix)
				if (s.getItem() == i)
					return true;
			return false;
		}
	}

	public final Lieu lieu;
	public final List<Case> entrees = new ArrayList<>();
	public final List<ItemStack> sorties = new ArrayList<>();
	/** La recette de Minecraft, ou null pour une machine du mod. */
	public IRecipe<?> recette;
	public String note = "";

	Fiche(Lieu lieu) {
		this.lieu = lieu;
	}

	Fiche avec(ItemStack... choix) {
		return avec(Arrays.asList(choix));
	}

	/** Un ingrédient de plus, à la suite (3 par ligne). */
	Fiche avec(List<ItemStack> choix) {
		List<ItemStack> l = new ArrayList<>();
		for (ItemStack s : choix)
			if (!s.isEmpty())
				l.add(s);
		int n = entrees.size();
		if (!l.isEmpty())
			entrees.add(new Case(n % 3, n / 3, l));
		return this;
	}

	Fiche avec(Ingredient i, int colonne, int ligne) {
		ItemStack[] l = i.getMatchingStacks();
		if (l.length > 0)
			entrees.add(new Case(colonne, ligne, Arrays.asList(l)));
		return this;
	}

	Fiche donne(ItemStack s) {
		if (!s.isEmpty())
			sorties.add(s);
		return this;
	}

	Fiche note(String n) {
		note = note.isEmpty() ? n : note + " " + n;
		return this;
	}

	/** Une fiche sans ingrédient ou sans résultat (objet disparu) n'est pas montrée. */
	boolean complete() {
		return !entrees.isEmpty() && !sorties.isEmpty();
	}

	public int colonnes() {
		int n = 1;
		for (Case c : entrees)
			n = Math.max(n, c.colonne + 1);
		return n;
	}

	public int lignes() {
		int n = 1;
		for (Case c : entrees)
			n = Math.max(n, c.ligne + 1);
		return n;
	}

	/** Le joueur a-t-il de quoi la faire avec ces objets ? */
	public boolean faisable(List<ItemStack> sac) {
		int[] reste = new int[sac.size()];
		for (int i = 0; i < reste.length; i++)
			reste[i] = sac.get(i).getCount();
		List<Case> l = new ArrayList<>(entrees);
		// les cases qui acceptent le moins d'objets se servent d'abord
		Collections.sort(l, (a, b) -> a.choix.size() - b.choix.size());
		for (Case c : l) {
			int faut = c.choix.get(0).getCount();
			for (int i = 0; i < reste.length && faut > 0; i++)
				if (reste[i] > 0 && c.contient(sac.get(i).getItem())) {
					int n = Math.min(faut, reste[i]);
					reste[i] -= n;
					faut -= n;
				}
			if (faut > 0)
				return false;
		}
		return true;
	}
}
