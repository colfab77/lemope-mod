package net.mcreator.lemopemod.world;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.RegistryKey;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;

import java.util.Map;
import java.util.HashMap;

/**
 * Minecraft ne compte pas dans sa limite les creatures qui ne disparaissent jamais (dragons, reine tortue, T-Rex squelettique...) :
 * il en ajoutait donc sans fin autour du joueur. Ici, une nouvelle n'apparait seule que s'il n'y en a pas deja une de son espece
 * a 128 blocs. Dans Arcanum Mortem, les hostiles sont aussi moins nombreux et plus varies.
 */
@Mod.EventBusSubscriber
public final class LimiteApparitions {
	private static final double RAYON = 128;

	/** Creatures hostiles autour de chaque joueur dans Arcanum Mortem (70 dans le jeu normal, mais les notres sont bien plus detaillees). */
	private static final int HOSTILES = 45, PAR_ESPECE = 12;
	private static final RegistryKey<World> DIMENSION = RegistryKey.getOrCreateKey(Registry.WORLD_KEY, new ResourceLocation("lemopemodv2", "arcanum_mortem"));
	private static final Map<EntityType<?>, Integer> COMPTE = new HashMap<>();
	private static int hostiles, joueurs;
	private static long compteA = Long.MIN_VALUE;

	private LimiteApparitions() {
	}

	/** Refaire le compte une fois par seconde suffit. */
	private static void compter(ServerWorld w) {
		long t = w.getGameTime();
		if (t >= compteA && t < compteA + 20)
			return;
		compteA = t;
		COMPTE.clear();
		hostiles = 0;
		joueurs = Math.max(1, (int) w.getPlayers().stream().filter(j -> !j.isSpectator()).count());
		w.getEntities().forEach(x -> {
			if (x.getType().getClassification() != EntityClassification.MONSTER || x instanceof MobEntity && ((MobEntity) x).isNoDespawnRequired())
				return;
			hostiles++;
			COMPTE.merge(x.getType(), 1, Integer::sum);
		});
	}

	/** Entre deux comptes, chaque hostile qui arrive est ajoute : des centaines de troncons essaient dans la meme seconde. */
	@SubscribeEvent
	public static void surArrivee(EntityJoinWorldEvent e) {
		if (e.getWorld().isRemote || e.getWorld().getDimensionKey() != DIMENSION || e.getEntity().getType().getClassification() != EntityClassification.MONSTER)
			return;
		hostiles++;
		COMPTE.merge(e.getEntity().getType(), 1, Integer::sum);
	}

	/** Avant de creer la bete (la creer pour la refuser couterait cher) : pas trop d'hostiles, ni douze fois la meme espece. */
	@SubscribeEvent
	public static void surChoix(WorldEvent.PotentialSpawns e) {
		if (e.getType() != EntityClassification.MONSTER || !(e.getWorld() instanceof ServerWorld))
			return;
		ServerWorld w = (ServerWorld) e.getWorld();
		if (w.getDimensionKey() != DIMENSION)
			return;
		compter(w);
		if (hostiles >= HOSTILES * joueurs)
			e.setCanceled(true);
		else
			e.getList().removeIf(s -> COMPTE.getOrDefault(s.type, 0) >= PAR_ESPECE * joueurs);
	}

	/** Les betes apprivoisees ne comptent pas : on peut croiser un sauvage pres de chez soi. */
	private static boolean apprivoise(MobEntity x) {
		return x instanceof TameableEntity && ((TameableEntity) x).isTamed();
	}

	@SubscribeEvent
	public static void surApparition(LivingSpawnEvent.CheckSpawn e) {
		if (e.getSpawnReason() != SpawnReason.NATURAL || !(e.getEntityLiving() instanceof MobEntity))
			return;
		MobEntity m = (MobEntity) e.getEntityLiving();
		ResourceLocation id = m.getType().getRegistryName();
		if (id == null || !"lemopemodv2".equals(id.getNamespace()) || !m.isNoDespawnRequired())
			return;
		AxisAlignedBB autour = new AxisAlignedBB(e.getX(), e.getY(), e.getZ(), e.getX(), e.getY(), e.getZ()).grow(RAYON);
		if (!m.world.getEntitiesWithinAABB(m.getClass(), autour, x -> x != m && x.getType() == m.getType() && !apprivoise(x)).isEmpty())
			e.setResult(Event.Result.DENY);
	}
}
