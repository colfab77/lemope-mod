package net.mcreator.lemopemod.procedures;

import net.minecraft.item.ItemStack;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Random;
import java.util.Map;

public class PierreDeRestaurationQuandLitemEstDansLinventaireParTickProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure PierreDeRestaurationQuandLitemEstDansLinventaireParTick!");
			return;
		}
		if (dependencies.get("itemstack") == null) {
			if (!dependencies.containsKey("itemstack"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency itemstack for procedure PierreDeRestaurationQuandLitemEstDansLinventaireParTick!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		ItemStack itemstack = (ItemStack) dependencies.get("itemstack");
		if ((((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHeldItemOffhand() : ItemStack.EMPTY)).getDamage() > 0) {
			(((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHeldItemOffhand() : ItemStack.EMPTY)).setDamage(
					(int) ((((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHeldItemOffhand() : ItemStack.EMPTY)).getDamage() - 1));
			{
				ItemStack _ist = itemstack;
				if (_ist.attemptDamageItem((int) 1, java.util.concurrent.ThreadLocalRandom.current(), null)) {
					_ist.shrink(1);
					_ist.setDamage(0);
				}
			}
		}
		if ((((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHeldItemMainhand() : ItemStack.EMPTY)).getDamage() > 0) {
			(((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHeldItemMainhand() : ItemStack.EMPTY)).setDamage(
					(int) ((((entity instanceof LivingEntity) ? ((LivingEntity) entity).getHeldItemMainhand() : ItemStack.EMPTY)).getDamage() - 1));
			{
				ItemStack _ist = itemstack;
				if (_ist.attemptDamageItem((int) 1, java.util.concurrent.ThreadLocalRandom.current(), null)) {
					_ist.shrink(1);
					_ist.setDamage(0);
				}
			}
		}
		if ((((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.HEAD) : ItemStack.EMPTY))
				.getDamage() > 0) {
			(((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.HEAD) : ItemStack.EMPTY))
					.setDamage((int) ((((entity instanceof LivingEntity)
							? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.HEAD)
							: ItemStack.EMPTY)).getDamage() - 1));
			{
				ItemStack _ist = itemstack;
				if (_ist.attemptDamageItem((int) 1, java.util.concurrent.ThreadLocalRandom.current(), null)) {
					_ist.shrink(1);
					_ist.setDamage(0);
				}
			}
		}
		if ((((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.CHEST) : ItemStack.EMPTY))
				.getDamage() > 0) {
			(((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.CHEST) : ItemStack.EMPTY))
					.setDamage((int) ((((entity instanceof LivingEntity)
							? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.CHEST)
							: ItemStack.EMPTY)).getDamage() - 1));
			{
				ItemStack _ist = itemstack;
				if (_ist.attemptDamageItem((int) 1, java.util.concurrent.ThreadLocalRandom.current(), null)) {
					_ist.shrink(1);
					_ist.setDamage(0);
				}
			}
		}
		if ((((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.LEGS) : ItemStack.EMPTY))
				.getDamage() > 0) {
			(((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.LEGS) : ItemStack.EMPTY))
					.setDamage((int) ((((entity instanceof LivingEntity)
							? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.LEGS)
							: ItemStack.EMPTY)).getDamage() - 1));
			{
				ItemStack _ist = itemstack;
				if (_ist.attemptDamageItem((int) 1, java.util.concurrent.ThreadLocalRandom.current(), null)) {
					_ist.shrink(1);
					_ist.setDamage(0);
				}
			}
		}
		if ((((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.FEET) : ItemStack.EMPTY))
				.getDamage() > 0) {
			(((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.FEET) : ItemStack.EMPTY))
					.setDamage((int) ((((entity instanceof LivingEntity)
							? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.FEET)
							: ItemStack.EMPTY)).getDamage() - 1));
			{
				ItemStack _ist = itemstack;
				if (_ist.attemptDamageItem((int) 1, java.util.concurrent.ThreadLocalRandom.current(), null)) {
					_ist.shrink(1);
					_ist.setDamage(0);
				}
			}
		}
	}
}
