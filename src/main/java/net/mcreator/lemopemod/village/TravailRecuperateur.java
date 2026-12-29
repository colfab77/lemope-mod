package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.ItemParticleData;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.List;
import java.util.ArrayList;

/** Casse ce que le joueur met dans ses tonneaux, puis fabrique ce qu'il demande (voir Atelier). */
class TravailRecuperateur extends Travail {
	private Atelier.Epave epave;
	private int[] commande;
	private int coups, bloque;
	private boolean pris;

	TravailRecuperateur(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
		c.registre.atelier.reprendre(c, h);
	}

	/** Ce qu'il rend venait du joueur ou de l'entrepot : la cite ne le refait pas toute seule quand le joueur est loin. */
	@Override
	boolean compte() {
		return false;
	}

	@Override
	boolean occupe() {
		return epave != null || c.registre.atelier.enCours(h) != null;
	}

	private BlockPos machine(boolean meule) {
		return Caravane.place(ch, meule && niveau() < 2 ? 7 : 8, 1, meule ? 5 : 6);
	}

	private void main(ItemStack s) {
		if (!ItemStack.areItemStacksEqual(e.getHeldItemMainhand(), s))
			e.setHeldItem(Hand.MAIN_HAND, s.copy());
	}

	@Override
	void pas() {
		Atelier a = c.registre.atelier;
		if (a.enCours(h) != null) {
			fabriquer(a);
			return;
		}
		if (epave != null) {
			casser(a);
			return;
		}
		if (a.fouiller(w)) {
			fouiller(a);
			return;
		}
		List<ItemStack> inconnus = new ArrayList<>();
		Atelier.Epave x = Atelier.epave(w, ch, inconnus);
		if (x != null && c.registre.reserver(h, x.ou.tonneau.getPos(), Metiers.tic(w))) {
			epave = x;
			pris = false;
			coups = 0;
			return;
		}
		if (commande != null) {
			chercherIngredients(a);
			return;
		}
		StringBuilder manque = new StringBuilder();
		commande = a.commande(w, c, ch, manque);
		if (commande != null)
			return;
		if (rangerDeja())
			return;
		if (e.ticksExisted > bloque && (manque.length() > 0 || !inconnus.isEmpty())) {
			bloque = e.ticksExisted + 2400;
			souci(manque.length() > 0 ? manque.toString() : "Je ne sais pas démonter : " + inconnus.get(0).getDisplayName().getString() + ".");
			return;
		}
		fait("Trie sa ferraille");
		main(ItemStack.EMPTY);
		if (aller(Caravane.place(ch, 8, 1, 2), 2.2, 0.4)) {
			if (r.nextInt(60) == 0)
				e.dire(r.nextBoolean() ? "Rien ne se perd !" : "Tu jettes ça ? Donne.", 60);
			attendre(60 + r.nextInt(80));
		}
	}

	/** Le tas de la cour : chaque jour, il y trouve de la ferraille et du guano. */
	private void fouiller(Atelier a) {
		fait("Fouille les décharges");
		main(ItemStack.EMPTY);
		BlockPos p = Caravane.place(ch, 9, 1, 2);
		if (!aller(p, 2.6))
			return;
		regarder(p);
		w.playSound(null, p, SoundEvents.BLOCK_CHAIN_BREAK, SoundCategory.NEUTRAL, 0.8F, 0.8F);
		w.spawnParticle(ParticleTypes.POOF, p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 6, 0.3, 0.2, 0.3, 0.02);
		agir(20);
		if (++coups < 5)
			return;
		coups = 0;
		ajouter(a.trouvailles(w, niveau()));
	}

	private void casser(Atelier a) {
		BlockPos t = epave.ou.tonneau.getPos();
		fait("Casse : " + epave.objet.getDisplayName().getString());
		if (!pris) {
			if (!aller(t, 2.8))
				return;
			regarder(t);
			pris = true;
			main(epave.objet);
			w.playSound(null, t, SoundEvents.BLOCK_BARREL_OPEN, SoundCategory.BLOCKS, 0.5F, 1.1F);
			agir(15);
			return;
		}
		BlockPos p = machine(true);
		if (!aller(p, 2.2))
			return;
		regarder(p);
		main(epave.objet);
		w.playSound(null, p, coups % 2 == 0 ? SoundEvents.BLOCK_GRINDSTONE_USE : SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.BLOCKS, 0.35F, 1.3F);
		w.spawnParticle(new ItemParticleData(ParticleTypes.ITEM, epave.objet), p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 10, 0.2, 0.1, 0.2, 0.08);
		agir(25);
		if (++coups < 4)
			return;
		List<ItemStack> l = a.casser(w, epave, niveau());
		if (!l.isEmpty()) {
			w.playSound(null, p, SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.BLOCKS, 0.8F, 0.9F);
			ajouter(l);
		}
		oublier();
	}

	private void chercherIngredients(Atelier a) {
		fait("Va chercher de quoi fabriquer");
		main(ItemStack.EMPTY);
		Chantier entrepot = Habitants.trouver(c, Batiment.ENTREPOT);
		BlockPos p = Metiers.coffre(w, entrepot != null && Terrain.charge(w, entrepot) ? entrepot : ch, e.getPosition());
		if (p != null && !aller(p, 2.8))
			return;
		if (p != null) {
			regarder(p);
			w.playSound(null, p, SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.BLOCKS, 0.4F, 1.1F);
		}
		a.prendre(w, c, ch, h, commande);
		commande = null;
		coups = 0;
		agir(20);
	}

	private void fabriquer(Atelier a) {
		int[] x = a.enCours(h);
		Atelier.Produit q = Atelier.Produit.values()[x[0]];
		fait("Fabrique : " + q.titre);
		BlockPos p = machine(false);
		if (!aller(p, 2.2))
			return;
		regarder(p);
		outil(q == Atelier.Produit.MOUSQUET ? Items.IRON_INGOT : Items.GUNPOWDER);
		w.playSound(null, p, q == Atelier.Produit.MOUSQUET ? SoundEvents.BLOCK_SMITHING_TABLE_USE : SoundEvents.BLOCK_GRAVEL_HIT, SoundCategory.BLOCKS, 0.6F, 1.1F);
		w.spawnParticle(ParticleTypes.SMOKE, p.getX() + 0.5, p.getY() + 1.1, p.getZ() + 0.5, 4, 0.2, 0.05, 0.2, 0.01);
		agir(30);
		if (++coups < 3 + x[1] * (q == Atelier.Produit.MOUSQUET ? 4 : 1))
			return;
		coups = 0;
		ajouter(a.finir(h));
		rangerDeja(); // un mousquet ne se transporte pas longtemps dans une poche
	}

	private void oublier() {
		epave = null;
		pris = false;
		coups = 0;
		main(ItemStack.EMPTY);
	}

	@Override
	void abandonner(BlockPos p) {
		oublier();
		commande = null;
		attendre(100);
	}

	@Override
	void quitter() {
		oublier();
		commande = null;
	}
}
