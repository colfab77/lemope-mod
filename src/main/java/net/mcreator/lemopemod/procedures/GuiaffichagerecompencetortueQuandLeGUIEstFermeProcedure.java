package net.mcreator.lemopemod.procedures;

import net.minecraft.entity.Entity;
import net.minecraft.world.IWorld;

import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class GuiaffichagerecompencetortueQuandLeGUIEstFermeProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure GuiaffichagerecompencetortueQuandLeGUIEstFerme!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		Lemopemodv2ModVariables.pv(entity).timer_table_tortue_recompence = 0;
		Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
	}
}
