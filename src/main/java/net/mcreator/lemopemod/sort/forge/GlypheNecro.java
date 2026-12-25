package net.mcreator.lemopemod.sort.forge;

import javax.annotation.Nullable;

/**
 * Les glyphes de la forge de nécromancie. Un sort = 1 forme + 1 à 2 effets + des rites.
 * La forme et les effets donnent du mana à dépenser, chaque rite multiplie le total.
 *
 * L'ordre compte : chaque glyphe est rangé dans un nombre (un bit par glyphe, voir {@link #bit()}).
 * Un nouveau glyphe s'ajoute donc toujours à la fin.
 */
public enum GlypheNecro {
	ORBE(Type.FORME, "orbe", "Orbe", 30, 1F, 0xCCAA00, "Un orbe part droit devant toi et éclate au premier contact.", "Connu dès le départ."),
	TOUCHER(Type.FORME, "toucher", "Toucher", 15, 1F, 0xCCAA00, "Frappe tout ce qui est juste devant toi. Plus fort que l'orbe.", "À fabriquer."),
	CERCLE(Type.FORME, "cercle", "Cercle", 50, 1F, 0xCCAA00, "Un cercle runique s'ouvre au sol, là où tu vises, et frappe plusieurs fois.", "À fabriquer."),
	SOI(Type.FORME, "soi", "Soi", 20, 1F, 0xCCAA00, "Le sort agit sur toi.", "À fabriquer."),

	OS(Type.EFFET, "os", "Os", 60, 1F, 0xE8DDB8, "Des pics d'os sortent du sol.", "Connu dès le départ."),
	SANG(Type.EFFET, "sang", "Sang", 60, 1F, 0xD01424, "Vole la vie de la cible.", "À fabriquer."),
	AME(Type.EFFET, "ame", "Âme", 50, 1F, 0x4FD8D0, "Ralentit, et les ennemis fuient.", "À fabriquer."),
	MALEDICTION(Type.EFFET, "malediction", "Malédiction", 50, 1F, 0xA04BD8, "Affaiblit et ronge la vie.", "À fabriquer."),
	CHAINES(Type.EFFET, "chaines", "Chaînes", 60, 1F, 0xF0B828, "Cloue la cible sur place.", "Sur la Reine des Squelettes."),
	RELEVE(Type.EFFET, "releve", "Relève", 90, 1F, 0x7FD04A, "Un squelette se lève et se bat pour toi.", "Sur le Géant Squelette."),

	PUISSANCE(Type.RITE, "puissance", "Puissance", 0, 1.5F, 0xCCAA00, "Le sort est bien plus fort.", "À fabriquer."),
	ETENDUE(Type.RITE, "etendue", "Étendue", 0, 1.4F, 0xCCAA00, "La zone touchée est plus grande.", "À fabriquer."),
	DUREE(Type.RITE, "duree", "Durée", 0, 1.3F, 0xCCAA00, "Les effets durent plus longtemps.", "À fabriquer."),
	ECHO(Type.RITE, "echo", "Écho", 0, 1.8F, 0xCCAA00, "Le sort se lance une 2e fois, tout seul.", "Sur l'Empereur des Squelettes."),
	FOURCHE(Type.RITE, "fourche", "Fourche", 0, 1.9F, 0xCCAA00, "3 orbes partent en éventail (Orbe seulement).", "Sur le Dragon Squelette."),
	HATE(Type.RITE, "hate", "Hâte", 0, 1.2F, 0xCCAA00, "Le sort se recharge 2 fois plus vite.", "À fabriquer."),

	/** Réservé au livre de transmutation : ne se forge pas. */
	TRANSMUTATION(Type.SECRET, "transmutation", "Transmutation", 0, 1F, 0xFF7A2A, "Change les blocs et les bêtes en leur version morte.", "");

	public enum Type {
		FORME, EFFET, RITE, SECRET
	}

	public static final GlypheNecro[] TOUS = values();
	/** Les glyphes que tout nécromancien connaît, pour que la forge serve dès le premier jour. */
	public static final int DE_BASE = ORBE.bit() | OS.bit();

	public final Type type;
	public final String id, nom, description, source;
	public final int mana, couleur;
	public final float facteur;

	GlypheNecro(Type type, String id, String nom, int mana, float facteur, int couleur, String description, String source) {
		this.type = type;
		this.id = id;
		this.nom = nom;
		this.mana = mana;
		this.facteur = facteur;
		this.couleur = couleur;
		this.description = description;
		this.source = source;
	}

	public int bit() {
		return 1 << ordinal();
	}

	public String objet() {
		return "glyphe_necro_" + id;
	}

	public float r() {
		return (couleur >> 16 & 255) / 255F;
	}

	public float v() {
		return (couleur >> 8 & 255) / 255F;
	}

	public float b() {
		return (couleur & 255) / 255F;
	}

	/** Le boss qui donne ce glyphe (nom de la créature), ou null s'il se fabrique. */
	@Nullable
	public static GlypheNecro duBoss(String creature) {
		switch (creature) {
			case "reinedessquelettes" :
				return CHAINES;
			case "geantsquelette" :
				return RELEVE;
			case "empereurdessquelettes" :
				return ECHO;
			case "dragonsquelette" :
			case "dragonsqueletteroyal" :
				return FOURCHE;
			default :
				return null;
		}
	}
}
