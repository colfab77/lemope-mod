package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

/**
 * Essai visuel des grandes betes (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=betes, sur GitHub) :
 * chacune au repos, puis au combat ; l'hippo s'enfouit et jaillit.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiBetes {
	private EssaiBetes() {
	}

	private static int tic = -1;
	private static final String VIDE = "kill @e[type=!minecraft:player]";

	private static String pose(String type, double x, double z) {
		return "summon lemopemodv2:" + type + " " + x + " 100 " + z + " {NoAI:1b,PersistenceRequired:1b,Rotation:[215f,0f]}";
	}

	private static String place(double x, double y, double z, int yaw, int pitch) {
		return "tp @a " + x + " " + y + " " + z + " " + yaw + " " + pitch;
	}

	/** Chaque etape : au tic donne, des commandes, puis une capture 40 tics plus tard. */
	private static final Object[][] ETAPES = {
			{20, new String[]{"gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
					"gamerule doWeatherCycle false", "gamemode creative @a", "time set 6000", "weather clear", "fill -40 95 -8 40 95 40 minecraft:stone", "fill -40 96 -8 40 99 40 minecraft:sand",
					place(0.5, 101, -1.5, 0, 5)}, null},
			{120, new String[]{VIDE, pose("louplicorn", 0.5, 6)}, "b01_loup"},
			{180, new String[]{VIDE, pose("louplicorn", -6, 11), pose("louplicorn", -2, 11), pose("louplicorn", 2, 11), pose("louplicorn", 6, 11), pose("louplicorn", 10, 11)}, "b02_pelages"},
			{240, new String[]{VIDE, pose("volf", 0.5, 13)}, "b03_volf"},
			{300, new String[]{VIDE, "time set 18000", pose("volf", 0.5, 13)}, "b04_volf_nuit"},
			{360, new String[]{VIDE, "time set 6000", pose("abominotouffeb", -2.5, 6), pose("abominotouffea", 2.5, 6), pose("abominotouffepet", 0.2, 4)}, "b05_abominotouffe"},
			{420, new String[]{VIDE, pose("hippodesable", 0.5, 10)}, "b06_hippo"},
			{480, new String[]{VIDE, "summon lemopemodv2:hippodesable 0.5 100 10 {Rotation:[215f,0f]}"}, null},
			{680, new String[]{}, "b07_hippo_enfoui"},
			{724, new String[]{"effect give @e[type=lemopemodv2:hippodesable] minecraft:instant_damage 1 0"}, null},
			{692, new String[]{}, "b08_hippo_jaillit"},
			{780, new String[]{VIDE, "summon lemopemodv2:louplicorn 0.5 100 9", "summon minecraft:iron_golem 0.5 100 13"}, null},
			{785, new String[]{"effect give @e[type=minecraft:iron_golem] minecraft:resistance 60 4 true", "effect give @e[type=lemopemodv2:louplicorn] minecraft:resistance 60 4 true"}, "b09_loup_combat"},
			{860, new String[]{VIDE, pose("polarpuffle", -6, 9), pose("escargotpolaire", 0.5, 8), "fill 4 100 7 9 100 12 minecraft:ice"}, "b10_puffle_escargot"},
			{920, new String[]{VIDE, place(0.5, 101, -1.5, 0, -25), "summon lemopemodv2:cigogne_phenix 0.5 150 70 {NoAI:1b,Rotation:[215f,0f]}"}, "b11_cigogne"},
			// le yeti cyclope : pose, quatre pelages, guet (vrai joueur en survie au loin), puis il attaque le joueur
			{980, new String[]{VIDE, place(0.5, 101, -1.5, 0, 5), pose("yeti_corne", 0.5, 7)}, "b12_yeti"},
			{1040, new String[]{VIDE, pose("yeti_corne", -8, 12), pose("yeti_corne", -4, 12), pose("yeti_corne", 0, 12), pose("yeti_corne", 4, 12), pose("yeti_corne", 8, 12)}, "b13_yeti_pelages"},
			{1100, new String[]{VIDE, "gamemode survival @a", "effect give @a minecraft:resistance 60 4 true", "summon lemopemodv2:yeti_corne 0.5 100 13 {Rotation:[180f,0f]}"}, "b14_yeti_guet"},
			// le joueur en survie, tout pres : il hurle, griffe, puis saisit
			{1170, new String[]{VIDE, "gamemode survival @a", place(0.5, 101, 0.5, 0, -10), "summon lemopemodv2:yeti_corne 0.5 100 6 {Rotation:[180f,0f]}"}, null},
			{1150, new String[]{}, "b15_yeti_cri"},
			{1180, new String[]{}, "b16_yeti_attaque1"},
			{1195, new String[]{}, "b17_yeti_attaque2"},
			{1210, new String[]{}, "b18_yeti_attaque3"},
			{1225, new String[]{}, "b19_yeti_attaque4"},
			{1240, new String[]{}, "b20_yeti_attaque5"},
			{1255, new String[]{}, "b21_yeti_apres_jet"},
			{1330, new String[]{"gamemode creative @a", VIDE, place(0.5, 101, -1.5, 0, 5), pose("yeti_corne", 0.5, 8)}, null},
			{1360, new String[]{"effect give @e[type=lemopemodv2:yeti_corne] minecraft:instant_damage 1 9"}, null},
			{1335, new String[]{}, "b22_yeti_mort"},
			// le pingouin nage de profil derriere une vitre, porte un cadeau, puis peche pour de vrai ; un kobold sur un loup a corne
			{1390, new String[]{VIDE, "fill -5 100 5 6 103 10 minecraft:glass", "fill -4 100 6 5 103 9 minecraft:water",
					"summon lemopemodv2:pinguin 0.5 101 7.5 {NoAI:1b,Rotation:[90f,0f]}"}, "b23_pingouin_nage"},
			{1440, new String[]{VIDE, "summon minecraft:cod -3 101 7.5", "summon minecraft:cod -3 102 8", "summon lemopemodv2:pinguin 4 101 7.5 {Faim:0}"}, "b24_pingouin_peche"},
			{1500, new String[]{VIDE, "fill -5 100 5 6 103 10 minecraft:air",
					"summon lemopemodv2:pinguin -2 100 5 {NoAI:1b,Rotation:[215f,0f],HandItems:[{id:\"minecraft:cod\",Count:1b},{}]}",
					"summon lemopemodv2:louplicorn 3 100 8 {NoAI:1b,Rotation:[215f,0f],Passengers:[{id:\"lemopemodv2:kobold_chasseur\",NoAI:1b,Rotation:[215f,0f]}]}"}, "b25_cadeau_kobold"},
			{1560, new String[]{VIDE, "gamemode creative @a", place(0.5, 101, -1.5, 0, 5), "summon lemopemodv2:abominotouffeb 0.5 100 7 {NoAI:1b,Rotation:[215f,0f],Passengers:[{id:\"minecraft:zombie\",NoAI:1b,Rotation:[215f,0f]}]}"}, "b26_abominotouffe_monte"},
			// le yack de givre : avec sa toison, tondu et petit ; puis le grand bluff devant un joueur en survie, et la fuite
			{1620, new String[]{VIDE, pose("yack", 0.5, 8)}, "b27_yack"},
			{1680, new String[]{VIDE, "summon lemopemodv2:yack -3 100 9 {NoAI:1b,Tondu:1b,Rotation:[215f,0f]}", "summon lemopemodv2:yack 4 100 7 {NoAI:1b,Age:-24000,Rotation:[215f,0f]}"}, "b28_yack_tondu_petit"},
			{1740, new String[]{VIDE, "gamemode survival @a", "summon lemopemodv2:yack 0.5 100 7 {Rotation:[180f,0f]}"}, null},
			{1725, new String[]{}, "b29_yack_bluff1"},
			{1740, new String[]{}, "b30_yack_bluff2"},
			{1800, new String[]{}, "b31_yack_fuite"},
			// un loup a corne sauvage devant un joueur en survie : le jour il l'ignore, la nuit il l'attaque
			{1860, new String[]{VIDE, "gamemode survival @a", "time set 6000", "effect clear @a", "effect give @a minecraft:instant_health 1 9", place(0.5, 101, -1.5, 0, 5), "summon lemopemodv2:louplicorn 0.5 100 7 {Rotation:[180f,0f]}"}, null},
			{1960, new String[]{}, "b32_loup_jour"},
			{2010, new String[]{VIDE, "time set 18000", "effect give @a minecraft:night_vision 60 0 true", "summon lemopemodv2:louplicorn 0.5 100 7 {Rotation:[180f,0f]}"}, "b33_loup_nuit"},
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
		for (Object[] et : ETAPES) {
			int t = (Integer) et[0];
			if (tic == t) {
				if (mc.currentScreen != null && !(mc.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen))
					mc.displayGuiScreen(null);
				for (String c : (String[]) et[1])
					EssaiVisuel.cmd(s, c);
				EssaiVisuel.log("betes etape " + t);
			}
			if (et[2] != null && tic == t + 40) {
				mc.gameSettings.hideGUI = true;
				mc.getToastGui().clear();
				EssaiVisuel.capture(mc, et[2] + "_a");
			}
		}
		if (tic == 2080) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
