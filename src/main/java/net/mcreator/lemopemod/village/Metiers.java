package net.mcreator.lemopemod.village;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.IItemHandler;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.IFormattableTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;

import net.mcreator.lemopemod.stockage.CoffreBlock;
import net.mcreator.lemopemod.stockage.Coffre;
import net.mcreator.lemopemod.guilde.Territoires;

import java.util.function.Predicate;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Iterator;
import java.util.HashMap;
import java.util.ArrayList;

/** Le travail de la cite : qui fait quoi, les coffres, ce qui a ete produit, ce qui ne va pas, et les conseils du bras droit. */
public final class Metiers {
	private Metiers() {
	}

	/** Un probleme dit par quelqu'un : il s'efface tout seul quand personne ne le repete. */
	public static final class Souci {
		final String texte;
		final BlockPos pos;
		/** Qui le dit (0 : la cite). */
		final int qui;
		int fin;

		Souci(String texte, BlockPos pos, int qui) {
			this.qui = qui;
			this.texte = texte;
			this.pos = pos;
		}
	}

	/** La vie du travail d'une cite. Seuls les bilans, les zones et l'heure sont sauvegardes. */
	public static final class Registre {
		public final List<Zone> zones = new ArrayList<>();
		public final List<Route> routes = new ArrayList<>();
		public final Economie.Etat eco = new Economie.Etat();
		/** Ce qui a ete produit aujourd'hui et hier (identifiant : nombre). */
		public final Map<String, Integer> jour = new LinkedHashMap<>(), hier = new LinkedHashMap<>();
		long numero = -1;
		/** Heure du monde a la derniere seconde vecue, pour rattraper le temps passe au loin. */
		public long vu = -1;
		public final Map<String, Souci> soucis = new LinkedHashMap<>();
		/** Ce que quelqu'un a deja choisi de faire : { son numero, jusqu'a quand }. */
		private final Map<BlockPos, int[]> pris = new HashMap<>();
		public String conseil = "";
		/** La production des derniers jours (le plus recent d'abord), et ce qu'il y avait dans les coffres ce matin. */
		public final List<Map<String, Integer>> semaine = new ArrayList<>();
		public final Map<String, Integer> veille = new LinkedHashMap<>();
		/** Ce qui manque, et qui s'en occupe. */
		public final Carnet carnet = new Carnet();
		/** Les reverberes que le Veilleur allume. */
		public final Reverberes rues = new Reverberes();
		/** La caravane du Comptoir. */
		public final Caravane caravane = new Caravane();
		/** Les commandes de l'Atelier-terrier. */
		public final Atelier atelier = new Atelier();
		/** Les bornes de voyage du Relais de poste. */
		public final Relais relais = new Relais();
		/** Les recherches et les copies de la Bibliotheque. */
		public final Bibliotheque bibliotheque = new Bibliotheque();
		/** Les commandes du Laboratoire du lotus. */
		public final Laboratoire laboratoire = new Laboratoire();
		/** Le Fumoir et halle de guerre. */
		public final Fumoir fumoir = new Fumoir();
		/** La Filature des Arachnes. */
		public final Filature filature = new Filature();
		/** La taverne et la maison de guilde. */
		public final Aventures aventures = new Aventures();
		/** Les gobelins qui viennent piller la cite. */
		public final Raids raids = new Raids();
		/** Monstres et boss hors des raids. Pas sauvegarde. */
		public final Alerte alerte = new Alerte();

		/** Faut-il se battre, raid ou alerte generale ? */
		boolean guerre() {
			return raids.combat() || alerte.generale();
		}

		/** Pour les essais : les murs montent tout de suite. */
		public void finirMurs(ServerWorld w, Territoires.Cite c) {
			Routes.seconde(w, c);
		}

		public void ecrire(CompoundNBT t) {
			ListNBT l = new ListNBT();
			for (Zone z : zones)
				l.add(z.ecrire());
			t.put("zones", l);
			ListNBT o = new ListNBT();
			for (Route x : routes)
				o.add(x.ecrireTout());
			t.put("routes", o);
			CompoundNBT e = new CompoundNBT();
			eco.ecrire(e);
			t.put("eco", e);
			t.put("jour", compte(jour));
			t.put("hier", compte(hier));
			t.put("veille", compte(veille));
			ListNBT s = new ListNBT();
			for (Map<String, Integer> x : semaine)
				s.add(compte(x));
			t.put("semaine", s);
			t.putLong("jourNumero", numero);
			t.putLong("vu", vu);
			rues.ecrire(t);
			caravane.ecrire(t);
			atelier.ecrire(t);
			relais.ecrire(t);
			bibliotheque.ecrire(t);
			laboratoire.ecrire(t);
			fumoir.ecrire(t);
			filature.ecrire(t);
			aventures.ecrire(t);
			raids.ecrire(t);
		}

