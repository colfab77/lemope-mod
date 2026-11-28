package net.mcreator.lemopemod.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.RobenecromancienItem;
import net.mcreator.lemopemod.item.ArmureroidessqueletteItem;
import net.mcreator.lemopemod.item.ArmureguerriernecomancienItem;
import net.mcreator.lemopemod.item.AmulettemananecromancienItem;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;
import java.util.HashMap;

public class MananecromancienProcedure {
	@Mod.EventBusSubscriber
	private static class GlobalTrigger {
		@SubscribeEvent
		public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
			if (event.phase == TickEvent.Phase.END) {
				Entity entity = event.player;
				World world = entity.world;
				double i = entity.getPosX();
				double j = entity.getPosY();
				double k = entity.getPosZ();
				Map<String, Object> dependencies = new HashMap<>();
				dependencies.put("x", i);
				dependencies.put("y", j);
				dependencies.put("z", k);
				dependencies.put("world", world);
				dependencies.put("entity", entity);
				dependencies.put("event", event);
				executeProcedure(dependencies);
			}
		}
	}

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Mananecromancien!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Mananecromancien!");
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
						.getItem() == ArmureroidessqueletteItem.helmet
						&& ((entity instanceof LivingEntity)
								? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.CHEST)
								: ItemStack.EMPTY).getItem() == ArmureroidessqueletteItem.body
						&& ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.LEGS) : ItemStack.EMPTY)
								.getItem() == ArmureroidessqueletteItem.legs
						&& ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.FEET) : ItemStack.EMPTY)
								.getItem() == ArmureroidessqueletteItem.boots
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
				if (!((entity instanceof PlayerEntity)
						? ((PlayerEntity) entity).inventory.hasItemStack(new ItemStack(AmulettemananecromancienItem.block))
						: false)) {
					if (entity.isSneaking()) {
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
						entity.getPersistentData().putDouble("mana_necromancien", (entity.getPersistentData().getDouble("mana_necromancien") + 4));
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
					} else {
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
						entity.getPersistentData().putDouble("mana_necromancien", (entity.getPersistentData().getDouble("mana_necromancien") + 3));
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
					}
				} else {
					if (entity.isSneaking()) {
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
						entity.getPersistentData().putDouble("mana_necromancien", (entity.getPersistentData().getDouble("mana_necromancien") + 7));
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
					} else {
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
						entity.getPersistentData().putDouble("mana_necromancien", (entity.getPersistentData().getDouble("mana_necromancien") + 5));
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
					}
				}
			} else {
				Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData().getDouble("mana_necromancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				entity.getPersistentData().putDouble("mana_necromancien", 1250);
				Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData().getDouble("mana_necromancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
		} else {
			if (Lemopemodv2ModVariables.pv(entity).mana_necromancien < 800) {
				if (!((entity instanceof PlayerEntity)
						? ((PlayerEntity) entity).inventory.hasItemStack(new ItemStack(AmulettemananecromancienItem.block))
						: false)) {
					if (entity.isSneaking()) {
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
						entity.getPersistentData().putDouble("mana_necromancien", (entity.getPersistentData().getDouble("mana_necromancien") + 2));
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
					} else {
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
						entity.getPersistentData().putDouble("mana_necromancien", (entity.getPersistentData().getDouble("mana_necromancien") + 1));
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
					}
				} else {
					if (entity.isSneaking()) {
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
						entity.getPersistentData().putDouble("mana_necromancien", (entity.getPersistentData().getDouble("mana_necromancien") + 3));
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
					} else {
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
						entity.getPersistentData().putDouble("mana_necromancien", (entity.getPersistentData().getDouble("mana_necromancien") + 2));
						Lemopemodv2ModVariables.pv(entity).mana_necromancien = (entity.getPersistentData()
								.getDouble("mana_necromancien"));
						Lemopemodv2ModVariables.MapVariables.get(world).syncData(world);
					}
				}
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
