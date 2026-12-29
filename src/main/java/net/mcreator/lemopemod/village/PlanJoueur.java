package net.mcreator.lemopemod.village;

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.block.material.Material;
import net.minecraft.block.MovingPistonBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.guilde.HotelDeVilleBlock;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.Arrays;
import java.util.ArrayList;

import java.io.ByteArrayOutputStream;

/** Une construction du joueur, copiee depuis la vue du dessus, que les chantiers savent refaire. Le contenu des coffres n'est jamais copie. */
public final class PlanJoueur {
	public static final int COTE_MAX = 48, HAUT_MAX = 72, BLOCS_MAX = 15000, NOMBRE_MAX = 12, PROFONDEUR_MAX = 8, NOM_MAX = 24;

	public int id;
	public String nom = "";
	/** Blocs laisses de cote pendant la copie (liquides, machines, cultures...). */
	public int ignores;
	public Modele modele;
	private int sx, sy, sz, sol;
	private final List<BlockState> palette = new ArrayList<>();
	/** Un nombre par case (x, puis z, puis y) : 0 = on n'y touche pas, sinon le numero dans la palette + 1. */
	private int[] cases;

	private PlanJoueur() {
	}

	// ---------------------------------------------------------------- lecture du monde, pareille pour le joueur et le serveur

	/** Hauteur de l'herbe autour de ce rectangle : le niveau du sol de la construction. */
	public static int base(World w, int x0, int z0, int x1, int z1) {
		int[] h = new int[2 * (x1 - x0 + 3) + 2 * (z1 - z0 + 1)];
		int n = 0;
		for (int x = x0 - 1; x <= x1 + 1; x++) {
			h[n++] = Terrain.sol(w, x, z0 - 1);
			h[n++] = Terrain.sol(w, x, z1 + 1);
		}
		for (int z = z0; z <= z1; z++) {
			h[n++] = Terrain.sol(w, x0 - 1, z);
			h[n++] = Terrain.sol(w, x1 + 1, z);
		}
		Arrays.sort(h);
		return h[n / 2];
	}

	/** Le bloc le plus haut de la construction. */
	public static int sommet(World w, int x0, int z0, int x1, int z1, int base) {
		BlockPos.Mutable p = new BlockPos.Mutable();
		for (int y = Math.min(255, base + HAUT_MAX); y > base; y--)
			for (int x = x0; x <= x1; x++)
				for (int z = z0; z <= z1; z++) {
					p.setPos(x, y, z);
					BlockState s = w.getBlockState(p);
					if (s.getMaterial() != Material.AIR && garde(w, p, s))
						return y;
				}
		return base;
	}

	/** Un bloc que le builder saura refaire. */
	private static boolean garde(World w, BlockPos p, BlockState s) {
		Material m = s.getMaterial();
		if (m.isLiquid() || m == Material.FIRE || m == Material.PORTAL || s.getBlockHardness(w, p) < 0 || s.getBlock() instanceof HotelDeVilleBlock
				|| s.getBlock() instanceof PistonHeadBlock || s.getBlock() instanceof MovingPistonBlock)
			return false;
		if (m == Material.PLANTS || m == Material.TALL_PLANTS || m == Material.OCEAN_PLANT || m == Material.SEA_GRASS)
			return s.getBlock() instanceof FlowerBlock || s.getBlock() instanceof FlowerPotBlock;
		if (s.hasTileEntity() && s.getBlock().getRegistryName() != null && !s.getBlock().getRegistryName().getNamespace().equals("minecraft"))
			// une machine du mod posee sans joueur peut etre incomplete : seulement celles de nos propres plans
			return Arrays.asList("tiroir_simple", "garde_manger", "controleur_tiroirs").contains(s.getBlock().getRegistryName().getPath());
		return Modele.connu(s);
	}

	private static boolean terre(BlockState s) {
		Material m = s.getMaterial();
		return m == Material.EARTH || m == Material.ORGANIC || m == Material.SAND || m == Material.CLAY || m == Material.SNOW || m == Material.SNOW_BLOCK
				|| s.isIn(net.minecraftforge.common.Tags.Blocks.STONE) || s.isIn(net.minecraftforge.common.Tags.Blocks.ORES);
	}

