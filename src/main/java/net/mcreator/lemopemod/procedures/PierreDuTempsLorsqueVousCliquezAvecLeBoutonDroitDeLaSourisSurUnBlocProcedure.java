package net.mcreator.lemopemod.procedures;

import java.util.Map;

import net.minecraft.entity.player.ServerPlayerEntity;

/** Pierre du temps : ouvre le cadran (voir gui.PierreDuTempsGui). */
public class PierreDuTempsLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBlocProcedure {
	public static void executeProcedure(Map<String, Object> dependencies) {
		Object e = dependencies.get("entity");
		if (e instanceof ServerPlayerEntity)
			net.mcreator.lemopemod.gui.PierreDuTempsGui.ouvrir((ServerPlayerEntity) e);
	}
}
