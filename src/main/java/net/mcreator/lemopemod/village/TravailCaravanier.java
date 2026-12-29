package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;

import net.mcreator.lemopemod.guilde.Territoires;

/** Le matin, charge les surplus sur sa bete et part ; le lendemain, livre les pieces et les marchandises. A deux, l'autre tient le comptoir. */
class TravailCaravanier extends Travail {
	/** Apres cette heure, il ne part plus. */
	private static final int DEPART = 6500;
	/** Pour moins que ca, il attend demain. */
	private static final int MINIMUM = 32;
	private BlockPos frontiere;
	private int limite, rondeur;
	private boolean pret;

	TravailCaravanier(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
	}

	/** Son sac est la cargaison : il ne le range pas le soir. */
	@Override
	int garder(ItemStack s) {
		return s.getCount();
	}

	@Override
	boolean plein() {
		return false;
	}

	/** A deux, c'est toujours le plus ancien qui voyage. */
	private boolean voyage() {
		for (Habitant o : c.habitants)
			if (o.poste == ch.id && o.id < h.id)
				return false;
		return true;
	}

	@Override
	void pas() {
		Caravane v = c.registre.caravane;
		outil(Items.AIR);
		if (v.porte(h) && !v.enVoyage()) {
			livrer(v);
			return;
		}
		if (!voyage() || v.enVoyage() || v.chargee()) {
			tenir("Tient le comptoir");
			return;
		}
		if (frontiere != null) {
			partir(v);
			return;
		}
		if (w.getDayTime() % 24000 > DEPART) {
			tenir("Tient le comptoir");
			return;
		}
		charger(v);
	}

	private void livrer(Caravane v) {
		fait("Rapporte ses marchandises");
		if (v.bete() != null)
			v.bete().suivre(e);
		if (!aller(ch.devant(), 2.5, 0.42))
			return;
		if (v.bete() != null)
			v.bete().suivre(null);
		w.playSound(null, e.getPosition(), SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.BLOCKS, 0.7F, 1.1F);
		v.livrer(w, c, h.nom);
		e.dire("Belle route, bonnes affaires !", 90);
		agir(60);
	}

	private void charger(Caravane v) {
		Chantier entrepot = Habitants.trouver(c, Batiment.ENTREPOT);
		if (entrepot == null) {
			souci("Je vends les surplus de l'entrepôt : il m'en faut un.");
			return;
		}
		if (!v.ouverte()) {
			tenir("Attend tes ordres");
			if (e.ticksExisted % 1200 < 5)
				Metiers.souci(w, c, h, "Le Comptoir caravanier ne sait pas quoi vendre : clique sur le Fennec.", ch.devant());
			return;
		}
		if (!Terrain.charge(w, entrepot)) {
			tenir("Tient le comptoir");
			return;
		}
		boolean place = h.sac.size() < Caravane.charge(niveau());
		if (!pret && place && !v.surplus(w, entrepot, false).isEmpty()) {
			fait("Prépare la caravane");
			BlockPos p = Metiers.coffre(w, entrepot, e.getPosition());
			if (p == null || !aller(p, 2.8))
				return;
			regarder(p);
			ajouter(v.surplus(w, entrepot, true));
			w.playSound(null, p, SoundEvents.BLOCK_BARREL_OPEN, SoundCategory.BLOCKS, 0.5F, 1.1F);
			agir(25);
			return;
		}
		int n = 0;
		for (ItemStack s : h.sac)
			n += s.getCount();
		if (n < MINIMUM) {
			tenir("Attend des surplus à vendre");
			return;
		}
		pret = true;
		fait("Charge sa bête");
		BeteCaravane b = v.bete();
		if (b != null) {
			if (!aller(b.getPosition(), 3))
				return;
			regarder(b.getPosition().up());
			b.suivre(e);
		}
		w.playSound(null, e.getPosition(), SoundEvents.ENTITY_LLAMA_CHEST, SoundCategory.NEUTRAL, 1, 1);
		for (int i = 0; i < 16 && frontiere == null; i++)
			frontiere = Habitants.frontiere(w, c);
		if (frontiere == null)
			frontiere = ch.devant();
		limite = e.ticksExisted + 2400;
		e.dire("En route !", 60);
		agir(60);
	}

	private void partir(Caravane v) {
		fait("Part avec la caravane");
		BeteCaravane b = v.bete();
		if (b != null)
			b.suivre(e);
		if (!aller(frontiere, 4, 0.42) && e.ticksExisted < limite)
			return;
		quitter();
		v.partir(w, c, h, niveau());
		e.playSound(SoundEvents.ENTITY_LLAMA_STEP, 1, 1);
		if (b != null)
			b.remove();
		e.remove();
	}

	/** Derriere son etal, et parfois devant sa porte. */
	private void tenir(String quoi) {
		fait(quoi);
		BlockPos p = Caravane.place(ch, 4, 1, 6);
		if (e.ticksExisted > rondeur && aller(p, 1.6, 0.4)) {
			regarder(Caravane.place(ch, 4, 2, 2));
			if (r.nextInt(120) == 0)
				e.dire(r.nextBoolean() ? "Les Dunes paient bien, en ce moment." : "Approchez, approchez !", 60);
		}
	}

	@Override
	void abandonner(BlockPos p) {
		rondeur = e.ticksExisted + 400;
		if (frontiere != null)
			limite = 0; // un obstacle : il part d'ici
	}

	@Override
	void quitter() {
		frontiere = null;
		pret = false;
		if (c.registre.caravane.bete() != null)
			c.registre.caravane.bete().suivre(null);
	}
}
