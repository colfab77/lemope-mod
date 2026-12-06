package net.mcreator.lemopemod.agriculture;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.block.BlockState;

/** Garde les qualites (vigueur, recolte, resistance) de la plante plantee. */
public class PlanteTE extends TileEntity {
	public Stats stats = Stats.SAUVAGE;

	public PlanteTE() {
		super(Agriculture.planteTE);
	}

	@Override
	public void read(BlockState state, CompoundNBT n) {
		super.read(state, n);
		stats = Stats.lire(n.getCompound("qualites"));
	}

	@Override
	public CompoundNBT write(CompoundNBT n) {
		super.write(n);
		n.put("qualites", stats.ecrire(new CompoundNBT()));
		return n;
	}
}
