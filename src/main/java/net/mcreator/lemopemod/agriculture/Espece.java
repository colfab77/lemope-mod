package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.block.Block;

/**
 * Les dix nouvelles plantes cultivables. Chaque espece a un bloc « culture_<id> » (4 stades), une graine « graine_<id> »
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
	RAIFORT("raifort", "Raifort", "racine_raifort", 2, 0, 1, 2);

	public final String id;
	public final String nom;
	public final String recolte;
	public final int palier;
	public final int lumiere;
	public final int recolteMin;
	public final int recolteMax;
	/** Grande plante : deux blocs de haut a partir du 3e stade. */
	public final boolean haute;
	Block bloc;

	Espece(String id, String nom, String recolte, int palier, int lumiere, int min, int max) {
		this(id, nom, recolte, palier, lumiere, min, max, false);
	}

	Espece(String id, String nom, String recolte, int palier, int lumiere, int min, int max, boolean haute) {
		this.haute = haute;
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
		return ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", "graine_" + id));
	}

	public Item produit() {
		return ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", recolte));
	}

	public static Espece parId(String id) {
		for (Espece e : values())
			if (e.id.equals(id))
				return e;
		return null;
	}
}
