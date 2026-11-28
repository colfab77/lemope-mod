package net.mcreator.lemopemod.procedures;

import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.MagesqueletiqueEntity;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class ProcedureminisqueletteagressifsaufentityProcedure {

	public static boolean executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Procedureminisqueletteagressifsaufentity!");
			return false;
		}
		Entity entity = (Entity) dependencies.get("entity");
		if (!(entity instanceof MagesqueletiqueEntity.CustomEntity)) {
			return true;
		}
		return false;
	}
}
