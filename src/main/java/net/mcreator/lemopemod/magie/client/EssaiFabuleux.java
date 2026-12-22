package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

/** Essai visuel du griffon, du loup-garou, du minotaure et de la mimique (seulement avec -Dlemope.essai.sorts=fabuleux, sur GitHub). */
@OnlyIn(Dist.CLIENT)
public final class EssaiFabuleux {
	private EssaiFabuleux() {
	}

	private static int tic = -1;
	private static final String VIDE = "kill @e[type=!minecraft:player]";

	private static final String VUE = "tp @a 0.5 101 -1.5 0 5";

	private static String place(double x, double y, double z, int yaw, int pitch, String type, String nbt) {
		return "summon lemopemodv2:" + type + " " + x + " " + y + " " + z + " {NoAI:1b,PersistenceRequired:1b,Rotation:[" + yaw + "f," + pitch + "f]" + nbt + "}";
	}

	private static String robe(String type, double x, double z, int r) {
		return place(x, 100, z, 215, 0, type, ",Robe:" + r + "b");
	}

	/** Chaque etape : au tic donne, des commandes, puis une capture 40 tics plus tard. */
	private static final Object[][] ETAPES = {
			{20, new String[]{"gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
					"gamerule doWeatherCycle false", "gamemode creative @a", "time set 6000", "weather clear", "fill -40 95 -8 40 95 40 minecraft:stone", "fill -40 96 -8 40 99 40 minecraft:grass_block",
					VUE}, null},
			{120, new String[]{VIDE, place(0.5, 100, 8, 215, 0, "griffon", ",Selle:1b")}, "f01_griffon_selle"},
			{180, new String[]{VIDE, place(-7, 100, 13, 215, 0, "griffon", ""), place(-2, 100, 13, 215, 0, "griffon", ",Pelage:9b"), place(3, 100, 13, 215, 0, "griffon", ",Pelage:15b"),
					place(8, 100, 13, 215, 0, "griffon", ",Pelage:19b")}, "f02_griffon_plumages"},
			{240, new String[]{VIDE, place(0.5, 106, 16, 215, 0, "griffon", ",Selle:1b,Vole:1b")}, "f03_griffon_vol"},
			{360, new String[]{VIDE, robe("loup_garou", -6, 9, 0), robe("loup_garou", -2, 9, 1), robe("loup_garou", 2, 9, 2), robe("loup_garou", 6, 9, 3)}, "f04_loups_garous"},
			{420, new String[]{VIDE, robe("bucheron", -1.5, 3.5, 1), robe("bucheron", 0.5, 3.5, 0), robe("bucheron", 2.5, 3.5, 3)}, "f05_bucherons"},
			// la pleine lune : le vrai bucheron tremble, puis se transforme
			{480, new String[]{VIDE, "time set 18000", "effect give @a minecraft:night_vision 999 0 true", "summon lemopemodv2:bucheron 0.5 100 6 {Rotation:[180f,0f]}"}, null},
			{520, new String[]{}, "f06_bucheron_peur"},
			{580, new String[]{}, "f07_transformation"},
			{620, new String[]{"gamemode survival @a", "effect give @a minecraft:resistance 60 4 true"}, "f08_loup_attaque"},
			{655, new String[]{}, "f09_loup_attaque"},
			{720, new String[]{"gamemode creative @a", "time set 6000", VIDE, VUE, robe("minotaure", -7, 12, 0), robe("minotaure", -2, 12, 1), robe("minotaure", 3, 12, 2), robe("minotaure", 8, 12, 3)}, "f10_minotaures"},
			{780, new String[]{VIDE, VUE, "gamemode survival @a", "summon lemopemodv2:minotaure 0.5 100 14 {Rotation:[180f,0f]}"}, null},
			{800, new String[]{}, "f11_minotaure_cri"},
			{825, new String[]{}, "f12_minotaure_combat"},
			{845, new String[]{}, "f13_minotaure_combat"},
			{870, new String[]{}, "f14_minotaure_combat"},
			{895, new String[]{}, "f15_minotaure_combat"},
			{960, new String[]{"gamemode creative @a", VIDE, VUE, "setblock -2 100 4 minecraft:chest[facing=north]", place(0.5, 100, 4.5, 180, 0, "mimique", ",Robe:0b"),
					place(2.5, 100, 4.5, 180, 0, "mimique", ",Robe:1b"), place(4.5, 100, 4.5, 180, 0, "mimique", ",Robe:2b"), place(-3.5, 100, 4.5, 180, 0, "mimique", ",Robe:3b")}, "f16_mimiques_endormies"},
			{1020, new String[]{VIDE, "gamemode survival @a", "summon lemopemodv2:mimique 0.5 100 3.5 {Rotation:[180f,0f]}"}, null},
			{1040, new String[]{"effect give @e[type=lemopemodv2:mimique] minecraft:instant_damage 1 0"}, null},
			{1015, new String[]{}, "f17_mimique_reveil"},
			{1035, new String[]{}, "f18_mimique_mord"},
			{1060, new String[]{}, "f19_mimique_mord"},
			{1130, new String[]{"gamemode creative @a", VIDE, VUE, place(0.5, 100, 8, 215, 0, "griffon", ",Selle:1b"), place(-6, 100, 9, 215, 0, "minotaure", ""), place(6, 100, 9, 215, 0, "loup_garou", "")}, null},
			{1160, new String[]{"effect give @e[type=!minecraft:player] minecraft:instant_damage 1 9", "kill @e[type=!minecraft:player]"}, null},
			{1142, new String[]{}, "f20_morts"},
			// sur le dos du griffon, vu de derriere
			{1230, new String[]{VIDE, VUE, "summon lemopemodv2:griffon 0.5 100 3 {Selle:1b,Mode:2b,Rotation:[0f,0f]}"}, null},
			{1250, new String[]{"@monter"}, "f21_griffon_monte"},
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
		mc.gameSettings.setPointOfView(tic > 1250 ? PointOfView.THIRD_PERSON_BACK : PointOfView.FIRST_PERSON);
		for (Object[] et : ETAPES) {
			int t = (Integer) et[0];
			if (tic == t) {
				if (mc.currentScreen != null && !(mc.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen))
					mc.displayGuiScreen(null);
				for (String c : (String[]) et[1]) {
					if (c.equals("@monter"))
						s.execute(() -> monter(s));
					else
						EssaiVisuel.cmd(s, c);
				}
				EssaiVisuel.log("fabuleux etape " + t);
			}
			if (et[2] != null && tic == t + 40) {
				mc.gameSettings.hideGUI = true;
				mc.getToastGui().clear();
				EssaiVisuel.capture(mc, et[2] + "_a");
			}
		}
		if (tic == 1340) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}

	private static void monter(IntegratedServer s) {
		for (net.minecraft.entity.player.ServerPlayerEntity j : s.getPlayerList().getPlayers())
			for (net.mcreator.lemopemod.fabuleux.GriffonEntity g : j.world.getEntitiesWithinAABB(net.mcreator.lemopemod.fabuleux.GriffonEntity.class, j.getBoundingBox().grow(12))) {
				g.setTamedBy(j);
				j.startRiding(g, true);
			}
	}
}
