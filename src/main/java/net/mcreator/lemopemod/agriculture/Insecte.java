package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;

import java.util.Random;
import java.util.EnumSet;

import net.mcreator.lemopemod.agriculture.Fleurs.Famille;

/**
 * Les insectes de la ruche : abeilles de chaque region, bourdon, papillon, ver a soie, luciole.
 * Chaque espece a son climat, sa nourriture, ses heures de travail et ses produits.
 * Une reine + un male dans la ruche = une colonie ; a la mort de la reine, elle laisse une nouvelle reine et des males,
 * parfois d'une espece nouvelle (croisement).
 */
public enum Insecte {
	// id, nom, type, couleur, climat, humidite, nourriture, besoin, activite, produit, [extra, chance], prod, vie, tolerance, pluie, origine
	PRES("pres", "Abeille des prés", Type.ABEILLE, 0xE8B830, 1, 1, fleurs(), 3, Activite.JOUR, "*", new Object[]{"cire_abeille", 0.3f}, 2, 2, 1, false,
			"Plaines et prairies"),
	FORESTIERE("forestiere", "Abeille forestière", Type.ABEILLE, 0x9A6A2A, 1, 1, fleurs(), 3, Activite.JOUR, "*", new Object[]{"cire_abeille", 0.45f}, 2, 2, 1,
			true, "Forêts et taïgas"),
	NEIGES("neiges", "Abeille des neiges", Type.ABEILLE, 0xCFE8FF, 0, 1, fleurs(), 3, Activite.JOUR, "rayon_givre", new Object[]{"cire_abeille", 0.3f}, 1,
			3, 0, true, "Terres glacées et montagnes enneigées"),
	DESERT("desert", "Abeille du désert", Type.ABEILLE, 0xE0A050, 2, 0, EnumSet.of(Famille.COMMUNE, Famille.DESERT, Famille.SANCTUAIRE), 3,
			Activite.JOUR, "rayon_ambre", new Object[]{"cire_abeille", 0.2f}, 2, 1, 0, false, "Déserts, savanes et badlands"),
	JUNGLE("jungle", "Abeille de la jungle", Type.ABEILLE, 0x3FA04A, 2, 2, fleurs(), 4, Activite.JOUR, "*", new Object[]{"gelee_royale", 0.06f}, 3, 1, 0,
			true, "Jungles"),
	MARAIS("marais", "Abeille des marais", Type.ABEILLE, 0x6A7A3A, 1, 2, fleurs(), 3, Activite.JOUR, "*", new Object[]{"minecraft:slime_ball", 0.08f}, 1, 2,
			1, true, "Marais"),
	VERDOYANTE("verdoyante", "Abeille verdoyante", Type.ABEILLE, 0x3CE080, 1, 1, EnumSet.of(Famille.SANCTUAIRE, Famille.ARCANE, Famille.LAVANDE), 3,
			Activite.JOUR, "rayon_sanctuaire", new Object[]{"essence_vie", 0.06f}, 2, 2, 1, false, "Sanctuaire verdoyant (fleurs du mod)"),
	BRAISIERE("braisiere", "Abeille braisière", Type.ABEILLE, 0xE0521C, 3, 0, EnumSet.of(Famille.NETHER, Famille.DRAGON), 3, Activite.TOUJOURS, "rayon_braise",
			new Object[]{"minecraft:blaze_powder", 0.05f}, 2, 2, 0, false, "Le Nether (champignons et verrues)"),
	ARCANIQUE("arcanique", "Abeille arcanique", Type.ABEILLE, 0xB45CFF, 1, 1, EnumSet.of(Famille.ARCANE, Famille.SANCTUAIRE), 3, Activite.TOUJOURS,
			"rayon_arcanique", new Object[]{"pollen_arcanique", 0.1f}, 2, 2, 1, false, "Croisement : prés × verdoyante (fleurs arcaniques autour)"),
	IMPERIALE("imperiale", "Abeille impériale", Type.ABEILLE, 0xFFD34A, 1, 1, fleurs(), 4, Activite.JOUR, "*", new Object[]{"gelee_royale", 0.2f}, 3, 2, 1,
			false, "Croisement : forestière × jungle"),
	DRACONIQUE("draconique", "Abeille draconique", Type.ABEILLE, 0xB01818, 2, 0, EnumSet.of(Famille.DRAGON, Famille.NETHER), 3, Activite.TOUJOURS,
			"rayon_braise", new Object[]{"cendre_dragon", 0.12f}, 3, 3, 1, true, "Croisement : impériale × braisière (fleurs du dragon autour)"),
	BOURDON("bourdon", "Bourdon", Type.BOURDON, 0x2C2420, 0, 1, fleurs(), 3, Activite.JOUR, "*", new Object[]{"cire_abeille", 0.15f}, 1, 2, 2, true,
			"Montagnes, taïgas et terres froides"),
	PAPILLON("papillon", "Papillon des prés", Type.PAPILLON, 0xFF8AC8, 1, 1, fleurs(), 8, Activite.JOUR, "ecaille_papillon", new Object[]{}, 2, 1, 1, false,
			"Partout où il y a beaucoup de fleurs"),
	VER_SOIE("ver_soie", "Ver à soie", Type.VER_A_SOIE, 0xEFEBD8, 1, 1, EnumSet.of(Famille.FEUILLAGE), 8, Activite.TOUJOURS, "cocon_soie", new Object[]{}, 2,
			2, 1, true, "Feuillages des forêts et des jungles"),
	LUCIOLE("luciole", "Luciole", Type.LUCIOLE, 0xC8FF50, 1, 2, EnumSet.of(Famille.COMMUNE, Famille.SANCTUAIRE, Famille.FEUILLAGE), 3, Activite.NUIT,
			"poussiere_luciole", new Object[]{}, 2, 1, 1, false, "La nuit, près des fleurs des marais et des forêts");

