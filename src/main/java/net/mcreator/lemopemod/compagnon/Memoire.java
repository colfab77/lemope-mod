package net.mcreator.lemopemod.compagnon;

import net.minecraft.nbt.CompoundNBT;

/**
 * Ce qu'un compagnon a appris en regardant son maitre jouer.
 *
 * Chaque action du maitre (couper un arbre, miner un filon, tuer une bete, recolter, tuer un monstre, tirer a l'arc,
 * tomber bas en vie...) ajoute du poids a une habitude ; toutes les minutes les habitudes s'effacent un peu (x 0,9).
 * Le compagnon s'en sert :
 * - en mode Initiative : il fait de lui-meme l'activite favorite du maitre ;
 * - en combat : si le maitre est un archer, il reste pres de lui en garde du corps au lieu de charger ;
 * - pour l'aide : si le maitre se met souvent en danger, il le soigne plus tot.
 */
public class Memoire {
	public static final int BOIS = 0, MINE = 1, CHASSE = 2, CHAMPS = 3, COMBAT = 4, ARC = 5, DANGER = 6;
	public static final String[] NOMS = {"couper du bois", "miner", "chasser", "récolter", "combattre", "tirer à l'arc", "prendre des risques"};
	/** Les habitudes qui donnent un travail en mode Initiative (les autres changent seulement sa facon de faire). */
	public static final int NB_ACTIVITES = 5;
	private static final float MAX = 300F;

	private final float[] poids = new float[NOMS.length];

	public void observer(int habitude, float n) {
		if (habitude >= 0 && habitude < poids.length)
			poids[habitude] = Math.min(MAX, poids[habitude] + n);
	}

	public void oublier() {
		for (int i = 0; i < poids.length; i++)
			poids[i] *= 0.9F;
	}

	public float poids(int habitude) {
		return poids[habitude];
	}

	/** L'activite que le maitre fait le plus (BOIS, MINE, CHASSE, CHAMPS ou COMBAT), -1 si rien de net. */
	public int favori() {
		int best = -1;
		float max = 3F;
		for (int i = 0; i < NB_ACTIVITES; i++)
			if (poids[i] > max) {
				max = poids[i];
				best = i;
			}
		return best;
	}

	/** Le maitre est-il plutot archer que bretteur ? */
	public boolean maitreArcher() {
		return poids[ARC] > 4F && poids[ARC] > poids[COMBAT] * 0.6F;
	}

	/** Le maitre se met souvent en danger : on le soigne plus tot. */
	public float seuilSoin() {
		return poids[DANGER] > 4F ? 0.5F : 0.35F;
	}

	/** Resume lisible pour le menu : « miner 45 %, couper du bois 30 % ». */
	public String resume() {
		float total = 0;
		for (int i = 0; i < NB_ACTIVITES; i++)
			total += poids[i];
		if (total < 1F)
			return "rien encore. Jouez, je regarde.";
		StringBuilder sb = new StringBuilder();
		boolean[] pris = new boolean[NB_ACTIVITES];
		for (int k = 0; k < 3; k++) {
			int best = -1;
			for (int i = 0; i < NB_ACTIVITES; i++)
				if (!pris[i] && poids[i] >= 0.5F && (best < 0 || poids[i] > poids[best]))
					best = i;
			if (best < 0)
				break;
			pris[best] = true;
			if (sb.length() > 0)
				sb.append(", ");
			sb.append(NOMS[best]).append(' ').append(Math.round(100 * poids[best] / total)).append(" %");
		}
		if (maitreArcher())
			sb.append(" (archer)");
		return sb.toString();
	}

	public CompoundNBT ecrire() {
		CompoundNBT t = new CompoundNBT();
		for (int i = 0; i < poids.length; i++)
			t.putFloat("h" + i, poids[i]);
		return t;
	}

	public void lire(CompoundNBT t) {
		for (int i = 0; i < poids.length; i++)
			poids[i] = t.getFloat("h" + i);
	}
}
