package net.mcreator.lemopemod.village;

import java.util.Random;
import java.util.Locale;
import java.util.List;
import java.util.Collection;
import java.util.ArrayList;

/**
 * Les visages des Aubains : trois lignees nees de cinq terres, quatre clans et quatre metiers. Modeles, textures et animations :
 * outils/aubains/fabriquer.py, dans le MEME ORDRE. Le numero est sauvegarde : ajouter seulement a la fin.
 */
public enum Apparence {
	CORNU_FORET("Lignée des Cornus, forêt"), CORNU_NEIGE("Lignée des Cornus, neige"), CORNU_DESERT("Lignée des Cornus, désert"), CORNU_SPORES("Lignée des Cornus, spores"),
	CORNU_CENDRE("Lignée des Cornus, cendre"), //
	MASQUE_FORET("Lignée des Masqués, forêt"), MASQUE_NEIGE("Lignée des Masqués, neige"), MASQUE_DESERT("Lignée des Masqués, désert"), MASQUE_SPORES("Lignée des Masqués, spores"),
	MASQUE_CENDRE("Lignée des Masqués, cendre"), //
	FELE_FORET("Lignée des Fêlés, forêt"), FELE_NEIGE("Lignée des Fêlés, neige"), FELE_DESERT("Lignée des Fêlés, désert"), FELE_SPORES("Lignée des Fêlés, spores"),
	FELE_CENDRE("Lignée des Fêlés, cendre"), //
	CORBEAU("Clan des corbeaux", Corps.CORNU), SIRENE("Clan des sirènes", Corps.MASQUE), TORTUE("Clan des tortues", Corps.FELE), ARKHAN("Clan d'Arkhangrad", Corps.CORNU), //
	BATISSEUR("Métier : construction", Corps.FELE), FERMIER("Métier : champs", Corps.CORNU), MINEUR("Métier : mine", Corps.MASQUE), ELEVEUR("Métier : élevage", Corps.CORNU);

	/** Les trois squelettes, chacun avec ses animations ; la hauteur sert a poser le nom et la bulle au-dessus de la tete. */
	public enum Corps {
		CORNU(2.35F), MASQUE(1.75F), FELE(2.3F);

		public final float haut;

		Corps(float haut) {
			this.haut = haut;
		}

		public String id() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	private static final Apparence[] TOUTES = values();
	public final String titre;
	public final Corps corps;

	Apparence(String titre) {
		this.titre = titre;
		this.corps = Corps.values()[ordinal() / 5];
	}

	Apparence(String titre, Corps corps) {
		this.titre = titre;
		this.corps = corps;
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static Apparence de(int n) {
		return TOUTES[Math.floorMod(n, TOUTES.length)];
	}

	public static int nombre() {
		return TOUTES.length;
	}

	/** Un visage pour un nouveau venu : parmi les moins portes de la cite, pour que les rues soient variees. */
	static int tirer(Random r, Collection<Habitant> autres) {
		int[] portes = new int[TOUTES.length];
		for (Habitant o : autres)
			portes[Math.floorMod(o.visage, TOUTES.length)]++;
		int min = Integer.MAX_VALUE;
		for (int n : portes)
			min = Math.min(min, n);
		List<Integer> choix = new ArrayList<>();
		for (int i = 0; i < portes.length; i++)
			if (portes[i] == min)
				choix.add(i);
		return choix.get(r.nextInt(choix.size()));
	}
}