		public void lire(CompoundNBT t) {
			ListNBT l = t.getList("zones", 10);
			for (int i = 0; i < l.size(); i++) {
				Zone z = Zone.lire(l.getCompound(i));
				if (z != null)
					zones.add(z);
			}
			l = t.getList("routes", 10);
			for (int i = 0; i < l.size(); i++) {
				Route x = Route.lire(l.getCompound(i));
				if (x != null)
					routes.add(x);
			}
			eco.lire(t.getCompound("eco"));
			CompoundNBT j = t.getCompound("jour"), h = t.getCompound("hier");
			for (String k : j.keySet())
				jour.put(k, j.getInt(k));
			for (String k : h.keySet())
				hier.put(k, h.getInt(k));
			CompoundNBT v = t.getCompound("veille");
			for (String k : v.keySet())
				veille.put(k, v.getInt(k));
			for (int i = 0; i < t.getList("semaine", 10).size(); i++) {
				CompoundNBT x = t.getList("semaine", 10).getCompound(i);
				Map<String, Integer> m = new LinkedHashMap<>();
				for (String k : x.keySet())
					m.put(k, x.getInt(k));
				semaine.add(m);
			}
			if (t.contains("jourNumero"))
				numero = t.getLong("jourNumero");
			if (t.contains("vu"))
				vu = t.getLong("vu");
			rues.lire(t);
			caravane.lire(t);
			atelier.lire(t);
			relais.lire(t);
			bibliotheque.lire(t);
			laboratoire.lire(t);
			fumoir.lire(t);
			filature.lire(t);
			aventures.lire(t);
			raids.lire(t);
		}

		static CompoundNBT compte(Map<String, Integer> m) {
			CompoundNBT t = new CompoundNBT();
			m.forEach(t::putInt);
			return t;
		}

		/** Reserve cette tache. Faux si quelqu'un d'autre s'en occupe deja. */
		boolean reserver(Habitant h, BlockPos p, int tic) {
			int[] r = pris.get(p);
			if (r != null && r[0] != h.id && r[1] > tic)
				return false;
			pris.put(p.toImmutable(), new int[]{h.id, tic + 600});
			return true;
		}

		boolean libre(Habitant h, BlockPos p, int tic) {
			int[] r = pris.get(p);
			return r == null || r[0] == h.id || r[1] <= tic;
		}
	}

	static int tic(ServerWorld w) {
		return w.getServer().getTickCounter();
	}

	static void souci(ServerWorld w, Territoires.Cite c, Habitant h, String texte, BlockPos pos) {
		String cle = texte; // deux fermiers qui disent la meme chose : une seule ligne
		Souci s = c.registre.soucis.get(cle);
		if (s == null)
			c.registre.soucis.put(cle, s = new Souci(texte, pos, h == null ? 0 : h.id));
		s.fin = tic(w) + 1300;
	}

	// ---------------------------------------------------------------- qui travaille ou

	static Chantier parId(Territoires.Cite c, int id) {
		if (id > 0)
			for (Chantier ch : c.chantiers)
				if (ch.id == id)
					return ch;
		return null;
	}

	static Chantier poste(Territoires.Cite c, Habitant h) {
		Chantier ch = parId(c, h.poste);
		return ch == null || Metier.places(ch) == 0 ? null : ch;
	}

	private static int occupes(Territoires.Cite c, Chantier ch) {
		int n = 0;
		for (Habitant h : c.habitants)
			n += h.poste == ch.id ? 1 : 0;
		return n;
	}

