package net.mcreator.lemopemod.village;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Direction;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.block.material.Material;
import net.minecraft.block.SnowBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.Collections;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Les palissades et les remparts : des traces comme les routes (voir Route), mais en hauteur. Une porte s'ouvre la ou une route passe,
 * ou au milieu du mur s'il n'y a pas de route. Une herse ferme les portes pendant un raid, et ce qui est casse se rebatit ensuite.
 */
final class Murs {
	static final int PASSAGE = 3, HAUT = 8;
	private static final Block[] PIERRES = {Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.CRACKED_STONE_BRICKS};
	private static final List<Block> A_NOUS = Arrays.asList(Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.CRACKED_STONE_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.SPRUCE_LOG, Blocks.STRIPPED_SPRUCE_LOG,
			Blocks.LANTERN, Blocks.IRON_BARS, Blocks.SPRUCE_FENCE);
	/** Les coups recus par chaque colonne, pendant un raid. */
	private static final Map<Long, Integer> COUPS = new HashMap<>();

	private Murs() {
	}

	/** Le mur termine a cet endroit, ou null. */
	static Route mur(Territoires.Cite c, int x, int z) {
		for (Route r : c.registre.routes)
			if (r.sol.mur && r.posees.containsKey(Route.cle(x, z)))
				return r;
		return null;
	}

	/** Une route passe-t-elle par la, d'apres son trace ? */
	private static boolean chemin(Territoires.Cite c, int x, int z) {
		for (Route r : c.registre.routes)
			if (!r.sol.mur && r.couvre(x, z))
				return true;
		return false;
	}

	static boolean traverse(Territoires.Cite c, Route m) {
		for (int[] k : m.cases())
			if (k[2] == 0 && chemin(c, k[0], k[1]))
				return true;
		return false;
	}

	/** Le mur laisse-t-il un passage dans cette colonne ? */
	static boolean porte(Territoires.Cite c, Route m, int x, int z) {
		return chemin(c, x, z) || m.centrale && m.milieu(x, z);
	}

	// ---------------------------------------------------------------- batir

