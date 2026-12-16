package net.mcreator.lemopemod.procedures;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.world.GameType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.Entity;
import net.minecraft.client.network.play.NetworkPlayerInfo;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.item.SaladepicenlieItem;
import net.mcreator.lemopemod.item.ArmureroidessqueletteItem;
import net.mcreator.lemopemod.entity.ApzRoyalEntity;
import net.mcreator.lemopemod.entity.ApzEntity;
import net.mcreator.lemopemod.block.OeufapzBlock;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Random;
import java.util.Map;

public class ApzQuandLeJoueurFaitUnClicDroitSurLentiteProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure ApzQuandLeJoueurFaitUnClicDroitSurLentite!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure ApzQuandLeJoueurFaitUnClicDroitSurLentite!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure ApzQuandLeJoueurFaitUnClicDroitSurLentite!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure ApzQuandLeJoueurFaitUnClicDroitSurLentite!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure ApzQuandLeJoueurFaitUnClicDroitSurLentite!");
			return;
		}
		if (dependencies.get("sourceentity") == null) {
			if (!dependencies.containsKey("sourceentity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency sourceentity for procedure ApzQuandLeJoueurFaitUnClicDroitSurLentite!");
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
					.getItem() == SaladepicenlieItem.block) {
				if (sourceentity instanceof PlayerEntity) {
					ItemStack _stktoremove = ((sourceentity instanceof LivingEntity)
							? ((LivingEntity) sourceentity).getHeldItemMainhand()
							: ItemStack.EMPTY);
					((PlayerEntity) sourceentity).inventory.func_234564_a_(p -> _stktoremove.getItem() == p.getItem(), (int) 1,
							((PlayerEntity) sourceentity).container.func_234641_j_());
				}
				if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 3) == 1) {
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
		if (((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY).getItem() == Items.STICK
				&& sourceentity.isSneaking() && ((entity instanceof TameableEntity) ? ((TameableEntity) entity).isTamed() : false)) {
			if (entity instanceof ApzEntity.CustomEntity) {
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
		if (entity.isSneaking() && (world.getBlockState(new BlockPos(x, y - 0.5, z))).getBlock() == Blocks.AIR) {
			entity.setMotion(0, (-0.3), 0);
		}
		if ((entity instanceof TameableEntity) ? ((TameableEntity) entity).isTamed() : false) {
			if (((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY)
					.getItem() == SaladepicenlieItem.block) {
				if (sourceentity instanceof PlayerEntity) {
					ItemStack _stktoremove = ((sourceentity instanceof LivingEntity)
							? ((LivingEntity) sourceentity).getHeldItemMainhand()
							: ItemStack.EMPTY);
					((PlayerEntity) sourceentity).inventory.func_234564_a_(p -> _stktoremove.getItem() == p.getItem(), (int) 1,
							((PlayerEntity) sourceentity).container.func_234641_j_());
				}
				if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 5) == 1) {
					if (world instanceof World && !world.isRemote()) {
						ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(OeufapzBlock.block));
						entityToSpawn.setPickupDelay((int) 10);
						world.addEntity(entityToSpawn);
					}
				}
			}
		}
		if (((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY)
				.getItem() == ArmureroidessqueletteItem.helmet) {
			if (!(new Object() {
				public boolean checkGamemode(Entity _ent) {
					if (_ent instanceof ServerPlayerEntity) {
						return ((ServerPlayerEntity) _ent).interactionManager.getGameType() == GameType.CREATIVE;
					} else if (_ent instanceof PlayerEntity && _ent.world.isRemote()) {
						NetworkPlayerInfo _npi = Minecraft.getInstance().getConnection()
								.getPlayerInfo(((AbstractClientPlayerEntity) _ent).getGameProfile().getId());
						return _npi != null && _npi.getGameType() == GameType.CREATIVE;
					}
					return false;
				}
			}.checkGamemode(sourceentity))) {
				if (sourceentity instanceof PlayerEntity) {
					ItemStack _stktoremove = ((sourceentity instanceof LivingEntity)
							? ((LivingEntity) sourceentity).getHeldItemMainhand()
							: ItemStack.EMPTY);
					((PlayerEntity) sourceentity).inventory.func_234564_a_(p -> _stktoremove.getItem() == p.getItem(), (int) 1,
							((PlayerEntity) sourceentity).container.func_234641_j_());
				}
			}
			world.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0, 1, 0);
			if (world instanceof ServerWorld) {
				((ServerWorld) world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, (int) 10, 5, 5, 5, 1);
			}
			if (!entity.world.isRemote())
				entity.remove();
			if (world instanceof ServerWorld) {
				Entity entityToSpawn = new ApzRoyalEntity.CustomEntity(ApzRoyalEntity.entity, (World) world);
				entityToSpawn.setLocationAndAngles(x, y, z, (float) (entity.rotationPitch), (float) (entity.rotationYaw));
				entityToSpawn.setRenderYawOffset((float) (entity.rotationPitch));
				entityToSpawn.setRotationYawHead((float) (entity.rotationPitch));
				if (entityToSpawn instanceof MobEntity)
					((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(entityToSpawn.getPosition()),
							SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
				world.addEntity(entityToSpawn);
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
					if ((entity instanceof TameableEntity) && (sourceentity instanceof PlayerEntity)) {
						((TameableEntity) entity).setTamed(true);
						((TameableEntity) entity).setTamedBy((PlayerEntity) sourceentity);
					}
					MinecraftForge.EVENT_BUS.unregister(this);
				}
			}.start(world, (int) 5);
		}
	}
}
