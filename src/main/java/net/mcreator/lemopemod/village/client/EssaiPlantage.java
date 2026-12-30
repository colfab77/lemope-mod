package net.mcreator.lemopemod.village.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.Apparence;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;

import java.util.Random;

/**
 * Essai (sorts=plantage) : des habitants de tous les peuples, melanges, changent de geste sans arret ; puis ils changent aussi de visage,
 * donc de corps, comme avec l'oeuf « Aubain » accroupi. Le jeu plantait dans GeckoLib (AnimationController.process).
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiPlantage {
	private static final int N = 24;
	private static final Random R = new Random(7);
	private static int tic = -1;

	private EssaiPlantage() {
	}

	private static void cmd(String c) {
		EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), c);
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		tic++;
		if (tic == 20)
			for (String c : new String[]{"gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "gamemode creative @a", "time set 6000", "weather clear",
					"fill -30 99 -30 30 99 30 minecraft:grass_block", "tp @a 0.5 100 0.5 0 5"})
				cmd(c);
		if (tic == 60)
			for (int i = 0; i < N; i++)
				cmd("summon lemopemodv2:habitant " + (7 - i % 8 * 2) + ".5 100 " + (6 + i / 8 * 3) + " {NoAI:1b,Vitrine:1b,Visage:" + i * Apparence.nombre() / N + ",Tags:[\"p" + i + "\"],Rotation:[200f,0f]}");
		if (tic > 100 && tic <= 700) { // seulement les gestes, et la camera qui en cache une partie
			geste(false);
			if (tic % 7 == 0)
				cmd("tp @a 0.5 100 0.5 " + (R.nextInt(140) - 70) + " 5");
		}
		if (tic == 701) {
			EssaiVisuel.log("les gestes seuls : pas de plantage");
			EssaiVisuel.capture(mc, "p01_gestes_a");
			cmd("tp @a 0.5 100 0.5 0 5");
		}
		if (tic > 710 && tic <= 1700)
			geste(true);
		if (tic == 1720) {
			EssaiVisuel.log("les visages aussi : pas de plantage");
			EssaiVisuel.capture(mc, "p02_visages_a");
		}
		if (tic == 1760) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}

	private static void geste(boolean visage) {
		int i = R.nextInt(N);
		cmd("data merge entity @e[tag=p" + i + ",limit=1] {Vitrine:1b,Visage:" + (visage ? R.nextInt(Apparence.nombre()) : i * Apparence.nombre() / N) + ",Geste:" + R.nextInt(5) + "b}");
	}
}
