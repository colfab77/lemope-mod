package net.mcreator.lemopemod.magie;

/**
 * Les 90 sorts : 10 par élément.
 * Pour en ajouter : toujours à la fin de la liste (les mondes déjà joués gardent les sorts appris par leur position), avec son rang ;
 * le grimoire, la roue et les parchemins le montrent tout seuls. Son icône se dessine dans outils/livres/sorts.py.
 * Rang 0 = Novice (n° 1 à 3), 1 = Adepte (4 à 6), 2 = Maître (7 à 9), 3 = Ultime (10).
 * Réactif : 0 = rien, 1 = une essence de l'élément, 2 = un cristal de l'élément.
 * L'effet de chaque sort est dans Sorts*.java (un fichier par élément), son visuel dans SortEntity et SortRendu.
 */
public enum Sort {
	// ---------------------------------------------------------------- EAU
	FOUET_EAU(Element.EAU, "Fouet d'eau", 10, 1.5F, 0, "Repousse le monstre visé (accroupi : l'attire). Il faut de l'eau à 5 blocs, ou la pluie."),
	SOURCE_VIVE(Element.EAU, "Source vive", 8, 1F, 0, "Arrose la terre labourée en 5x5, remplit un chaudron, éteint le feu visé."),
	BULLE_AIR(Element.EAU, "Bulle d'air", 15, 20F, 0, "Respirer et voir clair sous l'eau pendant 1 minute."),
	VAGUE(Element.EAU, "Vague", 40, 8F, 0, "Une vague roule devant toi, emporte les monstres et éteint les flammes. La lave touchée devient pierre."),
	MARCHE_FLOTS(Element.EAU, "Marche sur les flots", 35, 10F, 0, "Marcher sur l'eau et nager vite pendant 30 secondes."),
	APPEL_PLUIE(Element.EAU, "Appel de la pluie", 60, 120F, 1, "Fait pleuvoir 5 minutes (les cultures aiment, la foudre aussi). S'il pleut déjà, chasse les nuages et ramène le beau temps."),
	GEYSER(Element.EAU, "Geyser", 75, 25F, 0, "Une colonne d'eau projette les monstres en l'air. Accroupi : c'est toi qui t'envoles."),
	BULLE_PRISON(Element.EAU, "Bulle-prison", 90, 40F, 1, "Enferme le monstre visé dans une bulle qui flotte : il se noie."),
	MAREE_SOIN(Element.EAU, "Marée de soin", 100, 50F, 1, "Soigne toi et tes alliés autour, retire le feu et le poison."),
	GRANDE_MAREE(Element.EAU, "Grande Marée", 180, 1200F, 2, "ULTIME : une vague géante inonde 20 blocs autour de toi, puis l'eau se retire."),
	// ---------------------------------------------------------------- AIR
	BOND_VENT(Element.AIR, "Bond du vent", 10, 2F, 0, "Un grand saut porté par le vent, sans dégâts de chute."),
	BOURRASQUE(Element.AIR, "Bourrasque", 15, 3F, 0, "Un cône de vent repousse les monstres et renvoie les flèches."),
	PLUME(Element.AIR, "Plume", 10, 10F, 0, "Tu tombes doucement pendant 30 secondes."),
	MANTEAU_VENT(Element.AIR, "Manteau de vent", 40, 20F, 0, "Pendant 12 secondes, le vent dévie les flèches et projectiles."),
	COURSE_ZEPHYR(Element.AIR, "Course du zéphyr", 35, 30F, 0, "Grande vitesse et sauts plus hauts pendant 30 secondes."),
	TOURBILLON(Element.AIR, "Tourbillon", 55, 25F, 1, "Un tourbillon avance, aspire les monstres légers et te ramène les objets au sol (récoltes !)."),
	AILES_VENT(Element.AIR, "Ailes du vent", 80, 40F, 0, "Vol plané pendant 30 secondes : regarde où tu veux aller."),
	VIDE_AIR(Element.AIR, "Vide d'air", 90, 40F, 1, "Retire l'air autour du monstre visé : il étouffe, et s'il vole, il tombe."),
	COURANT_ASCENDANT(Element.AIR, "Courant ascendant", 70, 60F, 0, "Une colonne de vent d'une minute fait monter ce qui y entre."),
	OURAGAN(Element.AIR, "Ouragan du Simoun", 180, 1200F, 2, "ULTIME : un ouragan t'entoure, soulève les monstres, bloque les flèches, et tu voles librement 20 secondes."),
	// ---------------------------------------------------------------- TERRE
	MURAILLE(Element.TERRE, "Muraille", 15, 4F, 0, "Un mur jaillit du sol (fait de sable, pierre, neige... selon le sol), puis s'effondre."),
	SILLONS(Element.TERRE, "Sillons", 10, 1F, 0, "Laboure la terre en 5x5 d'un coup."),
	SENS_PIERRE(Element.TERRE, "Sens de la pierre", 20, 20F, 0, "Voir les minerais à travers 10 blocs pendant 20 secondes."),
	POING_ROCHE(Element.TERRE, "Poing de roche", 30, 3F, 0, "Lance un rocher arraché au sol."),
	PILIER(Element.TERRE, "Pilier", 30, 8F, 0, "Un pilier te soulève (jusqu'à 10 blocs), puis s'effondre."),
	SABLES_MOUVANTS(Element.TERRE, "Sables mouvants", 50, 20F, 1, "Une zone qui enlise et blesse les monstres."),
	PEAU_PIERRE(Element.TERRE, "Peau de pierre", 75, 45F, 0, "Grosse résistance pendant 20 secondes, mais tu es plus lent."),
	SEISME(Element.TERRE, "Séisme", 100, 45F, 1, "Une onde de choc fait sauter et étourdit les monstres autour."),
	GARDIEN_TERRE(Element.TERRE, "Gardien de terre", 110, 90F, 1, "Un golem fait du sol se lève et combat pour toi pendant 1 minute."),
	TITAN(Element.TERRE, "Réveil du Titan", 200, 1200F, 2, "ULTIME : un golem géant de 7 blocs sort de terre et écrase tes ennemis."),
	// ---------------------------------------------------------------- FEU
	ETINCELLE(Element.FEU, "Étincelle", 5, 0.5F, 0, "Allume à distance : feu de camp, TNT, portail du Nether. Brûle un peu le monstre visé."),
	TRAIT_FLAMME(Element.FEU, "Trait de flamme", 12, 1F, 0, "Une boule de feu."),
	CHALEUR(Element.FEU, "Chaleur intérieure", 15, 30F, 0, "Une aura de braises : la neige et la glace fondent, et les créatures qui t'approchent prennent feu (3 minutes)."),
	MUR_FLAMMES(Element.FEU, "Mur de flammes", 35, 12F, 0, "Une ligne de feu brûle ce qui la traverse (ne brûle pas les blocs)."),
	FORGE_ARDENTE(Element.FEU, "Forge ardente", 30, 5F, 1, "Cuit d'un coup ce que tu tiens en main (8 aliments ou minerais)."),
	PEAU_BRAISE(Element.FEU, "Peau de braise", 45, 40F, 0, "30 s : tu ne crains pas le feu et ceux qui te frappent brûlent."),
	SOUFFLE_DRAGON(Element.FEU, "Souffle du dragon", 70, 20F, 0, "Tu craches un torrent de flammes pendant 3 secondes."),
	METEORE(Element.FEU, "Météore", 100, 30F, 1, "Une boule de feu tombe du ciel sur le bloc visé (ciel ouvert)."),
	PHENIX(Element.FEU, "Renaissance du phénix", 110, 1200F, 1, "Pendant 5 minutes, si tu meurs, tu renais dans les flammes."),
	COEUR_VOLCAN(Element.FEU, "Cœur du volcan", 200, 1200F, 2, "ULTIME : une pluie de météores, le sol devient magma (puis redevient normal)."),
	// ---------------------------------------------------------------- OBSCUR
	VOILE_OMBRE(Element.OBSCUR, "Voile d'ombre", 10, 10F, 0, "Invisible 15 s, les monstres te perdent. Seulement dans l'ombre (lumière 7 ou moins)."),
	SOUFFLE_TORCHE(Element.OBSCUR, "Souffle-torche", 8, 10F, 0, "Éteint torches, lanternes et feux de camp autour pendant 30 secondes."),
	YEUX_NUIT(Element.OBSCUR, "Yeux de la nuit", 15, 20F, 0, "Vision de nuit, et les monstres proches brillent à travers les murs."),
	PAS_OMBRE(Element.OBSCUR, "Pas de l'ombre", 30, 6F, 0, "Te téléporte derrière le monstre visé. Seulement dans le noir."),
	MAINS_OMBRE(Element.OBSCUR, "Mains d'ombre", 40, 15F, 0, "Des mains d'ombre sortent du sol et retiennent les monstres. Plus il fait noir, plus elles serrent."),
	NUIT_NOIRE(Element.OBSCUR, "Nuit noire", 55, 25F, 1, "Aveugle les monstres autour : ils perdent leur cible."),
	DOUBLE_OMBRE(Element.OBSCUR, "Double d'ombre", 70, 40F, 0, "Un double de toi attire les monstres 15 s, pendant que tu disparais."),
	DRAIN_OMBRE(Element.OBSCUR, "Drain d'ombre", 85, 30F, 1, "Vole la vie du monstre visé pendant 3 secondes. Deux fois plus fort dans le noir complet."),
	APPEL_NUIT(Element.OBSCUR, "Appel de la nuit", 100, 120F, 1, "Rituel de 8 secondes (reste dans le cercle) : la nuit tombe."),
	ECLIPSE(Element.OBSCUR, "Éclipse", 180, 1200F, 2, "ULTIME : 60 s d'éclipse : les monstres ne te voient plus et tes sorts d'ombre sont gratuits."),
	// ---------------------------------------------------------------- LUMIERE
	LUEUR(Element.LUMIERE, "Lueur", 8, 5F, 0, "Un feu follet t'éclaire 5 minutes (accroupi : il reste sur place, pour un champ la nuit)."),
	SOIN_MINEUR(Element.LUMIERE, "Soin mineur", 12, 4F, 0, "Soigne un peu toi, ou l'allié que tu vises."),
	ECLAT_AVEUGLANT(Element.LUMIERE, "Éclat aveuglant", 15, 10F, 0, "Un flash aveugle les monstres proches et les fait fuir."),
	LANCE_SOLAIRE(Element.LUMIERE, "Lance solaire", 30, 3F, 0, "Un rayon de lumière. Double dégâts aux morts-vivants."),
	PURIFICATION(Element.LUMIERE, "Purification", 40, 20F, 1, "Retire les mauvais effets à toi et tes alliés, et brûle les morts-vivants autour."),
	EGIDE(Element.LUMIERE, "Égide", 45, 30F, 0, "Un bouclier doré absorbe les coups pendant 20 secondes."),
	SANCTUAIRE(Element.LUMIERE, "Sanctuaire", 80, 60F, 0, "Une zone qui soigne tes alliés et brûle les morts-vivants pendant 15 secondes."),
	APPEL_AUBE(Element.LUMIERE, "Appel de l'aube", 100, 120F, 1, "Rituel de 8 secondes (reste dans le cercle) : le jour se lève."),
	AILES_LUMIERE(Element.LUMIERE, "Ailes de lumière", 100, 60F, 1, "Des ailes de lumière : tu voles librement pendant 12 secondes."),
	JUGEMENT(Element.LUMIERE, "Jugement solaire", 200, 1200F, 2, "ULTIME : une colonne de lumière tombe du ciel, détruit les morts-vivants et soigne les alliés. De jour."),
	// ---------------------------------------------------------------- PLANTE
	CROISSANCE(Element.PLANTE, "Croissance", 10, 2F, 0, "Les cultures en 5x5 poussent d'un stade."),
	LIANES(Element.PLANTE, "Lianes", 12, 4F, 0, "Des lianes immobilisent le monstre visé (2 fois plus longtemps sur l'herbe)."),
	FLORAISON(Element.PLANTE, "Floraison", 10, 5F, 0, "Fleurs et herbes poussent autour, avec une chance de graines du mod."),
	SEVE_SOIN(Element.PLANTE, "Sève de soin", 35, 15F, 0, "Un soin lent qui nourrit aussi."),
	POUSSE_ARBRE(Element.PLANTE, "Pousse d'arbre", 30, 10F, 1, "La pousse visée devient un arbre adulte d'un coup (arbres fruitiers aussi)."),
	SPORES(Element.PLANTE, "Spores", 45, 20F, 0, "Des champignons sortent du sol et empoisonnent les monstres."),
	MUR_RONCES(Element.PLANTE, "Mur de ronces", 75, 30F, 0, "Un mur d'épines qui blesse et ralentit, puis se fane."),
	BENEDICTION(Element.PLANTE, "Bénédiction des moissons", 100, 120F, 1, "30 min : ton champ (15x15) pousse 2 fois plus vite et ses plantes gagnent +1 en récolte."),
	PLANTE_CARNIVORE(Element.PLANTE, "Plante carnivore", 100, 45F, 1, "Une plante carnivore géante pousse et dévore les monstres pendant 1 minute."),
	EVEIL_FORET(Element.PLANTE, "Éveil de la forêt", 200, 1200F, 2, "ULTIME : un ent, arbre vivant, sort de terre et combat ; fleurs et herbes couvrent la zone."),
	// ---------------------------------------------------------------- FOUDRE
	DECHARGE(Element.FOUDRE, "Décharge", 8, 1F, 0, "Choc au contact qui étourdit. Double sur une cible mouillée."),
	COURANT(Element.FOUDRE, "Courant", 5, 1F, 0, "Actionne à distance le levier, bouton, porte ou trappe visé."),
	TRAIT_ECLAIR(Element.FOUDRE, "Trait d'éclair", 15, 1.5F, 0, "Un éclair rapide en ligne droite."),
	SURVOLTE(Element.FOUDRE, "Survolté", 35, 30F, 0, "Vitesse et attaque rapide pendant 20 s (40 s sous l'orage)."),
	CHAINE_ECLAIRS(Element.FOUDRE, "Chaîne d'éclairs", 45, 8F, 0, "Saute de monstre en monstre (4 cibles, 8 sous l'orage)."),
	CHAMP_STATIQUE(Element.FOUDRE, "Champ statique", 55, 25F, 1, "15 s : les monstres qui t'approchent prennent un choc. Plus fort dans l'eau."),
	ECLAIR_APPELE(Element.FOUDRE, "Éclair appelé", 80, 20F, 0, "Un vrai éclair tombe sur le bloc visé (creeper chargé, cochon changé...)."),
	BOULE_FOUDRE(Element.FOUDRE, "Boule de foudre", 90, 30F, 1, "Une boule lente électrise tout sur son passage."),
	PAS_ECLAIR(Element.FOUDRE, "Pas de l'éclair", 70, 15F, 0, "Un bond de 15 blocs à la vitesse de l'éclair, qui électrise sur le chemin."),
	COLERE_DIEU_DRAGON(Element.FOUDRE, "Colère du Dieu-Dragon", 200, 1200F, 2, "ULTIME : l'orage éclate et la foudre frappe tes ennemis autour."),
	// ---------------------------------------------------------------- GLACE
	ECLAT_GIVRE(Element.GLACE, "Éclat de givre", 10, 1F, 0, "Un éclat de glace qui blesse et ralentit."),
	PAS_GELE(Element.GLACE, "Pas gelé", 15, 20F, 0, "30 s : l'eau gèle sous tes pieds."),
	PATINOIRE(Element.GLACE, "Patinoire", 12, 8F, 0, "Le sol visé devient de la glace glissante pendant 10 secondes."),
	PRISON_GIVRE(Element.GLACE, "Prison de givre", 40, 15F, 0, "Enferme le monstre visé dans la glace (2 fois plus longtemps s'il est mouillé)."),
	STALACTITES(Element.GLACE, "Pluie de stalactites", 50, 15F, 0, "Des pics de glace tombent du ciel sur la zone visée."),
	ARMURE_GIVRE(Element.GLACE, "Armure de givre", 50, 40F, 1, "30 s : absorbe les coups, et ceux qui te frappent sont gelés."),
	BLIZZARD(Element.GLACE, "Blizzard", 85, 45F, 0, "Une tempête de neige : dégâts, lenteur, on n'y voit plus rien."),
	SENTINELLE_GIVRE(Element.GLACE, "Sentinelle de givre", 100, 60F, 1, "Un golem de neige renforcé tire des éclats de glace pendant 1 minute."),
	SOUFFLE_GLACIAL(Element.GLACE, "Souffle glacial", 110, 45F, 1, "Un cône de froid gèle l'eau, change la lave en obsidienne et fige les monstres."),
	ERE_GLACIAIRE(Element.GLACE, "Ère glaciaire", 200, 1200F, 2, "ULTIME : 60 s d'hiver autour de toi, puis l'esprit du Grand Yéti frappe le sol.");

