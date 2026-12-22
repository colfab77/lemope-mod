package net.mcreator.lemopemod.lezard;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.Hand;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;

import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

/**
 * Essai visuel du peuple des lezards (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=lezards, sur GitHub) :
 * les robes, chaque rang de pres et en action, les montures avec leurs harnais et leurs cavaliers, puis l'hydre.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiLezards {
	private EssaiLezards() {
	}

	private static final String[] RANGS = {"lezard_eclaireur", "lezard_jaguar", "lezard_aigle", "lezard_gardien", "lezard_pretre", "lezard_empereur"};
	private static final String[] MONTURES = {"lezard_de_guerre", "crapaud_tonnerre"};
	private static final int DEBUT = 120;
	public static final String FACE = "NoAI:1b,PersistenceRequired:1b,Rotation:[205f,0f]", PROFIL = "NoAI:1b,PersistenceRequired:1b,Rotation:[255f,0f]";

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
	/** Les scenes a jouer ; un autre peuple peut donner les siennes. */
	public static Runnable scenario = EssaiLezards::preparer;

	/** Fin de la scene en cours : la suivante commence apres ces ticks. */
	public static void avancer(int ticks) {
		fin += ticks;
	}


	public static void a(int apres, Runnable fait) {
		ACTIONS.add(new Action(fin + apres, fait));
	}

	public static void cmds(String... l) {
		IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
		if (s != null)
			for (String c : l)
				EssaiVisuel.cmd(s, c);
	}

	/** Une scene neuve : tout le monde disparait, le joueur revient a sa place, puis les invocations. */
	public static void scene(PointOfView vue, String... invocations) {
		a(0, () -> {
			Minecraft.getInstance().gameSettings.setPointOfView(vue);
			// disparition immediate (« kill » laisserait les corps tomber dans la scene suivante)
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> s.getWorld(net.minecraft.world.World.OVERWORLD).getEntities().filter(e -> !(e instanceof ServerPlayerEntity))
					.collect(java.util.stream.Collectors.toList()).forEach(net.minecraft.entity.Entity::remove));
			cmds("tp @a 0.5 100 0.5 0 5");
		});
		a(4, () -> cmds(invocations));
	}

	public static void photo(int apres, String nom) {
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
	public static void film(String nom, int... instants) {
		String n = String.format("%02d_%s_", ++numero, nom);
		for (int i = 0; i < instants.length; i++) {
			String f = n + "abc".charAt(i);
			a(instants[i], () -> {
				EssaiVisuel.capture(Minecraft.getInstance(), f);
				EssaiVisuel.log(f + " | " + Minecraft.getInstance().debug);
			});
		}
	}

	public static <T extends LivingEntity> void agir(int apres, Class<T> type, Consumer<T> fait) {
		a(apres, () -> {
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> {
				for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
					for (T e : j.world.getEntitiesWithinAABB(type, j.getBoundingBox().grow(40)))
						fait.accept(e);
			});
		});
	}

	public static String invoquer(String nom, double x, double z, String nbt) {
		return "summon lemopemodv2:" + nom + " " + x + " 100 " + z + " {" + nbt + "}";
	}

	private static void preparer() {
		// les six rangs cote a cote, robe par robe
		for (int r = 0; r < HommeLezard.NB_ROBES; r++) {
			String[] l = new String[RANGS.length];
			for (int i = 0; i < RANGS.length; i++)
				l[i] = invoquer(RANGS[i], 5.5 - i * 2.0, 7.5, FACE + ",Variante:" + r);
			scene(PointOfView.FIRST_PERSON, l);
			photo(45, "peuple_robe" + r);
			fin += 50;
		}
		// chaque rang de pres : repos puis geste
		for (int i = 0; i < RANGS.length; i++) {
			byte geste = i == 0 ? RatTribuEntity.ANIM_TIR : i == 4 ? RatTribuEntity.ANIM_SORT : 0;
			scene(PointOfView.FIRST_PERSON, invoquer(RANGS[i], 1.7, 4.6, FACE), invoquer(RANGS[i], -1.2, 4.6, PROFIL));
			photo(40, RANGS[i] + "_repos");
			agir(42, HommeLezard.class, e -> {
				if (geste != 0)
					e.world.setEntityState(e, geste);
				else
					e.swingArm(Hand.MAIN_HAND);
			});
			film(RANGS[i] + "_geste1", 44, 46, 48);
			film(RANGS[i] + "_geste2", 50, 52, 54);
			film(RANGS[i] + "_geste3", 57, 60, 64);
			fin += 70;
		}
		// l'eclaireur invisible : seuls ses yeux luisent
		scene(PointOfView.FIRST_PERSON, invoquer(RANGS[0], 0.5, 5, FACE + ",ActiveEffects:[{Id:14b,Amplifier:0b,Duration:9999,ShowParticles:0b}]"));
		photo(40, "eclaireur_invisible");
		fin += 45;
		// montures : nue, sellee, harnachee ; puis leurs cavaliers ; puis le joueur
		for (String m : MONTURES) {
			double e = m.startsWith("crapaud") ? 3.4 : 3.0;
			scene(PointOfView.FIRST_PERSON, invoquer(m, 0.5 + e, 7.5, FACE + ",Variante:0"), invoquer(m, 0.5, 7.5, FACE + ",Variante:1,Selle:1b"),
					invoquer(m, 0.5 - e, 7.5, FACE + ",Variante:2,Selle:1b,Coffre:1b"));
			photo(40, m + "_harnais");
			agir(42, MontureLezard.class, b -> b.world.setEntityState(b, RatTribuEntity.ANIM_CRI));
			photo(54, m + "_cri");
			fin += 60;
			String cavalier = m.startsWith("crapaud") ? "lezard_empereur" : "lezard_aigle";
			String selle = ",Variante:3,Selle:1b,Coffre:1b,Passengers:[{id:\"lemopemodv2:" + cavalier + "\",NoAI:1b,PersistenceRequired:1b,Rotation:[%sf,0f]}]";
			scene(PointOfView.FIRST_PERSON, invoquer(m, 2.6, 6.5, FACE + String.format(selle, "205")), invoquer(m, -2, 6.5, PROFIL + String.format(selle, "255")));
			photo(40, m + "_cavalier");
			fin += 45;
			scene(PointOfView.THIRD_PERSON_BACK, invoquer(m, 0.5, 3, FACE + ",Variante:0,Selle:1b"));
			a(12, () -> {
				IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
				s.execute(() -> {
					for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
						for (MontureLezard b : j.world.getEntitiesWithinAABB(MontureLezard.class, j.getBoundingBox().grow(20))) {
							b.apprivoiser(j);
							b.func_230254_b_(j, Hand.MAIN_HAND);
							EssaiVisuel.log(m + " monte " + b.isBeingRidden());
						}
				});
			});
			photo(50, m + "_joueur_dos");
			a(52, () -> Minecraft.getInstance().gameSettings.setPointOfView(PointOfView.THIRD_PERSON_FRONT));
			photo(60, m + "_joueur_face");
			a(62, () -> Minecraft.getInstance().gameSettings.setPointOfView(PointOfView.FIRST_PERSON));
			photo(70, m + "_joueur_yeux");
			fin += 75;
		}
		// une vraie melee (avec leur intelligence) : marche, course, coups
		scene(PointOfView.FIRST_PERSON, "difficulty normal", "summon lemopemodv2:lezard_jaguar 5 100 6 {}", "summon lemopemodv2:lezard_aigle 4 100 8 {}",
				"summon lemopemodv2:lezard_gardien 6 100 8 {}",
				"summon minecraft:ravager -3 100 7 {NoAI:1b,PersistenceRequired:1b,Attributes:[{Name:\"generic.max_health\",Base:400}],Health:400f}");
		agir(8, HommeLezard.class, l -> {
			for (LivingEntity r : l.world.getEntitiesWithinAABB(net.minecraft.entity.monster.RavagerEntity.class, l.getBoundingBox().grow(30)))
				l.setAttackTarget(r);
		});
		film("combat_course", 18, 23, 28);
		film("combat_coups", 45, 55, 65);
		fin += 70;
		// l'hydre
		scene(PointOfView.FIRST_PERSON, invoquer("hydre_du_marais", 7, 17, FACE + ",Robe:0"), invoquer("hydre_du_marais", -7, 17, FACE + ",Robe:1"));
		photo(45, "hydre_robes_0_1");
		fin += 50;
		scene(PointOfView.FIRST_PERSON, invoquer("hydre_du_marais", 7, 17, FACE + ",Robe:2"), invoquer("hydre_du_marais", -7, 17, FACE + ",Robe:3"));
		photo(45, "hydre_robes_2_3");
		fin += 50;
		scene(PointOfView.FIRST_PERSON, invoquer("hydre_du_marais", 0.5, 17, FACE + ",Robe:0"));
		int[] gestes = {HydreMarais.MORSURE, HydreMarais.SOUFFLE, HydreMarais.QUEUE, HydreMarais.CRI};
		String[] noms = {"morsure", "souffle", "queue", "cri"};
		int[][] instants = {{8, 13, 21}, {16, 30, 46}, {10, 17, 24}, {12, 24, 38}};
		for (int i = 0; i < gestes.length; i++) {
			int g = gestes[i], t = 40 + i * 80;
			agir(t, HydreMarais.class, h -> h.lancer(g));
			film("hydre_" + noms[i], t + instants[i][0], t + instants[i][1], t + instants[i][2]);
			if (g == HydreMarais.MORSURE)
				film("hydre_morsure2", t + 10, t + 16, t + 26);
		}
		agir(360, HydreMarais.class, h -> h.onKillCommand());
		film("hydre_mort", 380, 410, 440);
		fin += 460;
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			scenario.run();
		if (tic == 20)
			cmds("gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
					"gamerule doWeatherCycle false", "gamerule doMobLoot false", "gamemode creative @a", "time set 6000", "weather clear",
					"fill -30 99 -30 30 99 30 minecraft:grass_block", "tp @a 0.5 100 0.5 0 5");
		for (Action x : ACTIONS)
			if (x.quand == tic)
				x.fait.run();
		if (tic == fin + 20) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
