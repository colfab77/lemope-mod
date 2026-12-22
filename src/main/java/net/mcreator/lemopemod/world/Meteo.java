package net.mcreator.lemopemod.world;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.SleepFinishedTimeEvent;
import net.minecraftforge.event.CommandEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.GameRules;
import net.minecraft.command.CommandSource;

import com.mojang.brigadier.context.CommandContextBuilder;

/**
 * La meteo et l'heure sont communes a toutes les dimensions, mais Minecraft ne les laisse changer que depuis le monde normal :
 * ailleurs, « /weather », dormir ou regler la meteo ne fait rien, sans le dire. On passe donc toujours par le monde normal.
 */
@Mod.EventBusSubscriber
public final class Meteo {
	private Meteo() {
	}

	private static ServerWorld ciel(ServerWorld w) {
		ServerWorld monde = w.getServer().getWorld(World.OVERWORLD);
		return monde != null ? monde : w;
	}

	/** Chasse la pluie et l'orage pour cette duree (en ticks). */
	public static void beau(ServerWorld w, int duree) {
		ciel(w).func_241113_a_(duree, 0, false, false);
	}

	/** Fait pleuvoir pendant cette duree (en ticks). */
	public static void pluie(ServerWorld w, int duree) {
		ciel(w).func_241113_a_(0, duree, true, false);
	}

	/** « /weather » tape dans une autre dimension : on l'execute dans le monde normal. */
	@SubscribeEvent
	public static void surCommande(CommandEvent e) {
		CommandContextBuilder<CommandSource> c = e.getParseResults().getContext();
		if (c.getNodes().isEmpty() || !"weather".equals(c.getNodes().get(0).getNode().getName()))
			return;
		ServerWorld w = c.getSource().getWorld();
		if (w != null && w.getDimensionKey() != World.OVERWORLD)
			c.withSource(c.getSource().withWorld(ciel(w)));
	}

	/** Dormir dans une autre dimension passe vraiment la nuit, et la pluie avec. */
	@SubscribeEvent
	public static void surReveil(SleepFinishedTimeEvent e) {
		if (!(e.getWorld() instanceof ServerWorld))
			return;
		ServerWorld w = (ServerWorld) e.getWorld();
		if (w.getDimensionKey() == World.OVERWORLD)
			return;
		ciel(w).func_241114_a_(e.getNewTime());
		if (w.getGameRules().getBoolean(GameRules.DO_WEATHER_CYCLE) && w.isRaining())
			beau(w, 12000);
	}
}
