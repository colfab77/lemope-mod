package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.block.BlockState;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.ArrayList;

/** Une route tracee par le joueur : droite, ou avec un seul coude. Elle se pose toute seule, colonne par colonne. */
public class Route {
	public enum Revetement {
		TERRE("Terre battue", 0, 1.25F), GRAVIER("Gravier", 1, 1.4F), PAVES("Pavés", 2, 1.6F), //
		/** Des murs, traces comme les routes (voir Murs). Ils se paient par colonne. */
		PALISSADE("Palissade", 3, Modele.BOIS, 2, 1), REMPART("Rempart", 3, Modele.PIERRE, 3, 3);

		public final String titre;
		/** Pierre depensee par bloc (en demi-unites, comme les chantiers), et vitesse des habitants dessus. */
		public final int cout;
		public final float vitesse;
		public final boolean mur;
		/** La famille de materiau, l'age qui le debloque, et l'epaisseur d'un mur. */
		public final int famille, age, epais;

		Revetement(String titre, int cout, float vitesse) {
			this.titre = titre;
			this.cout = cout;
			this.vitesse = vitesse;
			this.mur = false;
			this.famille = Modele.PIERRE;
			this.age = 1;
			this.epais = 0;
		}

		Revetement(String titre, int cout, int famille, int age, int epais) {
			this.titre = titre;
			this.cout = cout;
			this.vitesse = 1;
			this.mur = true;
			this.famille = famille;
			this.age = age;
			this.epais = epais;
		}

		public static Revetement de(String n) {
			for (Revetement r : values())
				if (r.name().equals(n))
					return r;
			return TERRE;
		}
	}

	public static final int NOMBRE = 40, LONG = 130;

	/** Une colonne posee : sa hauteur, et ce qu'il y avait avant (null : un sol du joueur, laisse tel quel). */
	static final class Case {
		final int y, paye;
		final BlockState avant;

		Case(int y, BlockState avant, int paye) {
			this.y = y;
			this.avant = avant;
			this.paye = paye;
		}
	}

	public int id;
	public int xa, za, xb, zb, largeur = 3;
	public Revetement sol = Revetement.TERRE;
	/** Combien de colonnes ont deja ete faites (ou sautees). */
	public int etape;
	final Map<Long, Case> posees = new LinkedHashMap<>();
	/** Pour un mur : ce qu'un raid a casse, a rebatir. */
	/** Pour un mur : a-t-il une porte au milieu, faute de route qui le traverse ? */
	boolean centrale;
	final java.util.Set<Long> brisees = new java.util.HashSet<>();
	private List<int[]> cases;

	public Route() {
	}

	public Route(int xa, int za, int xb, int zb, int largeur, Revetement sol) {
		this.xa = xa;
		this.za = za;
		// presque droite : tout a fait droite
		this.xb = Math.abs(xb - xa) < 3 && Math.abs(zb - za) > 3 ? xa : xb;
		this.zb = Math.abs(zb - za) < 3 && Math.abs(xb - xa) > 3 ? za : zb;
		this.largeur = sol.mur ? sol.epais : largeur <= 1 ? 1 : largeur >= 5 ? 5 : 3;
		this.sol = sol;
	}

	static long cle(int x, int z) {
		return (long) x << 32 | z & 0xFFFFFFFFL;
	}

	public int longueur() {
		return Math.abs(xb - xa) + Math.abs(zb - za) + 1;
	}

	/** Les colonnes, du debut a la fin : { x, z, distance au milieu de la route }. */
	public List<int[]> cases() {
		if (cases == null) {
			Map<Long, int[]> m = new LinkedHashMap<>();
			boolean enX = Math.abs(xb - xa) >= Math.abs(zb - za); // d'abord le long cote, puis le coude
			int cx = enX ? xb : xa, cz = enX ? za : zb;
			troncon(m, xa, za, cx, cz);
			troncon(m, cx, cz, xb, zb);
			cases = new ArrayList<>(m.values());
		}
		return cases;
	}

