package net.mcreator.lemopemod.procedures;

import net.minecraft.item.ItemStack;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.ArmureguerriernecomancienItem;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class OverlayarmuresqueletteguerriernecromancientcasqueProcedure {

	public static boolean executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Overlayarmuresqueletteguerriernecromancientcasque!");
			return false;
		}
		Entity entity = (Entity) dependencies.get("entity");
		return ArmureguerriernecomancienItem.helmet == ((entity instanceof LivingEntity)
				? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.HEAD)
				: ItemStack.EMPTY).getItem();
	}
}
