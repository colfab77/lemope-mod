package net.mcreator.lemopemod.procedures;

import net.minecraft.world.IWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class ProceduretickapprivoisersneakProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Proceduretickapprivoisersneak!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure Proceduretickapprivoisersneak!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure Proceduretickapprivoisersneak!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure Proceduretickapprivoisersneak!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Proceduretickapprivoisersneak!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		Entity entity = (Entity) dependencies.get("entity");
		if (entity.getPersistentData().getBoolean("mob_accroupi") == true) {
			entity.setSneaking((true));
		}
		if (entity.isSneaking() && (world.getBlockState(new BlockPos(x, y - 0.5, z))).getBlock() == Blocks.AIR) {
			entity.setMotion(0, (-0.3), 0);
		}
		if (!((entity instanceof TameableEntity) ? ((TameableEntity) entity).isTamed() : false)) {
			if (world.getWorldInfo().getDayTime() % 24000L > 13000 && world.getWorldInfo().getDayTime() % 24000L < 23000) { // nuit du jour en cours (avant : toujours vrai apres le 1er jour)
				entity.setMotion(0, (-1), 0);
				entity.setSneaking((true));
				if (entity instanceof LivingEntity)
					((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.SLOWNESS, (int) 60, (int) 30, (false), (false)));
			} else {
				entity.setSneaking((false));
			}
		}
	}
}
