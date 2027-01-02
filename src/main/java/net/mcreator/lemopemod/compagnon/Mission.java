package net.mcreator.lemopemod.compagnon;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItem;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.outils.Cultures;
import net.mcreator.lemopemod.outils.Abattage;

import java.util.Set;
import java.util.List;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.ArrayDeque;

/**
 * Une mission : un plan fixe, suivi jusqu'au bout. Elle garde tout son etat (sauvegarde avec le compagnon) et ne depend jamais
 * du maitre : il peut partir, changer de dimension ou relancer le jeu.
 *
 * - CHUNK : des galeries regulieres ({@link PlanGalerie}) ; tout filon qui apparait est pris en entier ;
 * - BOIS : tous les arbres de la zone, entiers, et un jeune arbre replante ;
 * - CHAMP : tout ce qui est mur dans la zone, et replante.
 *
 * Regles : jamais une construction ; l'eau et la lave sont bouchees avant d'avancer ; une case impossible est sautee ; trop
 * d'echecs de suite, et la mission se met en pause en disant pourquoi.
 */
public final class Mission {
	public static final int CHUNK = 0, BOIS = 1, CHAMP = 2;
	public static final String[] NOMS = {"Miner le chunk", "Couper la zone", "Récolter le champ"};
	public static final String[] HAUTEURS = {"autour de toi", "profond (5 à 13)", "moyen (14 à 30)", "toute la roche"};
	public static final String[] TAILLES_MINE = {"1 chunk", "4 chunks", "9 chunks"}, TAILLES_ZONE = {"16 × 16", "32 × 32", "48 × 48"};
	/** Reglages venus du menu : 1000 + type x 100 + hauteur x 10 + taille. */
	public static final int ORDRE = 1000;

	final int type, hauteur, taille;
	final String monde;
	final BlockPos depart;
	private boolean couloir;
	private int yDepart, yMin, couches;
	private int index;
	boolean pause;
	String motif = "";
	private int ticks, blocs, minerais, arbres, recoltes, sautes, tropDurs, chutes;
	/** Les blocs qu'elle a poses elle-meme (ponts, bouchons) : elle a le droit de les recreuser. */
	private final Set<Long> poses = new HashSet<>();

	// ------------------------------------------------------------------ en cours (recalcule apres un chargement)
	private List<BlockPos> chemin;
	private BlockPos creuse;
	private boolean creuseFilon, saut;
	private int progres, duree, immobile, echecs, marche, prepare = -1, regarde = -1;
	private final ArrayDeque<BlockPos> filon = new ArrayDeque<>();
	private final Set<Long> vus = new HashSet<>();
	private List<BlockPos> cibles;
	private BlockPos cible;
	private int colonne, total;
	private final ArrayDeque<BlockPos> aAbattre = new ArrayDeque<>();
	private final List<BlockPos> pieds = new ArrayList<>();
	private BlockState essence;

	private Mission(int type, int hauteur, int taille, String monde, BlockPos depart) {
		this.type = type;
		this.hauteur = hauteur;
		this.taille = taille;
		this.monde = monde;
		this.depart = depart;
	}

	static String cle(World w) {
		return w.getDimensionKey().getLocation().toString();
	}

