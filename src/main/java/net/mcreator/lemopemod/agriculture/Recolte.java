package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.item.ItemStack;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.outils.Cultures;

import java.util.List;
import java.util.ArrayList;

/** Recolte d'une plante mure sans la detruire (faucille) : elle repart du premier stade. */
public final class Recolte {
	private Recolte() {
	}

	public static boolean recolter(ServerWorld w, BlockPos p) {
		p = PlanteBlock.base(w, p);
		List<ItemStack> l = cueillir(w, p);
		if (l == null)
			return false;
		for (ItemStack it : l)
			if (!it.isEmpty())
				Block.spawnAsEntity(w, p, it);
		return true;
	}

	/** Cueille la plante mure en p (elle repart du premier stade, tuteur et qualites gardes) et renvoie la recolte, ou null. */
	public static List<ItemStack> cueillir(ServerWorld w, BlockPos p) {
		p = PlanteBlock.base(w, p);
		BlockState s = w.getBlockState(p);
		Block b = s.getBlock();
		List<ItemStack> l;
		if (b instanceof PlanteBlock) {
			if (s.get(PlanteBlock.STADE) < 3)
				return null;
			l = ((PlanteBlock) b).recolte(PlanteBlock.stats(w, p), w.rand, false);
			w.setBlockState(p, s.with(PlanteBlock.STADE, 0), 2);
		} else if (b instanceof CropsBlock && ((CropsBlock) b).isMaxAge(s)) {
			l = new ArrayList<>(Block.getDrops(s, w, p, w.getTileEntity(p)));
			ItemStack graine = b.getItem(w, p, s);
			for (ItemStack it : l)
				if (!graine.isEmpty() && it.getItem() == graine.getItem()) {
					it.shrink(1);
					break;
				}
			w.setBlockState(p, ((CropsBlock) b).withAge(0), 2);
		} else if (Cultures.recoltable(s) && Cultures.premiere(b) != null) {
			l = new ArrayList<>(Block.getDrops(s, w, p, w.getTileEntity(p)));
			w.setBlockState(p, Cultures.premiere(b).getDefaultState(), 2);
		} else
			return null;
		w.playEvent(2001, p, Block.getStateId(s));
		return l;
	}
}
