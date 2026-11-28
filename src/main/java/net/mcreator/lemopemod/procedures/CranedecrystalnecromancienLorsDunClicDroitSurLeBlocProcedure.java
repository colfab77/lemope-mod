package net.mcreator.lemopemod.procedures;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.entity.GeantsqueletteEntity;
import net.mcreator.lemopemod.block.CranedecrystalnecromancienBlock;
import net.mcreator.lemopemod.block.BlackstonebricksBlock;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class CranedecrystalnecromancienLorsDunClicDroitSurLeBlocProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure CranedecrystalnecromancienLorsDunClicDroitSurLeBloc!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure CranedecrystalnecromancienLorsDunClicDroitSurLeBloc!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure CranedecrystalnecromancienLorsDunClicDroitSurLeBloc!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure CranedecrystalnecromancienLorsDunClicDroitSurLeBloc!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		if ((world.getBlockState(new BlockPos(x + 1, y - 3, z))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x + 0, y - 3, z + 1))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x, y - 3, z))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x - 1, y - 3, z))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x, y, z))).getBlock() == CranedecrystalnecromancienBlock.block
				&& (world.getBlockState(new BlockPos(x, y - 1, z))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x, y - 2, z))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x + 1, y - 3, z + 1))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x - 1, y - 3, z + 1))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x + 0, y - 3, z - 1))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x + 1, y - 3, z - 1))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x - 1, y - 3, z - 1))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x - 2, y - 2, z - 2))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x + 2, y - 2, z + 2))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x - 2, y - 2, z + 2))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x + 2, y - 2, z - 2))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x + 2, y - 2, z - 0))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x - 2, y - 2, z - 0))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x - 0, y - 2, z + 2))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x - 0, y - 2, z - 2))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x - 2, y - 3, z + 2))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x + 2, y - 3, z - 2))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x - 2, y - 3, z - 2))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x + 2, y - 3, z + 2))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x - 0, y - 3, z + 2))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x - 0, y - 3, z - 2))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x + 2, y - 3, z - 0))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x - 2, y - 3, z - 0))).getBlock() == BlackstonebricksBlock.block
				&& (world.getBlockState(new BlockPos(x - 0, y - 1, z + 2))).getBlock() == CranedecrystalnecromancienBlock.block
				&& (world.getBlockState(new BlockPos(x - 0, y - 1, z - 2))).getBlock() == CranedecrystalnecromancienBlock.block
				&& (world.getBlockState(new BlockPos(x + 2, y - 1, z - 0))).getBlock() == CranedecrystalnecromancienBlock.block
				&& (world.getBlockState(new BlockPos(x - 2, y - 1, z - 0))).getBlock() == CranedecrystalnecromancienBlock.block
				&& (world.getBlockState(new BlockPos(x - 2, y - 1, z + 2))).getBlock() == CranedecrystalnecromancienBlock.block
				&& (world.getBlockState(new BlockPos(x + 2, y - 1, z - 2))).getBlock() == CranedecrystalnecromancienBlock.block
				&& (world.getBlockState(new BlockPos(x - 2, y - 1, z - 2))).getBlock() == CranedecrystalnecromancienBlock.block
				&& (world.getBlockState(new BlockPos(x + 2, y - 1, z + 2))).getBlock() == CranedecrystalnecromancienBlock.block) {
			world.setBlockState(new BlockPos(x, y, z), Blocks.AIR.getDefaultState(), 3);
			world.setBlockState(new BlockPos(x - 0, y - 1, z + 2), Blocks.AIR.getDefaultState(), 3);
			world.setBlockState(new BlockPos(x - 0, y - 1, z - 2), Blocks.AIR.getDefaultState(), 3);
			world.setBlockState(new BlockPos(x + 2, y - 1, z - 0), Blocks.AIR.getDefaultState(), 3);
			world.setBlockState(new BlockPos(x - 2, y - 1, z - 0), Blocks.AIR.getDefaultState(), 3);
			world.setBlockState(new BlockPos(x - 2, y - 1, z + 2), Blocks.AIR.getDefaultState(), 3);
			world.setBlockState(new BlockPos(x + 2, y - 1, z - 2), Blocks.AIR.getDefaultState(), 3);
			world.setBlockState(new BlockPos(x - 2, y - 1, z - 2), Blocks.AIR.getDefaultState(), 3);
			world.setBlockState(new BlockPos(x + 2, y - 1, z + 2), Blocks.AIR.getDefaultState(), 3);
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
						Entity entityToSpawn = new GeantsqueletteEntity.CustomEntity(GeantsqueletteEntity.entity, (World) world);
						entityToSpawn.setLocationAndAngles(x, y, z, world.getRandom().nextFloat() * 360F, 0);
						if (entityToSpawn instanceof MobEntity)
							((MobEntity) entityToSpawn).onInitialSpawn((ServerWorld) world,
									world.getDifficultyForLocation(entityToSpawn.getPosition()), SpawnReason.MOB_SUMMONED, (ILivingEntityData) null,
									(CompoundNBT) null);
						world.addEntity(entityToSpawn);
					}
					MinecraftForge.EVENT_BUS.unregister(this);
				}
			}.start(world, (int) 100);
		}
	}
}
