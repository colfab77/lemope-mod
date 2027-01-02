package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Rotation;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.block.BlockState;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/** Un batiment pose sur le plan de la cite : sa place, son sens, ses bois et son avancement. Sert au serveur et au joueur. */
public class Chantier {
	private static final Rotation[] TOURS = {Rotation.NONE, Rotation.CLOCKWISE_90, Rotation.CLOCKWISE_180, Rotation.COUNTERCLOCKWISE_90};

	public int id;
	public Batiment bat;
	/** Coin nord-ouest du terrain, a la hauteur de l'herbe. */
	public BlockPos coin = BlockPos.ZERO;
	/** Quarts de tour (0 : la facade regarde le nord). */
	public int tour;
	public Bois murs = Bois.CHENE, toits = Bois.EPICEA;
	/** D'abord une etape par colonne de terrain, puis une par bloc du plan. */
	public int etape;
	public boolean fini;
	/** Son niveau, et vrai pendant le chantier qui l'y amene (il reste utilisable comme au niveau d'avant). */
	public int niveau = 1;
	public boolean agrandit;
	/** « Reparer » : on remet le plan, et ce qui n'en fait pas partie est mis de cote. */
	boolean repare;
	/** Ce que le joueur avait range dans les coffres demontes : remis dans les nouveaux a la fin. */
	final List<ItemStack> garde = new ArrayList<>();
	/** Le bloc de surface du terrain (herbe, sable, neige...). */
	public String surface = "minecraft:grass_block";
	/** Pour une construction du joueur (bat = PERSO) : le numero du plan, son nom, sa taille, et le plan lui-meme (null cote joueur s'il n'est pas encore recu). */
	public int plan, ptx = 1, ptz = 1;
	public String pnom = "";
	public Modele perso;
	/** Les lits (et le tonneau de la mairie) ajoutes apres coup aux batiments deja finis : une seule fois. */
	boolean litsPoses;
	/** Sa pancarte (voir Pancarte), et vrai si le joueur l'a cassee. */
	BlockPos pancarte;
	boolean sansPancarte;
	/** Mineur : le nombre de cases de sa mine deja creusees. */
	public int mine;
	/** Un builder construit ici : jusqu'a quand, et ce qu'il ajoute a la vitesse. */
	transient int aide, aides;
	/** Deja prevenu que les materiaux manquent (pas garde dans la sauvegarde). */
	transient boolean averti;
	/** Tour-lanterne : l'heure du monde a la derniere alerte. */
	transient long alerte;

	public Chantier(Batiment bat, BlockPos coin, int tour) {
		this.bat = bat;
		this.coin = coin;
		this.tour = tour & 3;
	}

	/** Un chantier pour une construction du joueur. */
	public static Chantier de(PlanJoueur p, BlockPos coin, int tour) {
		Chantier c = new Chantier(Batiment.PERSO, coin, tour);
		c.adopter(p);
		return c;
	}

	private void adopter(PlanJoueur p) {
		plan = p.id;
		pnom = p.nom;
		perso = p.modele;
		ptx = perso.sx;
		ptz = perso.sz;
	}

	public Modele modele() {
		return bat == Batiment.PERSO ? perso : agrandit ? Modele.agrandir(bat, niveau) : Modele.de(bat, niveau);
	}

	/** Le batiment tel qu'il sert : pendant un agrandissement, celui du niveau d'avant. */
	public int niveauUtile() {
		return agrandit ? niveau - 1 : niveau;
	}

	/** Fini, ou en train de s'agrandir. */
	public boolean sert() {
		return fini || agrandit;
	}

	public String titre() {
		return bat == Batiment.PERSO ? pnom : bat.titre;
	}

	public int tx() {
		return bat == Batiment.PERSO ? ptx : bat.tx;
	}

	public int tz() {
		return bat == Batiment.PERSO ? ptz : bat.tz;
	}

	/** La couche du plan qui remplace l'herbe. */
	public int sol() {
		return bat == Batiment.PERSO ? perso == null ? 0 : perso.sol : bat.sol;
	}

	public int largeur() {
		return (tour & 1) == 0 ? tx() : tz();
	}

	public int profondeur() {
		return (tour & 1) == 0 ? tz() : tx();
	}

	public int colonnes() {
		return tx() * tz();
	}

	public int total() {
		Modele m = modele();
		return colonnes() + (m == null ? 0 : m.blocs.size());
	}

	/** Une place du terrain (facade au nord) dans le monde, sans la hauteur. */
	private int[] tourner(int x, int z) {
		switch (tour) {
			case 1 :
				return new int[]{tz() - 1 - z, x};
			case 2 :
				return new int[]{tx() - 1 - x, tz() - 1 - z};
			case 3 :
				return new int[]{z, tx() - 1 - x};
			default :
				return new int[]{x, z};
		}
	}

	private int[] local(Modele m, BlockPos p) {
		return tourner(p.getX() + (tx() - m.sx) / 2, p.getZ() + (tz() - m.sz) / 2);
	}

	/** Un bloc du plan, dans le monde. */
	public BlockPos monde(Modele m, BlockPos p) {
		int[] q = local(m, p);
		return new BlockPos(coin.getX() + q[0], coin.getY() + p.getY() - sol(), coin.getZ() + q[1]);
	}

	public BlockState etat(BlockState duPlan) {
		return (bat == Batiment.PERSO ? duPlan : Bois.changer(duPlan, murs, toits)).rotate(TOURS[tour]);
	}

	public Rotation rotation() {
		return TOURS[tour];
	}

	/** Le sol du terrain a cette place (x de gauche a droite, z = 0 devant la facade). */
	BlockPos terrain(int x, int z) {
		int[] q = tourner(x, z);
		return new BlockPos(coin.getX() + q[0], coin.getY(), coin.getZ() + q[1]);
	}

