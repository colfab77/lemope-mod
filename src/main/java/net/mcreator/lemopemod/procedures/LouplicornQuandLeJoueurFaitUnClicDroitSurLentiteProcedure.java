package net.mcreator.lemopemod.procedures;

import net.minecraft.world.IWorld;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.LouplicornEntity;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class LouplicornQuandLeJoueurFaitUnClicDroitSurLentiteProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure LouplicornQuandLeJoueurFaitUnClicDroitSurLentite!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure LouplicornQuandLeJoueurFaitUnClicDroitSurLentite!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		if (entity instanceof LouplicornEntity.CustomEntity) {
			if (entity.isSneaking()) {
				entity.setSneaking((false));
				entity.getPersistentData().putBoolean("mob_accroupi", (false));
				Lemopemodv2ModVariables.MapVariables.get(world).mob_accroupi = (entity.getPersistentData().getBoolean("mob_accroupi"));
				Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
			} else {
				entity.setSneaking((true));
				entity.getPersistentData().putBoolean("mob_accroupi", (true));
				Lemopemodv2ModVariables.MapVariables.get(world).mob_accroupi = (entity.getPersistentData().getBoolean("mob_accroupi"));
				Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
			}
		}
	}
}
