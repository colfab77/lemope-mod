package net.mcreator.lemopemod.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.entity.Entity;

import java.util.Map;

import net.mcreator.lemopemod.Lemopemodv2ModVariables;

/**
 * Palier de prestige de la tribu des tortues.
 * Avant : tournait a chaque tick du monde et lancait un nouveau minuteur de 500 ticks A CHAQUE tick
 * (jusqu'a 10 000 minuteurs en meme temps). Maintenant : un simple compteur par joueur.
 */
public class ProcedurerecompencetributdestortueProcedure {
	private static final String TIMER_TAG = "timer_prestige_tortue";
	private static final int DUREE_TICKS = 500;

	@Mod.EventBusSubscriber
	private static class GlobalTrigger {
		@SubscribeEvent
		public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
			if (event.phase == TickEvent.Phase.END && !event.player.world.isRemote())
				execute(event.player);
		}
	}

	/** Appel depuis d'autres procedures (table diplomatique). */
	public static void executeProcedure(Map<String, Object> dependencies) {
		Object entity = dependencies.get("entity");
		if (entity instanceof Entity && !((Entity) entity).world.isRemote())
			execute((Entity) entity);
	}

	public static void execute(Entity entity) {
		Lemopemodv2ModVariables.PlayerVariables vars = Lemopemodv2ModVariables.pv(entity);
		if (vars.afiliation_tortue && !vars.palier_prestige_tortue) {
			double timer = entity.getPersistentData().getDouble(TIMER_TAG) + 1;
			if (timer >= DUREE_TICKS) {
				vars.palier_prestige_tortue = true;
				vars.syncPlayerVariables(entity);
				timer = 0;
			}
			entity.getPersistentData().putDouble(TIMER_TAG, timer);
		}
	}
}
