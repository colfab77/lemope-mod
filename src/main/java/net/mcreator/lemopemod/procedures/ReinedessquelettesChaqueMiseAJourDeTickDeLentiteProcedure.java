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
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.SqueletteavecepeealphaEntity;
import net.mcreator.lemopemod.entity.MinisqueletteagressifEntity;
import net.mcreator.lemopemod.entity.ChevaliersquelettiqueEntity;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Random;
import java.util.Map;
import java.util.List;
import java.util.Comparator;
import java.util.Collections;

public class ReinedessquelettesChaqueMiseAJourDeTickDeLentiteProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure ReinedessquelettesChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure ReinedessquelettesChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure ReinedessquelettesChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure ReinedessquelettesChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure ReinedessquelettesChaqueMiseAJourDeTickDeLentite!");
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
		double PosZ = 0;
		double PosX = 0;
		double PosY = 0;
		if (!(((entity instanceof MobEntity) ? ((MobEntity) entity).getAttackTarget() : null) == null)) {
			entity.getPersistentData().putDouble("IA1", (entity.getPersistentData().getDouble("IA1") + 1));
			entity.getPersistentData().putDouble("IA2", (entity.getPersistentData().getDouble("IA2") + 1));
			entity.getPersistentData().putDouble("Spawn", (entity.getPersistentData().getDouble("Spawn") + 1));
			if (entity.getPersistentData().getDouble("IA1") == 40) {
				sx = 0;
				found = (false);
				for (int index0 = 0; index0 < (int) (12); index0++) {
					sy = 0;
					for (int index1 = 0; index1 < (int) (3); index1++) {
						sz = 0;
						for (int index2 = 0; index2 < (int) (12); index2++) {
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
			if (entity.getPersistentData().getDouble("IA1") == 80) {
				sx = 0;
				found = (false);
				for (int index3 = 0; index3 < (int) (12); index3++) {
					sy = 0;
					for (int index4 = 0; index4 < (int) (3); index4++) {
						sz = 0;
						for (int index5 = 0; index5 < (int) (12); index5++) {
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
				for (int index6 = 0; index6 < (int) (3); index6++) {
					if (world instanceof ServerWorld) {
						Entity entityToSpawn = new MinisqueletteagressifEntity.CustomEntity(MinisqueletteagressifEntity.entity, (World) world);
						entityToSpawn.setLocationAndAngles((x + sx), y, (z + sz), world.getRandom().nextFloat() * 360F, 0);
						if (entityToSpawn instanceof MobEntity)
							((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world,
									world.getDifficultyForLocation(entityToSpawn.getPosition()), SpawnReason.MOB_SUMMONED, (ILivingEntityData) null,
									(CompoundNBT) null);
						world.addEntity(entityToSpawn);
					}
				}
			}
			if (entity.getPersistentData().getDouble("IA2") == 200) {
				if (entity instanceof LivingEntity)
					((LivingEntity) entity).setHealth((float) (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHealth() : -1) + 5));
			}
			if (entity.getPersistentData().getDouble("IA2") == 1000) {
				if (entity instanceof LivingEntity)
					((LivingEntity) entity).setHealth((float) (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHealth() : -1) + 5));
				if (entity instanceof LivingEntity)
					((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.STRENGTH, (int) 90, (int) 2));
			}
			if (entity.getPersistentData().getDouble("IA2") == 120
					&& ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHealth() : -1) <= 400) {
				if (entity instanceof LivingEntity)
					((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.STRENGTH, (int) 200, (int) 2));
			} else if (entity.getPersistentData().getDouble("IA2") == 120) {
				if (entity instanceof LivingEntity)
					((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.STRENGTH, (int) 80, (int) 1));
			}
			if (entity.getPersistentData().getDouble("IA1") == 190) {
				sx = 0;
				found = (false);
				for (int index7 = 0; index7 < (int) (12); index7++) {
					sy = 3;
					for (int index8 = 0; index8 < (int) (1); index8++) {
						sz = 12;
						for (int index9 = 0; index9 < (int) (4); index9++) {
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
											((LivingEntity) entityiterator).addPotionEffect(new EffectInstance(Effects.WITHER, (int) 90, (int) 1));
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
				for (int index10 = 0; index10 < (int) (4); index10++) {
					if (world instanceof ServerWorld) {
						Entity entityToSpawn = new SqueletteavecepeealphaEntity.CustomEntity(SqueletteavecepeealphaEntity.entity, (World) world);
						entityToSpawn.setLocationAndAngles((x + sx), y, (z + sz), world.getRandom().nextFloat() * 360F, 0);
						if (entityToSpawn instanceof MobEntity)
							((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world,
									world.getDifficultyForLocation(entityToSpawn.getPosition()), SpawnReason.MOB_SUMMONED, (ILivingEntityData) null,
									(CompoundNBT) null);
						world.addEntity(entityToSpawn);
					}
				}
			}
			if (entity.getPersistentData().getDouble("IA2") == 90 || entity.getPersistentData().getDouble("IA2") == 290) {
				sx = 0;
				found = (false);
				for (int index11 = 0; index11 < (int) (6); index11++) {
					sy = 0;
					for (int index12 = 0; index12 < (int) (1); index12++) {
						sz = 0;
						for (int index13 = 0; index13 < (int) (4); index13++) {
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
			if (entity.getPersistentData().getDouble("Spawn") == 90 && entity.getPersistentData().getDouble("Spawn") == 150
					&& entity.getPersistentData().getDouble("Spawn") == 220) {
				for (int index14 = 0; index14 < (int) (4); index14++) {
					if (world instanceof ServerWorld) {
						Entity entityToSpawn = new ChevaliersquelettiqueEntity.CustomEntity(ChevaliersquelettiqueEntity.entity, (World) world);
						entityToSpawn.setLocationAndAngles(x, y, z, world.getRandom().nextFloat() * 360F, 0);
						if (entityToSpawn instanceof MobEntity)
							((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world,
									world.getDifficultyForLocation(entityToSpawn.getPosition()), SpawnReason.MOB_SUMMONED, (ILivingEntityData) null,
									(CompoundNBT) null);
						world.addEntity(entityToSpawn);
					}
				}
			}
			if (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHealth() : -1) >= 80
					&& ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHealth() : -1) <= 100) {
				if (MathHelper.nextInt(new Random(), 1, 300) == 1) {
					if (true) {
						sx = 0;
						found = (false);
						for (int index15 = 0; index15 < (int) (6); index15++) {
							sy = 0;
							for (int index16 = 0; index16 < (int) (1); index16++) {
								sz = 0;
								for (int index17 = 0; index17 < (int) (4); index17++) {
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
												entityiterator.setMotion(0.2, 0.4, 0.2);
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
						if (entity instanceof LivingEntity)
							((LivingEntity) entity)
									.setHealth((float) (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHealth() : -1) + 2));
					}
				}
			}
			if (entity.getPersistentData().getDouble("IA1") == 190) {
				sx = 0;
				found = (false);
				for (int index18 = 0; index18 < (int) (12); index18++) {
					sy = 0;
					for (int index19 = 0; index19 < (int) (3); index19++) {
						sz = 0;
						for (int index20 = 0; index20 < (int) (12); index20++) {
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
											((LivingEntity) entityiterator).addPotionEffect(new EffectInstance(Effects.POISON, (int) 90, (int) 1));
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
			if (entity.getPersistentData().getDouble("IA1") == 200) {
				entity.getPersistentData().putDouble("IA1", 1);
			}
			if (entity.getPersistentData().getDouble("IA2") >= 900) {
				if (entity instanceof LivingEntity)
					((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.REGENERATION, (int) 60, (int) 5));
				if (entity instanceof LivingEntity)
					((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.STRENGTH, (int) 60, (int) 2));
				entity.getPersistentData().putDouble("IA2", 0);
			}
			if (MathHelper.nextInt(new Random(), 1, 500) == 5) {
				{
					Entity _ent = entity;
					_ent.setPositionAndUpdate((((entity instanceof MobEntity) ? ((MobEntity) entity).getAttackTarget() : null).getPosX()),
							(((entity instanceof MobEntity) ? ((MobEntity) entity).getAttackTarget() : null).getPosY()),
							(((entity instanceof MobEntity) ? ((MobEntity) entity).getAttackTarget() : null).getPosZ()));
					if (_ent instanceof ServerPlayerEntity) {
						((ServerPlayerEntity) _ent).connection.setPlayerLocation(
								(((entity instanceof MobEntity) ? ((MobEntity) entity).getAttackTarget() : null).getPosX()),
								(((entity instanceof MobEntity) ? ((MobEntity) entity).getAttackTarget() : null).getPosY()),
								(((entity instanceof MobEntity) ? ((MobEntity) entity).getAttackTarget() : null).getPosZ()), _ent.rotationYaw,
								_ent.rotationPitch, Collections.emptySet());
					}
				}
			}
		}
	}
}
