package net.mcreator.lemopemod.outils;

import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.Iterator;
import java.util.HashSet;
import java.util.HashMap;
import java.util.ArrayList;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.server.ServerWorld;

/**
 * Actions a faire "dans N ticks", cote serveur.
 * Remplace l'ancienne astuce MCreator (un ecouteur d'evenement cree pour chaque attente) :
 * ici une seule liste par monde, videe proprement quand le monde se ferme.
 */
@Mod.EventBusSubscriber
public final class Differe {
	private static final class Tache {
		final long quand;
		final Object cle;
		final Runnable action;

		Tache(long quand, Object cle, Runnable action) {
			this.quand = quand;
			this.cle = cle;
			this.action = action;
		}
	}

	private static final Map<ServerWorld, List<Tache>> TACHES = new HashMap<>();
	private static final Map<ServerWorld, Set<Object>> CLES = new HashMap<>();

	private Differe() {
	}

	/** Lance l'action dans 'ticks' ticks. */
	public static void plusTard(ServerWorld sw, int ticks, Runnable action) {
		TACHES.computeIfAbsent(sw, k -> new ArrayList<>()).add(new Tache(sw.getGameTime() + Math.max(1, ticks), null, action));
	}

	/**
	 * Pour les vieilles procedures MCreator (audit, section 5) : le monde arrive en IWorld. Cote client, ou sans
	 * monde serveur, l'attente est ignoree (avant, elle laissait un ecouteur en memoire).
	 */
	public static void plusTard(net.minecraft.world.IWorld w, int ticks, Runnable action) {
		ServerWorld sw = w instanceof ServerWorld ? (ServerWorld) w
				: w instanceof net.minecraft.world.IServerWorld ? ((net.minecraft.world.IServerWorld) w).getWorld() : null;
		if (sw != null)
			plusTard(sw, ticks, action);
	}

	/** Comme plusTard, mais ne fait rien si une action avec la meme cle attend deja. Renvoie true si l'action est ajoutee. */
	public static boolean plusTardUnique(ServerWorld sw, Object cle, int ticks, Runnable action) {
		if (!CLES.computeIfAbsent(sw, k -> new HashSet<>()).add(cle))
			return false;
		TACHES.computeIfAbsent(sw, k -> new ArrayList<>()).add(new Tache(sw.getGameTime() + Math.max(1, ticks), cle, action));
		return true;
	}

	@SubscribeEvent
	public static void onTick(TickEvent.WorldTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.world instanceof ServerWorld))
			return;
		ServerWorld sw = (ServerWorld) event.world;
		List<Tache> liste = TACHES.get(sw);
		if (liste == null || liste.isEmpty())
			return;
		long now = sw.getGameTime();
		List<Tache> pretes = new ArrayList<>();
		Iterator<Tache> it = liste.iterator();
		while (it.hasNext()) {
			Tache t = it.next();
			if (now >= t.quand) {
				pretes.add(t);
				it.remove();
			}
		}
		Set<Object> cles = CLES.get(sw);
		for (Tache t : pretes) {
			if (t.cle != null && cles != null)
				cles.remove(t.cle);
			t.action.run();
		}
	}

	@SubscribeEvent
	public static void onUnload(WorldEvent.Unload event) {
		if (event.getWorld() instanceof ServerWorld) {
			TACHES.remove(event.getWorld());
			CLES.remove(event.getWorld());
		}
	}
}
