package net.mcreator.lemopemod.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.World;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.ArmurepapillonItem;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;
import java.util.HashMap;

public class ProcedurevolearmurepapillonProcedure {
	@Mod.EventBusSubscriber
	private static class GlobalTrigger {
		@SubscribeEvent
		public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
			if (event.phase == TickEvent.Phase.END && !event.player.world.isRemote()) {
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
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Procedurevolearmurepapillon!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		if (((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.FEET) : ItemStack.EMPTY)
				.getItem() == ArmurepapillonItem.boots
				&& ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.LEGS) : ItemStack.EMPTY)
						.getItem() == ArmurepapillonItem.legs
				&& ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.CHEST) : ItemStack.EMPTY)
						.getItem() == ArmurepapillonItem.body
				&& ((entity instanceof LivingEntity) ? ((LivingEntity) entity).getItemStackFromSlot(EquipmentSlotType.HEAD) : ItemStack.EMPTY)
						.getItem() == ArmurepapillonItem.helmet) {
			if (entity instanceof PlayerEntity) {
				PlayerEntity joueur = (PlayerEntity) entity;
				joueur.getPersistentData().putBoolean("lemope_vol_papillon", true);
				if (!joueur.abilities.allowFlying) {
					joueur.abilities.allowFlying = true;
					joueur.sendPlayerAbilities();
				}
			}
		} else if (entity instanceof PlayerEntity && entity.getPersistentData().getBoolean("lemope_vol_papillon")) {
			// L'armure n'est plus complete : on retire le vol qu'elle avait donne (pas en creatif ni en spectateur).
			PlayerEntity joueur = (PlayerEntity) entity;
			joueur.getPersistentData().remove("lemope_vol_papillon");
			if (!joueur.isCreative() && !joueur.isSpectator()) {
				joueur.abilities.allowFlying = false;
				joueur.abilities.isFlying = false;
				joueur.sendPlayerAbilities();
			}
		}
	}
}
