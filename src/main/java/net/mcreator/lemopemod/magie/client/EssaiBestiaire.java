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

import net.mcreator.lemopemod.bestiaire.HippocampeEntity;

/**
 * Essai visuel du bestiaire (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=bestiaire, sur GitHub) :
 * chaque creature au repos, les boss en combat, les montures, les Flakes, puis l'hippocampe monte.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiBestiaire {
	private EssaiBestiaire() {
	}

	private static int tic = -1;
	private static final String VIDE = "kill @e[type=!minecraft:player]";

	private static String pose(String type, double x, double z) {
		return "summon lemopemodv2:" + type + " " + x + " 100 " + z + " {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]}";
	}

	private static String place(double x, double y, double z, int yaw, int pitch) {
		return "tp @a " + x + " " + y + " " + z + " " + yaw + " " + pitch;
	}

	/** Chaque etape : au tic donne, des commandes, puis une capture un peu plus tard. */
	private static final Object[][] ETAPES = {
			{20, new String[]{"gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
					"gamerule doWeatherCycle false", "gamemode creative @a", "time set 6000", "weather clear", "fill -24 99 -24 24 99 24 minecraft:grass_block",
					place(0.5, 100, 0.5, 0, 0)}, null},
			{120, new String[]{VIDE, pose("fenrir", 0.5, 9)}, "b01_fenrir"},
			{210, new String[]{VIDE, pose("decharne", 0.5, 6)}, "b02_decharne"},
			{300, new String[]{VIDE, pose("taureau_celeste", 0.5, 10)}, "b03_taureau_celeste"},
			{390, new String[]{VIDE, pose("golem_ancien", 0.5, 13)}, "b04_golem_ancien"},
			{480, new String[]{VIDE, pose("matriarche", 0.5, 9)}, "b05_matriarche"},
			{570, new String[]{VIDE, "summon lemopemodv2:fenrir 0.5 100 13", "summon minecraft:iron_golem 1.5 100 9", "summon minecraft:iron_golem -2 100 10"}, "c01_fenrir"},
			{660, new String[]{VIDE, "summon lemopemodv2:taureau_celeste 0.5 100 13", "summon minecraft:iron_golem 1.5 100 9", "summon minecraft:iron_golem -2 100 10"}, "c02_taureau_celeste"},
			{750, new String[]{VIDE, "summon lemopemodv2:golem_ancien 0.5 100 13", "summon minecraft:iron_golem 1.5 100 9", "summon minecraft:iron_golem -2 100 10"}, "c03_golem_ancien"},
			{840, new String[]{VIDE, "summon lemopemodv2:matriarche 0.5 100 13", "summon minecraft:iron_golem 1.5 100 9", "summon minecraft:iron_golem -2 100 10"}, "c04_matriarche"},
			{930, new String[]{VIDE, "summon lemopemodv2:decharne 0.5 100 13", "summon minecraft:iron_golem 1.5 100 9", "summon minecraft:iron_golem -2 100 10"}, "c05_decharne"},
			{1020, new String[]{VIDE, pose("araignee_monture", -3, 7), "summon lemopemodv2:araignee_monture 0.5 100 5 {NoAI:1b,Croissance:0.1f,Age:2400}", "summon lemopemodv2:golem_monture 5 100 10 {NoAI:1b}", "summon lemopemodv2:golem_monture 2.5 100 5 {NoAI:1b,Croissance:0.1f,Age:3600}"}, "d01_montures"},
			{1110, new String[]{VIDE, pose("roiflake", 0.5, 5), pose("villageoisflake", -1.5, 5), pose("villageoisflake", 2.5, 5)}, "d02_flakes"},
			{1200, new String[]{VIDE, "summon lemopemodv2:roiflake 0.5 100 9", "summon minecraft:zombie 3 100 9"}, "d03_flakes_peur"},
			{1290, new String[]{VIDE, pose("hippocampe", 0.5, 5), pose("hippocampe", 4, 6)}, "d04_hippocampe"},
			{1380, new String[]{VIDE, "fill -8 100 2 8 104 18 minecraft:water", "summon lemopemodv2:hippocampe 0.5 102 8", place(0.5, 103, 6, 0, 10)}, "d05_hippocampe_monte"},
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
		mc.gameSettings.setPointOfView(tic >= 1395 ? PointOfView.THIRD_PERSON_BACK : PointOfView.FIRST_PERSON);
		for (Object[] et : ETAPES) {
			int t = (Integer) et[0];
			if (tic == t) {
				if (mc.currentScreen != null && !(mc.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen))
					mc.displayGuiScreen(null);
				for (String c : (String[]) et[1])
					EssaiVisuel.cmd(s, c);
				EssaiVisuel.log("bestiaire etape " + t);
			}
			if (et[2] != null && tic == t + 60) {
				mc.gameSettings.hideGUI = true;
				mc.getToastGui().clear();
				EssaiVisuel.capture(mc, et[2] + "_a");
			}
		}
		if (tic == 1395)
			s.execute(() -> monter(s));
		if (tic == 1510) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}

	private static void monter(IntegratedServer s) {
		for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
			for (Entity x : j.world.getEntitiesWithinAABB(HippocampeEntity.class, j.getBoundingBox().grow(12)))
				if (j.startRiding(x, true))
					EssaiVisuel.log("monte sur l'hippocampe");
	}
}
