package net.mcreator.lemopemod.decouverte;

/**
 * Les biomes qui s'annoncent a l'ecran : nom, petite phrase, couleur, sons et grains qui volent.
 * Un nouveau biome : une ligne a la FIN d'ici, et son blason a la fin de BLASONS dans outils/lieux/fabriquer.py (meme ordre).
 */
public enum Lieu {
	SANCTUAIRE("sanctuaire_verdoyant", "Sanctuaire Verdoyant", "Le pays des tortues", 0xFFC4DC, 0x5FD08A, "nature", Grain.POLLEN, true),
	VALSE("valse_macabre", "Valse Macabre", "Ici, les os dansent encore", 0xE8DCC0, 0xA8323A, "mort", Grain.CENDRE, true),
	FROIDHIVER("froidhiver", "Froidhiver", "Le calme sous la neige", 0xD8F0FF, 0x8CC8EE, "gel", Grain.NEIGE, true),
	GIVRELAME("givrelame", "Givrelame", "La forêt aux lames de glace", 0xBDE4FF, 0x5C9CEC, "gel", Grain.NEIGE, false),
	MONTBLIZARD("montblizard", "Montblizard", "Le toit du monde, dans la tempête", 0xF2F8FF, 0x9DB8D2, "gel", Grain.NEIGE, true),
	VALLEE("valleedu_blizzard", "Vallée du Blizzard", "Le vent n'y dort jamais", 0xDDF2FA, 0x86B4CC, "gel", Grain.NEIGE, false),
	CRISTALFIGE("lacde_cristalfige", "Lac de Cristalfigé", "Une eau prise dans le silence", 0xC0FBF6, 0x4CC0CC, "gel", Grain.NEIGE, false),
	HANABIRA("hanabirano_hayashi_forestof_petals", "Hanabira no Hayashi", "La forêt des pétales", 0xFFC2DA, 0xF07FAE, "petales", Grain.PETALE, false),
	BAMBOUS("sokono_moriforetdebambou", "Sōkōno Mori", "La forêt de bambou", 0xD6F59A, 0x7CC04C, "petales", Grain.POLLEN, false),
	RYUJIN("ryujinno_okoku_kingdomofthe_dragon_god", "Ryūjin no Okoku", "Le royaume du dieu dragon", 0xFFCF86, 0xE8482E, "petales", Grain.BRAISE, false),
	DUNES("les_dunes_sans_fin", "Les Dunes Sans Fin", "Du sable, et rien pour l'arrêter", 0xFFE39A, 0xDCA24A, "braise", Grain.SABLE, true),
	SECHERESSE("les_terres_de_secheresse", "Les Terres de Sécheresse", "La terre craque sous les pas", 0xFFC890, 0xC0703A, "braise", Grain.SABLE, false),
	BRAISES("le_desertde_braises_blanches", "Désert de Braises Blanches", "Le sable y brûle sans flamme", 0xFFE8D0, 0xF0803C, "braise", Grain.BRAISE, true),
	DESOLATION("le_lacdela_desolation", "Le Lac de la Désolation", "Personne ne boit à cette eau", 0xD6CCFF, 0x7A6CC8, "mort", Grain.CENDRE, false),
	CRATERES("leslacsdecraterevolcanique", "Les Lacs de Cratère", "Le feu respire sous la roche", 0xFFC258, 0xF0541E, "braise", Grain.BRAISE, false),
	LAGON("lagon_sirenes", "Lagon des Sirènes", "Écoute, mais ne t'approche pas", 0xB4FFE8, 0x3CC4C4, "abysses", Grain.BULLE, false),
	FOSSE("fosse_kraken", "Fosse du Kraken", "Le fond a des yeux", 0xD0C4FF, 0x5C54C8, "abysses", Grain.BULLE, false),
	SPORES("foret_des_spores", "Forêt des Spores", "Respire doucement", 0xE6FF9A, 0xB054D8, "nature", Grain.POLLEN, false),
	JARDIN("jardin_des_geants", "Jardin des Géants", "Ici, c'est toi l'insecte", 0xD8FF9C, 0x5CB040, "nature", Grain.POLLEN, false);

	/** Ce qui vole autour du nom. */
	public enum Grain {
		POLLEN, NEIGE, CENDRE, PETALE, BRAISE, SABLE, BULLE
	}

	/** Nom du biome, sans « lemopemodv2: ». */
	public final String id;
	public final String titre, phrase;
	/** Couleurs 0xRRGGBB : le titre, puis les ornements. */
	public final int clair, vif;
	/** Le son : lieu_<famille>, dans outils/lieux/sons.py. */
	public final String famille;
	public final Grain grain;
	/** Ce biome a sa musique (musique/MusiquesMod.java) : elle commence apres la decouverte. */
	public final boolean musique;

	Lieu(String id, String titre, String phrase, int clair, int vif, String famille, Grain grain, boolean musique) {
		this.id = id;
		this.titre = titre;
		this.phrase = phrase;
		this.clair = clair;
		this.vif = vif;
		this.famille = famille;
		this.grain = grain;
		this.musique = musique;
	}

	/** Le lieu de ce biome du mod, ou null. */
	public static Lieu de(String id) {
		for (Lieu l : values())
			if (l.id.equals(id))
				return l;
		return null;
	}
}
