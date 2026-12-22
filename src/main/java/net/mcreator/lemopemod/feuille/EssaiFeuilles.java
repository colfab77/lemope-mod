package net.mcreator.lemopemod.feuille;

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
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.gobelin.ForetSpores;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;

import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

/**
 * Essai visuel du peuple des feuilles et du clan des champignons (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=feuilles, sur
 * GitHub) : chaque rang en action, les cavaliers, une bataille, puis le Jardin des Geants, ses cites et les bastions.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiFeuilles {
	private EssaiFeuilles() {
	}

	private static final String[] FEUILLUS = {"feuille_lancier", "feuille_duelliste", "feuille_tireur", "feuille_mage", "feuille_reine"},
			CHAMPIGNONS = {"champignon_trouffion", "champignon_piquier", "champignon_grenadier", "champignon_chamane", "champignon_brute", "champignon_chef"},
			BETES = {"feuillage_moineau", "feuillage_scolopendre", "feuillage_araignee", "feuillage_colibri"};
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

	private static void rangee(String nom, String[] qui, double x, double ecart, double z) {
		String[] l = new String[qui.length];
		for (int i = 0; i < qui.length; i++)
			l[i] = invoquer(qui[i], x - i * ecart, z, FACE);
		scene(PointOfView.FIRST_PERSON, l);
		photo(45, nom);
		fin += 50;
	}

	private static void gros_plan(String nom, double loin, byte... gestes) {
		scene(PointOfView.FIRST_PERSON, invoquer(nom, 0.5 + loin * 0.3, loin, FACE), invoquer(nom, 0.5 - loin * 0.3, loin, PROFIL));
		photo(40, nom + "_repos");
		int t = 44;
		for (byte g : gestes) {
			agir(t, RatTribuEntity.class, e -> {
				if (g != 0)
					e.world.setEntityState(e, g);
				else
					e.swingArm(Hand.MAIN_HAND);
			});
			film(nom + "_geste" + g, t + 7, t + 13, t + 20);
			t += 42;
		}
		fin += t;
	}

	private static void preparer() {
		rangee("feuillus", FEUILLUS, 5.5, 2.5, 7.5);
		rangee("champignons", CHAMPIGNONS, 7, 2.7, 8.5);
		rangee("betes", BETES, 12.5, 8, 15);
		byte coup = 0;
		gros_plan("feuille_lancier", 5, coup, RatTribuEntity.ANIM_BLOQUE);
		gros_plan("feuille_duelliste", 5, coup, RatTribuEntity.ANIM_TIR);
		gros_plan("feuille_tireur", 5, coup, RatTribuEntity.ANIM_TIR_ARC);
		gros_plan("feuille_mage", 5, RatTribuEntity.ANIM_SORT);
		gros_plan("feuille_reine", 6.5, RatTribuEntity.ANIM_SORT, RatTribuEntity.ANIM_TIR);
		gros_plan("champignon_trouffion", 4.5, coup);
		gros_plan("champignon_piquier", 5, coup);
		gros_plan("champignon_grenadier", 4.5, coup, RatTribuEntity.ANIM_TIR);
		gros_plan("champignon_chamane", 4.5, RatTribuEntity.ANIM_SORT);
		gros_plan("champignon_brute", 6.5, coup);
		gros_plan("champignon_chef", 8.5, coup, RatTribuEntity.ANIM_TIR, RatTribuEntity.ANIM_SORT);
		// les cavaliers, sur leur selle
		String[][] cavaliers = {{"feuillage_araignee", "feuille_lancier"}, {"feuillage_scolopendre", "feuille_duelliste"}, {"feuillage_moineau", "feuille_tireur"}};
		for (String[] c : cavaliers) {
			String nbt = ",Selle:1b,Passengers:[{id:\"lemopemodv2:" + c[1] + "\",NoAI:1b}]";
			scene(PointOfView.FIRST_PERSON, invoquer(c[0], 4, 8, FACE + nbt), invoquer(c[0], -3.5, 8, PROFIL + nbt));
			photo(45, "cavalier_" + c[1]);
			fin += 50;
		}
		// le joueur en selle, vu de dos
		for (int i = 0; i < 3; i++) {
			String b = BETES[i];
			scene(PointOfView.THIRD_PERSON_BACK, invoquer(b, 0.5, 4, "NoAI:1b,Selle:1b"));
			agir(20, MontureFeuille.class, e -> {
				PlayerEntity j = e.world.getClosestPlayer(e, 30);
				if (j != null) {
					e.apprivoiser(j);
					j.startRiding(e, true);
				}
			});
			photo(50, "joueur_" + b);
			a(52, () -> Minecraft.getInstance().player.stopRiding());
			fin += 58;
		}
		// la guerre, avec leur intelligence
		scene(PointOfView.FIRST_PERSON, "difficulty normal", "summon lemopemodv2:feuille_lancier 6 100 8 {}", "summon lemopemodv2:feuille_duelliste 7 100 11 {}",
				"summon lemopemodv2:feuille_tireur 9 100 14 {}", "summon lemopemodv2:feuille_mage 9 100 9 {}", "summon lemopemodv2:champignon_trouffion -5 100 8 {}",
				"summon lemopemodv2:champignon_piquier -6 100 11 {}", "summon lemopemodv2:champignon_grenadier -8 100 14 {}",
				"summon lemopemodv2:champignon_chamane -8 100 9 {}", "summon lemopemodv2:champignon_brute -6 100 13 {}");
		film("bataille1", 25, 40, 55);
		film("bataille2", 75, 95, 115);
		fin += 120;
		scene(PointOfView.FIRST_PERSON, "summon lemopemodv2:feuille_reine 5 100 12 {}", "summon lemopemodv2:champignon_chef -4 100 12 {}");
		film("chefs1", 40, 60, 80);
		film("chefs2", 100, 125, 150);
		fin += 155;
		// le Jardin des Geants, ses cites, et les bastions
		a(0, EssaiFeuilles::chercher);
		for (int i = 0; i < 4; i++) {
			int n = i;
			String nom = i < 2 ? "cite" + i : "bastion" + (i - 2);
			a(20, () -> aller(n, 0, 40, 30, 0));
			a(300, () -> aller(n, 0, 26, 30, 0));
			photo(330, nom + "_haut");
			a(332, () -> aller(n, 0, 5, 19, 2));
			photo(352, nom + "_entree");
			a(354, () -> aller(n, 0, 4, 9, -6));
			photo(374, nom + "_centre");
			a(376, () -> aller(n, 0, 4, 1, -8));
			photo(396, nom + "_fond");
			a(398, () -> aller(n, 18, 14, -4, 0));
			photo(418, nom + "_cote");
			a(420, () -> aller(n, 30, 6, 26, 60));
			photo(450, nom + "_paysage1");
			a(452, () -> aller(n, -26, 16, 34, 70));
			photo(482, nom + "_paysage2");
			fin += 487;
		}
	}

	private static final List<int[]> LIEUX = new ArrayList<>();
	private static int sol;

	private static ServerWorld dimension() {
		return Minecraft.getInstance().getIntegratedServer()
				.getWorld(RegistryKey.getOrCreateKey(Registry.WORLD_KEY, new ResourceLocation("lemopemodv2", "arcanum_mortem")));
	}

	/** Une cite royale et une cite ordinaire, un quartier general et un bastion ordinaire. */
	private static void chercher() {
		cmds("gamemode spectator @a", "execute in lemopemodv2:arcanum_mortem run time set 6000");
		ServerWorld w = dimension();
		int[][] choix = new int[4][];
		int[] points = new int[3];
		for (int rayon = 0; rayon < 70; rayon++)
			for (int gx = -rayon; gx <= rayon; gx++)
				for (int gz = -rayon; gz <= rayon; gz++) {
					if (Math.max(Math.abs(gx), Math.abs(gz)) != rayon)
						continue;
					points[2]++;
					int[] c = CiteFeuilles.plan(w.getSeed(), gx * CiteFeuilles.MAILLE, gz * CiteFeuilles.MAILLE);
					if (dans(w, c, JardinGeants.ID)) {
						points[0]++;
						if (choix[1 - c[3]] == null)
							choix[1 - c[3]] = c;
					}
					c = Bastion.plan(w.getSeed(), gx * Bastion.MAILLE, gz * Bastion.MAILLE);
					if (dans(w, c, ForetSpores.ID) && Bastion.proche(w.getSeed(), c[0], c[1], 5)) {
						points[1]++;
						if (choix[3 - c[3]] == null)
							choix[3 - c[3]] = c;
					}
				}
		for (int[] c : choix)
			LIEUX.add(c);
		EssaiVisuel.log("cites possibles " + points[0] + ", bastions possibles " + points[1] + ", carres regardes " + points[2]);
	}

	/** Le centre et les quatre cotes sont dans ce biome. */
	private static boolean dans(ServerWorld w, int[] c, ResourceLocation id) {
		for (int[] d : new int[][]{{0, 0}, {28, 0}, {-28, 0}, {0, 28}, {0, -28}}) {
			Biome b = w.getChunkProvider().getChunkGenerator().getBiomeProvider().getNoiseBiome(c[0] + d[0] >> 2, 16, c[1] + d[1] >> 2);
			if (!id.equals(w.func_241828_r().getRegistry(Registry.BIOME_KEY).getKey(b)))
				return false;
		}
		return true;
	}

	/** Place le joueur en (x, y, z) dans le repere du camp (portail au sud), le regard vers le centre decale de vz. */
	private static void aller(int n, double x, double y, double z, double vz) {
		if (n >= LIEUX.size() || LIEUX.get(n) == null)
			return;
		int[] c = LIEUX.get(n);
		IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
		s.execute(() -> {
			sol = dimension().getChunk(c[0] >> 4, c[1] >> 4).getTopBlockY(net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, c[0] & 15, c[1] & 15);
			EssaiVisuel.log("lieu " + n + " en " + c[0] + " " + sol + " " + c[1] + ", habitants "
					+ dimension().getEntities().filter(e -> e instanceof RatTribuEntity && e.getDistanceSq(c[0], e.getPosY(), c[1]) < 400).count());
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
					sol + y, c[1] + 0.5 + pz, c[0] + 0.5 + wx, sol + 2.5, c[1] + 0.5 + wz));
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
