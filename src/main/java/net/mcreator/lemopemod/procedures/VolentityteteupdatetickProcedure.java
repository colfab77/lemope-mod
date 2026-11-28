package net.mcreator.lemopemod.procedures;

import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class VolentityteteupdatetickProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Volentityteteupdatetick!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		if (entity.getPersistentData().getDouble("VerticalMovement") == 1) {
			entity.setMotion((entity.getMotion().getX()), 0.3, (entity.getMotion().getZ()));
		} else if (entity.getPersistentData().getDouble("VerticalMovement") == -1) {
			entity.setMotion((entity.getMotion().getX()), (-0.3), (entity.getMotion().getZ()));
		}
		if (entity.getPersistentData().getBoolean("mob_accroupi") == true) {
			entity.setSneaking((true));
		}
	}
}
