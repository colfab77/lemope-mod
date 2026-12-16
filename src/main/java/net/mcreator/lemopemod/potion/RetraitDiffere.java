package net.mcreator.lemopemod.potion;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effect;
import net.minecraft.entity.LivingEntity;

import java.util.List;
import java.util.ArrayList;

/**
 * Retire les effets « offerts » par un effet du mod (armures, robe, potion de lune) un tick plus tard.
 *
 * Pourquoi : Minecraft appelle la fin d'un effet pendant qu'il parcourt la liste des effets du joueur
 * (lait, /effect clear). Retirer un autre effet à ce moment-là faisait planter le jeu
 * (ConcurrentModificationException). On attend donc le tick suivant.
 *
 * On ne retire que les effets donnés par le mod : très longs (armures) ou très courts (lune),
 * pour ne pas effacer une vraie potion bue par le joueur.
 */
@Mod.EventBusSubscriber
public final class RetraitDiffere {
	private static final List<Runnable> EN_ATTENTE = new ArrayList<>();

	private RetraitDiffere() {
	}

	/** Effets d'armure : durée très longue (plus de 20 000 ticks). */
	public static void effetsLongs(LivingEntity e, Effect principal, Effect... effets) {
		planifier(e, principal, true, effets);
	}

	/** Effets entretenus à chaque tick : durée courte (3 secondes ou moins). */
	public static void effetsCourts(LivingEntity e, Effect principal, Effect... effets) {
		planifier(e, principal, false, effets);
	}

	private static void planifier(final LivingEntity e, final Effect principal, final boolean longs, final Effect... effets) {
		if (e == null || e.world.isRemote())
			return;
		synchronized (EN_ATTENTE) {
			EN_ATTENTE.add(new Runnable() {
				@Override
				public void run() {
					if (principal != null && e.isPotionActive(principal))
						return; // l'effet est revenu (armure remise) : on garde tout
					for (Effect f : effets) {
						EffectInstance i = e.getActivePotionEffect(f);
						if (i == null)
							continue;
						boolean aNous = longs ? i.getDuration() > 20000 : i.getDuration() <= 60;
						if (aNous)
							e.removePotionEffect(f);
					}
				}
			});
		}
	}

	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END)
			return;
		List<Runnable> a;
		synchronized (EN_ATTENTE) {
			if (EN_ATTENTE.isEmpty())
				return;
			a = new ArrayList<>(EN_ATTENTE);
			EN_ATTENTE.clear();
		}
		for (Runnable r : a)
			r.run();
	}
}
