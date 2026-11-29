package net.mcreator.lemopemod.procedures;

import java.util.Map;

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.Entity;

/** Pierre de passage : voir {@link net.mcreator.lemopemod.outils.PierrePassage}. */
public class PierredepassageLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBlocProcedure {
	public static void executeProcedure(Map<String, Object> dependencies) {
		Object w = dependencies.get("world");
		Object e = dependencies.get("entity");
		if (!(w instanceof World) || !(e instanceof Entity))
			return;
		int x = ((Number) dependencies.get("x")).intValue();
		int y = ((Number) dependencies.get("y")).intValue();
		int z = ((Number) dependencies.get("z")).intValue();
		net.mcreator.lemopemod.outils.PierrePassage.ouvrir((World) w, new BlockPos(x, y, z), (Entity) e);
	}
}
