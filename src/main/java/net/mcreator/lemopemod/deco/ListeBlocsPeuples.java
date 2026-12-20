package net.mcreator.lemopemod.deco;

/** Ecrit par outils/blocs_peuples/fabriquer.py : ne pas modifier a la main. */
final class ListeBlocsPeuples {
	/** id, forme, matiere, theme, lumiere, variantes (separees par des virgules). */
	static final String[][] BLOCS = {
			{"buche_argentfeuille", "buche", "bois", "elfes", "0", ""},
			{"bois_argentfeuille", "buche", "bois", "elfes", "0", ""},
			{"planches_argentfeuille", "cube", "bois", "elfes", "0", "esc,dalle,barriere,portillon"},
			{"feuilles_argentfeuille", "feuilles", "feuilles", "elfes", "0", ""},
			{"brique_forteresse_naine", "cube", "pierre", "nains", "0", "esc,dalle,muret"},
			{"pierre_runique_gravee", "cube", "pierre", "nains", "7", ""},
			{"buche_pin_de_fer", "buche", "bois_dur", "nains", "0", ""},
			{"bois_pin_de_fer", "buche", "bois_dur", "nains", "0", ""},
			{"planches_pin_de_fer", "cube", "bois_dur", "nains", "0", "esc,dalle,barriere,portillon"},
			{"dalle_de_forge", "cube", "pierre", "nains", "6", "esc,dalle"},
			{"grille_rivets", "cube", "metal", "nains", "0", "dalle"},
			{"terre_craquelee_rouge", "cube", "terre", "rats", "0", "dalle"},
			{"planches_recup", "cube", "bois", "rats", "0", "esc,dalle,barriere,portillon"},
			{"tole_rouillee", "cube", "metal", "rats", "0", "esc,dalle"},
			{"caisse_poudre", "cube", "bois", "rats", "0", ""},
			{"ecailles_dragon", "cube", "ecailles", "dragons", "0", "esc,dalle"},
			{"ecailles_dragon_feu", "cube", "ecailles", "dragons", "0", "esc,dalle"},
			{"ecailles_dragon_glace", "cube", "ecailles", "dragons", "0", "esc,dalle"},
			{"ecailles_dragon_eau", "cube", "ecailles", "dragons", "0", "esc,dalle"},
			{"ecailles_dragon_acier", "cube", "ecailles", "dragons", "0", "esc,dalle"},
			{"roche_de_nid", "cube", "pierre", "dragons", "0", "esc,dalle,muret"},
			{"os_geant", "buche", "os", "dragons", "0", ""},
			{"paille_de_nid", "paille", "paille", "dragons", "0", ""},
			{"bambou_geant", "buche", "bambou", "orient", "0", ""},
			{"planches_bambou", "cube", "bambou", "orient", "0", "esc,dalle,barriere,portillon"},
			{"tuile_toit", "cube", "pierre", "orient", "0", "esc,dalle"},
			{"papier_shoji", "cube", "papier", "orient", "0", "vitre"},
			{"gravier_ratisse", "cube", "gravier", "orient", "0", "dalle"},
			{"glace_ancienne", "cube", "glace", "nord", "0", "esc,dalle"},
			{"brique_de_neige", "cube", "neige", "nord", "0", "esc,dalle,muret"},
			{"buche_sapin_neige", "buche", "bois", "nord", "0", ""},
			{"bois_sapin_neige", "buche", "bois", "nord", "0", ""},
			{"fourrure_yeti", "cube", "laine", "nord", "0", "tapis"},
			{"gres_dunes_taille", "cube", "pierre", "fennecs", "0", "esc,dalle,muret"},
			{"toile_tente_fennec", "cube", "laine", "fennecs", "0", "esc,dalle,tapis"},
			{"tapis_fennec", "cube", "laine", "fennecs", "0", "tapis"},
	};

	private ListeBlocsPeuples() {
	}
}
