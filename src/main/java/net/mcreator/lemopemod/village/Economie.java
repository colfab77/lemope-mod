package net.mcreator.lemopemod.village;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.JukeboxTileEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.DyeColor;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.entity.SpawnReason;

import net.mcreator.lemopemod.village.Habitant.Caractere;
import net.mcreator.lemopemod.guilde.Territoires;

import java.util.function.Predicate;
import java.util.Set;
import java.util.List;
import java.util.EnumSet;
import java.util.ArrayList;

/**
 * L'economie de la cite : chaque habitant a un rang, chaque rang a ses besoins. Combles, il monte de rang et paie plus d'impot.
 * Chaque matin, le moral de chacun se rapproche de ce que sa vie merite : besoins, impot et decrets.
 */
@Mod.EventBusSubscriber
public final class Economie {
	private Economie() {
	}

	public enum Besoin {
		LIT("un lit", "construis une maison."), REPAS("à manger", "mets du pain dans l'entrepôt, ou trace un champ."), METIER("un métier", "construis un poste de travail."), //
		VARIETE("une nourriture plus variée", "mets d'autres sortes de nourriture dans l'entrepôt."), MUSIQUE("de la musique", "pose un juke-box avec un disque dans la cité."), //
		LIVRES("des livres", "mets des livres dans l'entrepôt, ou construis une bibliothèque."), TAVERNE("une soirée à la taverne", "construis une taverne, et veille à ce qu'elle ait à manger.");

		public final String titre, conseil;

		Besoin(String titre, String conseil) {
			this.titre = titre;
			this.conseil = conseil;
		}
	}

	/** Les rangs, du plus simple au plus exigeant. L'impot est en pieces de cuivre par jour, au taux normal. */
	public enum Rang {
		NOUVEAU("Nouveau venu", "Nouveaux venus", 1, Besoin.LIT, Besoin.REPAS), ARTISAN("Artisan", "Artisans", 3, Besoin.LIT, Besoin.REPAS, Besoin.METIER, Besoin.VARIETE), //
		NOTABLE("Notable", "Notables", 8, Besoin.LIT, Besoin.REPAS, Besoin.METIER, Besoin.VARIETE, Besoin.MUSIQUE, Besoin.LIVRES, Besoin.TAVERNE);

		public final String titre, pluriel;
		public final int impot;
		public final Besoin[] besoins;

		Rang(String titre, String pluriel, int impot, Besoin... besoins) {
			this.titre = titre;
			this.pluriel = pluriel;
			this.impot = impot;
			this.besoins = besoins;
		}

		public static Rang de(int n) {
			return values()[Math.max(0, Math.min(values().length - 1, n))];
		}
	}

	public enum Impot {
		AUCUN("Aucun", 0, 4), DOUX("Doux", 0.5F, 0), NORMAL("Normal", 1, -4), LOURD("Lourd", 2, -16);

		public final String titre;
		final float taux;
		final int moral;

		Impot(String titre, float taux, int moral) {
			this.titre = titre;
			this.taux = taux;
			this.moral = moral;
		}
	}

	public enum Decret {
		RATION("Double ration", "Ils mangent plus et travaillent plus vite.", 8, Caractere.GOURMAND, Caractere.BAVARD, Caractere.LEVE_TOT, null), //
		NUIT("Travail de nuit", "La journée dure plus longtemps, le moral baisse.", -12, Caractere.COUCHE_TARD, Caractere.BATISSEUR, Caractere.LEVE_TOT, Caractere.REVEUR), //
		FETE("Fête", "Un après-midi sans travail, et des feux d'artifice.", 25, Caractere.BAVARD, Caractere.GOURMAND, Caractere.SOLITAIRE, null), //
		PORTES("Portes fermées", "Aucun monstre n'apparaît, mais personne n'arrive.", -3, Caractere.CRAINTIF, Caractere.SOLITAIRE, Caractere.CURIEUX, Caractere.BRAVE);

