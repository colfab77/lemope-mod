package net.mcreator.lemopemod.village;

import net.minecraft.tags.ItemTags;
import net.minecraft.item.ItemStack;

/** Les sortes de nourriture. Le pain suffit a un nouveau venu ; plus le rang monte, plus la table doit etre variee. */
public enum Aliment {
	PAIN("pain", "pain", "bread", "galette", "croissant", "pop_corn", "riz"), VIANDE("viande", "viande", "jambon", "saucisse", "boeuf", "poulet"), //
	POISSON("poisson", "poisson", "saumon", "sushi", "salmon", "cod", "fish"), LEGUME("légumes"), //
	FRUIT("fruits", "apple", "berries", "melon", "fraise", "myrtille", "cerise", "orange", "citron", "peche", "poire", "raisin", "noixdecoco", "fruit"), //
	LAITAGE("fromage", "fromage", "tomme", "creme"), DOUCEUR("douceurs", "tarte", "confiture", "miel", "honey", "cookie", "cake", "_pie", "compote", "choco");

	public final String titre;
	private final String[] mots;

	Aliment(String titre, String... mots) {
		this.titre = titre;
		this.mots = mots;
	}

	private boolean dit(String nom) {
		for (String m : mots)
			if (nom.contains(m))
				return true;
		return false;
	}

	/** La sorte de cette nourriture : son nom d'abord ; soupes, salades et champignons comptent comme des legumes. */
	static Aliment de(ItemStack s) {
		String n = s.getItem().getRegistryName() == null ? "" : s.getItem().getRegistryName().getPath();
		if (s.getItem().isIn(ItemTags.FISHES) || POISSON.dit(n))
			return POISSON;
		if (s.getItem().getFood() != null && s.getItem().getFood().isMeat())
			return VIANDE;
		for (Aliment a : new Aliment[]{DOUCEUR, LAITAGE, PAIN, VIANDE, FRUIT})
			if (a.dit(n))
				return a;
		return LEGUME;
	}

	/** Combien de sortes il faut a ce rang, dans une cite de cet age : le pain au minimum, puis de plus en plus varie. */
	public static int sortes(Economie.Rang r, int age) {
		return r == Economie.Rang.NOUVEAU ? 1 : r == Economie.Rang.ARTISAN ? age >= 3 ? 3 : 2 : age >= 5 ? 6 : age >= 4 ? 5 : 4;
	}
}
