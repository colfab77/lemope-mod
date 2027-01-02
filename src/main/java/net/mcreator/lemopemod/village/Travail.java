package net.mcreator.lemopemod.village;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.function.Predicate;
import java.util.Random;
import java.util.List;
import java.util.ArrayList;

/**
 * Le travail d'un habitant a son poste. Toutes les 5 images du serveur, {@link #pas()} fait un petit bout de l'ouvrage. Ce qu'il porte est
 * dans {@link Habitant#sac} (sauvegarde), et finit toujours dans les coffres du poste ou de l'entrepot.
 */
abstract class Travail {
	/** Apres cette heure, on range et on rentre. */
	static final int SOIR = 10500, FERMETURE = 12400;
	final HabitantEntity e;
	final Habitant h;
	final Territoires.Cite c;
	final Chantier ch;
	final ServerWorld w;
	final Random r = new Random();
	/** Rien a faire jusque-la : il vit sa vie. */
	int repos;
	private int attente;
	private boolean agit, depot;
	/** Ou il va, d'ou il est parti au dernier controle, et l'etape en cours sur la route. */
	private BlockPos cible, avant, vers;
	private int arret, marche;

	Travail(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		this.e = e;
		this.h = h;
		this.c = c;
		this.ch = ch;
		this.w = (ServerWorld) e.world;
	}

	/** Un bout de l'ouvrage. Appele seulement quand il a les mains libres. */
	abstract void pas();

	/** Combien d'objets il porte avant d'aller les ranger. */
	int charge() {
		return 32 * niveau();
	}

	/** Ce qu'il garde sur lui en rangeant le reste (des graines...). */
	int garder(ItemStack s) {
		return 0;
	}

	/** Rien de mieux a faire : il va ranger ce qu'il a deja. Faux s'il n'a rien. */
	final boolean rangerDeja() {
		return depot = aRanger();
	}

	/** Juste avant de ranger : transformer ce qu'il porte. */
	void preparer() {
	}

	/** Ce qu'il range compte-t-il dans la production du jour (refaite en partie quand le joueur est loin) ? */
	boolean compte() {
		return true;
	}

	/** Doit-il finir quelque chose avant de quitter son poste le soir ? */
	boolean occupe() {
		return false;
	}

	/** Il laisse son travail (faim, nuit, danger, mort). */
	void quitter() {
	}

	final int niveau() {
		return ch.niveauUtile();
	}

	final boolean agit() {
		return agit && attente > 0;
	}

	/** A-t-il du travail maintenant ? */
	boolean auTravail(long heure, boolean nuit) {
		if (e.ticksExisted < repos)
			return false;
		int plus = tard();
		return !nuit && (heure < SOIR + plus || heure > 22000 || heure < FERMETURE + plus && (occupe() || aRanger()));
	}

	/** Travail de nuit : la journee est plus longue. */
	private int tard() {
		return c.registre.eco.actif(Economie.Decret.NUIT) ? HabitantEntity.VEILLEE : 0;
	}

	final boolean soir() {
		long t = w.getDayTime() % 24000;
		return t >= SOIR + tard() && t <= 22000;
	}

	void tic() {
		if (attente > 0) {
			attente -= e.rythme();
			if (agit && e.ticksExisted % 10 < 5)
				e.swingArm(Hand.MAIN_HAND);
			if (attente > 0)
				return;
			attente = 0;
		}
		agit = false;
		if (depot || plein() || soir() && aRanger()) {
			depot = !deposer();
			return;
		}
		if (soir() && !occupe())
			return;
		pas();
	}

	// ---------------------------------------------------------------- petits gestes

	final void attendre(int tics) {
		attente = Math.max(attente, tics);
	}

	/** Il s'affaire pendant ce temps (le geste se voit). */
	final void agir(int tics) {
		attendre(tics * 100 / (100 + Metier.vitesse(niveau()) + c.registre.bibliotheque.gain(Bibliotheque.Recherche.OUTILS) + (c.registre.carnet.presse(ch.bat) ? Carnet.ELAN : 0)));
		agit = true;
		e.getNavigator().clearPath();
	}

	final void regarder(BlockPos p) {
		e.getLookController().setLookPosition(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 60, 60);
	}

	final void outil(Item i) {
		if (e.getHeldItemMainhand().getItem() != i)
			e.setHeldItem(Hand.MAIN_HAND, new ItemStack(i));
	}

	final void fait(String quoi) {
		h.fait = quoi;
	}

	/** Dit ce qui bloque (bulle et registre), puis va vivre sa vie un moment. */
	final void souci(String texte) {
		souci(texte, ch.devant());
	}

	final void souci(String texte, BlockPos ou) {
		Metiers.souci(w, c, h, texte, ou);
		e.dire(texte, 90);
		repos = e.ticksExisted + 500;
	}

	static double loin(HabitantEntity e, BlockPos p) {
		return Math.sqrt(e.getDistanceSq(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5));
	}

	/** Marche jusqu'a etre a cette distance. Bloque trop longtemps, il se retrouve sur place : jamais plante devant un mur. */
	boolean aller(BlockPos p, double portee) {
		return aller(p, portee, 0.5);
	}

