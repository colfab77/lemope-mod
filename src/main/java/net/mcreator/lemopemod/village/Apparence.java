package net.mcreator.lemopemod.village;

import java.util.Random;
import java.util.Locale;
import java.util.List;
import java.util.Collection;
import java.util.ArrayList;

/**
 * Les visages des Aubains : trois lignees nees de cinq terres, quatre clans et quatre metiers. Modeles, textures et animations :
 * outils/aubains/fabriquer.py, dans le MEME ORDRE. Ensuite viennent les huit autres peuples de la cite (outils/peuples_cite/fabriquer.py). Le numero est sauvegarde : ajouter seulement a la fin.
 */
public enum Apparence {
	CORNU_FORET("Lignée des Cornus, forêt"), CORNU_NEIGE("Lignée des Cornus, neige"), CORNU_DESERT("Lignée des Cornus, désert"), CORNU_SPORES("Lignée des Cornus, spores"),
	CORNU_CENDRE("Lignée des Cornus, cendre"), //
	MASQUE_FORET("Lignée des Masqués, forêt"), MASQUE_NEIGE("Lignée des Masqués, neige"), MASQUE_DESERT("Lignée des Masqués, désert"), MASQUE_SPORES("Lignée des Masqués, spores"),
	MASQUE_CENDRE("Lignée des Masqués, cendre"), //
	FELE_FORET("Lignée des Fêlés, forêt"), FELE_NEIGE("Lignée des Fêlés, neige"), FELE_DESERT("Lignée des Fêlés, désert"), FELE_SPORES("Lignée des Fêlés, spores"),
	FELE_CENDRE("Lignée des Fêlés, cendre"), //
	CORBEAU("Clan des corbeaux", Corps.CORNU), SIRENE("Clan des sirènes", Corps.MASQUE), TORTUE("Clan des tortues", Corps.FELE), ARKHAN("Clan d'Arkhangrad", Corps.CORNU), //
	BATISSEUR("Métier : construction", Corps.FELE), FERMIER("Métier : champs", Corps.CORNU), MINEUR("Métier : mine", Corps.MASQUE), ELEVEUR("Métier : élevage", Corps.CORNU), //
	ARACHNE_VEUVE("Arachne, la Veuve", Corps.ARACHNE), ARACHNE_ARGIOPE("Arachne, l'Argiope", Corps.ARACHNE), ARACHNE_FANTOME("Arachne, le Fantôme", Corps.ARACHNE), //
	ENCRIER_POURPRE("Encrier, le Pourpre", Corps.ENCRIER), ENCRIER_NAUTILE("Encrier, le Nautile", Corps.ENCRIER), ENCRIER_ABYSSE("Encrier, l'Abysse", Corps.ENCRIER), //
	VEILLEUR_AMBRE("Veilleur, l'Ambre", Corps.VEILLEUR), VEILLEUR_FOLLET("Veilleur, le Feu follet", Corps.VEILLEUR), VEILLEUR_SPECTRE("Veilleur, le Spectre", Corps.VEILLEUR), //
	LIEVRE_GARENNE("Lièvre, le Garenne", Corps.LIEVRE), LIEVRE_BOREAL("Lièvre, le Boréal", Corps.LIEVRE), LIEVRE_CORNU("Lièvre, le Cornu", Corps.LIEVRE), //
	RAT_1("Rat récupérateur", Corps.RAT), RAT_2("Rat récupérateur", Corps.RAT), RAT_3("Rat récupérateur", Corps.RAT), RAT_4("Rat récupérateur", Corps.RAT), //
	FENNEC_1("Fennec caravanier", Corps.FENNEC), FENNEC_2("Fennec caravanier", Corps.FENNEC), FENNEC_3("Fennec caravanier", Corps.FENNEC), FENNEC_4("Fennec caravanier", Corps.FENNEC), //
	PORCIN_1("Porcin fumeur", Corps.PORCIN), PORCIN_2("Porcin fumeur", Corps.PORCIN), PORCIN_3("Porcin fumeur", Corps.PORCIN), PORCIN_4("Porcin fumeur", Corps.PORCIN), //
	TORTUE_VERTE_LOTUS("Tortue alchimiste", Corps.TORTUE_VERTE), TORTUE_VERTE_HERBES("Tortue herboriste", Corps.TORTUE_VERTE), TORTUE_VERTE_VERRE("Tortue souffleuse de verre", Corps.TORTUE_VERTE),
	TORTUE_VERTE_MAITRE("Tortue vieux maître", Corps.TORTUE_VERTE);

	/** Les squelettes (trois pour les Aubains, un par autre peuple), chacun avec ses animations ; la hauteur sert a poser le nom et la bulle au-dessus de la tete. */
	public enum Corps {
		CORNU(2.35F), MASQUE(1.75F), FELE(2.3F), //
		ARACHNE(2.45F), ENCRIER(2.45F), VEILLEUR(2.8F), LIEVRE(2.7F), RAT(1.85F), FENNEC(2.15F), PORCIN(2.5F), TORTUE_VERTE(1.25F);

		public final float haut;

		Corps(float haut) {
			this.haut = haut;
		}

		public String id() {
			return name().toLowerCase(Locale.ROOT);
		}

		/** Vide pour les Aubains (voir Habitant.peuple). */
		public String peuple() {
			return ordinal() < 3 ? "" : id();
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

	/** Les autres peuples viennent quand la cite a deja quelques Aubains : environ un nouveau venu sur trois. */
	private static final int AUBAINS_DABORD = 3;

	/** Un visage pour un nouveau venu : parmi les moins portes de la cite, pour que les rues soient variees. attendu : le peuple qu'il faut (null : au hasard). */
	static int tirer(Random r, Collection<Habitant> autres, String attendu) {
		int[] portes = new int[TOUTES.length], corps = new int[Corps.values().length];
		for (Habitant o : autres) {
			portes[Math.floorMod(o.visage, TOUTES.length)]++;
			corps[de(o.visage).corps.ordinal()]++;
		}
		boolean ailleurs = autres.size() >= AUBAINS_DABORD && r.nextInt(3) == 0;
		int min = Integer.MAX_VALUE;
		List<Integer> choix = new ArrayList<>();
		for (Apparence a : TOUTES) {
			if (attendu != null ? !a.corps.peuple().equals(attendu) : a.corps.peuple().isEmpty() == ailleurs)
				continue;
			// d'abord le peuple le moins present, puis son visage le moins porte
			int n = portes[a.ordinal()] + (ailleurs ? corps[a.corps.ordinal()] * 1000 : 0);
			if (n < min) {
				min = n;
				choix.clear();
			}
			if (n == min)
				choix.add(a.ordinal());
		}
		return choix.get(r.nextInt(choix.size()));
	}
}