	/** Donne un poste a chacun : d'abord le choix du joueur, puis selon les gouts de chacun. */
	static void embaucher(Territoires.Cite c) {
		Chantier guilde = Habitants.trouver(c, Batiment.GUILDE);
		for (Habitant h : c.habitants) {
			if (h.aventure != null) { // la guilde, rien d'autre
				h.voulu = 0;
				h.poste = guilde == null ? 0 : guilde.id;
				continue;
			}
			if (h.voulu > 0 && parId(c, h.voulu) == null)
				h.voulu = 0; // le batiment a ete retire
			if (h.voulu > 0 && !Metier.peut(parId(c, h.voulu).bat, h.peuple))
				h.voulu = 0; // certains batiments n'acceptent qu'un peuple
			Chantier ch = poste(c, h);
			if (ch == null || h.voulu < 0 || h.voulu > 0 && h.voulu != h.poste || occupes(c, ch) > Metier.places(ch) && h.voulu != h.poste)
				h.poste = 0;
		}
		for (Habitant h : c.habitants) {
			Chantier ch = h.voulu > 0 && h.poste == 0 ? parId(c, h.voulu) : null;
			if (ch == null || Metier.places(ch) == 0)
				continue;
			if (occupes(c, ch) >= Metier.places(ch))
				for (Habitant o : c.habitants)
					if (o.poste == ch.id && o.voulu != ch.id) {
						o.poste = 0; // il laisse la place a celui que le joueur a choisi
						break;
					}
			if (occupes(c, ch) < Metier.places(ch))
				h.poste = ch.id;
		}
		for (int place = 1; place <= Metier.places(Batiment.NIVEAUX); place++)
			for (Metier m : Metier.values())
				for (Chantier ch : c.chantiers)
					if (ch.bat == m.bat && m != Metier.AVENTURIER && Metier.places(ch) >= place && occupes(c, ch) < place) {
						Habitant mieux = null;
						for (Habitant h : c.habitants)
							if (h.aventure == null && m.peut(h.peuple) && (h.poste == 0 || m.peuple() != null && h.poste != ch.id) && h.voulu == 0 && (mieux == null || m.gout(h) > m.gout(mieux)))
								mieux = h;
						if (mieux != null)
							mieux.poste = ch.id;
					}
	}

	/** Depuis la vue du dessus : 0 = la cite choisit, -1 = pas de metier, sinon le numero du batiment. */
	static void affecter(Territoires.Cite c, int id, int voulu) {
		for (Habitant h : c.habitants)
			if (h.id == id) {
				h.voulu = voulu;
				if (voulu > 0) // la derniere demande du joueur l'emporte
					for (Habitant o : c.habitants) {
						Chantier ch = parId(c, voulu);
						long n = c.habitants.stream().filter(x -> x.voulu == voulu).count();
						if (o != h && o.voulu == voulu && ch != null && n > Math.max(1, Metier.places(ch)))
							o.voulu = 0;
					}
			}
		embaucher(c);
	}

	// ---------------------------------------------------------------- les coffres

	/** Le garde-manger ne garde que de la nourriture. */
	private static boolean gardeManger(TileEntity t) {
		return t instanceof CoffreBlock.TE && ((CoffreBlock.TE) t).coffre == Coffre.GARDE_MANGER;
	}

	/** Les inventaires d'un batiment (pour l'entrepot : aussi les tiroirs). */
	static List<IItemHandler> stocks(ServerWorld w, Chantier ch) {
		if (ch.bat == Batiment.ENTREPOT)
			return Entrepot.stocks(w, ch);
		List<IItemHandler> l = new ArrayList<>();
		for (TileEntity t : Habitants.coffres(w, ch))
			l.add(Habitants.cases(t));
		return l;
	}

	/** Le coffre vers lequel marcher, dans ce batiment (null : il n'en a plus). */
	static BlockPos coffre(ServerWorld w, Chantier ch, BlockPos de) {
		BlockPos mieux = null;
		for (TileEntity t : Habitants.coffres(w, ch)) {
			BlockPos p = t.getPos();
			// celui du rez-de-chaussee, sinon le plus proche
			if (mieux == null || p.getY() < mieux.getY() || p.getY() == mieux.getY() && p.distanceSq(de) < mieux.distanceSq(de))
				mieux = p;
		}
		return mieux;
	}

	/** Range une pile dans ce batiment ; rend ce qui n'a pas trouve de place. */
	static ItemStack ranger(ServerWorld w, Chantier ch, ItemStack s) {
		if (ch.bat == Batiment.ENTREPOT)
			return Entrepot.ranger(w, ch, s);
		for (TileEntity t : Habitants.coffres(w, ch))
			if (!s.isEmpty() && (s.isFood() || !gardeManger(t))) {
				int n = s.getCount();
				s = ItemHandlerHelper.insertItemStacked(Habitants.cases(t), s, false);
				if (s.getCount() != n)
					t.markDirty();
			}
		return s;
	}

