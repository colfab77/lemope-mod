package net.mcreator.lemopemod.procedures;

import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.PapillongeantvioletselleEntity;
import net.mcreator.lemopemod.entity.PapillongeantvertselleEntity;
import net.mcreator.lemopemod.entity.PapillongeantnoirselleEntity;
import net.mcreator.lemopemod.entity.PapillongeantbleuselleEntity;
import net.mcreator.lemopemod.entity.ElementairedespectresecondversionEntity;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class FairemonterentityvolanteToucheEnfonceeProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure FairemonterentityvolanteToucheEnfoncee!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		if ((entity.getRidingEntity()) instanceof PapillongeantvertselleEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof PapillongeantbleuselleEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof PapillongeantnoirselleEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof PapillongeantvioletselleEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof PapillongeantbleuselleEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof PapillongeantbleuselleEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof PapillongeantbleuselleEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof ElementairedespectresecondversionEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof ElementairedespectresecondversionEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof ElementairedespectresecondversionEntity.CustomEntity == true) {
			(entity.getRidingEntity()).getPersistentData().putDouble("VerticalMovement", 1);
		}
	}
}
