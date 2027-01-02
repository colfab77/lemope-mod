package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.List;

/** Court de l'entrepot aux boites du relais : apporte ce qu'elles demandent, remporte le reste. */
class TravailCoursier extends Travail {
	private static final double COURSE = 0.8;
	/** La boite ou il va, ce qu'il doit y porter (vide : seulement vider la boite), et ou il en est. */
	private BoiteRelais.TE boite;
	private ItemStack colis = ItemStack.EMPTY;
	private boolean charge, retour;
	private int tour, prochain;

	TravailCoursier(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
		retour = !h.sac.isEmpty(); // une course interrompue : il rapporte tout
	}

	/** Il porte des choses, il n'en produit pas. */
	@Override
	boolean compte() {
		return false;
	}

	/** Le rangement commun va dans les coffres de son poste ; lui va droit a l'entrepot. */
	@Override
	int garder(ItemStack s) {
		return retour || boite != null ? s.getCount() : 0;
	}

	@Override
	boolean plein() {
		return false;
	}

	@Override
	boolean occupe() {
		return boite != null || retour;
	}

	private Chantier entrepot() {
		Chantier x = Habitants.trouver(c, Batiment.ENTREPOT);
		return x != null && Terrain.charge(w, x) ? x : null;
	}

	@Override
	void pas() {
		outil(Items.AIR);
		Chantier stock = entrepot();
		if (stock == null) {
			souci("Je livre depuis l'entrepôt : il m'en faut un.");
			return;
		}
		if (retour) {
			rapporter(stock);
			return;
		}
		if (boite != null && (boite.isRemoved() || w.getTileEntity(boite.getPos()) != boite)) {
			boite = null;
			retour = !h.sac.isEmpty();
			return;
		}
		if (boite == null) {
			if (e.ticksExisted < prochain || !choisir(stock)) {
				if (!relever())
					attendreIci();
				return;
			}
		}
		if (!charge) {
			prendreColis(stock);
			return;
		}
		livrer();
	}

	/** La prochaine course : une demande qu'on peut satisfaire, sinon une boite a vider. */
	private boolean choisir(Chantier stock) {
		List<BoiteRelais.TE> l = Relais.boites(w, c);
		tour++;
		for (int i = 0; i < l.size(); i++) {
			BoiteRelais.TE b = l.get((i + tour) % l.size());
			if (!c.registre.libre(h, b.getPos(), Metiers.tic(w)))
				continue;
			ItemStack trouve = ItemStack.EMPTY;
			for (int k = 0; k < BoiteRelais.DEMANDES && trouve.isEmpty(); k++) {
				ItemStack s = b.manque(tour + k);
				if (!s.isEmpty() && Metiers.contient(w, stock, x -> BoiteRelais.TE.pareil(x, s)))
					trouve = s;
			}
			if (trouve.isEmpty() && !b.aEnvoyer())
				continue;
			c.registre.reserver(h, b.getPos(), Metiers.tic(w));
			boite = b;
			colis = trouve;
			charge = trouve.isEmpty();
			return true;
		}
		prochain = e.ticksExisted + 60;
		return false;
	}

	private void prendreColis(Chantier stock) {
		fait("Prépare une livraison");
		BlockPos p = Metiers.coffre(w, stock, e.getPosition());
		if (p == null || !aller(p, 2.8, COURSE))
			return;
		regarder(p);
		// d'un seul voyage, tout ce que la boite demande
		for (int k = 0; k < BoiteRelais.DEMANDES && h.sac.size() < 5 * niveau(); k++) {
			ItemStack s = k == 0 ? colis : boite.manque(tour + k);
			if (!s.isEmpty() && trouver(x -> BoiteRelais.TE.pareil(x, s)).isEmpty())
				ajouter(Metiers.prendre(w, stock, x -> BoiteRelais.TE.pareil(x, s), s.getCount()));
		}
		charge = true;
		w.playSound(null, p, SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.BLOCKS, 0.4F, 1.3F);
		agir(12);
	}

	private void livrer() {
		BlockPos p = boite.getPos();
		fait(h.sac.isEmpty() ? "Va relever une boîte" : "Livre un colis");
		c.registre.reserver(h, p, Metiers.tic(w));
		if (e.ticksExisted % 10 < 5)
			w.spawnParticle(ParticleTypes.POOF, e.getPosX(), e.getPosY() + 0.1, e.getPosZ(), 1, 0.1, 0, 0.1, 0.01);
		if (!aller(p, 2.4, COURSE))
			return;
		regarder(p);
		for (int i = 0; i < h.sac.size(); i++) {
			ItemStack s = h.sac.get(i), reste = boite.mettre(s.copy());
			c.registre.relais.livres += s.getCount() - reste.getCount();
			h.sac.set(i, reste);
		}
		h.sac.removeIf(ItemStack::isEmpty);
		for (int i = 0; i < 6 * niveau(); i++) {
			ItemStack s = boite.prendre();
			if (s.isEmpty())
				break;
			c.registre.relais.livres += s.getCount();
			ajouter(s);
		}
		w.playSound(null, p, SoundEvents.BLOCK_BARREL_CLOSE, SoundCategory.BLOCKS, 0.6F, 1.5F);
		if (r.nextInt(4) == 0)
			e.dire(r.nextBoolean() ? "Courrier !" : "Toujours à l'heure !", 50);
		boite = null;
		colis = ItemStack.EMPTY;
		retour = !h.sac.isEmpty();
		agir(15);
	}

	private void rapporter(Chantier stock) {
		if (h.sac.isEmpty()) {
			retour = false;
			return;
		}
		fait("Rapporte le courrier");
		BlockPos p = Metiers.coffre(w, stock, e.getPosition());
		if (p == null || !aller(p, 2.8, COURSE))
			return;
		regarder(p);
		for (int i = 0; i < h.sac.size(); i++)
			h.sac.set(i, Metiers.ranger(w, stock, h.sac.get(i)));
		h.sac.removeIf(ItemStack::isEmpty);
		w.playSound(null, p, SoundEvents.BLOCK_BARREL_CLOSE, SoundCategory.BLOCKS, 0.5F, 1.1F);
		if (h.sac.isEmpty())
			retour = false;
		else
			souci("L'entrepôt est plein !");
		agir(12);
	}

	/** Ce qu'on a depose dans les coffres du relais part aussi a l'entrepot. Vrai s'il s'en occupe. */
	private boolean relever() {
		if (!Metiers.contient(w, ch, s -> true))
			return false;
		fait("Ramasse les dépôts du relais");
		BlockPos p = Metiers.coffre(w, ch, e.getPosition());
		if (p == null || !aller(p, 2.8, COURSE))
			return p != null;
		regarder(p);
		for (ItemStack s : Metiers.prendre(w, ch, x -> true, 128 * niveau()))
			ajouter(s);
		retour = !h.sac.isEmpty();
		w.playSound(null, p, SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.BLOCKS, 0.4F, 1.3F);
		agir(12);
		return true;
	}

	/** Entre deux courses, il attend devant son guichet. */
	private void attendreIci() {
		fait("Attend le courrier");
		if (aller(Caravane.place(ch, niveau() >= 2 ? 6 : 5, 1, 2), 1.8, 0.45))
			attendre(20);
	}

	@Override
	void abandonner(BlockPos p) {
		if (boite != null && p.equals(boite.getPos()))
			prochain = e.ticksExisted + 400;
		boite = null;
		retour = !h.sac.isEmpty();
		attendre(60);
	}

	@Override
	void quitter() {
		boite = null;
		colis = ItemStack.EMPTY;
		charge = false;
		retour = !h.sac.isEmpty();
	}
}
