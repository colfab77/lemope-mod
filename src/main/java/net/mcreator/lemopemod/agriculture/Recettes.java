package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Arrays;

/** Recettes du chaudron et de l'alambic d'herboriste. */
public final class Recettes {
	private Recettes() {
	}

	/** Chaudron : ingredients (dans n'importe quel ordre) -> potion, 3 doses. */
	public static final String[][] CHAUDRON = {{"elixir_sauge", "feuille_sauge", "feuille_sauge", "miel_fleurs"},
			{"gouttes_belladone", "baie_belladone", "baie_belladone", "essence_ombre"},
			{"elixir_givre", "petale_givre", "petale_givre", "essence_givre"},
			{"elixir_arcanique", "pollen_arcanique", "pollen_arcanique", "essence_arcane"},
			{"elixir_dragon", "petale_ecarlate", "petale_ecarlate", "essence_feu"},
			{"philtre_vie", "essence_vie", "miel_lavande", "fleur_camomille"},
			{"tisane_lavande", "brin_lavande", "brin_lavande", "miel_fleurs"},
			{"tasse_the", "feuille_the", "feuille_the", "miel_fleurs"}};

	/** Alambic : plante -> essence. */
	public static final Map<String, String> ALAMBIC = new HashMap<>();
	static {
		for (String s : new String[]{"feuille_sauge", "brin_lavande", "fleur_camomille", "feuilleplantain", "menthefeuille", "feuille_the"})
			ALAMBIC.put(s, "essence_vie");
		for (String s : new String[]{"piment_braise", "petale_ecarlate", "gemdelafleurededragon", "gingembre"})
			ALAMBIC.put(s, "essence_feu");
		for (String s : new String[]{"petale_givre"})
			ALAMBIC.put(s, "essence_givre");
		for (String s : new String[]{"pollen_arcanique", "fleuredelunefruit", "fruitfleureetoile", "tigedorfruit"})
			ALAMBIC.put(s, "essence_arcane");
		for (String s : new String[]{"baie_belladone", "mandragoreitem"})
			ALAMBIC.put(s, "essence_ombre");
		// apiculture et anciennes plantes du mod
		for (String s : new String[]{"gelee_royale", "feuilleortie", "fleure_chevrefeille", "feuille_chevrefeille", "latexpicenlie", "salade", "cone_houblon",
				"minecraft:sweet_berries", "minecraft:kelp", "minecraft:lily_pad", "minecraft:fern"})
			ALAMBIC.put(s, "essence_vie");
		for (String s : new String[]{"minecraft:blaze_powder", "minecraft:crimson_fungus"})
			ALAMBIC.put(s, "essence_feu");
		for (String s : new String[]{"minecraft:blue_ice", "minecraft:snowball"})
			ALAMBIC.put(s, "essence_givre");
		for (String s : new String[]{"ecaille_papillon", "poussiere_luciole", "minecraft:glowstone_dust", "minecraft:chorus_fruit", "minecraft:warped_fungus"})
			ALAMBIC.put(s, "essence_arcane");
		for (String s : new String[]{"minecraft:nether_wart", "minecraft:fermented_spider_eye", "minecraft:wither_rose", "minecraft:brown_mushroom",
				"minecraft:red_mushroom"})
			ALAMBIC.put(s, "essence_ombre");
	}

	/** Les cinq essences, dans l'ordre de l'affichage. */
	public static final List<String> ESSENCES = Arrays.asList("essence_vie", "essence_feu", "essence_givre", "essence_arcane", "essence_ombre",
			"essence_rosee", "essence_brise", "essence_argile", "essence_solaire");
	public static final String[] NOMS_ESSENCES = {"Vie", "Feu", "Givre", "Arcane", "Ombre", "Rosée", "Brise", "Argile", "Solaire"};
	public static final int[] COULEURS_ESSENCES = {0xFF5AD06A, 0xFFFF6A2A, 0xFF8AD8FF, 0xFFB45CFF, 0xFF5A3A7A, 0xFF3A8FE8, 0xFFCFF2EA,
			0xFFA07A4E, 0xFFFFE070};

