package net.mcreator.lemopemod.outils;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.storage.WorldSavedData;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;

/** Les arenes de boss notees au moment ou le monde les genere (pour la boussole des arenes). */
public class ArenesConnues extends WorldSavedData {
	public static final String NOM = "lemope_arenes";
	public static final String[] TYPES = {"empereur", "reine", "geant", "dragon", "yeti"};
	public static final String[] NOMS = {"Château de l'Empereur", "Arène de la Reine squelette", "Arène du Géant squelette",
			"Repaire du Dragon squelette", "Antre du Grand Yéti"};
	private final List<Object[]> arenes = new ArrayList<>();

	public ArenesConnues() {
		super(NOM);
	}

	private static synchronized ArenesConnues de(ServerWorld w) {
		return w.getSavedData().getOrCreate(ArenesConnues::new, NOM);
	}

	public static void noter(ServerWorld w, String type, BlockPos pos) {
		try {
			synchronized (ArenesConnues.class) {
				ArenesConnues a = de(w);
				a.arenes.add(new Object[]{type, pos.toImmutable()});
				a.markDirty();
			}
		} catch (Exception e) {
			// la generation ne doit jamais planter a cause de la boussole
		}
	}

	/** Arene la plus proche de ce type, ou null. */
	public static BlockPos plusProche(ServerWorld w, String type, BlockPos depuis) {
		synchronized (ArenesConnues.class) {
			BlockPos best = null;
			double bd = Double.MAX_VALUE;
			for (Object[] o : de(w).arenes) {
				if (!type.equals(o[0]))
					continue;
				BlockPos p = (BlockPos) o[1];
				double d = p.distanceSq(depuis);
				if (d < bd) {
					bd = d;
					best = p;
				}
			}
			return best;
		}
	}

	@Override
	public void read(CompoundNBT nbt) {
		arenes.clear();
		ListNBT l = nbt.getList("arenes", 10);
		for (int i = 0; i < l.size(); i++) {
			CompoundNBT t = l.getCompound(i);
			arenes.add(new Object[]{t.getString("type"), new BlockPos(t.getInt("x"), t.getInt("y"), t.getInt("z"))});
		}
	}

	@Override
	public CompoundNBT write(CompoundNBT nbt) {
		ListNBT l = new ListNBT();
		for (Object[] o : arenes) {
			CompoundNBT t = new CompoundNBT();
			BlockPos p = (BlockPos) o[1];
			t.putString("type", (String) o[0]);
			t.putInt("x", p.getX());
			t.putInt("y", p.getY());
			t.putInt("z", p.getZ());
			l.add(t);
		}
		nbt.put("arenes", l);
		return nbt;
	}
}
