package net.mcreator.lemopemod.outils;

/**
 * GeckoLib range les controleurs d'animation d'apres leur nom (HashMap), pas dans l'ordre ou on les ajoute. Quand deux
 * controleurs animent le meme os, c'est le premier de cet ordre qui l'emporte (vu a l'essai visuel du 22 decembre) :
 * avec les noms « attaque » ou « attacking », la marche et le repos ecrasaient l'attaque (bras et cous immobiles).
 * Cases (sur 16) : special 0, souffle 5, action 9, procedure 11, ATTAQUE 12, mouvement et movement 13, attaque et attacking 14.
 * Un nouveau controleur qui doit passer avant la marche doit donc tomber dans une case plus petite que 13.
 */
public final class OrdreAnimations {
	/** Nom choisi pour sa place : apres « special » et « procedure », avant « mouvement ». Ne pas le changer. */
	public static final String ATTAQUE = "attaque_0";

	private OrdreAnimations() {
	}
}