		public final String titre, effet;
		final int moral;
		private final Caractere aime1, aime2, agace1, agace2;

		Decret(String titre, String effet, int moral, Caractere aime1, Caractere aime2, Caractere agace1, Caractere agace2) {
			this.titre = titre;
			this.effet = effet;
			this.moral = moral;
			this.aime1 = aime1;
			this.aime2 = aime2;
			this.agace1 = agace1;
			this.agace2 = agace2;
		}

		int avis(Caractere c) {
			return moral + (c == aime1 || c == aime2 ? 15 : c == agace1 || c == agace2 ? -15 : 0);
		}

		public String avis() {
			return "Plaît à : " + aime1.titre.toLowerCase(java.util.Locale.ROOT) + ", " + aime2.titre.toLowerCase(java.util.Locale.ROOT) + ". Agace : " + agace1.titre.toLowerCase(java.util.Locale.ROOT)
					+ (agace2 == null ? "." : ", " + agace2.titre.toLowerCase(java.util.Locale.ROOT) + ".");
		}
	}

	/** Jours entre deux fetes. */
	private static final int REPOS_FETE = 4;

	/** Combien de lois a la fois, selon l'age de la cite (la fete ne compte pas : elle ne dure qu'un jour). */
	public static int lois(int niveau) {
		return niveau >= 5 ? 3 : niveau >= 3 ? 2 : 1;
	}

	/** Ce que coute une fete, en pieces de cuivre. */
	public static int prixFete(int habitants) {
		return 10 + 2 * habitants;
	}

	/** Le tresor, l'impot et les lois d'une cite (dans son registre). */
	public static final class Etat {
		public int tresor;
		public Impot impot = Impot.DOUX;
		public final Set<Decret> decrets = EnumSet.noneOf(Decret.class);
		/** Les lois qui ont servi depuis ce matin : les retirer juste avant l'aube ne trompe personne. */
		final Set<Decret> vecus = EnumSet.noneOf(Decret.class);
		/** Le jour de la derniere fete, et ce qu'a rapporte l'impot ce matin. */
		long fete = -100;
		public int recette;
		// le bilan du matin, pas sauvegarde
		private boolean musique;
		private final List<String> promus = new ArrayList<>(), dechus = new ArrayList<>();
		private int somme;
		private boolean bilan;
		/** Combien de repas de chaque sorte dans les reserves ; null : on ne sait pas encore. */
		private int[] table;

		void ecrire(CompoundNBT t) {
			t.putInt("tresor", tresor);
			t.putInt("impot", impot.ordinal());
			t.putInt("decrets", bits(decrets));
			t.putInt("vecus", bits(vecus));
			t.putLong("fete", fete);
			t.putInt("recette", recette);
		}

		void lire(CompoundNBT t) {
			if (!t.contains("tresor"))
				return;
			tresor = t.getInt("tresor");
			impot = Impot.values()[Math.floorMod(t.getInt("impot"), Impot.values().length)];
			for (Decret d : Decret.values()) {
				if ((t.getInt("decrets") >> d.ordinal() & 1) != 0)
					decrets.add(d);
				if ((t.getInt("vecus") >> d.ordinal() & 1) != 0)
					vecus.add(d);
			}
			fete = t.getLong("fete");
			recette = t.getInt("recette");
		}

		public boolean actif(Decret d) {
			return decrets.contains(d);
		}
	}

	private static int bits(Set<Decret> s) {
		int n = 0;
		for (Decret d : s)
			n |= 1 << d.ordinal();
		return n;
	}

	static long jour(World w) {
		return (w.getDayTime() + 1000) / 24000;
	}

	/** Est-ce l'heure de la fete ? */
	static boolean fete(World w, Territoires.Cite c) {
		long h = w.getDayTime() % 24000;
		return c.registre.eco.actif(Decret.FETE) && c.registre.eco.fete == jour(w) && h > 6000 && h < 15000;
	}

