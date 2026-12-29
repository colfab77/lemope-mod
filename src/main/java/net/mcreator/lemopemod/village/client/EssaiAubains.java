package net.mcreator.lemopemod.village.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.HabitantEntity;
import net.mcreator.lemopemod.village.Apparence;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;

import java.util.TreeMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/** Essai visuel (sorts=aubains) : tous les visages des habitants, puis chaque corps dans ses gestes. */
@OnlyIn(Dist.CLIENT)
public final class EssaiAubains {
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1, t = 60, numero;

	private EssaiAubains() {
	}

	private static void cmds(String... l) {
		for (String c : l)
			EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), c);
	}

	private static String poser(int visage, double x, double z, int lacet, int geste) {
		return "summon lemopemodv2:habitant " + x + " 100 " + z + " {NoAI:1b,Vitrine:1b,Visage:" + visage + ",Geste:" + geste + "b,Rotation:[" + lacet + "f,0f]}";
	}

	/** Une scene, puis des photos (trois pour un mouvement). */
	private static void scene(String nom, int photos, List<String> gens) {
		PLAN.put(t, () -> cmds("kill @e[type=!minecraft:player]"));
		PLAN.put(t + 25, () -> cmds(gens.toArray(new String[0])));
		String n = String.format("%02d_%s_", ++numero, nom);
		for (int i = 0; i < photos; i++) {
			String f = n + "abc".charAt(i);
			PLAN.put(t + 60 + i * 9, () -> EssaiVisuel.capture(Minecraft.getInstance(), f));
		}
		t += 95;
	}

	private static void preparer() {
		int n = Apparence.nombre();
		for (int g = 0; g * 6 < n; g++) {
			List<String> l = new ArrayList<>();
			for (int i = 0; i < 6 && g * 6 + i < n; i++)
				l.add(poser(g * 6 + i, 5.5 - i * 2.0, 6.5, 200, 0));
			scene("visages" + (g + 1), 1, l);
		}
		for (Apparence a : new Apparence[]{Apparence.CORNU_FORET, Apparence.MASQUE_SPORES, Apparence.FELE_NEIGE, Apparence.ARACHNE_VEUVE, Apparence.ENCRIER_POURPRE, Apparence.VEILLEUR_AMBRE,
				Apparence.LIEVRE_GARENNE, Apparence.RAT_1, Apparence.FENNEC_1, Apparence.PORCIN_1, Apparence.TORTUE_VERTE_LOTUS}) {
			List<String> l = new ArrayList<>();
			byte[] gestes = {HabitantEntity.AUCUN, HabitantEntity.PARLE, HabitantEntity.MACHE, HabitantEntity.TRAVAILLE};
			for (int i = 0; i < gestes.length; i++)
				l.add(poser(a.ordinal(), 4.5 - i * 2.8, 5.5, 235, gestes[i]));
			scene("gestes_" + a.corps.id(), 3, l);
		}
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			preparer();
		mc.gameSettings.hideGUI = true;
		if (tic == 20)
			cmds("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doMobLoot false", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamemode creative @a",
					"time set 6000", "weather clear", "fill -30 99 -30 30 99 30 minecraft:grass_block", "tp @a 0.5 100 0.5 0 5");
		Runnable r = PLAN.get(tic);
		if (r != null)
			r.run();
		if (tic == t + 20) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
