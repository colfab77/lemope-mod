package net.mcreator.lemopemod.procedures;

import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class RochemedicalsanterQuandUneEntiteMarcheSurLeBlocProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure RochemedicalsanterQuandUneEntiteMarcheSurLeBloc!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		// Avant : « Soin instantane » de 1000 ticks remis a chaque pas. Un soin instantane agit a CHAQUE tick tant qu'il dure :
		// marcher une fois sur le rocher rendait presque invincible pendant 50 secondes. Maintenant : regeneration II
		// (remise seulement quand elle s'essouffle) et un soin de 4 coeurs quand elle est remise (au plus toutes les 40 secondes).
		if (!(entity instanceof LivingEntity) || entity.world.isRemote())
			return;
		LivingEntity v = (LivingEntity) entity;
		EffectInstance regen = v.getActivePotionEffect(Effects.REGENERATION);
		if (regen == null || regen.getDuration() < 200) {
			v.addPotionEffect(new EffectInstance(Effects.REGENERATION, 1000, 1));
			v.heal(8F);
		}
	}
}
