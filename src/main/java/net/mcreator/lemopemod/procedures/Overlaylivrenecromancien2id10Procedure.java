package net.mcreator.lemopemod.procedures;

import net.minecraft.entity.Entity;
import net.minecraft.world.IWorld;

import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class Overlaylivrenecromancien2id10Procedure {

	public static boolean executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Overlaylivrenecromancien2id10!");
			return false;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		return Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 10;
	}
}
