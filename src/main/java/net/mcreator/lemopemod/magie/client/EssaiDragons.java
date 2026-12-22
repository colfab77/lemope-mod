package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.legendes.DragonPattes;

import java.util.function.Consumer;

/**
 * Essai visuel des dragons a pattes et des grands serpents (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=dragons, sur GitHub) :
 * chacun au repos, son pouvoir, sa frappe, monte avec sa selle, puis les cinq serpents.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiDragons {
	private EssaiDragons() {
	}

	private static final String[] DRAGONS = {"dragon_terre", "dragon_lumiere", "dragon_fleur", "tarasque", "dragon_nuit", "dragon_long", "dragon_lent", "phenix", "dragonnet",
			"cocatrix"};
	private static final String[] SERPENTS = {"serpent_sonnette", "serpent_plumes", "basilic", "serpent_glace", "serpent_collerette"};
	private static final int PAS = 280, DEBUT = 120, FIN_DRAGONS = DEBUT + PAS * DRAGONS.length, FIN = FIN_DRAGONS + 80 * 5 + 40;
	private static int tic = -1;

	/** Les petits se regardent de pres. */
	private static String distance(String nom) {
		return nom.equals("dragonnet") ? "2.4" : nom.equals("cocatrix") ? "4.5" : "13";
	}

	private static void cmds(IntegratedServer s, String... l) {
		for (String c : l)
			EssaiVisuel.cmd(s, c);
	}

	private static void capture(Minecraft mc, String nom) {
		mc.gameSettings.hideGUI = true;
		mc.getToastGui().clear();
		EssaiVisuel.capture(mc, nom + "_a");
	}

	private static void dragon(IntegratedServer s, Consumer<DragonPattes> fait) {
		s.execute(() -> {
			for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
				for (DragonPattes d : j.world.getEntitiesWithinAABB(DragonPattes.class, j.getBoundingBox().grow(40)))
					fait.accept(d);
		});
	}

	/** Selle, apprivoise et monte : par le meme chemin qu'un joueur (clic avec une selle, puis main vide). */
	private static void monter(IntegratedServer s) {
		s.execute(() -> {
			for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
				for (DragonPattes d : j.world.getEntitiesWithinAABB(DragonPattes.class, j.getBoundingBox().grow(40))) {
					d.setTamedBy(j);
					j.setHeldItem(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(Items.SADDLE));
					d.func_230254_b_(j, net.minecraft.util.Hand.MAIN_HAND);
					j.setHeldItem(net.minecraft.util.Hand.MAIN_HAND, ItemStack.EMPTY);
					d.func_230254_b_(j, net.minecraft.util.Hand.MAIN_HAND);
					EssaiVisuel.log(d.nomFamilier() + " : selle " + d.estSelle() + ", monte " + d.isBeingRidden());
				}
		});
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		IntegratedServer s = mc.getIntegratedServer();
		if (mc.player == null || mc.world == null || s == null)
			return;
		tic++;
		if (tic == 20)
			cmds(s, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
					"gamerule doWeatherCycle false", "gamemode creative @a", "time set 6000", "weather clear", "fill -30 99 -30 30 99 30 minecraft:grass_block",
					"tp @a 0.5 101 0.5 0 5");
		if (tic >= DEBUT && tic < FIN_DRAGONS) {
			String nom = DRAGONS[(tic - DEBUT) / PAS];
			int t = (tic - DEBUT) % PAS;
			mc.gameSettings.setPointOfView(t >= 180 ? PointOfView.THIRD_PERSON_BACK : PointOfView.FIRST_PERSON);
			if (t == 0)
				cmds(s, "kill @e[type=!minecraft:player]", "tp @a 0.5 101 0.5 0 5", "summon lemopemodv2:" + nom + " 0.5 100 " + distance(nom) + " {NoAI:1b,Rotation:[215f,0f]}");
			if (t == 40)
				capture(mc, nom + "_1_repos");
			if (t == 45)
				dragon(s, DragonPattes::souffler);
			if (t == 73)
				capture(mc, nom + "_2_pouvoir");
			if (t == 120)
				dragon(s, d -> d.action(2));
			if (t == 135)
				capture(mc, nom + "_3_frappe");
			if (t == 175)
				monter(s);
			if (t == 215)
				capture(mc, nom + "_4_monte");
			if (t == 220)
				dragon(s, d -> d.onKillCommand());
			if (t == 252)
				capture(mc, nom + "_5_mort");
		}
		if (tic >= FIN_DRAGONS && tic < FIN - 40) {
			String nom = SERPENTS[(tic - FIN_DRAGONS) / 80];
			int t = (tic - FIN_DRAGONS) % 80;
			mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
			if (t == 0)
				cmds(s, "kill @e[type=!minecraft:player]", "tp @a 0.5 101 0.5 0 5", "summon lemopemodv2:" + nom + " 0.5 100 11 {NoAI:1b,Rotation:[215f,0f]}");
			if (t == 45)
				capture(mc, nom);
		}
		if (tic == FIN) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
