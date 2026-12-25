package net.mcreator.lemopemod.equilibre;

/**
 * Les etapes du voyage. L'ORDRE DE LA LISTE est l'ordre du joueur : pour mettre le desert avant la neige, il suffit d'echanger les deux
 * lignes. Vie, degats, protection des armures et butin suivent tout seuls (voir Puissance).
 */
public enum Etape {
	TORTUES("les tortues", null, 1),
	VALSE("la Valse Macabre", "lemopemodv2:ossanctifier", 2),
	NEIGE("les neiges", "lemopemodv2:givrelitheitem", 3),
	DESERT("les déserts", "lemopemodv2:lingot_mithril", 4),
	/** L'oricron est le materiau de la toute fin du jeu : seuls les boss des deserts et des legendes en lachent. */
	SOMMET("les légendes", "lemopemodv2:lingot_oricron", 5);

	private static final double[] VIE = {1, 1.6, 2.3, 3, 3.6}, COUP = {1, 1.8, 2.6, 3.1, 3.6};

	public final String nom;
	/** Ce que lachent les boss de l'etape d'avant, pour preparer celle-ci. */
	public final String materiau;
	/** Le rang pour lequel les chiffres de Puissance ont ete ecrits. */
	private final int rangPrevu;

	Etape(String nom, String materiau, int rangPrevu) {
		this.nom = nom;
		this.materiau = materiau;
		this.rangPrevu = rangPrevu;
	}

	/** 1 pour la premiere etape. */
	public int rang() {
		return this.ordinal() + 1;
	}

	public Etape suivante() {
		return values()[Math.min(this.ordinal() + 1, values().length - 1)];
	}

	/** Correction de la vie si l'etape a change de place dans le voyage (1 sinon). */
	double corrigerVie() {
		return VIE[this.ordinal()] / VIE[this.rangPrevu - 1];
	}

	double corrigerCoup() {
		return COUP[this.ordinal()] / COUP[this.rangPrevu - 1];
	}
}
