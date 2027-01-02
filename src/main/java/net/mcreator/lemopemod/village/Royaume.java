package net.mcreator.lemopemod.village;

import net.minecraftforge.items.IItemHandler;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.GuildeReseau;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;

/** Le menu du royaume, cote serveur : ce qu'il montre (en plus de ce que sait deja la vue du dessus) et ce qu'on y demande. Ecran : client/RoyaumeScreen. */
public final class Royaume {
	/** Le plus grand nombre de sortes d'objets envoyees, et de batiments cites pour chacune. */
	private static final int SORTES = 600, OU = 4;
	/** Combien de jours de production on garde. */
	static final int JOURS = 7;

	private Royaume() {
	}

	/** Une sorte d'objet dans les coffres de la cite. */
	private static final class Reserve {
		final ItemStack modele;
		int n;
		final Map<Integer, Integer> ou = new LinkedHashMap<>();

		Reserve(ItemStack s) {
			modele = s.copy();
			modele.setCount(1);
		}
	}

	/** Un outil use et un outil neuf sont le meme objet ; deux potions differentes, non. */
	private static String cle(ItemStack s) {
		return s.getItem().getRegistryName() + (s.hasTag() && !s.isDamageable() ? String.valueOf(s.getTag()) : "");
	}

	/** Tout ce que possede la cite. null si l'entrepot est trop loin pour etre lu. */
	private static Map<String, Reserve> compter(ServerWorld w, Territoires.Cite c) {
		Map<String, Reserve> m = new LinkedHashMap<>();
		for (Chantier ch : Metiers.reserves(c)) {
			if (!Terrain.charge(w, ch)) {
				if (ch.bat == Batiment.ENTREPOT)
					return null;
				continue;
			}
			for (IItemHandler k : Metiers.stocks(w, ch))
				for (int i = 0; i < k.getSlots(); i++) {
					ItemStack s = k.getStackInSlot(i);
					if (s.isEmpty())
						continue;
					Reserve r = m.computeIfAbsent(cle(s), x -> new Reserve(s));
					r.n += s.getCount();
					r.ou.merge(ch.id, s.getCount(), Integer::sum);
				}
		}
		return m;
	}

	/** Le matin : la production d'hier entre dans la semaine, et on note ce qu'il y a dans les coffres. */
	static void matin(ServerWorld w, Territoires.Cite c, Map<String, Integer> produit) {
		Metiers.Registre r = c.registre;
		r.semaine.add(0, new LinkedHashMap<>(produit));
		while (r.semaine.size() > JOURS)
			r.semaine.remove(r.semaine.size() - 1);
		Map<String, Reserve> m = compter(w, c);
		r.veille.clear();
		if (m != null)
			m.values().forEach(x -> r.veille.merge(String.valueOf(x.modele.getItem().getRegistryName()), x.n, Integer::sum));
	}

	// ---------------------------------------------------------------- demandes

	static void demande(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, CompoundNBT t) {
		String m = "";
		switch (t.getString("op")) {
			case "ouvrir" :
				envoyer(p, w, c, true, "", 0, "");
				return;
			case "agrandir" :
				Territoires.agrandir(p, c);
				break;
			case "embaucher" : { // n : le batiment, 0 = la cite choisit, -1 = sans metier
				int n = t.getInt("n");
				Chantier ch = Metiers.parId(c, n);
				for (Habitant h : c.habitants)
					if (h.id == t.getInt("id") && h.aventure == null && (n <= 0 || ch != null && Metier.places(ch) > 0 && Metier.peut(ch.bat, h.peuple))) {
						Metiers.affecter(c, h.id, Math.max(-1, n));
						m = ch != null ? TextFormatting.GREEN + h.nom + " : " + ch.titre() + "." : n < 0 ? TextFormatting.YELLOW + h.nom + " n'a plus de métier." : TextFormatting.GREEN + h.nom + " : la cité lui trouve une place.";
					}
				break;
			}
			case "placer" : {
				int avant = libres(c);
				for (Habitant h : c.habitants)
					if (h.voulu < 0 || h.poste == 0)
						h.voulu = 0;
				Metiers.embaucher(c);
				int n = avant - libres(c);
				m = n > 0 ? TextFormatting.GREEN + "" + n + (n > 1 ? " habitants ont trouvé un métier." : " habitant a trouvé un métier.") : TextFormatting.YELLOW + "Aucun poste libre ne leur convient.";
				break;
			}
			case "montrer" :
				for (Habitant h : c.habitants)
					if (h.id == t.getInt("id")) {
						Entity e = w.getEntityByUuid(h.corps);
						if (e instanceof LivingEntity)
							((LivingEntity) e).addPotionEffect(new EffectInstance(Effects.GLOWING, 400, 0, false, false));
						int x = h.pos.getX() - p.getPosition().getX(), z = h.pos.getZ() - p.getPosition().getZ();
						Chantiers.dire(p, e instanceof LivingEntity ? TextFormatting.GOLD + h.nom + TextFormatting.YELLOW + " brille à travers les murs : " + Math.round(Math.sqrt(x * x + z * z)) + " blocs " + cote(x, z) + "."
								: TextFormatting.YELLOW + h.nom + " n'est pas dans la cité en ce moment.");
					}
				return;
			default :
		}
		if (!m.isEmpty())
			Territoires.garder(p.getServer());
		envoyer(p, w, c, false, "", 0, m);
	}

