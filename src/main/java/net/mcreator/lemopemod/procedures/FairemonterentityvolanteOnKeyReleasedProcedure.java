package net.mcreator.lemopemod.procedures;

import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.PapillongeantvioletselleEntity;
import net.mcreator.lemopemod.entity.PapillongeantvertselleEntity;
import net.mcreator.lemopemod.entity.PapillongeantnoirselleEntity;
import net.mcreator.lemopemod.entity.PapillongeantbleuselleEntity;
import net.mcreator.lemopemod.entity.ElementairedespectresecondversionEntity;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class FairemonterentityvolanteOnKeyReleasedProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure FairemonterentityvolanteOnKeyReleased!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		if ((entity.getRidingEntity()) instanceof PapillongeantbleuselleEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof PapillongeantnoirselleEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof PapillongeantvertselleEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof PapillongeantvioletselleEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof PapillongeantbleuselleEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof PapillongeantbleuselleEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof ElementairedespectresecondversionEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof PapillongeantbleuselleEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof ElementairedespectresecondversionEntity.CustomEntity == true
				|| (entity.getRidingEntity()) instanceof PapillongeantbleuselleEntity.CustomEntity == true) {
			// papillons : on lâche la touche = vol stationnaire (avant, ils retombaient sans fin) ; les élémentaires gardent leur chute
			double v = (entity.getRidingEntity()) instanceof ElementairedespectresecondversionEntity.CustomEntity ? -1 : 0;
			(entity.getRidingEntity()).getPersistentData().putDouble("VerticalMovement", v);
		}
	}
}
