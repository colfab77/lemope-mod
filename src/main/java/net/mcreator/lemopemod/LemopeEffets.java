package net.mcreator.lemopemod;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.IWorld;
import net.minecraft.particles.ParticleTypes;

/**
 * Effets visuels partages (particules) utilises par les sorts et invocations.
 */
public final class LemopeEffets {
	private LemopeEffets() {
	}

	/** Nuage d'ames et de fumee quand un serviteur est invoque. */
	public static void invocation(IWorld world, double x, double y, double z) {
		if (world instanceof ServerWorld) {
			ServerWorld sw = (ServerWorld) world;
			sw.spawnParticle(ParticleTypes.SOUL, x + 0.5, y + 0.5, z + 0.5, 25, 0.6, 0.6, 0.6, 0.03);
			sw.spawnParticle(ParticleTypes.LARGE_SMOKE, x + 0.5, y + 0.3, z + 0.5, 12, 0.5, 0.3, 0.5, 0.01);
			sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, x + 0.5, y + 0.1, z + 0.5, 15, 0.7, 0.05, 0.7, 0.01);
		}
	}

	/** Os et poussiere quand une invocation disparait. */
	public static void destruction(IWorld world, double x, double y, double z) {
		if (world instanceof ServerWorld) {
			ServerWorld sw = (ServerWorld) world;
			sw.spawnParticle(ParticleTypes.POOF, x + 0.5, y + 0.5, z + 0.5, 20, 0.5, 0.5, 0.5, 0.02);
			sw.spawnParticle(ParticleTypes.SOUL, x + 0.5, y + 0.8, z + 0.5, 8, 0.3, 0.3, 0.3, 0.05);
		}
	}

	/** Explosion bien visible de la bombe du mini squelette (l'explosion elle-meme est trop petite pour en faire). */
	public static void bombe(IWorld world, double x, double y, double z) {
		if (world instanceof ServerWorld) {
			ServerWorld sw = (ServerWorld) world;
			sw.spawnParticle(ParticleTypes.EXPLOSION_EMITTER, x, y + 0.5, z, 1, 0, 0, 0, 0);
			sw.spawnParticle(ParticleTypes.FLAME, x, y + 0.5, z, 40, 0.4, 0.4, 0.4, 0.15);
			sw.spawnParticle(ParticleTypes.LARGE_SMOKE, x, y + 0.5, z, 30, 0.6, 0.4, 0.6, 0.05);
			sw.spawnParticle(ParticleTypes.LAVA, x, y + 0.5, z, 10, 0.3, 0.3, 0.3, 0);
		}
	}
}
