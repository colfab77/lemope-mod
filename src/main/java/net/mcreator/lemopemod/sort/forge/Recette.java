package net.mcreator.lemopemod.sort.forge;

import net.minecraft.nbt.CompoundNBT;

import javax.annotation.Nullable;

import java.util.List;
import java.util.ArrayList;

/** Un sort forgé : ses glyphes (un bit chacun), son nom, et tout ce qui s'en déduit (coût, recharge, description). */
public final class Recette {
	/** Le nombre de cases de la formule. */
	public static final int CASES = 5;
	public static final int NOM_MAX = 36;

	public final int glyphes;
	public final String nom;

	public Recette(int glyphes, String nom) {
		this.glyphes = glyphes;
		String n = nettoyer(nom);
		this.nom = n.isEmpty() ? nomAuto(glyphes) : n;
	}

	public static int masque(GlypheNecro... g) {
		int m = 0;
		for (GlypheNecro x : g)
			m |= x.bit();
		return m;
	}

	/** Un nom sûr à afficher : pas de code couleur, pas de caractère de contrôle, longueur limitée. */
	public static String nettoyer(@Nullable String s) {
		if (s == null)
			return "";
		StringBuilder b = new StringBuilder();
		for (char c : s.toCharArray())
			if (c != '\u00a7' && c >= ' ' && c != 127 && b.length() < NOM_MAX)
				b.append(c);
		return b.toString().trim();
	}

	public boolean a(GlypheNecro g) {
		return (glyphes & g.bit()) != 0;
	}

	/** Les glyphes dans l'ordre : forme, effets, rites. */
	public static List<GlypheNecro> liste(int glyphes) {
		List<GlypheNecro> l = new ArrayList<>();
		for (GlypheNecro g : GlypheNecro.TOUS)
			if ((glyphes & g.bit()) != 0)
				l.add(g);
		return l;
	}

	private static List<GlypheNecro> liste(int glyphes, GlypheNecro.Type type) {
		List<GlypheNecro> l = liste(glyphes);
		l.removeIf(g -> g.type != type);
		return l;
	}

	public GlypheNecro forme() {
		List<GlypheNecro> l = liste(glyphes, GlypheNecro.Type.FORME);
		return l.isEmpty() ? GlypheNecro.ORBE : l.get(0);
	}

	/** Le n-ième effet (0 ou 1), ou null. */
	@Nullable
	public GlypheNecro effet(int n) {
		if (a(GlypheNecro.TRANSMUTATION))
			return n == 0 ? GlypheNecro.TRANSMUTATION : null;
		List<GlypheNecro> l = liste(glyphes, GlypheNecro.Type.EFFET);
		return n < l.size() ? l.get(n) : null;
	}

	/** Pourquoi cette formule ne marche pas (null = elle est bonne). */
	@Nullable
	public static String erreur(int glyphes) {
		int formes = liste(glyphes, GlypheNecro.Type.FORME).size(), effets = liste(glyphes, GlypheNecro.Type.EFFET).size();
		if (glyphes >> GlypheNecro.TOUS.length != 0 || !liste(glyphes, GlypheNecro.Type.SECRET).isEmpty())
			return "Formule inconnue.";
		if (formes == 0)
			return "Choisis une forme.";
		if (formes > 1)
			return "Une seule forme par sort.";
		if (effets == 0)
			return "Ajoute un effet.";
		if (effets > 2)
			return "2 effets au plus.";
		if (liste(glyphes).size() > CASES)
			return "La formule n'a que " + CASES + " cases.";
		if ((glyphes & GlypheNecro.FOURCHE.bit()) != 0 && (glyphes & GlypheNecro.ORBE.bit()) == 0)
			return "Fourche va seulement avec l'Orbe.";
		return null;
	}

	public static int mana(int glyphes) {
		float total = 0, facteur = 1;
		for (GlypheNecro g : liste(glyphes)) {
			total += g.mana;
			facteur *= g.facteur;
		}
		// arrondi à 5 près : plus facile à lire
		return Math.round(total * facteur / 5F) * 5;
	}

	/** Le temps de recharge en ticks : une demi-seconde, plus une seconde par tranche de 200 mana. */
	public static int recharge(int glyphes) {
		int t = 10 + mana(glyphes) / 10;
		return (glyphes & GlypheNecro.HATE.bit()) != 0 ? Math.max(5, t / 2) : t;
	}

	public static String nomAuto(int glyphes) {
		StringBuilder b = new StringBuilder();
		Recette r = new Recette(glyphes);
		b.append(r.forme() == GlypheNecro.SOI ? "Rituel" : r.forme().nom);
		for (int i = 0; i < 2; i++) {
			GlypheNecro e = r.effet(i);
			if (e == null)
				continue;
			boolean voyelle = e == GlypheNecro.OS || e == GlypheNecro.AME;
			b.append(i == 0 ? "" : " et").append(voyelle ? " d'" : " de ").append(e.nom.toLowerCase());
		}
		return b.length() > NOM_MAX ? b.substring(0, NOM_MAX).trim() : b.toString();
	}

	private Recette(int glyphes) {
		this.glyphes = glyphes;
		this.nom = "";
	}

	/** Ce que fait un effet selon la forme du sort. */
	public static String phrase(GlypheNecro forme, GlypheNecro effet) {
		boolean soi = forme == GlypheNecro.SOI, cercle = forme == GlypheNecro.CERCLE;
		switch (effet) {
			case OS :
				return soi ? "Une armure d'os encaisse les coups." : cercle ? "Des pics d'os jaillissent partout dans le cercle." : "Un pic d'os transperce la cible.";
			case SANG :
				return soi ? "Tu te soignes." : "Vole la vie et te la rend.";
			case AME :
				return soi ? "Tu deviens un esprit : invisible et rapide." : "Les ennemis ralentissent et s'enfuient.";
			case MALEDICTION :
				return soi ? "Tout ennemi proche de toi dépérit." : "La cible faiblit et sa vie s'use.";
			case CHAINES :
				return soi ? "Attire les ennemis autour et les enchaîne." : "Des chaînes clouent la cible sur place.";
			case RELEVE :
				return soi ? "Un squelette se lève à tes côtés." : cercle ? "Des squelettes sortent du cercle." : "Si la cible meurt, un squelette se lève de son corps.";
			default :
				return effet.description;
		}
	}

	public CompoundNBT ecrire() {
		CompoundNBT n = new CompoundNBT();
		n.putInt("glyphes", glyphes);
		n.putString("nom", nom);
		return n;
	}

	/** Relit un sort forgé ; null s'il est vide ou impossible. */
	@Nullable
	public static Recette lire(@Nullable CompoundNBT n) {
		if (n == null || !n.contains("glyphes") || erreur(n.getInt("glyphes")) != null)
			return null;
		return new Recette(n.getInt("glyphes"), n.getString("nom"));
	}
}
