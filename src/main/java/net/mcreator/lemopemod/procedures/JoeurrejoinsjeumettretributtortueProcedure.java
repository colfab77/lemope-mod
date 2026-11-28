package net.mcreator.lemopemod.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import net.minecraft.world.IWorld;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;
import java.util.HashMap;

public class JoeurrejoinsjeumettretributtortueProcedure {
	@Mod.EventBusSubscriber
	private static class GlobalTrigger {
		@SubscribeEvent
		public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
			Entity entity = event.getPlayer();
			Map<String, Object> dependencies = new HashMap<>();
			dependencies.put("x", entity.getPosX());
			dependencies.put("y", entity.getPosY());
			dependencies.put("z", entity.getPosZ());
			dependencies.put("world", entity.world);
			dependencies.put("entity", entity);
			dependencies.put("event", event);
			executeProcedure(dependencies);
		}
	}

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Joeurrejoinsjeumettretributtortue!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Joeurrejoinsjeumettretributtortue!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		Lemopemodv2ModVariables.pv(entity).afiliation_tortue = (entity.getPersistentData().getBoolean("afiliation_tortue"));
		Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
		Lemopemodv2ModVariables.pv(entity).procahin_palier_prestige_tortue = (entity.getPersistentData()
				.getDouble("procahin_palier_prestige_tortue"));
		Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
		Lemopemodv2ModVariables.pv(entity).nv_tortue = (entity.getPersistentData().getDouble("nv_tortue"));
		Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
		Lemopemodv2ModVariables.pv(entity).palier_prestige_tortue = (entity.getPersistentData().getBoolean("palier_prestige_tortue"));
		Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
		Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
		Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
		Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
		Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
		Lemopemodv2ModVariables.MapVariables.get(world).mob_accroupi = (entity.getPersistentData().getBoolean("mob_accroupi"));
		Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
	}
}
