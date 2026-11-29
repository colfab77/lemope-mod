package net.mcreator.lemopemod.procedures;

import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;

/** Pierre de teleportation : voir outils.PierreTeleportation. */
public class PierreDeTeleportationLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBlocProcedure {
	public static void executeProcedure(Map<String, Object> dependencies) {
		Object e = dependencies.get("entity");
		Object s = dependencies.get("itemstack");
		if (e instanceof ServerPlayerEntity && s instanceof ItemStack)
			net.mcreator.lemopemod.outils.PierreTeleportation.utiliser((ServerPlayerEntity) e, (ItemStack) s);
	}
}
