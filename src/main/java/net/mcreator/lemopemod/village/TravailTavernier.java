package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.Inventory;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.List;
import java.util.ArrayList;

/** Tient la taverne : va chercher a manger a l'entrepot, cuit ce qui est cru, et sert le soir. */
class TravailTavernier extends Travail {
	static final int COUCHER = 14600;
	private static final String[] MOTS = {"Et voilà !", "Le plat du jour !", "Une place près du feu ?", "Attention, c'est chaud !", "Qui n'a rien à boire ?"};
	private boolean rapporte;
	private BlockPos table;
	private int manque;

	TravailTavernier(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
		rapporte = !h.sac.isEmpty();
	}

	/** Une longue journee, puis une longue nuit. */
	static boolean dort(long heure) {
		return heure >= COUCHER && heure < 23300;
	}

	@Override
	boolean auTravail(long heure, boolean nuit) {
		return e.ticksExisted >= repos && !nuit;
	}

	/** Rien ne passe par la recolte : ces plats ne sont pas produits ici. */
	@Override
	int garder(ItemStack s) {
		return s.getCount();
	}

	/** Il sert encore quand les autres ont fini. */
	@Override
	boolean occupe() {
		return true;
	}

	private ItemStack cuit(ItemStack s) {
		ItemStack x = w.getRecipeManager().getRecipe(IRecipeType.SMOKING, new Inventory(s.copy()), w).map(k -> k.getRecipeOutput().copy()).orElse(ItemStack.EMPTY);
		return Habitants.mangeable(x) ? x : ItemStack.EMPTY;
	}

	/** Ce qui va a la cuisine. */
	private boolean bon(ItemStack s) {
		return !s.isEmpty() && !s.isEnchanted() && s.getMaxStackSize() > 1 && (Habitants.mangeable(s) || !cuit(s).isEmpty());
	}

	private void livrer() {
		BlockPos p = Metiers.coffre(w, ch, e.getPosition());
		if (p == null) {
			souci("Il n'y a plus de coffre à la taverne.");
			return;
		}
		fait("Prépare à manger");
		if (!aller(p, 2.8))
			return;
		regarder(p);
		List<ItemStack> reste = new ArrayList<>();
		for (ItemStack s : h.sac) {
			ItemStack x = cuit(s);
			if (!x.isEmpty()) {
				x.setCount(s.getCount());
				s = x;
			}
			s = Metiers.ranger(w, ch, s.copy());
			if (!s.isEmpty())
				reste.add(s);
		}
		h.sac.clear();
		h.sac.addAll(reste);
		w.playSound(null, p, SoundEvents.BLOCK_SMOKER_SMOKE, SoundCategory.BLOCKS, 0.8F, 1);
		w.spawnParticle(ParticleTypes.SMOKE, p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, 12, 0.2, 0.2, 0.2, 0.01);
		rapporte = !reste.isEmpty();
		attendre(40);
		if (rapporte) {
			souci("Les coffres de la taverne sont pleins.");
			attendre(600);
		}
	}

	private int plats() {
		int n = 0;
		for (net.minecraftforge.items.IItemHandler k : Metiers.stocks(w, ch))
			for (int i = 0; i < k.getSlots(); i++)
				if (Habitants.mangeable(k.getStackInSlot(i)))
					n += k.getStackInSlot(i).getCount();
		return n;
	}

	@Override
	void pas() {
		if (rapporte) {
			livrer();
			return;
		}
		long heure = w.getDayTime() % 24000;
		int plats = plats(), voulu = 8 + 8 * niveau();
		if (plats < voulu && (heure < 9000 || plats == 0) && Metiers.tic(w) >= manque) {
			Chantier en = Habitants.trouver(c, Batiment.ENTREPOT);
			BlockPos p = en == null || !Terrain.charge(w, en) || !Metiers.contient(w, en, this::bon) || Metiers.repas(w, c) < c.habitants.size() * 2 ? null : Metiers.coffre(w, en, e.getPosition());
			if (p == null) {
				manque = Metiers.tic(w) + 1200;
				if (plats == 0)
					souci(en == null ? "La taverne a besoin d'un entrepôt." : "Il n'y a pas assez à manger pour la taverne : remplis l'entrepôt.");
				return;
			}
			fait("Fait le marché");
			outil(Items.BOWL);
			if (!aller(p, 2.8))
				return;
			regarder(p);
			for (int i = 0; i < 2 + niveau(); i++) { // plusieurs sortes, pour varier
				List<ItemStack> l = new ArrayList<>(h.sac);
				for (ItemStack s : Metiers.prendre(w, en, s -> bon(s) && l.stream().noneMatch(x -> x.getItem() == s.getItem()), 8))
					h.sac.add(s);
			}
			rapporte = !h.sac.isEmpty();
			w.playSound(null, p, SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.BLOCKS, 0.4F, 1.1F);
			agir(25);
			return;
		}
		// le service : il passe entre les tables
		if (heure > 9000)
			h.soiree = Economie.jour(w); // il y passe toutes ses soirees
		fait(heure > 9000 ? "Sert les clients" : "Prépare la salle");
		outil(heure > 9000 ? Items.HONEY_BOTTLE : Items.BOWL);
		if (table == null)
			table = Aventures.place(w, ch, false, r);
		if (!aller(table, 1.6))
			return;
		table = null;
		if (r.nextInt(3) == 0)
			e.dire(MOTS[r.nextInt(MOTS.length)], 50);
		agir(20);
		attendre(100 + r.nextInt(120));
	}

	@Override
	void abandonner(BlockPos p) {
		table = null;
		super.abandonner(p);
	}
}
