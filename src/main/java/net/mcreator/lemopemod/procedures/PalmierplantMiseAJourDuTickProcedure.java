package net.mcreator.lemopemod.procedures;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.feature.template.Template;
import net.minecraft.world.gen.feature.template.PlacementSettings;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Rotation;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Mirror;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Random;
import java.util.Map;

public class PalmierplantMiseAJourDuTickProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure PalmierplantMiseAJourDuTick!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure PalmierplantMiseAJourDuTick!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure PalmierplantMiseAJourDuTick!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure PalmierplantMiseAJourDuTick!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		if ((Blocks.CAVE_AIR == (world.getBlockState(new BlockPos(x, y + 4, z))).getBlock()
				|| Blocks.VOID_AIR == (world.getBlockState(new BlockPos(x, y + 4, z))).getBlock()
				|| Blocks.AIR == (world.getBlockState(new BlockPos(x, y + 4, z))).getBlock())
				&& (Blocks.CAVE_AIR == (world.getBlockState(new BlockPos(x, y + 2, z))).getBlock()
						|| Blocks.VOID_AIR == (world.getBlockState(new BlockPos(x, y + 2, z))).getBlock()
						|| Blocks.AIR == (world.getBlockState(new BlockPos(x, y + 2, z))).getBlock())
				&& (Blocks.CAVE_AIR == (world.getBlockState(new BlockPos(x, y + 3, z))).getBlock()
						|| Blocks.VOID_AIR == (world.getBlockState(new BlockPos(x, y + 3, z))).getBlock()
						|| Blocks.AIR == (world.getBlockState(new BlockPos(x, y + 3, z))).getBlock())
				&& (Blocks.CAVE_AIR == (world.getBlockState(new BlockPos(x, y + 1, z))).getBlock()
						|| Blocks.VOID_AIR == (world.getBlockState(new BlockPos(x, y + 1, z))).getBlock()
						|| Blocks.AIR == (world.getBlockState(new BlockPos(x, y + 1, z))).getBlock())) {
			if (1 == MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 4)) {
				if (world instanceof ServerWorld) {
					Template template = ((ServerWorld) world).getStructureTemplateManager()
							.getTemplateDefaulted(new ResourceLocation("lemopemodv2", "palmier1"));
					if (template != null) {
						template.func_237144_a_((ServerWorld) world, new BlockPos(x - 3, y, z - 3),
								new PlacementSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE).setChunk(null).setIgnoreEntities(false),
								((World) world).rand);
					}
				}
			} else if (2 == MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 4)) {
				if (world instanceof ServerWorld) {
					Template template = ((ServerWorld) world).getStructureTemplateManager()
							.getTemplateDefaulted(new ResourceLocation("lemopemodv2", "palmier2"));
					if (template != null) {
						template.func_237144_a_((ServerWorld) world, new BlockPos(x - 2, y, z - 2),
								new PlacementSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE).setChunk(null).setIgnoreEntities(false),
								((World) world).rand);
					}
				}
			} else if (3 == MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 4)) {
				if (world instanceof ServerWorld) {
					Template template = ((ServerWorld) world).getStructureTemplateManager()
							.getTemplateDefaulted(new ResourceLocation("lemopemodv2", "palmier3"));
					if (template != null) {
						template.func_237144_a_((ServerWorld) world, new BlockPos(x - 3, y, z - 2),
								new PlacementSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE).setChunk(null).setIgnoreEntities(false),
								((World) world).rand);
					}
				}
			} else {
				if (world instanceof ServerWorld) {
					Template template = ((ServerWorld) world).getStructureTemplateManager()
							.getTemplateDefaulted(new ResourceLocation("lemopemodv2", "palmier4"));
					if (template != null) {
						template.func_237144_a_((ServerWorld) world, new BlockPos(x - 2, y, z - 1),
								new PlacementSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE).setChunk(null).setIgnoreEntities(false),
								((World) world).rand);
					}
				}
			}
		}
	}
}
