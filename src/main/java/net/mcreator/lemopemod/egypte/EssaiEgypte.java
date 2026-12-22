package net.mcreator.lemopemod.egypte;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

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
 * Essai visuel du peuple d'Egypte (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=egypte, sur GitHub) :
 * le groupe, les gestes et la mort de chacun, le sphinx-scorpion, puis une bataille entre les deux camps.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiEgypte {
	private EssaiEgypte() {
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
		String[] rangs = {"egypte_garde", "egypte_pretresse", "egypte_soldat", "egypte_gardien", "egypte_hierophante"};
		String[] groupe = new String[rangs.length];
		for (int i = 0; i < rangs.length; i++)
			groupe[i] = invoquer(rangs[i], 5.7 - i * 2.6, 8.5, FACE);
		scene(PointOfView.FIRST_PERSON, groupe);
		photo(45, "groupe");
		fin += 50;
		// chaque rang : ses gestes (numeros et durees dans sa classe), puis sa mort
		int[][] durees = {{16, 20}, {30, 40}, {16, 30}, {24, 36}, {34, 60, 36}};
		int[] morts = {31, 31, 27, 27, 59};
		for (int i = 0; i < rangs.length; i++) {
			scene(PointOfView.FIRST_PERSON, invoquer(rangs[i], 2.1, 6, FACE), invoquer(rangs[i], -1.6, 6, PROFIL));
			gestes(rangs[i], durees[i], morts[i]);
		}
		scene(PointOfView.FIRST_PERSON, invoquer("sphinx_scorpion", 0.5, 15, FACE));
		gestes("sphinx_scorpion", new int[]{30, 32, 44, 70, 52}, 70);
		scene(PointOfView.FIRST_PERSON, invoquer("sphinx_scorpion", 0.5, 15, PROFIL));
		gestes("sphinx_scorpion", new int[]{30, 32}, 70);
		// la guerre, avec leur intelligence
		scene(PointOfView.FIRST_PERSON, "difficulty normal", "summon lemopemodv2:egypte_garde 5 100 9", "summon lemopemodv2:egypte_pretresse 8 100 12",
				"summon lemopemodv2:egypte_soldat -2 100 8", "summon lemopemodv2:egypte_soldat -3 100 10", "summon lemopemodv2:egypte_hierophante -8 100 13");
		film("guerre_approche", 20, 35, 50);
		film("guerre_combat", 70, 95, 120);
		fin += 125;
	}

	private static void gestes(String nom, int[] durees, int mort) {
		int t = 40;
		photo(t, nom + "_repos");
		for (int g = 0; g < durees.length; g++) {
			int n = g + 1, d = durees[g];
			agir(t + 4, EgypteEntity.class, e -> {
				// pas les soldats que l'hierophante vient de lever : ils n'ont pas les memes gestes
				if (nom.equals(e.getType().getRegistryName().getPath()))
					e.lancer(n);
			});
			film(nom + "_geste" + n, t + 6 + d / 3, t + 6 + d / 2, t + 6 + d * 3 / 4);
			t += d + 16;
		}
		agir(t, EgypteEntity.class, e -> e.onKillCommand());
		film(nom + "_mort", t + mort / 3, t + mort * 2 / 3, t + mort - 3);
		fin += t + mort + 10;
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
					"fill -30 99 -30 30 99 30 minecraft:smooth_sandstone", "tp @a 0.5 100 0.5 0 5");
		for (Action x : ACTIONS)
			if (x.quand == tic)
				x.fait.run();
		if (tic == fin + 20) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
