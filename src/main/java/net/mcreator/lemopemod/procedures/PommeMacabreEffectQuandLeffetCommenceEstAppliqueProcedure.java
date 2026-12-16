package net.mcreator.lemopemod.procedures;

import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import java.util.Map;

/**
 * Pomme macabre : un gros bonus pendant 100 secondes (comme une pomme dorée enchantée, en plus sombre).
 * Avant : vie instantanée IV à chaque tick et bonus renouvelés sans fin = joueur presque immortel ~3 minutes.
 */
public class PommeMacabreEffectQuandLeffetCommenceEstAppliqueProcedure {
	public static void executeProcedure(Map<String, Object> dependencies) {
		Entity entity = (Entity) dependencies.get("entity");
		if (!(entity instanceof LivingEntity) || entity.world.isRemote())
			return;
		LivingEntity v = (LivingEntity) entity;
		v.heal(8F);
		v.addPotionEffect(new EffectInstance(Effects.REGENERATION, 2000, 1, false, false));
		v.addPotionEffect(new EffectInstance(Effects.STRENGTH, 2000, 1, false, false));
		v.addPotionEffect(new EffectInstance(Effects.ABSORPTION, 2000, 2, false, false));
		v.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 2000, 1, false, false));
		v.addPotionEffect(new EffectInstance(Effects.HEALTH_BOOST, 2000, 1, false, false));
	}
}