	private static int libres(Territoires.Cite c) {
		int n = 0;
		for (Habitant h : c.habitants)
			n += h.aventure == null && h.poste == 0 ? 1 : 0;
		return n;
	}

	private static String cote(int x, int z) {
		String[] l = {"au sud", "au sud-ouest", "à l'ouest", "au nord-ouest", "au nord", "au nord-est", "à l'est", "au sud-est"};
		return l[Math.floorMod((int) Math.round(Math.atan2(-x, z) / (Math.PI / 4)), 8)];
	}

	// ---------------------------------------------------------------- envoi

	/** page : celle qu'on ouvre (vide : la derniere vue), et le batiment montre (0 : aucun). */
	public static void envoyer(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, boolean ouvre, String page, int bat, String message) {
		CompoundNBT t = new CompoundNBT();
		t.putBoolean("ouvre", ouvre);
		t.putString("page", page);
		t.putInt("montre", bat);
		t.putString("message", message);
		Chantiers.resume(t, c);
		t.putInt("bourse", Territoires.bourse(p));
		t.put("carnet", c.registre.carnet.lignes());
		// combien de gens tient chaque batiment : { numero, places, numero, places... }
		int[] places = new int[c.chantiers.size() * 2];
		for (int i = 0; i < c.chantiers.size(); i++) {
			Chantier ch = c.chantiers.get(i);
			places[2 * i] = ch.id;
			places[2 * i + 1] = Metier.de(ch.bat) != null ? Metier.places(ch) : Habitants.places(ch);
		}
		t.putIntArray("places", places);
		ListNBT s = new ListNBT();
		for (Map<String, Integer> j : c.registre.semaine)
			s.add(Metiers.Registre.compte(j));
		t.put("semaine", s);
		Map<String, Reserve> m = compter(w, c);
		t.putBoolean("loin", m == null);
		int[] dispo = c.stock.clone();
		ListNBT l = new ListNBT();
		if (m != null) {
			List<Reserve> tri = new java.util.ArrayList<>(m.values());
			tri.sort((a, b) -> b.n - a.n);
			Map<String, Integer> total = new java.util.HashMap<>();
			for (Reserve r : tri) {
				int[] v = r.modele.hasTag() ? null : Chantiers.valeur(r.modele.getItem());
				if (v != null)
					dispo[v[0]] += v[1] * r.n;
				total.merge(String.valueOf(r.modele.getItem().getRegistryName()), r.n, Integer::sum);
			}
			for (Reserve r : tri) {
				if (l.size() >= SORTES)
					break;
				CompoundNBT x = new CompoundNBT();
				String id = String.valueOf(r.modele.getItem().getRegistryName());
				x.put("objet", r.modele.write(new CompoundNBT()));
				x.putInt("n", r.n);
				if (!r.modele.hasTag() && !c.registre.veille.isEmpty())
					x.putInt("depuis", total.get(id) - c.registre.veille.getOrDefault(id, 0));
				x.putIntArray("ou", r.ou.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(OU).flatMapToInt(e -> java.util.stream.IntStream.of(e.getKey(), e.getValue())).toArray());
				l.add(x);
			}
		}
		t.put("reserves", l);
		t.putIntArray("dispo", dispo);
		GuildeReseau.envoyer(p, GuildeReseau.ROYAUME, t);
	}
}
