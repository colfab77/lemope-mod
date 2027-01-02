package net.mcreator.lemopemod.village;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;

/**
 * Les batiments du village. Les plans sortent de outils/village/fabriquer.py (niveau 1) et niveau2.py : meme identifiant, meme taille de terrain.
 * Nouveau batiment : une ligne juste avant PERSO, son plan « id_1.nbt » et sa vignette « id.png » (fabriques par le meme script).
 */
public enum Batiment {
	HOTEL_DE_VILLE("hotel_de_ville", "Hôtel de ville", 25, 25, 0, 1, 1, "Le cœur de la cité, autour du bloc déjà posé."),
	BUILDER("builder", "Maison du builder", 13, 13, 0, 1, 1, "Le builder y prend ses commandes : il porte les matériaux et bâtit deux fois plus vite."),
	MAISON_A("maison_a", "Maison, modèle A", 11, 11, 0, 1, 0, "Deux lits pour deux habitants."),
	MAISON_B("maison_b", "Maison, modèle B", 11, 11, 0, 1, 0, "Deux lits pour deux habitants, autre forme."),
	ENTREPOT("entrepot", "Entrepôt", 17, 17, 0, 1, 1, "Le garde-manger de la cité. Quelqu'un y rapporte tout ce que les autres produisent."),
	BUCHERON("bucheron", "Bûcheron", 13, 13, 0, 1, 0, "Coupe les arbres des environs et replante."),
	FERMIER("fermier", "Fermier", 13, 13, 0, 1, 0, "Cultive les champs que tu traces, et fait du pain."),
	ELEVEUR("eleveur", "Éleveur", 13, 13, 0, 2, 0, "S'occupe des enclos que tu traces, et ramène des bêtes."),
	MINEUR("mineur", "Mineur", 13, 13, 1, 2, 0, "Creuse une vraie mine sous son poste, étage par étage."),
	PECHEUR("pecheur", "Pêcheur", 11, 17, 3, 2, 0, "Pêche toute la journée. Tourne le ponton vers l'eau."),
	GARDE("garde", "Tour de garde", 9, 9, 0, 2, 0, "Un garde fait sa ronde, de jour comme de nuit."),
	TOUR_LANTERNE("tour_lanterne", "Tour-lanterne", 9, 9, 0, 2, 1, "Un Veilleur éclaire les rues. Tant qu'il est là, aucun monstre n'apparaît dans la cité."),
	COMPTOIR("comptoir", "Comptoir caravanier", 13, 13, 0, 2, 1, "Un Fennec part vendre les surplus de l'entrepôt, et rapporte des pièces et des marchandises de loin."),
	ATELIER("atelier", "Atelier-terrier", 13, 13, 0, 2, 1, "Un Rat casse tes vieux outils pour en rendre le métal, et fabrique poudre, bombes et cartouches."),
	RELAIS("relais", "Relais de poste", 13, 13, 0, 2, 1, "Un Lièvre livre dans la cité ce que tes boîtes demandent, et ses bornes te font voyager vite."),
	BIBLIOTHEQUE("bibliotheque", "Bibliothèque", 13, 13, 0, 2, 1, "Un Encrier étudie pour améliorer toute la cité, et copie tes livres enchantés et tes parchemins."),
	LABORATOIRE("laboratoire", "Laboratoire du lotus", 13, 13, 0, 2, 1, "Une Tortue prépare tes potions, engraisse les champs et trouve des graines rares. Ses bassins soignent."),
	FUMOIR("fumoir", "Fumoir et halle de guerre", 13, 13, 0, 2, 1, "Un Porcin fume la viande, qui ne pourrit plus. Pendant un raid, il sonne le cor et se bat avec son sanglier."),
	FILATURE("filature", "Filature", 13, 13, 0, 2, 1, "Une Arachne tisse laine, tapis, bannières et tentures. Ses filets tombent sur les pillards qui touchent aux murs."),
	TAVERNE("taverne", "Taverne", 15, 13, 0, 2, 1, "On y dîne le soir, et des voyageurs s'y arrêtent. Certains cherchent une guilde."),
	GUILDE("guilde", "Maison de guilde", 17, 17, 0, 3, 1, "Trois aventuriers y logent. Forme une équipe et envoie-la en mission."),
	INFIRMERIE("infirmerie", "Infirmerie", 13, 13, 0, 2, 1, "Tant qu'elle est là, un habitant qui tombe au combat est seulement assommé : il se remet dans un de ses quatre lits."),
	/** Une construction copiee par le joueur : sa taille et son nom viennent du plan (voir PlanJoueur). */
	PERSO("perso", "Ma construction", 1, 1, 0, 1, 0, "Ta propre construction, refaite par le builder.");

