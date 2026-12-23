package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.RegistryKey;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.client.RenduLeger;

import java.util.TreeMap;
import java.util.Map;

/**
 * Mesure des lags (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=lag, sur GitHub) : le joueur reste deux minutes dans chaque
 * biome, le jour puis la nuit, avec les apparitions normales. On note le temps de calcul du serveur, les images par seconde et les creatures.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiLag {
	private EssaiLag() {
	}

	private static final String[] BIOMES = {"sanctuaire_verdoyant", "les_dunes_sans_fin", "froidhiver", "montblizard", "valleedu_blizzard", "givrelame"};
	private static final int DUREE = 2400, NUIT = 1500;
	private static int tic = -100, images;
	private static long debut, cubes;

	@SubscribeEvent
	public static void onImage(TickEvent.RenderTickEvent e) {
		if (e.phase == TickEvent.Phase.END)
			images++;
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		IntegratedServer s = mc.getIntegratedServer();
		if (mc.player == null || mc.world == null || s == null)
			return;
		tic++;
		if (tic == -90) {
			mc.gameSettings.renderDistanceChunks = 10;
			mc.gameSettings.framerateLimit = 260;
			mc.getMainWindow().setFramerateLimit(260);
			for (String c : new String[]{"gamerule sendCommandFeedback false", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "difficulty normal",
					"gamemode creative @a", "weather clear"})
				EssaiVisuel.cmd(s, c);
		}
		if (tic < 0)
			return;
		int n = tic / DUREE, t = tic % DUREE;
		if (n >= BIOMES.length) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
			return;
		}
		String biome = BIOMES[n];
		if (t == 0) {
			EssaiVisuel.cmd(s, "time set 6000");
			s.execute(() -> aller(s, biome));
		}
		if (t == NUIT)
			EssaiVisuel.cmd(s, "time set 18000");
		if (t == NUIT - 500 || t == DUREE - 460) {
			images = 0;
			debut = System.nanoTime();
			EssaiVisuel.cmd(s, "debug start");
		}
		if (t == NUIT - 100 || t == DUREE - 100) {
			String quand = biome + (t < NUIT ? " jour" : " nuit");
			double ips = images / ((System.nanoTime() - debut) / 1e9);
			EssaiVisuel.cmd(s, "debug stop");
			s.execute(() -> noter(s, quand, ips));
		}
		// le meme endroit, vu dans quatre directions, sans puis avec le dessin allege
		if (t >= NUIT + 100 && t < NUIT + 420) {
			int k = (t - NUIT - 100) % 80, sens = (t - NUIT - 100) / 80;
			mc.player.rotationYaw = sens * 90;
			if (k == 0 || k == 40) {
				RenduLeger.Etat.actif = k == 40;
				images = 0;
				cubes = RenduLeger.Etat.dessines;
				debut = System.nanoTime();
			}
			if (k == 39 || k == 79)
				EssaiVisuel.log(String.format(java.util.Locale.ROOT, "LAG %s vers %d, dessin %s : %.1f images/s, %d cubes par image", biome, sens * 90,
						k == 79 ? "allege" : "complet", images / ((System.nanoTime() - debut) / 1e9), (RenduLeger.Etat.dessines - cubes) / Math.max(1, images)));
		}
		// deux betes de pres, dessin complet puis allege : elles doivent etre identiques
		if (n == 1) {
			if (t == DUREE - 58) {
				EssaiVisuel.cmd(s, "execute as @p at @s run summon lemopemodv2:louplicorn ~-2 ~1 ~5 {NoAI:1b,NoGravity:1b,Rotation:[180f,0f]}");
				EssaiVisuel.cmd(s, "execute as @p at @s run summon lemopemodv2:kobold_chef ~2 ~1 ~5 {NoAI:1b,NoGravity:1b,Rotation:[180f,0f]}");
				mc.player.rotationYaw = 0;
				mc.gameSettings.hideGUI = true;
			}
			if (t == DUREE - 30 || t == DUREE - 14)
				RenduLeger.Etat.actif = t == DUREE - 14;
			if (t == DUREE - 18 || t == DUREE - 2)
				EssaiVisuel.capture(mc, t == DUREE - 18 ? "pres_1_complet_a" : "pres_2_allege_a");
		}
		if (t == DUREE - 60)
			EssaiVisuel.capture(mc, "lag_" + biome + "_a");
	}

	private static ServerWorld dimension(IntegratedServer s) {
		return s.getWorld(RegistryKey.getOrCreateKey(Registry.WORLD_KEY, new ResourceLocation("lemopemodv2", "arcanum_mortem")));
	}

	private static boolean est(ServerWorld w, String biome, int x, int z) {
		ResourceLocation r = w.func_241828_r().getRegistry(Registry.BIOME_KEY)
				.getKey(w.getChunkProvider().getChunkGenerator().getBiomeProvider().getNoiseBiome(x >> 2, 0, z >> 2));
		return r != null && biome.equals(r.getPath());
	}

	/** Le premier endroit entoure de ce biome sur 96 blocs. */
	private static void aller(IntegratedServer s, String biome) {
		ServerWorld w = dimension(s);
		for (int r = 0; r < 160; r++)
			for (int a = -r; a <= r; a++)
				for (int[] c : new int[][]{{a, -r}, {a, r}, {-r, a}, {r, a}}) {
					int x = c[0] * 64, z = c[1] * 64;
					if (!est(w, biome, x, z) || !est(w, biome, x + 96, z) || !est(w, biome, x - 96, z) || !est(w, biome, x, z + 96) || !est(w, biome, x, z - 96))
						continue;
					w.getChunk(x >> 4, z >> 4);
					int y = w.getHeight(Heightmap.Type.MOTION_BLOCKING, x, z);
					for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
						j.teleport(w, x + 0.5, y, z + 0.5, 0, 10);
					EssaiVisuel.log("LAG " + biome + " en " + new BlockPos(x, y, z));
					return;
				}
		EssaiVisuel.log("LAG " + biome + " introuvable");
	}

	private static void noter(IntegratedServer s, String quand, double ips) {
		ServerWorld w = dimension(s);
		long total = 0, pire = 0;
		for (long d : s.tickTimeArray) {
			total += d;
			pire = Math.max(pire, d);
		}
		Map<String, Integer> n = new TreeMap<>();
		int tout = 0, permanents = 0;
		for (Entity x : (Iterable<Entity>) w.getEntities()::iterator) {
			n.merge(String.valueOf(x.getType().getRegistryName()).replace("lemopemodv2:", ""), 1, Integer::sum);
			tout++;
			if (x instanceof net.minecraft.entity.MobEntity && ((net.minecraft.entity.MobEntity) x).isNoDespawnRequired())
				permanents++;
		}
		EssaiVisuel.log(String.format(java.util.Locale.ROOT, "LAG %s : %.1f ms par tick (pire %.0f), %.1f images/s, %d entites dont %d permanentes, %d troncons",
				quand, total / 1e6 / s.tickTimeArray.length, pire / 1e6, ips, tout, permanents, w.getChunkProvider().getLoadedChunkCount()));
		EssaiVisuel.log("LAG " + quand + " : " + n);
	}
}