	public static final String[] RANGS = {"Novice", "Adepte", "Maître", "Ultime"};
	public static final Sort[] TOUS = values();

	public final Element element;
	public final String nom, description;
	public final int mana, reactif;
	/**
	 * Recharge en ticks. Depuis les retours en jeu, c'est le mana seul qui limite les sorts : il ne reste qu'un court délai (½ s)
	 * pour ne pas lancer deux fois le même sort d'un coup. La recharge d'origine reste notée dans rechargeOrigine (pour l'équilibrage futur).
	 */
	public final int recharge, rechargeOrigine;
	/** Réactif d'origine (1 essence, 2 cristal) : plus demandé, gardé pour l'équilibrage futur. */
	public final int reactifOrigine;

	Sort(Element element, String nom, int mana, float recharge, int reactif, String description) {
		this.element = element;
		this.nom = nom;
		this.mana = mana;
		this.rechargeOrigine = Math.round(recharge * 20);
		this.recharge = Math.min(this.rechargeOrigine, 10);
		this.reactifOrigine = reactif;
		this.reactif = 0; // plus de réactif à consommer : le mana suffit
		this.description = description;
	}

	/** Un sort ajouté après les 10 premiers de son élément : on donne son rang (0 Novice, 1 Adepte, 2 Maître, 3 Ultime). */
	Sort(Element element, int rang, String nom, int mana, float recharge, int reactif, String description) {
		this(element, nom, mana, recharge, reactif, description);
		this.rangChoisi = rang;
	}

