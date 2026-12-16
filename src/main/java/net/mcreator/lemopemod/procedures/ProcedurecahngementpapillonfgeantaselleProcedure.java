package net.mcreator.lemopemod.procedures;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.entity.PapillongeantvioletselleEntity;
import net.mcreator.lemopemod.entity.PapillongeantvioletEntity;
import net.mcreator.lemopemod.entity.PapillongeantvertselleEntity;
import net.mcreator.lemopemod.entity.PapillongeantvertEntity;
import net.mcreator.lemopemod.entity.PapillongeantnoirselleEntity;
import net.mcreator.lemopemod.entity.PapillongeantnoirEntity;
import net.mcreator.lemopemod.entity.PapillongeantbleuselleEntity;
import net.mcreator.lemopemod.entity.PapillongeantbleuEntity;
import net.mcreator.lemopemod.block.IrisvioletteBlock;
import net.mcreator.lemopemod.block.IrisverteBlock;
import net.mcreator.lemopemod.block.IrisrougeBlock;
import net.mcreator.lemopemod.block.IrisroseBlock;
import net.mcreator.lemopemod.block.IrisorangeBlock;
import net.mcreator.lemopemod.block.IrisjauneBlock;
import net.mcreator.lemopemod.block.IrisbleuBlock;
import net.mcreator.lemopemod.block.IrisblancheBlock;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Function;
import java.util.Random;
import java.util.Map;
import java.util.Comparator;

public class ProcedurecahngementpapillonfgeantaselleProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Procedurecahngementpapillonfgeantaselle!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure Procedurecahngementpapillonfgeantaselle!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure Procedurecahngementpapillonfgeantaselle!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure Procedurecahngementpapillonfgeantaselle!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Procedurecahngementpapillonfgeantaselle!");
			return;
		}
		if (dependencies.get("sourceentity") == null) {
			if (!dependencies.containsKey("sourceentity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency sourceentity for procedure Procedurecahngementpapillonfgeantaselle!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		Entity entity = (Entity) dependencies.get("entity");
		Entity sourceentity = (Entity) dependencies.get("sourceentity");
		if (!((entity instanceof TameableEntity) ? ((TameableEntity) entity).isTamed() : false)) {
			if (((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY)
					.getItem() == IrisroseBlock.block.asItem()
					|| ((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY)
							.getItem() == IrisbleuBlock.block.asItem()
					|| ((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY)
							.getItem() == IrisjauneBlock.block.asItem()
					|| ((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY)
							.getItem() == IrisrougeBlock.block.asItem()
					|| ((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY)
							.getItem() == IrisvioletteBlock.block.asItem()
					|| ((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY)
							.getItem() == IrisblancheBlock.block.asItem()
					|| ((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY)
							.getItem() == IrisorangeBlock.block.asItem()
					|| ((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY)
							.getItem() == IrisverteBlock.block.asItem()) {
				if (sourceentity instanceof PlayerEntity) {
					ItemStack _stktoremove = ((sourceentity instanceof LivingEntity)
							? ((LivingEntity) sourceentity).getHeldItemMainhand()
							: ItemStack.EMPTY);
					((PlayerEntity) sourceentity).inventory.func_234564_a_(p -> _stktoremove.getItem() == p.getItem(), (int) 1,
							((PlayerEntity) sourceentity).container.func_234641_j_());
				}
				if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 10) == 1) {
					if ((entity instanceof TameableEntity) && (sourceentity instanceof PlayerEntity)) {
						((TameableEntity) entity).setTamed(true);
						((TameableEntity) entity).setTamedBy((PlayerEntity) sourceentity);
					}
					world.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0, 1, 0);
					if (world instanceof ServerWorld) {
						((ServerWorld) world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, (int) 10, 5, 5, 5, 1);
					}
				}
			}
		}
		if (((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY).getItem() == Items.SADDLE
				&& ((entity instanceof TameableEntity) ? ((TameableEntity) entity).isTamed() : false)) {
			if (entity instanceof PapillongeantbleuEntity.CustomEntity) {
				if (!entity.world.isRemote())
					entity.remove();
				if (world instanceof ServerWorld) {
					Entity entityToSpawn = new PapillongeantbleuselleEntity.CustomEntity(PapillongeantbleuselleEntity.entity, (World) world);
					entityToSpawn.setLocationAndAngles(x, y, z, (float) (entity.rotationYaw), (float) (entity.rotationPitch));
					entityToSpawn.setRenderYawOffset((float) (entity.rotationYaw));
					entityToSpawn.setRotationYawHead((float) (entity.rotationYaw));
					if (entityToSpawn instanceof MobEntity)
						((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(entityToSpawn.getPosition()),
								SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
					if (entityToSpawn instanceof net.mcreator.lemopemod.papillon.PapillonColore && entity instanceof net.mcreator.lemopemod.papillon.PapillonColore)
						((net.mcreator.lemopemod.papillon.PapillonColore) entityToSpawn)
								.setCouleur(((net.mcreator.lemopemod.papillon.PapillonColore) entity).getCouleur());
					world.addEntity(entityToSpawn);
				}
				if ((((Entity) world
						.getEntitiesWithinAABB(PapillongeantbleuselleEntity.CustomEntity.class,
								new AxisAlignedBB(x - (4 / 2d), y - (4 / 2d), z - (4 / 2d), x + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
						.stream().sorted(new Object() {
							Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
								return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
							}
						}.compareDistOf(x, y, z)).findFirst().orElse(null)) instanceof TameableEntity) && (sourceentity instanceof PlayerEntity)) {
					((TameableEntity) ((Entity) world
							.getEntitiesWithinAABB(PapillongeantbleuselleEntity.CustomEntity.class,
									new AxisAlignedBB(x - (4 / 2d), y - (4 / 2d), z - (4 / 2d), x + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
							.stream().sorted(new Object() {
								Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
									return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
								}
							}.compareDistOf(x, y, z)).findFirst().orElse(null))).setTamed(true);
					((TameableEntity) ((Entity) world
							.getEntitiesWithinAABB(PapillongeantbleuselleEntity.CustomEntity.class,
									new AxisAlignedBB(x - (4 / 2d), y - (4 / 2d), z - (4 / 2d), x + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
							.stream().sorted(new Object() {
								Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
									return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
								}
							}.compareDistOf(x, y, z)).findFirst().orElse(null))).setTamedBy((PlayerEntity) sourceentity);
				}
				world.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0, 1, 0);
				if (world instanceof ServerWorld) {
					((ServerWorld) world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, (int) 10, 5, 5, 5, 1);
				}
			}
			if (entity instanceof PapillongeantvertEntity.CustomEntity) {
				if (!entity.world.isRemote())
					entity.remove();
				if (world instanceof ServerWorld) {
					Entity entityToSpawn = new PapillongeantvertselleEntity.CustomEntity(PapillongeantvertselleEntity.entity, (World) world);
					entityToSpawn.setLocationAndAngles(x, y, z, (float) (entity.rotationYaw), (float) (entity.rotationPitch));
					entityToSpawn.setRenderYawOffset((float) (entity.rotationYaw));
					entityToSpawn.setRotationYawHead((float) (entity.rotationYaw));
					if (entityToSpawn instanceof MobEntity)
						((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(entityToSpawn.getPosition()),
								SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
					if (entityToSpawn instanceof net.mcreator.lemopemod.papillon.PapillonColore && entity instanceof net.mcreator.lemopemod.papillon.PapillonColore)
						((net.mcreator.lemopemod.papillon.PapillonColore) entityToSpawn)
								.setCouleur(((net.mcreator.lemopemod.papillon.PapillonColore) entity).getCouleur());
					world.addEntity(entityToSpawn);
				}
				if ((((Entity) world
						.getEntitiesWithinAABB(PapillongeantvertselleEntity.CustomEntity.class,
								new AxisAlignedBB(x - (4 / 2d), y - (4 / 2d), z - (4 / 2d), x + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
						.stream().sorted(new Object() {
							Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
								return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
							}
						}.compareDistOf(x, y, z)).findFirst().orElse(null)) instanceof TameableEntity) && (sourceentity instanceof PlayerEntity)) {
					((TameableEntity) ((Entity) world
							.getEntitiesWithinAABB(PapillongeantvertselleEntity.CustomEntity.class,
									new AxisAlignedBB(x - (4 / 2d), y - (4 / 2d), z - (4 / 2d), x + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
							.stream().sorted(new Object() {
								Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
									return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
								}
							}.compareDistOf(x, y, z)).findFirst().orElse(null))).setTamed(true);
					((TameableEntity) ((Entity) world
							.getEntitiesWithinAABB(PapillongeantvertselleEntity.CustomEntity.class,
									new AxisAlignedBB(x - (4 / 2d), y - (4 / 2d), z - (4 / 2d), x + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
							.stream().sorted(new Object() {
								Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
									return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
								}
							}.compareDistOf(x, y, z)).findFirst().orElse(null))).setTamedBy((PlayerEntity) sourceentity);
				}
				world.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0, 1, 0);
				if (world instanceof ServerWorld) {
					((ServerWorld) world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, (int) 10, 5, 5, 5, 1);
				}
			}
			if (entity instanceof PapillongeantnoirEntity.CustomEntity) {
				if (!entity.world.isRemote())
					entity.remove();
				if (world instanceof ServerWorld) {
					Entity entityToSpawn = new PapillongeantnoirselleEntity.CustomEntity(PapillongeantnoirselleEntity.entity, (World) world);
					entityToSpawn.setLocationAndAngles(x, y, z, (float) (entity.rotationYaw), (float) (entity.rotationPitch));
					entityToSpawn.setRenderYawOffset((float) (entity.rotationYaw));
					entityToSpawn.setRotationYawHead((float) (entity.rotationYaw));
					if (entityToSpawn instanceof MobEntity)
						((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(entityToSpawn.getPosition()),
								SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
					if (entityToSpawn instanceof net.mcreator.lemopemod.papillon.PapillonColore && entity instanceof net.mcreator.lemopemod.papillon.PapillonColore)
						((net.mcreator.lemopemod.papillon.PapillonColore) entityToSpawn)
								.setCouleur(((net.mcreator.lemopemod.papillon.PapillonColore) entity).getCouleur());
					world.addEntity(entityToSpawn);
				}
				if ((((Entity) world
						.getEntitiesWithinAABB(PapillongeantnoirselleEntity.CustomEntity.class,
								new AxisAlignedBB(x - (4 / 2d), y - (4 / 2d), z - (4 / 2d), x + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
						.stream().sorted(new Object() {
							Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
								return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
							}
						}.compareDistOf(x, y, z)).findFirst().orElse(null)) instanceof TameableEntity) && (sourceentity instanceof PlayerEntity)) {
					((TameableEntity) ((Entity) world
							.getEntitiesWithinAABB(PapillongeantnoirselleEntity.CustomEntity.class,
									new AxisAlignedBB(x - (4 / 2d), y - (4 / 2d), z - (4 / 2d), x + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
							.stream().sorted(new Object() {
								Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
									return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
								}
							}.compareDistOf(x, y, z)).findFirst().orElse(null))).setTamed(true);
					((TameableEntity) ((Entity) world
							.getEntitiesWithinAABB(PapillongeantnoirselleEntity.CustomEntity.class,
									new AxisAlignedBB(x - (4 / 2d), y - (4 / 2d), z - (4 / 2d), x + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
							.stream().sorted(new Object() {
								Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
									return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
								}
							}.compareDistOf(x, y, z)).findFirst().orElse(null))).setTamedBy((PlayerEntity) sourceentity);
				}
				world.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0, 1, 0);
				if (world instanceof ServerWorld) {
					((ServerWorld) world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, (int) 10, 5, 5, 5, 1);
				}
			}
			if (entity instanceof PapillongeantvioletEntity.CustomEntity) {
				if (!entity.world.isRemote())
					entity.remove();
				if (world instanceof ServerWorld) {
					Entity entityToSpawn = new PapillongeantvioletselleEntity.CustomEntity(PapillongeantvioletselleEntity.entity, (World) world);
					entityToSpawn.setLocationAndAngles(x, y, z, (float) (entity.rotationYaw), (float) (entity.rotationPitch));
					entityToSpawn.setRenderYawOffset((float) (entity.rotationYaw));
					entityToSpawn.setRotationYawHead((float) (entity.rotationYaw));
					if (entityToSpawn instanceof MobEntity)
						((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(entityToSpawn.getPosition()),
								SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
					if (entityToSpawn instanceof net.mcreator.lemopemod.papillon.PapillonColore && entity instanceof net.mcreator.lemopemod.papillon.PapillonColore)
						((net.mcreator.lemopemod.papillon.PapillonColore) entityToSpawn)
								.setCouleur(((net.mcreator.lemopemod.papillon.PapillonColore) entity).getCouleur());
					world.addEntity(entityToSpawn);
				}
				if ((((Entity) world
						.getEntitiesWithinAABB(PapillongeantvioletselleEntity.CustomEntity.class,
								new AxisAlignedBB(x - (4 / 2d), y - (4 / 2d), z - (4 / 2d), x + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
						.stream().sorted(new Object() {
							Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
								return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
							}
						}.compareDistOf(x, y, z)).findFirst().orElse(null)) instanceof TameableEntity) && (sourceentity instanceof PlayerEntity)) {
					((TameableEntity) ((Entity) world
							.getEntitiesWithinAABB(PapillongeantvioletselleEntity.CustomEntity.class,
									new AxisAlignedBB(x - (4 / 2d), y - (4 / 2d), z - (4 / 2d), x + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
							.stream().sorted(new Object() {
								Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
									return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
								}
							}.compareDistOf(x, y, z)).findFirst().orElse(null))).setTamed(true);
					((TameableEntity) ((Entity) world
							.getEntitiesWithinAABB(PapillongeantvioletselleEntity.CustomEntity.class,
									new AxisAlignedBB(x - (4 / 2d), y - (4 / 2d), z - (4 / 2d), x + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
							.stream().sorted(new Object() {
								Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
									return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
								}
							}.compareDistOf(x, y, z)).findFirst().orElse(null))).setTamedBy((PlayerEntity) sourceentity);
				}
				world.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0, 1, 0);
				if (world instanceof ServerWorld) {
					((ServerWorld) world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, (int) 10, 5, 5, 5, 1);
				}
			}
		}
		if (((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY).getItem() == Items.STICK
				&& sourceentity.isSneaking() && ((entity instanceof TameableEntity) ? ((TameableEntity) entity).isTamed() : false)) {
			if (entity instanceof PapillongeantvertEntity.CustomEntity || entity instanceof PapillongeantvertselleEntity.CustomEntity
					|| entity instanceof PapillongeantnoirEntity.CustomEntity || entity instanceof PapillongeantnoirselleEntity.CustomEntity
					|| entity instanceof PapillongeantbleuEntity.CustomEntity || entity instanceof PapillongeantbleuselleEntity.CustomEntity
					|| entity instanceof PapillongeantvioletEntity.CustomEntity || entity instanceof PapillongeantvioletselleEntity.CustomEntity) {
				if (entity.isSneaking()) {
					entity.setSneaking((false));
					entity.getPersistentData().putBoolean("mob_accroupi", (false));
					Lemopemodv2ModVariables.MapVariables.get(world).mob_accroupi = (entity.getPersistentData().getBoolean("mob_accroupi"));
					Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
				} else {
					entity.setSneaking((true));
					entity.getPersistentData().putBoolean("mob_accroupi", (true));
					Lemopemodv2ModVariables.MapVariables.get(world).mob_accroupi = (entity.getPersistentData().getBoolean("mob_accroupi"));
					Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
				}
			}
		}
		if (sourceentity.isSneaking() && (world.getBlockState(new BlockPos(x, y - 0.5, z))).getBlock() == Blocks.AIR) {
			entity.setMotion(0, (-0.3), 0);
		}
	}
}
