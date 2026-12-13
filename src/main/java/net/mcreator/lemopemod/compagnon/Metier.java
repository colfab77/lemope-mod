package net.mcreator.lemopemod.compagnon;

import net.minecraftforge.common.Tags;

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItem;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

/**
 * Un metier de compagnon : quels blocs il travaille, combien de temps, avec quel outil, et ce qu'il fait apres
 * (replanter...). Pour un nouveau metier (cueilleur, carrier...), il suffit d'ecrire une classe de plus et de
 * l'ajouter a {@link #TOUS}.
 */
public abstract class Metier {
	/** L'habitude de la {@link Memoire} qui correspond a ce metier. */
	public final int habitude;
	public final String nom;

	protected Metier(int habitude, String nom) {
		this.habitude = habitude;
		this.nom = nom;
	}

	/** Ce bloc est-il a travailler ? */
	public abstract boolean cible(World w, BlockPos p, BlockState s);

	/** Duree du travail sur ce bloc (ticks). */
	public int duree(World w, BlockPos p, BlockState s) {
		return 20 + (int) (Math.max(0F, s.getBlockHardness(w, p)) * 12F);
	}

	/** L'outil « virtuel » utilise pour calculer ce que le bloc donne. */
	public ItemStack outil() {
		return ItemStack.EMPTY;
	}

	/** Apres le travail (le bloc est deja casse et son butin range dans le sac). */
	public void apres(Compagnon c, BlockPos p, BlockState ancien) {
	}

	/** Le metier de cette habitude (null si l'habitude n'est pas un metier de blocs). */
	public static Metier de(int habitude) {
		for (Metier m : TOUS)
			if (m.habitude == habitude)
				return m;
		return null;
	}

	static boolean expose(World w, BlockPos p) {
		for (Direction d : Direction.values())
			if (w.isAirBlock(p.offset(d)))
				return true;
		return false;
	}

	// ------------------------------------------------------------------ bucheron
	public static final Metier BUCHERON = new Metier(Memoire.BOIS, "bûcheron") {
		@Override
		public boolean cible(World w, BlockPos p, BlockState s) {
			if (!BlockTags.LOGS.contains(s.getBlock()))
				return false;
			// un vrai arbre (des feuilles tout pres), jamais une poutre de maison
			for (BlockPos q : BlockPos.getAllInBoxMutable(p.add(-2, -1, -2), p.add(2, 4, 2)))
				if (BlockTags.LEAVES.contains(w.getBlockState(q).getBlock()))
					return true;
			return false;
		}

		@Override
		public ItemStack outil() {
			return new ItemStack(Items.IRON_AXE);
		}

		@Override
		public void apres(Compagnon c, BlockPos p, BlockState ancien) {
			// replante un jeune arbre si c'etait le pied du tronc
			Block sol = c.world.getBlockState(p.down()).getBlock();
			if (sol != Blocks.DIRT && sol != Blocks.GRASS_BLOCK && sol != Blocks.PODZOL && sol != Blocks.COARSE_DIRT)
				return;
			ItemStack pousse = c.prendreDuSac(st -> ItemTags.SAPLINGS.contains(st.getItem()) && st.getItem() instanceof BlockItem);
			if (!pousse.isEmpty())
				c.world.setBlockState(p, ((BlockItem) pousse.getItem()).getBlock().getDefaultState());
		}
	};

	// ------------------------------------------------------------------ mineur
	public static final Metier MINEUR = new Metier(Memoire.MINE, "mineur") {
		@Override
		public boolean cible(World w, BlockPos p, BlockState s) {
			return Tags.Blocks.ORES.contains(s.getBlock()) && s.getBlockHardness(w, p) >= 0 && expose(w, p);
		}

		@Override
		public ItemStack outil() {
			return new ItemStack(Items.DIAMOND_PICKAXE);
		}
	};

	// ------------------------------------------------------------------ fermier
	public static final Metier FERMIER = new Metier(Memoire.CHAMPS, "fermier") {
		@Override
		public boolean cible(World w, BlockPos p, BlockState s) {
			return s.getBlock() instanceof CropsBlock && ((CropsBlock) s.getBlock()).isMaxAge(s);
		}

		@Override
		public int duree(World w, BlockPos p, BlockState s) {
			return 10;
		}

		@Override
		public void apres(Compagnon c, BlockPos p, BlockState ancien) {
			CropsBlock plante = (CropsBlock) ancien.getBlock();
			ItemStack graine = plante.getItem(c.world, p, ancien);
			ItemStack pris = c.prendreDuSac(st -> !graine.isEmpty() && st.getItem() == graine.getItem());
			if (!pris.isEmpty() && plante.getDefaultState().isValidPosition(c.world, p))
				c.world.setBlockState(p, plante.getDefaultState());
		}
	};

	public static final Metier[] TOUS = {BUCHERON, MINEUR, FERMIER};
}
