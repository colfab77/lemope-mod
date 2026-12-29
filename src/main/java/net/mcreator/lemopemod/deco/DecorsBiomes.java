package net.mcreator.lemopemod.deco;

import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.ISeedReader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.fluid.Fluids;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.block.SableblancBlock;
import net.mcreator.lemopemod.block.PicdeglaceBlock;
import net.mcreator.lemopemod.block.GresblancBlock;
import net.mcreator.lemopemod.deco.SolsBiomes.Pays;

import java.util.Random;

import static net.mcreator.lemopemod.deco.SolsBiomes.etat;

/**
 * Les decors des deserts, des neiges et des lacs volcaniques, faits avec les blocs des biomes : herbes, rochers, buttes a couches, arbres, tas de
 * ferraille, arches, ruines, bouquets de cristaux. Appele une fois par troncon ; tout reste a moins de 14 blocs de son centre.
 */
public class DecorsBiomes extends Feature<NoFeatureConfig> {
	private final Pays pays;

	DecorsBiomes(Pays pays) {
		super(NoFeatureConfig.field_236558_a_);
		this.pays = pays;
	}

	@Override
	public boolean generate(ISeedReader w, ChunkGenerator gen, Random r, BlockPos pos, NoFeatureConfig config) {
		int x0 = (pos.getX() >> 4) << 4, z0 = (pos.getZ() >> 4) << 4;
		if (this.pays.neige())
			geler(w, x0, z0);
		BlockPos ici = sol(w, x0 + r.nextInt(16), z0 + r.nextInt(16)), centre = sol(w, x0 + 6 + r.nextInt(5), z0 + 6 + r.nextInt(5));
		switch (this.pays) {
			case RATS :
				if (centre != null) {
					int k = r.nextInt(100);
					if (k < 7)
						butte(w, r, centre);
					else if (k < 16)
						baobab(w, r, centre);
					else if (k < 22)
						ferraille(w, r, centre);
					else if (k < 32)
						rocher(w, r, centre, etat("gres_rouille"), etat("roche_mesa"), null);
				}
				touffes(w, r, x0, z0, "herbe_rouille", 2, 7);
				touffes(w, r, x0, z0, "ronce_rouille", 1, 2);
				break;
			case DUNES :
				if (centre != null) {
					int k = r.nextInt(100);
					if (k < 4)
						arche(w, r, centre);
					else if (k < 7)
						ruine(w, r, centre, "colonne_dunes", "briques_dunes", "gres_dunes_soleil", r.nextBoolean() ? "mosaique_oasis" : "mosaique_crepuscule");
					else if (k < 19)
						rocher(w, r, centre, etat("gres_dunes"), etat("roche_ambree"), null);
				}
				touffes(w, r, x0, z0, "herbe_dunes", 2, 6);
				if (r.nextInt(4) == 0)
					touffes(w, r, x0, z0, "fleur_dunes", 1, 3);
				break;
			case BRAISES :
				if (centre != null) {
					int k = r.nextInt(100);
					if (k < 3)
						ruine(w, r, centre, "briques_gres_blanc", "briques_gres_blanc", "gres_blanc_hieroglyphes", "briques_gres_blanc");
					else if (k < 12)
						rocher(w, r, centre, GresblancBlock.block.getDefaultState(), etat("briques_gres_blanc"), null);
				}
				touffes(w, r, x0, z0, "herbe_dunes", 1, 4);
				break;
			case VOLCANS :
				for (int n = r.nextInt(3); n > 0; n--)
					braises(w, r, x0 + r.nextInt(16), z0 + r.nextInt(16));
				break;
			default :
				neiges(w, r, x0, z0, ici, centre);
				break;
		}
		return true;
	}

