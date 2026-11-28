package net.mcreator.lemopemod.procedures;

import net.minecraft.entity.Entity;
import net.minecraft.world.IWorld;

import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class PrecedurebarrenecromancienpleineProcedure {

	public static boolean executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Precedurebarrenecromancienpleine!");
			return false;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		return Lemopemodv2ModVariables.pv(entity).mana_necromancien >= 790;
	}
}