	/** Bati une colonne ; vrai si des blocs ont ete poses. */
	static boolean poser(ServerWorld w, Territoires.Cite c, Route m, int[] k) {
		int x = k[0], z = k[1];
		if (Routes.occupe(c, x, z) || mur(c, x, z) != null)
			return false;
		BlockPos sol = new BlockPos(x, Terrain.sol(w, x, z), z);
		BlockState la = w.getBlockState(sol);
		if (sol.getY() < 2 || sol.getY() > 240 || la.hasTileEntity() || la.getMaterial() == Material.LAVA)
			return false;
		int paye = Math.min(m.sol.cout, c.stock[m.sol.famille]);
		c.stock[m.sol.famille] -= paye;
		m.posees.put(Route.cle(x, z), new Route.Case(sol.getY(), la.getMaterial().isLiquid() ? la : null, paye));
		if (la.getMaterial().isLiquid())
			w.setBlockState(sol, m.sol == Route.Revetement.PALISSADE ? Blocks.SPRUCE_LOG.getDefaultState() : PIERRES[0].getDefaultState(), 3);
		elever(w, c, m, k, sol);
		BlockState s = m.sol == Route.Revetement.PALISSADE ? Blocks.SPRUCE_LOG.getDefaultState() : PIERRES[0].getDefaultState();
		w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, s), x + 0.5, sol.getY() + 2, z + 0.5, 12, 0.4, 1, 0.4, 0);
		w.playSound(null, sol, s.getSoundType().getPlaceSound(), SoundCategory.BLOCKS, 0.6F, 0.8F);
		return true;
	}

	private static void elever(ServerWorld w, Territoires.Cite c, Route m, int[] k, BlockPos sol) {
		boolean porte = porte(c, m, k[0], k[1]);
		for (int h = 1; h <= HAUT; h++) {
			BlockPos p = sol.up(h);
			BlockState la = w.getBlockState(p), veut = bloc(m, k, h, porte);
			if (!libre(w, p, la) && !(porte && h <= PASSAGE && A_NOUS.contains(la.getBlock())))
				continue; // un bloc du joueur reste en place
			if (veut != null && veut.getMaterial().blocksMovement())
				Chantiers.ecarter(w, p, c.pos); // personne ne finit dans le mur
			if (veut != null || porte && h <= PASSAGE && !la.isAir(w, p))
				w.setBlockState(p, veut == null ? Blocks.AIR.getDefaultState() : veut, 3);
		}
	}

	private static boolean libre(ServerWorld w, BlockPos p, BlockState s) {
		Material m = s.getMaterial();
		return m.isReplaceable() || m == Material.PLANTS || m == Material.TALL_PLANTS || m == Material.LEAVES || s.getBlock() instanceof SnowBlock || s.isAir(w, p);
	}

	/** Le bloc du mur a cette hauteur, ou null. */
	private static BlockState bloc(Route m, int[] k, int h, boolean porte) {
		int x = k[0], z = k[1], rang = Math.floorMod(x + z, 8);
		if (porte && h <= PASSAGE)
			return null;
		if (m.sol == Route.Revetement.PALISSADE) {
			boolean enX = m.enX(x, z);
			if (porte)
				return h == 4 ? Blocks.STRIPPED_SPRUCE_LOG.getDefaultState().with(BlockStateProperties.AXIS, enX ? Direction.Axis.X : Direction.Axis.Z) : h == 5 && (x + z & 1) == 0 ? Blocks.SPRUCE_FENCE.getDefaultState() : null;
			int haut = rang == 0 ? 5 : 4 + (x + z & 1);
			return h <= haut ? (rang == 0 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_LOG).getDefaultState() : h == 6 && rang == 0 ? Blocks.LANTERN.getDefaultState() : null;
		}
		boolean tour = m.tour(x, z), bord = k[2] > 0;
		int haut = tour ? 6 : bord ? 5 : 4;
		if (h == haut && (tour || !bord))
			return Blocks.POLISHED_ANDESITE.getDefaultState();
		if (h <= haut)
			return PIERRES[Math.floorMod(x * 7 + z * 13 + h * 5 + x * z, PIERRES.length)].getDefaultState();
		if (h == haut + 1 && bord && (x + z & 1) == 0)
			return Blocks.STONE_BRICKS.getDefaultState();
		return h == haut + 2 && bord && rang == 0 ? Blocks.LANTERN.getDefaultState() : null;
	}

	/** Enleve les blocs du mur dans cette colonne. */
	private static void abattre(ServerWorld w, Route.Case k, int x, int z, boolean debris) {
		for (int h = HAUT; h >= 1; h--) {
			BlockPos p = new BlockPos(x, k.y + h, z);
			BlockState s = w.getBlockState(p);
			if (!A_NOUS.contains(s.getBlock()))
				continue;
			if (debris)
				w.playEvent(2001, p, Block.getStateId(s));
			w.setBlockState(p, Blocks.AIR.getDefaultState(), 3);
		}
	}

	/** Le joueur efface tout le mur. */
	static void effacer(ServerWorld w, Territoires.Cite c, Route m) {
		for (Map.Entry<Long, Route.Case> e : m.posees.entrySet()) {
			int x = (int) (e.getKey() >> 32), z = (int) (long) e.getKey();
			if (!w.isBlockLoaded(new BlockPos(x, 64, z)) || Routes.occupe(c, x, z))
				continue;
			abattre(w, e.getValue(), x, z, false);
			if (e.getValue().avant != null)
				w.setBlockState(new BlockPos(x, e.getValue().y, z), e.getValue().avant, 3);
			c.stock[m.sol.famille] += e.getValue().paye;
		}
	}

	/** Une route va passer par ce mur : il s'ouvre, et rend la hauteur du sol ; -1 s'il n'y a pas de mur. */
	static int ouvrir(ServerWorld w, Territoires.Cite c, int x, int z) {
		Route m = mur(c, x, z);
		if (m == null)
			return -1;
		int y = m.posees.get(Route.cle(x, z)).y;
		for (int h = 1; h <= PASSAGE; h++)
			if (A_NOUS.contains(w.getBlockState(new BlockPos(x, y + h, z)).getBlock()))
				w.setBlockState(new BlockPos(x, y + h, z), Blocks.AIR.getDefaultState(), 3);
		return y;
	}

	/** Rebatit ce que le dernier raid a casse, quand les gobelins sont partis. Rend ce qui reste de force au builder. */
	static int reparer(ServerWorld w, Territoires.Cite c, Route m, int force) {
		if (force <= 0 || m.brisees.isEmpty() || c.registre.raids.combat())
			return force;
		for (int[] k : m.cases()) {
			long cle = Route.cle(k[0], k[1]);
			if (force <= 0 || !m.brisees.contains(cle))
				continue;
			if (!w.isBlockLoaded(new BlockPos(k[0], 64, k[1])) || c.stock[m.sol.famille] < m.sol.cout)
				break;
			m.brisees.remove(cle);
			if (poser(w, c, m, k))
				force--;
		}
		return force;
	}

	// ---------------------------------------------------------------- pendant un raid

	/** Les portes de la cite : le milieu de chaque passage. */
	static List<BlockPos> portes(Territoires.Cite c) {
		List<BlockPos> l = new ArrayList<>();
		for (Route m : c.registre.routes)
			if (m.sol.mur) {
				int[] avant = null;
				int sx = 0, sz = 0, n = 0, y = 0;
				for (int[] k : m.cases()) {
					if (k[2] != 0)
						continue;
					Route.Case la = m.posees.get(Route.cle(k[0], k[1]));
					boolean p = la != null && porte(c, m, k[0], k[1]);
					if (!p && n > 0) {
						l.add(new BlockPos(Math.floorDiv(sx, n), y + 1, Math.floorDiv(sz, n)));
						sx = sz = n = 0;
					}
					if (p) {
						sx += k[0];
						sz += k[1];
						y = la.y;
						n++;
					}
				}
				if (n > 0)
					l.add(new BlockPos(Math.floorDiv(sx, n), y + 1, Math.floorDiv(sz, n)));
			}
		return l;
	}

	/** Le dedans et le dehors des murs, vus d'en haut. Un trou de quatre blocs ou moins ne compte pas : les gobelins n'arrivent jamais par la. */
	static final class Enceinte {
		private static final byte MUR = 1, DEDANS = 2;
		private static final int EPAIS = 2;
		private final BlockPos centre;
		private final int r, n;
		private final byte[] cases;
		private boolean fermee = true, vide = true;

		Enceinte(Territoires.Cite c) {
			centre = c.pos;
			r = c.rayon() + 16;
			n = 2 * r + 1;
			cases = new byte[n * n];
			for (Route m : c.registre.routes)
				if (m.sol.mur && !(m.posees.isEmpty() && m.brisees.isEmpty()))
					for (int[] k : m.cases()) {
						vide = false;
						for (int dx = -EPAIS; dx <= EPAIS; dx++)
							for (int dz = -EPAIS; dz <= EPAIS; dz++)
								if (lieu(k[0] + dx, k[1] + dz) >= 0)
									cases[lieu(k[0] + dx, k[1] + dz)] = MUR;
					}
			if (vide)
				return;
			java.util.ArrayDeque<Integer> file = new java.util.ArrayDeque<>();
			file.add(r * n + r);
			cases[r * n + r] = DEDANS;
			while (!file.isEmpty()) {
				int q = file.poll(), x = q / n, z = q % n;
				if (x == 0 || z == 0 || x == n - 1 || z == n - 1) {
					fermee = false;
					continue;
				}
				for (int v : new int[]{q - n, q + n, q - 1, q + 1})
					if (cases[v] == 0) {
						cases[v] = DEDANS;
						file.add(v);
					}
			}
		}

		private int lieu(int x, int z) {
			int a = x - centre.getX() + r, b = z - centre.getZ() + r;
			return a < 0 || b < 0 || a >= n || b >= n ? -1 : a * n + b;
		}

		/** Vraiment dehors : ni dans l'enceinte, ni contre un mur, ni avec un mur plus loin derriere. */
		boolean dehors(int x, int z) {
			if (vide)
				return true;
			int q = lieu(x, z);
			if (q < 0)
				return true;
			if (cases[q] == MUR || fermee && cases[q] == DEDANS)
				return false;
			if (fermee)
				return true;
			double dx = x - centre.getX(), dz = z - centre.getZ(), d = Math.max(1, Math.sqrt(dx * dx + dz * dz));
			for (double i = d; i < d + 2 * r; i++) {
				int v = lieu(centre.getX() + (int) Math.round(dx / d * i), centre.getZ() + (int) Math.round(dz / d * i));
				if (v < 0)
					return true;
				if (cases[v] == MUR)
					return false;
			}
			return true;
		}
	}

	static boolean fermes(Territoires.Cite c) {
		for (Route m : c.registre.routes)
			if (m.sol.mur && !m.posees.isEmpty())
				return true;
		return false;
	}

	/** Baisse ou leve toutes les herses. */
	static void herses(ServerWorld w, Territoires.Cite c, boolean fermer) {
		COUPS.clear();
		for (Route m : c.registre.routes) {
			if (!m.sol.mur)
				continue;
			BlockPos son = null;
			for (int[] k : m.cases()) {
				Route.Case la = m.posees.get(Route.cle(k[0], k[1]));
				if (k[2] != 0 || la == null || !w.isBlockLoaded(new BlockPos(k[0], 64, k[1])) || !porte(c, m, k[0], k[1]))
					continue;
				BlockState herse = (m.sol == Route.Revetement.PALISSADE ? Blocks.SPRUCE_FENCE : Blocks.IRON_BARS).getDefaultState();
				for (int h = 1; h <= PASSAGE; h++) {
					BlockPos p = new BlockPos(k[0], la.y + h, k[1]);
					BlockState s = w.getBlockState(p);
					if (fermer && s.isAir(w, p))
						Chantiers.ecarter(w, p, c.pos);
					if (fermer ? s.isAir(w, p) : s.getBlock() == herse.getBlock())
						w.setBlockState(p, fermer ? Block.getValidBlockForPosition(herse, w, p) : Blocks.AIR.getDefaultState(), 3);
					son = p;
				}
			}
			if (son != null)
				w.playSound(null, son, fermer ? SoundEvents.BLOCK_IRON_DOOR_CLOSE : SoundEvents.BLOCK_IRON_DOOR_OPEN, SoundCategory.BLOCKS, 2, 0.6F);
		}
	}

	/** La colonne de mur la plus proche de cet endroit, a moins de tant de blocs ; null sinon. */
	static BlockPos devant(ServerWorld w, Territoires.Cite c, BlockPos de, int r, boolean porte) {
		BlockPos mieux = null;
		for (int dx = -r; dx <= r; dx++)
			for (int dz = -r; dz <= r; dz++) {
				int x = de.getX() + dx, z = de.getZ() + dz;
				Route m = mur(c, x, z);
				if (m == null || porte && !porte(c, m, x, z))
					continue;
				BlockPos p = new BlockPos(x, m.posees.get(Route.cle(x, z)).y + 1, z);
				if (!w.getBlockState(p).getCollisionShape(w, p).isEmpty() && (mieux == null || p.distanceSq(de) < mieux.distanceSq(de)))
					mieux = p;
			}
		return mieux;
	}

	/** Les coups de toute la bande s'ajoutent : une porte entiere, ou un pan de quatre blocs. */
	private static long morceau(Territoires.Cite c, BlockPos p, boolean porte) {
		BlockPos mieux = new BlockPos(p.getX() & ~3, 0, p.getZ() & ~3);
		if (porte)
			for (BlockPos q : portes(c))
				if (q.distanceSq(p) < 64)
					mieux = q;
		return Route.cle(mieux.getX(), mieux.getZ());
	}

	/** Une porte enfoncee, donc un passage. */
	static boolean ouverte(ServerWorld w, BlockPos porte) {
		return w.isBlockLoaded(porte) && w.getBlockState(porte).getCollisionShape(w, porte).isEmpty();
	}

	/** Un gobelin cogne sur le mur ou la herse. Vrai quand ca cede. */
	static boolean frapper(ServerWorld w, Territoires.Cite c, BlockPos p, int force) {
		Route m = mur(c, p.getX(), p.getZ());
		if (m == null)
			return false;
		boolean porte = porte(c, m, p.getX(), p.getZ()), bois = m.sol == Route.Revetement.PALISSADE;
		int vie = bois ? porte ? 40 : 60 : porte ? 110 : 220, n = COUPS.merge(morceau(c, p, porte), force, Integer::sum);
		w.playSound(null, p, bois ? SoundEvents.ENTITY_ZOMBIE_ATTACK_WOODEN_DOOR : SoundEvents.ENTITY_ZOMBIE_ATTACK_IRON_DOOR, SoundCategory.HOSTILE, 0.8F, 0.8F);
		for (int h = 0; h < 3; h++)
			w.sendBlockBreakProgress(-(p.getX() * 31 + p.getZ()) * 4 - h - 1000, p.up(h), n >= vie ? -1 : n * 10 / vie);
		if (n < vie)
			return false;
		w.playSound(null, p, SoundEvents.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, SoundCategory.HOSTILE, 2, 0.7F);
		for (Route o : c.registre.routes)
			if (o.sol.mur)
				for (int dx = -2; dx <= 2; dx++)
					for (int dz = -2; dz <= 2; dz++) {
						int x = p.getX() + dx, z = p.getZ() + dz;
						Route.Case k = o.posees.get(Route.cle(x, z));
						if (k == null || Math.abs(dx) + Math.abs(dz) > (bois ? 1 : 2))
							continue;
						if (porte) {
							for (int h = 1; h <= PASSAGE; h++) {
								BlockPos q = new BlockPos(x, k.y + h, z);
								BlockState s = w.getBlockState(q);
								if (s.getBlock() == Blocks.IRON_BARS || s.getBlock() == Blocks.SPRUCE_FENCE) {
									w.playEvent(2001, q, Block.getStateId(s));
									w.setBlockState(q, Blocks.AIR.getDefaultState(), 3);
								}
							}
						} else {
							abattre(w, k, x, z, true);
							o.posees.remove(Route.cle(x, z));
							o.brisees.add(Route.cle(x, z));
						}
					}
		return true;
	}

	static List<Route> murs(Territoires.Cite c) {
		if (!fermes(c))
			return Collections.emptyList();
		List<Route> l = new ArrayList<>(c.registre.routes);
		l.removeIf(r -> !r.sol.mur);
		return l;
	}
}