	private void troncon(Map<Long, int[]> m, int x0, int z0, int x1, int z1) {
		int dx = Integer.signum(x1 - x0), dz = Integer.signum(z1 - z0), n = Math.abs(x1 - x0) + Math.abs(z1 - z0), l = largeur / 2;
		boolean coude = x1 != xb || z1 != zb;
		if (n == 0 && !m.isEmpty())
			return;
		for (int i = 0; i <= n + (coude ? l : 0); i++) // le coude est plein jusqu'au coin
			for (int k = -l; k <= l; k++) {
				int x = x0 + dx * i + (dx == 0 ? k : 0), z = z0 + dz * i + (dx == 0 ? 0 : k), d = Math.abs(k);
				int[] la = m.get(cle(x, z));
				if (la == null)
					m.put(cle(x, z), new int[]{x, z, d});
				else
					la[2] = Math.min(la[2], d);
			}
	}

	private boolean longX() {
		return Math.abs(xb - xa) >= Math.abs(zb - za);
	}

	/** Dans cette colonne, le trace va-t-il d'est en ouest ? */
	boolean enX(int x, int z) {
		return longX() ? Math.abs(z - za) <= largeur / 2 : Math.abs(z - zb) <= largeur / 2 && xa != xb;
	}

	/** Les trois blocs du milieu du long cote : la porte d'un mur sans route. */
	boolean milieu(int x, int z) {
		return longX() ? Math.abs(x - (xa + xb) / 2) <= 1 && Math.abs(z - za) <= largeur / 2 : Math.abs(z - (za + zb) / 2) <= 1 && Math.abs(x - xa) <= largeur / 2;
	}

	/** Aux deux bouts et au coude, un rempart est plus haut. */
	boolean tour(int x, int z) {
		int cx = longX() ? xb : xa, cz = longX() ? za : zb;
		return Math.max(Math.abs(x - xa), Math.abs(z - za)) <= 1 || Math.max(Math.abs(x - xb), Math.abs(z - zb)) <= 1 || Math.max(Math.abs(x - cx), Math.abs(z - cz)) <= 1;
	}

	public boolean finie() {
		return etape >= cases().size();
	}

	public boolean couvre(int x, int z) {
		for (int[] k : cases())
			if (k[0] == x && k[1] == z)
				return true;
		return false;
	}

	public CompoundNBT ecrire() {
		CompoundNBT t = new CompoundNBT();
		t.putInt("id", id);
		t.putIntArray("bouts", new int[]{xa, za, xb, zb, largeur, etape});
		t.putString("sol", sol.name());
		t.putBoolean("centrale", centrale);
		return t;
	}

	CompoundNBT ecrireTout() {
		CompoundNBT t = ecrire();
		List<BlockState> etats = new ArrayList<>();
		int[] l = new int[posees.size() * 5];
		int i = 0;
		for (Map.Entry<Long, Case> e : posees.entrySet()) {
			Case k = e.getValue();
			if (k.avant != null && !etats.contains(k.avant))
				etats.add(k.avant);
			l[i++] = (int) (e.getKey() >> 32);
			l[i++] = (int) (long) e.getKey();
			l[i++] = k.y;
			l[i++] = k.avant == null ? -1 : etats.indexOf(k.avant);
			l[i++] = k.paye;
		}
		t.putIntArray("posees", l);
		ListNBT p = new ListNBT();
		for (BlockState s : etats)
			p.add(NBTUtil.writeBlockState(s));
		t.put("etats", p);
		t.putLongArray("brisees", new ArrayList<>(brisees));
		return t;
	}

	public static Route lire(CompoundNBT t) {
		int[] b = t.getIntArray("bouts");
		if (b.length != 6)
			return null;
		Route r = new Route(b[0], b[1], b[2], b[3], b[4], Revetement.de(t.getString("sol")));
		r.id = t.getInt("id");
		r.etape = b[5];
		r.centrale = t.getBoolean("centrale");
		int[] l = t.getIntArray("posees");
		ListNBT p = t.getList("etats", 10);
		for (long k : t.getLongArray("brisees"))
			r.brisees.add(k);
		for (int i = 0; i + 4 < l.length; i += 5)
			r.posees.put(cle(l[i], l[i + 1]), new Case(l[i + 2], l[i + 3] < 0 || l[i + 3] >= p.size() ? null : NBTUtil.readBlockState(p.getCompound(l[i + 3])), l[i + 4]));
		return r;
	}

	/** Le bloc sur lequel on marche dans cette colonne, ou null si la route n'y est pas. */
	BlockPos place(int x, int z) {
		Case k = posees.get(cle(x, z));
		return k == null ? null : new BlockPos(x, k.y, z);
	}
}
