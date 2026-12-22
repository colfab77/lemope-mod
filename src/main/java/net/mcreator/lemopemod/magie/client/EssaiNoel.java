package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.noel.Traineau;

/**
 * Essai visuel du clan de Noel (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=noel, sur GitHub) :
 * le clan au repos, chaque chef de pres, la nuit, un combat, les cadeaux pieges, puis le traineau vide et monte.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiNoel {
	private EssaiNoel() {
	}

	private static int tic = -1;
	private static final String VIDE = "kill @e[type=!minecraft:player]";

	private static String pose(String type, double x, double z) {
		return "summon lemopemodv2:noel_" + type + " " + x + " 100 " + z + " {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]}";
	}

	private static String place(double x, double y, double z, int yaw, int pitch) {
		return "tp @a " + x + " " + y + " " + z + " " + yaw + " " + pitch;
	}

	/** Chaque etape : au tic donne, des commandes, puis une capture 40 tics plus tard. */
	private static final Object[][] ETAPES = {
			{20, new String[]{"gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
					"gamerule doWeatherCycle false", "gamemode creative @a", "time set 6000", "weather clear", "fill -24 99 -24 24 99 24 minecraft:snow_block",
					place(0.5, 100, 0.5, 0, 5)}, null},
			{120, new String[]{VIDE, pose("pere", 0.5, 8), pose("mere", 3.5, 8), pose("fouettard", -2.5, 8), pose("garde", 6, 7), pose("artificier", -5, 7), pose("archer", 7.5, 8),
					pose("cadeau", -1, 5)}, "n01_clan"},
			{180, new String[]{VIDE, pose("pere", 0.5, 4.5)}, "n02_pere"},
			{240, new String[]{VIDE, pose("mere", 0.5, 4)}, "n03_mere"},
			{300, new String[]{VIDE, pose("fouettard", 0.5, 4.5)}, "n04_fouettard"},
			{360, new String[]{VIDE, pose("garde", -1.5, 3.5), pose("artificier", 0.5, 3.5), pose("archer", 2.5, 3.5)}, "n05_lutins"},
			{420, new String[]{VIDE, "time set 18000", pose("pere", 0.5, 6), pose("mere", 3.5, 6), pose("fouettard", -2.5, 6)}, "n06_nuit"},
			{480, new String[]{VIDE, "time set 6000", "summon lemopemodv2:noel_pere 0.5 100 9", "summon lemopemodv2:noel_garde -2 100 9", "summon lemopemodv2:noel_artificier 4 100 11",
					"summon lemopemodv2:noel_archer -4 100 11", "summon minecraft:iron_golem 0.5 100 7"}, "n07_combat"},
			{580, new String[]{VIDE, "gamemode survival @a", "effect give @a minecraft:resistance 60 4 true", "summon lemopemodv2:noel_cadeau 0.5 100 3.5", "summon lemopemodv2:noel_cadeau 2.5 100 4"},
					"n08_cadeaux"},
			{660, new String[]{VIDE, "gamemode creative @a", place(5.5, 101, -1.5, 40, 12), pose("traineau", 0.5, 4.5)}, "n09_traineau"},
			{740, new String[]{VIDE, place(0.5, 100, 0.5, 0, 5), "summon lemopemodv2:noel_traineau 0.5 100 3.5"}, "n10_traineau_monte"},
	};

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		IntegratedServer s = mc.getIntegratedServer();
		if (mc.player == null || mc.world == null || s == null)
			return;
		tic++;
		mc.gameSettings.setPointOfView(tic >= 750 ? PointOfView.THIRD_PERSON_BACK : PointOfView.FIRST_PERSON);
		for (Object[] et : ETAPES) {
			int t = (Integer) et[0];
			if (tic == t) {
				if (mc.currentScreen != null && !(mc.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen))
					mc.displayGuiScreen(null);
				for (String c : (String[]) et[1])
					EssaiVisuel.cmd(s, c);
				EssaiVisuel.log("noel etape " + t);
			}
			if (et[2] != null && tic == t + 40) {
				mc.gameSettings.hideGUI = true;
				mc.getToastGui().clear();
				EssaiVisuel.capture(mc, et[2] + "_a");
			}
		}
		if (tic == 750)
			s.execute(() -> monter(s));
		if (tic == 830) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}

	private static void monter(IntegratedServer s) {
		for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
			for (Entity x : j.world.getEntitiesWithinAABB(Traineau.class, j.getBoundingBox().grow(12)))
				if (j.startRiding(x, true))
					EssaiVisuel.log("monte sur le traineau");
	}
}
