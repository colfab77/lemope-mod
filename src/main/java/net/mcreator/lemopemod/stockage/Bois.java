package net.mcreator.lemopemod.stockage;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;

/** Les bois des tiroirs : un seul bloc, qui prend la couleur du bois utilise pour le fabriquer. */
public final class Bois {
	private Bois() {
	}

	private static final String[][] COULEURS = {{"spruce", "7A5A34"}, {"birch", "D7C185"}, {"jungle", "B88764"}, {"acacia", "BA6337"},
			{"dark_oak", "4F3218"}, {"crimson", "7E3A56"}, {"warped", "398382"}, {"cerisier", "E3A9B6"}, {"cocotier", "A8875A"},
			{"blackdeath", "35303A"}, {"oak", "B8945F"}};

	public static int couleur(String bois) {
		if (bois != null)
			for (String[] c : COULEURS)
				if (bois.contains(c[0]))
					return Integer.parseInt(c[1], 16);
		return 0xB8945F;
	}

	public static String nom(String bois) {
		if (bois == null || bois.isEmpty())
			return "chêne";
		String[][] noms = {{"spruce", "sapin"}, {"birch", "bouleau"}, {"jungle", "acajou"}, {"acacia", "acacia"}, {"dark_oak", "chêne noir"},
				{"crimson", "carmin"}, {"warped", "biscornu"}, {"cerisier", "cerisier"}, {"cocotier", "cocotier"}, {"blackdeath", "bois noir"},
				{"oak", "chêne"}};
		for (String[] n : noms)
			if (bois.contains(n[0]))
				return n[1];
		return "chêne";
	}

	/** Le bois garde dans l'objet (tiroir) : etiquette « bois ». */
	public static String de(ItemStack s) {
		CompoundNBT t = s.getTag();
		return t == null ? "" : t.getString("bois");
	}
}
