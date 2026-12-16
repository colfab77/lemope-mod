package net.mcreator.lemopemod.procedures;

import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class EffectNecromancienTickActifSurEffetProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure EffectNecromancienTickActifSurEffet!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		// plus de Mauvais présage : il déclenchait des raids dans chaque village visité.
		// On retire celui donné par les anciennes versions (durée 666 666).
		if (entity instanceof LivingEntity) {
			EffectInstance presage = ((LivingEntity) entity).getActivePotionEffect(Effects.BAD_OMEN);
			if (presage != null && presage.getDuration() > 200000)
				((LivingEntity) entity).removePotionEffect(Effects.BAD_OMEN);
		}
		if (entity instanceof LivingEntity)
			((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.ABSORPTION, (int) 666666, (int) 1, (false), (false)));
		if (entity instanceof LivingEntity)
			((LivingEntity) entity).addPotionEffect(new EffectInstance(Effects.HEALTH_BOOST, (int) 666666, (int) 3, (false), (false)));
	}
}
