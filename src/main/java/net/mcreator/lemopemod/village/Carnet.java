package net.mcreator.lemopemod.village;

import net.minecraftforge.items.IItemHandler;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.Map;
import java.util.List;
import java.util.EnumSet;
import java.util.ArrayList;

/**
 * Le carnet de la cite : ce qui manque, et qui s'en occupe. Il se relit toutes les cinq secondes, rien n'est sauvegarde.
 * Un metier demande travaille plus vite (voir Travail.agir) et le magasinier passe chez lui en premier.
 * Le joueur n'est appele que si personne ne peut repondre.
 */
public final class Carnet {
	/** Ce que gagne un metier demande par le carnet, en %. */
	static final int ELAN = 30;
	/** ENTREPOT : la cite l'a deja, on l'apporte. METIER : quelqu'un s'y met. JOUEUR : personne ne peut. */
	public enum Etat {
		ENTREPOT, METIER, JOUEUR
	}

	private static final String[] FAMILLES = {"Bois", "Pierre", "Verre", "Laine"}, OBJETS = {"minecraft:oak_log", "minecraft:cobblestone", "minecraft:glass", "minecraft:white_wool"};
	private static final Metier[] QUI = {Metier.BUCHERON, Metier.MINEUR, null, Metier.ELEVEUR};

	private ListNBT lignes = new ListNBT();
	private final EnumSet<Metier> presses = EnumSet.noneOf(Metier.class);

	/** La cite attend-elle le travail de ce batiment ? */
	boolean presse(Batiment b) {
		Metier m = Metier.de(b);
		return m != null && presses.contains(m);
	}

	ListNBT lignes() {
		return lignes;
	}

	void relire(ServerWorld w, Territoires.Cite c) {
		presses.clear();
		ListNBT l = new ListNBT();
		String pour = "";
		int autres = 0;
		for (Chantier ch : c.chantiers)
			if (!ch.fini) {
				if (pour.isEmpty())
					pour = ch.titre();
				else
					autres++;
			}
		pour = pour.isEmpty() ? "Routes et murs" : pour + (autres > 0 ? " et " + autres + (autres > 1 ? " autres" : " autre") : "");
		int[] manque = Chantiers.besoins(c), la = new int[Modele.FAMILLES];
		Map<Item, Integer> exacts = Chantiers.besoinsSpeciaux(c);
		List<Item> ici = new ArrayList<>();
		for (Chantier ch : Metiers.reserves(c))
			if (Terrain.charge(w, ch))
				for (IItemHandler k : Metiers.stocks(w, ch))
					for (int i = 0; i < k.getSlots(); i++) {
						ItemStack s = k.getStackInSlot(i);
						int[] v = s.isEmpty() || s.hasTag() ? null : Chantiers.valeur(s.getItem());
						if (v != null)
							la[v[0]] += v[1] * s.getCount();
						if (exacts.containsKey(s.getItem()))
							ici.add(s.getItem());
					}
		boolean builder = employe(c, Metier.BUILDER) != null;
		for (int f = 0; f < manque.length; f++)
			if (manque[f] > 0)
				ligne(l, c, OBJETS[f], FAMILLES[f], f == Modele.BOIS ? (manque[f] + 7) / 8 : (manque[f] + 1) / 2, pour, la[f] > 0 && builder, la[f] >= manque[f], QUI[f]);
		exacts.forEach((i, n) -> ligne(l, c, String.valueOf(i.getRegistryName()), "", n, "Chantiers", ici.contains(i) && builder, true, null));
		int gens = Aventures.civils(c), repas = gens == 0 ? 0 : Metiers.repas(w, c);
		if (gens > 0 && repas < gens * 3) {
			Metier m = employe(c, Metier.FERMIER) != null ? Metier.FERMIER : employe(c, Metier.PECHEUR) != null ? Metier.PECHEUR : Metier.FERMIER;
			ligne(l, c, "minecraft:bread", "Repas", gens * 3 - repas, "Tout le monde", false, false, m);
			if (employe(c, Metier.PECHEUR) != null)
				presses.add(Metier.PECHEUR);
		}
		lignes = l;
	}

	/** assez : ce que la cite possede suffit, inutile de presser quelqu'un. */
	private void ligne(ListNBT l, Territoires.Cite c, String objet, String titre, int n, String pour, boolean entrepot, boolean assez, Metier m) {
		Habitant h = employe(c, m);
		if (h != null && !(entrepot && assez))
			presses.add(m);
		CompoundNBT x = new CompoundNBT();
		x.putString("objet", objet);
		x.putString("titre", titre);
		x.putInt("n", n);
		x.putString("pour", pour);
		x.putByte("etat", (byte) (entrepot ? Etat.ENTREPOT : h != null ? Etat.METIER : Etat.JOUEUR).ordinal());
		x.putInt("qui", entrepot ? employe(c, Metier.BUILDER).id : h == null ? 0 : h.id);
		x.putString("bat", m == null ? "" : m.bat.id);
		l.add(x);
	}

	private static Habitant employe(Territoires.Cite c, Metier m) {
		if (m != null)
			for (Habitant h : c.habitants) {
				Chantier ch = Metiers.poste(c, h);
				if (ch != null && ch.bat == m.bat)
					return h;
			}
		return null;
	}
}
