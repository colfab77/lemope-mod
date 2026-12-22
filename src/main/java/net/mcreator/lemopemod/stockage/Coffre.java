package net.mcreator.lemopemod.stockage;

/** Les coffres du mod : nom, nombre de cases, et ce qu'ils ont de special. */
public enum Coffre {
	CUIVRE("coffre_cuivre", "Coffre de cuivre", 36),
	FER("coffre_fer", "Coffre de fer", 54),
	OR("coffre_or", "Coffre d'or", 81),
	MITHRIL("coffre_mithril", "Coffre de mithril", 108),
	GUILDE("coffre_guilde", "Coffre de guilde", 54),
	GARDE_MANGER("garde_manger", "Garde-manger", 27);

	public final String id;
	public final String nom;
	public final int taille;

	Coffre(String id, String nom, int taille) {
		this.id = id;
		this.nom = nom;
		this.taille = taille;
	}

	public int colonnes() {
		// 6 lignes au plus, pour que la fenetre tienne sur tous les ecrans
		return taille <= 54 ? 9 : (taille + 5) / 6;
	}

	public int lignes() {
		return (taille + colonnes() - 1) / colonnes();
	}

	/** Le coffre suivant avec un kit d'amelioration (null si aucun). */
	public Coffre suivant() {
		switch (this) {
			case CUIVRE :
				return FER;
			case FER :
				return OR;
			case OR :
				return MITHRIL;
			default :
				return null;
		}
	}
}