	/** Reste-t-il de la place pour cet objet ? */
	static boolean place(ServerWorld w, Chantier ch, ItemStack s) {
		if (ch.bat == Batiment.ENTREPOT)
			return Entrepot.place(w, ch, s);
		for (TileEntity t : Habitants.coffres(w, ch))
			if ((s.isFood() || !gardeManger(t)) && ItemHandlerHelper.insertItemStacked(Habitants.cases(t), s.copy(), true).getCount() < s.getCount())
				return true;
		return false;
	}

	static boolean contient(ServerWorld w, Chantier ch, Predicate<ItemStack> f) {
		for (IItemHandler k : stocks(w, ch))
			for (int i = 0; i < k.getSlots(); i++)
				if (!k.getStackInSlot(i).isEmpty() && f.test(k.getStackInSlot(i)))
					return true;
		return false;
	}

	/** Sort jusqu'a n objets de ce batiment. */
	static List<ItemStack> prendre(ServerWorld w, Chantier ch, Predicate<ItemStack> f, int n) {
		List<ItemStack> l = new ArrayList<>();
		for (IItemHandler k : stocks(w, ch))
			for (int i = 0; i < k.getSlots() && n > 0; i++) {
				ItemStack la = k.getStackInSlot(i);
				if (la.isEmpty() || !f.test(la))
					continue;
				ItemStack s = k.extractItem(i, Math.min(n, la.getMaxStackSize()), false);
				n -= s.getCount();
				if (!s.isEmpty())
					l.add(s);
			}
		return l;
	}

	/** Les batiments ou l'on peut se servir : l'entrepot, puis les postes de travail. */
	static List<Chantier> reserves(Territoires.Cite c) {
		List<Chantier> l = new ArrayList<>();
		Chantier e = Habitants.trouver(c, Batiment.ENTREPOT);
		if (e != null)
			l.add(e);
		for (Chantier ch : c.chantiers)
			if (ch.sert() && ch.bat != Batiment.ENTREPOT && ch.bat != Batiment.TAVERNE && ch.bat != Batiment.BIBLIOTHEQUE && Metier.de(ch.bat) != null)
				l.add(ch);
		return l;
	}

	static void produit(Territoires.Cite c, ItemStack s) {
		if (!s.isEmpty() && s.getItem().getRegistryName() != null)
			c.registre.jour.merge(s.getItem().getRegistryName().toString(), s.getCount(), Integer::sum);
	}

	/** Le nombre de repas disponibles dans la cite. */
	static int repas(ServerWorld w, Territoires.Cite c) {
		int n = 0;
		for (Chantier ch : reserves(c))
			for (IItemHandler k : stocks(w, ch))
				for (int i = 0; i < k.getSlots(); i++)
					if (Habitants.mangeable(k.getStackInSlot(i)))
						n += k.getStackInSlot(i).getCount();
		return n;
	}

	// ---------------------------------------------------------------- chaque seconde

	static void seconde(MinecraftServer s, ServerWorld w, Territoires.Cite c) {
		Registre r = c.registre;
		int tic = s.getTickCounter();
		embaucher(c);
		r.soucis.values().removeIf(x -> x.fin < tic);
		if (tic % 1200 < 20)
			r.pris.values().removeIf(x -> x[1] < tic);
		long heure = w.getGameTime(), jour = (w.getDayTime() + 1000) / 24000;
		boolean absent = r.vu != -1 && heure - r.vu > 2400;
		Chantier e = absent ? Habitants.trouver(c, Batiment.ENTREPOT) : null;
		if (!absent || (e != null ? Terrain.charge(w, e) : reserves(c).stream().anyMatch(ch -> Terrain.charge(w, ch)))) { // les coffres se chargent parfois un peu apres l'hotel de ville
			if (absent)
				retour(s, w, c, heure - r.vu);
			r.vu = heure;
		}
		if (r.numero < 0 || jour < r.numero)
			r.numero = jour;
		else if (jour > r.numero) {
			r.numero = jour;
			r.hier.clear();
			r.hier.putAll(r.jour);
			r.jour.clear();
			Royaume.matin(w, c, r.hier);
			r.conseil = conseil(w, c);
			matin(s, c);
		}
		if (tic % 100 < 20)
			Economie.compter(w, c);
		if (tic % 100 < 20)
			r.carnet.relire(w, c);
		if (tic % 100 < 20 || r.conseil.isEmpty())
			r.conseil = conseil(w, c);
	}

