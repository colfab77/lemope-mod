package net.mcreator.lemopemod.equilibre.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.equilibre.Armures;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;

import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

/** Essai de l'armure de bronze et de l'echelle des armures (sorts=armures, sur GitHub). Chaque verification s'ecrit « ARMURES ... OK » ou « ECHEC ». */
@OnlyIn(Dist.CLIENT)
public final class EssaiArmures {
	private EssaiArmures() {
	}

	private static final List<Object[]> ACTIONS = new ArrayList<>();
	private static int tic = -1, fin = 60;

	private static void a(int attendre, Runnable fait) {
		ACTIONS.add(new Object[]{fin, fait});
		fin += attendre;
	}

	private static void cmds(int attendre, String... l) {
		a(attendre, () -> {
			for (String c : l)
				EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), c);
		});
	}

	private static void serveur(int attendre, Consumer<ServerPlayerEntity> fait) {
		a(attendre, () -> {
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> fait.accept(s.getPlayerList().getPlayers().get(0)));
		});
	}

	private static void photo(String nom) {
		a(5, () -> {
			Minecraft.getInstance().getToastGui().clear();
			EssaiVisuel.capture(Minecraft.getInstance(), nom + "_a");
		});
	}

	private static void verdict(String quoi, boolean ok, Object detail) {
		EssaiVisuel.log("ARMURES " + quoi + (ok ? " OK " : " ECHEC ") + detail);
	}

	private static void vue(int attendre, PointOfView v) {
		a(attendre, () -> Minecraft.getInstance().gameSettings.setPointOfView(v));
	}

	private static void tenue(String prefixe, String... suffixes) {
		String[] places = {"head", "chest", "legs", "feet"};
		String[] l = new String[4];
		for (int i = 0; i < 4; i++)
			l[i] = "replaceitem entity @a armor." + places[i] + " lemopemodv2:" + prefixe + suffixes[i];
		cmds(25, l);
	}

	private static final String[] PIECES = {"helmet", "chestplate", "leggings", "boots"};

	/** Coeurs et garde d'une tenue complete : un coup magique ignore les points d'armure, il ne reste que la garde. */
	private static void mesurer(Armures.Serie s) {
		serveur(5, p -> verdict("coeurs " + s, p.getMaxHealth() == 20 + 2 * s.coeurs, p.getMaxHealth()));
		serveur(25, p -> p.setHealth(p.getMaxHealth()));
		serveur(5, p -> {
			p.clearActivePotions();
			p.hurtResistantTime = 0;
			float avant = p.getHealth();
			p.attackEntityFrom(DamageSource.MAGIC, 10);
			float recu = avant - p.getHealth();
			verdict("garde " + s, Math.abs(recu - 10 * (1 - s.garde)) < 0.1, recu);
		});
	}

	private static void preparer() {
		cmds(20, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
				"gamerule doWeatherCycle false", "gamerule naturalRegeneration false", "difficulty normal", "time set 6000", "weather clear", "gamemode survival @a",
				"fill -10 99 -10 10 99 10 minecraft:grass_block", "fill -10 100 -10 10 112 10 minecraft:air", "tp @a 0.5 100 0.5 0 0", "clear @a", "effect clear @a");
		cmds(25, "replaceitem entity @a armor.head lemopemodv2:casque_bronze", "replaceitem entity @a armor.chest lemopemodv2:plastron_bronze",
				"replaceitem entity @a armor.legs lemopemodv2:jambieres_bronze", "replaceitem entity @a armor.feet lemopemodv2:bottes_bronze",
				"give @a lemopemodv2:casque_bronze", "give @a lemopemodv2:plastron_bronze", "give @a lemopemodv2:jambieres_bronze", "give @a lemopemodv2:bottes_bronze");
		vue(20, PointOfView.THIRD_PERSON_FRONT);
		photo("01_face");
		vue(10, PointOfView.THIRD_PERSON_BACK);
		photo("02_dos");
		a(20, () -> Minecraft.getInstance().displayGuiScreen(new InventoryScreen(Minecraft.getInstance().player)));
		photo("03_inventaire");
		a(5, () -> Minecraft.getInstance().displayGuiScreen(null));
		mesurer(Armures.Serie.BRONZE);
		tenue("samourai_tortue_", PIECES);
		mesurer(Armures.Serie.SAMOURAI);
		tenue("armuresquelettiquedebase_", PIECES);
		mesurer(Armures.Serie.OS);
		tenue("robenecromancien_", PIECES);
		mesurer(Armures.Serie.NECROMANCIEN);
		tenue("armuresquelette_", PIECES);
		mesurer(Armures.Serie.SQUELETTIQUE);
		tenue("armure_maudit_", PIECES);
		mesurer(Armures.Serie.MAUDIT);
		tenue("armureguerriernecomancien_", PIECES);
		mesurer(Armures.Serie.GUERRIER);
		tenue("armureroidessquelette_", PIECES);
		mesurer(Armures.Serie.ROI);
		tenue("givrelithearmure_armor_", PIECES);
		mesurer(Armures.Serie.GIVRELITHE);
		tenue("armure_oricron_", PIECES);
		mesurer(Armures.Serie.ORICRON);
		serveur(25, p -> p.setHealth(p.getMaxHealth()));
		photo("04_oricron_coeurs");
		cmds(25, "clear @a");
		serveur(5, p -> verdict("sans armure", p.getMaxHealth() == 20 && p.getHealth() == 20, p.getHealth() + " / " + p.getMaxHealth()));
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			preparer();
		for (Object[] x : ACTIONS)
			if ((Integer) x[0] == tic)
				((Runnable) x[1]).run();
		if (tic == fin + 20) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
