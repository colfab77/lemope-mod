package net.mcreator.lemopemod.procedures;

import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.SoupeortieItem;
import net.mcreator.lemopemod.item.SaladeseedItem;
import net.mcreator.lemopemod.item.SaladeItem;
import net.mcreator.lemopemod.item.RizseedItem;
import net.mcreator.lemopemod.item.RizbolleItem;
import net.mcreator.lemopemod.item.PiecetortueItem;
import net.mcreator.lemopemod.item.OrtieseedItem;
import net.mcreator.lemopemod.item.LivrenecromancienfermiersquelettiqueItem;
import net.mcreator.lemopemod.item.GingembreItem;
import net.mcreator.lemopemod.item.FleuredeluneseedItem;
import net.mcreator.lemopemod.item.FleuredelunefruitItem;
import net.mcreator.lemopemod.item.FleureChevrefeilleItem;
import net.mcreator.lemopemod.item.FeuilleChevrefeilleItem;
import net.mcreator.lemopemod.item.DaguetortueItem;
import net.mcreator.lemopemod.item.CoopperingotItem;
import net.mcreator.lemopemod.item.ChevrefeilleseedItem;
import net.mcreator.lemopemod.block.FleurdeloublieBlock;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Random;
import java.util.Map;

public class ProceduretradetortueProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Proceduretradetortue!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure Proceduretradetortue!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure Proceduretradetortue!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure Proceduretradetortue!");
			return;
		}
		if (dependencies.get("sourceentity") == null) {
			if (!dependencies.containsKey("sourceentity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency sourceentity for procedure Proceduretradetortue!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		Entity sourceentity = (Entity) dependencies.get("sourceentity");
		if (((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY)
				.getItem() == PiecetortueItem.block) {
			if (sourceentity instanceof PlayerEntity) {
				ItemStack _stktoremove = new ItemStack(PiecetortueItem.block);
				((PlayerEntity) sourceentity).inventory.func_234564_a_(p -> _stktoremove.getItem() == p.getItem(), (int) 1,
						((PlayerEntity) sourceentity).container.func_234641_j_());
			}
			if (Math.random() < 0.5) {
				if (Math.random() < 0.5) {
					if (Math.random() < 0.5) {
						for (int index0 = 0; index0 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 5)); index0++) {
							if (world instanceof World && !world.isRemote()) {
								ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(GingembreItem.block));
								entityToSpawn.setPickupDelay((int) 10);
								world.addEntity(entityToSpawn);
							}
						}
					} else {
						if (Math.random() < 0.5) {
							for (int index1 = 0; index1 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 4)); index1++) {
								if (world instanceof World && !world.isRemote()) {
									ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(SaladeseedItem.block));
									entityToSpawn.setPickupDelay((int) 10);
									world.addEntity(entityToSpawn);
								}
							}
						} else {
							for (int index2 = 0; index2 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 4)); index2++) {
								if (world instanceof World && !world.isRemote()) {
									ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(SaladeItem.block));
									entityToSpawn.setPickupDelay((int) 10);
									world.addEntity(entityToSpawn);
								}
							}
						}
					}
				} else {
					if (Math.random() < 0.5) {
						if (Math.random() < 0.5) {
							if (Math.random() > 0.3) {
								for (int index3 = 0; index3 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 2)); index3++) {
									if (world instanceof World && !world.isRemote()) {
										ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(ChevrefeilleseedItem.block));
										entityToSpawn.setPickupDelay((int) 10);
										world.addEntity(entityToSpawn);
									}
								}
							} else {
								for (int index4 = 0; index4 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 10)); index4++) {
									if (world instanceof World && !world.isRemote()) {
										ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(CoopperingotItem.block));
										entityToSpawn.setPickupDelay((int) 10);
										world.addEntity(entityToSpawn);
									}
								}
							}
						} else {
							for (int index5 = 0; index5 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 4)); index5++) {
								if (world instanceof World && !world.isRemote()) {
									ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(FeuilleChevrefeilleItem.block));
									entityToSpawn.setPickupDelay((int) 10);
									world.addEntity(entityToSpawn);
								}
							}
						}
					} else {
						if (Math.random() < 0.5) {
							for (int index6 = 0; index6 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 4)); index6++) {
								if (world instanceof World && !world.isRemote()) {
									ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(RizseedItem.block));
									entityToSpawn.setPickupDelay((int) 10);
									world.addEntity(entityToSpawn);
								}
							}
						} else {
							for (int index7 = 0; index7 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 2)); index7++) {
								if (world instanceof World && !world.isRemote()) {
									ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(RizbolleItem.block));
									entityToSpawn.setPickupDelay((int) 10);
									world.addEntity(entityToSpawn);
								}
							}
						}
					}
				}
			} else {
				if (Math.random() < 0.5) {
					if (Math.random() < 0.5) {
						if (Math.random() > 0.3) {
							for (int index8 = 0; index8 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 2)); index8++) {
								if (world instanceof World && !world.isRemote()) {
									ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(SoupeortieItem.block));
									entityToSpawn.setPickupDelay((int) 10);
									world.addEntity(entityToSpawn);
								}
							}
						} else {
							for (int index9 = 0; index9 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 2)); index9++) {
								if (world instanceof World && !world.isRemote()) {
									ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(FleuredeluneseedItem.block));
									entityToSpawn.setPickupDelay((int) 10);
									world.addEntity(entityToSpawn);
								}
							}
						}
					} else {
						if (Math.random() < 0.9) {
							for (int index10 = 0; index10 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 4)); index10++) {
								if (world instanceof World && !world.isRemote()) {
									ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(OrtieseedItem.block));
									entityToSpawn.setPickupDelay((int) 10);
									world.addEntity(entityToSpawn);
								}
							}
						} else {
							for (int index11 = 0; index11 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 1)); index11++) {
								if (world instanceof World && !world.isRemote()) {
									ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(DaguetortueItem.block));
									entityToSpawn.setPickupDelay((int) 10);
									world.addEntity(entityToSpawn);
								}
							}
						}
					}
				} else {
					if (Math.random() < 0.3) {
						for (int index12 = 0; index12 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 1)); index12++) {
							if (world instanceof World && !world.isRemote()) {
								ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(PiecetortueItem.block));
								entityToSpawn.setPickupDelay((int) 10);
								world.addEntity(entityToSpawn);
							}
						}
					} else {
						if (Math.random() < 0.4) {
							for (int index13 = 0; index13 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 4)); index13++) {
								if (world instanceof World && !world.isRemote()) {
									ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(CoopperingotItem.block));
									entityToSpawn.setPickupDelay((int) 10);
									world.addEntity(entityToSpawn);
								}
							}
						} else {
							if (Math.random() < 0.2) {
								for (int index14 = 0; index14 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 1)); index14++) {
									if (world instanceof World && !world.isRemote()) {
										ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(FleurdeloublieBlock.block));
										entityToSpawn.setPickupDelay((int) 10);
										world.addEntity(entityToSpawn);
									}
								}
							} else {
								if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 3) == 1) {
									for (int index15 = 0; index15 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 2)); index15++) {
										if (world instanceof World && !world.isRemote()) {
											ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z,
													new ItemStack(FleuredelunefruitItem.block));
											entityToSpawn.setPickupDelay((int) 10);
											world.addEntity(entityToSpawn);
										}
									}
								} else if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 3) == 2) {
									if (world instanceof World && !world.isRemote()) {
										ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z,
												new ItemStack(LivrenecromancienfermiersquelettiqueItem.block));
										entityToSpawn.setPickupDelay((int) 10);
										world.addEntity(entityToSpawn);
									}
								} else {
									for (int index16 = 0; index16 < (int) (MathHelper.nextDouble(java.util.concurrent.ThreadLocalRandom.current(), 1, 4)); index16++) {
										if (world instanceof World && !world.isRemote()) {
											ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z,
													new ItemStack(FleureChevrefeilleItem.block));
											entityToSpawn.setPickupDelay((int) 10);
											world.addEntity(entityToSpawn);
										}
									}
								}
							}
						}
					}
				}
			}
			if (Lemopemodv2ModVariables.pv(sourceentity).afiliation_tortue) {
				net.mcreator.lemopemod.tortue.ReputationTortue.ajouterPoints(sourceentity,
						net.mcreator.lemopemod.tortue.ReputationTortue.POINTS_COMMERCE);
			}
		}
	}
}
