package net.mcreator.lemopemod.procedures;

import net.minecraft.world.IWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;

import net.mcreator.lemopemod.block.PicdeglaceBlock;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Random;
import java.util.Map;

public class PicDeGlaceLancerDistance1LorsqueProjectileVolantTickProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure PicDeGlaceLancerDistance1LorsqueProjectileVolantTick!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure PicDeGlaceLancerDistance1LorsqueProjectileVolantTick!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure PicDeGlaceLancerDistance1LorsqueProjectileVolantTick!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure PicDeGlaceLancerDistance1LorsqueProjectileVolantTick!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		if (world.getBlockState(new BlockPos(x, y - 0.8, z)).isSolid() == true) {
			if (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) < 2) {
				world.setBlockState(new BlockPos(x, y, z), PicdeglaceBlock.block.getDefaultState(), 3);
			}
		} else if (world.getBlockState(new BlockPos(x, y - 1.8, z)).isSolid() == true) {
			if (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) < 2) {
				world.setBlockState(new BlockPos(x, y - 0.8, z), PicdeglaceBlock.block.getDefaultState(), 3);
			}
		}
	}
}
