package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.tags.ItemTags;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.function.Predicate;
import java.util.Set;
import java.util.List;
import java.util.HashSet;

/** Pose les reverberes, les allume le soir, fait sa ronde la nuit, les eteint a l'aube et dort le jour. */
class TravailVeilleur extends Travail {
	private static final int ALLUMER = 11500, ETEINDRE = 22800;
	private static final Predicate<ItemStack> BUCHE = s -> s.getItem().isIn(ItemTags.LOGS), CHARBON = s -> s.getItem().isIn(ItemTags.COALS);
	private final Set<BlockPos> ecartes = new HashSet<>();
	private BlockPos lampe, place, ronde;
	private int pause, recherche;

	TravailVeilleur(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
	}

	static boolean dort(long heure) {
		return heure >= 1000 && heure < 9000;
	}

	@Override
	boolean auTravail(long heure, boolean nuit) {
		return !nuit;
	}

	/** Ses buches et son charbon servent aux prochains reverberes : il les garde sur lui. */
	@Override
	int garder(ItemStack s) {
		return BUCHE.test(s) || CHARBON.test(s) ? s.getCount() : 0;
	}

	/** Il ne s'arrete pas le soir. */
	@Override
	boolean occupe() {
		return true;
	}

	@Override
	void pas() {
		outil(Items.AIR); // sa propre lanterne se voit quand il a les mains vides
		if (e.ticksExisted % 2400 < 5)
			ecartes.clear();
		long heure = w.getDayTime() % 24000;
		boolean nuit = heure >= ALLUMER && heure < ETEINDRE;
		Reverberes rues = c.registre.rues;
		if (lampe == null && place == null && e.ticksExisted % 20 < 5) {
			rues.verifier(w);
			lampe = rues.aRegler(w, e.getPosition(), nuit, p -> !ecartes.contains(p) && c.registre.libre(h, p, Metiers.tic(w)));
			if (lampe != null)
				c.registre.reserver(h, lampe, Metiers.tic(w));
		}
		if (lampe != null) {
			regler(nuit);
			return;
		}
		if (place == null && e.ticksExisted >= repos && e.ticksExisted >= recherche && rues.liste().size() < Reverberes.max(niveau())) {
			place = rues.place(w, c, p -> !ecartes.contains(p) && c.registre.libre(h, p, Metiers.tic(w)));
			recherche = e.ticksExisted + 300;
			if (place != null)
				c.registre.reserver(h, place, Metiers.tic(w));
		}
		if (place != null) {
			poser(nuit);
			return;
		}
		ronde(nuit);
	}

	private void regler(boolean nuit) {
		BlockState s = w.getBlockState(lampe);
		if (!(s.getBlock() instanceof Reverbere) || s.get(Reverbere.ALLUME) == nuit) {
			lampe = null;
			return;
		}
		fait(nuit ? "Allume les réverbères" : "Éteint les réverbères");
		BlockPos pied = lampe.down(Reverberes.HAUT);
		if (!aller(pied, 2.2))
			return;
		regarder(lampe);
		Reverbere.regler(w, lampe, s, nuit);
		lampe = null;
		agir(15);
	}

	private void poser(boolean nuit) {
		ItemStack buche = trouver(BUCHE), charbon = trouver(CHARBON);
		if (buche.isEmpty() || charbon.isEmpty()) {
			fait("Prépare un réverbère");
			if (chercher(buche.isEmpty() ? BUCHE : CHARBON, 4) < 0) {
				place = null;
				souci("Pour un réverbère, il me faut une bûche et du charbon.");
			}
			return;
		}
		fait("Pose un réverbère");
		if (!aller(place, 2.6))
			return;
		regarder(place);
		// le terrain a pu changer pendant qu'il marchait
		BlockPos p = place;
		place = null;
		if (!p.equals(c.registre.rues.place(w, c, q -> q.equals(p))))
			return;
		buche.shrink(1);
		charbon.shrink(1);
		h.sac.removeIf(ItemStack::isEmpty);
		c.registre.rues.poser(w, p, ch, nuit);
		w.playSound(null, p, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 0.8F, 1);
		Territoires.garder(w.getServer());
		recherche = e.ticksExisted + 60;
		agir(30);
	}

	private void ronde(boolean nuit) {
		fait(nuit ? "Fait sa ronde du soir" : "Surveille depuis sa tour");
		if (ronde == null) {
			List<BlockPos> l = c.registre.rues.liste();
			for (Chantier x : c.chantiers)
				l.add(x.devant());
			BlockPos p = nuit ? l.get(r.nextInt(l.size())) : ch.devant();
			if (w.isBlockLoaded(p))
				ronde = new BlockPos(p.getX(), Terrain.sol(w, p.getX(), p.getZ()) + 1, p.getZ());
			return;
		}
		if (e.ticksExisted < pause)
			return;
		if (aller(ronde, 3, 0.4)) {
			ronde = null;
			pause = e.ticksExisted + 80 + r.nextInt(120);
			if (nuit && r.nextInt(6) == 0)
				e.dire(r.nextBoolean() ? "Dormez tranquilles." : "Tout est calme.", 60);
		}
	}

	@Override
	void abandonner(BlockPos p) {
		if (lampe != null)
			ecartes.add(lampe);
		if (place != null)
			ecartes.add(place);
		lampe = place = ronde = null;
	}

	@Override
	void quitter() {
		lampe = place = ronde = null;
	}
}
