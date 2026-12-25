package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.Hand;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.serpent.GrandSerpentEntity;

import java.util.function.BiConsumer;

/**
 * Essai visuel des grands serpents montes (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=serpents, sur GitHub) :
 * selle, monte, vu de dos, de face et par les yeux du cavalier, puis son pouvoir et sa capacite pendant qu'il avance.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiSerpents {
	private EssaiSerpents() {
	}

	private static final String[] SERPENTS = {"serpent_sonnette", "serpent_plumes", "basilic", "serpent_glace", "serpent_collerette"};
	private static final int PAS = 420, DEBUT = 120, FIN = DEBUT + PAS * SERPENTS.length;
	private static int tic = -1;

	private static void cmds(IntegratedServer s, String... l) {
		for (String c : l)
			EssaiVisuel.cmd(s, c);
	}

	private static void capture(Minecraft mc, String nom) {
		mc.gameSettings.hideGUI = true;
		mc.getToastGui().clear();
		EssaiVisuel.capture(mc, nom + "_a");
	}

	private static void serpent(IntegratedServer s, BiConsumer<ServerPlayerEntity, GrandSerpentEntity> fait) {
		s.execute(() -> {
			for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
				for (GrandSerpentEntity g : j.world.getEntitiesWithinAABB(GrandSerpentEntity.class, j.getBoundingBox().grow(20)))
					if (g.getEtat() != 5)
						fait.accept(j, g);
		});
	}

	private static void etat(IntegratedServer s, String quand) {
		serpent(s, (j, g) -> EssaiVisuel.log(quand + " " + g.espece.nom + " : monte " + g.isBeingRidden() + ", etat " + g.getEtat() + ", position "
				+ g.getPositionVec() + ", vie " + g.getHealth()));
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
					"gamerule doWeatherCycle false", "gamemode creative @a", "time set 6000", "weather clear", "tp @a 0.5 101 0.5 0 0");
		if (tic >= DEBUT && tic < FIN)
			essai(mc, s, SERPENTS[(tic - DEBUT) / PAS], (tic - DEBUT) % PAS);
		if (tic == FIN) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}

	private static void essai(Minecraft mc, IntegratedServer s, String nom, int t) {
		boolean vole = nom.equals("serpent_plumes"), glace = nom.equals("serpent_glace"), basilic = nom.equals("basilic");
		if (t == 0) {
			cmds(s, "kill @e[type=!minecraft:player]", "fill -14 97 -20 14 98 60 minecraft:stone", "fill -14 99 -20 14 99 60 minecraft:sand",
					"fill -14 100 -20 14 110 10 minecraft:air", "fill -14 100 11 14 110 60 minecraft:air", "tp @a 0.5 101 0.5 0 0",
					"summon lemopemodv2:" + nom + " 0.5 100 3");
			// le serpent des glaces part d'un bord : du vide, puis de la lave pour celui a collerette ; un mur pour le basilic
			if (glace)
				cmds(s, "fill -14 97 12 14 99 60 minecraft:air");
			if (nom.equals("serpent_collerette"))
				cmds(s, "fill -14 99 12 14 99 60 minecraft:lava");
			if (basilic)
				cmds(s, "fill -14 100 30 14 110 34 minecraft:stone");
		}
		if (t == 20)
			serpent(s, (j, g) -> {
				g.setTamedBy(j);
				j.setHeldItem(Hand.MAIN_HAND, new ItemStack(Items.SADDLE));
				g.func_230254_b_(j, Hand.MAIN_HAND);
				j.setHeldItem(Hand.MAIN_HAND, ItemStack.EMPTY);
				g.func_230254_b_(j, Hand.MAIN_HAND);
			});
		if (t > 20 && t < 60) {
			mc.player.rotationYaw = 0;
			mc.player.rotationPitch = 8;
		}
		if (t == 55)
			etat(s, "monte");
		mc.gameSettings.setPointOfView(t < 70 ? PointOfView.THIRD_PERSON_BACK : t < 85 ? PointOfView.THIRD_PERSON_FRONT : t < 130 ? PointOfView.FIRST_PERSON : PointOfView.THIRD_PERSON_BACK);
		if (t == 65)
			capture(mc, nom + "_1_dos");
		if (t == 80)
			capture(mc, nom + "_2_face");
		if (t == 95)
			capture(mc, nom + "_3_yeux");
		if (t == 99)
			etat(s, "immobile");
		if (t == 100) {
			cmds(s, "summon minecraft:zombie 2 100 12 {NoAI:1b,Health:20f}", "summon minecraft:zombie -2 100 11 {NoAI:1b,Health:20f}");
			mc.player.rotationPitch = 20;
		}
		if (t == 105)
			serpent(s, (j, g) -> g.pouvoirMonte());
		if (t == 128)
			capture(mc, nom + "_4_pouvoir");
		if (t == 150 && vole)
			mc.gameSettings.keyBindJump.setPressed(true);
		if (t == 195)
			mc.gameSettings.keyBindJump.setPressed(false);
		if (t == 150)
			mc.player.rotationPitch = glace ? -20 : 5;
		if (t == 200) {
			if (vole || basilic)
				cmds(s, "summon minecraft:husk 3 100 6 {Health:20f}", "summon minecraft:husk -3 100 6 {Health:20f}");
			serpent(s, (j, g) -> g.capaciteMonte(j));
		}
		if (t == 215 && !vole)
			mc.gameSettings.keyBindForward.setPressed(true);
		if (t == 222)
			capture(mc, nom + "_5_capacite");
		if (t == 250) {
			capture(mc, nom + "_6_capacite");
			etat(s, "capacite");
		}
		if (t == 262 && nom.equals("serpent_sonnette"))
			serpent(s, (j, g) -> g.capaciteMonte(j));
		if (t == 268)
			capture(mc, nom + "_7_suite");
		if (t == 290)
			mc.gameSettings.keyBindForward.setPressed(false);
		if (t == 300) {
			etat(s, "fin");
			capture(mc, nom + "_8_fin");
		}
		if (t == 330)
			serpent(s, (j, g) -> j.stopRiding());
	}
}
