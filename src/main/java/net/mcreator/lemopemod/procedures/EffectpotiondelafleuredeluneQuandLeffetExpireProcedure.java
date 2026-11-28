package net.mcreator.lemopemod.procedures;

import net.minecraft.potion.Effects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.potion.EffectpotiondelafleuredelunePotionEffect;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class EffectpotiondelafleuredeluneQuandLeffetExpireProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure EffectpotiondelafleuredeluneQuandLeffetExpire!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		if (entity instanceof LivingEntity) {
			((LivingEntity) entity).removePotionEffect(EffectpotiondelafleuredelunePotionEffect.potion);
		}
		if (entity instanceof LivingEntity) {
			((LivingEntity) entity).removePotionEffect(Effects.SPEED);
		}
		if (entity instanceof LivingEntity) {
			((LivingEntity) entity).removePotionEffect(Effects.NIGHT_VISION);
		}
		entity.extinguish();
	}
}
