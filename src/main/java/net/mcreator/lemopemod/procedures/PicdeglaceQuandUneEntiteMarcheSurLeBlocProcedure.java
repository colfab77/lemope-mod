package net.mcreator.lemopemod.procedures;

import net.minecraft.util.DamageSource;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class PicdeglaceQuandUneEntiteMarcheSurLeBlocProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure PicdeglaceQuandUneEntiteMarcheSurLeBloc!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		if (entity instanceof net.minecraft.entity.LivingEntity && !entity.world.isRemote()) // seulement les creatures (avant : detruisait les objets au sol)
			entity.attackEntityFrom(DamageSource.CACTUS, (float) 1);
	}
}
