package net.mcreator.lemopemod.outils;

import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.entity.Entity;

/**
 * La place qu'une creature prend a l'ecran : sa boite, elargie pour les ailes, cornes et queues qui depassent. Le jeu ne la dessine
 * que si cette place est dans le champ de vision. (Avec « ignoreFrustumCheck », elle etait dessinee et animee meme derriere le joueur.)
 */
public final class Cadrage {
	private Cadrage() {
	}

	public static AxisAlignedBB large(Entity e) {
		return e.getBoundingBox().grow(Math.max(3, 2.5 * Math.max(e.getWidth(), e.getHeight())));
	}
}