	public enum Type {
		ABEILLE("Reine", "Mâle"), BOURDON("Reine", "Mâle"), PAPILLON("Femelle", "Mâle"), VER_A_SOIE("Femelle", "Mâle"), LUCIOLE("Femelle", "Mâle");

		public final String femelle, male;

		Type(String f, String m) {
			femelle = f;
			male = m;
		}
	}

	public enum Activite {
		JOUR("Le jour"), NUIT("La nuit"), TOUJOURS("Jour et nuit");

		public final String nom;

		Activite(String n) {
			nom = n;
		}
	}

	public static final String[] CLIMATS = {"Froid", "Tempéré", "Chaud", "Infernal"};
	public static final String[] HUMIDITES = {"Sec", "Normal", "Humide"};

	public final String id, nom, produit, origine;
	public final Type type;
	public final int couleur, climat, humidite, besoin;
	public final EnumSet<Famille> nourriture;
	public final Activite activite;
	/** Produits en plus : id, chance par cycle. */
	public final Object[] extras;
	/** Caracteres de depart (1 a 3, 1 a 3, 0 a 2). */
	public final int prod, vie, tolerance;
	public final boolean pluie;

	Insecte(String id, String nom, Type type, int couleur, int climat, int humidite, EnumSet<Famille> nourriture, int besoin, Activite activite,
			String produit, Object[] extras, int prod, int vie, int tolerance, boolean pluie, String origine) {
		this.id = id;
		this.nom = nom;
		this.type = type;
		this.couleur = couleur;
		this.climat = climat;
		this.humidite = humidite;
		this.nourriture = nourriture;
		this.besoin = besoin;
		this.activite = activite;
		this.produit = produit;
		this.extras = extras;
		this.prod = prod;
		this.vie = vie;
		this.tolerance = tolerance;
		this.pluie = pluie;
		this.origine = origine;
	}

	private static EnumSet<Famille> fleurs() {
		return EnumSet.of(Famille.COMMUNE, Famille.LAVANDE, Famille.SANCTUAIRE, Famille.ARCANE, Famille.GIVRE, Famille.DRAGON);
	}

	public boolean pollinise() {
		return type == Type.ABEILLE || type == Type.BOURDON || type == Type.PAPILLON;
	}

	/** Combien de nourriture (fleurs, feuilles...) cette espece trouve dans le releve. */
	public int nourriture(Fleurs.Releve r) {
		int n = 0;
		for (Famille f : nourriture)
			n += r.n(f);
		return n;
	}

