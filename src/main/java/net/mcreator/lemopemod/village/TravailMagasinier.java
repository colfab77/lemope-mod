package net.mcreator.lemopemod.village;

import net.minecraftforge.items.IItemHandler;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.List;
import java.util.ArrayList;

/** Fait la tournee des postes et rapporte tout a l'entrepot, chaque chose avec ses pareilles. */
class TravailMagasinier extends Travail {
	private Chantier chez;
	private boolean charge;
	/** Quand il a fini sa derniere tournee, et quand il remettra de l'ordre dans les coffres. */
	private int derniere, prochainOrdre;

	TravailMagasinier(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
		charge = !h.sac.isEmpty();
	}

	@Override
	int charge() {
		return Integer.MAX_VALUE; // il ne passe pas par la recolte : il compterait deux fois
	}

	@Override
	boolean plein() {
		return false;
	}

	/** Les outils et les objets uniques restent ou on les a mis, et la viande a fumer attend le Porcin et son sanglier. */
	private boolean aPrendre(ItemStack s) {
		return !s.isEmpty() && s.getMaxStackSize() > 1 && !s.isEnchanted() && !(c.registre.fumoir.bete() != null && c.registre.fumoir.aFumer(s));
	}

	private int aRamasser(Chantier x) {
		int n = 0;
		for (IItemHandler k : Metiers.stocks(w, x))
			for (int i = 0; i < k.getSlots(); i++)
				if (aPrendre(k.getStackInSlot(i)))
					n += k.getStackInSlot(i).getCount();
		return n;
	}

	@Override
	void tic() {
		if (charge && !h.sac.isEmpty() && !attend())
			livrer();
		else
			super.tic();
	}

	private int pause;

	private boolean attend() {
		return e.ticksExisted < pause;
	}

	private void livrer() {
		fait("Rapporte à l'entrepôt");
		outil(Items.CHEST);
		BlockPos p = Metiers.coffre(w, ch, e.getPosition());
		if (p == null) {
			souci("L'entrepôt n'a plus de coffre !");
			pause = e.ticksExisted + 500;
			return;
		}
		if (!aller(p, 2.8))
			return;
		regarder(p);
		List<ItemStack> reste = new ArrayList<>();
		for (ItemStack s : h.sac) {
			ItemStack x = Metiers.ranger(w, ch, s.copy());
			if (!x.isEmpty())
				reste.add(x);
		}
		h.sac.clear();
		h.sac.addAll(reste);
		w.playSound(null, p, SoundEvents.BLOCK_CHEST_CLOSE, SoundCategory.BLOCKS, 0.4F, 1.1F);
		charge = !reste.isEmpty();
		pause = e.ticksExisted + 40;
		if (charge) {
			souci("L'entrepôt est plein !");
			pause = e.ticksExisted + 500;
		}
	}

	@Override
	void pas() {
		if (chez == null) {
			outil(Items.AIR);
			int mieux = e.ticksExisted - derniere > 1200 ? 0 : 7; // quelques objets seulement : ils attendent une minute au plus
			for (Chantier x : c.chantiers)
				if (x != ch && x.sert() && Metier.de(x.bat) != null && x.bat != Batiment.BUILDER && x.bat != Batiment.TAVERNE && x.bat != Batiment.BIBLIOTHEQUE && Terrain.charge(w, x) && c.registre.libre(h, x.coin, Metiers.tic(w))) {
					int n = aRamasser(x) * (c.registre.carnet.presse(x.bat) ? 4 : 1); // d'abord ce que la cite attend
					if (n > mieux) {
						mieux = n;
						chez = x;
					}
				}
			if (chez == null) {
				if (e.ticksExisted < prochainOrdre) {
					repos = e.ticksExisted + 300;
					return;
				}
				fait("Range l'entrepôt");
				BlockPos q = Metiers.coffre(w, ch, e.getPosition());
				if (q != null && !aller(q, 2.8))
					return;
				if (q == null || !Entrepot.enOrdre(w, ch)) {
					prochainOrdre = e.ticksExisted + 1200;
					return;
				}
				regarder(q);
				w.playSound(null, q, SoundEvents.BLOCK_BARREL_OPEN, SoundCategory.BLOCKS, 0.4F, 1.1F);
				agir(25);
				return;
			}
			c.registre.reserver(h, chez.coin, Metiers.tic(w));
		}
		fait("Fait sa tournée");
		BlockPos p = Metiers.coffre(w, chez, e.getPosition());
		if (p == null || !chez.sert()) {
			chez = null;
			return;
		}
		if (!aller(p, 2.8))
			return;
		regarder(p);
		ajouter(Metiers.prendre(w, chez, this::aPrendre, 256 * niveau() * (100 + c.registre.bibliotheque.gain(Bibliotheque.Recherche.BESACE)) / 100));
		w.playSound(null, p, SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.BLOCKS, 0.4F, 1.1F);
		agir(30);
		charge = true;
		derniere = e.ticksExisted;
		pause = e.ticksExisted + 30;
		chez = null;
	}

	@Override
	void abandonner(BlockPos p) {
		chez = null;
	}

	@Override
	boolean occupe() {
		return charge;
	}
}
