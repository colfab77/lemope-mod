package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.block.Block;

/**
 * Les plantes cultivables. Chaque espece a un bloc « culture_<id> » (4 stades), une graine « graine_<id> »
 * et une recolte. Palier 1 = graine trouvee dans les herbes, 2 = croisement, 3 = croisement rare.
 */
public enum Espece {
	AVOINE("avoine", "Avoine dorée", "avoine", 1, 0, 2, 3),
	TOMATE("tomate", "Tomate rubis", "tomate", 1, 0, 1, 3),
	LAVANDE("lavande", "Lavande", "brin_lavande", 1, 0, 1, 3),
	PIMENT("piment", "Piment de braise", "piment_braise", 1, 0, 1, 3),
	COURGE("courge", "Courge lanterne", "courge_lanterne", 2, 12, 1, 1),
	SAUGE("sauge", "Sauge d'argent", "feuille_sauge", 2, 0, 1, 3),
	BELLADONE("belladone", "Belladone", "baie_belladone", 2, 0, 1, 3),
	LYS_GIVRE("lys_givre", "Lys de givre", "petale_givre", 2, 6, 1, 2),
	ORCHIDEE("orchidee", "Orchidée arcanique", "pollen_arcanique", 3, 9, 1, 2),
	ROSE_DRAGON("rose_dragon", "Rose-dragon", "petale_ecarlate", 3, 5, 1, 2),
	// --- le potager (2e lot) : plantes de tous les jours
	FRAISE("fraise", "Fraise", "fraise", 1, 0, 2, 4),
	MYRTILLE("myrtille", "Myrtille", "myrtille", 1, 0, 2, 4),
	OIGNON("oignon", "Oignon", "oignon", 1, 0, 1, 3),
	AIL("ail", "Ail", "gousse_ail", 1, 0, 2, 4),
	CHOU("chou", "Chou", "chou", 1, 0, 1, 1),
	MAIS("mais", "Maïs", "epi_mais", 1, 0, 1, 3, true),
	HARICOT("haricot", "Haricot", "haricots", 1, 0, 2, 4, true),
	RADIS("radis", "Radis", "radis", 1, 0, 1, 3),
	ORGE("orge", "Orge", "orge", 1, 0, 2, 3),
	COTON("coton", "Coton", "coton", 1, 0, 1, 3, true),
	LIN("lin", "Lin", "fibre_lin", 1, 0, 2, 4),
	CAMOMILLE("camomille", "Camomille", "fleur_camomille", 1, 0, 1, 3),
	THE("the", "Théier", "feuille_the", 2, 0, 2, 4),
	HOUBLON("houblon", "Houblon", "cone_houblon", 2, 0, 1, 3, true),
	RAISIN("raisin", "Vigne", "grappe_raisin", 2, 0, 1, 3, true),
	// --- les plantes-racines (cuisine)
	PANAIS("panais", "Panais", "panais", 1, 0, 1, 3),
	BETTERAVE_SUCRIERE("betterave_sucriere", "Betterave sucrière", "betterave_sucriere", 1, 0, 1, 3),
	NAVET("navet", "Navet", "navet", 1, 0, 2, 4),
	TOPINAMBOUR("topinambour", "Topinambour", "topinambour", 1, 0, 2, 4),
	RAIFORT("raifort", "Raifort", "racine_raifort", 2, 0, 1, 2),
	// --- les plantes d'avant (Minecraft et anciennes du mod) : semees sur un tuteur, ou avec une graine amelioree, elles poussent comme
	// les nouvelles (qualites, cueillette au clic droit, croisements). Leur graine et leur recolte existaient deja.
	BLE("ble", "Blé", "minecraft:wheat", 1, 2, "minecraft:wheat_seeds", "minecraft:wheat"),
	CAROTTE("carotte", "Carotte", "minecraft:carrot", 2, 4, "minecraft:carrot", "minecraft:carrots"),
	PATATE("patate", "Pomme de terre", "minecraft:potato", 2, 4, "minecraft:potato", "minecraft:potatoes"),
	BETTERAVE("betterave", "Betterave", "minecraft:beetroot", 1, 3, "minecraft:beetroot_seeds", "minecraft:beetroots"),
	ORTIE("ortie", "Ortie", "feuilleortie", 1, 3, "ortieseed", null),
	MANDRAGORE("mandragore", "Mandragore", "mandragoreitem", 1, 2, "mandragoreseed", null),
	MENTHE("menthe", "Menthe", "menthefeuille", 1, 3, "menthegraine", null),
	FLEUR_LUNE("fleur_lune", "Fleur de lune", "fleuredelunefruit", 1, 2, "fleuredeluneseed", null),
	FLEUR_ETOILE("fleur_etoile", "Fleur d'étoile", "fruitfleureetoile", 1, 2, "grainefleureetoile", null),
	PLANTE_DRAGON("plante_dragon", "Plante du dragon", "gemdelafleurededragon", 1, 2, "grainedefleurededragon", null),
	GINGEMBRE("gingembre", "Gingembre", "gingembre", 2, 4, "gingembre", null),
	RIZ("riz", "Riz", "riz", 2, 3, "rizseed", null),
	CHEVREFEUILLE("chevrefeuille", "Chèvrefeuille", "fleure_chevrefeille", 1, 2, "chevrefeilleseed", null),
	PICENLI("picenli", "Pissenlit", "piceliphase_2", 1, 3, "grainepicenlie", null),
	SALADE("salade", "Salade", "salade", 1, 3, "saladeseed", null);

