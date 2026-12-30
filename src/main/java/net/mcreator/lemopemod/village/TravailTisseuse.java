package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;

import net.mcreator.lemopemod.guilde.Territoires;

/** File sa soie, tisse ce que le joueur demande, et va tendre les filets sur les murs (voir Filature). */
class TravailTisseuse extends Travail {
	private int[] commande;
	private int coups, bloque;
	private BlockPos mur;

	TravailTisseuse(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
	}

	@Override
	boolean compte() {
		return false;
	}

	@Override
	void pas() {
		Filature l = c.registre.filature;
		if (l.recolter(w)) {
			fait("File sa soie");
			outil(Items.STRING);
			BlockPos p = Caravane.place(ch, 4, 1, 10);
			if (!aller(p, 2.4))
				return;
			regarder(p);
			w.playSound(null, p, SoundEvents.BLOCK_WOOL_PLACE, SoundCategory.NEUTRAL, 0.6F, 1.4F);
			w.spawnParticle(ParticleTypes.CLOUD, e.getPosX(), e.getPosY() + 0.8, e.getPosZ(), 4, 0.3, 0.3, 0.3, 0.01);
			agir(30);
			if (++coups >= 4) {
				coups = 0;
				l.recolter(w, c, ch);
			}
			return;
		}
		if (l.enCours(c, h) != null) {
			tisser(l);
			return;
		}
		if (commande != null) {
			if (rassembler()) {
				l.prendre(w, c, ch, h, commande);
				commande = null;
				coups = 0;
			}
			return;
		}
		if (l.aTendre() > 0) {
			tendre(l);
			return;
		}
		StringBuilder manque = new StringBuilder();
		commande = l.commande(w, c, ch, manque);
		if (commande != null)
			return;
		if (rangerDeja())
			return;
		if (manque.length() > 0 && e.ticksExisted > bloque) {
			bloque = e.ticksExisted + 2400;
			souci(manque.toString());
			return;
		}
		fait("Démêle ses fils");
		outil(Items.AIR);
		if (aller(Caravane.place(ch, r.nextBoolean() ? 5 : 7, 1, 7), 1.6, 0.35)) {
			if (r.nextInt(50) == 0)
				e.dire(r.nextBoolean() ? "Huit pattes, et jamais un nœud." : "La soie, c'est de la patience.", 70);
			attendre(80 + r.nextInt(80));
		}
	}

	private boolean rassembler() {
		fait("Rassemble son fil");
		outil(Items.STRING);
		Chantier entrepot = Habitants.trouver(c, Batiment.ENTREPOT);
		BlockPos p = Metiers.coffre(w, entrepot != null && Terrain.charge(w, entrepot) ? entrepot : ch, e.getPosition());
		if (p != null) {
			if (!aller(p, 2.8))
				return false;
			regarder(p);
			w.playSound(null, p, SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.BLOCKS, 0.4F, 1.1F);
		}
		agir(20);
		return true;
	}

	private void tisser(Filature l) {
		int[] x = l.enCours(c, h);
		Filature.Produit q = Filature.Produit.values()[x[0]];
		fait("Tisse : " + q.titre);
		BlockPos p = Caravane.place(ch, q.ordinal() % 2 == 0 ? 4 : 8, 1, 11);
		if (!aller(p, 2.6))
			return;
		regarder(p);
		outil(Items.STRING);
		w.playSound(null, p, SoundEvents.UI_LOOM_TAKE_RESULT, SoundCategory.BLOCKS, 0.5F, 1);
		agir(40);
		if (++coups < 8 * x[1])
			return;
		coups = 0;
		l.finir(w, c, ch, h);
	}

	private void tendre(Filature l) {
		fait("Tend ses filets sur les murs");
		outil(Items.COBWEB);
		if (mur == null)
			mur = Filature.ouTendre(w, c);
		if (!aller(mur, 3.2))
			return;
		regarder(mur.up(3));
		w.playSound(null, mur, SoundEvents.BLOCK_WOOL_PLACE, SoundCategory.NEUTRAL, 0.8F, 0.8F);
		w.spawnParticle(ParticleTypes.CLOUD, mur.getX() + 0.5, mur.getY() + 3, mur.getZ() + 0.5, 8, 1.2, 0.3, 1.2, 0.01);
		agir(30);
		if (++coups < 5)
			return;
		coups = 0;
		mur = null;
		l.tendre(w);
		e.dire("Qu'ils viennent, les gobelins.", 60);
	}

	/** Une porte hors d'atteinte : elle en essaiera une autre. */
	@Override
	void abandonner(BlockPos p) {
		quitter();
		attendre(100);
	}

	@Override
	void quitter() {
		commande = null;
		mur = null;
	}
}
