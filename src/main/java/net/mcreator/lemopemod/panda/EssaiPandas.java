package net.mcreator.lemopemod.panda;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.Hand;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;

import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

/**
 * Essai visuel du peuple des pandas (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=pandas, sur GitHub) :
 * le peuple cote a cote, chaque rang de pres et en action, le tigre blanc avec ses harnais, son cavalier et le joueur, puis une melee.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiPandas {
	private EssaiPandas() {
	}

	private static final String[] RANGS = {"panda_sentinelle", "panda_lutteur", "panda_maitre_the", "panda_eclaireuse", "panda_general"};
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
	private static void scene(PointOfView vue, String... invocations) {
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
					for (T e : j.world.getEntitiesWithinAABB(type, j.getBoundingBox().grow(40)))
						fait.accept(e);
			});
		});
	}

	private static String invoquer(String nom, double x, double z, String nbt) {
		return "summon lemopemodv2:" + nom + " " + x + " 100 " + z + " {" + nbt + "}";
	}

	private static void preparer() {
		String[] l = new String[RANGS.length];
		for (int i = 0; i < RANGS.length; i++)
			l[i] = invoquer(RANGS[i], 5.3 - i * 2.4, 7.5, FACE);
		scene(PointOfView.FIRST_PERSON, l);
		photo(45, "peuple");
		fin += 50;
		// chaque rang de pres : repos puis geste, puis mort
		for (int i = 0; i < RANGS.length; i++) {
			byte geste = i == 2 ? RatTribuEntity.ANIM_SORT : i == 3 ? RatTribuEntity.ANIM_TIR_ARC : 0;
			scene(PointOfView.FIRST_PERSON, invoquer(RANGS[i], 2.2, 5.2, FACE), invoquer(RANGS[i], -1.6, 5.2, PROFIL));
			photo(40, RANGS[i] + "_repos");
			agir(42, PandaEntity.class, p -> {
				if (geste != 0)
					p.world.setEntityState(p, geste);
				else
					p.swingArm(Hand.MAIN_HAND);
			});
			film(RANGS[i] + "_geste1", 45, 48, 51);
			film(RANGS[i] + "_geste2", 54, 57, 60);
			agir(80, PandaEntity.class, p -> p.world.setEntityState(p, RatTribuEntity.ANIM_CRI));
			agir(120, PandaEntity.class, LivingEntity::onKillCommand);
			film(RANGS[i] + "_cri_mort", 94, 132, 144);
			fin += 155;
		}
		// le tigre : nu, selle, harnache ; puis le general ; puis le joueur
		String m = "tigre_blanc";
		scene(PointOfView.FIRST_PERSON, invoquer(m, 4.5, 9, FACE), invoquer(m, 0.5, 9, FACE + ",Selle:1b"), invoquer(m, -3.5, 9, FACE + ",Selle:1b,Coffre:1b"));
		photo(40, m + "_harnais");
		agir(42, TigreBlanc.class, b -> b.world.setEntityState(b, RatTribuEntity.ANIM_CRI));
		photo(56, m + "_cri");
		agir(80, TigreBlanc.class, b -> b.swingArm(Hand.MAIN_HAND));
		film(m + "_patte", 83, 86, 89);
		fin += 95;
		String selle = ",Selle:1b,Coffre:1b,Passengers:[{id:\"lemopemodv2:panda_general\",NoAI:1b,PersistenceRequired:1b,Rotation:[%sf,0f]}]";
		scene(PointOfView.FIRST_PERSON, invoquer(m, 3.2, 8, FACE + String.format(selle, "205")), invoquer(m, -2.4, 8, PROFIL + String.format(selle, "255")));
		photo(40, m + "_general");
		agir(42, PandaEntity.class, p -> p.swingArm(Hand.MAIN_HAND));
		film(m + "_general_fauche", 49, 53, 57);
		fin += 65;
		scene(PointOfView.THIRD_PERSON_BACK, invoquer(m, 0.5, 3, FACE + ",Selle:1b"));
		a(12, () -> {
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> {
				for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
					for (TigreBlanc b : j.world.getEntitiesWithinAABB(TigreBlanc.class, j.getBoundingBox().grow(20))) {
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
		// le tigre aux ailes de feu : au sol, souffle, puis en vol avec le joueur
		String f = "tigre_feu";
		scene(PointOfView.FIRST_PERSON, invoquer(f, 4.5, 11, FACE), invoquer(f, -3.5, 11, PROFIL + ",Selle:1b,Coffre:1b"));
		photo(40, f + "_harnais");
		agir(42, TigreFeu.class, TigreFeu::souffler);
		film(f + "_souffle", 50, 58, 66);
		fin += 75;
		scene(PointOfView.THIRD_PERSON_BACK, invoquer(f, 0.5, 3, "PersistenceRequired:1b,Selle:1b"));
		agir(12, TigreFeu.class, b -> {
			PlayerEntity j = b.world.getClosestPlayer(b, 20);
			b.apprivoiser(j);
			b.func_230254_b_(j, Hand.MAIN_HAND);
		});
		a(30, () -> Minecraft.getInstance().gameSettings.keyBindJump.setPressed(true));
		film(f + "_decolle", 32, 38, 46);
		a(50, () -> {
			Minecraft.getInstance().gameSettings.keyBindJump.setPressed(false);
			Minecraft.getInstance().gameSettings.keyBindForward.setPressed(true);
		});
		film(f + "_vole", 56, 62, 68);
		a(70, () -> Minecraft.getInstance().gameSettings.setPointOfView(PointOfView.THIRD_PERSON_FRONT));
		film(f + "_vole_face", 74, 80, 86);
		a(88, () -> {
			Minecraft.getInstance().gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
			EssaiVisuel.log("tigre en vol, hauteur " + Minecraft.getInstance().player.getPosY());
		});
		agir(90, TigreFeu.class, TigreFeu::souffler);
		film(f + "_vole_yeux", 94, 102, 110);
		a(112, () -> Minecraft.getInstance().gameSettings.keyBindForward.setPressed(false));
		fin += 118;
		// une vraie melee (avec leur intelligence) contre des vindicateurs
		String v = "{PersistenceRequired:1b,Attributes:[{Name:\"generic.max_health\",Base:80}],Health:80f,HandItems:[{id:\"minecraft:iron_axe\",Count:1b},{}]}";
		scene(PointOfView.FIRST_PERSON, "difficulty normal", "summon lemopemodv2:panda_general 7 100 14", "summon lemopemodv2:panda_sentinelle 5 100 10",
				"summon lemopemodv2:panda_sentinelle 4 100 12", "summon lemopemodv2:panda_lutteur 6 100 11", "summon lemopemodv2:panda_maitre_the 9 100 11",
				"summon lemopemodv2:panda_eclaireuse 9 100 9", "summon minecraft:vindicator -5 100 10 " + v, "summon minecraft:vindicator -5 100 12 " + v,
				"summon minecraft:vindicator -4 100 14 " + v);
		film("melee_1", 25, 40, 55);
		film("melee_2", 70, 85, 100);
		film("melee_3", 120, 150, 180);
		fin += 190;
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