	private int rangChoisi = -1;

	/** Position dans son élément, à partir de 0. */
	public int numero() {
		int n = 0;
		for (Sort s : TOUS)
			if (s == this)
				break;
			else if (s.element == element)
				n++;
		return n;
	}

	public int rang() {
		if (rangChoisi >= 0)
			return rangChoisi;
		int n = numero();
		return n < 3 ? 0 : n < 6 ? 1 : n < 9 ? 2 : 3;
	}

	public static Sort de(int id) {
		return id >= 0 && id < TOUS.length ? TOUS[id] : null;
	}

	/** Tous les sorts d'un élément, dans l'ordre (10 aujourd'hui, bien plus demain). */
	public static java.util.List<Sort> de(Element e) {
		java.util.List<Sort> l = new java.util.ArrayList<>();
		for (Sort s : TOUS)
			if (s.element == e)
				l.add(s);
		return l;
	}

	public static Sort de(Element e, int numero) {
		return de(e).get(numero);
	}

	public String reactifTexte() {
		if (reactif == 1)
			return "1 " + nomEssence(element);
		if (reactif == 2)
			return "1 " + element.nomCristal;
		return "";
	}

	public static String nomEssence(Element e) {
		switch (e.essence) {
			case "essence_rosee" :
				return "essence de rosée";
			case "essence_brise" :
				return "essence de brise";
			case "essence_argile" :
				return "essence d'argile";
			case "essence_feu" :
				return "essence de feu";
			case "essence_ombre" :
				return "essence d'ombre";
			case "essence_solaire" :
				return "essence solaire";
			case "essence_vie" :
				return "essence de vie";
			case "essence_arcane" :
				return "essence d'arcane";
			default :
				return "essence de givre";
		}
	}
}
