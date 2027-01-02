package net.mcreator.lemopemod.village;

import net.mcreator.lemopemod.village.Habitant.Caractere;

/** Les metiers des habitants : un par batiment de travail. L'ordre est celui dans lequel la cite embauche. */
public enum Metier {
	VEILLEUR("Veilleur", Batiment.TOUR_LANTERNE, null, Caractere.COUCHE_TARD, Caractere.REVEUR), //
	CARAVANIER("Caravane", Batiment.COMPTOIR, null, Caractere.CURIEUX, Caractere.BAVARD), //
	RECUPERATEUR("Récupération", Batiment.ATELIER, null, Caractere.CURIEUX, Caractere.SOLITAIRE), //
	COURSIER("Coursier", Batiment.RELAIS, null, Caractere.LEVE_TOT, Caractere.BAVARD), //
	BIBLIOTHECAIRE("Bibliothèque", Batiment.BIBLIOTHEQUE, null, Caractere.REVEUR, Caractere.SOLITAIRE), //
	ALCHIMISTE("Alchimie", Batiment.LABORATOIRE, null, Caractere.REVEUR, Caractere.GOURMAND), //
	FUMEUR("Fumage", Batiment.FUMOIR, null, Caractere.GOURMAND, Caractere.BAVARD), //
	TISSEUSE("Tissage", Batiment.FILATURE, null, Caractere.SOLITAIRE, Caractere.COUCHE_TARD), //
	FERMIER("Fermier", Batiment.FERMIER, Apparence.FERMIER, Caractere.LEVE_TOT, Caractere.GOURMAND), //
	BUCHERON("Bûcheron", Batiment.BUCHERON, null, Caractere.CURIEUX, Caractere.REVEUR), //
	BUILDER("Builder", Batiment.BUILDER, Apparence.BATISSEUR, Caractere.BATISSEUR, Caractere.BATISSEUR), //
	PECHEUR("Pêche", Batiment.PECHEUR, Apparence.SIRENE, Caractere.SOLITAIRE, Caractere.REVEUR), //
	MINEUR("Mine", Batiment.MINEUR, Apparence.MINEUR, Caractere.SOLITAIRE, Caractere.BRAVE), //
	MAGASINIER("Entrepôt", Batiment.ENTREPOT, Apparence.TORTUE, Caractere.BAVARD, Caractere.CRAINTIF), //
	ELEVEUR("Élevage", Batiment.ELEVEUR, Apparence.ELEVEUR, Caractere.GOURMAND, Caractere.LEVE_TOT), //
	GARDE("Garde", Batiment.GARDE, Apparence.ARKHAN, Caractere.BRAVE, Caractere.COUCHE_TARD), //
	TAVERNIER("Taverne", Batiment.TAVERNE, null, Caractere.BAVARD, Caractere.GOURMAND), //
	SOIGNEUR("Infirmerie", Batiment.INFIRMERIE, null, Caractere.BAVARD, Caractere.LEVE_TOT), //
	/** Pas une embauche : on les engage a la taverne (voir Aventures). */
	AVENTURIER("Guilde", Batiment.GUILDE, null, Caractere.BRAVE, Caractere.CURIEUX);

	public final String titre;
	public final Batiment bat;
	private final Apparence visage;
	private final Caractere aime, aimeAussi;

	Metier(String titre, Batiment bat, Apparence visage, Caractere aime, Caractere aimeAussi) {
		this.titre = titre;
		this.bat = bat;
		this.visage = visage;
		this.aime = aime;
		this.aimeAussi = aimeAussi;
	}

	/** Le metier qu'on exerce dans ce batiment, ou null. */
	public static Metier de(Batiment b) {
		for (Metier m : values())
			if (m.bat == b)
				return m;
		return null;
	}

	/** Combien de personnes y travaillent, selon son niveau. */
	public static int places(Chantier ch) {
		return de(ch.bat) == null || !ch.sert() ? 0 : ch.bat == Batiment.GUILDE ? Aventures.lits(ch.niveauUtile()) : places(ch.niveauUtile());
	}

	public static int places(int niveau) {
		return niveau < 3 ? niveau : niveau - 1;
	}

	/** De combien de % les niveaux 3 et plus raccourcissent les gestes. */
	public static int vitesse(int niveau) {
		return Math.max(0, niveau - 2) * 20;
	}

