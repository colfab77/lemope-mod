package net.mcreator.lemopemod.procedures;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Random;
import java.util.Map;

public class LivresortdrenagedevienecromanciendistanceLorsqueLeProjectileToucheUneEntiteVivanteProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency entity for procedure LivresortdrenagedevienecromanciendistanceLorsqueLeProjectileToucheUneEntiteVivante!");
			return;
		}
		if (dependencies.get("sourceentity") == null) {
			if (!dependencies.containsKey("sourceentity"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency sourceentity for procedure LivresortdrenagedevienecromanciendistanceLorsqueLeProjectileToucheUneEntiteVivante!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		Entity sourceentity = (Entity) dependencies.get("sourceentity");
		entity.attackEntityFrom(DamageSource.GENERIC, (float) 3);
		if (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 3) == 1) {
			if (sourceentity instanceof LivingEntity)
				((LivingEntity) sourceentity)
						.setHealth((float) (((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHealth() : -1) + 2));
		}
	}
}