	/** La ville a continue sans le joueur : on ajoute une part de ce qui se produisait avant son depart (trois jours au plus). */
	private static void retour(MinecraftServer s, ServerWorld w, Territoires.Cite c, long absence) {
		Registre r = c.registre;
		boolean auTravail = c.habitants.stream().anyMatch(h -> h.poste != 0);
		Chantier e = Habitants.trouver(c, Batiment.ENTREPOT);
		if (!auTravail)
			return;
		double jours = Math.min(3, absence / 24000.0) * 0.5;
		Map<String, Integer> gagne = new LinkedHashMap<>();
		Map<String, Integer> avant = r.hier.isEmpty() ? r.jour : r.hier;
		for (Map.Entry<String, Integer> x : avant.entrySet()) {
			Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(x.getKey()));
			int n = (int) (x.getValue() * jours), reste = n;
			if (i == null || i == Items.AIR || n <= 0)
				continue;
			List<Chantier> ou = new ArrayList<>(reserves(c));
			if (e != null)
				ou.add(0, e);
			while (reste > 0) {
				ItemStack p = new ItemStack(i, Math.min(reste, new ItemStack(i).getMaxStackSize()));
				int q = p.getCount();
				for (Chantier ch : ou)
					if (!p.isEmpty() && Terrain.charge(w, ch))
						p = ranger(w, ch, p);
				reste -= q - p.getCount();
				if (!p.isEmpty())
					break;
			}
			if (n > reste)
				gagne.put(x.getKey(), n - reste);
		}
		if (!gagne.isEmpty())
			parler(s, c, texte("Pendant ton absence, la cité a continué : ").append(liste(gagne, 5)).appendString("."));
	}

	private static void matin(MinecraftServer s, Territoires.Cite c) {
		if (c.habitants.isEmpty())
			return;
		parler(s, c, (c.registre.hier.isEmpty() ? texte("Hier, rien n'a été produit.") : texte("Hier : ").append(liste(c.registre.hier, 5)).appendString("."))
				.appendString(TextFormatting.GOLD + " Mon conseil : " + TextFormatting.WHITE + c.registre.conseil));
	}

	private static IFormattableTextComponent texte(String t) {
		return new StringTextComponent(t);
	}

	private static void parler(MinecraftServer s, Territoires.Cite c, ITextComponent m) {
		ServerPlayerEntity p = s.getPlayerList().getPlayerByUUID(c.proprietaire);
		Habitant b = brasDroit(c);
		if (p != null)
			p.sendMessage(new StringTextComponent(TextFormatting.GOLD + (b == null ? "" : b.nom + ", ") + "ton bras droit : " + TextFormatting.WHITE).append(m), p.getUniqueID());
	}

	/** Celui qui est la depuis le plus longtemps. */
	public static Habitant brasDroit(Territoires.Cite c) {
		Habitant b = null;
		for (Habitant h : c.habitants)
			if (h.aventure == null && (b == null || h.id < b.id))
				b = h;
		return b;
	}

	/** « 34 Bûche de chêne, 12 Blé... », les plus nombreux d'abord, dans la langue du joueur. */
	private static ITextComponent liste(Map<String, Integer> m, int max) {
		IFormattableTextComponent t = texte("");
		List<Map.Entry<String, Integer>> l = new ArrayList<>(m.entrySet());
		l.sort((a, b) -> b.getValue() - a.getValue());
		for (int i = 0; i < l.size() && i < max; i++) {
			Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation(l.get(i).getKey()));
			if (it != null)
				t.appendString((i == 0 ? "" : ", ") + l.get(i).getValue() + " ").append(new ItemStack(it).getDisplayName());
		}
		return l.size() > max ? t.appendString("...") : t;
	}

	// ---------------------------------------------------------------- le conseil du bras droit

	private static boolean pose(Territoires.Cite c, Batiment b) {
		return c.chantiers.stream().anyMatch(ch -> ch.bat == b);
	}

	private static boolean zone(Territoires.Cite c, Zone.Sorte s) {
		return c.registre.zones.stream().anyMatch(z -> z.sorte == s);
	}

	/** Une seule chose a faire, la plus utile maintenant. */
	private static String conseil(ServerWorld w, Territoires.Cite c) {
		if (Habitants.trouver(c, Batiment.HOTEL_DE_VILLE) == null)
			return pose(c, Batiment.HOTEL_DE_VILLE) ? "finis d'abord l'hôtel de ville, c'est lui qui attire les habitants." : "pose l'hôtel de ville autour de son bloc.";
		int lits = Habitants.lits(w, c).size(), gens = Aventures.civils(c);
		boolean travaux = c.chantiers.stream().anyMatch(ch -> !ch.fini && (ch.bat == Batiment.MAISON_A || ch.bat == Batiment.MAISON_B));
		if (lits == 0)
			return travaux ? "finis la maison, pour accueillir du monde." : "construis une maison : chaque lit attire quelqu'un.";
		int repas = repas(w, c);
		if (gens > 0 && repas < gens * 2) {
			if (!pose(c, Batiment.ENTREPOT))
				return "construis l'entrepôt et mets-y à manger.";
			if (!pose(c, Batiment.FERMIER))
				return "il reste " + repas + " repas : construis le poste du fermier, et mets du pain dans l'entrepôt en attendant.";
			if (Habitants.trouver(c, Batiment.FERMIER) != null && !zone(c, Zone.Sorte.CHAMP))
				return "trace un champ : clique sur le poste du fermier dans la vue du dessus.";
			return "il reste " + repas + " repas : mets à manger dans l'entrepôt.";
		}
		if (Habitants.trouver(c, Batiment.FERMIER) != null && !zone(c, Zone.Sorte.CHAMP))
			return "trace un champ : clique sur le poste du fermier dans la vue du dessus.";
		if (Habitants.trouver(c, Batiment.ELEVEUR) != null && !zone(c, Zone.Sorte.ENCLOS))
			return "trace un enclos : clique sur le poste de l'éleveur dans la vue du dessus.";
		for (Batiment b : new Batiment[]{Batiment.ENTREPOT, Batiment.BUCHERON, Batiment.FERMIER, Batiment.BUILDER})
			if (!pose(c, b))
				return "construis : " + b.titre + ".";
		int postes = 0, pris = 0;
		for (Chantier ch : c.chantiers) {
			if (ch.bat == Batiment.GUILDE)
				continue;
			postes += Metier.places(ch);
			pris += occupes(c, ch);
		}
		if (pris < postes && gens >= lits && !travaux)
			return "il manque des bras (" + (postes - pris) + (postes - pris > 1 ? " postes libres" : " poste libre") + ") : construis une maison.";
		Iterator<Souci> it = c.registre.soucis.values().iterator();
		if (it.hasNext())
			return it.next().texte;
		String eco = Economie.conseil(c);
		if (eco != null)
			return eco;
		String aventure = c.registre.aventures.conseil(w, c);
		if (aventure != null)
			return aventure;
		if (c.registre.routes.isEmpty() && c.chantiers.size() >= 5)
			return "trace une route entre tes bâtiments : on y marche plus vite.";
		for (Batiment b : Batiment.cartes())
			if (b.age <= c.niveau && !pose(c, b))
				return "tu peux construire : " + b.titre + ".";
		if (c.niveau >= 2)
			for (Chantier ch : c.chantiers)
				if (ch.fini && ch.niveau < Math.min(c.niveau, ch.bat.niveaux()))
					return "améliore un bâtiment au niveau " + (ch.niveau + 1) + " : " + ch.titre() + ".";
		return "tout va bien. Fais grandir ta cité pour passer à l'âge suivant.";
	}

	// ---------------------------------------------------------------- pour la vue du dessus

	static void resume(CompoundNBT t, Territoires.Cite c) {
		Registre r = c.registre;
		ListNBT z = new ListNBT(), l = new ListNBT();
		for (Zone x : r.zones)
			z.add(x.ecrire());
		t.put("zones", z);
		ListNBT o = new ListNBT();
		for (Route x : r.routes)
			o.add(x.ecrire());
		t.put("routes", o);
		Economie.resume(t, c);
		r.raids.resume(t, c);
		for (Souci x : r.soucis.values()) {
			CompoundNBT y = new CompoundNBT();
			y.putString("texte", x.texte);
			y.putLong("pos", x.pos.toLong());
			y.putInt("qui", x.qui);
			l.add(y);
		}
		t.put("soucis", l);
		t.putString("conseil", r.conseil);
		Habitant b = brasDroit(c);
		t.putString("brasDroit", b == null ? "" : b.nom);
		t.put("jour", Registre.compte(r.jour));
		t.put("hier", Registre.compte(r.hier));
	}

	/** Les graines que la cite possede, pour choisir ce qu'on seme. */
	static ListNBT graines(ServerWorld w, Territoires.Cite c) {
		java.util.Set<String> ids = new java.util.TreeSet<>();
		for (Chantier ch : reserves(c))
			for (IItemHandler k : stocks(w, ch))
				for (int i = 0; i < k.getSlots(); i++)
					if (net.mcreator.lemopemod.invocation.GoalFermier.estGraine(k.getStackInSlot(i)))
						ids.add(String.valueOf(k.getStackInSlot(i).getItem().getRegistryName()));
		ids.add("minecraft:wheat_seeds");
		ListNBT l = new ListNBT();
		for (String s : ids)
			l.add(net.minecraft.nbt.StringNBT.valueOf(s));
		return l;
	}

	/** Trace un champ ou un enclos. Rend ce qui ne va pas, ou null. */
	static String tracer(ServerWorld w, Territoires.Cite c, CompoundNBT t) {
		Zone z = new Zone();
		z.sorte = t.getString("sorte").equals("ENCLOS") ? Zone.Sorte.ENCLOS : Zone.Sorte.CHAMP;
		z.x0 = Math.min(t.getInt("xa"), t.getInt("xb"));
		z.x1 = Math.max(t.getInt("xa"), t.getInt("xb"));
		z.z0 = Math.min(t.getInt("za"), t.getInt("zb"));
		z.z1 = Math.max(t.getInt("za"), t.getInt("zb"));
		int niveau = 0, nombre = 0;
		for (Chantier ch : c.chantiers) {
			if (ch.sert() && ch.bat == z.sorte.bat)
				niveau = Math.max(niveau, ch.niveauUtile());
			if (z.touche(ch))
				return "Il y a un bâtiment ici : " + ch.titre() + ".";
		}
		if (niveau == 0)
			return "Construis d'abord : " + z.sorte.bat.titre + ".";
		int max = Zone.max(niveau), r = c.rayon();
		if (z.x1 - z.x0 >= max || z.z1 - z.z0 >= max)
			return "Trop grand : " + max + " blocs de côté au plus" + (niveau < Batiment.NIVEAUX ? " (" + Zone.max(niveau + 1) + " au niveau " + (niveau + 1) + ")." : ".");
		if (z.x1 - z.x0 < Zone.MIN - 1 || z.z1 - z.z0 < Zone.MIN - 1)
			return "Trop petit : " + Zone.MIN + " blocs de côté au moins.";
		if (z.x0 < c.pos.getX() - r || z.z0 < c.pos.getZ() - r || z.x1 > c.pos.getX() + r || z.z1 > c.pos.getZ() + r)
			return "En dehors du territoire.";
		if (!w.isAreaLoaded(new BlockPos(z.x0, 64, z.z0), new BlockPos(z.x1, 64, z.z1)))
			return "Trop loin de toi : approche-toi à pied.";
		z.id = 1;
		for (Zone o : c.registre.zones) {
			z.id = Math.max(z.id, o.id + 1);
			nombre += o.sorte == z.sorte ? 1 : 0;
			if (o.touche(z.x0, z.z0, z.x1, z.z1))
				return "Il y a déjà un terrain ici : " + o.sorte.titre.toLowerCase(java.util.Locale.ROOT) + ".";
		}
		if (nombre >= Zone.NOMBRE)
			return "Tu en as déjà " + Zone.NOMBRE + ".";
		int[] h = new int[(z.x1 - z.x0 + 1) * (z.z1 - z.z0 + 1)];
		int n = 0;
		for (int x = z.x0; x <= z.x1; x++)
			for (int k = z.z0; k <= z.z1; k++)
				h[n++] = Terrain.sol(w, x, k);
		java.util.Arrays.sort(h);
		z.y = h[n / 2];
		if (h[n - 1] - h[0] > 4)
			return "Le terrain est trop en pente.";
		if (z.sorte == Zone.Sorte.ENCLOS)
			z.choix = Betail.MOUTON.name();
		c.registre.zones.add(z);
		return null;
	}
}
