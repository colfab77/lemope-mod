package net.mcreator.lemopemod.procedures;

import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.AmulettemananecromancienItem;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class AmulettenecrodansinventaireoverlayProcedure {

	public static boolean executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Amulettenecrodansinventaireoverlay!");
			return false;
		}
		Entity entity = (Entity) dependencies.get("entity");
		return (entity instanceof PlayerEntity)
				? ((PlayerEntity) entity).inventory.hasItemStack(new ItemStack(AmulettemananecromancienItem.block))
				: false;
	}
}
