package net.mcreator.lemopemod.plante;

import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.item.ItemStack;

/** Les trois enfants du Vieux Geant, chacun avec son pouvoir (GardienPiquant, modeles : outils/plantes/heritiers.py). */
public enum Enfant {
	LAINE("laine", "Il", 0xFFFFB04A, "Soigneur", "Il soigne ceux qui vivent près de lui. Très résistant.",
			"« L'aîné ne dort plus depuis le départ des siens. Emmène-le, il prendra soin de vous tous. »"), //
	LUNE("lune", "Il", 0xFF8AB4FF, "Veilleur de nuit", "Il éclaire la nuit et éloigne les monstres. Ses coups ralentissent.",
			"« Le petit prince de lune s'ennuie des siens. Emmène-le : il n'a jamais vu de rivière. »"), //
	CORAIL("corail", "Elle", 0xFFFF6A5A, "Jardinière", "Tes cultures poussent deux fois plus vite, sans être piétinées. Elle frappe fort.",
			"« La petite infante a tout entendu. Elle veut voir la pluie, elle aussi. Prends-la avec toi. »");

	/** Donnee de l'objet ; le jeu s'en sert aussi pour choisir l'icone (modele de l'objet). Absente : le dauphin de laine. */
	private static final String CLE = "CustomModelData";

	public final String id, il;
	public final int couleur;
	/** Son metier en un mot, et ce que fait son pouvoir. */
	public final String role, pouvoir;
	/** Ce que dit le chamane quand il rejoint les siens par le troc. */
	final String adieu;

	Enfant(String id, String il, int couleur, String role, String pouvoir, String adieu) {
		this.id = id;
		this.il = il;
		this.couleur = couleur;
		this.role = role;
		this.pouvoir = pouvoir;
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

	public ITextComponent nom() {
		return new TranslationTextComponent("enfant_piquant.lemopemodv2." + this.id);
	}
}