	// ---------------------------------------------------------------- ce que demande le joueur

	static String signer(ServerWorld w, Territoires.Cite c, int n) {
		if (n < 0 || n >= Decret.values().length)
			return null;
		Etat e = c.registre.eco;
		Decret d = Decret.values()[n];
		if (Habitants.trouver(c, Batiment.HOTEL_DE_VILLE) == null)
			return TextFormatting.RED + "Finis d'abord l'hôtel de ville : c'est là qu'on signe.";
		if (e.decrets.contains(d)) {
			if (d == Decret.FETE)
				return TextFormatting.YELLOW + "La fête est déjà annoncée, tout le monde l'attend !";
			e.decrets.remove(d);
			return TextFormatting.YELLOW + d.titre + " : la loi est retirée.";
		}
		if (d == Decret.FETE) {
			long jour = jour(w) + (w.getDayTime() % 24000 > 9000 && w.getDayTime() % 24000 < 23000 ? 1 : 0); // trop tard : ce sera demain
			if (jour - e.fete < REPOS_FETE)
				return TextFormatting.RED + "Trop tôt : une fête tous les " + REPOS_FETE + " jours.";
			int prix = prixFete(c.habitants.size());
			if (e.tresor < prix)
				return TextFormatting.RED + "Il faut " + Territoires.montant(prix) + " dans le trésor.";
			e.tresor -= prix;
			e.fete = jour;
			e.decrets.add(d);
			return TextFormatting.GOLD + (jour == jour(w) ? "La fête commence cet après-midi !" : "La fête aura lieu demain après-midi !");
		}
		long nb = e.decrets.stream().filter(x -> x != Decret.FETE).count();
		if (nb >= lois(c.niveau))
			return TextFormatting.RED + (lois(c.niveau) == 1 ? "Une seule loi à la fois" : lois(c.niveau) + " lois à la fois") + " à cet âge : retire d'abord l'autre.";
		e.decrets.add(d);
		e.vecus.add(d);
		return TextFormatting.GREEN + d.titre + " : la loi est signée.";
	}

	/** Donne le tresor au joueur, en pieces. */
	static String prendre(ServerPlayerEntity p, Territoires.Cite c) {
		int n = c.registre.eco.tresor;
		if (n <= 0)
			return TextFormatting.YELLOW + "Le trésor est vide.";
		c.registre.eco.tresor = 0;
		Territoires.donner(p, n);
		return TextFormatting.GREEN + "Tu prends " + Territoires.montant(n) + ".";
	}

	// ---------------------------------------------------------------- chaque matin

	/** Compte la nourriture par sorte. Si l'entrepot n'est pas charge, on garde le dernier compte. */
	static void compter(ServerWorld w, Territoires.Cite c) {
		int[] n = new int[Aliment.values().length];
		boolean vu = false;
		for (Chantier ch : Metiers.reserves(c)) {
			if (!Terrain.charge(w, ch)) {
				if (ch.bat == Batiment.ENTREPOT)
					return;
				continue;
			}
			vu = true;
			for (net.minecraftforge.items.IItemHandler k : Metiers.stocks(w, ch))
				for (int i = 0; i < k.getSlots(); i++)
					if (Habitants.mangeable(k.getStackInSlot(i)))
						n[Aliment.de(k.getStackInSlot(i)).ordinal()] += k.getStackInSlot(i).getCount();
		}
		if (vu)
			c.registre.eco.table = n;
	}

