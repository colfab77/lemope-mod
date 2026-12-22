package net.mcreator.lemopemod.chevalier.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.entity.ChevalierbossEntity;
import net.mcreator.lemopemod.chevalier.AnimChevalier;

/** Essai visuel des chevaliers corrompus (-Dlemope.essai=1 -Dlemope.essai.sorts=chevaliers, sur GitHub) : mobs, armures, armes en main. */
@OnlyIn(Dist.CLIENT)
public final class EssaiChevaliers {
	private static final String[] MOBS = {"soldierknightfauchard", "soldierknighthammer", "soldierknightsword", "chevalierboss"};
	private static final String[] ARMURES = {"armure_faucheur", "armure_briseur", "armure_porte_serment", "armure_maudit", "armureguerriernecomancien"};
	private static final String[] ARMES = {"fauchard", "knighthammerdroned", "knightsworddroned", "parjure"};
	private static final byte[] COUPS = {AnimChevalier.CHARGE, AnimChevalier.ECRASE, AnimChevalier.GRIFFE, AnimChevalier.RAGE};
	private static int tic = -1;

	private EssaiChevaliers() {
	}

	private static void c(IntegratedServer s, String... l) {
		for (String x : l)
			EssaiVisuel.cmd(s, x);
	}

	private static void porter(IntegratedServer s, String qui, String armure) {
		String[] place = {"head", "chest", "legs", "feet"}, suffixe = {"helmet", "chestplate", "leggings", "boots"};
		for (int i = 0; i < 4; i++)
			c(s, "replaceitem entity " + qui + " armor." + place[i] + " lemopemodv2:" + armure + "_" + suffixe[i]);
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
		mc.getToastGui().clear();
		if (tic == 20) {
			c(s, "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule sendCommandFeedback false", "gamerule announceAdvancements false",
					"time set 2000", "weather clear", "gamemode creative @a", "fill -24 99 -24 24 99 24 minecraft:stone_bricks",
					"fill -24 100 -24 24 109 24 minecraft:air", "tp @a 0 100 0 0 0", "kill @e[type=!minecraft:player]");
			mc.gameSettings.hideGUI = true;
			for (int i = 0; i < 4; i++)
				c(s, "summon lemopemodv2:" + MOBS[i] + " " + (i == 3 ? -3.8 : 4.2 - i * 2.3) + " 100 5.2 {NoAI:1b,Tags:[\"vu\"],Rotation:[180f,0f]}");
			// le boss appelle ses suivants : on ne garde que les quatre mobs de la photo
			c(s, "kill @e[type=!minecraft:player,tag=!vu]");
		}
		if (tic == 60)
			EssaiVisuel.capture(mc, "c1_mobs_a");
		if (tic == 62)
			c(s, "kill @e[tag=vu]");
		if (tic == 74)
			EssaiVisuel.capture(mc, "c2_chute_a");
		if (tic == 106)
			EssaiVisuel.capture(mc, "c3_aterre_a");
		if (tic == 130) {
			c(s, "summon lemopemodv2:chevalierboss 0 100 7 {NoAI:1b,Tags:[\"vu\"],Rotation:[140f,0f]}", "kill @e[type=!minecraft:player,tag=!vu]");
		}
		for (int k = 0; k < 4; k++) {
			final byte coup = COUPS[k];
			if (tic == 160 + k * 45)
				s.execute(() -> s.getPlayerList().getPlayers().get(0).world
						.getEntitiesWithinAABB(ChevalierbossEntity.CustomEntity.class, s.getPlayerList().getPlayers().get(0).getBoundingBox().grow(20))
						.forEach((LivingEntity b) -> b.world.setEntityState(b, coup)));
			if (tic == 160 + k * 45 + (k == 1 ? 21 : 12))
				EssaiVisuel.capture(mc, "d" + k + "_boss_a");
		}
		if (tic == 345) {
			c(s, "kill @e[type=!minecraft:player]");
			for (int i = 0; i < 5; i++) {
				c(s, "summon minecraft:armor_stand " + (4 - i * 2) + " 100 4.2 {ShowArms:1b,Tags:[\"a" + i + "\"],Rotation:[180f,0f]}");
				porter(s, "@e[tag=a" + i + "]", ARMURES[i]);
				if (i < 4)
					c(s, "replaceitem entity @e[tag=a" + i + "] weapon.mainhand lemopemodv2:" + ARMES[i]);
				if (i == 2)
					c(s, "replaceitem entity @e[tag=a2] weapon.offhand lemopemodv2:ecu_serment");
			}
		}
		if (tic == 400)
			EssaiVisuel.capture(mc, "e1_armures_a");
		if (tic == 401)
			c(s, "tp @a 0 100 8.4 180 0");
		if (tic == 425)
			EssaiVisuel.capture(mc, "e2_armures_dos_a");
		if (tic == 430) {
			c(s, "kill @e[type=!minecraft:player]", "tp @a 0 100 0 0 5", "replaceitem entity @a weapon.offhand lemopemodv2:ecu_serment");
			porter(s, "@a", "armure_maudit");
		}
		for (int k = 0; k < 4; k++) {
			int t = 440 + k * 60;
			if (tic == t) {
				c(s, "replaceitem entity @a weapon.mainhand lemopemodv2:" + ARMES[k]);
				if (k < 3)
					porter(s, "@a", ARMURES[k]);
				else
					porter(s, "@a", "armure_maudit");
				mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
				mc.gameSettings.hideGUI = false;
			}
			if (tic == t + 20)
				EssaiVisuel.capture(mc, "f" + k + "_main_a");
			if (tic == t + 21) {
				mc.gameSettings.setPointOfView(PointOfView.THIRD_PERSON_FRONT);
				mc.gameSettings.hideGUI = true;
			}
			if (tic == t + 30)
				EssaiVisuel.capture(mc, "g" + k + "_face_a");
			if (tic == t + 31)
				mc.gameSettings.setPointOfView(PointOfView.THIRD_PERSON_BACK);
			if (tic == t + 40)
				EssaiVisuel.capture(mc, "h" + k + "_dos_a");
		}
		if (tic == 685) {
			c(s, "replaceitem entity @a weapon.mainhand minecraft:air");
			mc.gameSettings.setPointOfView(PointOfView.THIRD_PERSON_FRONT);
		}
		if (tic >= 690 && tic < 740)
			mc.gameSettings.keyBindUseItem.setPressed(true);
		if (tic == 710)
			EssaiVisuel.capture(mc, "i1_garde_a");
		if (tic == 711) {
			mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
			mc.gameSettings.hideGUI = false;
		}
		if (tic == 725)
			EssaiVisuel.capture(mc, "i2_garde_a");
		if (tic == 741) {
			mc.gameSettings.keyBindUseItem.setPressed(false);
			mc.gameSettings.hideGUI = false;
			c(s, "gamemode survival @a", "effect give @a minecraft:resistance 9999 10 true");
			int n = 9;
			for (String a : ARMURES)
				for (String m : new String[]{"helmet", "chestplate", "leggings", "boots"})
					c(s, "replaceitem entity @a inventory." + (n++ - 9) + " lemopemodv2:" + a + "_" + m);
			for (int i = 0; i < 4; i++)
				c(s, "replaceitem entity @a hotbar." + i + " lemopemodv2:" + ARMES[i]);
			c(s, "replaceitem entity @a hotbar.4 lemopemodv2:ecu_serment");
		}
		if (tic == 755)
			mc.displayGuiScreen(new InventoryScreen(mc.player));
		if (tic == 770)
			EssaiVisuel.capture(mc, "j1_inventaire_a");
		if (tic == 790) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
