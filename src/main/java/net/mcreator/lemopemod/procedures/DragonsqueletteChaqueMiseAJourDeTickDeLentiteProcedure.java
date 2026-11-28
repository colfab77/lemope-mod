package net.mcreator.lemopemod.procedures;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Map;
import java.util.List;
import java.util.Comparator;

public class DragonsqueletteChaqueMiseAJourDeTickDeLentiteProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure DragonsqueletteChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure DragonsqueletteChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure DragonsqueletteChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure DragonsqueletteChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure DragonsqueletteChaqueMiseAJourDeTickDeLentite!");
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
			entity.getPersistentData().putDouble("IA1", (entity.getPersistentData().getDouble("IA1") + 1));
			entity.getPersistentData().putDouble("IA2", (entity.getPersistentData().getDouble("IA2") + 1));
		}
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
									.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB((x + sx) - (20 / 2d), (y + sy) - (20 / 2d),
											(z + sz) - (20 / 2d), (x + sx) + (20 / 2d), (y + sy) + (20 / 2d), (z + sz) + (20 / 2d)), null)
									.stream().sorted(new Object() {
										Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
											return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
										}
									}.compareDistOf((x + sx), (y + sy), (z + sz))).collect(Collectors.toList());
							for (Entity entityiterator : _entfound) {
								if (!(entityiterator == entity)) {
									if (entityiterator instanceof LivingEntity)
										((LivingEntity) entityiterator).addPotionEffect(new EffectInstance(Effects.WITHER, (int) 90, (int) 1));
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
									.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB((x + sx) - (20 / 2d), (y + sy) - (20 / 2d),
											(z + sz) - (20 / 2d), (x + sx) + (20 / 2d), (y + sy) + (20 / 2d), (z + sz) + (20 / 2d)), null)
									.stream().sorted(new Object() {
										Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
											return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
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
		if (entity.getPersistentData().getDouble("IA2") == 300) {
			if (entity instanceof LivingEntity)
				((LivingEntity) entity).setHealth((float) (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHealth() : -1) + 5));
		}
		if (entity.getPersistentData().getDouble("IA2") == 120
				&& ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHealth() : -1) <= 400) {
			if (entity instanceof LivingEntity)
				((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.STRENGTH, (int) 200, (int) 2));
		} else if (entity.getPersistentData().getDouble("IA2") == 120) {
			if (entity instanceof LivingEntity)
				((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.STRENGTH, (int) 80, (int) 2));
		}
		if (entity.getPersistentData().getDouble("IA1") == 190) {
			sx = 0;
			found = (false);
			for (int index6 = 0; index6 < (int) (12); index6++) {
				sy = 0;
				for (int index7 = 0; index7 < (int) (3); index7++) {
					sz = 0;
					for (int index8 = 0; index8 < (int) (12); index8++) {
						{
							List<Entity> _entfound = world
									.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB((x + sx) - (20 / 2d), (y + sy) - (20 / 2d),
											(z + sz) - (20 / 2d), (x + sx) + (20 / 2d), (y + sy) + (20 / 2d), (z + sz) + (20 / 2d)), null)
									.stream().sorted(new Object() {
										Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
											return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
										}
									}.compareDistOf((x + sx), (y + sy), (z + sz))).collect(Collectors.toList());
							for (Entity entityiterator : _entfound) {
								if (!(entityiterator == entity)) {
									if (entityiterator instanceof LivingEntity)
										((LivingEntity) entityiterator).addPotionEffect(new EffectInstance(Effects.WITHER, (int) 90, (int) 1));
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
			for (int index9 = 0; index9 < (int) (12); index9++) {
				sy = 0;
				for (int index10 = 0; index10 < (int) (3); index10++) {
					sz = 0;
					for (int index11 = 0; index11 < (int) (12); index11++) {
						{
							List<Entity> _entfound = world
									.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB((x + sx) - (20 / 2d), (y + sy) - (20 / 2d),
											(z + sz) - (20 / 2d), (x + sx) + (20 / 2d), (y + sy) + (20 / 2d), (z + sz) + (20 / 2d)), null)
									.stream().sorted(new Object() {
										Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
											return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
										}
									}.compareDistOf((x + sx), (y + sy), (z + sz))).collect(Collectors.toList());
							for (Entity entityiterator : _entfound) {
								if (!(entityiterator == entity)) {
									if (entityiterator instanceof LivingEntity)
										((LivingEntity) entityiterator).addPotionEffect(new EffectInstance(Effects.WITHER, (int) 200, (int) 2));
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
		if (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHealth() : -1) >= 80
				&& ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHealth() : -1) <= 100) {
			entity.getPersistentData().putDouble("AISpe", (entity.getPersistentData().getDouble("AISpe") - 1));
			if (entity.getPersistentData().getDouble("AISpe") == 120) {
				sx = 0;
				found = (false);
				for (int index12 = 0; index12 < (int) (12); index12++) {
					sy = 0;
					for (int index13 = 0; index13 < (int) (3); index13++) {
						sz = 0;
						for (int index14 = 0; index14 < (int) (12); index14++) {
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
										entityiterator.setMotion(0, 0.9, 0);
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
				entity.getPersistentData().putDouble("AISpe", 121);
			}
		}
		if (entity.getPersistentData().getDouble("IA1") == 190) {
			sx = 0;
			found = (false);
			for (int index15 = 0; index15 < (int) (12); index15++) {
				sy = 0;
				for (int index16 = 0; index16 < (int) (3); index16++) {
					sz = 0;
					for (int index17 = 0; index17 < (int) (12); index17++) {
						{
							List<Entity> _entfound = world
									.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB((x + sx) - (20 / 2d), (y + sy) - (20 / 2d),
											(z + sz) - (20 / 2d), (x + sx) + (20 / 2d), (y + sy) + (20 / 2d), (z + sz) + (20 / 2d)), null)
									.stream().sorted(new Object() {
										Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
											return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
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
				((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.REGENERATION, (int) 60, (int) 2));
			if (entity instanceof LivingEntity)
				((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.STRENGTH, (int) 60, (int) 2));
			entity.getPersistentData().putDouble("IA2", 0);
		}
	}
}
