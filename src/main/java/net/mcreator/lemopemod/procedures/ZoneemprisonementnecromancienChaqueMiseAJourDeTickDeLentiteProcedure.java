package net.mcreator.lemopemod.procedures;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.IWorld;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.SortmaledictionnecromancienEntity;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class ZoneemprisonementnecromancienChaqueMiseAJourDeTickDeLentiteProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency world for procedure ZoneemprisonementnecromancienChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency entity for procedure ZoneemprisonementnecromancienChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		if (entity instanceof SortmaledictionnecromancienEntity.CustomEntity) {
			((SortmaledictionnecromancienEntity.CustomEntity) entity).animationprocedure = "tick";
		}
		net.mcreator.lemopemod.outils.Differe.plusTard(world, (int) (100), () -> {
			if (!entity.world.isRemote())
				entity.remove();
			});
	}
}
