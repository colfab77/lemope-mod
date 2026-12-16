package net.mcreator.lemopemod.procedures;

import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Random;
import java.util.Map;

public class ApzChaqueMiseAJourDeTickDeLentiteProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure ApzChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		double azerty = 0;
		if (!entity.getPersistentData().getBoolean("Logique")) {
			azerty = (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 4));
			if (azerty == 1) {
				entity.getPersistentData().putString("Papillon", "texture_apz");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else if (azerty == 2) {
				entity.getPersistentData().putString("Papillon", "texture_apz_1");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else if (azerty == 3) {
				entity.getPersistentData().putString("Papillon", "texture_apz_2");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else {
				entity.getPersistentData().putString("Papillon", "texture_apz_3");
				entity.getPersistentData().putBoolean("Logique", (true));
			}
		}
		if (entity.getPersistentData().getBoolean("mob_accroupi") == true) {
			entity.setSneaking((true));
		}
	}
}
