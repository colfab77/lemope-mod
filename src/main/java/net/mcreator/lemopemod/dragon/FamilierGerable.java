package net.mcreator.lemopemod.dragon;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;

/**
 * Un familier que le Baton du Dompteur sait gerer (en plus du dragon) : meme menu, memes ordres.
 * Deplacement 0..3 et combat 0..3 comme le dragon ; 20 = viens ici.
 */
public interface FamilierGerable {
	/**
	 * Ce joueur est-il son maitre ? (Pas « isOwner » : ce nom-la est celui de TameableEntity, renomme a la compilation
	 * du mod ; l'interface se retrouvait sans implementation en jeu et le baton faisait planter.)
	 */
	boolean estMaitre(LivingEntity e);

	int getMode();

	int getCombat();

	/** Ordre recu du menu (cote serveur). */
	void ordre(PlayerEntity joueur, int action);

	/** Les 4 boutons de deplacement. */
	default String[] nomsModes() {
		return new String[]{"Me suivre au sol", "Me suivre en volant", "Rester ici", "Se promener"};
	}

	/** Titre du menu. */
	String nomFamilier();
}
