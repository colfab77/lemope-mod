package net.mcreator.lemopemod.procedures;

import net.minecraft.world.IWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.state.Property;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.block.PicdeglaceBlock;
import net.mcreator.lemopemod.block.Picdeglace2Block;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Random;
import java.util.Map;

public class PicdeglaceMiseAJourDuTickProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure PicdeglaceMiseAJourDuTick!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure PicdeglaceMiseAJourDuTick!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure PicdeglaceMiseAJourDuTick!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure PicdeglaceMiseAJourDuTick!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		if (Blocks.ICE == (world.getBlockState(new BlockPos(x, y - 1, z))).getBlock()
				|| Blocks.ICE == (world.getBlockState(new BlockPos(x, y - 2, z))).getBlock()
				|| Blocks.ICE == (world.getBlockState(new BlockPos(x, y - 3, z))).getBlock()
				|| Blocks.PACKED_ICE == (world.getBlockState(new BlockPos(x, y - 1, z))).getBlock()
				|| Blocks.PACKED_ICE == (world.getBlockState(new BlockPos(x, y - 2, z))).getBlock()
				|| Blocks.PACKED_ICE == (world.getBlockState(new BlockPos(x, y - 3, z))).getBlock()
				|| Blocks.FROSTED_ICE == (world.getBlockState(new BlockPos(x, y - 1, z))).getBlock()
				|| Blocks.FROSTED_ICE == (world.getBlockState(new BlockPos(x, y - 2, z))).getBlock()
				|| Blocks.FROSTED_ICE == (world.getBlockState(new BlockPos(x, y - 3, z))).getBlock()) {
			if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 600) == 1 && Blocks.AIR == (world.getBlockState(new BlockPos(x, y + 1, z))).getBlock()
					&& !(Picdeglace2Block.block == (world.getBlockState(new BlockPos(x, y - 3, z))).getBlock())) {
				{
					BlockPos _bp = new BlockPos(x, y + 1, z);
					BlockState _bs = PicdeglaceBlock.block.getDefaultState();
					BlockState _bso = world.getBlockState(_bp);
					for (Map.Entry<Property<?>, Comparable<?>> entry : _bso.getValues().entrySet()) {
						Property _property = _bs.getBlock().getStateContainer().getProperty(entry.getKey().getName());
						if (_property != null && _bs.get(_property) != null)
							try {
								_bs = _bs.with(_property, (Comparable) entry.getValue());
							} catch (Exception e) {
							}
					}
					world.setBlockState(_bp, _bs, 3);
				}
				{
					BlockPos _bp = new BlockPos(x, y, z);
					BlockState _bs = Picdeglace2Block.block.getDefaultState();
					BlockState _bso = world.getBlockState(_bp);
					for (Map.Entry<Property<?>, Comparable<?>> entry : _bso.getValues().entrySet()) {
						Property _property = _bs.getBlock().getStateContainer().getProperty(entry.getKey().getName());
						if (_property != null && _bs.get(_property) != null)
							try {
								_bs = _bs.with(_property, (Comparable) entry.getValue());
							} catch (Exception e) {
							}
					}
					world.setBlockState(_bp, _bs, 3);
				}
			}
		}
	}
}