	private void neiges(ISeedReader w, Random r, int x0, int z0, BlockPos ici, BlockPos centre) {
		boolean givrelame = this.pays == Pays.GIVRELAME, froidhiver = this.pays == Pays.FROIDHIVER, lac = this.pays == Pays.CRISTALFIGE;
		if (centre != null) {
			int k = r.nextInt(100);
			if (k < (givrelame ? 20 : lac ? 9 : 2))
				cristaux(w, r, centre);
			else if (k < 24 && givrelame || k < 4 && this.pays == Pays.MONTBLIZARD || k < 10 && this.pays == Pays.VALLEE)
				sapin(w, r, centre);
			else if (k > 97 && !lac)
				ruine(w, r, centre, "colonne_givre", "briques_givre_enneigees", "granit_givre_grave", "granit_givre_poli");
			else if (k > 84)
				rocher(w, r, centre, etat("granit_givre"), etat("granit_givre"), etat("neige_scintillante"));
			else if (froidhiver && k < 55) {
				if (r.nextInt(3) == 0)
					sapin(w, r, centre);
				else
					bouleau(w, r, centre);
				if (r.nextInt(3) == 0 && ici != null && ici.distanceSq(centre) > 20)
					bouleau(w, r, ici);
			}
		}
		if (!lac)
			touffes(w, r, x0, z0, "herbe_gelee", 1, froidhiver ? 9 : 4);
		if (givrelame)
			for (int n = r.nextInt(4); n > 0; n--) {
				BlockPos p = this.sol(w, x0 + r.nextInt(16), z0 + r.nextInt(16));
				if (p != null)
					w.setBlockState(p, PicdeglaceBlock.block.getDefaultState(), 2);
			}
		if (givrelame || lac && r.nextInt(3) == 0)
			touffes(w, r, x0, z0, "eclat_givre", 1, 3);
	}

	// ------------------------------------------------------------------ outils
	/** Le premier bloc libre au-dessus d'un sol de ce biome, ou null (eau, arbre, structure, autre biome). */
	private BlockPos sol(ISeedReader w, int x, int z) {
		BlockPos p = new BlockPos(x, w.getHeight(Heightmap.Type.OCEAN_FLOOR, x, z), z);
		BlockState s = w.getBlockState(p.down());
		boolean bon;
		switch (this.pays) {
			case RATS :
				bon = s.isIn(etat("sable_rouille").getBlock()) || s.isIn(etat("terre_craquelee_rouge").getBlock());
				break;
			case DUNES :
				bon = s.isIn(etat("sable_dunes").getBlock());
				break;
			case BRAISES :
				bon = s.isIn(SableblancBlock.block);
				break;
			case VOLCANS :
				bon = s.isIn(Blocks.BASALT);
				break;
			default :
				bon = s.isIn(etat("neige_scintillante").getBlock()) || this.pays == Pays.CRISTALFIGE && s.isIn(etat("glace_cristal").getBlock());
				break;
		}
		return bon && w.isAirBlock(p) ? p : null;
	}

	/** Pose sans rien casser d'autre que de l'air, une plante ou un sol naturel. */
	private static void pose(ISeedReader w, BlockPos p, BlockState s) {
		BlockState la = w.getBlockState(p);
		if (la.isAir() || la.getMaterial().isReplaceable() || la.getBlock() instanceof BlocsPeuples.Plante || la.getBlock() instanceof LeavesBlock || SolsBiomes.naturel(la)
				|| la.isIn(SableblancBlock.block) || la.isIn(GresblancBlock.block))
			w.setBlockState(p, s, 2);
	}

	/** Descend un pilier jusqu'au sol dur, pour que rien ne flotte dans une pente. */
	private static void pied(ISeedReader w, BlockPos p, BlockState s) {
		BlockPos.Mutable q = new BlockPos.Mutable().setPos(p);
		for (int n = 0; n < 10; n++) {
			q.move(Direction.DOWN);
			if (w.getBlockState(q).isSolid())
				return;
			w.setBlockState(q, s, 2);
		}
	}

	private static BlockState couche(BlockState buche, Direction.Axis axe) {
		return buche.with(RotatedPillarBlock.AXIS, axe);
	}

	/** Des touffes de plantes groupees. */
	private void touffes(ISeedReader w, Random r, int x0, int z0, String plante, int groupes, int nombre) {
		for (int g = 0; g < groupes; g++) {
			int cx = x0 + r.nextInt(16), cz = z0 + r.nextInt(16);
			for (int n = 1 + r.nextInt(nombre); n > 0; n--) {
				BlockPos p = this.sol(w, cx + r.nextInt(7) - 3, cz + r.nextInt(7) - 3);
				if (p != null)
					w.setBlockState(p, etat(plante), 2);
			}
		}
	}

