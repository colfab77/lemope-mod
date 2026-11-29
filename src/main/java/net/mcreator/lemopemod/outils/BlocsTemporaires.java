package net.mcreator.lemopemod.outils;

import java.util.Map;
import java.util.Iterator;
import java.util.HashMap;
import java.util.function.Predicate;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;

/**
 * Blocs poses pour un temps (pierre de passage, pierre de protection) : on retient le bloc d'origine
 * et on le remet exactement a la fin. Des etapes visuelles (fissures) peuvent etre jouees avant la fin.
 */
@Mod.EventBusSubscriber
public final class BlocsTemporaires {
	private static final class Entree {
		final BlockState origine;
		final BlockState[] etapes;
		long debut, fin;
		int etape = 0;

		Entree(BlockState origine, BlockState[] etapes, long debut, long fin) {
			this.origine = origine;
			this.etapes = etapes;
			this.debut = debut;
			this.fin = fin;
		}
	}

	private static final Map<ServerWorld, Map<BlockPos, Entree>> BLOCS = new HashMap<>();

	private BlocsTemporaires() {
	}

	/**
	 * Pose temporairement etapes[0] (puis les etapes suivantes au fil du temps) a la place du bloc actuel.
	 * Si le bloc est deja temporaire, prolonge simplement sa duree. Renvoie false si le bloc est refuse.
	 */
	public static boolean poser(ServerWorld sw, BlockPos pos, int duree, Predicate<BlockState> accepte, BlockState... etapes) {
		pos = pos.toImmutable();
		Map<BlockPos, Entree> m = BLOCS.computeIfAbsent(sw, k -> new HashMap<>());
		long now = sw.getGameTime();
		Entree e = m.get(pos);
		if (e != null) {
			e.fin = Math.max(e.fin, now + duree);
			return true;
		}
		BlockState actuel = sw.getBlockState(pos);
		if (!accepte.test(actuel))
			return false;
		m.put(pos, new Entree(actuel, etapes, now, now + duree));
		sw.setBlockState(pos, etapes[0], 2);
		return true;
	}

	public static boolean connu(ServerWorld sw, BlockPos pos) {
		Map<BlockPos, Entree> m = BLOCS.get(sw);
		return m != null && m.containsKey(pos);
	}

	@SubscribeEvent
	public static void onTick(TickEvent.WorldTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.world instanceof ServerWorld))
			return;
		ServerWorld sw = (ServerWorld) event.world;
		Map<BlockPos, Entree> m = BLOCS.get(sw);
		if (m == null || m.isEmpty())
			return;
		long now = sw.getGameTime();
		Iterator<Map.Entry<BlockPos, Entree>> it = m.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<BlockPos, Entree> en = it.next();
			Entree e = en.getValue();
			BlockPos p = en.getKey();
			BlockState ici = sw.getBlockState(p);
			boolean encoreLa = false;
			for (BlockState s : e.etapes)
				if (ici.getBlock() == s.getBlock())
					encoreLa = true;
			if (!encoreLa) { // casse ou remplace entre-temps : on oublie
				it.remove();
				continue;
			}
			if (now >= e.fin) {
				sw.setBlockState(p, e.origine, 3);
				it.remove();
				continue;
			}
			if (e.etapes.length > 1) {
				int voulue = (int) ((now - e.debut) * e.etapes.length / Math.max(1, e.fin - e.debut));
				voulue = Math.min(e.etapes.length - 1, voulue);
				if (voulue != e.etape) {
					e.etape = voulue;
					sw.setBlockState(p, e.etapes[voulue], 2);
				}
			}
		}
	}
}
