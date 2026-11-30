package net.mcreator.lemopemod.procedures;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.state.Property;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.particle.ParticulepicenlieParticle;
import net.mcreator.lemopemod.item.GrainepicenlieItem;
import net.mcreator.lemopemod.block.Piceliphase2Block;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class Piceliphase1MiseAJourDuTickProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Piceliphase1MiseAJourDuTick!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure Piceliphase1MiseAJourDuTick!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure Piceliphase1MiseAJourDuTick!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure Piceliphase1MiseAJourDuTick!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		if (!net.mcreator.lemopemod.outils.Cultures.pousse(world, new BlockPos(x, y, z)))
			return;
		{
			BlockPos _bp = new BlockPos(x, y, z);
			BlockState _bs = Piceliphase2Block.block.getDefaultState();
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
		for (int index0 = 0; index0 < (int) (5); index0++) {
			if (world instanceof ServerWorld) {
				((ServerWorld) world).spawnParticle(ParticulepicenlieParticle.particle, x, y, z, (int) 30, 3, 3, 3, 3);
			}
		}
		if (world instanceof World && !world.isRemote()) {
			ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(GrainepicenlieItem.block));
			entityToSpawn.setPickupDelay((int) 10);
			world.addEntity(entityToSpawn);
		}
	}
}
