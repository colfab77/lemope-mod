package net.mcreator.lemopemod.procedures;

import net.minecraft.potion.Effects;
import net.minecraft.potion.Effect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import java.util.Map;

/** Pendant la pomme macabre : protège des effets négatifs (faiblesse, wither, lenteur, poison, faim). */
public class PommeMacabreEffectConditionDeTickActifProcedure {
	private static final Effect[] NEGATIFS = {Effects.WEAKNESS, Effects.WITHER, Effects.SLOWNESS, Effects.POISON, Effects.HUNGER};

	public static void executeProcedure(Map<String, Object> dependencies) {
		Entity entity = (Entity) dependencies.get("entity");
		if (!(entity instanceof LivingEntity) || entity.world.isRemote() || entity.ticksExisted % 10 != 0)
			return;
		LivingEntity v = (LivingEntity) entity;
		for (Effect f : NEGATIFS)
			if (v.isPotionActive(f))
				v.removePotionEffect(f);
	}
}
