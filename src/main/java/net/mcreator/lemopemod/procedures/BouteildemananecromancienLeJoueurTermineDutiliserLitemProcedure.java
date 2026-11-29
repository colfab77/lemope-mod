package net.mcreator.lemopemod.procedures;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

import java.util.Map;

/** Bouteille de mana : +150 avec une armure de necromancien complete, +80 sinon, sans depasser la reserve. */
public class BouteildemananecromancienLeJoueurTermineDutiliserLitemProcedure {
	public static void executeProcedure(Map<String, Object> dependencies) {
		Entity entity = (Entity) dependencies.get("entity");
		if (!(entity instanceof PlayerEntity) || entity.world.isRemote())
			return;
		PlayerEntity p = (PlayerEntity) entity;
		MananecromancienProcedure.ajouter(p, MananecromancienProcedure.armureComplete(p) ? 150 : 80);
	}
}
