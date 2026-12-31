package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.entity.ai.attributes.Attributes;

import net.mcreator.lemopemod.guilde.Territoires;

/** Ramasse la viande avec son sanglier, la fume, et se bat pendant les raids (voir Fumoir). */
class TravailFumeur extends Travail {
	private static final int VIE = 40, TOURNEE = 1200;
	private int[] commande;
	private int coups, bloque, tournee;
	private Chantier chez;
	private final Combat combat = new Combat(this);

	TravailFumeur(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
		if (e.getAttribute(Attributes.MAX_HEALTH) != null)
			e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(VIE);
	}

	/** La viande qu'il ramasse a deja ete comptee par celui qui l'a produite. */
	@Override
	boolean compte() {
		return false;
	}

	/** Le sanglier porte presque tout. */
	@Override
	int charge() {
		return 256 * niveau();
	}

	@Override
	boolean auTravail(long heure, boolean nuit) {
		return c.registre.guerre() || super.auTravail(heure, nuit);
	}

	@Override
	void tic() {
		if (!c.registre.guerre()) {
			super.tic();
			return;
		}
		commande = null;
		chez = null;
		SanglierTrait b = c.registre.fumoir.bete();
		if (b != null)
			b.lacher(e);
		if (c.registre.raids.combat() && c.registre.fumoir.peutSonner(w)) {
			fait("Sonne le cor");
			outil(Items.BONE);
			e.swingArm(net.minecraft.util.Hand.MAIN_HAND);
			e.dire("AROUUUU !", 60);
			c.registre.fumoir.sonner(w, c, ch, e);
			return;
		}
		outil(niveau() >= 2 ? Items.IRON_AXE : Items.STONE_AXE);
		combat.tic(Combat.Art.LAME, 4 + 3 * niveau());
	}

	@Override
	void pas() {
		Fumoir f = c.registre.fumoir;
		SanglierTrait b = f.bete();
		if (chez != null) {
			ramasser(f, b);
			return;
		}
		if (b != null)
			b.lacher(e);
		if (f.enCours(c, h) != null) {
			fumer(f);
			return;
		}
		if (commande != null) {
			approcher(f);
			return;
		}
		if (e.ticksExisted >= tournee) {
			tournee = e.ticksExisted + TOURNEE;
			chez = poste(f);
			if (chez != null) {
				c.registre.reserver(h, chez.coin, Metiers.tic(w));
				return;
			}
		}
		StringBuilder manque = new StringBuilder();
		commande = f.commande(w, c, ch, manque);
		if (commande != null)
			return;
		if (rangerDeja())
			return;
		if (manque.length() > 0 && e.ticksExisted > bloque) {
			bloque = e.ticksExisted + 2400;
			souci(manque.toString());
			return;
		}
		fait("Attise les braises");
		outil(Items.AIR);
		if (aller(Caravane.place(ch, r.nextBoolean() ? 4 : 6, 1, 6), 1.6, 0.35)) {
			if (r.nextInt(50) == 0)
				e.dire(r.nextBoolean() ? "Ça sent bon, hein ?" : "Une bonne hache, un bon jambon.", 70);
			attendre(80 + r.nextInt(80));
		}
	}

	/** Le poste ou il y a le plus de viande crue a emporter, ou null. */
	private Chantier poste(Fumoir f) {
		Chantier mieux = null;
		int max = 3;
		for (Chantier x : c.chantiers) {
			if (x == ch || !x.sert() || x.bat == Batiment.ENTREPOT || x.bat == Batiment.TAVERNE || Metier.de(x.bat) == null || !Terrain.charge(w, x) || !c.registre.libre(h, x.coin, Metiers.tic(w)))
				continue;
			int n = 0;
			for (net.minecraftforge.items.IItemHandler k : Metiers.stocks(w, x))
				for (int i = 0; i < k.getSlots(); i++)
					n += f.aFumer(k.getStackInSlot(i)) ? k.getStackInSlot(i).getCount() : 0;
			if (n > max) {
				max = n;
				mieux = x;
			}
		}
		return mieux;
	}

	private void ramasser(Fumoir f, SanglierTrait b) {
		fait("Ramasse la viande avec son sanglier");
		outil(Items.LEAD);
		if (b != null)
			b.suivre(e);
		BlockPos p = Metiers.coffre(w, chez, e.getPosition());
		if (p == null || !chez.sert()) {
			chez = null;
			return;
		}
		if (!aller(p, 2.8))
			return;
		regarder(p);
		w.playSound(null, p, SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.BLOCKS, 0.4F, 1.1F);
		ajouter(Metiers.prendre(w, chez, f::aFumer, 128 * niveau()));
		chez = null;
		rangerDeja();
		agir(30);
	}

	private void approcher(Fumoir f) {
		fait("Va chercher la viande et le bois");
		outil(Items.PORKCHOP);
		Chantier entrepot = Habitants.trouver(c, Batiment.ENTREPOT);
		BlockPos p = Metiers.coffre(w, entrepot != null && Terrain.charge(w, entrepot) ? entrepot : ch, e.getPosition());
		if (p != null) {
			if (!aller(p, 2.8))
				return;
			regarder(p);
			w.playSound(null, p, SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.BLOCKS, 0.4F, 1.1F);
		}
		f.prendre(w, c, ch, h, commande);
		commande = null;
		coups = 0;
		agir(20);
	}

	private void fumer(Fumoir f) {
		int[] x = f.enCours(c, h);
		Fumoir.Viande v = Fumoir.Viande.values()[x[0]];
		fait("Fume : " + v.titre.toLowerCase(java.util.Locale.ROOT));
		BlockPos p = Caravane.place(ch, 3 + 4 * (h.id % 2), 1, 11);
		if (!aller(p, 2.8))
			return;
		regarder(p);
		outil(v.fume());
		w.playSound(null, p, SoundEvents.BLOCK_SMOKER_SMOKE, SoundCategory.BLOCKS, 0.8F, 1);
		w.spawnParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 2, 0.2, 0.1, 0.2, 0.01);
		agir(40);
		if (++coups < 4 + x[1] / 2)
			return;
		coups = 0;
		f.finir(w, c, ch, h);
	}

	@Override
	void abandonner(BlockPos p) {
		quitter();
		attendre(100);
	}

	@Override
	void quitter() {
		commande = null;
		chez = null;
		SanglierTrait b = c.registre.fumoir.bete();
		if (b != null)
			b.lacher(e);
	}
}