	public final String id;
	public final String nom;
	public final String recolte;
	public final int palier;
	public final int lumiere;
	public final int recolteMin;
	public final int recolteMax;
	/** Grande plante : deux blocs de haut a partir du 3e stade. */
	public final boolean haute;
	/** Plante qui existait deja : cette graine et cette recolte ne sont pas creees par l'agriculture. */
	public final boolean ancienne;
	private final String graine;
	/** Pour une plante de Minecraft : sa culture normale (semee a plat, sans qualites). */
	private final String vanille;
	Block bloc;

	Espece(String id, String nom, String recolte, int palier, int lumiere, int min, int max) {
		this(id, nom, recolte, palier, lumiere, min, max, false);
	}

	Espece(String id, String nom, String recolte, int palier, int lumiere, int min, int max, boolean haute) {
		this(id, nom, recolte, palier, lumiere, min, max, haute, "graine_" + id, null, false);
	}

	Espece(String id, String nom, String recolte, int min, int max, String graine, String vanille) {
		this(id, nom, recolte, 1, 0, min, max, false, graine, vanille, true);
	}

	Espece(String id, String nom, String recolte, int palier, int lumiere, int min, int max, boolean haute, String graine, String vanille,
			boolean ancienne) {
		this.haute = haute;
		this.graine = graine;
		this.vanille = vanille;
		this.ancienne = ancienne;
		this.id = id;
		this.nom = nom;
		this.recolte = recolte;
		this.palier = palier;
		this.lumiere = lumiere;
		this.recolteMin = min;
		this.recolteMax = max;
	}

	public Block bloc() {
		return bloc;
	}

	public Item graine() {
		return ForgeRegistries.ITEMS.getValue(nomComplet(graine));
	}

	public Item produit() {
		return ForgeRegistries.ITEMS.getValue(nomComplet(recolte));
	}

	private static ResourceLocation nomComplet(String nom) {
		return nom.indexOf(':') >= 0 ? new ResourceLocation(nom) : new ResourceLocation("lemopemodv2", nom);
	}

	/** La culture de Minecraft (ble, carottes...), ou null pour une plante du mod. */
	public Block blocVanille() {
		return vanille == null ? null : ForgeRegistries.BLOCKS.getValue(nomComplet(vanille));
	}

	/** Les fleurs de lune et d'etoile ne poussent que la nuit. */
	public boolean nocturne() {
		return this == FLEUR_LUNE || this == FLEUR_ETOILE;
	}

	/** L'espece que seme cet objet (nouvelle graine, graine de Minecraft ou ancienne graine du mod), ou null. */
	public static Espece parGraine(Item it) {
		if (it instanceof GraineItem)
			return ((GraineItem) it).espece;
		ResourceLocation nom = it.getRegistryName();
		if (nom == null)
			return null;
		for (Espece e : values())
			if (e.ancienne && nomComplet(e.graine).equals(nom))
				return e;
		return null;
	}

	public static Espece parId(String id) {
		for (Espece e : values())
			if (e.id.equals(id))
				return e;
		return null;
	}
}
