package net.mcreator.lemopemod.procedures;

import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.item.Voidestonet2Item;
import net.mcreator.lemopemod.item.VoidestoneItem;
import net.mcreator.lemopemod.item.TigedorfruitItem;
import net.mcreator.lemopemod.item.PiecedelareinetortueItem;
import net.mcreator.lemopemod.block.FleuredegivreBlock;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Random;
import java.util.Map;

public class TigedorfruitEvenementAuClicDroitDansLairProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure TigedorfruitEvenementAuClicDroitDansLair!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure TigedorfruitEvenementAuClicDroitDansLair!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure TigedorfruitEvenementAuClicDroitDansLair!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure TigedorfruitEvenementAuClicDroitDansLair!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure TigedorfruitEvenementAuClicDroitDansLair!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		Entity entity = (Entity) dependencies.get("entity");
		if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) == 1) {
			for (int index0 = 0; index0 < (int) (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 5, 7)); index0++) {
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(Blocks.DIAMOND_BLOCK));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
			}
		} else if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) == 2) {
			for (int index1 = 0; index1 < (int) (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 5, 20)); index1++) {
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(Blocks.GOLD_BLOCK));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
			}
		} else if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) == 3) {
			for (int index2 = 0; index2 < (int) (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 5, 7)); index2++) {
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(PiecedelareinetortueItem.block));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
			}
		} else if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) == 4) {
			for (int index3 = 0; index3 < (int) (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 5, 7)); index3++) {
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(Blocks.NETHERITE_BLOCK));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
			}
		} else if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) == 5) {
			for (int index4 = 0; index4 < (int) (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 10, 30)); index4++) {
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(Blocks.IRON_BLOCK));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
			}
		} else if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) == 6) {
			for (int index5 = 0; index5 < (int) (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 10)); index5++) {
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(FleuredegivreBlock.block));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
			}
		} else if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) == 7) {
			for (int index6 = 0; index6 < (int) (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 1)); index6++) {
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(VoidestoneItem.block));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
			}
		} else if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) == 8) {
			for (int index7 = 0; index7 < (int) (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 1)); index7++) {
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(Voidestonet2Item.block));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
			}
		} else if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) == 9) {
			for (int index8 = 0; index8 < (int) (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 6)); index8++) {
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(Items.TOTEM_OF_UNDYING));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
			}
		} else if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) == 10) {
			for (int index9 = 0; index9 < (int) (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 5, 15)); index9++) {
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
			}
		}
		if (entity instanceof PlayerEntity) {
			ItemStack _stktoremove = new ItemStack(TigedorfruitItem.block);
			((PlayerEntity) entity).inventory.func_234564_a_(p -> _stktoremove.getItem() == p.getItem(), (int) 1,
					((PlayerEntity) entity).container.func_234641_j_());
		}
	}
}
