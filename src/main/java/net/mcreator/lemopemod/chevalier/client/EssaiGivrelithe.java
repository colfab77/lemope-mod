package net.mcreator.lemopemod.chevalier.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.magie.client.EssaiVisuel;

/** Essai visuel de la givrelithe (sorts=givrelithe, sur GitHub) : epee et outils portes, en main et dans l'inventaire, minerai pose. */
@OnlyIn(Dist.CLIENT)
public final class EssaiGivrelithe {
	private static final String[] ARMES = {"sword", "axe", "pickaxe", "shovel", "hoe"};
	private static int tic = -1;

	private EssaiGivrelithe() {
	}

	private static void c(IntegratedServer s, String... l) {
		for (String x : l)
			EssaiVisuel.cmd(s, x);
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
					"fill -24 100 -24 24 109 24 minecraft:air", "tp @a 0 100 0 0 5", "kill @e[type=!minecraft:player]");
			mc.gameSettings.hideGUI = true;
			// devant : les nouvelles ; derriere, en hauteur : les anciennes
			for (int i = 0; i < 5; i++) {
				String arme = "lemopemodv2:givrelithethinks_" + ARMES[i];
				c(s, "summon minecraft:armor_stand " + (4 - i * 2) + " 100 4.2 {ShowArms:1b,Tags:[\"a" + i + "\"],Rotation:[120f,0f]}",
						"replaceitem entity @e[tag=a" + i + "] weapon.mainhand " + arme,
						"setblock " + (4 - i * 2) + " 100 7 minecraft:stone_bricks", "setblock " + (4 - i * 2) + " 101 7 minecraft:stone_bricks",
						"summon minecraft:armor_stand " + (4.5 - i * 2) + " 102 7.5 {ShowArms:1b,Tags:[\"b" + i + "\"],Rotation:[120f,0f]}",
						"replaceitem entity @e[tag=b" + i + "] weapon.mainhand " + arme + "{CustomModelData:1}");
			}
		}
		if (tic == 70)
			EssaiVisuel.capture(mc, "a1_presentoirs_a");
		if (tic == 75)
			c(s, "kill @e[type=!minecraft:player]", "fill -24 100 -24 24 109 24 minecraft:air", "tp @a 0 100 0 0 0");
		for (int k = 0; k < 5; k++) {
			int t = 80 + k * 60;
			if (tic == t) {
				c(s, "replaceitem entity @a weapon.mainhand lemopemodv2:givrelithethinks_" + ARMES[k]);
				mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
				mc.gameSettings.hideGUI = false;
			}
			if (tic == t + 20)
				EssaiVisuel.capture(mc, "b" + k + "_main_a");
			if (tic == t + 21) {
				mc.gameSettings.setPointOfView(PointOfView.THIRD_PERSON_FRONT);
				mc.gameSettings.hideGUI = true;
			}
			if (tic == t + 30)
				EssaiVisuel.capture(mc, "b" + k + "_main_b");
			if (tic == t + 31)
				mc.gameSettings.setPointOfView(PointOfView.THIRD_PERSON_BACK);
			if (tic == t + 40)
				EssaiVisuel.capture(mc, "b" + k + "_main_c");
		}
		if (tic == 385) {
			// le minerai pose dans la pierre, l'objet au sol et dans un cadre
			mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
			c(s, "replaceitem entity @a weapon.mainhand minecraft:air", "fill -3 100 4 3 103 4 minecraft:stone", "setblock 0 101 4 lemopemodv2:givrelithe",
					"setblock 1 101 4 lemopemodv2:givrelithe", "setblock -1 102 4 lemopemodv2:givrelithe", "setblock 2 100 3 lemopemodv2:givrelithe",
					"summon minecraft:item_frame -2 101 3 {Facing:2b,Item:{id:\"lemopemodv2:givrelitheitem\",Count:1b}}",
					"summon minecraft:item 0 100 2.6 {PickupDelay:32767,Item:{id:\"lemopemodv2:givrelitheitem\",Count:1b}}");
		}
		if (tic == 425)
			EssaiVisuel.capture(mc, "c1_minerai_a");
		if (tic == 430) {
			mc.gameSettings.hideGUI = false;
			c(s, "gamemode survival @a", "effect give @a minecraft:resistance 9999 10 true", "replaceitem entity @a hotbar.5 lemopemodv2:givrelitheitem 12",
					"replaceitem entity @a hotbar.6 lemopemodv2:givrelithe 4");
			for (int i = 0; i < 5; i++)
				c(s, "replaceitem entity @a hotbar." + i + " lemopemodv2:givrelithethinks_" + ARMES[i],
						"replaceitem entity @a inventory." + i + " lemopemodv2:givrelithethinks_" + ARMES[i] + "{CustomModelData:1}");
		}
		if (tic == 445)
			mc.displayGuiScreen(new InventoryScreen(mc.player));
		if (tic == 460)
			EssaiVisuel.capture(mc, "d1_inventaire_a");
		if (tic == 465) {
			// la vitesse de la pioche, l'armure complete, puis le clic droit de l'epee
			mc.displayGuiScreen(null);
			mc.gameSettings.hideGUI = true;
			c(s, "gamemode creative @a", "effect clear @a", "fill -24 100 -24 24 109 24 minecraft:air", "kill @e[type=!minecraft:player]", "tp @a 0 100 -6 0 10",
					"replaceitem entity @a weapon.mainhand lemopemodv2:givrelithethinks_pickaxe");
			for (int i = 0; i < 4; i++)
				c(s, "replaceitem entity @a armor." + new String[]{"head", "chest", "legs", "feet"}[i] + " lemopemodv2:givrelithearmure_armor_"
						+ new String[]{"helmet", "chestplate", "leggings", "boots"}[i]);
			for (int i = 0; i < 3; i++)
				c(s, "summon minecraft:zombie 0 100 " + (-2 + i * 2) + " {NoAI:1b,Attributes:[{Name:\"generic.max_health\",Base:100}],Health:100f,"
						+ "ArmorItems:[{},{},{},{id:\"minecraft:iron_helmet\",Count:1b}]}");
			c(s, "summon minecraft:cow 1 100 0 {NoAI:1b}");
		}
		if (tic == 490) {
			for (String b : new String[]{"minecraft:stone", "minecraft:iron_ore", "minecraft:obsidian", "lemopemodv2:givrelithe", "lemopemodv2:minerai_mithril",
					"lemopemodv2:minerai_adamantium"}) {
				net.minecraft.block.BlockState e2 = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation(b))
						.getDefaultState();
				EssaiVisuel.log("pioche " + b + " vitesse " + mc.player.getDigSpeed(e2, mc.player.getPosition()) + " part par tick "
						+ e2.getPlayerRelativeBlockHardness(mc.player, mc.world, mc.player.getPosition()));
			}
			EssaiVisuel.log("armure complete : vie max " + mc.player.getMaxHealth() + ", effets " + mc.player.getActivePotionEffects());
			c(s, "replaceitem entity @a weapon.mainhand lemopemodv2:givrelithethinks_sword");
			// de haut et de cote, pour bien voir la ligne de pics
			c(s, "setblock 1 101 -7 minecraft:stone_bricks", "tp @a 1.5 102 -7.5 10 25");
		}
		if (tic == 505)
			s.execute(() -> {
				net.minecraft.entity.player.ServerPlayerEntity j = s.getPlayerList().getPlayers().get(0);
				j.getHeldItemMainhand().useItemRightClick(j.world, j, net.minecraft.util.Hand.MAIN_HAND);
			});
		if (tic == 511)
			EssaiVisuel.capture(mc, "e1_fracture_a");
		if (tic == 517)
			EssaiVisuel.capture(mc, "e1_fracture_b");
		if (tic == 523)
			EssaiVisuel.capture(mc, "e1_fracture_c");
		if (tic == 530)
			s.execute(() -> s.getPlayerList().getPlayers().get(0).world
					.getEntitiesWithinAABB(net.minecraft.entity.MobEntity.class, s.getPlayerList().getPlayers().get(0).getBoundingBox().grow(20))
					.forEach(m -> EssaiVisuel.log("apres la fracture : " + m.getType().getRegistryName() + " vie " + m.getHealth())));
		if (tic == 575)
			EssaiVisuel.capture(mc, "e2_apres_a");
		// les deux armures d'oricron, sur des presentoirs, portees, puis dans l'inventaire
		for (int n = 0; n < 2; n++) {
			int t = 580 + n * 85;
			String nom = n == 0 ? "f" : "g", armure = n == 0 ? "lemopemodv2:armure_oricron_2_" : "lemopemodv2:armure_oricron_";
			String arme = " weapon.mainhand lemopemodv2:" + (n == 0 ? "lanceoricron" : "lame_oricron");
			if (tic == t) {
				mc.player.closeScreen(); // ferme vraiment l'inventaire creatif, sinon l'armure portee ne se met pas a jour
				mc.gameSettings.hideGUI = true;
				c(s, "kill @e[type=!minecraft:player]", "fill -24 100 -24 24 109 24 minecraft:air", "tp @a 0 100 0 0 0");
				for (int k = 0; k < 3; k++) {
					c(s, "summon minecraft:armor_stand " + (2 - k * 2) + " 100 3.4 {ShowArms:1b,Tags:[\"" + nom + k + "\"],Rotation:[" + (180 - k * 90) + "f,0f]}",
							"replaceitem entity @e[tag=" + nom + k + "]" + arme, "replaceitem entity @a" + arme);
					for (int i = 0; i < 4; i++) {
						String piece = " armor." + new String[]{"head", "chest", "legs", "feet"}[i] + " " + armure
								+ new String[]{"helmet", "chestplate", "leggings", "boots"}[i];
						c(s, "replaceitem entity @e[tag=" + nom + k + "]" + piece, "replaceitem entity @a" + piece);
					}
				}
			}
			if (tic == t + 30)
				EssaiVisuel.capture(mc, nom + "1_oricron_a");
			if (tic == t + 32) {
				c(s, "kill @e[type=!minecraft:player]");
				mc.gameSettings.setPointOfView(PointOfView.THIRD_PERSON_FRONT);
			}
			if (tic == t + 45)
				EssaiVisuel.capture(mc, nom + "2_porte_a");
			if (tic == t + 46)
				mc.gameSettings.setPointOfView(PointOfView.THIRD_PERSON_BACK);
			if (tic == t + 60)
				EssaiVisuel.capture(mc, nom + "2_porte_b");
			if (tic == t + 62) {
				mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
				mc.gameSettings.hideGUI = false;
				mc.displayGuiScreen(new InventoryScreen(mc.player));
			}
			if (tic == t + 75)
				EssaiVisuel.capture(mc, nom + "3_inventaire_a");
			if (tic == t + 76)
				mc.player.closeScreen();
			if (tic == t + 83)
				EssaiVisuel.capture(mc, nom + "4_en_main_a");
		}
		if (tic == 750) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
