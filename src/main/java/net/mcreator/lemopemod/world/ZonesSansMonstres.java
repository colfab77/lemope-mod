package net.mcreator.lemopemod.world;

import net.minecraftforge.fml.event.server.FMLServerStoppedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;

import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.RegistryKey;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.EntityClassification;

import java.util.Map;
import java.util.HashMap;

/**
 * Zones ou aucun monstre n'apparait tout seul, autour d'un bloc (pierre runique de garde, veilleuse de cuivre).
 * Le bloc se declare a chaque tick programme (il se retrouve donc tout seul apres un redemarrage) et se retire quand on le casse.
 * Les cages a monstres, les oeufs et les invocations marchent toujours.
 */
@Mod.EventBusSubscriber
public final class ZonesSansMonstres {
	/** Par monde : la place du bloc et son rayon. */
	private static final Map<RegistryKey<World>, Map<BlockPos, Integer>> ZONES = new HashMap<>();

	private ZonesSansMonstres() {
	}

	public static void declarer(World w, BlockPos pos, int rayon) {
		ZONES.computeIfAbsent(w.getDimensionKey(), k -> new HashMap<>()).put(pos.toImmutable(), rayon);
	}

	public static void retirer(World w, BlockPos pos) {
		Map<BlockPos, Integer> zones = ZONES.get(w.getDimensionKey());
		if (zones != null)
			zones.remove(pos);
	}

	/** En solo, on peut ouvrir un autre monde sans quitter le jeu : ses zones ne sont pas les memes. */
	@SubscribeEvent
	public static void surArret(FMLServerStoppedEvent e) {
		ZONES.clear();
	}

	@SubscribeEvent
	public static void surApparition(LivingSpawnEvent.CheckSpawn e) {
		SpawnReason r = e.getSpawnReason();
		if (r != SpawnReason.NATURAL && r != SpawnReason.CHUNK_GENERATION && r != SpawnReason.PATROL && r != SpawnReason.REINFORCEMENT)
			return;
		if (!(e.getEntityLiving() instanceof IMob) && e.getEntityLiving().getType().getClassification() != EntityClassification.MONSTER)
			return;
		IWorld iw = e.getWorld();
		if (!(iw instanceof World))
			return;
		Map<BlockPos, Integer> zones = ZONES.get(((World) iw).getDimensionKey());
		if (zones == null)
			return;
		for (Map.Entry<BlockPos, Integer> z : zones.entrySet()) {
			double rayon = z.getValue();
			if (z.getKey().distanceSq(e.getX(), e.getY(), e.getZ(), true) <= rayon * rayon) {
				e.setResult(Event.Result.DENY);
				return;
			}
		}
	}
}