	/** Y a-t-il assez de sortes de nourriture pour lui ? Un jour sur deux, il en prend un peu de chacune. */
	private static Boolean table(ServerWorld w, Territoires.Cite c, Habitant h) {
		int[] n = c.registre.eco.table;
		if (n == null)
			return null;
		int voulu = Aliment.sortes(Rang.de(h.rang), c.niveau), la = 0;
		for (int x : n)
			la += x > 0 ? 1 : 0;
		if (w.rand.nextBoolean()) {
			int reste = voulu - 1; // le pain, il le mange deja a ses repas
			for (Aliment a : Aliment.values())
				if (a != Aliment.PAIN && n[a.ordinal()] > 0 && reste > 0 && Boolean.TRUE.equals(consommer(w, c, s -> Habitants.mangeable(s) && Aliment.de(s) == a, true))) {
					n[a.ordinal()]--;
					reste--;
				}
		}
		return la >= voulu;
	}

	/** Avant le premier habitant du matin : ce qui vaut pour toute la cite. */
	private static void ouvrirBilan(ServerWorld w, Territoires.Cite c) {
		Etat e = c.registre.eco;
		if (e.bilan)
			return;
		e.bilan = true;
		e.somme = 0;
		e.vecus.addAll(e.decrets);
		e.musique = musique(w, c);
		compter(w, c);
	}

	/** Un juke-box avec un disque, quelque part dans la cite. */
	static boolean musique(ServerWorld w, Territoires.Cite c) {
		int r = c.rayon();
		for (int cx = c.pos.getX() - r >> 4; cx <= c.pos.getX() + r >> 4; cx++)
			for (int cz = c.pos.getZ() - r >> 4; cz <= c.pos.getZ() + r >> 4; cz++)
				if (w.isBlockLoaded(new BlockPos(cx << 4, 64, cz << 4)))
					for (TileEntity t : w.getChunk(cx, cz).getTileEntityMap().values())
						if (t instanceof JukeboxTileEntity && !((JukeboxTileEntity) t).getRecord().isEmpty() && c.contient(c.dim, t.getPos(), 0))
							return true;
		return false;
	}

	/** Prend un objet dans les reserves. null : elles ne sont pas chargees, on ne sait pas. */
	private static Boolean consommer(ServerWorld w, Territoires.Cite c, Predicate<ItemStack> f, boolean use) {
		boolean vu = false;
		for (Chantier ch : Metiers.reserves(c))
			if (Terrain.charge(w, ch)) {
				vu = true;
				if (use ? !Metiers.prendre(w, ch, f, 1).isEmpty() : Metiers.contient(w, ch, f))
					return true;
			} else if (ch.bat == Batiment.ENTREPOT)
				return null;
		return vu ? false : null;
	}

