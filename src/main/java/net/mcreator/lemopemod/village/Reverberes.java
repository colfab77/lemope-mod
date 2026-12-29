package net.mcreator.lemopemod.village;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.nbt.LongArrayNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.function.Predicate;
import java.util.Set;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Iterator;
import java.util.ArrayList;

/** Les reverberes d'une cite : ou ils sont, ou en ajouter. Sauvegarde avec le registre de la cite. */
public final class Reverberes {
	/** Entre deux reverberes, et autour d'un endroit d'ou le joueur en a retire un (en blocs). */
	private static final int ECART = 7, JAMAIS = 4;
	/** La lampe est a cette hauteur au-dessus du sol : deux poteaux, puis la lampe. */
	static final int HAUT = 2;
	private final Set<BlockPos> lampes = new LinkedHashSet<>(), refus = new LinkedHashSet<>();

	/** Combien le Veilleur en pose, selon le niveau de sa tour. */
	static int max(int niveau) {
		return niveau >= 2 ? 30 : 12;
	}

	void ajouter(BlockPos p) {
		lampes.add(p.toImmutable());
	}

	void refuser(BlockPos p) {
		refus.add(p.toImmutable());
		if (refus.size() > 200) {
			Iterator<BlockPos> it = refus.iterator();
			it.next();
			it.remove();
		}
	}

	public List<BlockPos> liste() {
		return new ArrayList<>(lampes);
	}

	void ecrire(CompoundNBT t) {
		t.put("lampes", longs(lampes));
		t.put("sansLampe", longs(refus));
	}

	void lire(CompoundNBT t) {
		for (long l : t.getLongArray("lampes"))
			lampes.add(BlockPos.fromLong(l));
		for (long l : t.getLongArray("sansLampe"))
			refus.add(BlockPos.fromLong(l));
	}

	private static LongArrayNBT longs(Set<BlockPos> s) {
		return new LongArrayNBT(s.stream().mapToLong(BlockPos::toLong).toArray());
	}

	/** Oublie ceux qui ont ete casses : si le joueur en retire un, on n'en remet pas au meme endroit. */
	void verifier(ServerWorld w) {
		for (BlockPos p : liste())
			if (w.isBlockLoaded(p) && !(w.getBlockState(p).getBlock() instanceof Reverbere)) {
				lampes.remove(p);
				refuser(p);
			}
	}

	/** Le plus proche a allumer (ou a eteindre), que personne d'autre n'a choisi. */
	BlockPos aRegler(ServerWorld w, BlockPos de, boolean allume, Predicate<BlockPos> libre) {
		BlockPos mieux = null;
		for (BlockPos p : lampes)
			if (w.isBlockLoaded(p) && (mieux == null || p.distanceSq(de) < mieux.distanceSq(de))) {
				BlockState s = w.getBlockState(p);
				if (s.getBlock() instanceof Reverbere && s.get(Reverbere.ALLUME) != allume && libre.test(p))
					mieux = p;
			}
		return mieux;
	}

	// ---------------------------------------------------------------- ou en poser