	/** Copie la construction ; null si elle est vide. Le rectangle est deja verifie. */
	static PlanJoueur copier(World w, int x0, int z0, int x1, int z1, int profondeur, String nom) {
		int base = base(w, x0, z0, x1, z1), haut = sommet(w, x0, z0, x1, z1, base), bas = Math.max(1, base - profondeur);
		PlanJoueur r = new PlanJoueur();
		r.nom = nom;
		r.sx = x1 - x0 + 1;
		r.sy = haut - bas + 1;
		r.sz = z1 - z0 + 1;
		r.sol = base - bas;
		r.cases = new int[r.sx * r.sy * r.sz];
		Map<BlockState, Integer> num = new HashMap<>();
		BlockPos.Mutable p = new BlockPos.Mutable();
		int i = 0, vrais = 0;
		for (int y = bas; y <= haut; y++)
			for (int z = z0; z <= z1; z++)
				for (int x = x0; x <= x1; x++, i++) {
					p.setPos(x, y, z);
					BlockState s = w.getBlockState(p);
					if (s.getMaterial() == Material.AIR) {
						if (y > base || profondeur == 0)
							continue; // au-dessus du sol, le chantier degage deja la place
						s = net.minecraft.block.Blocks.AIR.getDefaultState();
					} else if (y <= base && terre(s))
						continue;
					else if (!garde(w, p, s)) {
						r.ignores++;
						continue;
					} else
						vrais++;
					if (s.hasProperty(BlockStateProperties.WATERLOGGED))
						s = s.with(BlockStateProperties.WATERLOGGED, false);
					if (s.getBlock() instanceof LeavesBlock && s.hasProperty(LeavesBlock.PERSISTENT))
						s = s.with(LeavesBlock.PERSISTENT, true);
					Integer n = num.get(s);
					if (n == null) {
						r.palette.add(s);
						num.put(s, n = r.palette.size());
					}
					r.cases[i] = n;
				}
		if (vrais == 0 || vrais > BLOCS_MAX)
			return null;
		r.batir();
		return r;
	}

	private void batir() {
		List<Modele.Bloc> l = new ArrayList<>();
		int i = 0;
		for (int y = 0; y < sy; y++)
			for (int z = 0; z < sz; z++)
				for (int x = 0; x < sx; x++) {
					int c = cases[i++];
					if (c > 0 && c <= palette.size())
						l.add(new Modele.Bloc(new BlockPos(x, y, z), palette.get(c - 1), true));
				}
		modele = new Modele(sx, sy, sz, sol, l);
	}

	// ---------------------------------------------------------------- sauvegarde et envoi

	public CompoundNBT ecrire() {
		CompoundNBT t = new CompoundNBT();
		t.putInt("id", id);
		t.putString("nom", nom);
		t.putIntArray("taille", new int[]{sx, sy, sz, sol});
		ListNBT l = new ListNBT();
		for (BlockState s : palette)
			l.add(NBTUtil.writeBlockState(s));
		t.put("palette", l);
		// presque toujours un octet par case
		ByteArrayOutputStream o = new ByteArrayOutputStream(cases.length + 16);
		for (int c : cases) {
			while (c >= 128) {
				o.write(c & 127 | 128);
				c >>= 7;
			}
			o.write(c);
		}
		t.putByteArray("cases", o.toByteArray());
		return t;
	}

	/** null si le plan est abime. */
	public static PlanJoueur lire(CompoundNBT t) {
		int[] d = t.getIntArray("taille");
		if (d.length != 4 || d[0] < 1 || d[1] < 1 || d[2] < 1 || d[0] > COTE_MAX || d[2] > COTE_MAX || d[1] > 256)
			return null;
		PlanJoueur r = new PlanJoueur();
		r.id = t.getInt("id");
		r.nom = t.getString("nom");
		r.sx = d[0];
		r.sy = d[1];
		r.sz = d[2];
		r.sol = d[3];
		ListNBT l = t.getList("palette", 10);
		for (int i = 0; i < l.size(); i++)
			r.palette.add(NBTUtil.readBlockState(l.getCompound(i)));
		r.cases = new int[r.sx * r.sy * r.sz];
		byte[] o = t.getByteArray("cases");
		for (int i = 0, k = 0; i < r.cases.length && k < o.length; i++) {
			int v = 0, dec = 0;
			while (k < o.length && o[k] < 0) {
				v |= (o[k++] & 127) << dec;
				dec += 7;
			}
			if (k < o.length)
				v |= o[k++] << dec;
			r.cases[i] = v;
		}
		r.batir();
		return r;
	}

	public static PlanJoueur parId(Iterable<PlanJoueur> l, int id) {
		for (PlanJoueur p : l)
			if (p.id == id)
				return p;
		return null;
	}
}
