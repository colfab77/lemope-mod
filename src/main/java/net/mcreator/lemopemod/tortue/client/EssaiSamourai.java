package net.mcreator.lemopemod.tortue.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.tortue.Samourai;
import net.mcreator.lemopemod.tortue.LotusEntity;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;

import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

/** Essai de la tenue du samourai des tortues (sorts=samourai, sur GitHub). Chaque verification s'ecrit « SAMOURAI ... OK » ou « ECHEC ». */
@OnlyIn(Dist.CLIENT)
public final class EssaiSamourai {
	private EssaiSamourai() {
	}

	private static final List<Object[]> ACTIONS = new ArrayList<>();
	private static int tic = -1, fin = 60;
	private static float vieArcher;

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
		EssaiVisuel.log("SAMOURAI " + quoi + (ok ? " OK " : " ECHEC ") + detail);
	}

	private static void vue(int attendre, PointOfView v) {
		a(attendre, () -> Minecraft.getInstance().gameSettings.setPointOfView(v));
	}

	private static void accroupi(int attendre, boolean oui) {
		a(attendre, () -> KeyBinding.setKeyBindState(Minecraft.getInstance().gameSettings.keyBindSneak.getKey(), oui));
	}

	private static LivingEntity mob(ServerPlayerEntity p, String nom) {
		for (LivingEntity x : p.world.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(40), x -> x.getTags().contains(nom)))
			return x;
		return null;
	}

	private static LotusEntity lotus(ServerPlayerEntity p) {
		for (LotusEntity l : p.world.getEntitiesWithinAABB(LotusEntity.class, p.getBoundingBox().grow(20)))
			return l;
		return null;
	}

	private static String poser(String type, String nom, String ou, boolean fige) {
		return "summon " + type + " " + ou + " {" + (fige ? "NoAI:1b," : "") + "PersistenceRequired:1b,Tags:[\"" + nom + "\"],Rotation:[180f,0f]}";
	}

	/** Un essai neuf : plus de monstres ni de lotus, plus de repos, une fleur en main gauche (ou rien). */
	private static void neuf(String fleur) {
		cmds(10, "kill @e[type=!player]", "tp @a 0.5 100 0.5 0 0", "effect clear @a", "effect give @a minecraft:instant_health 1 5",
				"replaceitem entity @a weapon.offhand " + (fleur == null ? "minecraft:air" : "lemopemodv2:" + fleur + " 2"));
		serveur(5, p -> p.getCooldownTracker().removeCooldown(Samourai.plastron));
	}

	private static void preparer() {
		cmds(20, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
				"gamerule doWeatherCycle false", "difficulty normal", "time set 18000", "weather clear", "gamemode survival @a",
				"fill -30 99 -30 30 99 30 minecraft:coarse_dirt", "fill -30 100 -30 30 112 30 minecraft:air", "tp @a 0.5 100 0.5 0 0", "clear @a",
				"replaceitem entity @a armor.head lemopemodv2:samourai_tortue_helmet", "replaceitem entity @a armor.chest lemopemodv2:samourai_tortue_chestplate",
				"replaceitem entity @a armor.legs lemopemodv2:samourai_tortue_leggings", "replaceitem entity @a armor.feet lemopemodv2:samourai_tortue_boots",
				"give @a lemopemodv2:ecaille_cuivre 3", "give @a lemopemodv2:coeur_lotus 2", "time set 6000");
		vue(20, PointOfView.THIRD_PERSON_FRONT);
		photo("01_face");
		vue(10, PointOfView.THIRD_PERSON_BACK);
		photo("02_dos");
		a(20, () -> Minecraft.getInstance().displayGuiScreen(new InventoryScreen(Minecraft.getInstance().player)));
		photo("03_inventaire");
		a(5, () -> Minecraft.getInstance().displayGuiScreen(null));
		// --- personne autour : accroupi, rien ne se passe
		accroupi(50, true);
		serveur(5, p -> verdict("pas d'abri sans ennemi", lotus(p) == null, ""));
		accroupi(5, false);
		// --- un mort cache derriere un mur : le cimier se ferme
		cmds(30, "fill -3 100 9 3 103 9 minecraft:stone", poser("minecraft:husk", "cache", "0.5 100 12.5", true));
		vue(10, PointOfView.THIRD_PERSON_FRONT);
		photo("04_cimier_ferme");
		// --- la seve du lotus : soin, faim, et coups des morts reduits
		serveur(130, p -> {
			p.setHealth(8);
			p.getFoodStats().setFoodLevel(10);
		});
		serveur(5, p -> verdict("la tenue soigne", p.getHealth() >= 9, p.getHealth()));
		serveur(5, p -> verdict("la faim revient", p.getFoodStats().getFoodLevel() > 10, p.getFoodStats().getFoodLevel()));
		serveur(5, p -> {
			p.setHealth(20);
			p.attackEntityFrom(DamageSource.causeMobDamage(mob(p, "cache")), 10);
			verdict("un mort blesse moins", p.getHealth() < 20 && 20 - p.getHealth() < 3, 20 - p.getHealth());
		});
		cmds(5, "fill -3 100 9 3 103 9 minecraft:air");
		// --- l'abri : un archer tire, un zombie attaque
		neuf(null);
		cmds(5, poser("minecraft:husk", "archer", "0.5 100 8.5", true), poser("minecraft:husk", "zombie", "5.5 100 5.5", false));
		accroupi(35, true);
		photo("05_abri");
		serveur(5, p -> verdict("le lotus se referme", lotus(p) != null && lotus(p).phase() == LotusEntity.ABRI, lotus(p)));
		serveur(1, p -> {
			LivingEntity t = mob(p, "archer");
			vieArcher = t.getHealth();
			ArrowEntity f = new ArrowEntity(p.world, t);
			f.setPosition(0.5, 101, 6.5);
			f.setMotion(0, 0, -1.5);
			p.world.addEntity(f);
			p.attackEntityFrom(DamageSource.GENERIC, 6);
		});
		vue(10, PointOfView.FIRST_PERSON);
		photo("06_abri_dedans");
		serveur(5, p -> verdict("aucun mal dans l'abri", p.getHealth() == p.getMaxHealth(), p.getHealth()));
		serveur(5, p -> verdict("la fleche revient au tireur", mob(p, "archer").getHealth() < vieArcher, vieArcher + " puis " + mob(p, "archer").getHealth()));
		vue(5, PointOfView.THIRD_PERSON_BACK);
		accroupi(12, false);
		photo("07_ouverture");
		a(40, () -> {
		});
		photo("08_jardin");
		serveur(5, p -> verdict("le mort reste dehors", mob(p, "zombie").getDistance(lotus(p)) > 4.5, mob(p, "zombie").getDistance(lotus(p))));
		serveur(5, p -> verdict("aucun coup recu", p.getHealth() == p.getMaxHealth(), p.getHealth()));
		serveur(5, p -> verdict("le repos commence", p.getCooldownTracker().hasCooldown(Samourai.plastron), ""));
		vue(10, PointOfView.FIRST_PERSON);
		photo("09_jardin_yeux");
		// --- chaque avalvivant, sans ennemi au besoin
		vue(1, PointOfView.THIRD_PERSON_BACK);
		neuf("avalvivantjaune");
		serveur(1, p -> p.setHealth(8));
		accroupi(35, true);
		accroupi(60, false);
		photo("10_jaune");
		serveur(5, p -> verdict("jaune soigne", p.getHealth() >= 10 && p.getHeldItemOffhand().getCount() == 1, p.getHealth() + " " + p.getHeldItemOffhand()));
		neuf("avalvivantbleu");
		accroupi(35, true);
		accroupi(14, false);
		serveur(5, p -> verdict("bleu fait bondir", p.getPosY() > 104, p.getPosY()));
		a(60, () -> {
		});
		serveur(5, p -> verdict("et retombe sans mal", p.getHealth() == p.getMaxHealth() && p.getPosY() < 101, p.getHealth() + " " + p.getPosY()));
		neuf("avalvivantviolet");
		cmds(5, poser("minecraft:husk", "racine", "0.5 100 7.5", false));
		accroupi(35, true);
		accroupi(45, false);
		serveur(5, p -> verdict("violet enracine", mob(p, "racine").isPotionActive(Effects.SLOWNESS), ""));
		photo("11_violet");
		neuf("avalvivantrouge");
		cmds(5, poser("minecraft:husk", "brule", "0.5 100 6.8", true));
		accroupi(35, true);
		accroupi(50, false);
		serveur(5, p -> verdict("rouge brule", mob(p, "brule").getHealth() < 20 && mob(p, "brule").isBurning(), mob(p, "brule").getHealth()));
		photo("12_rouge");
		neuf("avalvivantblanche");
		cmds(5, "fill -3 100 12 3 103 12 minecraft:stone", poser("minecraft:husk", "brille", "0.5 100 15.5", true));
		accroupi(35, true);
		accroupi(45, false);
		serveur(5, p -> verdict("blanc fait briller", mob(p, "brille").isPotionActive(Effects.GLOWING), ""));
		photo("13_blanc");
		neuf("avalvivantnoir");
		cmds(5, "fill -3 100 12 3 103 12 minecraft:air", poser("minecraft:husk", "tombe", "2.5 100 7.5", true), poser("minecraft:husk", "suivant", "-3.5 100 9.5", true));
		accroupi(35, true);
		accroupi(30, false);
		serveur(20, p -> mob(p, "tombe").attackEntityFrom(DamageSource.causePlayerDamage(p), 100));
		serveur(5, p -> verdict("noir releve un mort", !p.world.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(20),
				x -> x.getPersistentData().contains(net.mcreator.lemopemod.sort.forge.SortsNecro.TEMPORAIRE)).isEmpty(), ""));
		photo("14_noir");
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
