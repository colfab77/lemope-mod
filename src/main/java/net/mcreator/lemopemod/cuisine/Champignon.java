package net.mcreator.lemopemod.cuisine;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.block.Block;

/**
 * Les champignons comestibles (et le faux-cepe). Chacun a un bloc pose (meme nom que l'objet), qui pousse a l'ombre
 * (lumiere 12 ou moins), et se cultive sur la buche de culture. Tous sauf le faux-cepe se sechent au sechoir.
 */
public enum Champignon {
	CEPE("cepe", "Cèpe", 2, 0.3f, 0),
	GIROLLE("girolle", "Girolle", 2, 0.3f, 0),
	MORILLE("morille", "Morille", 1, 0.2f, 0),
	PIED_MOUTON("pied_mouton", "Pied-de-mouton", 2, 0.3f, 0),
	PROFONDEURS("champignon_profondeurs", "Champignon des profondeurs", 1, 0.2f, 7),
	TROMPETTE("trompette_mort", "Trompette de la mort", 1, 0.2f, 0),
	FAUX_CEPE("faux_cepe", "Cèpe", 2, 0.1f, 0);

	public final String id;
	public final String nom;
	public final int faim;
	public final float saturation;
	public final int lumiere;
	Block bloc;

	Champignon(String id, String nom, int faim, float saturation, int lumiere) {
		this.id = id;
		this.nom = nom;
		this.faim = faim;
		this.saturation = saturation;
		this.lumiere = lumiere;
	}

	/** Se cultive sur la buche et se seche (pas le faux-cepe). */
	public boolean cultivable() {
		return this != FAUX_CEPE;
	}

	public Block bloc() {
		return bloc;
	}

	public Item objet() {
		return ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", id));
	}

	public String idSeche() {
		return id + "_seche";
	}

	public Item seche() {
		return ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", idSeche()));
	}

	public static Champignon de(Item i) {
		if (i == null || i.getRegistryName() == null || !"lemopemodv2".equals(i.getRegistryName().getNamespace()))
			return null;
		String p = i.getRegistryName().getPath();
		for (Champignon c : values())
			if (c.id.equals(p))
				return c;
		return null;
	}
}
