package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;

import net.mcreator.lemopemod.guilde.Territoires;

/** Copie ce que le joueur met dans les tonneaux, et poursuit la recherche choisie (voir Bibliotheque). */
class TravailEncrier extends Travail {
	private ItemStack choisi = ItemStack.EMPTY;
	private boolean paie;
	private int bloque;

	TravailEncrier(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
	}

	@Override
	boolean compte() {
		return false;
	}

	/** Le pupitre des recherches, ou la table des copies. */
	private BlockPos bureau(boolean copie) {
		return Caravane.place(ch, copie ? 7 : 5, 1, 6);
	}

	@Override
	void pas() {
		Bibliotheque b = c.registre.bibliotheque;
		if (b.encrer(w)) {
			fait("Prépare l'encre");
			outil(Items.INK_SAC);
			BlockPos p = bureau(true);
			if (!aller(p, 2.2))
				return;
			regarder(p);
			b.encrer(w, c, ch);
			w.spawnParticle(ParticleTypes.SQUID_INK, p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, 12, 0.2, 0.1, 0.2, 0.02);
			w.playSound(null, p, SoundEvents.ENTITY_SQUID_SQUIRT, SoundCategory.NEUTRAL, 0.5F, 1.2F);
			agir(60);
			return;
		}
		if (b.copie(c, h)) {
			fait("Copie : " + b.original().getDisplayName().getString());
			if (!ecrire(true))
				return;
			if (b.copier(w, c, ch)) {
				w.playSound(null, bureau(true), SoundEvents.ENTITY_VILLAGER_WORK_LIBRARIAN, SoundCategory.NEUTRAL, 1, 1);
				e.dire("La copie est dans mes coffres.", 80);
			}
			return;
		}
		if (!choisi.isEmpty()) {
			if (preparer("Rassemble de quoi copier")) {
				b.commencer(w, c, ch, h, choisi);
				choisi = ItemStack.EMPTY;
			}
			return;
		}
		StringBuilder manque = new StringBuilder();
		if (!b.copieEnCours() && !(choisi = b.aCopier(w, c, ch, manque)).isEmpty())
			return;
		Bibliotheque.Recherche x = b.etude(niveau());
		if (x != null && !b.payee(x)) {
			if (paie || b.peutPayer(w, c, ch, x)) {
				paie = true;
				if (preparer("Rassemble de quoi étudier")) {
					b.payer(w, c, ch, x);
					paie = false;
				}
				return;
			}
			if (manque.length() == 0)
				manque.append("Pour étudier « ").append(x.titre).append(" », il me faut ").append(b.prix(x)).append(".");
		} else if (x != null) {
			fait("Étudie : " + x.titre);
			if (ecrire(false) && b.etudier(w, c, x)) {
				w.playSound(null, bureau(false), SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.NEUTRAL, 1, 1);
				w.spawnParticle(ParticleTypes.ENCHANT, e.getPosX(), e.getPosY() + 2, e.getPosZ(), 60, 0.6, 0.6, 0.6, 0.5);
				e.dire("J'ai trouvé !", 100);
			}
			return;
		}
		if (manque.length() > 0 && e.ticksExisted > bloque) {
			bloque = e.ticksExisted + 2400;
			souci(manque.toString());
			return;
		}
		fait("Range les livres");
		outil(Items.BOOK);
		if (aller(Caravane.place(ch, r.nextInt(3) + 5, 1, 4), 1.6, 0.35)) {
			if (r.nextInt(50) == 0)
				e.dire(r.nextBoolean() ? "Chut..." : "Un livre rendu, un livre sauvé.", 60);
			attendre(60 + r.nextInt(80));
		}
	}

	/** Va prendre les ingredients dans le coffre le plus proche. Vrai quand il y est. */
	private boolean preparer(String quoi) {
		fait(quoi);
		outil(Items.AIR);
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

	/** Ecrit un moment a son bureau. */
	private boolean ecrire(boolean copie) {
		BlockPos p = bureau(copie);
		outil(copie ? Items.FEATHER : Items.WRITABLE_BOOK);
		if (!aller(p, 2.2))
			return false;
		regarder(p);
		if (r.nextInt(3) == 0)
			w.playSound(null, p, SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.NEUTRAL, 0.6F, 0.9F + r.nextFloat() * 0.3F);
		w.spawnParticle(copie ? ParticleTypes.SQUID_INK : ParticleTypes.ENCHANT, p.getX() + 0.5, p.getY() + (copie ? 1.1 : 1.8), p.getZ() + 0.5, copie ? 1 : 4, 0.2, 0.1, 0.2, copie ? 0 : 0.3);
		agir(40);
		return true;
	}

	@Override
	void abandonner(BlockPos p) {
		quitter();
		attendre(100);
	}

	@Override
	void quitter() {
		choisi = ItemStack.EMPTY;
		paie = false;
	}
}
