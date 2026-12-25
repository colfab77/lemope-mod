package net.mcreator.lemopemod.crafts;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;

import net.mcreator.lemopemod.cuisine.AtelierCuisine;

/**
 * Là où une chose se fabrique : établi, fours, machines du mod, marchands.
 * L'ordre ici est l'ordre d'affichage des recettes. Le petit tuto de chaque lieu est dans assets/lemopemodv2/crafts/tutos.json.
 */
public enum Lieu {
	ETABLI("minecraft:crafting_table", "Établi"), //
	ATELIER("atelier_cuisine", "Atelier de cuisine"), //
	FOUR("minecraft:furnace", "Four"), //
	HAUT_FOURNEAU("minecraft:blast_furnace", "Haut fourneau"), //
	FUMOIR_MINECRAFT("minecraft:smoker", "Fumoir de Minecraft"), //
	FEU_DE_CAMP("minecraft:campfire", "Feu de camp"), //
	TAILLEUR("minecraft:stonecutter", "Tailleur de pierre"), //
	FORGERON("minecraft:smithing_table", "Table de forgeron"), //
	CULTURE("graine_avoine", "Culture"), //
	CROISEMENT("tuteur", "Croisement au tuteur"), //
	ALAMBIC("alambic", "Alambic"), //
	ALAMBIC_HERBORISTE("alambic_herboriste", "Alambic d'herboriste"), //
	CHAUDRON("chaudron_herboriste", "Chaudron d'herboriste"), //
	BARATTE("baratte", "Baratte"), //
	CHAUDRON_FROMAGE("chaudron_fromage", "Chaudron à fromage"), //
	ETAGERE("etagere_affinage", "Étagère d'affinage"), //
	SECHOIR("sechoir", "Séchoir"), //
	FUMOIR("fumoir", "Fumoir"), //
	CUVE("cuve_brassage", "Cuve de brassage"), //
	ALAMBIC_CUIVRE("alambic_cuivre", "Alambic de cuivre"), //
	TONNEAU("tonneau_garde", "Tonneau de garde"), //
	RUCHE("ruche_herboriste", "Ruche d'herboriste"), //
	INSECTARIUM("insectarium", "Insectarium"), //
	SEVE("collecteur_seve", "Collecteur de sève"), //
	ENCLUME("enclume_runique", "Enclume runique"), //
	AUTEL("autelnecromancien", "Autel nécromancien"), //
	FLEUR_MORT("fleursdelamort", "Fleur de la mort"), //
	TRANSMUTATION("livresortdetransmutationnecromancien", "Sort de transmutation"), //
	TORTUES("piecetortue", "Marchand tortue"), //
	REINE("piecedelareinetortue", "Reine des tortues"), //
	EMPEREUR("pieceempereurdessquelettes", "Empereur des Squelettes"), //
	PIQUANTS("fleur_de_saguaro", "Chamane des Piquants");

	public final String objet, nom;

	Lieu(String objet, String nom) {
		this.objet = objet;
		this.nom = nom;
	}

	/** Le nom de ce lieu dans tutos.json. */
	public String id() {
		return name().toLowerCase(java.util.Locale.ROOT);
	}

	public ItemStack icone() {
		return pile(objet, 1);
	}

	/** Un marchand : la fiche montre un échange, pas une fabrication. */
	public boolean marchand() {
		return ordinal() >= TORTUES.ordinal();
	}

	/** Le lieu dont cet objet est la machine, ou null. */
	public static Lieu de(Item i) {
		for (Lieu l : values())
			if (!l.marchand() && l != CULTURE && item(l.objet) == i)
				return l;
		return null;
	}

	/** Le lieu d'un genre de recette de Minecraft (ou de l'atelier de cuisine), ou null. */
	static Lieu de(IRecipeType<?> t) {
		return t == IRecipeType.CRAFTING ? ETABLI
				: t == AtelierCuisine.TYPE ? ATELIER
						: t == IRecipeType.SMELTING ? FOUR
								: t == IRecipeType.BLASTING ? HAUT_FOURNEAU
										: t == IRecipeType.SMOKING ? FUMOIR_MINECRAFT
												: t == IRecipeType.CAMPFIRE_COOKING ? FEU_DE_CAMP
														: t == IRecipeType.STONECUTTING ? TAILLEUR : t == IRecipeType.SMITHING ? FORGERON : null;
	}

	/** Un objet par son nom (« lemopemodv2: » par défaut), ou null. */
	public static Item item(String id) {
		Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id.indexOf(':') < 0 ? "lemopemodv2:" + id : id));
		return i == Items.AIR ? null : i;
	}

	public static ItemStack pile(String id, int n) {
		Item i = item(id);
		return i == null ? ItemStack.EMPTY : new ItemStack(i, n);
	}
}
