package net.mcreator.lemopemod.sort;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.Entity;

/**
 * Traînée des sorts nécromantiens lancés au bâton : un orbe d'âme rouge sang et or
 * qui tourne sur lui-même, à la place du livre volant d'avant. Côté joueur uniquement (aucun lag serveur).
 */
public final class TraineeMagique {
	/** Couleurs du nécromancien : rouge sang, or, noir. */
	private static final RedstoneParticleData SANG = new RedstoneParticleData(0.55F, 0.02F, 0.05F, 1.2F);
	private static final RedstoneParticleData OR = new RedstoneParticleData(0.95F, 0.75F, 0.15F, 0.8F);

	private TraineeMagique() {
	}

	public static void tick(Entity e) {
		World w = e.world;
		if (!w.isRemote)
			return;
		double x = e.getPosX(), y = e.getPosY() + e.getHeight() / 2, z = e.getPosZ();
		Vector3d m = e.getMotion();
		// coeur de l'orbe
		w.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 0, 0, 0);
		w.addParticle(SANG, x, y, z, 0, 0, 0);
		// deux runes qui tournent autour de la trajectoire
		double a = e.ticksExisted * 0.9;
		for (int i = 0; i < 2; i++) {
			double ang = a + i * Math.PI;
			w.addParticle(i == 0 ? OR : SANG, x + Math.cos(ang) * 0.35, y + Math.sin(ang) * 0.35, z + Math.sin(ang) * 0.35, 0, 0, 0);
		}
		// traînée qui se dissipe
		if (e.ticksExisted % 2 == 0)
			w.addParticle(ParticleTypes.SMOKE, x - m.x * 0.5, y - m.y * 0.5, z - m.z * 0.5, 0, 0.01, 0);
	}
}
