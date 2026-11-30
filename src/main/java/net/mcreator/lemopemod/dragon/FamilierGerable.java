package net.mcreator.lemopemod.dragon;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;

/**
 * Un familier que le Baton du Dompteur sait gerer (en plus du dragon) : meme menu, memes ordres.
 * Deplacement 0..3 et combat 0..3 comme le dragon ; 20 = viens ici.
 */
public interface FamilierGerable {
	boolean isOwner(LivingEntity e);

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