	static Mission creer(World w, int type, int hauteur, int taille, BlockPos depart) {
		Mission m = new Mission(type, hauteur, taille, cle(w), depart.toImmutable());
		if (type != CHUNK)
			return m;
		int sol = w.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, depart.getX(), depart.getZ()), y = depart.getY();
		m.couloir = sol - y > 8;
		BlockPos e = PlanGalerie.entree(depart, taille + 1);
		m.yDepart = m.couloir ? y : w.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, e.getX(), e.getZ());
		int plafond = Math.max(7, sol - 6);
		m.yMin = hauteur == 0 ? Math.max(5, Math.min(y - 6, plafond - 6)) : hauteur == 2 ? 14 : 5;
		int haut = hauteur == 0 || hauteur == 1 ? m.yMin + 6 : hauteur == 2 ? 28 : 61;
		m.couches = Math.max(1, (Math.min(haut, plafond) - m.yMin) / 2 + 1);
		return m;
	}

	// ====================================================================== ce que montre le menu
	boolean mine() {
		return this.type == CHUNK;
	}

	byte intention() {
		return this.type == BOIS ? Cerveau.I_BOIS : this.type == CHAMP ? Cerveau.I_CHAMPS : Cerveau.I_MINE;
	}

	/** Avancement, de 0 a 1000. */
	int avancement() {
		if (mine())
			return 1000 * this.index / Math.max(1, chemin().size());
		return this.cibles == null || this.total == 0 ? 0 : 1000 * (this.total - this.cibles.size() - (this.cible != null ? 1 : 0)) / this.total;
	}

	/** Secondes qui restent, d'apres son vrai rythme. */
	private int reste() {
		int fait = avancement();
		if (fait < 20)
			return mine() ? (chemin().size() - this.index) * 26 / 20 : 0;
		return (int) ((long) this.ticks * (1000 - fait) / fait / 20);
	}

	CompoundNBT fiche() {
		CompoundNBT t = new CompoundNBT();
		t.putInt("type", this.type);
		t.putString("nom", NOMS[this.type] + " : " + (mine() ? TAILLES_MINE : TAILLES_ZONE)[this.taille]);
		t.putBoolean("pause", this.pause);
		t.putString("motif", this.motif);
		t.putInt("part", avancement());
		t.putInt("reste", reste());
		t.putString("bilan", bilan());
		return t;
	}

	String bilan() {
		if (this.type == BOIS)
			return compte(this.arbres, "arbre") + (this.sautes > 0 ? ", " + this.sautes + " hors d'atteinte" : "");
		if (this.type == CHAMP)
			return compte(this.recoltes, "plante") + (this.sautes > 0 ? ", " + this.sautes + " hors d'atteinte" : "");
		return compte(this.minerais, "minerai") + ", " + compte(this.blocs, "bloc") + (this.tropDurs > 0 ? ", " + this.tropDurs + " trop durs" : "");
	}

	private static String compte(int n, String mot) {
		return n + " " + mot + (n > 1 ? "s" : "");
	}

	int minerais() {
		return this.minerais;
	}

	int sautes() {
		return this.sautes;
	}

	/** Les deux coins de la zone travaillee. */
	BlockPos[] zone() {
		if (mine()) {
			int c = this.taille + 1, x = PlanGalerie.origine(this.depart.getX(), c), z = PlanGalerie.origine(this.depart.getZ(), c);
			return new BlockPos[]{new BlockPos(x, this.yMin, z), new BlockPos(x + 16 * c - 1, this.yMin + 2 * this.couches - 1, z + 16 * c - 1)};
		}
		int r = rayon();
		return new BlockPos[]{this.depart.add(-r, -4, -r), this.depart.add(r, 8, r)};
	}

	private int rayon() {
		return 8 * (this.taille + 1);
	}

	/** La zone gardee en marche : {troncon x, troncon z, rayon}. */
	int[] tenir(Compagnon c) {
		BlockPos p = mine() ? c.getPosition() : this.depart;
		return new int[]{p.getX() >> 4, p.getZ() >> 4, mine() ? 1 : rayon() + 15 >> 4};
	}

	// ====================================================================== vie de la mission
	void reprendre() {
		this.pause = false;
		this.motif = "";
		this.echecs = this.immobile = this.chutes = this.marche = 0;
		this.prepare = this.regarde = -1;
		this.saut = true;
	}

	void suspendre(Compagnon c, String pourquoi) {
		lacher(c);
		this.pause = true;
		this.motif = pourquoi;
	}

	private void bloquer(Compagnon c, String pourquoi) {
		suspendre(c, pourquoi);
		c.direMission("missionbloquee", pourquoi);
	}

	/** Hors service pendant la mission : elle se repare et reprend ; trois fois de suite, c'est trop dangereux. */
	void chute(Compagnon c) {
		lacher(c);
		if (++this.chutes >= 3)
			bloquer(c, "cet endroit est trop dangereux pour moi");
	}

	/** Oublie le bloc en cours (interruption) ; le plan, lui, reste. */
	void lacher(Compagnon c) {
		if (this.creuse != null)
			c.world.sendBlockBreakProgress(c.getEntityId(), this.creuse, -1);
		this.creuse = null;
		this.marche = 0;
	}

	void tick(Compagnon c) {
		if (!(c.world instanceof ServerWorld))
			return;
		if (!this.monde.equals(cle(c.world))) {
			bloquer(c, "ce chantier est dans une autre dimension");
			return;
		}
		this.ticks++;
		if (++this.immobile > 300) {
			this.immobile = 0;
			echouer(c, "je n'arrive plus à avancer");
			return;
		}
		if (!this.aAbattre.isEmpty()) {
			abattre(c);
			return;
		}
		if (this.creuse != null) {
			creuser(c);
			return;
		}
		if (c.sacPlein()) {
			if (!c.expedierAuCoffre())
				bloquer(c, c.coffre() == null ? "mon sac est plein et je n'ai pas de coffre" : "mon sac et le coffre sont pleins");
			return;
		}
		if (mine())
			galerie(c);
		else
			zone(c);
	}

	private void progres() {
		this.immobile = 0;
	}

	// ====================================================================== creuser un bloc
	/** Elle s'attaque a ce bloc ; faux si ses outils ne suffisent pas. */
	private boolean viser(Compagnon c, BlockPos p, boolean unFilon) {
		BlockState s = c.world.getBlockState(p);
		if (!c.saitRecolter(s))
			return false;
		ItemStack o = c.outilPour(s);
		float v = o.isEmpty() ? 2.5F : Math.max(2.5F, o.getDestroySpeed(s));
		this.creuse = p.toImmutable();
		this.creuseFilon = unFilon;
		this.progres = 0;
		this.duree = this.type == CHAMP ? 10 : MathHelper.clamp((int) Math.ceil(s.getBlockHardness(c.world, p) * 30F / v), 2, 240);
		return true;
	}

	private void creuser(Compagnon c) {
		BlockPos p = this.creuse;
		BlockState s = c.world.getBlockState(p);
		if (s.isAir(c.world, p)) {
			this.creuse = null;
			return;
		}
		c.getNavigator().clearPath();
		c.getLookController().setLookPosition(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 30F, 30F);
		if (++this.progres % 6 == 1)
			c.swingArm(Hand.MAIN_HAND);
		if (this.progres < this.duree) {
			c.world.sendBlockBreakProgress(c.getEntityId(), p, Math.min(9, this.progres * 10 / this.duree));
			return;
		}
		this.creuse = null;
		c.world.sendBlockBreakProgress(c.getEntityId(), p, -1);
		if (!c.saitRecolter(s))
			return; // l'outil a casse entre-temps
		ServerWorld w = (ServerWorld) c.world;
		List<BlockPos>[] arbre = this.type == BOIS ? Abattage.arbre(w, p) : null;
		boolean minerai = mine() && Terrain.minerai(s);
		recolter(c, p, s, c.outilPour(s));
		c.user(c.outilPour(s));
		this.blocs++;
		progres();
		if (this.type == BOIS) {
			this.essence = s;
			this.arbres++;
			this.pieds.clear();
			this.pieds.add(p);
			if (arbre != null) {
				for (BlockPos q : arbre[0])
					if (q.getY() == p.getY() && !q.equals(p) && terre(w, q.down()))
						this.pieds.add(q);
				this.aAbattre.addAll(arbre[0]);
				this.aAbattre.addAll(arbre[1]);
			}
			this.aAbattre.remove(p);
			if (this.aAbattre.isEmpty())
				replanter(c);
			w.playSound(null, p, SoundEvents.BLOCK_WOOD_BREAK, SoundCategory.BLOCKS, 1.2F, 0.5F);
			c.gagnerXp(2);
		} else if (this.type == CHAMP) {
			this.recoltes++;
			resemer(c, p, s);
			c.gagnerXp(1);
		} else if (minerai) {
			this.minerais++;
			c.gagnerXp(2);
			ouvrir(c, p);
			if (this.creuseFilon && (liquideAutour(w, p) || solDuChemin(p)))
				poser(c, p);
		}
	}

	private static void recolter(Compagnon c, BlockPos p, BlockState s, ItemStack outil) {
		for (ItemStack st : Block.getDrops(s, (ServerWorld) c.world, p, c.world.getTileEntity(p), c, outil))
			c.empocher(st);
		c.world.destroyBlock(p, false, c);
	}

	// ====================================================================== galeries
	private List<BlockPos> chemin() {
		if (this.chemin == null)
			this.chemin = PlanGalerie.chemin(this.depart, this.couloir, this.yDepart, this.taille + 1, this.yMin, this.couches);
		return this.chemin;
	}

	/** Les cases a ouvrir pour se tenir a cette etape : les pieds, la tete, et une de plus au bas d'une marche. */
	private List<BlockPos> cases(int i) {
		List<BlockPos> ch = chemin(), l = new ArrayList<>(3);
		BlockPos p = ch.get(i);
		if (i > 0 && ch.get(i - 1).getY() > p.getY() || i + 1 < ch.size() && ch.get(i + 1).getY() > p.getY())
			l.add(p.up(2));
		l.add(p.up());
		l.add(p);
		return l;
	}

	private void galerie(Compagnon c) {
		ServerWorld w = (ServerWorld) c.world;
		List<BlockPos> ch = chemin();
		if (this.index >= ch.size()) {
			c.finirMission();
			return;
		}
		if (!c.saitRecolter(Blocks.STONE.getDefaultState()) && !c.reprendrePioche()) {
			bloquer(c, "je n'ai plus de pioche");
			return;
		}
		BlockPos ici = ch.get(this.index), base = this.index > 0 && !this.saut ? ch.get(this.index - 1) : null;
		// apres un combat ou une chute, elle revient a son dernier point sur
		if (base != null && distance(c, base) > 3.5 * 3.5 && distance(c, ici) > 3.5 * 3.5 && !bouche(w, base) && !bouche(w, base.up()))
			c.allerDunTrait(base);
		// 1. le filon qui vient d'apparaitre, jusqu'au dernier bloc
		while (!this.filon.isEmpty()) {
			BlockPos p = this.filon.pollFirst();
			if (!Terrain.minerai(w.getBlockState(p)) || ici.distanceSq(p) > 8 * 8 || Terrain.construit(w, p, c.coffre(), 1))
				continue;
			if (viser(c, p, true))
				return;
			this.tropDurs++;
		}
		// 2. cette etape est-elle possible ?
		List<BlockPos> cases = cases(this.index);
		if (this.prepare != this.index) {
			if (!saine(c, this.index)) {
				contourner(c, "le passage est bouché par une construction");
				return;
			}
			this.prepare = this.index;
		}
		// 3. l'eau et la lave, bouchees avant d'ouvrir
		for (BlockPos p : cases)
			for (Direction d : Direction.values()) {
				BlockPos q = p.offset(d);
				if (cases.contains(q) || w.getFluidState(q).isEmpty())
					continue;
				if (base != null && (q.equals(base) || q.equals(base.up()))) {
					w.setBlockState(q, Blocks.AIR.getDefaultState());
					continue;
				}
				if (!poser(c, q)) {
					contourner(c, "il me faut de la pierre pour boucher l'eau ou la lave");
					return;
				}
			}
		for (BlockPos p : cases)
			if (!w.getFluidState(p).isEmpty())
				w.setBlockState(p, Blocks.AIR.getDefaultState());
		// 4. ouvrir : d'abord la ou elle se tient (gravier tombe), puis la case suivante, de haut en bas
		if (base != null) {
			for (BlockPos p : new BlockPos[]{base.up(), base})
				if (bouche(w, p) && creusable(w, p) && viser(c, p, false))
					return;
		}
		for (BlockPos p : cases)
			if (bouche(w, p)) {
				if (!creusable(w, p) || !viser(c, p, false))
					contourner(c, "je ne peux pas casser ce qui me bloque");
				return;
			}
		// 5. un sol sous ses pieds
		if (!bouche(w, ici.down()) && !poser(c, ici.down())) {
			contourner(c, "il me faut de la pierre pour passer un trou");
			return;
		}
		// 6. regarder les murs
		if (this.regarde != this.index) {
			this.regarde = this.index;
			for (BlockPos p : cases)
				ouvrir(c, p);
			if (!this.filon.isEmpty())
				return;
		}
		// 7. avancer
		if (distance(c, ici) < 0.35 * 0.35) {
			arriver(c, ici);
			return;
		}
		if (distance(c, ici) > 3.5 * 3.5)
			c.allerDunTrait(ici);
		else if (++this.marche > 25)
			c.setPositionAndUpdate(ici.getX() + 0.5, ici.getY(), ici.getZ() + 0.5);
		else {
			c.getNavigator().clearPath();
			c.getLookController().setLookPosition(ici.getX() + 0.5, ici.getY() + 1.4, ici.getZ() + 0.5, 20F, 20F);
			c.getMoveHelper().setMoveTo(ici.getX() + 0.5, ici.getY(), ici.getZ() + 0.5, 1.0);
		}
	}

	private void arriver(Compagnon c, BlockPos ici) {
		this.index++;
		this.marche = this.echecs = 0;
		this.saut = false;
		progres();
		if (this.index % 8 != 0 || this.index < 3)
			return;
		// une torche derriere elle, tous les 8 blocs, si elle en a
		BlockPos p = chemin().get(this.index - 2);
		if (c.world.isAirBlock(p) && c.world.getLight(p) < 8 && Blocks.TORCH.getDefaultState().isValidPosition(c.world, p)
				&& !c.prendreDuSac(st -> st.getItem() == Items.TORCH).isEmpty())
			c.world.setBlockState(p, Blocks.TORCH.getDefaultState());
	}

	/** Ce qu'on voit depuis cette case ouverte : les minerais qui la touchent. */
	private void ouvrir(Compagnon c, BlockPos p) {
		for (Direction d : Direction.values()) {
			BlockPos q = p.offset(d);
			if (Terrain.minerai(c.world.getBlockState(q)) && this.vus.add(q.toLong()))
				this.filon.addFirst(q);
		}
		if (this.vus.size() > 4096)
			this.vus.clear();
	}

	private boolean solDuChemin(BlockPos p) {
		for (int i = Math.max(0, this.index - 2); i <= Math.min(chemin().size() - 1, this.index + 1); i++)
			if (chemin().get(i).down().equals(p))
				return true;
		return false;
	}

	private static boolean liquideAutour(World w, BlockPos p) {
		for (Direction d : Direction.values())
			if (!w.getFluidState(p.offset(d)).isEmpty())
				return true;
		return false;
	}

	private static double distance(Compagnon c, BlockPos p) {
		return c.getDistanceSq(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
	}

	/** Un bloc qui arrete ses pas (une torche, un rail ou de l'herbe n'arretent pas). */
	private static boolean bouche(World w, BlockPos p) {
		return !w.getBlockState(p).getCollisionShape(w, p).isEmpty();
	}

	private boolean creusable(World w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		return this.poses.contains(p.toLong()) || Terrain.minerai(s) || Terrain.naturel(w, p, s);
	}

	/** Une etape faisable : rien d'incassable, aucune construction autour. Ne charge jamais de terrain. */
	private boolean saine(Compagnon c, int i) {
		World w = c.world;
		BlockPos p = chemin().get(i);
		if (!w.isBlockLoaded(p))
			return true; // elle verra sur place
		for (BlockPos q : cases(i))
			if (q.getY() < 1 || bouche(w, q) && !creusable(w, q))
				return false;
		return !Terrain.construit(w, p, c.coffre(), 3);
	}

	/** Cette etape est impossible : elle reprend a la prochaine qui ne l'est pas. */
	private void contourner(Compagnon c, String pourquoi) {
		int j = this.index + 1, n = 0;
		while (j < chemin().size() && n++ < 400 && !saine(c, j))
			j++;
		this.sautes += j - this.index;
		this.index = j;
		this.saut = true;
		this.prepare = this.regarde = -1;
		this.marche = 0;
		this.filon.clear();
		if (++this.echecs > 12)
			bloquer(c, pourquoi);
	}

	private void echouer(Compagnon c, String pourquoi) {
		lacher(c);
		if (mine()) {
			contourner(c, pourquoi);
			return;
		}
		this.cible = null;
		this.sautes++;
		if (++this.echecs > 6)
			bloquer(c, pourquoi);
	}

	/** Pose un bloc de sa reserve (ou de son sac) ; faux si elle n'en a plus. */
	private boolean poser(Compagnon c, BlockPos p) {
		BlockState s = c.reserve.prendreBloc();
		if (s == null) {
			ItemStack st = c.prendreDuSac(Terrain::blocDePont);
			if (st.isEmpty())
				return false;
			s = ((BlockItem) st.getItem()).getBlock().getDefaultState();
		}
		BlockState ancien = c.world.getBlockState(p);
		if (!ancien.isAir(c.world, p) && ancien.getFluidState().isEmpty())
			c.world.destroyBlock(p, true, c);
		c.world.setBlockState(p, s);
		this.poses.add(p.toLong());
		c.world.playSound(null, p, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 0.6F, 1.0F);
		return true;
	}

	// ====================================================================== bois et champs
	private static boolean terre(World w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		return !Abattage.estBuche(s) && s.isSolid();
	}

	private boolean voulu(World w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		if (this.type == BOIS)
			return Abattage.estBuche(s) && terre(w, p.down());
		return s.getBlock() instanceof CropsBlock && ((CropsBlock) s.getBlock()).isMaxAge(s) || Cultures.recoltable(s);
	}

	private void zone(Compagnon c) {
		ServerWorld w = (ServerWorld) c.world;
		int r = rayon(), cote = 2 * r + 1;
		if (this.cibles == null) {
			// la zone, colonne par colonne, sans a-coup
			if (this.colonne == 0)
				this.total = 0;
			List<BlockPos> l = this.trouves;
			for (int n = 0; n < 32 && this.colonne < cote * cote; n++, this.colonne++) {
				int x = this.depart.getX() - r + this.colonne % cote, z = this.depart.getZ() - r + this.colonne / cote;
				if (!w.isBlockLoaded(new BlockPos(x, 64, z)))
					return; // le terrain se reveille
				for (int y = this.depart.getY() - 10; y <= this.depart.getY() + 14; y++)
					if (voulu(w, new BlockPos(x, y, z)))
						l.add(new BlockPos(x, y, z));
			}
			progres();
			if (this.colonne < cote * cote)
				return;
			this.cibles = l;
			this.total = l.size();
		}
		if (this.cible == null) {
			if (this.cibles.isEmpty()) {
				c.finirMission();
				return;
			}
			int best = 0;
			for (int i = 1; i < this.cibles.size(); i++)
				if (distance(c, this.cibles.get(i)) < distance(c, this.cibles.get(best)))
					best = i;
			this.cible = this.cibles.remove(best);
			this.marche = 0;
			if (!voulu(w, this.cible) || this.type == BOIS && (Abattage.arbre(w, this.cible) == null || Terrain.construit(w, this.cible, c.coffre(), 2))) {
				this.cible = null; // deja tombe avec un autre, ou une maison
				return;
			}
		}
		BlockPos p = this.cible;
		if (distance(c, p) < 2.8 * 2.8) {
			if (!viser(c, p, false))
				echouer(c, "je n'ai pas l'outil qu'il faut");
			this.cible = null;
			this.echecs = 0;
			return;
		}
		// elle marche ; au bout de 10 secondes, un saut de mana ; si rien n'y fait, elle passe
		this.marche++;
		if (this.marche % 20 == 1)
			c.getNavigator().tryMoveToXYZ(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 1.1);
		if (this.marche > 200 || this.marche > 30 && c.getNavigator().noPath())
			if (!c.teleporterContre(p) && this.marche > 220)
				echouer(c, "je n'arrive pas à atteindre ma cible");
	}

	private final List<BlockPos> trouves = new ArrayList<>();

	/** L'arbre se defait, quelques blocs par tick. La hache ne s'use que pour la premiere buche, comme pour le joueur. */
	private void abattre(Compagnon c) {
		for (int n = 0; n < 8 && !this.aAbattre.isEmpty(); n++) {
			BlockPos p = this.aAbattre.pollFirst();
			BlockState s = c.world.getBlockState(p);
			if (c.world.isBlockLoaded(p) && (Abattage.estBuche(s) || Abattage.estFeuilleNaturelle(s)))
				recolter(c, p, s, ItemStack.EMPTY);
		}
		progres();
		if (this.aAbattre.isEmpty())
			replanter(c);
	}

	private void replanter(Compagnon c) {
		String n = this.essence == null || this.essence.getBlock().getRegistryName() == null ? "" : this.essence.getBlock().getRegistryName().getPath();
		String nom = n.replace("_log", "").replace("stripped_", "") + "_sapling";
		for (BlockPos p : this.pieds) {
			if (!c.world.isAirBlock(p))
				continue;
			ItemStack st = c.prendreDuSac(x -> x.getItem() instanceof BlockItem && x.getItem().getRegistryName().getPath().equals(nom));
			if (st.isEmpty())
				st = c.prendreDuSac(x -> x.getItem() instanceof BlockItem && net.minecraft.tags.ItemTags.SAPLINGS.contains(x.getItem()));
			if (st.isEmpty())
				return;
			BlockState pousse = ((BlockItem) st.getItem()).getBlock().getDefaultState();
			if (pousse.isValidPosition(c.world, p))
				c.world.setBlockState(p, pousse);
			else
				c.empocher(st);
		}
	}

	private static void resemer(Compagnon c, BlockPos p, BlockState ancien) {
		if (ancien.getBlock() instanceof CropsBlock) {
			Metier.FERMIER.apres(c, p, ancien);
			return;
		}
		Block premiere = Cultures.premiere(ancien.getBlock());
		if (premiere == null || !premiere.getDefaultState().isValidPosition(c.world, p))
			return;
		if (!c.prendreDuSac(st -> Cultures.blocDeGraine(st.getItem()) == premiere).isEmpty())
			c.world.setBlockState(p, premiere.getDefaultState());
	}

	// ====================================================================== sauvegarde
	CompoundNBT ecrire() {
		CompoundNBT t = new CompoundNBT();
		t.putIntArray("reglages", new int[]{this.type, this.hauteur, this.taille, this.yDepart, this.yMin, this.couches, this.index});
		t.putIntArray("bilan", new int[]{this.ticks, this.blocs, this.minerais, this.arbres, this.recoltes, this.sautes, this.tropDurs});
		t.putString("monde", this.monde);
		t.putLong("depart", this.depart.toLong());
		t.putBoolean("couloir", this.couloir);
		t.putBoolean("pause", this.pause);
		t.putString("motif", this.motif);
		t.putLongArray("poses", new ArrayList<>(this.poses));
		return t;
	}

	static Mission lire(CompoundNBT t) {
		int[] r = t.getIntArray("reglages"), b = t.getIntArray("bilan");
		if (r.length < 7 || b.length < 7)
			return null;
		Mission m = new Mission(MathHelper.clamp(r[0], 0, 2), MathHelper.clamp(r[1], 0, 3), MathHelper.clamp(r[2], 0, 2), t.getString("monde"),
				BlockPos.fromLong(t.getLong("depart")));
		m.yDepart = r[3];
		m.yMin = r[4];
		m.couches = r[5];
		m.index = r[6];
		m.ticks = b[0];
		m.blocs = b[1];
		m.minerais = b[2];
		m.arbres = b[3];
		m.recoltes = b[4];
		m.sautes = b[5];
		m.tropDurs = b[6];
		m.couloir = t.getBoolean("couloir");
		m.pause = t.getBoolean("pause");
		m.motif = t.getString("motif");
		for (long p : t.getLongArray("poses"))
			m.poses.add(p);
		// elle repart de l'etape d'avant, comme apres une interruption
		m.saut = false;
		return m;
	}
}
