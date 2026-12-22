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
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ocean.Ocean;

/**
 * Essai visuel de l'ocean (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=ocean, sur GitHub) :
 * les sirenes et le kraken dans un bassin, ses quatre attaques, puis le vrai lagon et la vraie fosse dans la dimension.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiOcean {
	private EssaiOcean() {
	}

	private static int tic = -1;
	private static final String VIDE = "kill @e[type=!minecraft:player]";

	private static String pose(String type, double x, double y, double z, String plus) {
		return "summon lemopemodv2:" + type + " " + x + " " + y + " " + z + " {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]" + plus + "}";
	}

	/** Chaque etape : au tic donne, des commandes, puis une capture un peu plus tard. */
	private static final Object[][] ETAPES = {
			{20, new String[]{"gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
					"gamerule doWeatherCycle false", "gamemode creative @a", "time set 6000", "weather clear", "fill -24 99 -24 24 99 40 minecraft:sand",
					"effect give @a minecraft:night_vision 9999 0 true", "effect give @a minecraft:water_breathing 9999 0 true", "tp @a 0.5 100 0.5 0 0"}, null},
			{120, new String[]{VIDE, "summon minecraft:pig 0.5 100 6 {NoAI:1b}", pose("sirene_chanteuse", -2, 100, 5, ""), pose("sirene_gardienne", 2.5, 100, 5, "")}, "o01_sirenes"},
			{210, new String[]{VIDE, pose("sirene_chanteuse", -3, 100, 6, ",Robe:1"), pose("sirene_gardienne", 0, 100, 6, ",Robe:1"), pose("sirene_chanteuse", 3, 100, 6, ",Robe:2")}, "o02_robes"},
			{300, new String[]{VIDE, pose("kraken", 0.5, 100, 30, ""), "tp @a 0.5 104 2 0 -8"}, "o03_kraken"},
			{390, new String[]{VIDE, "fill -20 100 -4 20 111 40 minecraft:water", "fill -20 112 -4 20 122 40 minecraft:water", "summon lemopemodv2:kraken 0.5 100 28 {Rotation:[180f,0f]}",
					"summon minecraft:drowned 0.5 106 16 {NoAI:1b,PersistenceRequired:1b,Tags:[\"proie\"]}", "tp @a 0.5 106 3 0 0"}, "o04_kraken_eau"},
			{500, new String[]{VIDE, "summon lemopemodv2:sirene_gardienne -2 104 9", "summon lemopemodv2:sirene_chanteuse 2 104 9", "summon minecraft:drowned 4 104 14"}, "o05_sirenes_eau"},
	};

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		IntegratedServer s = mc.getIntegratedServer();
		if (mc.player == null || mc.world == null || s == null)
			return;
		tic++;
		mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
		for (Object[] et : ETAPES) {
			int t = (Integer) et[0];
			if (tic == t) {
				for (String c : (String[]) et[1])
					EssaiVisuel.cmd(s, c);
				EssaiVisuel.log("ocean etape " + t);
			}
			if (et[2] != null && tic == t + 60)
				photo(mc, (String) et[2]);
		}
		// les quatre gestes du kraken, joues l'un apres l'autre (80 = fouet)
		int g = tic - 600;
		if (g == 0) {
			EssaiVisuel.cmd(s, VIDE);
			EssaiVisuel.cmd(s, pose("kraken", 0.5, 100, 28, ""));
			EssaiVisuel.cmd(s, "setblock 0 106 2 minecraft:barrier");
			EssaiVisuel.cmd(s, "tp @a 0.5 107 2.5 0 5");
		}
		int[] impact = {18, 30, 18, 50};
		for (int k = 0; k < 4; k++) {
			final byte etat = (byte) (80 + k);
			if (g == 60 + k * 120)
				s.execute(() -> {
					for (ServerWorld w : s.getWorlds())
						w.getEntities().filter(x -> x.getType() == Ocean.kraken).forEach(x -> w.setEntityState(x, etat));
				});
			if (g == 60 + k * 120 + impact[k])
				photo(mc, "p0" + (k + 1) + "_geste");
		}
		// la vraie dimension : le lagon vu du ciel, sous l'eau, puis la fosse et son habitant
		if (tic == 370 || tic == 440 || tic == 480)
			s.execute(() -> {
				for (ServerWorld w : s.getWorlds())
					w.getEntities().filter(x -> x.getType() == Ocean.kraken).forEach(x -> EssaiVisuel.log("kraken age " + x.ticksExisted + " en " + x.getPositionVec() + " maison "
							+ x.writeWithoutTypeId(new net.minecraft.nbt.CompoundNBT()).get("Maison") + " cible " + ((net.minecraft.entity.MobEntity) x).getAttackTarget()));
			});
		// les sirenes de pres, sur une estrade au-dessus de l'eau
		if (tic == 1000)
			for (String c : new String[]{VIDE, "fill -8 149 -8 8 149 12 minecraft:sand", pose("sirene_chanteuse", -1.6, 150, 5, ""), pose("sirene_gardienne", 1.6, 150, 5, ""),
					pose("sirene_chanteuse", -4.5, 150, 8, ",Robe:1"), pose("sirene_gardienne", 0, 150, 9, ",Robe:1"), pose("sirene_chanteuse", 4.5, 150, 8, ",Robe:2"), "tp @a 0.5 150 0.5 0 0"})
				EssaiVisuel.cmd(s, c);
		if (tic == 1090)
			photo(mc, "p05_sirenes");
		if (tic == 1100)
			s.execute(() -> recenser(s));
		if (tic == 1140) {
			EssaiVisuel.cmd(s, "gamemode creative @a");
			s.execute(() -> aller(s, -2224, 85, 1456, 45, 25));
		}
		if (tic == 1540)
			photo(mc, "q01_lagon");
		if (tic == 1550)
			s.execute(() -> aller(s, -2200, 59, 1456, 90, 12));
		if (tic == 1680)
			photo(mc, "q02_lagon_eau");
		if (tic == 1690)
			s.execute(() -> aller(s, -2512, 85, -880, 45, 25));
		if (tic == 2060)
			photo(mc, "q03_fosse");
		// un vrai combat : le joueur, en survie mais tres resistant, devant le kraken installe tout seul
		if (tic == 2070) {
			EssaiVisuel.cmd(s, "gamemode survival @a");
			EssaiVisuel.cmd(s, "effect give @a minecraft:resistance 9999 3 true");
			EssaiVisuel.cmd(s, "effect give @a minecraft:health_boost 9999 20 true");
			EssaiVisuel.cmd(s, "effect give @a minecraft:instant_health 1 10 true");
			s.execute(() -> {
				ServerWorld w = dimension(s);
				net.minecraft.entity.Entity[] k = w.getEntities().filter(x -> x.getType() == Ocean.kraken).toArray(net.minecraft.entity.Entity[]::new);
				EssaiVisuel.log("krakens trouves : " + k.length);
				if (k.length > 0)
					for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
						j.teleport(w, k[0].getPosX(), k[0].getPosY() + 6, k[0].getPosZ() - 14, 0F, 0F);
			});
		}
		if (tic >= 2100 && tic < 2900 && tic % 20 == 0)
			s.execute(() -> {
				for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
					for (net.minecraft.entity.Entity x : j.world.getEntitiesWithinAABB(net.mcreator.lemopemod.ocean.KrakenEntity.class, j.getBoundingBox().grow(48)))
						EssaiVisuel.log("combat " + tic + " vie du joueur " + j.getHealth() + " a " + (int) j.getDistance(x) + " blocs, y joueur " + (int) j.getPosY() + " kraken " + x.getPosition()
								+ " cible " + (((net.minecraft.entity.MobEntity) x).getAttackTarget() != null) + " nage " + ((net.mcreator.lemopemod.ocean.KrakenEntity) x).nage() + " monture " + (j.getRidingEntity() != null) + " effets " + j.getActivePotionEffects().size());
			});
		if (tic == 2500)
			s.execute(() -> {
				for (ServerPlayerEntity j : s.getPlayerList().getPlayers()) {
					net.minecraft.entity.Entity h = net.mcreator.lemopemod.bestiaire.Bestiaire.hippocampe.create(j.world);
					h.setPosition(j.getPosX(), j.getPosY(), j.getPosZ());
					j.world.addEntity(h);
					EssaiVisuel.log("sur l'hippocampe : " + j.startRiding(h, true));
				}
			});
		if (tic >= 2000 && tic < 2070 && tic % 20 == 0)
			s.execute(() -> dimension(s).getEntities().filter(x -> x.getType() == Ocean.kraken).forEach(x -> EssaiVisuel.log("ronde du kraken : " + x.getPositionVec())));
		if (tic >= 2150 && tic <= 2850 && tic % 100 == 50)
			photo(mc, "r" + tic);
		if (tic == 2920) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}

	private static ServerWorld dimension(IntegratedServer s) {
		return s.getWorld(RegistryKey.getOrCreateKey(Registry.WORLD_KEY, new ResourceLocation("lemopemodv2", "arcanum_mortem")));
	}

	/** Part de chaque biome dans la dimension, sur un carre de 25 600 blocs. */
	private static void recenser(IntegratedServer s) {
		ServerWorld w = dimension(s);
		java.util.Map<String, Integer> n = new java.util.TreeMap<>();
		for (int x = -100; x < 100; x++)
			for (int z = -100; z < 100; z++)
				n.merge(String.valueOf(w.func_241828_r().getRegistry(Registry.BIOME_KEY)
						.getKey(w.getChunkProvider().getChunkGenerator().getBiomeProvider().getNoiseBiome(x * 32, 0, z * 32))), 1, Integer::sum);
		for (java.util.Map.Entry<String, Integer> b : n.entrySet())
			EssaiVisuel.log("part " + b.getKey() + " " + b.getValue() / 400F + " %");
	}

	private static void photo(Minecraft mc, String nom) {
		mc.gameSettings.hideGUI = true;
		mc.getToastGui().clear();
		if (mc.currentScreen != null)
			mc.displayGuiScreen(null);
		EssaiVisuel.capture(mc, nom + "_a");
	}

	/** Pose le joueur en l'air ou dans l'eau, sur un bloc invisible pour qu'il ne tombe pas. */
	private static void aller(IntegratedServer s, int x, int y, int z, float cap, float pente) {
		ServerWorld w = dimension(s);
		w.getChunk(x >> 4, z >> 4);
		w.setBlockState(new BlockPos(x, y - 1, z), net.minecraft.block.Blocks.BARRIER.getDefaultState());
		EssaiVisuel.log("fond a " + w.getHeight(Heightmap.Type.OCEAN_FLOOR, x + 3, z));
		for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
			j.teleport(w, x + 0.5, y, z + 0.5, cap, pente);
	}
}