	/** L'eau calme a l'air libre gele, comme dans les neiges de Minecraft mais avec la glace de la dimension. */
	private static void geler(ISeedReader w, int x0, int z0) {
		BlockPos.Mutable p = new BlockPos.Mutable();
		for (int x = 0; x < 16; x++)
			for (int z = 0; z < 16; z++) {
				p.setPos(x0 + x, w.getHeight(Heightmap.Type.MOTION_BLOCKING, x0 + x, z0 + z) - 1, z0 + z);
				if (p.getY() > 0 && w.getFluidState(p).getFluid() == Fluids.WATER && w.getBlockState(p).isIn(Blocks.WATER) && w.getBiome(p).getTemperature(p) < 0.15F)
					w.setBlockState(p, etat("glace_cristal"), 2);
			}
	}

	// ------------------------------------------------------------------ rochers et reliefs
	private static void rocher(ISeedReader w, Random r, BlockPos c, BlockState a, BlockState b, BlockState chapeau) {
		for (int n = 1 + r.nextInt(3); n > 0; n--) {
			double rx = 1.3 + r.nextDouble() * 1.8, ry = 1.1 + r.nextDouble() * 1.9, rz = 1.3 + r.nextDouble() * 1.8;
			BlockPos o = c.add(r.nextInt(5) - 2, 0, r.nextInt(5) - 2);
			for (int x = -4; x <= 4; x++)
				for (int z = -4; z <= 4; z++) {
					int haut = Integer.MIN_VALUE;
					for (int y = -2; y <= 4; y++)
						if (x * x / (rx * rx) + y * y / (ry * ry) + z * z / (rz * rz) < 1 + r.nextDouble() * 0.15) {
							pose(w, o.add(x, y, z), r.nextInt(4) == 0 ? b : a);
							haut = y;
						}
					if (chapeau != null && haut >= 0 && w.isAirBlock(o.add(x, haut + 1, z)))
						pose(w, o.add(x, haut, z), chapeau);
				}
		}
	}

	/** Une butte au sommet plat, dont les couches de couleur suivent celles des falaises. */
	private static void butte(ISeedReader w, Random r, BlockPos c) {
		int h = 6 + r.nextInt(9);
		double rayon = 3.2 + r.nextDouble() * 2.6, a = r.nextDouble() * 6.28, b = r.nextDouble() * 6.28;
		for (int x = -8; x <= 8; x++)
			for (int z = -8; z <= 8; z++) {
				double d = Math.sqrt(x * x + z * z), t = Math.atan2(z, x);
				double bord = rayon + Math.sin(t * 3 + a) * 0.7 + Math.sin(t * 5 + b) * 0.4;
				for (int y = -4; y < h; y++) {
					// elle s'elargit au pied
					double e = bord + (y < 3 ? (3 - y) * 0.55 : 0) + (y == h - 1 ? -0.7 : 0);
					if (d <= e)
						pose(w, c.add(x, y, z), y == h - 1 ? etat("sable_rouille") : SolsBiomes.couche(c.getY() + y));
				}
			}
		if (r.nextInt(3) == 0)
			pose(w, c.up(h), etat("ronce_rouille"));
	}

	/** Une arche creusee par le vent. */
	private static void arche(ISeedReader w, Random r, BlockPos c) {
		int portee = 5 + r.nextInt(3);
		double haut = 6 + r.nextInt(4), a = r.nextDouble() * 3.14;
		for (int i = 0; i <= 40; i++) {
			double t = Math.PI * i / 40, gros = 1.1 + 0.9 * Math.abs(Math.cos(t));
			double px = Math.cos(t) * portee * Math.cos(a), pz = Math.cos(t) * portee * Math.sin(a), py = Math.sin(t) * haut - 1;
			for (int x = -2; x <= 2; x++)
				for (int y = -2; y <= 2; y++)
					for (int z = -2; z <= 2; z++)
						if (x * x + y * y + z * z <= gros * gros) {
							BlockPos p = c.add(Math.round(px) + x, Math.round(py) + y, Math.round(pz) + z);
							pose(w, p, etat((p.getY() & 3) == 0 ? "roche_ambree" : "gres_dunes"));
							if (i < 4 || i > 36)
								pied(w, p, etat("gres_dunes"));
						}
		}
	}

