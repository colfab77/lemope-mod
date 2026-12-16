package net.mcreator.lemopemod.procedures;

import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.item.ItemEntity;

import net.mcreator.lemopemod.block.LaineverdoyanteBlock;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Random;
import java.util.Map;

public class MoutonVerdoyantQuandLentiteMeurtProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure MoutonVerdoyantQuandLentiteMeurt!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure MoutonVerdoyantQuandLentiteMeurt!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure MoutonVerdoyantQuandLentiteMeurt!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure MoutonVerdoyantQuandLentiteMeurt!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		for (int index0 = 0; index0 < (int) (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 3)); index0++) {
			if (world instanceof World && !world.isRemote()) {
				ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(Items.MUTTON));
				entityToSpawn.setPickupDelay((int) 10);
				world.addEntity(entityToSpawn);
			}
		}
		for (int index1 = 0; index1 < (int) (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 3)); index1++) {
			if (world instanceof World && !world.isRemote()) {
				ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(LaineverdoyanteBlock.block));
				entityToSpawn.setPickupDelay((int) 10);
				world.addEntity(entityToSpawn);
			}
		}
	}
}
