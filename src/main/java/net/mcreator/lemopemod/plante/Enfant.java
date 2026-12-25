package net.mcreator.lemopemod.plante;

import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.item.ItemStack;

/** Les trois enfants du Vieux Geant, dans l'ordre ou le clan les confie (modeles : outils/plantes/heritiers.py). */
public enum Enfant {
	LAINE("laine", "Il", null), //
	LUNE("lune", "Il", "« Son frère lui manque. Emmène aussi le petit prince de lune : il n'a jamais vu de rivière. »"), //
	CORAIL("corail", "Elle", "« La petite infante a tout entendu. Elle veut voir la pluie, elle aussi. Prends-la avec toi. »");

	/** Donnee de l'objet ; le jeu s'en sert aussi pour choisir l'icone (modele de l'objet). Absente : le dauphin de laine. */
	private static final String CLE = "CustomModelData";

	public final String id, il;
	/** Ce que dit le chamane en le confiant ; pour l'aine, c'est le chef qui parle (ClanPiquants). */
	final String adieu;

	Enfant(String id, String il, String adieu) {
		this.id = id;
		this.il = il;
		this.adieu = adieu;
	}

	static Enfant de(int n) {
		return values()[Math.floorMod(n, values().length)];
	}

	static Enfant de(ItemStack s) {
		return de(s.hasTag() ? s.getTag().getInt(CLE) : 0);
	}

	/** Sa bouture ; l'aine n'a pas de donnee, comme les boutures d'avant : elles s'empilent ensemble. */
	public ItemStack bouture() {
		ItemStack s = new ItemStack(ClanPiquants.bouture);
		if (this != LAINE)
			s.getOrCreateTag().putInt(CLE, ordinal());
		return s;
	}

	ITextComponent nom() {
		return new TranslationTextComponent("enfant_piquant.lemopemodv2." + this.id);
	}
}