	final boolean aller(BlockPos p, double portee, double vitesse) {
		if (loin(e, p) <= portee) {
			e.getNavigator().clearPath();
			cible = null;
			return true;
		}
		if (!p.equals(cible)) {
			cible = p;
			avant = e.getPosition();
			arret = marche = 0;
			e.getNavigator().clearPath();
		}
		BlockPos q = e.etape(p);
		if (e.getNavigator().noPath() || marche % 8 == 0 || !q.equals(vers))
			e.getNavigator().tryMoveToXYZ(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, vitesse);
		vers = q;
		if (++marche % 8 == 0) {
			arret = e.getPosition().distanceSq(avant) < 1.5 ? arret + 1 : 0;
			avant = e.getPosition();
			if (arret >= 4 || marche > 280) {
				arret = marche = 0;
				if (!e.sauterPres(p, (int) Math.ceil(portee))) {
					cible = null;
					abandonner(p);
				}
			}
		}
		return false;
	}

	/** Impossible d'approcher de la : le metier peut l'ecarter. */
	void abandonner(BlockPos p) {
		attendre(100);
	}

	// ---------------------------------------------------------------- ce qu'il porte

	final int porte() {
		int n = 0;
		for (ItemStack s : h.sac)
			n += Math.max(0, s.getCount() * 64 / Math.max(1, s.getMaxStackSize()) - garder(s));
		return n;
	}

	final boolean aRanger() {
		for (ItemStack s : h.sac)
			if (s.getCount() > garder(s))
				return true;
		return false;
	}

	boolean plein() {
		int plus = c.registre.bibliotheque.gain(Bibliotheque.Recherche.BESACE);
		return porte() >= charge() * (100L + plus) / 100 || h.sac.size() >= 14 * (100 + plus) / 100;
	}

	final void ajouter(List<ItemStack> l) {
		for (ItemStack s : l)
			ajouter(s);
	}

	final void ajouter(ItemStack s) {
		s = s.copy();
		for (ItemStack la : h.sac)
			if (!s.isEmpty() && ItemStack.areItemsEqual(la, s) && ItemStack.areItemStackTagsEqual(la, s)) {
				int n = Math.min(s.getCount(), la.getMaxStackSize() - la.getCount());
				if (n > 0) {
					la.grow(n);
					s.shrink(n);
				}
			}
		if (!s.isEmpty())
			h.sac.add(s);
	}

	final ItemStack trouver(Predicate<ItemStack> f) {
		for (ItemStack s : h.sac)
			if (!s.isEmpty() && f.test(s))
				return s;
		return ItemStack.EMPTY;
	}

	/** Porte sa charge dans les coffres. Vrai quand c'est fini. */
	private boolean deposer() {
		h.sac.removeIf(ItemStack::isEmpty);
		ItemStack premier = ItemStack.EMPTY;
		for (ItemStack s : h.sac)
			if (s.getCount() > garder(s))
				premier = s;
		if (premier.isEmpty())
			return true;
		Chantier ou = Metiers.place(w, ch, premier) ? ch : null;
		Chantier entrepot = Habitants.trouver(c, Batiment.ENTREPOT);
		if (ou == null && entrepot != null && Terrain.charge(w, entrepot) && Metiers.place(w, entrepot, premier))
			ou = entrepot;
		BlockPos p = ou == null ? null : Metiers.coffre(w, ou, e.getPosition());
		if (p == null) {
			souci(entrepot == null ? "Mes coffres sont pleins : il faut un entrepôt." : "Les coffres sont pleins !");
			return false;
		}
		fait("Range sa récolte");
		if (!aller(p, 2.8))
			return false;
		regarder(p);
		preparer();
		List<ItemStack> reste = new ArrayList<>();
		for (ItemStack s : h.sac) {
			int garde = Math.min(s.getCount(), garder(s));
			ItemStack part = s.copy();
			part.setCount(s.getCount() - garde);
			if (!part.isEmpty()) {
				int n = part.getCount();
				ItemStack surplus = Metiers.ranger(w, ou, part);
				ItemStack mis = s.copy();
				mis.setCount(n - surplus.getCount());
				if (compte())
					Metiers.produit(c, mis);
				garde += surplus.getCount();
			}
			if (garde > 0) {
				ItemStack g = s.copy();
				g.setCount(garde);
				reste.add(g);
			}
		}
		h.sac.clear();
		h.sac.addAll(reste);
		w.playSound(null, p, net.minecraft.util.SoundEvents.BLOCK_BARREL_CLOSE, net.minecraft.util.SoundCategory.BLOCKS, 0.5F, 1.1F);
		agir(15);
		return !aRanger();
	}

	/** Va chercher des objets dans la cite. 1 : il les a pris, 0 : il est en route, -1 : il n'y en a nulle part. */
	final int chercher(Predicate<ItemStack> f, int n) {
		Chantier ou = Metiers.contient(w, ch, f) ? ch : null;
		if (ou == null)
			for (Chantier x : Metiers.reserves(c))
				if (Terrain.charge(w, x) && Metiers.contient(w, x, f)) {
					ou = x;
					break;
				}
		BlockPos p = ou == null ? null : Metiers.coffre(w, ou, e.getPosition());
		if (p == null)
			return -1;
		if (!aller(p, 2.8))
			return 0;
		regarder(p);
		ajouter(Metiers.prendre(w, ou, f, n));
		agir(15);
		return 1;
	}
}
