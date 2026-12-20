package net.mcreator.lemopemod.procedures;

import net.minecraft.world.IWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.state.Property;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.block.Fleureetoilephase1Block;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class Fleureetoilephase2MiseAJourDuTickProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Fleureetoilephase2MiseAJourDuTick!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure Fleureetoilephase2MiseAJourDuTick!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure Fleureetoilephase2MiseAJourDuTick!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure Fleureetoilephase2MiseAJourDuTick!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		if (world.getWorldInfo().getDayTime() % 24000L <= 12000 || world.getDimensionType().getMoonPhase(world.func_241851_ab()) == 0
				|| world.getDimensionType().getMoonPhase(world.func_241851_ab()) == 2
				|| world.getDimensionType().getMoonPhase(world.func_241851_ab()) == 6
				|| world.getDimensionType().getMoonPhase(world.func_241851_ab()) == 7
				|| world.getDimensionType().getMoonPhase(world.func_241851_ab()) == 4
				|| world.getDimensionType().getMoonPhase(world.func_241851_ab()) == 8) {
			{
				BlockPos _bp = new BlockPos(x, y, z);
				BlockState _bs = Fleureetoilephase1Block.block.getDefaultState();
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
