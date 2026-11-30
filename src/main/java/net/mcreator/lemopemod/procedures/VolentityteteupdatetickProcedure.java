package net.mcreator.lemopemod.procedures;

import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class VolentityteteupdatetickProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Volentityteteupdatetick!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		if (entity.getPersistentData().getDouble("VerticalMovement") == 1) {
			entity.setMotion((entity.getMotion().getX()), 0.3, (entity.getMotion().getZ()));
		} else if (entity.getPersistentData().getDouble("VerticalMovement") == -1) {
			entity.setMotion((entity.getMotion().getX()), (-0.3), (entity.getMotion().getZ()));
		}
		// papillon monté : sans touche, il flotte ; en avançant, il monte ou descend selon où le cavaliers regarde
		if (entity.getPersistentData().getDouble("VerticalMovement") == 0 && net.mcreator.lemopemod.papillon.PapillonGestion.estGeant(entity)
				&& !entity.getPassengers().isEmpty() && entity.getPassengers().get(0) instanceof net.minecraft.entity.player.PlayerEntity) {
			net.minecraft.entity.player.PlayerEntity cavalier = (net.minecraft.entity.player.PlayerEntity) entity.getPassengers().get(0);
			net.minecraft.util.math.vector.Vector3d m = entity.getMotion();
			if (cavalier.moveForward > 0.1F && Math.abs(cavalier.rotationPitch) > 12)
				entity.setMotion(m.x, -Math.sin(Math.toRadians(cavalier.rotationPitch)) * 0.35, m.z);
			else
				entity.setMotion(m.x, m.y * 0.5, m.z);
		}
		if (entity.getPersistentData().getBoolean("mob_accroupi") == true) {
			entity.setSneaking((true));
		}
	}
}
