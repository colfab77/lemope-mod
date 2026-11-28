package net.mcreator.lemopemod.procedures;

import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.PinguinEntity;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class PinguinChaqueMiseAJourDeTickDeLentiteProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure PinguinChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		if (entity.isSwimming()) {
			if (entity instanceof PinguinEntity.CustomEntity) {
				((PinguinEntity.CustomEntity) entity).animationprocedure = "swim";
			}
		}
	}
}
