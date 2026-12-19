package net.mcreator.lemopemod.elfe;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.WorldSavedData;

/**
 * Le bloc exact que chaque bloc du cercle eveille remplace (retour du 16 decembre : « pas les bonnes fleurs »).
 * Avant, on gardait seulement un numero dans le bloc, qui se trompait des qu'il y avait beaucoup de fleurs (mods, tags).
 * Ici on garde l'etat complet du bloc d'origine, par position.
 */
public class MemoireCercle extends WorldSavedData {
	public static final String NOM = "lemope_cercle_offrandes";
	private final Map<Long, CompoundNBT> blocs = new HashMap<>();

	public MemoireCercle() {
		super(NOM);
	}

	private static MemoireCercle de(ServerWorld w) {
		return w.getSavedData().getOrCreate(MemoireCercle::new, NOM);
	}

	public static void noter(ServerWorld w, BlockPos pos, BlockState origine) {
		MemoireCercle m = de(w);
		m.blocs.put(pos.toLong(), NBTUtil.writeBlockState(origine));
		m.markDirty();
	}

	/** Le bloc d'origine connu a cette position, ou null. */
	public static BlockState lire(ServerWorld w, BlockPos pos) {
		CompoundNBT t = de(w).blocs.get(pos.toLong());
		if (t == null)
			return null;
		BlockState s = NBTUtil.readBlockState(t);
		return s.isAir() ? null : s;
	}

	public static void oublier(ServerWorld w, BlockPos pos) {
		MemoireCercle m = de(w);
		if (m.blocs.remove(pos.toLong()) != null)
			m.markDirty();
	}

	public static Block blocDe(ServerWorld w, BlockPos pos) {
		BlockState s = lire(w, pos);
		return s == null ? null : s.getBlock();
	}

	@Override
	public void read(CompoundNBT nbt) {
		blocs.clear();
		CompoundNBT l = nbt.getCompound("blocs");
		for (String k : l.keySet()) {
			try {
				blocs.put(Long.parseLong(k), l.getCompound(k));
			} catch (NumberFormatException e) {
				// entree abimee : on l'ignore
			}
		}
	}

	@Override
	public CompoundNBT write(CompoundNBT nbt) {
		CompoundNBT l = new CompoundNBT();
		for (Map.Entry<Long, CompoundNBT> e : blocs.entrySet())
			l.put(Long.toString(e.getKey()), e.getValue());
		nbt.put("blocs", l);
		return nbt;
	}
}
