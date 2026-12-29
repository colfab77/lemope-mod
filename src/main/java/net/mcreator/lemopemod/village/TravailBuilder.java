package net.mcreator.lemopemod.village;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.Map;

/**
 * Va chercher les materiaux dans l'entrepot et chez les autres, les porte au chantier, puis construit : tant qu'il est sur place, le
 * batiment monte plus vite.
 */
class TravailBuilder extends Travail {
	private int aChercher;

	TravailBuilder(HabitantEntity e, Habitant h, Territoires.Cite c, Chantier ch) {
		super(e, h, c, ch);
	}

	@Override
	int charge() {
		return Integer.MAX_VALUE;
	}

	@Override
	boolean plein() {
		return false;
	}

	/** Le premier chantier ouvert, dans l'ordre ou les travaux avancent. */
	private Chantier chantier() {
		for (Chantier x : c.chantiers)
			if (!x.fini && x.modele() != null && Terrain.charge(w, x))
				return x;
		return null;
	}

	private boolean utile(ItemStack s, int[] manque, Map<Item, Integer> exacts) {
		if (s.isEmpty() || s.hasTag())
			return false;
		if (exacts.containsKey(s.getItem()))
			return true;
		int[] v = Chantiers.valeur(s.getItem());
		return v != null && manque[v[0]] > 0;
	}

	@Override
	void pas() {
		Chantier x = chantier();
		if (x == null) {
			outil(Items.AIR);
			repos = e.ticksExisted + 200;
			return;
		}
		int[] manque = Chantiers.besoins(c);
		Map<Item, Integer> exacts = Chantiers.besoinsSpeciaux(c);
		if (!trouver(s -> Chantiers.valeur(s.getItem()) != null || exacts.containsKey(s.getItem())).isEmpty()) {
			livrer(x, exacts);
			return;
		}
		boolean ilManque = !exacts.isEmpty();
		for (int m : manque)
			ilManque |= m > 0;
		if (ilManque && e.ticksExisted >= aChercher) {
			fait("Va chercher des matériaux");
			outil(Items.AIR);
			if (chercher(s -> utile(s, manque, exacts), 96) >= 0)
				return;
			aChercher = e.ticksExisted + 400;
		}
		construire(x);
	}

	private String quoi() {
		String[] noms = {"du bois", "de la pierre", "du verre", "de la laine"};
		int[] m = Chantiers.besoins(c);
		StringBuilder s = new StringBuilder();
		for (int f = 0; f < m.length && f < noms.length; f++)
			if (m[f] > 0)
				s.append(s.length() == 0 ? "" : ", ").append(noms[f]);
		return s.length() == 0 ? "des objets" : s.toString();
	}

	private void livrer(Chantier x, Map<Item, Integer> exacts) {
		fait("Porte des matériaux");
		ItemStack premier = trouver(s -> true);
		outil(premier.getItem());
		if (!aller(sol(x.devant()), 3))
			return;
		h.sac.removeIf(s -> {
			if (exacts.containsKey(s.getItem())) {
				c.reserve.merge(String.valueOf(s.getItem().getRegistryName()), s.getCount(), Integer::sum);
				return true;
			}
			int[] v = Chantiers.valeur(s.getItem());
			if (v == null)
				return false;
			c.stock[v[0]] += v[1] * s.getCount();
			return true;
		});
		for (Chantier o : c.chantiers)
			o.averti = false;
		agir(20);
	}

	private BlockPos sol(BlockPos p) {
		return new BlockPos(p.getX(), Terrain.sol(w, p.getX(), p.getZ()) + 1, p.getZ());
	}

	private void construire(Chantier x) {
		Modele m = x.modele();
		int i = x.etape - x.colonnes();
		BlockPos cible;
		Item enMain = Items.IRON_SHOVEL;
		if (i < 0)
			cible = x.coin.add(x.etape % x.largeur(), 1, x.etape / x.largeur());
		else if (i >= m.blocs.size())
			return;
		else {
			Modele.Bloc b = m.blocs.get(i);
			cible = x.monde(m, b.p);
			Item bloc = x.etat(b.etat).getBlock().asItem();
			enMain = bloc == Items.AIR ? Items.IRON_AXE : bloc;
		}
		// au bord du terrain, du cote du bloc a poser : jamais au milieu des murs qui montent
		int x0 = x.coin.getX() - 1, x1 = x.coin.getX() + x.largeur(), z0 = x.coin.getZ() - 1, z1 = x.coin.getZ() + x.profondeur();
		int px = MathHelper.clamp(cible.getX(), x0, x1), pz = MathHelper.clamp(cible.getZ(), z0, z1);
		int[] bords = {px - x0, x1 - px, pz - z0, z1 - pz};
		int pres = 0;
		for (int k = 1; k < 4; k++)
			if (bords[k] < bords[pres])
				pres = k;
		if (pres == 0)
			px = x0;
		else if (pres == 1)
			px = x1;
		else
			pz = pres == 2 ? z0 : z1;
		BlockPos place = sol(new BlockPos(px, 0, pz));
		boolean manque = x.averti;
		fait(manque ? "Attend des matériaux" : "Construit : " + x.titre());
		outil(manque ? Items.AIR : enMain);
		if (!aller(place, 5))
			return;
		regarder(cible);
		if (manque) {
			Metiers.souci(w, c, h, "Il manque " + quoi() + " pour : " + x.titre() + ". Mets-en dans l'entrepôt.", x.devant());
			repos = e.ticksExisted + 300;
			return;
		}
		x.aide = Metiers.tic(w) + 45;
		x.aides = niveau();
		agir(30);
	}
}
