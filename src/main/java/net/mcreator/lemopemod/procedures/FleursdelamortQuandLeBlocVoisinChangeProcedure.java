package net.mcreator.lemopemod.procedures;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.state.Property;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.outils.Differe;
import net.mcreator.lemopemod.block.BlackstonebricksBlock;
import net.mcreator.lemopemod.block.BlackstoneBlock;
import net.mcreator.lemopemod.block.BlackdeathlogBlock;
import net.mcreator.lemopemod.block.BlackcrackedstonebricksBlock;
import net.mcreator.lemopemod.block.BlackcobblestoneBlock;

import java.util.Map;

/**
 * Fleurs de la mort : les blocs voisins (meme hauteur, 8 cases autour) noircissent au bout de 6 secondes.
 * Ancienne version MCreator : 1 800 lignes, un minuteur par voisin a chaque changement, et un bug :
 * si le joueur cassait le bloc pendant l'attente, la version noire reapparaissait quand meme (bloc gratuit).
 */
public class FleursdelamortQuandLeBlocVoisinChangeProcedure {
	private static final int ATTENTE = 120;

	public static void executeProcedure(Map<String, Object> dependencies) {
		Object w = dependencies.get("world");
		if (!(w instanceof ServerWorld) || dependencies.get("x") == null || dependencies.get("y") == null || dependencies.get("z") == null)
			return;
		ServerWorld world = (ServerWorld) w;
		BlockPos fleur = new BlockPos(((Number) dependencies.get("x")).doubleValue(), ((Number) dependencies.get("y")).doubleValue(),
				((Number) dependencies.get("z")).doubleValue());
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0)
					continue;
				final BlockPos p = fleur.add(dx, 0, dz);
				final Block source = world.getBlockState(p).getBlock();
				if (noircie(source) == null)
					continue;
				boolean nouveau = Differe.plusTardUnique(world, "fleurs_mort:" + p.toLong(), ATTENTE, new Runnable() {
					@Override
					public void run() {
						BlockState ici = world.getBlockState(p);
						if (ici.getBlock() != source) // casse ou change entre-temps : on ne fait rien
							return;
						world.setBlockState(p, copier(ici, noircie(source).getDefaultState()), 3);
					}
				});
				if (nouveau)
					world.spawnParticle(ParticleTypes.HAPPY_VILLAGER, fleur.getX(), fleur.getY(), fleur.getZ(), 5, 3, 3, 3, 1);
			}
		}
	}

	private static Block noircie(Block b) {
		if (b == Blocks.STONE_BRICKS)
			return BlackstonebricksBlock.block;
		if (b == Blocks.OAK_LOG)
			return BlackdeathlogBlock.block;
		if (b == Blocks.CRACKED_STONE_BRICKS)
			return BlackcrackedstonebricksBlock.block;
		if (b == Blocks.COBBLESTONE)
			return BlackcobblestoneBlock.block;
		if (b == Blocks.STONE)
			return BlackstoneBlock.block;
		return null;
	}

	/** Recopie les proprietes communes (ex. l'orientation d'une buche). */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static BlockState copier(BlockState de, BlockState vers) {
		for (Map.Entry<Property<?>, Comparable<?>> entry : de.getValues().entrySet()) {
			Property cible = vers.getBlock().getStateContainer().getProperty(entry.getKey().getName());
			if (cible != null) {
				try {
					vers = vers.with(cible, (Comparable) entry.getValue());
				} catch (Exception e) {
				}
			}
		}
		return vers;
	}
}
