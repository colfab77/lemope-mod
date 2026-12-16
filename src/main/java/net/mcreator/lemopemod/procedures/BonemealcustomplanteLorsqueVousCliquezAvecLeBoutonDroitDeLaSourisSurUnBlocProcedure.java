package net.mcreator.lemopemod.procedures;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.FallingBlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.item.BonemealcustomplanteItem;
import net.mcreator.lemopemod.block.IrisvioletteBlock;
import net.mcreator.lemopemod.block.IrisrougeBlock;
import net.mcreator.lemopemod.block.IrisroseBlock;
import net.mcreator.lemopemod.block.IrisjauneBlock;
import net.mcreator.lemopemod.block.IrisbleuBlock;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Random;
import java.util.Map;

public class BonemealcustomplanteLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBlocProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency world for procedure BonemealcustomplanteLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency x for procedure BonemealcustomplanteLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency y for procedure BonemealcustomplanteLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency z for procedure BonemealcustomplanteLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency entity for procedure BonemealcustomplanteLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		Entity entity = (Entity) dependencies.get("entity");
		if (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHeldItemMainhand() : ItemStack.EMPTY)
				.getItem() == BonemealcustomplanteItem.block) {
			if (entity instanceof PlayerEntity) {
				ItemStack _stktoremove = new ItemStack(BonemealcustomplanteItem.block);
				((PlayerEntity) entity).inventory.func_234564_a_(p -> _stktoremove.getItem() == p.getItem(), (int) 1,
						((PlayerEntity) entity).container.func_234641_j_());
			}
			for (int index0 = 0; index0 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 5, 7)); index0++) {
				if (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) >= 9) {
					if (world instanceof ServerWorld) {
						FallingBlockEntity blockToSpawn = new FallingBlockEntity((World) world, (x + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)),
								(y + 1), (z + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)), Blocks.GRASS.getDefaultState());
						blockToSpawn.fallTime = 1;
						world.addEntity(blockToSpawn);
					}
				} else if (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) >= 8) {
					if (world instanceof ServerWorld) {
						FallingBlockEntity blockToSpawn = new FallingBlockEntity((World) world, (x + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)),
								(y + 1), (z + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)), IrisroseBlock.block.getDefaultState());
						blockToSpawn.fallTime = 1;
						world.addEntity(blockToSpawn);
					}
				} else if (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) >= 7) {
					if (world instanceof ServerWorld) {
						FallingBlockEntity blockToSpawn = new FallingBlockEntity((World) world, (x + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)),
								(y + 1), (z + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)), IrisbleuBlock.block.getDefaultState());
						blockToSpawn.fallTime = 1;
						world.addEntity(blockToSpawn);
					}
				} else if (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) >= 6) {
					if (world instanceof ServerWorld) {
						FallingBlockEntity blockToSpawn = new FallingBlockEntity((World) world, (x + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)),
								(y + 1), (z + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)), IrisjauneBlock.block.getDefaultState());
						blockToSpawn.fallTime = 1;
						world.addEntity(blockToSpawn);
					}
				} else if (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) >= 5) {
					if (world instanceof ServerWorld) {
						FallingBlockEntity blockToSpawn = new FallingBlockEntity((World) world, (x + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)),
								(y + 1), (z + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)), IrisrougeBlock.block.getDefaultState());
						blockToSpawn.fallTime = 1;
						world.addEntity(blockToSpawn);
					}
				} else if (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) >= 4) {
					if (world instanceof ServerWorld) {
						FallingBlockEntity blockToSpawn = new FallingBlockEntity((World) world, (x + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)),
								(y + 1), (z + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)), IrisvioletteBlock.block.getDefaultState());
						blockToSpawn.fallTime = 1;
						world.addEntity(blockToSpawn);
					}
				} else if (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) >= 3) {
					if (world instanceof ServerWorld) {
						FallingBlockEntity blockToSpawn = new FallingBlockEntity((World) world, (x + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)),
								(y + 1), (z + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)), Blocks.GRASS.getDefaultState());
						blockToSpawn.fallTime = 1;
						world.addEntity(blockToSpawn);
					}
				} else if (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) >= 0) {
					if (world instanceof ServerWorld) {
						FallingBlockEntity blockToSpawn = new FallingBlockEntity((World) world, (x + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)),
								(y + 1), (z + MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), -5, 5)), Blocks.GRASS.getDefaultState());
						blockToSpawn.fallTime = 1;
						world.addEntity(blockToSpawn);
					}
				}
			}
		}
	}
}