	/** Une fiole vide : la bouteille en verre de Minecraft ou la fiole vide du mod. */
	public static boolean fiole(ItemStack s) {
		return !s.isEmpty() && (s.getItem() == net.minecraft.item.Items.GLASS_BOTTLE || "fiolevide".equals(id(s.getItem())));
	}

	/**
	 * L'essence que donne cet objet dans l'alambic, ou null. En plus de la liste : toutes les fleurs (vanilla et du mod)
	 * selon leur famille (fleurs arcaniques : arcane, de givre : givre, du dragon : feu, les autres : vie).
	 */
	public static String essence(ItemStack s) {
		if (s.isEmpty())
			return null;
		String e = ALAMBIC.get(id(s.getItem()));
		if (e != null)
			return e;
		if (s.getItem() instanceof net.minecraft.item.BlockItem) {
			Block b = ((net.minecraft.item.BlockItem) s.getItem()).getBlock();
			if (b instanceof PlanteBlock)
				return null;
			Fleurs.Famille f = Fleurs.famille(b.getDefaultState());
			if (f == null || f == Fleurs.Famille.DESERT && b != Blocks.CACTUS)
				return null;
			switch (f) {
				case ARCANE :
					return "essence_arcane";
				case GIVRE :
					return "essence_givre";
				case DRAGON :
				case NETHER :
				case DESERT :
					return "essence_feu";
				case FEUILLAGE :
					return null;
				default :
					return "essence_vie";
			}
		}
		return null;
	}

	public static String id(Item it) {
		ResourceLocation r = it.getRegistryName();
		return r == null || !"lemopemodv2".equals(r.getNamespace()) ? (r == null ? "" : r.toString()) : r.getPath();
	}

	public static Item item(String id) {
		return ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", id));
	}

	/** Un ingredient qui entre dans au moins une recette du chaudron. */
	public static boolean ingredientChaudron(Item it) {
		String id = id(it);
		for (String[] r : CHAUDRON)
			for (int i = 1; i < r.length; i++)
				if (r[i].equals(id))
					return true;
		return false;
	}

	/** La potion que donnent ces ingredients, ou null. */
	public static String potion(List<String> ingredients) {
		for (String[] r : CHAUDRON) {
			List<String> besoin = new ArrayList<>(Arrays.asList(r).subList(1, r.length));
			if (besoin.size() != ingredients.size())
				continue;
			List<String> reste = new ArrayList<>(ingredients);
			boolean ok = true;
			for (String b : besoin)
				if (!reste.remove(b)) {
					ok = false;
					break;
				}
			if (ok)
				return r[0];
		}
		return null;
	}

	/**
	 * Y a-t-il de la chaleur sous ce bloc ? Feu (de tout genre), feu de camp allume, lave, magma, four / fumoir / haut fourneau allume.
	 * On regarde le bloc juste dessous, et celui d'en dessous si le premier est un bloc qui laisse passer la chaleur (grille, dalle...).
	 */
	/** Pose sur une plaque de cuisson en cuivre elle-meme sur le feu : la machine va deux fois plus vite. */
	public static boolean rapide(IBlockReader w, BlockPos pos) {
		return w.getBlockState(pos.down()).getBlock() == net.mcreator.lemopemod.cuivre.Cuivre.plaque && chaud(w, pos);
	}

	public static boolean chaud(IBlockReader w, BlockPos pos) {
		for (int d = 1; d <= 2; d++) {
			BlockState s = w.getBlockState(pos.down(d));
			Block b = s.getBlock();
			if (b instanceof net.minecraft.block.AbstractFireBlock || b == Blocks.LAVA || b == Blocks.MAGMA_BLOCK)
				return true;
			if (b instanceof CampfireBlock)
				return s.get(CampfireBlock.LIT);
			if (b instanceof net.minecraft.block.AbstractFurnaceBlock)
				return s.get(net.minecraft.block.AbstractFurnaceBlock.LIT);
			if (!(b instanceof net.minecraft.block.SlabBlock || b == Blocks.IRON_BARS || b instanceof net.minecraft.block.TrapDoorBlock
					|| b == net.mcreator.lemopemod.cuivre.Cuivre.plaque))
				return false;
		}
		return false;
	}

	public static ItemStack pile(String id, int n) {
		Item it = item(id);
		return it == null ? ItemStack.EMPTY : new ItemStack(it, n);
	}
}
