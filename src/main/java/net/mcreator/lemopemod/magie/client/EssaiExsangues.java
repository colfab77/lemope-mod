package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.Hand;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.exsangue.SeigneurEntity;

/**
 * Essai visuel des Exsangues (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=exsangues, sur GitHub) :
 * chaque creature au repos, le veilleur pendu a son plafond, puis chacune en combat contre des golems de fer, avec trois captures.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiExsangues {
	private EssaiExsangues() {
	}

	/** Vrai : les seigneurs vampires, au lieu des Exsangues. */
	static boolean seigneurs;
	private static int tic = -1;
	private static final int PARLER = 390;
	private static final String VIDE = "kill @e[type=!minecraft:player]";
	private static final String[] GOLEMS = {"summon minecraft:iron_golem 1.5 100 11", "summon minecraft:iron_golem -2 100 12"};

	private static String pose(String type, double x, double z, String plus) {
		return "summon lemopemodv2:exsangue_" + type + " " + x + " 100 " + z + " {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]" + plus + "}";
	}

	private static String[] combat(String type, double z) {
		return new String[]{VIDE, "summon lemopemodv2:exsangue_" + type + " 0.5 100 " + z, GOLEMS[0], GOLEMS[1]};
	}

	/** Au tic donne, des commandes ; puis une capture a chacun des delais. */
	private static final Object[][] ETAPES = {
			{20, new String[]{"gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
					"gamerule doWeatherCycle false", "gamemode creative @a", "time set 18000", "weather clear", "fill -24 99 -24 24 99 24 minecraft:grass_block",
					"effect give @a minecraft:night_vision 99999 0 true", "tp @a 0.5 100 0.5 0 0"}, null},
			{120, new String[]{VIDE, pose("rampant", -1, 5, ""), pose("rampant", 2.5, 6, ",Digere:9999")}, "a01_rampant", 60},
			{210, new String[]{VIDE, pose("veilleur", 0.5, 7, "")}, "a02_veilleur", 60},
			{300, new String[]{VIDE, "fill -4 107 4 5 107 12 minecraft:stone", "summon lemopemodv2:exsangue_veilleur 0.5 102 8 {Etat:1,Plafond:107d,Rotation:[180f,0f]}"}, "a03_veilleur_dort", 60},
			{390, new String[]{VIDE, "fill -4 107 4 5 107 12 minecraft:air", pose("pleureuse", 0.5, 7, "")}, "a04_pleureuse", 60},
			{480, new String[]{VIDE, pose("premier_ne", 0.5, 12, "")}, "a05_premier_ne", 60},
			{570, new String[]{VIDE, pose("premier_ne", 0.5, 14, ",ForgeData:{lemope_boss_phase2:1b,lemope_boss_intro:1b}")}, "a06_premier_ne_dechaine", 40, 120},
			{720, combat("rampant", 8), "b01_rampant", 40, 70, 100},
			{840, combat("veilleur", 9), "b02_veilleur", 60, 130, 190, 220, 240, 280},
			{1140, combat("pleureuse", 9), "b03_pleureuse", 50, 90, 130, 170, 230},
			{1390, combat("premier_ne", 15), "b04_premier_ne", 60, 100, 160, 200, 260},
	};

	private static String seigneur(String type, double x, double z) {
		return "summon lemopemodv2:seigneur_" + type + " " + x + " 100 " + z + " {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]}";
	}

	private static String[] duel(String type) {
		return new String[]{VIDE, "summon lemopemodv2:seigneur_" + type + " 0.5 100 8", GOLEMS[0]};
	}

	private static final Object[][] ETAPES_SEIGNEURS = {ETAPES[0],
			{120, new String[]{VIDE, seigneur("maitre", 0.5, 6), seigneur("duc", 3, 7), seigneur("comte", -2, 7), seigneur("vicomte", 5, 8), seigneur("marquise", -4, 8)}, "a01_cour", 60},
			{210, new String[]{VIDE, seigneur("maitre", -1, 4), seigneur("duc", 2, 4.5)}, "a02_maitre_duc", 60},
			{300, new String[]{VIDE, seigneur("comte", -2, 4), seigneur("vicomte", 0.5, 3.5), seigneur("marquise", 3, 4)}, "a03_trois", 60},
			{PARLER, new String[]{VIDE, "summon lemopemodv2:seigneur_marquise 0.5 100 3.5 {Rotation:[180f,0f]}", "summon lemopemodv2:exsangue_rampant 4 100 9"}, "a04_salut", 68, 78, 88},
			{510, duel("maitre"), "b01_maitre", 60, 90, 120, 150, 180, 210, 240, 270, 300},
			{830, duel("duc"), "b02_duc", 60, 90, 120, 150, 180, 210},
			{1060, duel("comte"), "b03_comte", 60, 90, 120, 150, 180, 210},
			{1290, duel("vicomte"), "b04_vicomte", 60, 90, 120, 150, 180, 210},
			{1520, duel("marquise"), "b05_marquise", 60, 90, 120, 150, 180, 210},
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
		mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
		if (seigneurs && tic == PARLER + 50)
			for (SeigneurEntity v : mc.world.getEntitiesWithinAABB(SeigneurEntity.class, mc.player.getBoundingBox().grow(8)))
				mc.playerController.interactWithEntity(mc.player, v, Hand.MAIN_HAND);
		for (Object[] et : seigneurs ? ETAPES_SEIGNEURS : ETAPES) {
			int t = (Integer) et[0];
			if (tic == t) {
				if (mc.currentScreen != null && !(mc.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen))
					mc.displayGuiScreen(null);
				for (String c : (String[]) et[1])
					EssaiVisuel.cmd(s, c);
				EssaiVisuel.log("exsangues etape " + t);
			}
			for (int i = 3; i < et.length; i++)
				if (tic == t + (Integer) et[i]) {
					mc.gameSettings.hideGUI = !seigneurs || t != PARLER;
					mc.getToastGui().clear();
					EssaiVisuel.capture(mc, et[2] + "_" + (i - 3) / 3 + "_" + (char) ('a' + (i - 3) % 3));
				}
		}
		if (tic == (seigneurs ? 1750 : 1680)) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
