package net.mcreator.lemopemod.procedures;

import net.minecraft.world.IWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.item.ArmuresqueletteItem;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class ProceduremananecromanciensortarmureProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Proceduremananecromanciensortarmure!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Proceduremananecromanciensortarmure!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData().getDouble("mana_necromancien"));
		Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
		entity.getPersistentData().putDouble("mana_necromancien", (entity.getPersistentData().getDouble("mana_necromancien") + -800));
		Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData().getDouble("mana_necromancien"));
		Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
		if (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.FEET) : ItemStack.EMPTY)
				.getItem() == Blocks.CAVE_AIR.asItem()) {
			if (entity instanceof LivingEntity) {
				if (entity instanceof PlayerEntity)
					((PlayerEntity) entity).inventory.armorInventory.set((int) 0, new ItemStack(ArmuresqueletteItem.boots));
				else
					((LivingEntity) entity).setItemStackToSlot(EquipmentSlotType.FEET, new ItemStack(ArmuresqueletteItem.boots));
				if (entity instanceof ServerPlayerEntity)
					((ServerPlayerEntity) entity).inventory.markDirty();
			}
		}
		if (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.LEGS) : ItemStack.EMPTY)
				.getItem() == Blocks.CAVE_AIR.asItem()) {
			if (entity instanceof LivingEntity) {
				if (entity instanceof PlayerEntity)
					((PlayerEntity) entity).inventory.armorInventory.set((int) 1, new ItemStack(ArmuresqueletteItem.legs));
				else
					((LivingEntity) entity).setItemStackToSlot(EquipmentSlotType.LEGS, new ItemStack(ArmuresqueletteItem.legs));
				if (entity instanceof ServerPlayerEntity)
					((ServerPlayerEntity) entity).inventory.markDirty();
			}
		}
		if (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.CHEST) : ItemStack.EMPTY)
				.getItem() == Blocks.CAVE_AIR.asItem()) {
			if (entity instanceof LivingEntity) {
				if (entity instanceof PlayerEntity)
					((PlayerEntity) entity).inventory.armorInventory.set((int) 2, new ItemStack(ArmuresqueletteItem.body));
				else
					((LivingEntity) entity).setItemStackToSlot(EquipmentSlotType.CHEST, new ItemStack(ArmuresqueletteItem.body));
				if (entity instanceof ServerPlayerEntity)
					((ServerPlayerEntity) entity).inventory.markDirty();
			}
		}
		if (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.HEAD) : ItemStack.EMPTY)
				.getItem() == Blocks.CAVE_AIR.asItem()) {
			if (entity instanceof LivingEntity) {
				if (entity instanceof PlayerEntity)
					((PlayerEntity) entity).inventory.armorInventory.set((int) 3, new ItemStack(ArmuresqueletteItem.helmet));
				else
					((LivingEntity) entity).setItemStackToSlot(EquipmentSlotType.HEAD, new ItemStack(ArmuresqueletteItem.helmet));
				if (entity instanceof ServerPlayerEntity)
					((ServerPlayerEntity) entity).inventory.markDirty();
			}
		}
	}
}
