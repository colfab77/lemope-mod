package net.mcreator.lemopemod.boissons;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.ArrayList;

/** Les recettes de la cuve de brassage et de l'alambic de cuivre. */
public final class Brassage {
	private Brassage() {
	}

	/** Cuve : resultat, puis paires ingredient / nombre. */
	public static final String[][] CUVE = {{"biere_blonde", "orge", "2", "cone_houblon", "1"}, {"biere_brune", "orge_grillee", "2", "cone_houblon", "1"},
			{"biere_profondeurs", "orge", "2", "champignon_profondeurs", "1"}, {"hydromel", "miel_fleurs", "2"}, {"hydromel_lavande", "miel_lavande", "2"},
			{"hydromel_arcanique", "miel_arcanique", "2"}, {"hydromel_givre", "miel_givre", "2"}, {"hydromel_ambre", "miel_ambre", "2"},
			{"hydromel_braise", "miel_braise", "2"}, {"hydromel_sanctuaire", "miel_sanctuaire", "2"}, {"cidre", "minecraft:apple", "3"},
			{"cidre_maudit", "pomme_macabre", "3"}, {"vin", "grappe_raisin", "3"}, {"sake", "riz", "3"}, {"mout_racine", "betterave_sucriere", "3"},
			{"mout_racine", "topinambour", "3"}, {"liqueur_morille", "morille", "2", "minecraft:sugar", "1"}};

	/** Alambic de cuivre : entree, additif (ou ""), resultat. */
	public static final String[][] ALAMBIC = {{"vin", "", "eau_de_vie"}, {"cidre", "", "eau_de_vie"}, {"mout_racine", "", "alcool_racine"},
			{"eau_de_vie", "cendre_dragon", "feu_dragon"}, {"biere_profondeurs", "", "whisky_profondeurs"}};

	public static Item item(String id) {
		Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id.contains(":") ? id : "lemopemodv2:" + id));
		return i == null || i == net.minecraft.item.Items.AIR ? null : i;
	}

	public static String id(ItemStack s) {
		if (s.isEmpty() || s.getItem().getRegistryName() == null)
			return "";
		ResourceLocation r = s.getItem().getRegistryName();
		return "minecraft".equals(r.getNamespace()) ? r.toString() : r.getPath();
	}

	private static Map<String, Integer> besoin(String[] r) {
		Map<String, Integer> m = new HashMap<>();
		for (int i = 1; i + 1 < r.length; i += 2)
			m.put(r[i], Integer.parseInt(r[i + 1]));
		return m;
	}

	/** Cet objet sert-il dans une recette de la cuve ? */
	public static boolean ingredient(String id) {
		for (String[] r : CUVE)
			if (besoin(r).containsKey(id))
				return true;
		return false;
	}

	/** Les ingredients deja dans la cuve, comptes par objet. */
	public static Map<String, Integer> compter(List<String> contenu) {
		Map<String, Integer> m = new LinkedHashMap<>();
		for (String c : contenu)
			m.merge(c, 1, Integer::sum);
		return m;
	}

	/** La boisson que donne exactement ce contenu, ou null. */
	public static String recette(List<String> contenu) {
		Map<String, Integer> m = compter(contenu);
		for (String[] r : CUVE)
			if (besoin(r).equals(m))
				return r[0];
		return null;
	}

	/** Ce contenu peut-il encore devenir une recette (en ajoutant des ingredients) ? */
	public static boolean possible(List<String> contenu) {
		Map<String, Integer> m = compter(contenu);
		for (String[] r : CUVE) {
			Map<String, Integer> b = besoin(r);
			boolean ok = true;
			for (Map.Entry<String, Integer> e : m.entrySet())
				if (b.getOrDefault(e.getKey(), 0) < e.getValue())
					ok = false;
			if (ok)
				return true;
		}
		return false;
	}

	public static String alambic(ItemStack entree, ItemStack additif) {
		String a = id(entree), b = id(additif);
		for (String[] r : ALAMBIC)
			if (r[0].equals(a) && r[1].equals(b))
				return r[2];
		return null;
	}

	public static List<String> recettesTexte() {
		List<String> l = new ArrayList<>();
		for (String[] r : CUVE) {
			StringBuilder s = new StringBuilder(r[0]).append(" : ");
			for (int i = 1; i + 1 < r.length; i += 2)
				s.append(i > 1 ? " + " : "").append(r[i + 1]).append(" ").append(r[i].replace("minecraft:", ""));
			l.add(s.toString());
		}
		return l;
	}
}
