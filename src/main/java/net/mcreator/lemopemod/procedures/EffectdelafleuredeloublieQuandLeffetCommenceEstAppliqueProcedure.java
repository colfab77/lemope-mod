package net.mcreator.lemopemod.procedures;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.Entity;

import java.util.Random;
import java.util.Map;

/**
 * Debut de l'effet « Oubli » : une seule teleportation, a 6-15 blocs, sur le sol a l'air libre (jamais dans un mur ni dans le vide).
 * Avant : teleportation a la meme hauteur (dans les murs ou au-dessus du vide), deux fois de suite, et a chaque tick de l'effet.
 */
public class EffectdelafleuredeloublieQuandLeffetCommenceEstAppliqueProcedure {
	public static void executeProcedure(Map<String, Object> dependencies) {
		Entity entity = (Entity) dependencies.get("entity");
		if (entity == null || entity.world.isRemote)
			return;
		World w = entity.world;
		Random r = new Random();
		for (int essai = 0; essai < 12; essai++) {
			double a = r.nextDouble() * Math.PI * 2, d = 6 + r.nextDouble() * 9;
			int x = (int) Math.floor(entity.getPosX() + Math.cos(a) * d), z = (int) Math.floor(entity.getPosZ() + Math.sin(a) * d);
			BlockPos sol = w.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
			if (sol.getY() <= 1 || Math.abs(sol.getY() - entity.getPosY()) > 12)
				continue;
			if (!w.getBlockState(sol.down()).getMaterial().isSolid() || !w.isAirBlock(sol) || !w.isAirBlock(sol.up()))
				continue;
			entity.setPositionAndUpdate(x + 0.5, sol.getY(), z + 0.5);
			entity.fallDistance = 0;
			return; // une seule téléportation (avant : jusqu'à 12 sauts d'affilée, on se retrouvait très loin)
			return;
		}
	}
}
