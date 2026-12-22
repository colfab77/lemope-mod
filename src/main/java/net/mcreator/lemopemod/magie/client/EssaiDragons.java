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

import net.mcreator.lemopemod.legendes.DragonFeu;

import java.util.function.Consumer;

/**
 * Essai visuel des dragons a pattes et des grands serpents (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=dragons, sur GitHub) :
 * chacun au repos, son pouvoir, sa frappe, monte avec sa selle, puis les cinq serpents, et le dragon de terre qui creuse.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiDragons {
	private EssaiDragons() {
	}

	private static final String[] DRAGONS = {"dragon_sombrevol", "chuchoteur_ombres", "dragon_terre", "dragon_lumiere", "dragon_fleur", "tarasque", "dragon_nuit", "dragon_long", "dragon_lent", "phenix", "dragonnet",
			"cocatrix"};
	private static final String[] SERPENTS = {"serpent_sonnette", "serpent_plumes", "basilic", "serpent_glace", "serpent_collerette"};
	private static final int PAS = 280, DEBUT = 120, FIN_DRAGONS = DEBUT + PAS * DRAGONS.length, FIN_SERPENTS = FIN_DRAGONS + 80 * 5,
			FIN = FIN_SERPENTS + 260;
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

	private static void dragon(IntegratedServer s, Consumer<DragonFeu> fait) {
		s.execute(() -> {
			for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
				for (DragonFeu d : j.world.getEntitiesWithinAABB(DragonFeu.class, j.getBoundingBox().grow(40)))
					fait.accept(d);
		});
	}

	/** Selle, apprivoise et monte : par le meme chemin qu'un joueur (clic avec une selle, puis main vide). */
	private static void monter(IntegratedServer s) {
		s.execute(() -> {
			for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
				for (DragonFeu d : j.world.getEntitiesWithinAABB(DragonFeu.class, j.getBoundingBox().grow(40))) {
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
				dragon(s, DragonFeu::souffler);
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
		if (tic >= FIN_DRAGONS && tic < FIN_SERPENTS) {
			String nom = SERPENTS[(tic - FIN_DRAGONS) / 80];
			int t = (tic - FIN_DRAGONS) % 80;
			mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
			if (t == 0)
				cmds(s, "kill @e[type=!minecraft:player]", "tp @a 0.5 101 0.5 0 5", "summon lemopemodv2:" + nom + " 0.5 100 11 {NoAI:1b,Rotation:[215f,0f]}");
			if (t == 45)
				capture(mc, nom);
		}
		if (tic >= FIN_SERPENTS)
			creuser(mc, s, tic - FIN_SERPENTS);
		if (tic == FIN) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}

	/** Le cavalier avance vers un mur de pierre, pioche en main : le dragon de terre doit y ouvrir un tunnel. */
	private static void creuser(Minecraft mc, IntegratedServer s, int t) {
		if (t == 0)
			cmds(s, "kill @e[type=!minecraft:player]", "fill -8 100 8 8 112 30 minecraft:stone", "fill -8 102 14 8 102 14 minecraft:iron_ore", "tp @a 0.5 101 0.5 0 5",
					"summon lemopemodv2:dragon_terre 0.5 100 1");
		if (t == 20)
			monter(s);
		if (t == 40)
			cmds(s, "replaceitem entity @a weapon.mainhand minecraft:diamond_pickaxe");
		if (t == 60) {
			mc.player.rotationYaw = 0;
			mc.player.rotationPitch = 5;
		}
		if (t >= 60 && t < 220)
			mc.gameSettings.keyBindForward.setPressed(true);
		if (t == 220) {
			mc.gameSettings.keyBindForward.setPressed(false);
			s.execute(() -> {
				for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
					EssaiVisuel.log("tunnel : cavalier en z " + j.getPosZ() + ", fer " + j.inventory.count(Items.IRON_ORE) + ", usure " + j.getHeldItemMainhand().getDamage());
			});
			cmds(s, "gamemode spectator @a", "tp @a 0.5 104 -4 0 10");
		}
		mc.gameSettings.setPointOfView(t >= 215 ? PointOfView.FIRST_PERSON : PointOfView.THIRD_PERSON_BACK);
		if (t == 250)
			capture(mc, "dragon_terre_tunnel");
	}
}
