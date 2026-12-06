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
	ROSE_DRAGON("rose_dragon", "Rose-dragon", "petale_ecarlate", 3, 5, 1, 2);

	public final String id;
	public final String nom;
	public final String recolte;
	public final int palier;
	public final int lumiere;
	public final int recolteMin;
	public final int recolteMax;
	Block bloc;

	Espece(String id, String nom, String recolte, int palier, int lumiere, int min, int max) {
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
