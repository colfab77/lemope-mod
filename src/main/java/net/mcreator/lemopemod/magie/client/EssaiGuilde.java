package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

/**
 * Essai visuel de la Grande Guilde (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=guilde, sur GitHub) :
 * voyage vers la guilde, captures de la salle, du tableau des quetes, de la carte, puis de la cite et de ses frontieres.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiGuilde {
	private EssaiGuilde() {
	}

	private static int tic = -1;

	/** Chaque etape : au tic donne, des commandes, puis une capture (ou rien). */
	private static final Object[][] ETAPES = {
			{20, new String[]{"gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamemode survival @a", "effect give @a minecraft:resistance 9999 10 true",
					"execute as @a run guilde aller"}, null},
			{120, new String[]{"execute as @a at @s run tp @s 0.5 65 8.5 180 8"}, "g01_salle_entree"},
			{160, new String[]{"execute as @a at @s run tp @s 0.5 65 -2.5 180 8"}, "g02_comptoir"},
			{180, new String[]{"execute as @a at @s run tp @s 0.5 65.3 -4.3 180 8"}, "g02b_maitresse"},
			{200, new String[]{"execute as @a at @s run tp @s -6.5 65.5 0.5 90 5"}, "g03_tableau_mur"},
			{240, new String[]{"execute as @a at @s run tp @s 7.5 66.5 8.5 135 10"}, "g04_tables"},
			{280, new String[]{"gamemode spectator @a", "execute as @a at @s run tp @s 0.5 82 40.5 180 18"}, "g05_exterieur"},
			{320, new String[]{"gamemode survival @a", "execute as @a at @s run tp @s -8.5 65 0.5 90 0", "execute as @a run guilde tableau"}, "g06_tableau_ecran"},
			{360, new String[]{"execute as @a run guilde carte"}, "g07_carte"},
			{400, new String[]{"execute as @a run guilde aller", "execute as @a run guilde points 70"}, null},
			{460, new String[]{"execute as @a run guilde carte"}, "g08_carte_rang_e"},
			{500, new String[]{"gamemode creative @a", "fill -3 99 -3 3 99 3 minecraft:grass_block", "setblock 0 100 0 lemopemodv2:hotel_de_ville",
					"execute as @a at @s run tp @s 0.5 100 3.5 180 20", "give @a lemopemodv2:piece_or 3", "execute as @a run guilde cite 0 100 0"}, "g09_cite_ecran"},
			{560, new String[]{"execute as @a at @s run tp @s 0.5 100 3.5 180 25"}, "g10_hotel_de_ville"},
			{580, new String[]{"execute as @a at @s run tp @s 0.5 101 5.5 180 20"}, "g10b_veloria"},
			{600, new String[]{"gamemode spectator @a", "execute as @a at @s run tp @s 26.5 101 26.5 -45 10", "execute as @a run guilde frontieres"}, "g11_frontieres"},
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
				EssaiVisuel.log("guilde etape " + t);
			}
			if (et[2] != null && tic == t + 30) {
				mc.gameSettings.hideGUI = false;
				EssaiVisuel.capture(mc, et[2] + "_a");
			}
		}
		if (tic == 680) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