	/** Le plus grand troupeau d'un enclos. */
	public static int troupeau(int niveau) {
		return niveau < 2 ? 8 : 6 + 4 * niveau;
	}

	/** Le seul peuple qui sache faire ce metier, ou null si tout le monde peut. */
	String peuple() {
		return this == VEILLEUR ? "veilleur" : this == CARAVANIER ? "fennec" : this == RECUPERATEUR ? "rat" : this == COURSIER ? "lievre" : this == BIBLIOTHECAIRE ? "encrier" : this == ALCHIMISTE ? "tortue_verte" : this == FUMEUR ? "porcin" : this == TISSEUSE ? "arachne" : null;
	}

	boolean peut(String peuple) {
		return peuple() == null || peuple().equals(peuple);
	}

	/** Le peuple du prochain arrivant, si un batiment reserve a un peuple manque de bras ; sinon null. */
	static String attendu(net.mcreator.lemopemod.guilde.Territoires.Cite c) {
		for (Metier m : values()) {
			Chantier ch = m.peuple() == null ? null : Habitants.trouver(c, m.bat);
			if (ch == null)
				continue;
			int n = 0;
			for (Habitant h : c.habitants)
				if (h.aventure == null && m.peut(h.peuple) && (h.voulu == 0 || h.voulu == ch.id))
					n++;
			if (n < places(ch))
				return m.peuple();
		}
		return null;
	}

	/** Sans lit, l'ouvrier d'un batiment reserve a son peuple dort sur place : il ne part pas. */
	static boolean dortAuPoste(net.mcreator.lemopemod.guilde.Territoires.Cite c, Habitant h) {
		Chantier ch = h.maison != 0 ? null : Metiers.poste(c, h);
		return ch != null && de(ch.bat) != null && de(ch.bat).peuple() != null;
	}

	/** Peut-il travailler dans ce batiment ? */
	public static boolean peut(Batiment b, String peuple) {
		Metier m = de(b);
		return m != null && m != AVENTURIER && m.peut(peuple);
	}

	/** Ce metier lui plait-il ? Plus c'est haut, plus on le lui propose en premier. */
	int gout(Habitant h) {
		return gout(h.peuple, h.visage, h.caractere);
	}

	/** Le meme calcul pour le menu du royaume, qui n'a que ces trois informations. */
	public int gout(String peuple, int v, Caractere c) {
		return (visage != null && peuple.isEmpty() && Apparence.de(v) == visage ? 4 : 0) + (c == aime ? 2 : 0) + (c == aimeAussi ? 1 : 0) - (this == GARDE && c == Caractere.CRAINTIF ? 3 : 0);
	}

	Travail travail(HabitantEntity e, Habitant h, net.mcreator.lemopemod.guilde.Territoires.Cite c, Chantier ch) {
		switch (this) {
			case VEILLEUR :
				return new TravailVeilleur(e, h, c, ch);
			case CARAVANIER :
				return new TravailCaravanier(e, h, c, ch);
			case RECUPERATEUR :
				return new TravailRecuperateur(e, h, c, ch);
			case COURSIER :
				return new TravailCoursier(e, h, c, ch);
			case BIBLIOTHECAIRE :
				return new TravailEncrier(e, h, c, ch);
			case ALCHIMISTE :
				return new TravailAlchimiste(e, h, c, ch);
			case TISSEUSE :
				return new TravailTisseuse(e, h, c, ch);
			case FUMEUR :
				return new TravailFumeur(e, h, c, ch);
			case FERMIER :
				return new TravailFermier(e, h, c, ch);
			case BUCHERON :
				return new TravailBucheron(e, h, c, ch);
			case BUILDER :
				return new TravailBuilder(e, h, c, ch);
			case PECHEUR :
				return new TravailPecheur(e, h, c, ch);
			case MINEUR :
				return new TravailMineur(e, h, c, ch);
			case MAGASINIER :
				return new TravailMagasinier(e, h, c, ch);
			case TAVERNIER :
				return new TravailTavernier(e, h, c, ch);
			case SOIGNEUR :
				return new TravailSoigneur(e, h, c, ch);
			case AVENTURIER :
				return new TravailAventurier(e, h, c, ch);
			case ELEVEUR :
				return new TravailEleveur(e, h, c, ch);
			default :
				return new TravailGarde(e, h, c, ch);
		}
	}
}
