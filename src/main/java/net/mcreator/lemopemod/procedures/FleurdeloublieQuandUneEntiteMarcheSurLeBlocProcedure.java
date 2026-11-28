package net.mcreator.lemopemod.procedures;

import net.minecraft.potion.EffectInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.potion.EffectdelafleuredeloubliePotionEffect;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class FleurdeloublieQuandUneEntiteMarcheSurLeBlocProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure FleurdeloublieQuandUneEntiteMarcheSurLeBloc!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		if (entity instanceof LivingEntity)
			((LivingEntity) entity)
					.addPotionEffect(new EffectInstance(EffectdelafleuredeloubliePotionEffect.potion, (int) 1, (int) 1, (false), (false)));
	}
}
