package net.mcreator.lemopemod.procedures;

import net.minecraft.world.IWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.RobenecromancienItem;
import net.mcreator.lemopemod.item.ArmureguerriernecomancienItem;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class BouteildemananecromancienLeJoueurTermineDutiliserLitemProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure BouteildemananecromancienLeJoueurTermineDutiliserLitem!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure BouteildemananecromancienLeJoueurTermineDutiliserLitem!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		if (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.HEAD) : ItemStack.EMPTY)
				.getItem() == RobenecromancienItem.helmet
				&& ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.CHEST) : ItemStack.EMPTY)
						.getItem() == RobenecromancienItem.body
				&& ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.LEGS) : ItemStack.EMPTY)
						.getItem() == RobenecromancienItem.legs
				&& ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.FEET) : ItemStack.EMPTY)
						.getItem() == RobenecromancienItem.boots
				|| ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.HEAD) : ItemStack.EMPTY)
						.getItem() == ArmureguerriernecomancienItem.helmet
						&& ((entity instanceof LivingEntity)
								? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.CHEST)
								: ItemStack.EMPTY).getItem() == ArmureguerriernecomancienItem.body
						&& ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.LEGS) : ItemStack.EMPTY)
								.getItem() == ArmureguerriernecomancienItem.legs
						&& ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.FEET) : ItemStack.EMPTY)
								.getItem() == ArmureguerriernecomancienItem.boots) {
			if (Lemopemodv2ModVariables.pv(entity).mana_necromancien < 1250) {
				Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData().getDouble("mana_necromancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				entity.getPersistentData().putDouble("mana_necromancien", (entity.getPersistentData().getDouble("mana_necromancien") + 150));
				Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData().getDouble("mana_necromancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else {
				Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData().getDouble("mana_necromancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				entity.getPersistentData().putDouble("mana_necromancien", 1250);
				Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData().getDouble("mana_necromancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
		} else {
			if (Lemopemodv2ModVariables.pv(entity).mana_necromancien < 800) {
				Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData().getDouble("mana_necromancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				entity.getPersistentData().putDouble("mana_necromancien", (entity.getPersistentData().getDouble("mana_necromancien") + 80));
				Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData().getDouble("mana_necromancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else {
				Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData().getDouble("mana_necromancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				entity.getPersistentData().putDouble("mana_necromancien", 800);
				Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData().getDouble("mana_necromancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
		}
	}
}