	/** Le prochain endroit (le bloc pose sur le sol), ou null : d'abord devant les batiments, puis le long des routes. */
	BlockPos place(ServerWorld w, Territoires.Cite c, Predicate<BlockPos> permis) {
		List<Chantier> l = new ArrayList<>();
		Chantier hotel = Habitants.trouver(c, Batiment.HOTEL_DE_VILLE);
		for (Chantier ch : c.chantiers)
			if (ch.sert())
				l.add(ch);
		l.sort((a, b) -> Double.compare(a.devant().distanceSq(c.pos), b.devant().distanceSq(c.pos)));
		for (Chantier ch : l) {
			Direction f = facade(ch);
			for (int cote : new int[]{3, -3}) {
				BlockPos p = essai(w, c, ch.devant().offset(f).offset(f.rotateY(), cote), permis);
				if (p != null)
					return p;
			}
		}
		// puis au bord des routes ; sans route, le long des lignes droites vers l'hotel de ville
		boolean route = false;
		for (Route o : c.registre.routes)
			for (long k : o.sol.mur ? java.util.Collections.<Long>emptySet() : o.posees.keySet()) {
				route = true;
				for (Direction d : Direction.Plane.HORIZONTAL) {
					BlockPos p = essai(w, c, new BlockPos((int) (k >> 32), 64, (int) k).offset(d), permis);
					if (p != null)
						return p;
				}
			}
		if (route || hotel == null)
			return null;
		BlockPos a = hotel.devant();
		for (Chantier ch : l) {
			BlockPos b = ch.devant();
			double dx = b.getX() - a.getX(), dz = b.getZ() - a.getZ(), d = Math.sqrt(dx * dx + dz * dz);
			for (int k = 1; k * 8 < d; k++)
				for (int cote = k % 2 == 0 ? 2 : -2, i = 0; i < 2; i++, cote = -cote) {
					double x = a.getX() + dx * k * 8 / d - dz / d * cote, z = a.getZ() + dz * k * 8 / d + dx / d * cote;
					BlockPos p = essai(w, c, new BlockPos(x, 64, z), permis);
					if (p != null)
						return p;
				}
		}
		return null;
	}

	/** Le cote ou se trouve la porte. */
	private static Direction facade(Chantier ch) {
		return ch.rotation().rotate(Direction.NORTH);
	}

	private BlockPos essai(ServerWorld w, Territoires.Cite c, BlockPos p, Predicate<BlockPos> permis) {
		int x = p.getX(), z = p.getZ();
		if (!c.contient(c.dim, p, -3) || !w.isBlockLoaded(p) || Routes.place(c, x, z) != null)
			return null;
		for (BlockPos o : lampes)
			if (plat(o, x, z) < ECART * ECART)
				return null;
		for (BlockPos o : refus)
			if (plat(o, x, z) < JAMAIS * JAMAIS)
				return null;
		for (Chantier ch : c.chantiers) {
			if (x >= ch.coin.getX() - 1 && z >= ch.coin.getZ() - 1 && x <= ch.coin.getX() + ch.largeur() && z <= ch.coin.getZ() + ch.profondeur())
				return null;
			// jamais devant une porte
			BlockPos d = ch.devant();
			Direction f = facade(ch), g = f.rotateY();
			int loin = (x - d.getX()) * f.getXOffset() + (z - d.getZ()) * f.getZOffset(), cote = (x - d.getX()) * g.getXOffset() + (z - d.getZ()) * g.getZOffset();
			if (loin >= 0 && loin < 6 && Math.abs(cote) < 2)
				return null;
		}
		for (Zone o : c.registre.zones)
			if (x >= o.x0 - 2 && z >= o.z0 - 2 && x <= o.x1 + 2 && z <= o.z1 + 2)
				return null;
		BlockPos sol = new BlockPos(x, Terrain.sol(w, x, z), z);
		BlockState s = w.getBlockState(sol);
		if (sol.getY() < 1 || !s.isSolidSide(w, sol, Direction.UP) || !permis.test(sol.up()))
			return null;
		for (int y = 1; y <= HAUT + 1; y++) {
			BlockState b = w.getBlockState(sol.up(y));
			if (!b.getFluidState().isEmpty() || !b.isAir(w, sol.up(y)) && !b.getMaterial().isReplaceable())
				return null;
		}
		return sol.up();
	}

	private static double plat(BlockPos o, int x, int z) {
		double a = o.getX() - x, b = o.getZ() - z;
		return a * a + b * b;
	}

	/** Deux poteaux du bois de la tour, et la lampe. */
	void poser(ServerWorld w, BlockPos p, Chantier tour, boolean allume) {
		w.setBlockState(p, tour.etat(Blocks.OAK_FENCE.getDefaultState()), 3);
		w.setBlockState(p.up(), tour.etat(Blocks.OAK_FENCE.getDefaultState()), 3);
		w.setBlockState(p.up(HAUT), VillageModule.reverbere.getDefaultState().with(Reverbere.ALLUME, allume), 3);
		ajouter(p.up(HAUT));
	}
}
