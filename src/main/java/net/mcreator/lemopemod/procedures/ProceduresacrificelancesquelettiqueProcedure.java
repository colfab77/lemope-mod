package net.mcreator.lemopemod.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import net.minecraft.world.World;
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
	/** Nombre de creatures a tuer avec la dague des tortues pour qu'elle devienne la Reine des Os. */
	public static final int SACRIFICES = 100;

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
		Entity tueur = (Entity) dependencies.get("sourceentity");
		if (!(tueur instanceof ServerPlayerEntity) || ((ServerPlayerEntity) tueur).getHeldItemMainhand().getItem() != DaguetortueItem.block)
			return;
		// le compte est garde avec les variables du joueur, qui survivent a la mort (avant, une 2e copie repartait de 0)
		Lemopemodv2ModVariables.PlayerVariables vars = Lemopemodv2ModVariables.pv(tueur);
		vars.sacrifice_lance++;
		if (vars.sacrifice_lance >= SACRIFICES) {
			vars.sacrifice_lance = 0;
			((LivingEntity) tueur).setHeldItem(Hand.MAIN_HAND, new ItemStack(EpeesqueletiquelegendaireItem.block));
			((ServerPlayerEntity) tueur).inventory.markDirty();
		}
		vars.syncPlayerVariables(tueur);
	}
}
