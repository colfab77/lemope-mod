package net.mcreator.lemopemod.procedures;

import net.minecraft.world.IWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.block.BlocportailarcanummortemBlock;
import net.mcreator.lemopemod.block.BlockortieBlock;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class BlocportailarcanummortemQuandLeBlocVoisinChangeProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure BlocportailarcanummortemQuandLeBlocVoisinChange!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure BlocportailarcanummortemQuandLeBlocVoisinChange!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure BlocportailarcanummortemQuandLeBlocVoisinChange!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure BlocportailarcanummortemQuandLeBlocVoisinChange!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		if (!((world.getBlockState(new BlockPos(x, y + 1, z))).getBlock() == BlocportailarcanummortemBlock.block
				&& (world.getBlockState(new BlockPos(x + 1, y, z))).getBlock() == BlockortieBlock.block
				&& (world.getBlockState(new BlockPos(x, y - 1, z))).getBlock() == BlockortieBlock.block
				&& (world.getBlockState(new BlockPos(x - 1, y, z))).getBlock() == BlockortieBlock.block
				|| (world.getBlockState(new BlockPos(x, y - 1, z))).getBlock() == BlocportailarcanummortemBlock.block
						&& (world.getBlockState(new BlockPos(x + 1, y, z))).getBlock() == BlockortieBlock.block
						&& (world.getBlockState(new BlockPos(x, y + 1, z))).getBlock() == BlockortieBlock.block
						&& (world.getBlockState(new BlockPos(x - 1, y, z))).getBlock() == BlockortieBlock.block
				|| (world.getBlockState(new BlockPos(x, y + 1, z))).getBlock() == BlocportailarcanummortemBlock.block
						&& (world.getBlockState(new BlockPos(x, y, z + 1))).getBlock() == BlockortieBlock.block
						&& (world.getBlockState(new BlockPos(x, y - 1, z))).getBlock() == BlockortieBlock.block
						&& (world.getBlockState(new BlockPos(x, y, z - 1))).getBlock() == BlockortieBlock.block
				|| (world.getBlockState(new BlockPos(x, y - 1, z))).getBlock() == BlocportailarcanummortemBlock.block
						&& (world.getBlockState(new BlockPos(x, y, z + 1))).getBlock() == BlockortieBlock.block
						&& (world.getBlockState(new BlockPos(x, y + 1, z))).getBlock() == BlockortieBlock.block
						&& (world.getBlockState(new BlockPos(x, y, z - 1))).getBlock() == BlockortieBlock.block)) {
			world.setBlockState(new BlockPos(x, y, z), Blocks.AIR.getDefaultState(), 3);
		}
	}
}
