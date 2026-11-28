package net.mcreator.lemopemod.procedures;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.world.Explosion;
import net.minecraft.particles.ParticleTypes;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class Bombes1LorsqueLeProjectileToucheUneEntiteVivanteProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Bombes1LorsqueLeProjectileToucheUneEntiteVivante!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure Bombes1LorsqueLeProjectileToucheUneEntiteVivante!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure Bombes1LorsqueLeProjectileToucheUneEntiteVivante!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure Bombes1LorsqueLeProjectileToucheUneEntiteVivante!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		if (world instanceof World && !((World) world).isRemote) {
			((World) world).createExplosion(null, (int) x, (int) y, (int) z, (float) 2, Explosion.Mode.BREAK);
		}
		if (world instanceof ServerWorld) {
			((ServerWorld) world).spawnParticle(ParticleTypes.EXPLOSION, x, y, z, (int) 5, 3, 3, 3, 1);
		}
	}
}
