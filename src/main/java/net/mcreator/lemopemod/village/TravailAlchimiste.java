package net.mcreator.lemopemod.village;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Direction;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.DirectionalPlaceContext;
import net.minecraft.block.BlockState;

import net.minecraftforge.registries.ForgeRegistries;

import net.mcreator.lemopemod.guilde.Territoires;

/** Cueille les bassins, prepare ce que le joueur demande, et epand l'engrais sur les champs (voir Laboratoire). */
class TravailAlchimiste extends Travail {
	private int[] commande;
	private int coups, bloque, champs;
	private BlockPos plante;

	TravailAlchimiste(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
	}

	@Override
	boolean compte() {
		return false;
	}

	private static boolean engrais(ItemStack s) {
		return Laboratoire.Produit.ENGRAIS.est(s);
	}

	/** Elle garde son engrais tant qu'il y a des plantes a nourrir. */
	@Override
	int garder(ItemStack s) {
		return plante != null && engrais(s) ? s.getCount() : 0;
	}

	@Override
	void pas() {
		Laboratoire l = c.registre.laboratoire;
		if (l.cueillir(w)) {
			fait("Cueille les nénuphars");
			outil(Items.SHEARS);
			BlockPos p = Caravane.place(ch, 3, 1, 1);
			if (!aller(p, 3.2))
				return;
			regarder(p);
			w.playSound(null, p, SoundEvents.ENTITY_SHEEP_SHEAR, SoundCategory.NEUTRAL, 0.6F, 1.2F);
			w.spawnParticle(ParticleTypes.SPLASH, p.getX() + 0.5, p.getY() + 0.1, p.getZ() + 0.5, 12, 0.4, 0.1, 0.4, 0.1);
			agir(30);
			if (++coups >= 4) {
				coups = 0;
				l.cueillir(w, c, ch);
			}
			return;
		}
		if (l.enCours(c, h) != null) {
			preparerCommande(l);
			return;
		}
		if (commande != null) {
			if (approcher("Rassemble ses ingrédients")) {
				l.prendre(w, c, ch, h, commande);
				commande = null;
				coups = 0;
			}
			return;
		}
		if (plante != null) {
			nourrir(l);
			return;
		}
		// un tour des champs de temps en temps, entre deux commandes
		if (l.epandre() && e.ticksExisted >= champs && (!trouver(TravailAlchimiste::engrais).isEmpty() || l.aEngrais(w, c, ch))) {
			plante = choisir();
			if (plante != null)
				return;
			champs = e.ticksExisted + 600;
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
		fait("Soigne ses lotus");
		outil(Items.AIR);
		if (aller(Caravane.place(ch, r.nextBoolean() ? 5 : 7, 1, 1), 1.6, 0.35)) {
			if (r.nextInt(50) == 0)
				e.dire(r.nextBoolean() ? "Doucement, tout infuse." : "L'eau du lotus guérit bien des choses.", 70);
			attendre(80 + r.nextInt(80));
		}
	}

	private boolean approcher(String quoi) {
		fait(quoi);
		outil(Items.GLASS_BOTTLE);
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

	private void preparerCommande(Laboratoire l) {
		int[] x = l.enCours(c, h);
		Laboratoire.Produit q = Laboratoire.Produit.values()[x[0]];
		fait("Prépare : " + q.titre);
		boolean plantes = !q.potion();
		BlockPos p = niveau() >= 2 ? Caravane.place(ch, plantes ? 10 : 3, 2, plantes ? 9 : 10) : Caravane.place(ch, plantes ? 9 : 4, 2, plantes ? 9 : 10);
		if (!aller(p, 2.6))
			return;
		regarder(p);
		outil(plantes ? Items.BONE_MEAL : Items.POTION);
		w.playSound(null, p, plantes ? SoundEvents.BLOCK_COMPOSTER_FILL : SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.BLOCKS, 0.5F, 1);
		w.spawnParticle(plantes ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.WITCH, p.getX() + 0.5, p.getY() + 0.8, p.getZ() + 0.5, 4, 0.2, 0.2, 0.2, 0.01);
		agir(40);
		if (++coups < (q == Laboratoire.Produit.GRAINE ? 20 : 8) * x[1])
			return;
		coups = 0;
		l.finir(w, c, ch, h);
	}

	// ---------------------------------------------------------------- les champs

	private boolean aNourrir(BlockPos p) {
		BlockState s = w.getBlockState(p);
		return TravailFermier.plante(s) && !TravailFermier.mure(s);
	}

	/** Une plante pas encore mure, au hasard dans les champs de la cite. */
	private BlockPos choisir() {
		BlockPos mieux = null;
		int vues = 0;
		for (Zone z : c.registre.zones) {
			if (z.sorte != Zone.Sorte.CHAMP || !w.isAreaLoaded(new BlockPos(z.x0, 64, z.z0), new BlockPos(z.x1, 64, z.z1)))
				continue;
			for (int x = z.x0; x <= z.x1; x++)
				for (int k = z.z0; k <= z.z1; k++) {
					int y = Terrain.sol(w, x, k);
					BlockPos p = new BlockPos(x, y + 1, k);
					if (Math.abs(y - z.y) <= 4 && aNourrir(p) && r.nextInt(++vues) == 0)
						mieux = p;
				}
		}
		return mieux;
	}

	private void nourrir(Laboratoire l) {
		ItemStack s = trouver(TravailAlchimiste::engrais);
		if (s.isEmpty()) {
			if (!approcher("Va chercher l'engrais"))
				return;
			int n = l.engrais(w, c, ch, 8 * niveau());
			Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", "compost_verdoyant"));
			if (n == 0 || i == null)
				plante = null;
			else
				ajouter(new ItemStack(i, n));
			return;
		}
		fait("Épand l'engrais");
		outil(s.getItem());
		if (!aNourrir(plante)) {
			plante = choisir();
			return;
		}
		if (!aller(plante, 2.4))
			return;
		regarder(plante);
		ItemStack un = s.copy();
		un.setCount(1);
		// l'objet pousse la plante comme dans la main d'un joueur ; il est consomme de toute facon
		un.getItem().onItemUse(new DirectionalPlaceContext(w, plante, Direction.DOWN, un, Direction.UP));
		s.shrink(1);
		h.sac.removeIf(ItemStack::isEmpty);
		l.epandu();
		w.playSound(null, plante, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 0.7F, 1.2F);
		agir(20);
		plante = trouver(TravailAlchimiste::engrais).isEmpty() ? null : choisir();
		if (plante == null)
			champs = e.ticksExisted + 600;
	}

	@Override
	void abandonner(BlockPos p) {
		quitter();
		attendre(100);
	}

	@Override
	void quitter() {
		commande = null;
		plante = null;
	}
}
