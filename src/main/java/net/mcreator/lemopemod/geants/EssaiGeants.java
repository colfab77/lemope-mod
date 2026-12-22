package net.mcreator.lemopemod.geants;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.Hand;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.magie.client.EssaiVisuel;

import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

/**
 * Essai visuel des geants et des trolls (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=geants, sur GitHub) :
 * chacun de face et de profil, ses gestes, sa mort ; les trolls en pierre ; le peage du passeur ; puis une melee.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiGeants {
	private EssaiGeants() {
	}

	private static final int DEBUT = 120;
	private static final String FACE = "NoAI:1b,PersistenceRequired:1b,Rotation:[205f,0f]", PROFIL = "NoAI:1b,PersistenceRequired:1b,Rotation:[255f,0f]";

	/** Une action a un moment donne (en ticks depuis le debut de l'essai). */
	private static class Action {
		private final int quand;
		private final Runnable fait;

		Action(int quand, Runnable fait) {
			this.quand = quand;
			this.fait = fait;
		}
	}

	private static final List<Action> ACTIONS = new ArrayList<>();
	private static int tic = -1, fin = DEBUT;

	private static void a(int apres, Runnable fait) {
		ACTIONS.add(new Action(fin + apres, fait));
	}

	private static void cmds(String... l) {
		IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
		if (s != null)
			for (String c : l)
				EssaiVisuel.cmd(s, c);
	}

	/** Une scene neuve : tout le monde disparait, le joueur revient a sa place, puis les invocations. */
	private static void scene(int hausse, String... invocations) {
		a(0, () -> {
			Minecraft.getInstance().gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
			// disparition immediate (« kill » laisserait les corps tomber dans la scene suivante)
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> s.getWorld(net.minecraft.world.World.OVERWORLD).getEntities().filter(e -> !(e instanceof ServerPlayerEntity))
					.collect(java.util.stream.Collectors.toList()).forEach(net.minecraft.entity.Entity::remove));
			cmds("tp @a 0.5 100 0.5 0 " + hausse);
		});
		a(4, () -> cmds(invocations));
	}

	private static void photo(int apres, String nom) {
		String n = String.format("%02d_%s_a", ++numero, nom);
		a(apres, () -> {
			Minecraft mc = Minecraft.getInstance();
			mc.gameSettings.hideGUI = true;
			mc.getToastGui().clear();
			EssaiVisuel.capture(mc, n);
		});
	}

	private static int numero;

	/** Trois images d'un meme geste, cote a cote sur la planche. */
	private static void film(String nom, int... instants) {
		String n = String.format("%02d_%s_", ++numero, nom);
		for (int i = 0; i < instants.length; i++) {
			String f = n + "abc".charAt(i);
			a(instants[i], () -> {
				EssaiVisuel.capture(Minecraft.getInstance(), f);
				EssaiVisuel.log(f + " | " + Minecraft.getInstance().debug);
			});
		}
	}

	private static <T extends LivingEntity> void agir(int apres, Class<T> type, Consumer<T> fait) {
		a(apres, () -> {
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> {
				for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
					for (T e : j.world.getEntitiesWithinAABB(type, j.getBoundingBox().grow(50)))
						fait.accept(e);
			});
		});
	}

	private static String invoquer(String nom, double x, double z, String nbt) {
		return "summon lemopemodv2:" + nom + " " + x + " 100 " + z + " {" + nbt + "}";
	}

	private static void coups(int apres, Colosse.Coup coup) {
		agir(apres, GeantEntity.class, g -> g.world.setEntityState(g, coup.id));
	}

	private static void preparer() {
		// tous ensemble, a l'echelle, avec un villageois
		scene(-8, invoquer("geant_jarl", 0.5, 20, FACE), invoquer("geant_guerriere", 8, 19, FACE), invoquer("geant_berserker", -7, 19, FACE),
				invoquer("troll_deux_tetes", 14, 16, FACE), invoquer("troll_moussu", -11.5, 13, FACE), invoquer("troll_passeur", 4, 9, FACE),
				"summon minecraft:villager 0 100 9 {" + FACE + "}");
		photo(50, "tous");
		fin += 55;
		for (Colosse c : Colosse.values()) {
			double z = c.hauteur * 1.55 + 1.5, x = c.largeur * 0.9 + 0.8;
			scene(-10, invoquer(c.nom, 0.5 + x, z, FACE), invoquer(c.nom, 0.5 - x * 1.1, z, PROFIL));
			photo(45, c.nom + "_repos");
			int t = 47;
			java.util.Set<Colosse.Coup> vus = new java.util.LinkedHashSet<>(java.util.Arrays.asList(c.coups));
			vus.add(Colosse.Coup.CRI);
			for (Colosse.Coup k : vus) {
				coups(t, k);
				film(c.nom + "_" + k.anim, t + k.touche - 4, t + k.touche + 1, t + k.touche + 5);
				t += k.duree + 8;
			}
			agir(t, GeantEntity.class, LivingEntity::onKillCommand);
			film(c.nom + "_mort", t + 12, t + 26, t + 45);
			fin += t + 50;
		}
		scene(-6, invoquer("troll_deux_tetes", 5, 13, FACE + ",Pierre:1b"), invoquer("troll_moussu", -1, 11, FACE + ",Pierre:1b"),
				invoquer("troll_passeur", -4, 8, FACE + ",Pierre:1b"));
		photo(45, "trolls_en_pierre");
		fin += 50;
		// le peage, a la tombee de la nuit (en plein jour il se changerait en pierre), puis le lever du soleil
		scene(0, "time set 13000", "effect give @a minecraft:night_vision 1000 0 true", "gamemode survival @a", "summon lemopemodv2:troll_passeur 0.5 100 6");
		photo(50, "peage");
		a(60, () -> {
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> {
				for (ServerPlayerEntity j : s.getPlayerList().getPlayers()) {
					j.setHeldItem(Hand.MAIN_HAND, new ItemStack(Items.GOLD_NUGGET, 2));
					for (GeantEntity g : j.world.getEntitiesWithinAABB(GeantEntity.class, j.getBoundingBox().grow(20))) {
						g.func_230254_b_(j, Hand.MAIN_HAND);
						EssaiVisuel.log("peage : reste " + j.getHeldItemMainhand().getCount() + " pepite, cible " + g.getAttackTarget());
					}
				}
			});
		});
		photo(75, "peage_paye");
		a(80, () -> cmds("gamemode creative @a", "time set 1000"));
		agir(125, GeantEntity.class, g -> EssaiVisuel.log("au soleil : pierre = " + g.petrifie()));
		photo(127, "passeur_au_soleil");
		fin += 135;
		// une vraie bataille
		scene(-6, "time set 13000", "summon lemopemodv2:geant_guerriere 9 100 18", "summon lemopemodv2:geant_berserker 10 100 26", "summon lemopemodv2:troll_deux_tetes -8 100 19",
				"summon lemopemodv2:troll_moussu -7 100 26");
		film("bataille_1", 25, 45, 60);
		film("bataille_2", 80, 95, 110);
		film("bataille_3", 130, 150, 170);
		fin += 180;
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			preparer();
		if (tic == 20)
			cmds("gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
					"gamerule doWeatherCycle false", "gamerule doMobLoot false", "gamemode creative @a", "time set 6000", "weather clear",
					"fill -30 99 -30 30 99 40 minecraft:grass_block", "tp @a 0.5 100 0.5 0 5");
		for (Action x : ACTIONS)
			if (x.quand == tic)
				x.fait.run();
		if (tic == fin + 20) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
