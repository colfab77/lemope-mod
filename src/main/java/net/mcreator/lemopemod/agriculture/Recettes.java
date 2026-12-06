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

	/** Y a-t-il du feu sous ce bloc ? (feu, feu de camp allume, lave, bloc de magma) */
	public static boolean chaud(IBlockReader w, BlockPos pos) {
		BlockState s = w.getBlockState(pos.down());
		Block b = s.getBlock();
		if (b == Blocks.FIRE || b == Blocks.SOUL_FIRE || b == Blocks.LAVA || b == Blocks.MAGMA_BLOCK)
			return true;
		return b instanceof CampfireBlock && s.get(CampfireBlock.LIT);
	}

	public static ItemStack pile(String id, int n) {
		Item it = item(id);
		return it == null ? ItemStack.EMPTY : new ItemStack(it, n);
	}
}
