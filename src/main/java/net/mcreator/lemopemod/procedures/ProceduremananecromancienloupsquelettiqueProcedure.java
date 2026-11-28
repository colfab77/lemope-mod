package net.mcreator.lemopemod.procedures;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.LoupssquelettiqueEntity;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Function;
import java.util.Map;
import java.util.Comparator;

public class ProceduremananecromancienloupsquelettiqueProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Proceduremananecromancienloupsquelettique!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure Proceduremananecromancienloupsquelettique!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure Proceduremananecromancienloupsquelettique!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure Proceduremananecromancienloupsquelettique!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Proceduremananecromancienloupsquelettique!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		Entity entity = (Entity) dependencies.get("entity");
		if (world instanceof ServerWorld) {
			Entity entityToSpawn = new LoupssquelettiqueEntity.CustomEntity(LoupssquelettiqueEntity.entity, (World) world);
			entityToSpawn.setLocationAndAngles((x - 1), y, z, world.getRandom().nextFloat() * 360F, 0);
			if (entityToSpawn instanceof MobEntity)
				((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(entityToSpawn.getPosition()),
						SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
			world.addEntity(entityToSpawn);
		}
		if ((((Entity) world
				.getEntitiesWithinAABB(LoupssquelettiqueEntity.CustomEntity.class,
						new AxisAlignedBB((x - 1) - (4 / 2d), y - (4 / 2d), z - (4 / 2d), (x - 1) + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
				.stream().sorted(new Object() {
					Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
						return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
					}
				}.compareDistOf((x - 1), y, z)).findFirst().orElse(null)) instanceof TameableEntity) && (entity instanceof PlayerEntity)) {
			((TameableEntity) ((Entity) world
					.getEntitiesWithinAABB(LoupssquelettiqueEntity.CustomEntity.class,
							new AxisAlignedBB((x - 1) - (4 / 2d), y - (4 / 2d), z - (4 / 2d), (x - 1) + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
					.stream().sorted(new Object() {
						Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
							return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
						}
					}.compareDistOf((x - 1), y, z)).findFirst().orElse(null))).setTamed(true);
			((TameableEntity) ((Entity) world
					.getEntitiesWithinAABB(LoupssquelettiqueEntity.CustomEntity.class,
							new AxisAlignedBB((x - 1) - (4 / 2d), y - (4 / 2d), z - (4 / 2d), (x - 1) + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
					.stream().sorted(new Object() {
						Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
							return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
						}
					}.compareDistOf((x - 1), y, z)).findFirst().orElse(null))).setTamedBy((PlayerEntity) entity);
		}
		Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData().getDouble("mana_necromancien"));
		Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
		entity.getPersistentData().putDouble("mana_necromancien", (entity.getPersistentData().getDouble("mana_necromancien") + -120));
		Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData().getDouble("mana_necromancien"));
		Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
		if (world instanceof World && !world.isRemote()) {
			((World) world).playSound(null, new BlockPos(x, y, z),
					(net.minecraft.util.SoundEvent) ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("lemopemodv2:apparition_invocation")),
					SoundCategory.NEUTRAL, (float) 1, (float) 1);
		} else {
			((World) world).playSound(x, y, z,
					(net.minecraft.util.SoundEvent) ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("lemopemodv2:apparition_invocation")),
					SoundCategory.NEUTRAL, (float) 1, (float) 1, false);
		}
		net.mcreator.lemopemod.LemopeEffets.invocation(world, x, y, z);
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
				if (world instanceof ServerWorld) {
					Entity entityToSpawn = new LoupssquelettiqueEntity.CustomEntity(LoupssquelettiqueEntity.entity, (World) world);
					entityToSpawn.setLocationAndAngles((x + 1), y, z, world.getRandom().nextFloat() * 360F, 0);
					if (entityToSpawn instanceof MobEntity)
						((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(entityToSpawn.getPosition()),
								SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
					world.addEntity(entityToSpawn);
				}
				if ((((Entity) world.getEntitiesWithinAABB(LoupssquelettiqueEntity.CustomEntity.class,
						new AxisAlignedBB((x + 1) - (4 / 2d), y - (4 / 2d), z - (4 / 2d), (x + 1) + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
						.stream().sorted(new Object() {
							Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
								return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
							}
						}.compareDistOf((x + 1), y, z)).findFirst().orElse(null)) instanceof TameableEntity) && (entity instanceof PlayerEntity)) {
					((TameableEntity) ((Entity) world.getEntitiesWithinAABB(LoupssquelettiqueEntity.CustomEntity.class,
							new AxisAlignedBB((x + 1) - (4 / 2d), y - (4 / 2d), z - (4 / 2d), (x + 1) + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
							.stream().sorted(new Object() {
								Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
									return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
								}
							}.compareDistOf((x + 1), y, z)).findFirst().orElse(null))).setTamed(true);
					((TameableEntity) ((Entity) world.getEntitiesWithinAABB(LoupssquelettiqueEntity.CustomEntity.class,
							new AxisAlignedBB((x + 1) - (4 / 2d), y - (4 / 2d), z - (4 / 2d), (x + 1) + (4 / 2d), y + (4 / 2d), z + (4 / 2d)), null)
							.stream().sorted(new Object() {
								Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
									return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
								}
							}.compareDistOf((x + 1), y, z)).findFirst().orElse(null))).setTamedBy((PlayerEntity) entity);
				}
				if (world instanceof World && !world.isRemote()) {
					((World) world).playSound(null, new BlockPos(x, y, z),
							(net.minecraft.util.SoundEvent) ForgeRegistries.SOUND_EVENTS
									.getValue(new ResourceLocation("lemopemodv2:apparition_invocation")),
							SoundCategory.NEUTRAL, (float) 1, (float) 1);
				} else {
					((World) world).playSound(x, y, z,
							(net.minecraft.util.SoundEvent) ForgeRegistries.SOUND_EVENTS
									.getValue(new ResourceLocation("lemopemodv2:apparition_invocation")),
							SoundCategory.NEUTRAL, (float) 1, (float) 1, false);
				}
				net.mcreator.lemopemod.LemopeEffets.invocation(world, x, y, z);
				MinecraftForge.EVENT_BUS.unregister(this);
			}
		}.start(world, (int) 30);
	}
}
