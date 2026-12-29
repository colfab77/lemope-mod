package net.mcreator.lemopemod.village;

import net.minecraft.nbt.CompoundNBT;

import net.mcreator.lemopemod.village.Habitant.Caractere;
import net.mcreator.lemopemod.village.Aventurier.Classe;
import net.mcreator.lemopemod.decouverte.Lieu;

import java.util.Random;
import java.util.List;

/** Une mission affichee a la maison de guilde, ou en cours. Le calcul des chances est le meme pour la fenetre et pour le resultat. */
public class Mission {
	public static final String[] RANGS = {"F", "E", "D", "C", "B", "A", "S"};
	private static final float[] BESOIN = {4.5F, 7, 10, 14, 19, 25, 32};
	private static final int[] MINUTES = {4, 6, 9, 13, 18, 25, 35}, PAIE = {8, 15, 28, 50, 90, 150, 260};
	public static final int EQUIPE = 4;

	/** Les sortes de missions : ce que chaque force y compte (dans l'ordre d'Aventurier.STATS), le caractere qui aide, et ce qu'on y rapporte. */
	public enum Type {
		CHASSE("Chasse", new float[]{0.4F, 0.3F, 0.1F, 0.2F, 0}, Caractere.BRAVE, new String[]{"Chasser les gobelins", "Vider un nid d'araignées", "Éloigner les loups", "Traquer les pillards"}, //
				"minecraft:leather", 3, 8, 0, "minecraft:bone", 4, 10, 0, "minecraft:string", 4, 10, 0, "minecraft:gunpowder", 2, 6, 1, "minecraft:ender_pearl", 1, 3, 2, "lemopemodv2:essence_ombre", 1, 3, 2,
				"minecraft:blaze_rod", 1, 4, 3, "lemopemodv2:essence_feu", 2, 4, 4), //
		RECOLTE("Récolte", new float[]{0, 0.4F, 0.1F, 0.2F, 0.3F}, Caractere.GOURMAND, new String[]{"Cueillir des plantes rares", "Remplir les paniers", "Trouver des graines", "Rapporter du miel sauvage"}, //
				"minecraft:apple", 6, 14, 0, "minecraft:sweet_berries", 8, 16, 0, "minecraft:honeycomb", 3, 8, 0, "lemopemodv2:graine_coton", 2, 5, 0, "lemopemodv2:graine_piment", 2, 5, 1,
				"lemopemodv2:essence_rosee", 1, 3, 1, "lemopemodv2:graine_myrtille", 2, 5, 2, "lemopemodv2:essence_vie", 1, 3, 3), //
		ESCORTE("Escorte", new float[]{0.3F, 0.1F, 0, 0.5F, 0.1F}, Caractere.BATISSEUR, new String[]{"Escorter une caravane", "Accompagner des marchands", "Protéger des voyageurs", "Livrer un coffre scellé"}, //
				"minecraft:bread", 6, 12, 0, "lemopemodv2:coopperingot", 3, 8, 0, "minecraft:iron_ingot", 2, 6, 0, "minecraft:gold_ingot", 2, 5, 1, "minecraft:emerald", 1, 4, 2, "lemopemodv2:lingot_argent", 2, 6, 2), //
		EXPLORATION("Exploration", new float[]{0, 0.4F, 0.2F, 0.1F, 0.3F}, Caractere.CURIEUX, new String[]{"Explorer une grotte", "Dresser une carte", "Suivre un filon", "Retrouver un campement"}, //
				"minecraft:iron_ore", 4, 10, 0, "minecraft:coal", 8, 18, 0, "minecraft:lapis_lazuli", 4, 12, 0, "minecraft:gold_ore", 2, 6, 1, "minecraft:diamond", 1, 3, 2, "lemopemodv2:mithril_brut", 1, 4, 3,
				"lemopemodv2:orichalque_brut", 1, 4, 4, "lemopemodv2:adamantium_brut", 1, 3, 5, "lemopemodv2:aetherium", 1, 2, 6), //
		RUINES("Ruines", new float[]{0, 0.1F, 0.6F, 0.1F, 0.2F}, Caractere.REVEUR, new String[]{"Fouiller des ruines", "Lire des runes oubliées", "Apaiser un esprit", "Fermer une faille"}, //
				"minecraft:book", 2, 5, 0, "lemopemodv2:essence_arcane", 1, 3, 0, "minecraft:experience_bottle", 2, 6, 1, "lemopemodv2:cristal_ombre", 1, 2, 2, "lemopemodv2:cristal_aube", 1, 2, 3,
				"lemopemodv2:lingot_ithildin", 1, 3, 4), //
		BOSS("Monstre", new float[]{0.3F, 0.2F, 0.2F, 0.3F, 0}, Caractere.BRAVE, new String[]{"Abattre un géant", "Vaincre un chevalier corrompu", "Repousser une hydre", "Affronter un dragon"}, //
				"minecraft:diamond", 1, 4, 2, "minecraft:gold_ingot", 4, 9, 2, "minecraft:netherite_scrap", 1, 2, 4, "lemopemodv2:lingot_mithril", 1, 3, 3, "lemopemodv2:lingot_orichalque", 1, 3, 5,
				"lemopemodv2:lingot_adamantium", 1, 2, 6);

		public final String titre;
		private final float[] poids;
		final Caractere aide;
		private final String[] noms;
		/** Par quatre : objet, au moins, au plus, a partir de quelle difficulte. */
		final Object[] butin;

