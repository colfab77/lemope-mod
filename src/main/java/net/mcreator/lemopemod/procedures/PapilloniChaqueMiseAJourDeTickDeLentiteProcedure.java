package net.mcreator.lemopemod.procedures;

import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Random;
import java.util.Map;

public class PapilloniChaqueMiseAJourDeTickDeLentiteProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure PapilloniChaqueMiseAJourDeTickDeLentite!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		double azerty = 0;
		if (!entity.getPersistentData().getBoolean("Logique")) {
			azerty = (MathHelper.nextInt(java.util.concurrent.ThreadLocalRandom.current(), 1, 15));
			if (azerty == 1) {
				entity.getPersistentData().putString("Papillon", "texture_papillon_1");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else if (azerty == 2) {
				entity.getPersistentData().putString("Papillon", "texture_papillon_2");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else if (azerty == 3) {
				entity.getPersistentData().putString("Papillon", "texture_papillon_3");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else if (azerty == 4) {
				entity.getPersistentData().putString("Papillon", "texture_papillon_4");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else if (azerty == 5) {
				entity.getPersistentData().putString("Papillon", "texture_papillon_5");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else if (azerty == 6) {
				entity.getPersistentData().putString("Papillon", "texture_papillon_6");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else if (azerty == 7) {
				entity.getPersistentData().putString("Papillon", "texture_papillon_7");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else if (azerty == 8) {
				entity.getPersistentData().putString("Papillon", "texture_papillon_8");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else if (azerty == 9) {
				entity.getPersistentData().putString("Papillon", "texture_papillon_9");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else if (azerty == 10) {
				entity.getPersistentData().putString("Papillon", "texture_papillon_10");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else if (azerty == 11) {
				entity.getPersistentData().putString("Papillon", "texture_papillon_11");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else if (azerty == 12) {
				entity.getPersistentData().putString("Papillon", "texture_papillon_12");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else if (azerty == 13) {
				entity.getPersistentData().putString("Papillon", "texture_papillon_13");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else if (azerty == 14) {
				entity.getPersistentData().putString("Papillon", "texture_papillon_14");
				entity.getPersistentData().putBoolean("Logique", (true));
			} else {
				entity.getPersistentData().putString("Papillon", "texture_papillon_o");
				entity.getPersistentData().putBoolean("Logique", (true));
			}
		}
	}
}