	/** Le plus haut niveau dessine. Le niveau n demande que la cite ait atteint l'age n. */
	public static final int NIVEAUX = 5;

	/** Le plus haut niveau dessine pour ce batiment-la. */
	public int niveaux() {
		return this == PERSO ? 1 : this == TOUR_LANTERNE || this == COMPTOIR || this == ATELIER || this == RELAIS || this == BIBLIOTHEQUE || this == LABORATOIRE || this == FUMOIR || this == FILATURE || this == INFIRMERIE ? 2 : NIVEAUX;
	}

	public final String id, titre, description;
	/** Taille du terrain (facade au nord), et couche du plan qui remplace l'herbe. */
	public final int tx, tz, sol;
	/** Age de la cite qui debloque le batiment (1 = Fondation) ; nombre maximum (0 = autant qu'on veut). */
	public final int age, max;

	Batiment(String id, String titre, int tx, int tz, int sol, int age, int max, String description) {
		this.id = id;
		this.titre = titre;
		this.tx = tx;
		this.tz = tz;
		this.sol = sol;
		this.age = age;
		this.max = max;
		this.description = description;
	}

	/** Les batiments proposes en bas de la vue du dessus. */
	public static Batiment[] cartes() {
		return java.util.Arrays.copyOf(values(), values().length - 1);
	}

	/** Ce que ce batiment apporte a ce niveau. */
	public String apport(int niveau) {
		if (niveau < 2)
			return description;
		if (this == TAVERNE)
			return Metier.places(niveau) + " personnes au service, et jusqu'à " + Aventures.chambres(niveau) + " voyageurs à la fois, plus expérimentés.";
		if (this == GUILDE)
			return Aventures.lits(niveau) + " aventuriers, " + (3 + (niveau + 1) / 2) + " missions par jour, jusqu'au rang " + Mission.RANGS[Math.min(6, niveau + 1)] + ".";
		if (niveau > 2)
			return grand(niveau);
		switch (this) {
			case HOTEL_DE_VILLE :
				return "Une grande salle, deux ailes et le beffroi avec sa cloche.";
			case BUILDER :
				return "Deux builders, et des chantiers quatre fois plus rapides.";
			case MAISON_A :
			case MAISON_B :
				return "Quatre lits pour quatre habitants.";
			case ENTREPOT :
				return "Deux étages de coffres en cuivre, huit tiroirs, et deux personnes pour les ranger.";
			case BUCHERON :
				return "Une scierie : la moitié du bois devient des planches. Deux bûcherons.";
			case FERMIER :
				return "Deux fermiers, plus rapides, et des champs de 15 de côté.";
			case ELEVEUR :
				return "Deux personnes, enclos de 15, troupeaux de 14, et du lait.";
			case MINEUR :
				return "Deux mineurs, cinq étages de galeries, jusqu'aux diamants.";
			case PECHEUR :
				return "Deux personnes à la pêche, et le poisson est fumé.";
			case GARDE :
				return "Deux gardes mieux équipés par la tour, qui frappent plus fort et voient plus loin.";
			case INFIRMERIE :
				return "Huit lits, et deux personnes pour soigner : on se remet trois fois plus vite que tout seul.";
			case COMPTOIR :
				return "Deux Fennecs : dix piles par voyage au lieu de quatre, et de meilleurs prix.";
			case ATELIER :
				return "Deux Rats, 75 % de la matière rendue au lieu de 50, et des mousquets.";
			case RELAIS :
				return "Deux Lièvres, des charges deux fois plus grosses, et huit bornes de voyage au lieu de trois.";
			case BIBLIOTHEQUE :
				return "Deux Encriers, le troisième rang des recherches, et la copie des enchantements rares.";
			case FILATURE :
				return "Deux Arachnes, deux fois plus de soie, la tenture du Fantôme, et des filets qui tiennent plus longtemps.";
			case FUMOIR :
				return "Deux Porcins, une part de plus sur quatre, et un cor deux fois plus fort pendant les raids.";
			case LABORATOIRE :
				return "Deux Tortues, des potions plus fortes ou plus longues, la force et la régénération, et des graines plus rares.";
			case TOUR_LANTERNE :
				return "Deux Veilleurs, 30 réverbères, et une alerte quand un monstre entre la nuit.";
			default :
				return "Plus grand et mieux équipé. Son effet viendra avec les métiers.";
		}
	}

