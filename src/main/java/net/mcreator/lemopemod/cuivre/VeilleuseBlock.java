package net.mcreator.lemopemod.cuivre;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.world.ZonesSansMonstres;

import java.util.Random;
import java.util.List;
import java.util.Collections;

/**
 * Veilleuse de cuivre : une petite flamme verte pour les caves. Aucun monstre n'apparait a 16 blocs, et sa lumiere (5) reste sous la limite
 * des champignons (12) et de l'affinage du fromage (7).
 */
public class VeilleuseBlock extends LanternBlock {
	public static final int RAYON = 16, LUMIERE = 5;

	public VeilleuseBlock() {
		super(Properties.create(Material.IRON).hardnessAndResistance(3.5f).sound(SoundType.LANTERN).setLightLevel(s -> LUMIERE).notSolid());
	}

	@Override
	public void onBlockAdded(BlockState state, World w, BlockPos pos, BlockState ancien, boolean moving) {
		super.onBlockAdded(state, w, pos, ancien, moving);
		if (!w.isRemote)
			w.getPendingBlockTicks().scheduleTick(pos, this, 1);
	}

	@Override
	public void tick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
		ZonesSansMonstres.declarer(w, pos, RAYON);
		w.getPendingBlockTicks().scheduleTick(pos, this, 40);
	}

	@Override
	public void onReplaced(BlockState state, World w, BlockPos pos, BlockState nouveau, boolean moving) {
		if (state.getBlock() != nouveau.getBlock() && !w.isRemote)
			ZonesSansMonstres.retirer(w, pos);
		super.onReplaced(state, w, pos, nouveau, moving);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		return Collections.singletonList(new ItemStack(this));
	}
}