	/** Une plaque de basalte fendu ou couve la braise. */
	private void braises(ISeedReader w, Random r, int cx, int cz) {
		double rayon = 1.5 + r.nextDouble() * 1.8;
		for (int x = -3; x <= 3; x++)
			for (int z = -3; z <= 3; z++)
				if (Math.sqrt(x * x + z * z) < rayon + r.nextDouble() - 0.5) {
					BlockPos p = this.sol(w, cx + x, cz + z);
					if (p != null)
						w.setBlockState(p.down(), etat("basalte_braise"), 2);
				}
	}

	// ------------------------------------------------------------------ arbres
	/** Le baobab mort et blanc : gros tronc, quelques branches nues ou les vautours guettent. */
	private static void baobab(ISeedReader w, Random r, BlockPos c) {
		BlockState tronc = etat("buche_baobab_mort"), bois = etat("bois_baobab_mort");
		int h = 6 + r.nextInt(4);
		for (int x = 0; x <= 1; x++)
			for (int z = 0; z <= 1; z++) {
				int fin = h - r.nextInt(3);
				for (int y = 0; y < fin; y++)
					pose(w, c.add(x, y, z), tronc);
				pied(w, c.add(x, 0, z), tronc);
			}
		for (int[] d : new int[][]{{-1, 0}, {2, 1}, {1, -1}, {0, 2}})   // racines
			if (r.nextInt(4) != 0) {
				pose(w, c.add(d[0], 0, d[1]), bois);
				pied(w, c.add(d[0], 0, d[1]), bois);
			}
		int n = 4 + r.nextInt(3);
		for (int i = 0; i < n; i++) {
			double a = 6.28 * i / n + r.nextDouble() * 0.7, x = 0.5, z = 0.5, y = h - 2 - r.nextInt(2);
			for (int k = 0; k < 4 + r.nextInt(3); k++) {
				x += Math.cos(a);
				z += Math.sin(a);
				y += k < 2 ? 0.4 : 0.9;
				Direction.Axis axe = k >= 3 ? Direction.Axis.Y : Math.abs(Math.cos(a)) > 0.7 ? Direction.Axis.X : Direction.Axis.Z;
				pose(w, c.add(Math.round(x), Math.round(y), Math.round(z)), couche(bois, axe));
			}
		}
	}

	private static void feuille(ISeedReader w, BlockPos p, String id, int distance) {
		if (w.getBlockState(p).isAir())
			w.setBlockState(p, etat(id).with(LeavesBlock.DISTANCE, Math.max(1, Math.min(6, distance))), 2);
	}

	private static void bouleau(ISeedReader w, Random r, BlockPos c) {
		int h = 6 + r.nextInt(4);
		for (int y = 0; y < h; y++)
			pose(w, c.up(y), etat("buche_bouleau_hiver"));
		for (int y = h - 4; y <= h + 1; y++) {
			double rayon = y == h + 1 ? 0.8 : y == h ? 1.5 : y == h - 4 ? 1.6 : 2.4;
			for (int x = -2; x <= 2; x++)
				for (int z = -2; z <= 2; z++)
					if (Math.sqrt(x * x + z * z) <= rayon + r.nextDouble() * 0.35)
						feuille(w, c.add(x, y, z), "feuilles_bouleau_hiver", Math.abs(x) + Math.abs(z) + Math.max(0, y - h + 1));
		}
	}

	/** Un sapin en etages, charge de neige. */
	private static void sapin(ISeedReader w, Random r, BlockPos c) {
		int h = 9 + r.nextInt(6);
		for (int y = 0; y < h; y++)
			pose(w, c.up(y), etat("buche_sapin_neige"));
		for (int y = 2; y <= h + 1; y++) {
			int reste = h + 1 - y;
			double rayon = Math.min(3.3, reste * 0.42 + 0.3) * (reste % 3 == 0 ? 0.55 : reste % 3 == 1 ? 0.8 : 1.05);
			for (int x = -3; x <= 3; x++)
				for (int z = -3; z <= 3; z++)
					if (Math.sqrt(x * x + z * z) <= rayon)
						feuille(w, c.add(x, y, z), "feuilles_sapin_neige", Math.abs(x) + Math.abs(z) + Math.max(0, y - h + 1));
		}
	}

