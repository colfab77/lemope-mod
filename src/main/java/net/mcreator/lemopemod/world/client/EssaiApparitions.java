package net.mcreator.lemopemod.world.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.spawner.PatrolSpawner;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.client.Minecraft;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.magie.client.EssaiVisuel;

import java.util.function.Consumer;
import java.util.UUID;
import java.util.TreeMap;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.Collections;
import java.util.ArrayList;

/**
 * Mesure (-Dlemope.essai.sorts=apparitions, sur GitHub) : a quelle distance du joueur les monstres apparaissent, en foret de chenes noirs.
 * Le meme travail fait la meme mesure dans Minecraft sans aucun mod (outils/apparitions/vanilla.js).
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiApparitions {
	private static final Map<UUID, SpawnReason> RAISONS = new HashMap<>();
	private static final Map<String, List<Double>> MESURES = new TreeMap<>();
	private static final List<Integer> QUAND = new ArrayList<>();
	private static final List<Consumer<ServerPlayerEntity>> QUOI = new ArrayList<>();
	private static int tic = -1, fin = 40;
	private static boolean mesure, chasser;
	private static BlockPos foret, sol, grotte;
	private static AxisAlignedBB maison;
	private static int arrives, dedans;
	private static final Map<Integer, Integer> GROUPES = new TreeMap<>();

	private EssaiApparitions() {
	}

	private static void s(int attendre, Consumer<ServerPlayerEntity> fait) {
		QUAND.add(fin);
		QUOI.add(fait);
		fin += attendre;
	}

	private static void cmds(int attendre, String... l) {
		s(attendre, p -> {
			for (String c : l)
				p.server.getCommandManager().handleCommand(p.server.getCommandSource(), c);
		});
	}

	private static void aller(ServerPlayerEntity p, BlockPos b) {
		p.teleport(p.getServerWorld(), b.getX() + 0.5, b.getY(), b.getZ() + 0.5, 0, 0);
	}

	private static void vider(ServerPlayerEntity p) {
		p.getServerWorld().getEntities().filter(x -> x instanceof IMob).forEach(Entity::remove);
	}

	private static void debut(int attendre) {
		s(attendre, p -> {
			vider(p);
			MESURES.clear();
			dedans = 0;
			mesure = true;
		});
	}

	private static void bilan(String quoi) {
		s(10, p -> {
			mesure = false;
			EssaiVisuel.log("APPARITIONS " + quoi + " joueur " + p.getPosition() + " biome " + p.world.func_242406_i(p.getPosition()).orElse(null));
			for (Map.Entry<String, List<Double>> m : MESURES.entrySet()) {
				List<Double> l = m.getValue();
				Collections.sort(l);
				EssaiVisuel.log(String.format("APPARITIONS   %s : %d, au plus pres %.1f, milieu %.1f, a moins de 24 blocs : %d", m.getKey(), l.size(), l.get(0),
						l.get(l.size() / 2), l.stream().filter(d -> d < 23.5).count()));
			}
			if (maison != null)
				EssaiVisuel.log("APPARITIONS   dans la maison : " + dedans);
			vider(p);
		});
	}

	private static void preparer() {
		cmds(5, "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule doMobSpawning true", "gamerule doPatrolSpawning false",
				"gamerule sendCommandFeedback false", "difficulty normal", "time set 18000", "weather clear", "gamemode creative @a");
		s(5, p -> {
			ServerWorld w = p.server.getWorld(World.OVERWORLD);
			foret = w.func_241116_a_(p.server.func_244267_aX().getRegistry(Registry.BIOME_KEY).getOrDefault(new ResourceLocation("dark_forest")), BlockPos.ZERO, 6400, 8);
			EssaiVisuel.log("APPARITIONS foret " + foret);
			w.getBiome(foret).getMobSpawnInfo().getSpawners(net.minecraft.entity.EntityClassification.MONSTER)
					.forEach(x -> EssaiVisuel.log("APPARITIONS liste du biome : " + x));
			p.teleport(w, foret.getX() + 0.5, 150, foret.getZ() + 0.5, 0, 0);
			p.server.getCommandManager().handleCommand(p.server.getCommandSource(), "spreadplayers " + foret.getX() + " " + foret.getZ() + " 0 4 false @a");
		});
		s(300, p -> chasser = true);
		s(20, p -> {
			sol = p.world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, p.getPosition().add(3, 0, 3));
			aller(p, sol);
		});
		debut(1600);
		bilan("nuit, foret, au sol");
		// --- dans une grotte : le premier creux noir sous la foret
		s(60, p -> {
			grotte = null;
			for (int r = 0; r < 60 && grotte == null; r++)
				for (int dx = -r; dx <= r && grotte == null; dx++)
					for (int dz = -r; dz <= r && grotte == null; dz++)
						if (Math.max(Math.abs(dx), Math.abs(dz)) == r)
							for (int y = 45; y > 11 && grotte == null; y--) {
								BlockPos b = new BlockPos(sol.getX() + dx, y, sol.getZ() + dz);
								if (p.world.isAirBlock(b) && p.world.isAirBlock(b.up()) && p.world.getBlockState(b.down()).isSolid() && p.world.getLight(b) == 0)
									grotte = b;
							}
			if (grotte != null)
				aller(p, grotte);
		});
		debut(3000);
		bilan("dans une grotte noire");
		cmds(20, "execute as @a at @s run fill ~-2 ~ ~-2 ~2 ~2 ~2 air", "execute as @a at @s run setblock ~ ~ ~5 spawner{SpawnData:{id:zombie},Delay:20,MinSpawnDelay:20,MaxSpawnDelay:40}");
		debut(600);
		bilan("grotte avec un generateur de monstres a 5 blocs");
		cmds(5, "execute as @a at @s run setblock ~ ~ ~5 air");
		// --- une maison de 11 x 11 en foret : noire puis eclairee ; joueur dedans, puis parti a 40 blocs
		s(40, p -> {
			String o = sol.getX() - 5 + " " + (sol.getY() - 1) + " " + (sol.getZ() - 5) + " " + (sol.getX() + 5) + " " + (sol.getY() + 4) + " " + (sol.getZ() + 5);
			p.server.getCommandManager().handleCommand(p.server.getCommandSource(), "fill " + o + " oak_planks hollow");
			aller(p, sol);
			maison = new AxisAlignedBB(sol).grow(5, 4, 5);
		});
		debut(1800);
		bilan("maison sans torche, joueur dedans");
		s(40, p -> aller(p, p.world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, sol.add(40, 0, 0))));
		debut(3600);
		bilan("maison sans torche, joueur a 40 blocs");
		s(40, p -> {
			for (int x = -3; x <= 3; x += 6)
				for (int z = -3; z <= 3; z += 6)
					p.world.setBlockState(sol.add(x, 0, z), Blocks.TORCH.getDefaultState());
		});
		debut(3600);
		bilan("maison avec 4 torches, joueur a 40 blocs");
		s(20, p -> aller(p, sol.up(5)));
		// --- les renforts : un zombie frappe en appelle un autre, en difficile
		s(20, p -> chasser = false);
		cmds(20, "difficulty hard", "time set 18000");
		debut(20);
		s(40, p -> {
			for (int i = 0; i < 60; i++) {
				ZombieEntity z = EntityType.ZOMBIE.create(p.world);
				z.setPosition(p.getPosX() + 1.5, p.getPosY(), p.getPosZ());
				p.world.addEntity(z);
				z.getAttribute(Attributes.ZOMBIE_SPAWN_REINFORCEMENTS).setBaseValue(1);
				z.setAttackTarget(p);
				z.attackEntityFrom(DamageSource.causePlayerDamage(p), 1);
				z.remove();
			}
		});
		bilan("zombie frappe, difficulte difficile");
		// --- les patrouilles de pillards : 400 essais du jeu, sans attendre dix minutes entre chaque
		cmds(20, "difficulty normal", "time set 150000", "gamerule doMobSpawning false", "gamerule doPatrolSpawning true");
		debut(20);
		for (int i = 0; i < 40; i++)
			s(4, p -> {
				for (int k = 0; k < 10; k++) {
					arrives = 0;
					new PatrolSpawner().func_230253_a_(p.getServerWorld(), true, true);
					if (arrives > 0)
						GROUPES.merge(arrives, 1, Integer::sum);
				}
				vider(p);
			});
		s(1, p -> EssaiVisuel.log("APPARITIONS taille des patrouilles (nombre de pillards = combien de fois) : " + GROUPES + ", difficulte locale "
				+ p.world.getDifficultyForLocation(p.getPosition()).getAdditionalDifficulty()));
		bilan("patrouilles de pillards, hors de toute tour");
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void demande(LivingSpawnEvent.CheckSpawn e) {
		if (mesure)
			RAISONS.put(e.getEntity().getUniqueID(), e.getSpawnReason());
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void arrive(EntityJoinWorldEvent e) {
		if (!mesure || e.getWorld().isRemote || e.isCanceled() || !(e.getEntity() instanceof IMob))
			return;
		arrives++;
		if (maison != null && maison.contains(e.getEntity().getPositionVec()))
			dedans++;
		ServerPlayerEntity p = ((ServerWorld) e.getWorld()).getPlayers().get(0);
		double d = Math.sqrt(p.getDistanceSq(e.getEntity()));
		String qui = RAISONS.getOrDefault(e.getEntity().getUniqueID(), null) + " " + e.getEntity().getType().getRegistryName();
		MESURES.computeIfAbsent(qui, k -> new ArrayList<>()).add(d);
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ServerTickEvent e) {
		IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
		if (e.phase != TickEvent.Phase.END || s == null || s.getPlayerList().getPlayers().isEmpty())
			return;
		ServerPlayerEntity p = s.getPlayerList().getPlayers().get(0);
		if (++tic == 0)
			preparer();
		if (chasser && tic % 200 == 0)
			vider(p);
		for (int i = 0; i < QUAND.size(); i++)
			if (QUAND.get(i) == tic)
				QUOI.get(i).accept(p);
		if (tic == fin + 20) {
			EssaiVisuel.log("FIN");
			Minecraft.getInstance().execute(() -> Minecraft.getInstance().shutdown());
		}
	}
}
