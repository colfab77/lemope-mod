package net.mcreator.lemopemod.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.EpeesqueletiquelegendaireItem;
import net.mcreator.lemopemod.item.DaguetortueItem;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;
import java.util.HashMap;

public class ProceduresacrificelancesquelettiqueProcedure {
	@Mod.EventBusSubscriber
	private static class GlobalTrigger {
		@SubscribeEvent
		public static void onEntityDeath(LivingDeathEvent event) {
			if (event != null && event.getEntity() != null) {
				Entity entity = event.getEntity();
				Entity sourceentity = event.getSource().getTrueSource();
				double i = entity.getPosX();
				double j = entity.getPosY();
				double k = entity.getPosZ();
				World world = entity.world;
				Map<String, Object> dependencies = new HashMap<>();
				dependencies.put("x", i);
				dependencies.put("y", j);
				dependencies.put("z", k);
				dependencies.put("world", world);
				dependencies.put("entity", entity);
				dependencies.put("sourceentity", sourceentity);
				dependencies.put("event", event);
				executeProcedure(dependencies);
			}
		}
	}

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Proceduresacrificelancesquelettique!");
			return;
		}
		if (dependencies.get("sourceentity") == null) {
			if (!dependencies.containsKey("sourceentity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency sourceentity for procedure Proceduresacrificelancesquelettique!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity sourceentity = (Entity) dependencies.get("sourceentity");
		if (((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY)
				.getItem() == DaguetortueItem.block && Lemopemodv2ModVariables.pv(sourceentity).sacrifice_lance < 101) {
			Lemopemodv2ModVariables.pv(sourceentity).sacrifice_lance = (sourceentity.getPersistentData().getDouble("sacrifice_lance"));
			Lemopemodv2ModVariables.pv(sourceentity).syncPlayerVariables(sourceentity);
			sourceentity.getPersistentData().putDouble("sacrifice_lance", (sourceentity.getPersistentData().getDouble("sacrifice_lance") + 1));
			Lemopemodv2ModVariables.pv(sourceentity).sacrifice_lance = (sourceentity.getPersistentData().getDouble("sacrifice_lance"));
			Lemopemodv2ModVariables.pv(sourceentity).syncPlayerVariables(sourceentity);
			if (Lemopemodv2ModVariables.pv(sourceentity).sacrifice_lance == 100) {
				Lemopemodv2ModVariables.pv(sourceentity).sacrifice_lance = (sourceentity.getPersistentData().getDouble("sacrifice_lance"));
				Lemopemodv2ModVariables.pv(sourceentity).syncPlayerVariables(sourceentity);
				sourceentity.getPersistentData().putDouble("sacrifice_lance", 0);
				Lemopemodv2ModVariables.pv(sourceentity).sacrifice_lance = (sourceentity.getPersistentData().getDouble("sacrifice_lance"));
				Lemopemodv2ModVariables.pv(sourceentity).syncPlayerVariables(sourceentity);
				if (sourceentity instanceof LivingEntity) {
					ItemStack _setstack = new ItemStack(EpeesqueletiquelegendaireItem.block);
					_setstack.setCount((int) 1);
					((LivingEntity) sourceentity).setHeldItem(Hand.MAIN_HAND, _setstack);
					if (sourceentity instanceof ServerPlayerEntity)
						((ServerPlayerEntity) sourceentity).inventory.markDirty();
				}
			}
		}
	}
}
