package net.mcreator.lemopemod.gobelin;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.biome.Biome;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.RegistryKey;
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
 * Essai visuel des gobelins (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=gobelins, sur GitHub) :
 * le clan, chaque caste en action, le roi, une melee, puis de vrais camps dans la Foret des Spores.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiGobelins {
	private EssaiGobelins() {
	}

	private static final String[] CASTES = {"gobelin_larbin", "gobelin_rodeur", "gobelin_egorgeur", "gobelin_chamane", "gobelin_soldat", "gobelin_broyeur",
			"gobelin_capitaine", "gobelin_roi"};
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
		// tout le clan cote a cote, teinte par teinte
		for (int t = 0; t < Gobelin.NB_TEINTES; t++) {
			String[] l = new String[CASTES.length];
			double x = 6.4;
			for (int i = 0; i < CASTES.length; i++) {
				l[i] = invoquer(CASTES[i], x, i < 4 ? 6.5 : 9, FACE + ",Variante:" + t);
				x -= i < 3 ? 1.5 : i == 6 ? 2.6 : 2.2;
			}
			scene(PointOfView.FIRST_PERSON, l);
			photo(45, "clan_teinte" + t);
			fin += 50;
		}
		// chaque caste de pres : repos puis geste
		for (int i = 0; i < CASTES.length; i++) {
			byte geste = i == 1 ? RatTribuEntity.ANIM_TIR_ARC : i == 3 ? RatTribuEntity.ANIM_SORT : 0;
			double loin = i < 4 ? 3.2 : i == 7 ? 7 : i == 5 ? 5.5 : 4.4, ecart = i < 4 ? 1.0 : i == 7 ? 2.6 : 1.6;
			scene(PointOfView.FIRST_PERSON, invoquer(CASTES[i], 0.5 + ecart, loin, FACE), invoquer(CASTES[i], 0.5 - ecart, loin, PROFIL));
			photo(40, CASTES[i] + "_repos");
			agir(42, Gobelin.class, e -> {
				if (geste != 0)
					e.world.setEntityState(e, geste);
				else
					e.swingArm(Hand.MAIN_HAND);
			});
			film(CASTES[i] + "_geste1", 44, 47, 50);
			film(CASTES[i] + "_geste2", 53, 57, 62);
			fin += 70;
		}
		// le roi : balayage, seisme, cri, mort
		scene(PointOfView.FIRST_PERSON, invoquer("gobelin_roi", 0.5, 8, FACE));
		byte[] gestes = {RatTribuEntity.ANIM_TIR, RatTribuEntity.ANIM_SORT, RatTribuEntity.ANIM_CRI};
		String[] noms = {"balayage", "seisme", "cri"};
		for (int i = 0; i < gestes.length; i++) {
			byte g = gestes[i];
			int t = 40 + i * 50;
			agir(t, Gobelin.class, e -> e.world.setEntityState(e, g));
			film("roi_" + noms[i], t + 9, t + 16, t + 23);
		}
		agir(200, Gobelin.class, e -> e.onKillCommand());
		film("roi_mort", 206, 214, 224);
		fin += 230;
		// une vraie melee (avec leur intelligence)
		scene(PointOfView.FIRST_PERSON, "difficulty normal", "summon lemopemodv2:gobelin_larbin 5 100 6 {}", "summon lemopemodv2:gobelin_soldat 4 100 8 {}",
				"summon lemopemodv2:gobelin_broyeur 6 100 8 {}", "summon lemopemodv2:gobelin_chamane 7 100 11 {}", "summon lemopemodv2:gobelin_rodeur 5 100 12 {}",
				"summon minecraft:ravager -3 100 7 {NoAI:1b,PersistenceRequired:1b,Attributes:[{Name:\"generic.max_health\",Base:400}],Health:400f}");
		agir(8, Gobelin.class, l -> {
			for (LivingEntity r : l.world.getEntitiesWithinAABB(net.minecraft.entity.monster.RavagerEntity.class, l.getBoundingBox().grow(30)))
				l.setAttackTarget(r);
		});
		film("combat_course", 18, 23, 28);
		film("combat_coups", 45, 65, 85);
		fin += 90;
		// la Foret des Spores et ses camps
		a(0, EssaiGobelins::chercher);
		for (int i = 0; i < 4; i++) {
			int n = i;
			a(20, () -> aller(n, 0, 40, 26, 0));
			a(280, () -> aller(n, 0, 24, 22, 0)); // de haut, face au portail
			photo(300, "camp" + n + "_haut");
			a(302, () -> aller(n, 0, 6, 15, 3));
			photo(320, "camp" + n + "_portail");
			a(322, () -> aller(n, 0, 4, 5, -3));
			photo(340, "camp" + n + "_centre");
			a(342, () -> aller(n, 14, 14, -4, 0));
			photo(360, "camp" + n + "_cote");
			a(362, () -> aller(n, -2, -4, -9.5, -7));
			photo(380, "camp" + n + "_salle");
			a(382, () -> aller(n, 30, 9, 34, 60));
			photo(410, "foret" + n);
			fin += 415;
		}
	}

	private static final List<int[]> CAMPS = new ArrayList<>();
	private static int sol;

	private static ServerWorld dimension() {
		return Minecraft.getInstance().getIntegratedServer()
				.getWorld(RegistryKey.getOrCreateKey(Registry.WORLD_KEY, new ResourceLocation("lemopemodv2", "arcanum_mortem")));
	}

	/** Deux camps ordinaires et deux camps royaux prevus en pleine Foret des Spores. */
	private static void chercher() {
		cmds("gamemode spectator @a", "execute in lemopemodv2:arcanum_mortem run time set 6000");
		ServerWorld w = dimension();
		int[] reste = {2, 2};
		int spores = 0, total = 0;
		for (int rayon = 0; rayon < 60; rayon++)
			for (int gx = -rayon; gx <= rayon; gx++)
				for (int gz = -rayon; gz <= rayon; gz++) {
					if (Math.max(Math.abs(gx), Math.abs(gz)) != rayon)
						continue;
					int[] c = CampGobelins.plan(w.getSeed(), gx * CampGobelins.MAILLE, gz * CampGobelins.MAILLE);
					Biome b = w.getChunkProvider().getChunkGenerator().getBiomeProvider().getNoiseBiome(c[0] >> 2, 16, c[1] >> 2);
					total++;
					if (!ForetSpores.ID.equals(w.func_241828_r().getRegistry(Registry.BIOME_KEY).getKey(b)))
						continue;
					spores++;
					if (reste[c[3]]-- > 0)
						CAMPS.add(c);
				}
		EssaiVisuel.log("foret des spores : " + spores + " points sur " + total + ", camps choisis " + CAMPS.size());
	}

	/** Place le joueur en (x, y, z) dans le repere du camp (portail au sud), le regard vers le centre decale de vz. */
	private static void aller(int n, double x, double y, double z, double vz) {
		if (n >= CAMPS.size())
			return;
		int[] c = CAMPS.get(n);
		IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
		s.execute(() -> {
			sol = dimension().getChunk(c[0] >> 4, c[1] >> 4).getTopBlockY(net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, c[0] & 15, c[1] & 15) - 1;
			EssaiVisuel.log("camp " + n + (c[3] == 1 ? " royal" : "") + " en " + c[0] + " " + sol + " " + c[1] + ", habitants "
					+ dimension().getEntities().filter(e -> e instanceof Gobelin && e.getDistanceSq(c[0], e.getPosY(), c[1]) < 400).count());
			double px = x, pz = z, wz = vz, wx = 0;
			for (int i = 0; i < c[2]; i++) {
				double t = px;
				px = -pz;
				pz = t;
				t = wx;
				wx = -wz;
				wz = t;
			}
			EssaiVisuel.cmd(s, String.format(java.util.Locale.ROOT, "execute in lemopemodv2:arcanum_mortem run tp @a %.1f %.1f %.1f facing %.1f %.1f %.1f", c[0] + 0.5 + px,
					sol + y, c[1] + 0.5 + pz, c[0] + 0.5 + wx, sol + (y < -2 ? -6.5 : 1.5), c[1] + 0.5 + wz));
		});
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