	/** Juste devant la facade. */
	public BlockPos devant() {
		int[] q = tourner(tx() / 2, -1);
		return new BlockPos(coin.getX() + q[0], coin.getY() + 1, coin.getZ() + q[1]);
	}

	/** Le coin du terrain de l'hotel de ville, pour que le bloc deja pose tombe a sa place dans le plan. */
	public static BlockPos coinHotel(BlockPos hotel, int tour) {
		Modele m = Modele.de(Batiment.HOTEL_DE_VILLE);
		if (m == null)
			return hotel.down();
		for (Modele.Bloc b : m.blocs)
			if (b.etat.getBlock() instanceof net.mcreator.lemopemod.guilde.HotelDeVilleBlock) {
				int[] q = new Chantier(Batiment.HOTEL_DE_VILLE, hotel, tour).local(m, b.p);
				return new BlockPos(hotel.getX() - q[0], hotel.getY() - b.p.getY(), hotel.getZ() - q[1]);
			}
		return hotel.down();
	}

	public boolean couvre(int x, int z) {
		return x >= coin.getX() && z >= coin.getZ() && x < coin.getX() + largeur() && z < coin.getZ() + profondeur();
	}

	public boolean chevauche(Chantier o) {
		return coin.getX() < o.coin.getX() + o.largeur() && o.coin.getX() < coin.getX() + largeur() && coin.getZ() < o.coin.getZ() + o.profondeur()
				&& o.coin.getZ() < coin.getZ() + profondeur();
	}

	/** Ce qu'il manque encore, en demi-unites par famille. */
	public int[] reste() {
		Modele m = modele();
		if (fini || m == null)
			return new int[Modele.FAMILLES];
		return m.restes[Math.max(0, Math.min(m.blocs.size(), etape - colonnes()))];
	}

	/** Les objets exacts qu'il manque encore (constructions du joueur, bloc d'or, enclume). */
	public Map<Item, Integer> resteSpecial() {
		Modele m = modele();
		return fini || m == null ? Collections.emptyMap() : m.speciaux(etape - colonnes());
	}

	/** Pour la sauvegarde : avec les objets gardes, inutiles au joueur qui regarde. */
	public CompoundNBT ecrireTout() {
		CompoundNBT t = ecrire();
		ListNBT l = new ListNBT();
		for (ItemStack s : garde) {
			CompoundNBT x = s.write(new CompoundNBT());
			x.putInt("n", s.getCount());
			l.add(x);
		}
		if (!l.isEmpty())
			t.put("garde", l);
		return t;
	}

	public CompoundNBT ecrire() {
		CompoundNBT t = new CompoundNBT();
		t.putInt("id", id);
		t.putString("bat", bat.id);
		t.putLong("coin", coin.toLong());
		t.putInt("tour", tour);
		t.putString("murs", murs.name());
		t.putString("toits", toits.name());
		t.putInt("etape", etape);
		t.putBoolean("fini", fini);
		if (mine > 0)
			t.putInt("mine", mine);
		t.putInt("niveau", niveau);
		t.putBoolean("agrandit", agrandit);
		if (repare)
			t.putBoolean("repare", true);
		t.putString("surface", surface);
		t.putBoolean("litsPoses2", litsPoses);
		if (pancarte != null)
			t.putLong("pancarte", pancarte.toLong());
		t.putBoolean("sansPancarte", sansPancarte);
		if (bat == Batiment.PERSO) {
			t.putInt("plan", plan);
			t.putString("pnom", pnom);
			t.putInt("ptx", ptx);
			t.putInt("ptz", ptz);
		}
		return t;
	}

	/** null si ce batiment n'existe plus dans le mod. plans : les constructions du joueur deja connues. */
	public static Chantier lire(CompoundNBT t, Iterable<PlanJoueur> plans) {
		Batiment b = Batiment.de(t.getString("bat"));
		if (b == null)
			return null;
		Chantier c = new Chantier(b, BlockPos.fromLong(t.getLong("coin")), t.getInt("tour"));
		c.id = t.getInt("id");
		c.murs = Bois.de(t.getString("murs"), Bois.CHENE);
		c.toits = Bois.de(t.getString("toits"), Bois.EPICEA);
		c.etape = Math.max(0, t.getInt("etape"));
		c.fini = t.getBoolean("fini");
		c.mine = Math.max(0, t.getInt("mine"));
		c.niveau = Math.max(1, Math.min(b.niveaux(), t.getInt("niveau")));
		c.agrandit = t.getBoolean("agrandit") && c.niveau > 1 && !c.fini;
		c.repare = t.getBoolean("repare") && !c.fini && !c.agrandit;
		ListNBT l = t.getList("garde", 10);
		for (int i = 0; i < l.size(); i++) {
			ItemStack s = ItemStack.read(l.getCompound(i));
			s.setCount(l.getCompound(i).getInt("n"));
			if (!s.isEmpty())
				c.garde.add(s);
		}
		if (b == Batiment.PERSO) {
			c.plan = t.getInt("plan");
			c.pnom = t.getString("pnom");
			c.ptx = Math.max(1, t.getInt("ptx"));
			c.ptz = Math.max(1, t.getInt("ptz"));
			PlanJoueur p = PlanJoueur.parId(plans, c.plan);
			if (p != null)
				c.adopter(p);
		}
		c.litsPoses = t.getBoolean("litsPoses2"); // « litsPoses » : avant que ceux de la mairie ne montent a l'etage
		c.pancarte = t.contains("pancarte") ? BlockPos.fromLong(t.getLong("pancarte")) : null;
		c.sansPancarte = t.getBoolean("sansPancarte");
		if (t.contains("surface"))
			c.surface = t.getString("surface");
		return c;
	}
}
