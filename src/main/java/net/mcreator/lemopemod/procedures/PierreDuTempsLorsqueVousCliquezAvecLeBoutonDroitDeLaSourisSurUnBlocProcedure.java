package net.mcreator.lemopemod.procedures;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.IWorld;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class PierreDuTempsLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBlocProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency world for procedure PierreDuTempsLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency entity for procedure PierreDuTempsLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		if (entity.isSneaking() == true) {
			if (world.getWorldInfo().getDayTime() > 13000) {
				if (world instanceof ServerWorld)
					((ServerWorld) world).setDayTime((int) 1000);
			} else {
				if (world instanceof ServerWorld)
					((ServerWorld) world).setDayTime((int) 13000);
			}
		} else {
			if (world instanceof ServerWorld)
				((ServerWorld) world).setDayTime((int) (world.getWorldInfo().getDayTime() + 1000));
		}
	}
}
