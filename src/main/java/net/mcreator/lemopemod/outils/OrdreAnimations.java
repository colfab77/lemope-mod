package net.mcreator.lemopemod.outils;

/**
 * GeckoLib range les controleurs d'animation d'apres leur nom (table de hachage), pas dans l'ordre ou on les ajoute.
 * Quand deux controleurs animent le meme os, c'est cet ordre qui decide : avec le nom « attaque », le repos ecrasait
 * l'attaque (bras et cous immobiles), alors que « special » passait bien. Vu a l'essai visuel du 22 decembre.
 */
public final class OrdreAnimations {
	/** Meme code de hachage que « special » : l'attaque passe avant « mouvement ». Ne pas changer ce nom. */
	public static final String ATTAQUE = "specibM";

	private OrdreAnimations() {
	}
}