	/** La journee d'un habitant : ses besoins, son moral, son rang, son impot. A-t-il mange et dormi ? (deja compte dans joursFaim et joursDehors) */
	static void journee(ServerWorld w, Territoires.Cite c, Habitant h) {
		ouvrirBilan(w, c);
		if (h.aventure != null) { // logis et couvert compris, pas d'impot
			h.manques = 0;
			h.humeur((70 - h.moral) * 0.45F);
			return;
		}
		Etat e = c.registre.eco;
		Rang rang = Rang.de(h.rang);
		int avant = h.manques;
		h.manques = 0;
		float but = 46;
		for (Besoin b : rang.besoins) {
			Boolean ok;
			switch (b) {
				case LIT :
					ok = h.maison != 0;
					break;
				case REPAS :
					ok = h.joursFaim == 0;
					break;
				case METIER :
					ok = h.poste != 0;
					break;
				case VARIETE :
					ok = table(w, c, h);
					break;
				case MUSIQUE :
					ok = e.musique;
					break;
				case TAVERNE :
					ok = h.soiree >= jour(w) - 3 || Metiers.poste(c, h) != null && (Metiers.poste(c, h).bat == Batiment.GARDE || Metiers.poste(c, h).bat == Batiment.TOUR_LANTERNE); // ceux-la travaillent la nuit
					break;
				default : // une bibliotheque tenue suffit ; sinon, un livre se lit en quatre jours environ
					ok = Bibliotheque.ouverte(c) ? Boolean.TRUE : consommer(w, c, s -> s.getItem() == Items.BOOK || s.getItem() == Items.WRITTEN_BOOK, w.rand.nextInt(4) == 0);
			}
			if (ok == null)
				ok = (avant >> b.ordinal() & 1) == 0;
			if (!ok)
				h.manques |= 1 << b.ordinal();
			but += b == Besoin.LIT || b == Besoin.REPAS ? ok ? 12 : -30 : ok ? 7 : -7;
		}
		if (!h.aDormi && h.maison != 0)
			but -= 4;
		but += e.impot.moral;
		for (Decret d : e.vecus)
			if (d != Decret.FETE || e.fete == jour(w) - 1)
				but += d.avis(h.caractere);
		h.humeur((Math.max(0, Math.min(100, but)) - h.moral) * 0.45F);
		// l'impot : un habitant malheureux paie mal
		int du = Math.round(rang.impot * e.impot.taux * (h.moral < 30 ? 0 : h.moral < 50 ? 0.5F : 1) * 2);
		e.somme += du; // en demi-pieces, pour ne rien perdre
		// le rang
		h.jours = h.manques == 0 ? Math.max(0, h.jours) + 1 : Math.min(0, h.jours) - 1;
		if (rang == Rang.NOUVEAU && h.jours >= 3 && h.poste != 0 && h.moral >= 55 || rang == Rang.ARTISAN && h.jours >= 5 && c.niveau >= 2 && h.moral >= 60) {
			h.rang++;
			h.jours = 0;
			e.promus.add(h.nom + " devient " + Rang.de(h.rang).titre);
		} else if (h.rang > 0 && (h.jours <= -5 || h.moral < 20)) {
			h.rang--;
			h.jours = 0;
			e.dechus.add(h.nom);
		}
	}

	/** Une fois tout le monde compte : le tresor, et un seul message. */
	static void fermerBilan(MinecraftServer s, ServerWorld w, Territoires.Cite c) {
		Etat e = c.registre.eco;
		if (!e.bilan)
			return;
		e.bilan = false;
		e.recette = (e.somme * (100 + c.registre.bibliotheque.gain(Bibliotheque.Recherche.COMPTES)) / 100 + w.rand.nextInt(2)) / 2;
		e.tresor += e.recette;
		e.vecus.clear();
		if (e.fete < jour(w))
			e.decrets.remove(Decret.FETE);
		e.vecus.addAll(e.decrets);
		StringBuilder t = new StringBuilder();
		if (e.recette > 0)
			t.append("Impôt : ").append(Territoires.montant(e.recette)).append(". ");
		for (int i = 0; i < e.promus.size() && i < 3; i++)
			t.append(e.promus.get(i)).append(". ");
		if (e.promus.size() > 3)
			t.append("Et ").append(e.promus.size() - 3).append(" de plus montent de rang. ");
		if (!e.dechus.isEmpty())
			t.append(TextFormatting.RED).append(String.join(", ", e.dechus)).append(e.dechus.size() > 1 ? " perdent leur rang." : " perd son rang.");
		e.promus.clear();
		e.dechus.clear();
		ServerPlayerEntity p = s.getPlayerList().getPlayerByUUID(c.proprietaire);
		if (p != null && t.length() > 0)
			p.sendMessage(new StringTextComponent(TextFormatting.GOLD + "✦ " + TextFormatting.YELLOW + t.toString().trim()), p.getUniqueID());
	}

	/** Le bonheur de la cite : la moyenne des morals. */
	public static int bonheur(Territoires.Cite c) {
		float n = 0;
		for (Habitant h : c.habitants)
			n += h.moral;
		return c.habitants.isEmpty() ? 0 : Math.round(n / c.habitants.size());
	}

