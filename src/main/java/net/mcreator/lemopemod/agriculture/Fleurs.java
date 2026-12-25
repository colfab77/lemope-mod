package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.block.TallFlowerBlock;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

import java.util.Set;
import java.util.HashSet;

/**
 * Ce que les insectes trouvent autour d'une ruche : fleurs (vanilla, du mod, du sanctuaire verdoyant, cultures en fleur),
 * feuillages, plantes du desert et du Nether. Sert a la ruche, au filet et a l'herbier.
 */
public final class Fleurs {
	private Fleurs() {
	}

	/** Les grandes familles de fleurs, qui donnent le parfum du miel. */
	public enum Famille {
		COMMUNE("Fleurs des champs"), LAVANDE("Lavande"), SANCTUAIRE("Fleurs du sanctuaire"), ARCANE("Fleurs arcaniques"), GIVRE("Fleurs de givre"),
		DRAGON("Fleurs du dragon"), DESERT("Plantes du désert"), NETHER("Flore du Nether"), FEUILLAGE("Feuillages");

		public final String nom;

		Famille(String nom) {
			this.nom = nom;
		}
	}

	/** Fleurs sauvages du mod (beaucoup poussent dans le sanctuaire verdoyant). */
	static final String[] SANCTUAIRE = {"iris", "hibiscus", "plumbago", "avalvivant", "denteciel", "fleurerose", "fleuredelotus", "fleurdeloublie",
			"fleursdelamort"};
	static final String[] ARCANES = {"culture_orchidee", "fleuredelune", "fleureetoile", "tigedor"};
	static final String[] GIVRES = {"culture_lys_givre", "fleuredegivre"};
	static final String[] DRAGONS = {"culture_rose_dragon", "platedudragon", "fleurededragon"};
	/** Anciennes plantes du mod qui fleurissent (blocs « ..phase_N »). */
	static final String[] ANCIENNES = {"chevrefeille", "picenli", "piceli", "menthe", "ortie", "plantain", "mandragore", "gingembre"};

	private static boolean commence(String nom, String[] l) {
		for (String s : l)
			if (nom.startsWith(s))
				return true;
		return false;
	}

	/** La famille de ce bloc, ou null si les insectes ne s'y interessent pas. */
	public static Famille famille(BlockState s) {
		Block b = s.getBlock();
		if (b == Blocks.AIR || b == Blocks.GRASS_BLOCK || b == Blocks.DIRT || b == Blocks.STONE)
			return null;
		ResourceLocation id = b.getRegistryName();
		if (id == null)
			return null;
		String nom = id.getPath();
		boolean mod = "lemopemodv2".equals(id.getNamespace());
		if (b instanceof PlanteBlock) {
			if (s.get(PlanteBlock.STADE) < 2)
				return null;
			Espece e = ((PlanteBlock) b).espece;
			if (e == Espece.LAVANDE)
				return Famille.LAVANDE;
			if (e == Espece.ORCHIDEE || e.nocturne())
				return Famille.ARCANE;
			if (e == Espece.LYS_GIVRE)
				return Famille.GIVRE;
			if (e == Espece.ROSE_DRAGON || e == Espece.PIMENT || e == Espece.PLANTE_DRAGON)
				return Famille.DRAGON;
			return Famille.COMMUNE;
		}
		if (mod) {
			if (commence(nom, ARCANES))
				return Famille.ARCANE;
			if (commence(nom, GIVRES))
				return Famille.GIVRE;
			if (commence(nom, DRAGONS))
				return Famille.DRAGON;
			if (commence(nom, SANCTUAIRE))
				return Famille.SANCTUAIRE;
			if (nom.equals("culture_lavande"))
				return Famille.LAVANDE;
			if (commence(nom, ANCIENNES) && !nom.endsWith("_0"))
				return Famille.COMMUNE;
		}
		if (b instanceof FlowerBlock || b instanceof TallFlowerBlock || s.isIn(BlockTags.FLOWERS))
			return mod ? Famille.SANCTUAIRE : Famille.COMMUNE;
		if (b == Blocks.CACTUS || b == Blocks.DEAD_BUSH)
			return Famille.DESERT;
		if (b == Blocks.CRIMSON_FUNGUS || b == Blocks.WARPED_FUNGUS || b == Blocks.CRIMSON_ROOTS || b == Blocks.WARPED_ROOTS || b == Blocks.NETHER_WART
				|| b == Blocks.NETHER_SPROUTS || b == Blocks.WEEPING_VINES || b == Blocks.SHROOMLIGHT)
			return Famille.NETHER;
		if (s.isIn(BlockTags.LEAVES) || b == Blocks.VINE)
			return Famille.FEUILLAGE;
		return null;
	}

	/** Releve de ce qui pousse autour d'un point. */
	public static class Releve {
		public final int[] parFamille = new int[Famille.values().length];
		/** Especes de fleurs differentes (diversite). */
		public final Set<Block> especes = new HashSet<>();
		/** Fleurs trouvees (pour la pollinisation et l'essaimage). */
		public final java.util.List<BlockPos> positions = new java.util.ArrayList<>();

		public int n(Famille f) {
			return parFamille[f.ordinal()];
		}

		/** Toutes les fleurs (sans feuillage, desert et Nether). */
		public int fleurs() {
			return n(Famille.COMMUNE) + n(Famille.LAVANDE) + n(Famille.SANCTUAIRE) + n(Famille.ARCANE) + n(Famille.GIVRE) + n(Famille.DRAGON);
		}

		/** La famille la plus presente parmi les fleurs. */
		public Famille dominante() {
			Famille best = Famille.COMMUNE;
			int max = 0;
			for (Famille f : new Famille[]{Famille.LAVANDE, Famille.SANCTUAIRE, Famille.ARCANE, Famille.GIVRE, Famille.DRAGON})
				if (n(f) > max) {
					max = n(f);
					best = f;
				}
			return max >= 3 ? best : Famille.COMMUNE;
		}
	}

	public static Releve releve(World w, BlockPos centre, int rayon) {
		Releve r = new Releve();
		for (BlockPos p : BlockPos.getAllInBoxMutable(centre.add(-rayon, -2, -rayon), centre.add(rayon, 3, rayon))) {
			if (!w.isBlockLoaded(p))
				continue;
			BlockState s = w.getBlockState(p);
			Famille f = famille(s);
			if (f == null)
				continue;
			r.parFamille[f.ordinal()]++;
			if (f != Famille.FEUILLAGE) {
				r.especes.add(s.getBlock());
				if (r.positions.size() < 64)
					r.positions.add(p.toImmutable());
			}
		}
		return r;
	}
}
