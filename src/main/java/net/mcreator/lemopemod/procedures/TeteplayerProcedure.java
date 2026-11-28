package net.mcreator.lemopemod.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.World;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;
import java.util.HashMap;

public class TeteplayerProcedure {
	@Mod.EventBusSubscriber
	private static class GlobalTrigger {
		@SubscribeEvent
		public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
			if (event.phase == TickEvent.Phase.END) {
				Entity entity = event.player;
				World world = entity.world;
				double i = entity.getPosX();
				double j = entity.getPosY();
				double k = entity.getPosZ();
				Map<String, Object> dependencies = new HashMap<>();
				dependencies.put("x", i);
				dependencies.put("y", j);
				dependencies.put("z", k);
				dependencies.put("world", world);
				dependencies.put("entity", entity);
				dependencies.put("event", event);
				executeProcedure(dependencies);
			}
		}
	}

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Teteplayer!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		double speed = 0;
		double Yaw = 0;
		if (entity.isPassenger()) {
			speed = 0;
			Yaw = (entity.rotationYaw);
			Lemopemodv2ModVariables.MoveX = (speed * Math.cos((Yaw + 90) * (Math.PI / 180)));
			Lemopemodv2ModVariables.MoveZ = (speed * Math.sin((Yaw + 90) * (Math.PI / 180)));
			if (entity.rotationPitch < -67.5 && entity.rotationPitch > -90) {
				Lemopemodv2ModVariables.MoveY = 1;
			} else if (entity.rotationPitch < -45 && entity.rotationPitch > -67.5) {
				Lemopemodv2ModVariables.MoveY = 0.6;
			} else if (entity.rotationPitch < -22.5 && entity.rotationPitch > -45) {
				Lemopemodv2ModVariables.MoveY = 0.25;
			} else if (entity.rotationPitch > -22.5 && entity.rotationPitch < 22.5) {
				Lemopemodv2ModVariables.MoveY = 0;
			} else if (entity.rotationPitch > 22.5 && entity.rotationPitch < 45) {
				Lemopemodv2ModVariables.MoveY = (-0.1);
			} else if (entity.rotationPitch > 45 && entity.rotationPitch < 67.5) {
				Lemopemodv2ModVariables.MoveY = (-0.25);
			} else if (entity.rotationPitch > 67.5 && entity.rotationPitch < 90) {
				Lemopemodv2ModVariables.MoveY = (-0.5);
			}
		}
	}
}
