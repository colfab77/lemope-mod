package net.mcreator.lemopemod.procedures;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.VagabonsqueletteEntity;
import net.mcreator.lemopemod.entity.SqueletteavecepeealphaEntity;
import net.mcreator.lemopemod.entity.ReinedessquelettesEntity;
import net.mcreator.lemopemod.entity.MinisquelettesortilegeultraagressifEntity;
import net.mcreator.lemopemod.entity.EmpereurdessquelettesEntity;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Random;
import java.util.Map;
import java.util.List;
import java.util.Comparator;

public class EmpereurdessquelettesChaqueMiseAJourDeTickDeLentiteProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure EmpereurdessquelettesChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure EmpereurdessquelettesChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure EmpereurdessquelettesChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure EmpereurdessquelettesChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure EmpereurdessquelettesChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		Entity entity = (Entity) dependencies.get("entity");
		boolean found = false;
		double sx = 0;
		double sy = 0;
		double sz = 0;
		if (!(((entity instanceof MobEntity) ? ((MobEntity) entity).getAttackTarget() : null) == null)) {
			entity.getPersistentData().putDouble("Spawn", (entity.getPersistentData().getDouble("Spawn") + 1));
			entity.getPersistentData().putDouble("SpawnBoss", (entity.getPersistentData().getDouble("SpawnBoss") + 1));
			if (entity.getPersistentData().getDouble("Spawn") == 40) {
				if (entity instanceof EmpereurdessquelettesEntity.CustomEntity) {
					((EmpereurdessquelettesEntity.CustomEntity) entity).animationprocedure = "invocation";
				}
				for (int index0 = 0; index0 < (int) (MathHelper.nextInt(new Random(), 1, 2)); index0++) {
					if (world instanceof ServerWorld) {
						Entity entityToSpawn = new SqueletteavecepeealphaEntity.CustomEntity(SqueletteavecepeealphaEntity.entity, (World) world);
						entityToSpawn.setLocationAndAngles(x, y, z, world.getRandom().nextFloat() * 360F, 0);
						if (entityToSpawn instanceof MobEntity)
							((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world,
									world.getDifficultyForLocation(entityToSpawn.getPosition()), SpawnReason.MOB_SUMMONED, (ILivingEntityData) null,
									(CompoundNBT) null);
						world.addEntity(entityToSpawn);
					}
				}
			} else if (entity.getPersistentData().getDouble("Spawn") == 120) {
				if (entity instanceof EmpereurdessquelettesEntity.CustomEntity) {
					((EmpereurdessquelettesEntity.CustomEntity) entity).animationprocedure = "invocation";
				}
				for (int index1 = 0; index1 < (int) (MathHelper.nextInt(new Random(), 1, 2)); index1++) {
					if (world instanceof ServerWorld) {
						Entity entityToSpawn = new SqueletteavecepeealphaEntity.CustomEntity(SqueletteavecepeealphaEntity.entity, (World) world);
						entityToSpawn.setLocationAndAngles(x, y, z, world.getRandom().nextFloat() * 360F, 0);
						if (entityToSpawn instanceof MobEntity)
							((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world,
									world.getDifficultyForLocation(entityToSpawn.getPosition()), SpawnReason.MOB_SUMMONED, (ILivingEntityData) null,
									(CompoundNBT) null);
						world.addEntity(entityToSpawn);
					}
				}
			} else if (entity.getPersistentData().getDouble("Spawn") == 180) {
				if (entity instanceof EmpereurdessquelettesEntity.CustomEntity) {
					((EmpereurdessquelettesEntity.CustomEntity) entity).animationprocedure = "invocation";
				}
				if (world instanceof ServerWorld) {
					Entity entityToSpawn = new VagabonsqueletteEntity.CustomEntity(VagabonsqueletteEntity.entity, (World) world);
					entityToSpawn.setLocationAndAngles(x, y, z, world.getRandom().nextFloat() * 360F, 0);
					if (entityToSpawn instanceof MobEntity)
						((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(entityToSpawn.getPosition()),
								SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
					world.addEntity(entityToSpawn);
				}
			} else if (entity.getPersistentData().getDouble("Spawn") == 250) {
				if (entity instanceof EmpereurdessquelettesEntity.CustomEntity) {
					((EmpereurdessquelettesEntity.CustomEntity) entity).animationprocedure = "invocation";
				}
				if (world instanceof ServerWorld) {
					Entity entityToSpawn = new MinisquelettesortilegeultraagressifEntity.CustomEntity(
							MinisquelettesortilegeultraagressifEntity.entity, (World) world);
					entityToSpawn.setLocationAndAngles(x, y, z, world.getRandom().nextFloat() * 360F, 0);
					if (entityToSpawn instanceof MobEntity)
						((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(entityToSpawn.getPosition()),
								SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
					world.addEntity(entityToSpawn);
				}
			} else if (entity.getPersistentData().getDouble("SpawnBoss") == 800) {
				if (entity instanceof EmpereurdessquelettesEntity.CustomEntity) {
					((EmpereurdessquelettesEntity.CustomEntity) entity).animationprocedure = "invocation";
				}
				if (world instanceof ServerWorld) {
					Entity entityToSpawn = new ReinedessquelettesEntity.CustomEntity(ReinedessquelettesEntity.entity, (World) world);
					entityToSpawn.setLocationAndAngles(x, y, z, world.getRandom().nextFloat() * 360F, 0);
					if (entityToSpawn instanceof MobEntity)
						((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(entityToSpawn.getPosition()),
								SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
					world.addEntity(entityToSpawn);
				}
			} else if (entity.getPersistentData().getDouble("SpawnBoss") == 1600) {
				if (entity instanceof EmpereurdessquelettesEntity.CustomEntity) {
					((EmpereurdessquelettesEntity.CustomEntity) entity).animationprocedure = "invocation";
				}
				if (world instanceof ServerWorld) {
					Entity entityToSpawn = new ReinedessquelettesEntity.CustomEntity(ReinedessquelettesEntity.entity, (World) world);
					entityToSpawn.setLocationAndAngles(x, y, z, world.getRandom().nextFloat() * 360F, 0);
					if (entityToSpawn instanceof MobEntity)
						((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(entityToSpawn.getPosition()),
								SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
					world.addEntity(entityToSpawn);
				}
			}
			if (MathHelper.nextInt(new Random(), 1, 1000) == 230) {
				sx = 0;
				found = (false);
				for (int index2 = 0; index2 < (int) (12); index2++) {
					sy = 0;
					for (int index3 = 0; index3 < (int) (3); index3++) {
						sz = 0;
						for (int index4 = 0; index4 < (int) (12); index4++) {
							{
								List<Entity> _entfound = world
										.getEntitiesWithinAABB(Entity.class,
												new AxisAlignedBB((x + sx) - (20 / 2d), (y + sy) - (20 / 2d), (z + sz) - (20 / 2d),
														(x + sx) + (20 / 2d), (y + sy) + (20 / 2d), (z + sz) + (20 / 2d)),
												null)
										.stream().sorted(new Object() {
											Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
												return Comparator
														.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
											}
										}.compareDistOf((x + sx), (y + sy), (z + sz))).collect(Collectors.toList());
								for (Entity entityiterator : _entfound) {
									if (!(entityiterator == entity)) {
										if (entityiterator instanceof LivingEntity)
											((LivingEntity) entityiterator).addPotionEffect(new EffectInstance(Effects.WITHER, (int) 90, (int) 2));
										if (world instanceof ServerWorld) {
											((ServerWorld) world).spawnParticle(ParticleTypes.ASH, (entity.getPosX()), (entity.getPosY()),
													(entity.getPosZ()), (int) 8, 3, 3, 3, 1);
										}
									}
								}
							}
							found = (true);
							sz = (sz + 1);
						}
						sy = (sy + 1);
					}
					sx = (sx + 1);
				}
			}
			if (MathHelper.nextInt(new Random(), 1, 1000) == 220) {
				sx = 0;
				found = (false);
				for (int index5 = 0; index5 < (int) (12); index5++) {
					sy = 0;
					for (int index6 = 0; index6 < (int) (3); index6++) {
						sz = 0;
						for (int index7 = 0; index7 < (int) (12); index7++) {
							{
								List<Entity> _entfound = world
										.getEntitiesWithinAABB(Entity.class,
												new AxisAlignedBB((x + sx) - (20 / 2d), (y + sy) - (20 / 2d), (z + sz) - (20 / 2d),
														(x + sx) + (20 / 2d), (y + sy) + (20 / 2d), (z + sz) + (20 / 2d)),
												null)
										.stream().sorted(new Object() {
											Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
												return Comparator
														.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
											}
										}.compareDistOf((x + sx), (y + sy), (z + sz))).collect(Collectors.toList());
								for (Entity entityiterator : _entfound) {
									if (!(entityiterator == entity)) {
										if (entityiterator instanceof LivingEntity)
											((LivingEntity) entityiterator).addPotionEffect(new EffectInstance(Effects.SLOWNESS, (int) 90, (int) 1));
										if (world instanceof ServerWorld) {
											((ServerWorld) world).spawnParticle(ParticleTypes.SMOKE, (entity.getPosX()), (entity.getPosY()),
													(entity.getPosZ()), (int) 8, 3, 3, 3, 1);
										}
									}
								}
							}
							found = (true);
							sz = (sz + 1);
						}
						sy = (sy + 1);
					}
					sx = (sx + 1);
				}
			}
			if (MathHelper.nextInt(new Random(), 1, 9000) == 444) {
				if (entity instanceof LivingEntity)
					((LivingEntity) entity).setHealth((float) (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHealth() : -1) + 20));
			}
			if (MathHelper.nextInt(new Random(), 1, 18000) == 555) {
				if (entity instanceof LivingEntity)
					((LivingEntity) entity).setHealth((float) (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHealth() : -1) + 400));
				if (entity instanceof LivingEntity)
					((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.STRENGTH, (int) 200, (int) 2));
			}
			if (MathHelper.nextInt(new Random(), 1, 250) == 90
					&& ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHealth() : -1) <= 400) {
				if (entity instanceof LivingEntity)
					((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.STRENGTH, (int) 200, (int) 2));
			} else if (MathHelper.nextInt(new Random(), 1, 250) == 91) {
				if (entity instanceof LivingEntity)
					((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.STRENGTH, (int) 80, (int) 1));
			}
			if (MathHelper.nextInt(new Random(), 1, 1500) == 1500) {
				sx = 0;
				found = (false);
				for (int index8 = 0; index8 < (int) (12); index8++) {
					sy = 0;
					for (int index9 = 0; index9 < (int) (3); index9++) {
						sz = 0;
						for (int index10 = 0; index10 < (int) (12); index10++) {
							{
								List<Entity> _entfound = world
										.getEntitiesWithinAABB(Entity.class,
												new AxisAlignedBB((x + sx) - (20 / 2d), (y + sy) - (20 / 2d), (z + sz) - (20 / 2d),
														(x + sx) + (20 / 2d), (y + sy) + (20 / 2d), (z + sz) + (20 / 2d)),
												null)
										.stream().sorted(new Object() {
											Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
												return Comparator
														.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
											}
										}.compareDistOf((x + sx), (y + sy), (z + sz))).collect(Collectors.toList());
								for (Entity entityiterator : _entfound) {
									if (!(entityiterator == entity)) {
										if (entityiterator instanceof LivingEntity)
											((LivingEntity) entityiterator).addPotionEffect(new EffectInstance(Effects.WITHER, (int) 90, (int) 2));
										if (world instanceof ServerWorld) {
											((ServerWorld) world).spawnParticle(ParticleTypes.ASH, (entity.getPosX()), (entity.getPosY()),
													(entity.getPosZ()), (int) 8, 3, 3, 3, 1);
										}
									}
								}
							}
							found = (true);
							sz = (sz + 1);
						}
						sy = (sy + 1);
					}
					sx = (sx + 1);
				}
			}
			if (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHealth() : -1) <= 150) {
				sx = 0;
				found = (false);
				for (int index11 = 0; index11 < (int) (12); index11++) {
					sy = 0;
					for (int index12 = 0; index12 < (int) (3); index12++) {
						sz = 0;
						for (int index13 = 0; index13 < (int) (12); index13++) {
							{
								List<Entity> _entfound = world
										.getEntitiesWithinAABB(Entity.class,
												new AxisAlignedBB((x + sx) - (20 / 2d), (y + sy) - (20 / 2d), (z + sz) - (20 / 2d),
														(x + sx) + (20 / 2d), (y + sy) + (20 / 2d), (z + sz) + (20 / 2d)),
												null)
										.stream().sorted(new Object() {
											Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
												return Comparator
														.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
											}
										}.compareDistOf((x + sx), (y + sy), (z + sz))).collect(Collectors.toList());
								for (Entity entityiterator : _entfound) {
									if (!(entityiterator == entity)) {
										if (entityiterator instanceof LivingEntity)
											((LivingEntity) entityiterator).addPotionEffect(new EffectInstance(Effects.SLOWNESS, (int) 200, (int) 1));
										if (world instanceof ServerWorld) {
											((ServerWorld) world).spawnParticle(ParticleTypes.ASH, (entity.getPosX()), (entity.getPosY()),
													(entity.getPosZ()), (int) 30, 3, 3, 3, 1);
										}
									}
								}
							}
							found = (true);
							sz = (sz + 1);
						}
						sy = (sy + 1);
					}
					sx = (sx + 1);
				}
			}
			if (entity.getPersistentData().getDouble("SpawnBoss") == 200 && entity.getPersistentData().getDouble("SpawnBoss") == 500) {
				sx = 0;
				found = (false);
				for (int index14 = 0; index14 < (int) (12); index14++) {
					sy = 0;
					for (int index15 = 0; index15 < (int) (3); index15++) {
						sz = 0;
						for (int index16 = 0; index16 < (int) (12); index16++) {
							{
								List<Entity> _entfound = world
										.getEntitiesWithinAABB(Entity.class,
												new AxisAlignedBB((x + sx) - (20 / 2d), (y + sy) - (20 / 2d), (z + sz) - (20 / 2d),
														(x + sx) + (20 / 2d), (y + sy) + (20 / 2d), (z + sz) + (20 / 2d)),
												null)
										.stream().sorted(new Object() {
											Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
												return Comparator
														.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
											}
										}.compareDistOf((x + sx), (y + sy), (z + sz))).collect(Collectors.toList());
								for (Entity entityiterator : _entfound) {
									if (!(entityiterator == entity)) {
										entityiterator.setMotion(0.5, 0.9, 0);
										if (world instanceof ServerWorld) {
											((ServerWorld) world).spawnParticle(ParticleTypes.ASH, (entity.getPosX()), (entity.getPosY()),
													(entity.getPosZ()), (int) 8, 3, 3, 3, 1);
										}
									}
								}
							}
							found = (true);
							sz = (sz + 1);
						}
						sy = (sy + 1);
					}
					sx = (sx + 1);
				}
				if (entity instanceof LivingEntity)
					((LivingEntity) entity).setHealth((float) (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHealth() : -1) + 10));
			}
			if (MathHelper.nextInt(new Random(), 1, 2500) == 2500) {
				sx = 0;
				found = (false);
				for (int index17 = 0; index17 < (int) (12); index17++) {
					sy = 0;
					for (int index18 = 0; index18 < (int) (3); index18++) {
						sz = 0;
						for (int index19 = 0; index19 < (int) (12); index19++) {
							{
								List<Entity> _entfound = world
										.getEntitiesWithinAABB(Entity.class,
												new AxisAlignedBB((x + sx) - (20 / 2d), (y + sy) - (20 / 2d), (z + sz) - (20 / 2d),
														(x + sx) + (20 / 2d), (y + sy) + (20 / 2d), (z + sz) + (20 / 2d)),
												null)
										.stream().sorted(new Object() {
											Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
												return Comparator
														.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
											}
										}.compareDistOf((x + sx), (y + sy), (z + sz))).collect(Collectors.toList());
								for (Entity entityiterator : _entfound) {
									if (!(entityiterator == entity)) {
										if (entityiterator instanceof LivingEntity)
											((LivingEntity) entityiterator).addPotionEffect(new EffectInstance(Effects.HUNGER, (int) 600, (int) 2));
										if (entityiterator instanceof LivingEntity)
											((LivingEntity) entityiterator).addPotionEffect(new EffectInstance(Effects.WEAKNESS, (int) 300, (int) 2));
										if (entityiterator instanceof LivingEntity)
											((LivingEntity) entityiterator).addPotionEffect(new EffectInstance(Effects.POISON, (int) 40, (int) 1));
										if (world instanceof ServerWorld) {
											((ServerWorld) world).spawnParticle(ParticleTypes.ASH, (entity.getPosX()), (entity.getPosY()),
													(entity.getPosZ()), (int) 30, 3, 3, 3, 1);
										}
									}
								}
							}
							found = (true);
							sz = (sz + 1);
						}
						sy = (sy + 1);
					}
					sx = (sx + 1);
				}
				if (MathHelper.nextInt(new Random(), 1, 5000) == 5000) {
					if (entity instanceof LivingEntity)
						((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.REGENERATION, (int) 60, (int) 1));
					if (entity instanceof LivingEntity)
						((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.STRENGTH, (int) 60, (int) 2));
				}
			}
			if (entity.getPersistentData().getDouble("Spawn") >= 260) {
				entity.getPersistentData().putDouble("Spawn", 1);
			}
			if (entity.getPersistentData().getDouble("SpawnBoss") >= 1600) {
				entity.getPersistentData().putDouble("SpawnBoss", 1);
			}
		}
	}
}
