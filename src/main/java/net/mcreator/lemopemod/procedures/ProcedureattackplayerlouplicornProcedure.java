package net.mcreator.lemopemod.procedures;

import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class ProcedureattackplayerlouplicornProcedure {

	public static boolean executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Procedureattackplayerlouplicorn!");
			return false;
		}
		Entity entity = (Entity) dependencies.get("entity");
		return (entity instanceof TameableEntity) ? ((TameableEntity) entity).isTamed() : false;
	}
}
