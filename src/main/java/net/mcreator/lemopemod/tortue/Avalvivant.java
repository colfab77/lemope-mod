package net.mcreator.lemopemod.tortue;

import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;

/** Les six fleurs avalvivantes : chacune change le jardin du samourai. L'ordre est celui de la planche « jardin_lotus.png ». */
public enum Avalvivant {
	JAUNE("avalvivantjaune", 0xFFD94A), BLEU("avalvivantbleu", 0x4AA8FF), VIOLET("avalvivantviolet", 0xA050FF), ROUGE("avalvivantrouge",
			0xFF5030), BLANCHE("avalvivantblanche", 0xFFFFFF), NOIR("avalvivantnoir", 0x302838);

	private final String id;
	public final int couleur;

	Avalvivant(String id, int couleur) {
		this.id = id;
		this.couleur = couleur;
	}

	@Nullable
	public static Avalvivant de(ItemStack pile) {
		if (pile.isEmpty() || pile.getItem().getRegistryName() == null || !"lemopemodv2".equals(pile.getItem().getRegistryName().getNamespace()))
			return null;
		for (Avalvivant a : values())
			if (a.id.equals(pile.getItem().getRegistryName().getPath()))
				return a;
		return null;
	}
}