	// ------------------------------------------------------------------ traces des peuples
	/** Un tas de recuperation des rats : tole, planches, engrenages et parfois une lampe encore allumee. */
	private void ferraille(ISeedReader w, Random r, BlockPos c) {
		String[] tas = {"ferraille", "ferraille", "ferraille", "tole_rouillee", "tole_rouillee", "planches_recup", "engrenages_rouilles", "tole_rouillee_dalle"};
		for (int x = -3; x <= 3; x++)
			for (int z = -3; z <= 3; z++) {
				double h = 3.2 - Math.sqrt(x * x + z * z) + r.nextDouble() * 1.2 - 0.6;
				BlockPos p = h > 0 ? this.sol(w, c.getX() + x, c.getZ() + z) : null;
				for (int y = 0; p != null && y < h; y++)
					w.setBlockState(p.up(y), etat(tas[r.nextInt(y + 1 < h ? 7 : 8)]), 2);
			}
		for (int y = 0; y < 5; y++)
			pose(w, c.add(2, y, 0), etat("planches_recup_barriere"));
		pose(w, c.add(2, 5, 0), etat("lampe_ferraille"));
		pied(w, c.add(2, 0, 0), etat("planches_recup"));
	}

	/** Une salle en ruine de 9 sur 9 : dallage use, colonnes cassees, un bout de mur grave. */
	private static void ruine(ISeedReader w, Random r, BlockPos c, String colonne, String mur, String grave, String dallage) {
		BlockPos.Mutable q = new BlockPos.Mutable();
		for (int x = -4; x <= 4; x++)
			for (int z = -4; z <= 4; z++) {
				boolean bord = Math.abs(x) == 4 || Math.abs(z) == 4;
				BlockPos p = c.add(x, -1, z);
				if (r.nextInt(100) < (bord ? 60 : 80)) {
					pose(w, p, etat(bord || r.nextInt(3) == 0 ? mur : dallage));
					pied(w, p, etat(mur));
					for (int y = 1; y <= 5; y++)   // degage la pente, sans toucher a rien d'autre
						if (SolsBiomes.naturel(w.getBlockState(q.setPos(p).move(0, y, 0))))
							w.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
				}
			}
		for (int x = -3; x <= 3; x += 6)
			for (int z = -3; z <= 3; z += 6) {
				int h = 1 + r.nextInt(5);
				for (int y = -1; y < h; y++)
					pose(w, c.add(x, y, z), etat(colonne));
				pied(w, c.add(x, -1, z), etat(mur));
			}
		// le mur du fond, en escalier
		int casse = r.nextInt(3);
		for (int x = -2; x <= 2; x++)
			for (int y = -1; y < 4 - Math.abs(x - casse + 1); y++)
				pose(w, c.add(x, y, -4), etat(x == 0 && y == 1 ? grave : mur));
	}

	/** De grands cristaux penches, plantes dans la neige. */
	private static void cristaux(ISeedReader w, Random r, BlockPos c) {
		for (int n = 2 + r.nextInt(4); n > 0; n--) {
			double a = r.nextDouble() * 6.28, pente = 0.15 + r.nextDouble() * 0.4, h = 4 + r.nextInt(7), gros = 0.7 + r.nextDouble() * 0.9;
			String coeur = r.nextInt(3) == 0 ? "glace_prismatique" : "cristal_des_neiges";
			for (int y = -2; y < h; y++) {
				double e = gros * (y < h * 0.6 ? 1 : 1.6 * (1 - y / h) + 0.15);
				for (int x = -2; x <= 2; x++)
					for (int z = -2; z <= 2; z++)
						if (Math.abs(x) + Math.abs(z) <= e + 0.35)
							pose(w, c.add(Math.round(Math.cos(a) * pente * y) + x, y, Math.round(Math.sin(a) * pente * y) + z), etat(coeur));
			}
		}
		for (int n = 0; n < 6; n++) {
			BlockPos p = c.add(r.nextInt(7) - 3, 0, r.nextInt(7) - 3);
			if (w.isAirBlock(p) && SolsBiomes.neige(w.getBlockState(p.down())))
				w.setBlockState(p, etat("eclat_givre"), 2);
		}
	}
}
