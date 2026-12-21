package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.ResourceLocation;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.papillon.PapillonOrdres;
import net.mcreator.lemopemod.dragon.DragonMenuClient;
import net.mcreator.lemopemod.compagnon.CompagnonModule;
import net.mcreator.lemopemod.compagnon.Compagnon;

/**
 * Essai visuel des grands menus (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=menus, sur GitHub) :
 * fait apparaitre des creatures apprivoisees, ouvre chaque menu et prend une capture.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiMenus {
	private EssaiMenus() {
	}

	private static int tic = -1;

	/** Une creature apprivoisee par le joueur, sans intelligence (elle ne bouge pas). */
	private static void creature(IntegratedServer s, String id, double x, double z) {
		s.execute(() -> {
			ServerPlayerEntity p = s.getPlayerList().getPlayers().get(0);
			EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation("lemopemodv2", id));
			Entity e = type == null ? null : type.create(p.world);
			if (e == null) {
				EssaiVisuel.log("menus : creature inconnue " + id);
				return;
			}
			e.setLocationAndAngles(p.getPosX() + x, p.getPosY(), p.getPosZ() + z, 0, 0);
			if (e instanceof MobEntity)
				((MobEntity) e).setNoAI(true);
			if (e instanceof TameableEntity)
				((TameableEntity) e).setTamedBy(p);
			if (e instanceof Compagnon)
				for (int i = 0; i < 3; i++)
					((Compagnon) e).gagnerPoint();
			((ServerWorld) p.world).addEntity(e);
		});
	}

	private static void clic(Minecraft mc, double dx, double dy) {
		Screen e = mc.currentScreen;
		if (e != null)
			e.mouseClicked(e.width / 2.0 + dx, e.height / 2.0 + dy, 0);
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent ev) {
		if (ev.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		IntegratedServer s = mc.getIntegratedServer();
		if (mc.player == null || mc.world == null || s == null)
			return;
		tic++;
		switch (tic) {
			case 20 :
				for (String c : new String[]{"gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false",
						"time set 6000", "gamemode creative @a", "fill -24 99 -24 24 99 24 minecraft:grass_block", "tp @a 0 100 0 0 15"})
					EssaiVisuel.cmd(s, c);
				break;
			case 60 :
				creature(s, "dragonroyalmonture", 6, 14);
				creature(s, "dragon_feu", -8, 14);
				creature(s, "dragon_glace", 14, 8);
				creature(s, "dragon_jungle", -14, 6);
				creature(s, "dragon_wyverne", 0, 18);
				creature(s, "papillongeantbleuselle", 4, 6);
				creature(s, "papillongeantvert", -4, 6);
				creature(s, "papillongeantviolet", 0, 7);
				creature(s, "aetheria", 2, 4);
				break;
			case 140 :
				mc.getToastGui().clear();
				DragonMenuClient.ouvrirPourLeDragonLePlusProche();
				break;
			case 170 :
				EssaiVisuel.capture(mc, "m01_dragon_a");
				break;
			case 175 :
				if (mc.currentScreen != null)
					mc.currentScreen.keyPressed(262, 0, 0);
				break;
			case 200 :
				EssaiVisuel.capture(mc, "m02_dragon_suivant_a");
				break;
			case 205 :
				mc.displayGuiScreen(null);
				PapillonOrdres.demander(-1);
				break;
			case 235 :
				EssaiVisuel.capture(mc, "m03_papillon_a");
				break;
			case 240 :
				mc.displayGuiScreen(null);
				CompagnonModule.demander(-1);
				break;
			case 270 :
				EssaiVisuel.capture(mc, "m04_compagnon_a");
				clic(mc, 60, -82);
				break;
			case 300 :
				EssaiVisuel.capture(mc, "m05_aptitudes_a");
				mc.displayGuiScreen(null);
				EssaiVisuel.cmd(s, "execute as @a run guilde points 70");
				EssaiVisuel.cmd(s, "execute as @a run quetes commencer guilde_orties");
				// inscrit a la guilde
				s.execute(() -> s.getPlayerList().getPlayers().get(0).getPersistentData().getCompound("PlayerPersisted").getCompound("lemope_quetes")
						.getCompound("finies").putBoolean("guilde_bienvenue", true));
				EssaiVisuel.cmd(s, "execute as @a run guilde tableau");
				break;
			case 340 :
				mc.getToastGui().clear();
				EssaiVisuel.capture(mc, "m06_tableau_a");
				clic(mc, -40, -40);
				break;
			case 360 :
				EssaiVisuel.capture(mc, "m07_affiche_a");
				clic(mc, -40, 80);
				break;
			case 380 :
				EssaiVisuel.capture(mc, "m08_cite_a");
				if (mc.currentScreen != null)
					for (int i = 0; i < 9; i++)
						mc.currentScreen.mouseScrolled(0, 0, -1);
				break;
			case 395 :
				EssaiVisuel.capture(mc, "m09_tableau_bas_a");
				mc.displayGuiScreen(null);
				EssaiVisuel.cmd(s, "execute as @a run guilde carte");
				break;
			case 420 :
				EssaiVisuel.capture(mc, "m10_carte_a");
				break;
			case 440 :
				EssaiVisuel.log("FIN");
				mc.shutdown();
				break;
			default :
		}
	}
}