	/** Le rayon que donne cette espece, selon les fleurs dominantes autour. */
	public String rayon(Fleurs.Releve r) {
		if (!"*".equals(produit))
			return produit;
		switch (r.dominante()) {
			case LAVANDE :
				return "rayon_lavande";
			case ARCANE :
				return "rayon_arcanique";
			case SANCTUAIRE :
				return "rayon_sanctuaire";
			case GIVRE :
				return "rayon_givre";
			case DRAGON :
				return "rayon_braise";
			default :
				return "rayon_fleurs";
		}
	}

	public static Insecte parId(String id) {
		for (Insecte i : values())
			if (i.id.equals(id))
				return i;
		return null;
	}

	// ------------------------------------------------------------------ climat

	/** Climat d'un endroit : 0 froid, 1 tempere, 2 chaud, 3 infernal. */
	public static int climat(World w, BlockPos p) {
		if (w.getDimensionKey() == World.THE_NETHER)
			return 3;
		float t = w.getBiome(p).getTemperature(p);
		return t < 0.3f ? 0 : t < 0.95f ? 1 : 2;
	}

	/** Humidite d'un endroit : 0 sec, 1 normal, 2 humide. */
	public static int humidite(World w, BlockPos p) {
		if (w.getDimensionKey() == World.THE_NETHER)
			return 0;
		float d = w.getBiome(p).getDownfall();
		return d < 0.3f ? 0 : d < 0.8f ? 1 : 2;
	}

	// ------------------------------------------------------------------ croisements

	/** reine, male, enfant, chance, famille de fleurs requise (ou null). */
	public static final Object[][] CROISEMENTS = {{PRES, VERDOYANTE, ARCANIQUE, 0.15f, Famille.ARCANE},
			{FORESTIERE, JUNGLE, IMPERIALE, 0.15f, null}, {IMPERIALE, BRAISIERE, DRACONIQUE, 0.10f, Famille.DRAGON},
			{PRES, NEIGES, BOURDON, 0.10f, null}};

	/** Espece de l'enfant d'une reine et d'un male (croisement possible si les bonnes fleurs sont la). */
	public static Insecte enfant(Insecte a, Insecte b, Fleurs.Releve r, Random rand) {
		for (Object[] c : CROISEMENTS) {
			boolean paire = c[0] == a && c[1] == b || c[0] == b && c[1] == a;
			if (paire && (c[4] == null || r.n((Famille) c[4]) > 0) && rand.nextFloat() < (float) c[3])
				return (Insecte) c[2];
		}
		return rand.nextBoolean() ? a : b;
	}

	// ------------------------------------------------------------------ capture

	/** L'insecte qu'on peut attraper ici au filet, sur ce genre de plante (ou null). */
	public static Insecte sauvage(World w, BlockPos p, Famille f, Random r) {
		if (w.getDimensionKey() == World.THE_NETHER)
			return f == Famille.NETHER ? BRAISIERE : null;
		boolean jour = w.isDaytime();
		Biome b = w.getBiome(p);
		Biome.Category cat = b.getCategory();
		ResourceLocation nom = b.getRegistryName();
		if (f == Famille.FEUILLAGE) {
			if (!jour)
				return r.nextInt(3) == 0 ? LUCIOLE : null;
			return cat == Biome.Category.FOREST || cat == Biome.Category.JUNGLE || cat == Biome.Category.TAIGA ? VER_SOIE : null;
		}
		if (!jour)
			return climat(w, p) >= 1 ? LUCIOLE : null;
		if (r.nextInt(5) == 0 && climat(w, p) >= 1)
			return PAPILLON;
		if (nom != null && nom.getPath().equals("sanctuaire_verdoyant"))
			return VERDOYANTE;
		if (nom != null && "lemopemodv2".equals(nom.getNamespace()) && f == Famille.SANCTUAIRE)
			return VERDOYANTE;
		switch (cat) {
			case ICY :
				return NEIGES;
			case EXTREME_HILLS :
			case TAIGA :
				return climat(w, p) == 0 ? (r.nextBoolean() ? NEIGES : BOURDON) : r.nextBoolean() ? BOURDON : FORESTIERE;
			case DESERT :
			case MESA :
			case SAVANNA :
				return DESERT;
			case JUNGLE :
				return JUNGLE;
			case SWAMP :
				return MARAIS;
			case FOREST :
				return FORESTIERE;
			default :
				return climat(w, p) == 0 ? NEIGES : PRES;
		}
	}
}
