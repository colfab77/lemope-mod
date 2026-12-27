package net.mcreator.lemopemod.magie;

import net.minecraftforge.fml.event.server.FMLServerStoppingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

import java.util.Map;
import java.util.List;
import java.util.Iterator;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Ce que la magie change dans le monde pour un moment :
 *  - les blocs temporaires (mur, pilier, glace, eau, ronces, neige...) qui reprennent leur état d'origine à la fin,
 *    même si le serveur s'arrête avant (tout est remis en place à l'arrêt) ;
 *  - les actions à retardement (sauts de la chaîne d'éclairs, chute des météores...).
 * Règle : un sort ne casse jamais une construction, il ne remplace que de l'air ou du végétal (ou le sol nu pour la patinoire).
 */
@Mod.EventBusSubscriber
public final class MagieMonde {
	private MagieMonde() {
	}

	private static final class Temp {
		final World w;
		final BlockPos pos;
		final BlockState origine, pose;
		long fin;

		Temp(World w, BlockPos pos, BlockState origine, BlockState pose, long fin) {
			this.w = w;
			this.pos = pos;
			this.origine = origine;
			this.pose = pose;
			this.fin = fin;
		}
	}

	private static final Map<String, Temp> TEMP = new HashMap<>();
	private static final List<Object[]> TACHES = new ArrayList<>();
	private static long tick;

	private static String cle(World w, BlockPos p) {
		return w.getDimensionKey().getLocation() + "|" + p.toLong();
	}

	/** Un bloc qu'on peut remplacer sans rien abîmer : air, herbe, fleurs, neige fine, feu, eau ou lave. */
	public static boolean libre(World w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		if (s.isAir() || s.getMaterial().isReplaceable())
			return w.getTileEntity(p) == null;
		return false;
	}

	/** Le sol naturel, qu'on peut changer un moment (patinoire, cratère, magma, sables) : jamais un bloc avec un contenu. */
	public static boolean solNaturel(World w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		if (w.getTileEntity(p) != null)
			return false;
		net.minecraft.block.Block b = s.getBlock();
		return b == Blocks.GRASS_BLOCK || b == Blocks.DIRT || b == Blocks.COARSE_DIRT || b == Blocks.PODZOL || b == Blocks.STONE
				|| b == Blocks.SAND || b == Blocks.RED_SAND || b == Blocks.GRAVEL || b == Blocks.SNOW_BLOCK || b == Blocks.NETHERRACK
				|| b == Blocks.ANDESITE || b == Blocks.DIORITE || b == Blocks.GRANITE || b == Blocks.MYCELIUM || b == Blocks.CLAY
				|| b == Blocks.TERRACOTTA || b == Blocks.SANDSTONE || b == Blocks.SOUL_SAND || b == Blocks.SOUL_SOIL || b == Blocks.FARMLAND
				|| b == Blocks.GRASS_PATH || net.mcreator.lemopemod.deco.SolsBiomes.naturel(s);
	}

	/** Pose un bloc pour un moment. Renvoie faux si la place n'est pas libre. */
	public static boolean poser(World w, BlockPos p, BlockState etat, int ticks) {
		return poser(w, p, etat, ticks, false);
	}

	public static boolean poser(World w, BlockPos p, BlockState etat, int ticks, boolean surSol) {
		if (w.isRemote || !w.isBlockLoaded(p) || p.getY() < 1 || p.getY() > 254)
			return false;
		String k = cle(w, p);
		Temp t = TEMP.get(k);
		long fin = tick + ticks;
		if (t != null) {
			// déjà un bloc de sort ici : on prolonge seulement s'il est du même genre
			if (w.getBlockState(p) == t.pose && t.pose == etat) {
				t.fin = Math.max(t.fin, fin);
				return true;
			}
			return false;
		}
		if (!(libre(w, p) || surSol && solNaturel(w, p)))
			return false;
		BlockState avant = w.getBlockState(p);
		if (avant == etat)
			return false;
		w.setBlockState(p, etat, 3);
		TEMP.put(k, new Temp(w, p.toImmutable(), avant, etat, fin));
		return true;
	}

	public static boolean estTemporaire(World w, BlockPos p) {
		return TEMP.containsKey(cle(w, p));
	}

	/** Un bloc de sort qu'on casse ne donne rien : il retourne simplement à son état d'origine (pas de duplication). */
	@SubscribeEvent
	public static void onCasse(net.minecraftforge.event.world.BlockEvent.BreakEvent e) {
		if (!(e.getWorld() instanceof World) || e.getWorld().isRemote())
			return;
		World w = (World) e.getWorld();
		Temp t = TEMP.remove(cle(w, e.getPos()));
		if (t == null)
			return;
		e.setCanceled(true);
		rendre(t, true);
	}

	/** Fait une action plus tard (en ticks). */
	public static void plusTard(int ticks, Runnable r) {
		TACHES.add(new Object[]{tick + Math.max(1, ticks), r});
	}

	private static boolean rendre(Temp t, boolean effet) {
		if (!t.w.isBlockLoaded(t.pos))
			return false;
		BlockState ici = t.w.getBlockState(t.pos);
		// on ne remet en place que si personne n'a changé le bloc entre-temps
		if (ici.getBlock() != t.pose.getBlock())
			return true;
		if (effet && t.w instanceof ServerWorld && !t.pose.isAir())
			((ServerWorld) t.w).spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, t.pose), t.pos.getX() + 0.5, t.pos.getY() + 0.5,
					t.pos.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.05);
		BlockState retour = t.origine;
		// l'eau ou la lave d'origine qui coulait revient comme air (elle recoulera d'elle-même)
		if (retour.getBlock() == Blocks.WATER && !retour.getFluidState().isSource())
			retour = Blocks.AIR.getDefaultState();
		t.w.setBlockState(t.pos, retour, 3);
		return true;
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ServerTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		tick++;
		if (!TEMP.isEmpty() && tick % 2 == 0) {
			Iterator<Temp> it = TEMP.values().iterator();
			while (it.hasNext()) {
				Temp t = it.next();
				// un bloc dans un tronçon déchargé attend que le tronçon revienne
				if (t.fin <= tick && rendre(t, true))
					it.remove();
			}
		}
		if (!TACHES.isEmpty()) {
			List<Object[]> prets = new ArrayList<>();
			Iterator<Object[]> it = TACHES.iterator();
			while (it.hasNext()) {
				Object[] t = it.next();
				if ((Long) t[0] <= tick) {
					prets.add(t);
					it.remove();
				}
			}
			for (Object[] t : prets)
				try {
					((Runnable) t[1]).run();
				} catch (Exception ex) {
					org.apache.logging.log4j.LogManager.getLogger("lemope").warn("Sort : action retardée en erreur", ex);
				}
		}
	}

	public static long maintenant() {
		return tick;
	}

	/** À l'arrêt du serveur ou au déchargement d'un monde : tout reprend sa place. */
	@SubscribeEvent
	public static void onArret(FMLServerStoppingEvent e) {
		for (Temp t : TEMP.values()) {
			try {
				t.w.getChunkAt(t.pos); // recharge le tronçon pour pouvoir remettre le bloc
			} catch (Exception ex) {
			}
			rendre(t, false);
		}
		TEMP.clear();
		TACHES.clear();
	}

	@SubscribeEvent
	public static void onDecharge(WorldEvent.Unload e) {
		IWorld w = e.getWorld();
		if (w.isRemote())
			return;
		Iterator<Temp> it = TEMP.values().iterator();
		while (it.hasNext()) {
			Temp t = it.next();
			if (t.w == w) {
				rendre(t, false);
				it.remove();
			}
		}
	}
}