		Type(String titre, float[] poids, Caractere aide, String[] noms, Object... butin) {
			this.titre = titre;
			this.poids = poids;
			this.aide = aide;
			this.noms = noms;
			this.butin = butin;
		}

		/** Ce qu'on peut en rapporter a ce rang. */
		public java.util.List<net.minecraft.item.ItemStack> lots(int difficulte) {
			java.util.List<net.minecraft.item.ItemStack> l = new java.util.ArrayList<>();
			for (int i = 0; i < butin.length; i += 4) {
				net.minecraft.item.Item x = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation((String) butin[i]));
				if ((Integer) butin[i + 3] <= difficulte && x != null && x != net.minecraft.item.Items.AIR)
					l.add(new net.minecraft.item.ItemStack(x));
			}
			return l;
		}

		/** Pour les essais : les objets qui n'existent pas. */
		public static String absents() {
			StringBuilder s = new StringBuilder();
			for (Type t : values())
				for (int i = 0; i < t.butin.length; i += 4)
					if (!net.minecraftforge.registries.ForgeRegistries.ITEMS.containsKey(new net.minecraft.util.ResourceLocation((String) t.butin[i])))
						s.append(t.butin[i]).append(' ');
			return s.toString();
		}

		/** Les deux forces qui comptent le plus. */
		public String forces() {
			int a = 0, b = -1;
			for (int i = 1; i < poids.length; i++)
				if (poids[i] > poids[a]) {
					b = a;
					a = i;
				} else if (b < 0 || poids[i] > poids[b])
					b = i;
			return Aventurier.STATS[a] + ", " + Aventurier.STATS[b];
		}
	}

	public int id;
	public Type type = Type.CHASSE;
	public int difficulte;
	public String titre = "", lieu = "";
	/** Une fois partie : l'equipe (numeros d'habitants), les chances au depart, et le depart et le retour (heure du monde). */
	public int[] equipe = new int[0];
	public int chance;
	public long debut, fin;

	static Mission nouvelle(Random r, int id, int max) {
		Mission m = new Mission();
		m.id = id;
		m.difficulte = Math.max(0, max - r.nextInt(3));
		do
			m.type = Type.values()[r.nextInt(Type.values().length)];
		while (m.type == Type.BOSS && m.difficulte < 2);
		m.titre = m.type.noms[r.nextInt(m.type.noms.length)];
		m.lieu = Lieu.values()[r.nextInt(Lieu.values().length)].titre;
		return m;
	}

	public String rang() {
		return RANGS[difficulte];
	}

	/** Combien de temps elle dure, en tics. */
	public int duree() {
		return MINUTES[difficulte] * 1200;
	}

	public int paie() {
		return PAIE[difficulte] * (type == Type.ESCORTE ? 2 : 1);
	}

	/** Un echec peut tuer a partir du rang D. */
	public boolean mortelle() {
		return difficulte >= 2;
	}

	private static float note(Type t, Aventurier a) {
		float n = 0;
		for (int i = 0; i < t.poids.length; i++)
			n += t.poids[i] * a.stat(i);
		return n;
	}

	static boolean a(List<Habitant> l, Classe c) {
		return l.stream().anyMatch(h -> h.aventure.classe == c);
	}

	/** Les chances de reussite de cette equipe, en %. */
	public int chance(List<Habitant> l) {
		if (l.isEmpty())
			return 0;
		float mieux = 0, somme = 0, plus = 0;
		for (Habitant h : l) {
			float n = note(type, h.aventure);
			mieux = Math.max(mieux, n);
			somme += n;
			plus += h.caractere == type.aide ? 5 : 0;
			plus -= h.caractere == Caractere.CRAINTIF && (type == Type.CHASSE || type == Type.BOSS) ? 5 : 0;
			plus += h.caractere == Caractere.SOLITAIRE ? l.size() == 1 ? 10 : -3 : h.caractere == Caractere.BAVARD && l.size() > 1 ? 4 : 0;
		}
		if (a(l, Classe.GARDIEN) && a(l, Classe.SOIGNEUR))
			plus += 6; // l'un protege, l'autre soigne
		if (a(l, Classe.ECLAIREUR) && (type == Type.EXPLORATION || type == Type.RECOLTE || type == Type.ESCORTE))
			plus += 5;
		if (a(l, Classe.MAGE) && (type == Type.RUINES || type == Type.BOSS))
			plus += 5;
		float force = mieux + 0.7F * (somme - mieux);
		return Math.round(Math.max(5, Math.min(95, 60 + (force / BESOIN[difficulte] - 1) * 80 + plus)));
	}

	CompoundNBT ecrire() {
		CompoundNBT t = new CompoundNBT();
		t.putInt("id", id);
		t.putString("type", type.name());
		t.putInt("difficulte", difficulte);
		t.putString("titre", titre);
		t.putString("lieu", lieu);
		t.putIntArray("equipe", equipe);
		t.putInt("chance", chance);
		t.putLong("debut", debut);
		t.putLong("fin", fin);
		return t;
	}

	public static Mission lire(CompoundNBT t) {
		Mission m = new Mission();
		m.id = t.getInt("id");
		for (Type x : Type.values())
			if (x.name().equals(t.getString("type")))
				m.type = x;
		m.difficulte = Math.max(0, Math.min(RANGS.length - 1, t.getInt("difficulte")));
		m.titre = t.getString("titre");
		m.lieu = t.getString("lieu");
		m.equipe = t.getIntArray("equipe");
		m.chance = t.getInt("chance");
		m.debut = t.getLong("debut");
		m.fin = t.getLong("fin");
		return m;
	}
}
