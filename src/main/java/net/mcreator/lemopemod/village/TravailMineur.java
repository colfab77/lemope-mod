package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.block.material.Material;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.minecraftforge.common.Tags;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Creuse une vraie mine sous son poste : un puits a echelle, puis une galerie et ses branches a chaque etage, de plus en plus bas. Le nombre
 * de cases deja creusees est dans {@link Chantier#mine}. Il ne touche qu'a la roche et a la terre, rebouche l'eau, la lave et les grottes, et pose des torches.
 */
class TravailMineur extends Travail {
	private static final int LONG = 24, BRANCHE = 18, PAS = 4, ETAGE = 12;
	/** Les cases d'un etage, { le long de la galerie, le long de la branche }, dans l'ordre ou on les creuse, et leur numero. */
	private static final List<int[]> CASES = new ArrayList<>();
	private static final Map<Integer, Integer> NUMEROS = new HashMap<>();
	static {
		for (int s = 1; s >= -1; s -= 2)
			for (int i = 1; i <= LONG; i++) {
				ajouterCase(s * i, 0);
				if (i % PAS == 0)
					for (int t = 1; t >= -1; t -= 2)
						for (int j = 1; j <= BRANCHE; j++)
							ajouterCase(s * i, t * j);
			}
	}

	private static void ajouterCase(int a, int b) {
		NUMEROS.put((a + 64) * 128 + b + 64, CASES.size());
		CASES.add(new int[]{a, b});
	}

	private boolean enBas;
	/** La case qu'il est en train de creuser. */
	private int visee = -1;

	TravailMineur(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
		enBas = e.getPosY() < ch.coin.getY() - 6 && Math.abs(e.getPosX() - ch.coin.getX()) < 50 && Math.abs(e.getPosZ() - ch.coin.getZ()) < 50;
	}

	// ---------------------------------------------------------------- le plan de la mine

	/** L'echelle du puits dans le plan du batiment, a la hauteur du sol, et le cote ou elle regarde. */
	private static Object[] puits(Chantier ch) {
		Modele m = Modele.de(ch.bat, ch.niveauUtile());
		BlockPos p = null;
		BlockState s = null;
		if (m != null)
			for (Modele.Bloc b : m.blocs)
				if (b.etat.getBlock() == Blocks.LADDER && (p == null || b.p.getY() < p.getY())) {
					p = b.p;
					s = ch.etat(b.etat);
				}
		return p == null ? null : new Object[]{ch.monde(m, p), s};
	}

	private int profondeurs() {
		return niveau() >= 2 ? 5 : 2;
	}

	/** La hauteur de cet etage, ou -1 s'il n'existe pas. */
	private static int etage(BlockPos haut, int f, int max) {
		int y = haut.getY() - 16 - f * ETAGE;
		return f >= max || y < 7 ? -1 : y;
	}

	// ---------------------------------------------------------------- le travail

	@Override
	void pas() {
		Object[] pu = puits(ch);
		if (pu == null)
			return;
		BlockPos haut = (BlockPos) pu[0];
		BlockState echelle = (BlockState) pu[1];
		outil(niveau() >= 2 ? Items.IRON_PICKAXE : Items.STONE_PICKAXE);
		// ou en est-on ? chaque etage commence par son bout de puits
		int n = ch.mine, f = 0, y = etage(haut, 0, profondeurs()), depart = haut.getY() - 1;
		while (y > 0 && n >= depart - y + 1 + CASES.size()) {
			n -= depart - y + 1 + CASES.size();
			depart = y - 1;
			y = etage(haut, ++f, profondeurs());
		}
		if (y < 0) {
			fouiller(haut, f);
			return;
		}
		int creux = depart - y + 1;
		if (n < creux) {
			// le puits, depuis le bord : on ne descend pas encore
			fait("Creuse le puits");
			if (f > 0 && !descendre(haut, depart + 1))
				return;
			if (f == 0 && !aller(bord(haut, echelle), 3))
				return;
			if (visee != ch.mine) {
				visee = ch.mine;
				agir(niveau() >= 2 ? 15 : 25);
				return;
			}
			puiser(new BlockPos(haut.getX(), depart - n, haut.getZ()), echelle);
			return;
		}
		if (!descendre(haut, y))
			return;
		fait("Creuse sa galerie");
		int k = n - creux;
		BlockPos p = place(haut, echelle, y, k);
		int[] a = CASES.get(k);
		BlockPos avant = a[1] == 0 ? place(haut, echelle, y, a[0] - Integer.signum(a[0]), 0) : place(haut, echelle, y, a[0], a[1] - Integer.signum(a[1]));
		if (!aller(avant, 1.8))
			return;
		regarder(p.up());
		if (visee != ch.mine) {
			visee = ch.mine;
			boolean vide = vide(p) && vide(p.up());
			agir(vide ? 5 : niveau() >= 2 ? 30 : 50);
			return;
		}
		if (!creuser(haut, echelle, y, k, p))
			sauter(k); // quelque chose a ne pas casser : on laisse ce bout de galerie
		else
			ch.mine++;
	}

	private static BlockPos bord(BlockPos haut, BlockState echelle) {
		return haut.offset(echelle.get(LadderBlock.FACING)).up();
	}

	private static BlockPos place(BlockPos haut, BlockState echelle, int y, int k) {
		return place(haut, echelle, y, CASES.get(k)[0], CASES.get(k)[1]);
	}

	private static BlockPos place(BlockPos haut, BlockState echelle, int y, int a, int b) {
		Direction face = echelle.get(LadderBlock.FACING), cote = face.rotateY();
		return new BlockPos(haut.getX() + cote.getXOffset() * a + face.getXOffset() * b, y, haut.getZ() + cote.getZOffset() * a + face.getZOffset() * b);
	}

	private void sauter(int k) {
		int[] a = CASES.get(k);
		int saut = 1;
		if (a[1] != 0) // le reste de la branche
			saut = BRANCHE - Math.abs(a[1]) + 1;
		else // le reste de la galerie de ce cote
			while (k + saut < CASES.size() && Integer.signum(CASES.get(k + saut)[0]) == Integer.signum(a[0]))
				saut++;
		ch.mine += saut;
	}

	private boolean descendre(BlockPos haut, int y) {
		if (enBas && Math.abs(e.getPosY() - y) < 3)
			return true;
		fait("Descend à la mine");
		Object[] pu = puits(ch);
		if (!enBas && !aller(bord(haut, (BlockState) pu[1]), 3))
			return false;
		w.playSound(null, haut, SoundEvents.BLOCK_LADDER_STEP, SoundCategory.BLOCKS, 1, 0.9F);
		// au pied de l'echelle : elle est bien trop longue pour lui
		e.getNavigator().clearPath();
		e.setPositionAndUpdate(haut.getX() + 0.5, y, haut.getZ() + 0.5);
		enBas = true;
		attendre(20);
		return false;
	}

	/** Remonte a l'air libre. */
	private void remonter() {
		Object[] pu = puits(ch);
		if (!enBas || pu == null)
			return;
		enBas = false;
		BlockPos d = ch.devant();
		e.getNavigator().clearPath();
		if (!e.sauterPres(Metiers.coffre(w, ch, d) == null ? d : Metiers.coffre(w, ch, d), 2))
			e.setPositionAndUpdate(d.getX() + 0.5, Terrain.sol(w, d.getX(), d.getZ()) + 1, d.getZ() + 0.5);
		w.playSound(null, (BlockPos) pu[0], SoundEvents.BLOCK_LADDER_STEP, SoundCategory.BLOCKS, 1, 1.1F);
	}

	@Override
	boolean aller(BlockPos p, double portee) {
		if (enBas && p.getY() > ch.coin.getY() - 6)
			remonter();
		return super.aller(p, portee);
	}

	@Override
	void quitter() {
		remonter();
	}

	@Override
	int charge() {
		return niveau() >= 2 ? 128 : 64; // la remontee est longue
	}

	// ---------------------------------------------------------------- casser la roche

	private boolean vide(BlockPos p) {
		return w.getBlockState(p).getMaterial() == Material.AIR;
	}

	private static boolean minerai(BlockState s) {
		return s.isIn(Tags.Blocks.ORES);
	}

	/** De la roche ou de la terre naturelle : jamais une construction. */
	private boolean naturel(BlockPos p, BlockState s) {
		Material m = s.getMaterial();
		if (m == Material.AIR || m.isLiquid() || minerai(s))
			return true;
		if (w.getTileEntity(p) != null || s.getBlockHardness(w, p) < 0 || m != Material.ROCK && m != Material.EARTH && m != Material.SAND && m != Material.CLAY && m != Material.ORGANIC)
			return false;
		String id = String.valueOf(s.getBlock().getRegistryName());
		return !s.isIn(BlockTags.STONE_BRICKS) && !s.isIn(BlockTags.STAIRS) && !s.isIn(BlockTags.SLABS) && !s.isIn(BlockTags.WALLS) && s.isSolid() && !id.contains("brick") && !id.contains("brique")
				&& !id.contains("polished") && !id.contains("smooth") && !id.contains("obsidian");
	}

	private void extraire(BlockPos p, BlockState s) {
		if (s.getMaterial() == Material.AIR || s.getMaterial().isLiquid())
			return;
		int force = niveau() >= 2 ? 3 : 2;
		if (s.getHarvestLevel() <= force)
			ajouter(Block.getDrops(s, w, p, null, e, new ItemStack(niveau() >= 2 ? Items.DIAMOND_PICKAXE : Items.IRON_PICKAXE)));
	}

	private boolean creuser(BlockPos haut, BlockState echelle, int y, int k, BlockPos p) {
		if (!w.isBlockLoaded(p) || !c.contient(c.dim, p, 16))
			return false;
		BlockState bas = w.getBlockState(p), tete = w.getBlockState(p.up());
		if (!naturel(p, bas) || !naturel(p.up(), tete))
			return false;
		w.playEvent(2001, p.up(), Block.getStateId(tete.getMaterial() == Material.AIR ? Blocks.STONE.getDefaultState() : tete));
		extraire(p, bas);
		extraire(p.up(), tete);
		w.setBlockState(p, Blocks.CAVE_AIR.getDefaultState(), 2);
		w.setBlockState(p.up(), Blocks.CAVE_AIR.getDefaultState(), 2);
		for (BlockPos q : new BlockPos[]{p, p.up()})
			for (Direction d : Direction.values()) {
				BlockPos v = q.offset(d);
				if (!v.equals(p) && !v.equals(p.up()))
					voisin(haut, echelle, y, k, v);
			}
		int[] a = CASES.get(k);
		if (a[1] == 0 ? a[0] % 6 == 0 : Math.abs(a[1]) % 7 == 4)
			if (Blocks.TORCH.getDefaultState().isValidPosition(w, p))
				w.setBlockState(p, Blocks.TORCH.getDefaultState(), 3);
		return true;
	}

	/** Un bloc au bord de la galerie : le minerai se ramasse, le trou, l'eau et la lave se rebouchent. */
	private void voisin(BlockPos haut, BlockState echelle, int y, int k, BlockPos v) {
		BlockState s = w.getBlockState(v);
		boolean trou = s.getMaterial() == Material.AIR || s.getMaterial().isLiquid();
		if (!trou && !(minerai(s) && naturel(v, s)))
			return;
		if (trou && s.getFluidState().isEmpty() && creusee(haut, echelle, y, k, v))
			return;
		if (!trou)
			extraire(v, s);
		w.setBlockState(v, Blocks.COBBLESTONE.getDefaultState(), 3);
	}

	/** Cette place fait-elle deja partie de la mine ? */
	private static boolean creusee(BlockPos haut, BlockState echelle, int y, int k, BlockPos v) {
		int dx = v.getX() - haut.getX(), dz = v.getZ() - haut.getZ();
		if (dx == 0 && dz == 0)
			return true;
		if (v.getY() != y && v.getY() != y + 1)
			return false;
		Direction face = echelle.get(LadderBlock.FACING), cote = face.rotateY();
		int a = dx * cote.getXOffset() + dz * cote.getZOffset(), b = dx * face.getXOffset() + dz * face.getZOffset();
		if (Math.abs(a) > LONG || Math.abs(b) > BRANCHE)
			return false;
		Integer n = NUMEROS.get((a + 64) * 128 + b + 64);
		return n != null && n < k;
	}

	/** Une case du puits : l'echelle, son appui, et des murs pleins autour. */
	private void puiser(BlockPos p, BlockState echelle) {
		BlockState s = w.getBlockState(p);
		if (!naturel(p, s) && s.getBlock() != Blocks.LADDER) {
			ch.mine = 1 << 20;
			souci("Quelque chose bloque le puits de la mine.");
			return;
		}
		w.playEvent(2001, p, Block.getStateId(s.getMaterial() == Material.AIR ? Blocks.STONE.getDefaultState() : s));
		if (s.getBlock() != Blocks.LADDER)
			extraire(p, s);
		Direction appui = echelle.get(LadderBlock.FACING).getOpposite();
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos v = p.offset(d);
			BlockState t = w.getBlockState(v);
			boolean trou = t.getMaterial() == Material.AIR || t.getMaterial().isLiquid();
			if (trou && p.getY() < ch.coin.getY() - 3 || d == appui && !t.isSolidSide(w, v, echelle.get(LadderBlock.FACING))) {
				if (w.getTileEntity(v) == null && t.getBlockHardness(w, v) >= 0)
					w.setBlockState(v, Blocks.COBBLESTONE.getDefaultState(), 3);
			}
		}
		Material dessous = w.getBlockState(p.down()).getMaterial(); // une grotte ou de l'eau sous le puits
		if (dessous.isLiquid() || dessous == Material.AIR)
			w.setBlockState(p.down(), Blocks.COBBLESTONE.getDefaultState(), 3);
		w.setBlockState(p, echelle.with(LadderBlock.WATERLOGGED, false), 3);
		ch.mine++;
	}

	/** Toute la mine est creusee : il fouille encore les vieilles galeries, sans grand resultat. */
	private void fouiller(BlockPos haut, int etages) {
		fait("Fouille les vieilles galeries");
		if (etages == 0 || ch.mine >= 1 << 20) {
			souci("La mine est bloquée : retire mon poste et pose-le ailleurs.");
			return;
		}
		if (niveau() < 2)
			Metiers.souci(w, c, h, "La mine est presque vide : le niveau 2 permet de creuser plus bas.", ch.devant());
		int y = etage(haut, r.nextInt(etages), 9);
		if (!enBas && !descendre(haut, y))
			return;
		BlockPos p = place(haut, (BlockState) puits(ch)[1], (int) Math.round(e.getPosY()), (r.nextBoolean() ? 1 : -1) * (2 + r.nextInt(5)), 0);
		if (visee < 0) {
			visee = 0;
			agir(200);
			return;
		}
		visee = -1;
		ajouter(new ItemStack(Items.COBBLESTONE, 3 + r.nextInt(3)));
		if (r.nextInt(6) == 0)
			ajouter(new ItemStack(r.nextInt(3) == 0 ? Items.IRON_ORE : Items.COAL));
		if (vide(p))
			e.getNavigator().tryMoveToXYZ(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.5);
		attendre(60);
	}
}