	/** Les niveaux 3 a 5 : plus de monde, plus vite, plus loin. */
	private String grand(int n) {
		String gens = Metier.places(n) + " personnes au travail, " + Metier.vitesse(n) + " % plus rapides";
		switch (this) {
			case HOTEL_DE_VILLE :
				return n == 3 ? "La mairie du bourg : trois étages et une haute horloge." : n == 4 ? "Quatre tours d'angle et des salles de conseil." : "Un château de pierre, ses tours et sa flèche dorée.";
			case BUILDER :
				return Metier.places(n) + " builders, et des chantiers " + 2 * n + " fois plus rapides.";
			case MAISON_A :
			case MAISON_B :
				return new String[]{"Cinq", "Six", "Huit"}[n - 3] + " lits pour autant d'habitants.";
			case ENTREPOT :
				return new String[]{"22", "28", "36"}[n - 3] + " coffres " + new String[]{"en fer, 18", "en or, 24", "en mithril, 32"}[n - 3] + " tiroirs, et " + Metier.places(n) + " personnes pour les ranger.";
			case FERMIER :
				return gens + ", et des champs de " + Zone.max(n) + " de côté.";
			case ELEVEUR :
				return gens + ", enclos de " + Zone.max(n) + ", troupeaux de " + Metier.troupeau(n) + ".";
			case GARDE :
				return Metier.places(n) + " gardes mieux équipés par la tour, qui frappent plus fort et voient à " + (10 + 10 * n) + " blocs.";
			default :
				return gens + ".";
		}
	}

	/** Le pecheur est sur pilotis : on ne touche pas au terrain sous lui. */
	public boolean pilotis() {
		return this == PECHEUR;
	}

	/** L'objet qui le represente : sur son enseigne et dans les menus. */
	public ItemStack icone() {
		return new ItemStack(objet());
	}

	private Item objet() {
		switch (this) {
			case HOTEL_DE_VILLE :
				return Items.BELL;
			case BUILDER :
				return Items.BRICKS;
			case MAISON_A :
			case MAISON_B :
				return Items.RED_BED;
			case ENTREPOT :
				return Items.CHEST;
			case BUCHERON :
				return Items.IRON_AXE;
			case FERMIER :
				return Items.WHEAT;
			case ELEVEUR :
				return Items.EGG;
			case MINEUR :
				return Items.IRON_PICKAXE;
			case PECHEUR :
				return Items.COD;
			case GARDE :
				return Items.IRON_SWORD;
			case INFIRMERIE :
				return Items.GLISTERING_MELON_SLICE;
			case TOUR_LANTERNE :
				return Items.LANTERN;
			case COMPTOIR :
				return Items.EMERALD;
			case ATELIER :
				return Items.ANVIL;
			case RELAIS :
				return Items.SADDLE;
			case BIBLIOTHEQUE :
				return Items.BOOK;
			case LABORATOIRE :
				return Items.BREWING_STAND;
			case FUMOIR :
				return Items.COOKED_PORKCHOP;
			case FILATURE :
				return Items.STRING;
			case TAVERNE :
				return Items.HONEY_BOTTLE;
			case GUILDE :
				return Items.COMPASS;
			default :
				return Items.PAINTING;
		}
	}

	public static Batiment de(String id) {
		for (Batiment b : values())
			if (b.id.equals(id))
				return b;
		return null;
	}
}
