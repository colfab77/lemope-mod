package net.mcreator.lemopemod.tortue.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.BlockPos;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.GameSettings;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.tortue.Voyageur;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;

import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

/** Essai de la tenue du voyageur au lotus (sorts=voyageur, sur GitHub). Chaque verification s'ecrit « VOYAGEUR ... OK » ou « ECHEC ». */
@OnlyIn(Dist.CLIENT)
public final class EssaiVoyageur {
	private EssaiVoyageur() {
	}

	private static final List<Object[]> ACTIONS = new ArrayList<>();
	private static int tic = -1, fin = 60;
	private static double depart;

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
		EssaiVisuel.log("VOYAGEUR " + quoi + (ok ? " OK " : " ECHEC ") + detail);
	}

	private static void vue(int attendre, PointOfView v) {
		a(attendre, () -> Minecraft.getInstance().gameSettings.setPointOfView(v));
	}

	private static void touche(int attendre, KeyBinding k, boolean oui) {
		a(attendre, () -> KeyBinding.setKeyBindState(k.getKey(), oui));
	}

	private static LivingEntity mob(ServerPlayerEntity p, String nom) {
		for (LivingEntity x : p.world.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(40), x -> x.getTags().contains(nom)))
			return x;
		return null;
	}

	private static String poser(String type, String nom, String ou, boolean fige) {
		return "summon " + type + " " + ou + " {" + (fige ? "NoAI:1b," : "") + "PersistenceRequired:1b,Tags:[\"" + nom + "\"],Rotation:[180f,0f]}";
	}

	private static int feuilles(ServerPlayerEntity p) {
		int n = 0;
		for (BlockPos q : BlockPos.getAllInBoxMutable(-14, 100, -14, 14, 100, 14))
			if (p.world.getBlockState(q).getBlock() == Voyageur.feuille)
				n++;
		return n;
	}

	private static void preparer() {
		GameSettings g = Minecraft.getInstance().gameSettings;
		cmds(20, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
				"gamerule doWeatherCycle false", "gamerule naturalRegeneration false", "difficulty normal", "time set 6000", "weather clear", "gamemode survival @a",
				"fill -30 98 -30 30 98 30 minecraft:stone", "fill -30 99 -30 30 99 30 minecraft:grass_block", "fill -30 100 -30 30 112 30 minecraft:air",
				"tp @a 0.5 100 -20.5 0 0", "clear @a", "kill @e[type=!player]", "effect clear @a", "effect give @a minecraft:instant_health 1 5",
				"replaceitem entity @a armor.head lemopemodv2:voyageur_tortue_helmet", "replaceitem entity @a armor.chest lemopemodv2:voyageur_tortue_chestplate",
				"replaceitem entity @a armor.legs lemopemodv2:voyageur_tortue_leggings", "replaceitem entity @a armor.feet lemopemodv2:voyageur_tortue_boots");
		vue(20, PointOfView.THIRD_PERSON_FRONT);
		photo("01_face");
		vue(10, PointOfView.THIRD_PERSON_BACK);
		photo("02_dos");
		serveur(1, p -> verdict("20 % plus rapide", Math.abs(p.getAttributeValue(Attributes.MOVEMENT_SPEED) - 0.12) < 0.0001, p.getAttributeValue(Attributes.MOVEMENT_SPEED)));
		// --- les bottes : traverser un lac
		cmds(20, "fill -14 99 -14 14 99 14 minecraft:water", "tp @a 0.5 100 -15.5 0 20");
		touche(1, g.keyBindSprint, true);
		touche(40, g.keyBindForward, true);
		photo("03_sur_l_eau");
		serveur(1, p -> verdict("il marche sur l'eau", p.getPosY() >= 100 && !p.isInWater() && p.getPosZ() > -10, p.getPositionVec()));
		serveur(1, p -> verdict("les feuilles poussent", feuilles(p) > 8, feuilles(p)));
		touche(1, g.keyBindSprint, false);
		touche(15, g.keyBindForward, false);
		touche(25, g.keyBindSneak, true);
		touche(1, g.keyBindSneak, false);
		cmds(100, "tp @a 0.5 100 -20.5 0 0");
		serveur(1, p -> verdict("elles fanent", feuilles(p) == 0, feuilles(p)));
		// --- les jambieres : une marche d'un bloc
		cmds(10, "fill -14 99 -14 14 99 14 minecraft:grass_block", "fill -3 100 -16 3 100 -10 minecraft:stone", "tp @a 0.5 100 -20.5 0 0");
		touche(28, g.keyBindForward, true);
		touche(5, g.keyBindForward, false);
		serveur(5, p -> verdict("il monte sans sauter", p.getPosY() == 101 && p.getPosZ() > -16.5, p.getPositionVec()));
		// --- la cape : planer
		cmds(1, "fill -3 100 -16 3 100 -10 minecraft:air", "tp @a 0.5 112 -28.5 0 10", "effect give @a minecraft:instant_health 1 5");
		touche(1, g.keyBindJump, true);
		touche(45, g.keyBindForward, true);
		photo("04_plane_dos");
		vue(6, PointOfView.THIRD_PERSON_FRONT);
		photo("05_plane_face");
		serveur(80, p -> depart = p.getPosY());
		touche(1, g.keyBindJump, false);
		touche(20, g.keyBindForward, false);
		serveur(5, p -> verdict("il plane", depart > 103 && p.getPosZ() > -5, depart + " " + p.getPositionVec()));
		serveur(5, p -> verdict("sans se blesser", p.getHealth() == p.getMaxHealth(), p.getHealth()));
		vue(1, PointOfView.THIRD_PERSON_BACK);
		// --- le chapeau : le petale eclaireur
		cmds(10, "tp @a 0.5 100 -20.5 0 -70");
		touche(45, g.keyBindSneak, true);
		touche(1, g.keyBindSneak, false);
		serveur(1, p -> verdict("le petale s'envole", p.getCooldownTracker().hasCooldown(Voyageur.chapeau), ""));
		vue(4, PointOfView.FIRST_PERSON);
		photo("06_petale");
		// --- la discretion
		cmds(80, "tp @a 0.5 100 -20.5 0 0", poser("minecraft:husk", "loin", "0.5 100 -8.5", false));
		serveur(1, p -> verdict("de loin, on ne le voit pas", ((MobEntity) mob(p, "loin")).getAttackTarget() == null, mob(p, "loin").getPositionVec()));
		cmds(60, "kill @e[type=!player]", poser("minecraft:husk", "pres", "0.5 100 -15.5", false));
		serveur(5, p -> verdict("de pres, si", ((MobEntity) mob(p, "pres")).getAttackTarget() == p, ""));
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
