package net.mcreator.lemopemod.procedures;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.SqueletterampantEntity;
import net.mcreator.lemopemod.entity.ReinedessquelettesEntity;
import net.mcreator.lemopemod.entity.MinisquelettesortilegeultraagressifEntity;
import net.mcreator.lemopemod.entity.MinisqueletteagressifEntity;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Random;
import java.util.Map;

public class ConditrionattaquereinedessquelettesProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Conditrionattaquereinedessquelettes!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure Conditrionattaquereinedessquelettes!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure Conditrionattaquereinedessquelettes!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure Conditrionattaquereinedessquelettes!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Conditrionattaquereinedessquelettes!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		Entity entity = (Entity) dependencies.get("entity");
		if (MathHelper.nextInt(new Random(), 1, 25) == 1) {
			if (world instanceof ServerWorld) {
				Entity entityToSpawn = new SqueletterampantEntity.CustomEntity(SqueletterampantEntity.entity, (World) world);
				entityToSpawn.setLocationAndAngles(x, y, z, world.getRandom().nextFloat() * 360F, 0);
				if (entityToSpawn instanceof MobEntity)
					((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(entityToSpawn.getPosition()),
							SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
				world.addEntity(entityToSpawn);
			}
			if (entity instanceof ReinedessquelettesEntity.CustomEntity) {
				((ReinedessquelettesEntity.CustomEntity) entity).animationprocedure = "invocation";
			}
			new Object() {
				private int ticks = 0;
				private float waitTicks;
				private IWorld world;

				public void start(IWorld world, int waitTicks) {
					this.waitTicks = waitTicks;
					MinecraftForge.EVENT_BUS.register(this);
					this.world = world;
				}

				@SubscribeEvent
				public void tick(TickEvent.ServerTickEvent event) {
					if (event.phase == TickEvent.Phase.END) {
						this.ticks += 1;
						if (this.ticks >= this.waitTicks)
							run();
					}
				}

				private void run() {
					if (entity instanceof ReinedessquelettesEntity.CustomEntity) {
						((ReinedessquelettesEntity.CustomEntity) entity).animationprocedure = "idle";
					}
					MinecraftForge.EVENT_BUS.unregister(this);
				}
			}.start(world, (int) 80);
		}
		if (MathHelper.nextInt(new Random(), 4, 19) == 4) {
			if (world instanceof ServerWorld) {
				Entity entityToSpawn = new MinisqueletteagressifEntity.CustomEntity(MinisqueletteagressifEntity.entity, (World) world);
				entityToSpawn.setLocationAndAngles(x, y, z, world.getRandom().nextFloat() * 360F, 0);
				if (entityToSpawn instanceof MobEntity)
					((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(entityToSpawn.getPosition()),
							SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
				world.addEntity(entityToSpawn);
			}
			if (entity instanceof ReinedessquelettesEntity.CustomEntity) {
				((ReinedessquelettesEntity.CustomEntity) entity).animationprocedure = "invocation";
			}
			new Object() {
				private int ticks = 0;
				private float waitTicks;
				private IWorld world;

				public void start(IWorld world, int waitTicks) {
					this.waitTicks = waitTicks;
					MinecraftForge.EVENT_BUS.register(this);
					this.world = world;
				}

				@SubscribeEvent
				public void tick(TickEvent.ServerTickEvent event) {
					if (event.phase == TickEvent.Phase.END) {
						this.ticks += 1;
						if (this.ticks >= this.waitTicks)
							run();
					}
				}

				private void run() {
					if (entity instanceof ReinedessquelettesEntity.CustomEntity) {
						((ReinedessquelettesEntity.CustomEntity) entity).animationprocedure = "idle";
					}
					MinecraftForge.EVENT_BUS.unregister(this);
				}
			}.start(world, (int) 80);
		}
		if (MathHelper.nextInt(new Random(), 5, 20) == 5) {
			if (world instanceof ServerWorld) {
				Entity entityToSpawn = new MinisquelettesortilegeultraagressifEntity.CustomEntity(MinisquelettesortilegeultraagressifEntity.entity,
						(World) world);
				entityToSpawn.setLocationAndAngles(x, y, z, world.getRandom().nextFloat() * 360F, 0);
				if (entityToSpawn instanceof MobEntity)
					((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(entityToSpawn.getPosition()),
							SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
				world.addEntity(entityToSpawn);
			}
			if (entity instanceof ReinedessquelettesEntity.CustomEntity) {
				((ReinedessquelettesEntity.CustomEntity) entity).animationprocedure = "invocation";
			}
			new Object() {
				private int ticks = 0;
				private float waitTicks;
				private IWorld world;

				public void start(IWorld world, int waitTicks) {
					this.waitTicks = waitTicks;
					MinecraftForge.EVENT_BUS.register(this);
					this.world = world;
				}

				@SubscribeEvent
				public void tick(TickEvent.ServerTickEvent event) {
					if (event.phase == TickEvent.Phase.END) {
						this.ticks += 1;
						if (this.ticks >= this.waitTicks)
							run();
					}
				}

				private void run() {
					if (entity instanceof ReinedessquelettesEntity.CustomEntity) {
						((ReinedessquelettesEntity.CustomEntity) entity).animationprocedure = "idle";
					}
					MinecraftForge.EVENT_BUS.unregister(this);
				}
			}.start(world, (int) 80);
		}
		if (MathHelper.nextInt(new Random(), 6, 20) == 6) {
			if (world instanceof ServerWorld) {
				Entity entityToSpawn = new MinisquelettesortilegeultraagressifEntity.CustomEntity(MinisquelettesortilegeultraagressifEntity.entity,
						(World) world);
				entityToSpawn.setLocationAndAngles(x, y, z, world.getRandom().nextFloat() * 360F, 0);
				if (entityToSpawn instanceof MobEntity)
					((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(entityToSpawn.getPosition()),
							SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
				world.addEntity(entityToSpawn);
			}
			if (entity instanceof ReinedessquelettesEntity.CustomEntity) {
				((ReinedessquelettesEntity.CustomEntity) entity).animationprocedure = "sprint";
			}
			new Object() {
				private int ticks = 0;
				private float waitTicks;
				private IWorld world;

				public void start(IWorld world, int waitTicks) {
					this.waitTicks = waitTicks;
					MinecraftForge.EVENT_BUS.register(this);
					this.world = world;
				}

				@SubscribeEvent
				public void tick(TickEvent.ServerTickEvent event) {
					if (event.phase == TickEvent.Phase.END) {
						this.ticks += 1;
						if (this.ticks >= this.waitTicks)
							run();
					}
				}

				private void run() {
					if (entity instanceof ReinedessquelettesEntity.CustomEntity) {
						((ReinedessquelettesEntity.CustomEntity) entity).animationprocedure = "walk";
					}
					MinecraftForge.EVENT_BUS.unregister(this);
				}
			}.start(world, (int) 80);
		}
	}
}