	/** Ce qui manque au plus de monde, pour le bras droit ; null si tout va bien. */
	static String conseil(Territoires.Cite c) {
		int[] n = new int[Besoin.values().length];
		for (Habitant h : c.habitants)
			for (int i = 0; i < n.length; i++)
				n[i] += h.manques >> i & 1;
		int m = Besoin.METIER.ordinal(); // le lit et le repas ont deja leur conseil
		for (int i = m; i < n.length; i++)
			if (n[i] > n[m])
				m = i;
		if (n[m] > 0 && m == Besoin.VARIETE.ordinal() && c.registre.eco.table != null) {
			int voulu = 0;
			for (Habitant h : c.habitants)
				if ((h.manques >> m & 1) != 0)
					voulu = Math.max(voulu, Aliment.sortes(Rang.de(h.rang), c.niveau));
			List<String> manque = new ArrayList<>();
			int la = 0;
			for (Aliment a : Aliment.values())
				if (c.registre.eco.table[a.ordinal()] > 0)
					la++;
				else if (manque.size() < 2)
					manque.add(a.titre);
			return "il faut " + voulu + " sortes de nourriture, tu en as " + la + ". Ajoute par exemple : " + String.join(", ", manque) + ".";
		}
		if (n[m] > 0)
			return (n[m] > 1 ? n[m] + " habitants veulent " : "quelqu'un veut ") + Besoin.values()[m].titre + " : " + Besoin.values()[m].conseil;
		if (c.habitants.size() > 2 && bonheur(c) < 40)
			return c.registre.eco.impot == Impot.LOURD ? "la cité est triste : baisse l'impôt." : "la cité est triste : signe une fête dans « Cité ».";
		return null;
	}

	static void resume(CompoundNBT t, Territoires.Cite c) {
		CompoundNBT x = new CompoundNBT();
		c.registre.eco.ecrire(x);
		x.putInt("bonheur", bonheur(c));
		if (c.registre.eco.table != null)
			x.putIntArray("table", c.registre.eco.table);
		t.put("eco", x);
	}

	// ---------------------------------------------------------------- les effets

	/** Chaque seconde : les feux d'artifice de la fete. */
	static void seconde(ServerWorld w, Territoires.Cite c) {
		if (!fete(w, c) || w.getDayTime() % 24000 < 12500 || w.rand.nextInt(3) != 0)
			return;
		int x = c.pos.getX() + w.rand.nextInt(25) - 12, z = c.pos.getZ() + w.rand.nextInt(25) - 12;
		if (!w.isBlockLoaded(new BlockPos(x, 64, z)))
			return;
		ItemStack s = new ItemStack(Items.FIREWORK_ROCKET);
		CompoundNBT f = s.getOrCreateChildTag("Fireworks"), e = new CompoundNBT();
		f.putByte("Flight", (byte) 2);
		e.putByte("Type", (byte) w.rand.nextInt(3));
		e.putBoolean("Trail", w.rand.nextBoolean());
		e.putBoolean("Flicker", true);
		e.putIntArray("Colors", new int[]{DyeColor.byId(w.rand.nextInt(15)).getFireworkColor(), DyeColor.YELLOW.getFireworkColor()});
		net.minecraft.nbt.ListNBT l = new net.minecraft.nbt.ListNBT();
		l.add(e);
		f.put("Explosions", l);
		w.addEntity(new FireworkRocketEntity(w, x + 0.5, w.getHeight(net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING, x, z) + 1, z + 0.5, s));
	}

	/** Portes fermees : les monstres n'apparaissent plus dans le territoire. */
	@SubscribeEvent
	public static void apparition(LivingSpawnEvent.CheckSpawn e) {
		if (e.getSpawnReason() != SpawnReason.NATURAL && e.getSpawnReason() != SpawnReason.PATROL || !(e.getEntityLiving() instanceof IMob) || !(e.getWorld() instanceof ServerWorld))
			return;
		Territoires.Cite c = Territoires.citeA((World) e.getWorld(), new BlockPos(e.getX(), e.getY(), e.getZ()));
		if (c != null && c.registre.eco.actif(Decret.PORTES))
			e.setResult(Event.Result.DENY);
	}
}
