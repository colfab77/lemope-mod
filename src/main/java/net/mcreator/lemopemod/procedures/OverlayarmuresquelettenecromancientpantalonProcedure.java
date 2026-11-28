package net.mcreator.lemopemod.procedures;

import net.minecraft.item.ItemStack;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.RobenecromancienItem;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class OverlayarmuresquelettenecromancientpantalonProcedure {

	public static boolean executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Overlayarmuresquelettenecromancientpantalon!");
			return false;
		}
		Entity entity = (Entity) dependencies.get("entity");
		return RobenecromancienItem.legs == ((entity instanceof LivingEntity)
				? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.LEGS)
				: ItemStack.EMPTY).getItem();
	}
}
