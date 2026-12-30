package net.mcreator.lemopemod.village;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.IFormattableTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Direction;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.TargetBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.CarpetBlock;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.village.Habitant.Caractere;
import net.mcreator.lemopemod.village.Aventurier.Classe;
import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.GuildeReseau;

import java.util.Set;
import java.util.Random;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Iterator;
import java.util.HashSet;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * La taverne et la maison de guilde d'une cite. Des voyageurs s'arretent a la taverne ; le joueur en engage, les loge a la guilde, forme des
 * equipes et les envoie en mission. Une mission dure un temps du monde : elle avance meme quand le joueur est loin de sa cite.
 */
public final class Aventures {
	/** Il faut tant de reputation pour voir des missions de ce rang (F, E, D...). */
	private static final int[] REPUTATION = {0, 12, 40, 100, 200, 380, 650};
	private static final int[] LITS = {3, 4, 6, 8, 10};
	private static final int SEJOUR = 3, RAPPORTS = 10;
	private static final Map<String, List<BlockPos>> PLACES = new HashMap<>();
	private static final Random HASARD = new Random();

	/** Ceux qui sont de passage a la taverne : pas encore de la cite. */
	public final List<Habitant> voyageurs = new ArrayList<>();
	public final List<Mission> offres = new ArrayList<>(), encours = new ArrayList<>();
	/** Les derniers rapports : { titre, texte, resultat }, le plus recent d'abord. */
	private final List<CompoundNBT> rapports = new ArrayList<>();
	/** Le butin qui attend de la place dans les coffres. */
	private final List<ItemStack> butin = new ArrayList<>();
	public int reputation, reussies, ratees;
	private int numero;
	private long jour = -1;

	// ---------------------------------------------------------------- sauvegarde

	void ecrire(CompoundNBT r) {
		CompoundNBT t = new CompoundNBT();
		t.put("voyageurs", gens(voyageurs));
		t.put("offres", missions(offres));
		t.put("encours", missions(encours));
		ListNBT l = new ListNBT(), b = new ListNBT();
		l.addAll(rapports);
		for (ItemStack s : butin)
			b.add(s.write(new CompoundNBT()));
		t.put("rapports", l);
		t.put("butin", b);
		t.putInt("reputation", reputation);
		t.putInt("reussies", reussies);
		t.putInt("ratees", ratees);
		t.putInt("numero", numero);
		t.putLong("jour", jour);
		r.put("aventures", t);
	}

	void lire(CompoundNBT r) {
		if (!r.contains("aventures"))
			return;
		CompoundNBT t = r.getCompound("aventures");
		for (int i = 0; i < t.getList("voyageurs", 10).size(); i++) {
			Habitant h = Habitant.lire(t.getList("voyageurs", 10).getCompound(i));
			if (h.aventure != null)
				voyageurs.add(h);
		}
		for (int i = 0; i < t.getList("offres", 10).size(); i++)
			offres.add(Mission.lire(t.getList("offres", 10).getCompound(i)));
		for (int i = 0; i < t.getList("encours", 10).size(); i++)
			encours.add(Mission.lire(t.getList("encours", 10).getCompound(i)));
		for (int i = 0; i < t.getList("rapports", 10).size(); i++)
			rapports.add(t.getList("rapports", 10).getCompound(i));
		for (int i = 0; i < t.getList("butin", 10).size(); i++) {
			ItemStack s = ItemStack.read(t.getList("butin", 10).getCompound(i));
			if (!s.isEmpty())
				butin.add(s);
		}
		reputation = t.getInt("reputation");
		reussies = t.getInt("reussies");
		ratees = t.getInt("ratees");
		numero = t.getInt("numero");
		jour = t.getLong("jour");
	}

	private static ListNBT gens(List<Habitant> l) {
		ListNBT n = new ListNBT();
		for (Habitant h : l)
			n.add(h.ecrire());
		return n;
	}

	private static ListNBT missions(List<Mission> l) {
		ListNBT n = new ListNBT();
		for (Mission m : l)
			n.add(m.ecrire());
		return n;
	}

	// ---------------------------------------------------------------- petites questions

	/** Combien d'aventuriers une maison de guilde peut loger. */
	public static int lits(int niveau) {
		return LITS[Math.max(1, Math.min(LITS.length, niveau)) - 1];
	}

	/** Le nombre de voyageurs en meme temps a la taverne. */
	static int chambres(int niveau) {
		return Math.min(5, 1 + niveau);
	}

	static int lits(Territoires.Cite c) {
		Chantier g = Habitants.trouver(c, Batiment.GUILDE);
		return g == null ? 0 : lits(g.niveauUtile());
	}

	static List<Habitant> equipe(Territoires.Cite c) {
		List<Habitant> l = new ArrayList<>();
		for (Habitant h : c.habitants)
			if (h.aventure != null)
				l.add(h);
		return l;
	}

	/** Les habitants qui logent dans les maisons. */
	static int civils(Territoires.Cite c) {
		return c.habitants.size() - equipe(c).size();
	}

	/** Le rang le plus haut des missions proposees : la reputation, sans depasser ce que permet le batiment. */
	private int rangMax(int niveau) {
		int d = 0;
		while (d + 1 < REPUTATION.length && reputation >= REPUTATION[d + 1])
			d++;
		return Math.min(d, niveau + 1);
	}

	/** Est-il en mission ? Il n'a alors ni faim ni sommeil. */
	static boolean loin(Habitant h) {
		if (h.aventure == null || h.aventure.mission == 0)
			return false;
		h.aMange = h.aDormi = true;
		return true;
	}

	/** La place de Veloria, dans la maison de guilde. */
	public static BlockPos accueil(ServerWorld w, Chantier ch) {
		return place(w, ch, false, new Random());
	}

	/** Un endroit libre pres d'une chaise ou d'une cible du rez-de-chaussee ; devant la porte s'il n'y en a pas. */
	static BlockPos place(ServerWorld w, Chantier ch, boolean cible, Random r) {
		Modele m = Modele.de(ch.bat, ch.niveauUtile());
		if (m == null)
			return ch.devant();
		List<BlockPos> l = PLACES.computeIfAbsent(ch.bat.id + ch.niveauUtile() + cible, k -> {
			Map<BlockPos, BlockState> b = new HashMap<>();
			for (Modele.Bloc x : m.blocs)
				if (x.etat.getMaterial() != Material.AIR)
					b.put(x.p, x.etat);
			Set<BlockPos> s = new HashSet<>();
			for (Map.Entry<BlockPos, BlockState> x : b.entrySet())
				if (cible ? x.getValue().getBlock() instanceof TargetBlock : x.getValue().getBlock() instanceof StairsBlock && x.getKey().getY() == 1)
					for (Direction d : Direction.Plane.HORIZONTAL) {
						BlockPos p = new BlockPos(x.getKey().getX(), 1, x.getKey().getZ()).offset(d);
						BlockState la = b.get(p), dessous = b.get(p.down());
						if ((la == null || la.getBlock() instanceof CarpetBlock) && !b.containsKey(p.up()) && (dessous == null ? cible : dessous.getMaterial().blocksMovement() && !(dessous.getBlock() instanceof StairsBlock)))
							s.add(p);
					}
			return new ArrayList<>(s);
		});
		for (int i = 0; i < 8 && !l.isEmpty(); i++) {
			BlockPos p = ch.monde(m, l.get(r.nextInt(l.size())));
			if (w.getBlockState(p).getCollisionShape(w, p).isEmpty() || w.getBlockState(p).getBlock() instanceof CarpetBlock)
				return p;
		}
		return ch.devant();
	}

	private static void dire(ServerWorld w, Territoires.Cite c, ITextComponent m) {
		ServerPlayerEntity p = w.getServer().getPlayerList().getPlayerByUUID(c.proprietaire);
		if (p != null)
			p.sendMessage(m, p.getUniqueID());
	}

	private static void dire(ServerWorld w, Territoires.Cite c, String m) {
		dire(w, c, new StringTextComponent(m));
	}

	private static String noms(List<Habitant> l) {
		StringBuilder s = new StringBuilder();
		for (int i = 0; i < l.size(); i++)
			s.append(i == 0 ? "" : i == l.size() - 1 ? " et " : ", ").append(l.get(i).nom);
		return s.toString();
	}

	// ---------------------------------------------------------------- la taverne

	/** Sert un plat : le trésor y gagne une piece. Vide s'il n'y a plus rien. */
	static ItemStack servir(ServerWorld w, Territoires.Cite c, Chantier taverne) {
		List<ItemStack> l = Metiers.prendre(w, taverne, Habitants::mangeable, 1);
		if (l.isEmpty())
			return ItemStack.EMPTY;
		c.registre.eco.tresor++;
		return l.get(0);
	}

	private void taverne(ServerWorld w, Territoires.Cite c, Chantier t, boolean matin) {
		if (matin)
			for (Iterator<Habitant> it = voyageurs.iterator(); it.hasNext();) {
				Habitant h = it.next();
				if (--h.aventure.jours <= 0) {
					it.remove(); // son corps s'en va tout seul
					dire(w, c, TextFormatting.GOLD + h.nom + TextFormatting.GRAY + " a repris la route.");
				}
			}
		if (t == null) {
			voyageurs.clear();
			return;
		}
		boolean tenue = c.habitants.stream().anyMatch(h -> h.poste == t.id);
		long heure = w.getDayTime() % 24000;
		// le premier arrive vite, puis environ un par jour
		if (tenue && heure < 11000 && voyageurs.size() < chambres(t.niveauUtile()) && HASARD.nextInt(numero == 0 && voyageurs.isEmpty() ? 20 : 500) == 0)
			arriver(w, c, t);
		for (Habitant h : voyageurs)
			Habitants.incarner(w, c, h);
	}

	/** Un voyageur arrive par la frontiere et va s'asseoir a la taverne. */
	public Habitant arriver(ServerWorld w, Territoires.Cite c, Chantier t) {
		BlockPos p = null;
		for (int i = 0; i < 16 && p == null; i++)
			p = Habitants.frontiere(w, c);
		if (p == null)
			return null;
		List<Habitant> tous = new ArrayList<>(c.habitants);
		tous.addAll(voyageurs);
		Habitant h = Habitant.nouveau(HASARD, tous, null);
		h.id += 100000; // un numero bien a part : il en recoit un vrai en s'installant
		int niveau = 1 + HASARD.nextInt(t.niveauUtile()) + (HASARD.nextInt(4) == 0 ? 1 : 0) + rangMax(9) / 2;
		h.aventure = Aventurier.nouveau(HASARD, Math.min(Aventurier.NIVEAU_MAX - 2, niveau));
		h.aventure.jours = SEJOUR;
		h.pos = p;
		numero++;
		voyageurs.add(h);
		Habitants.incarner(w, c, h);
		dire(w, c, TextFormatting.GOLD + "✦ " + h.nom + TextFormatting.YELLOW + " s'arrête à la taverne. " + TextFormatting.GRAY + "(" + h.aventure.classe.titre + ", niveau " + h.aventure.niveau + ")");
		return h;
	}

	// ---------------------------------------------------------------- la guilde

	private void afficher(int niveau) {
		offres.clear();
		int n = 3 + (niveau + 1) / 2;
		for (int i = 0; i < n; i++)
			offres.add(Mission.nouvelle(HASARD, ++numero, i == 0 ? 0 : rangMax(niveau)));
		offres.sort((a, b) -> a.difficulte - b.difficulte);
	}

	private void terminer(ServerWorld w, Territoires.Cite c, Mission m) {
		List<Habitant> l = new ArrayList<>();
		for (Habitant h : c.habitants)
			for (int id : m.equipe)
				if (h.id == id && h.aventure != null)
					l.add(h);
		if (l.isEmpty())
			return;
		int de = HASARD.nextInt(100);
		boolean reussi = de < m.chance, eclat = de < m.chance / 4, moitie = !reussi && de < m.chance + (100 - m.chance) / 2;
		boolean soin = Mission.a(l, Classe.SOIGNEUR);
		int argent = Math.round(m.paie() * (eclat ? 1.5F : reussi ? 1 : moitie ? 0.4F : 0));
		Map<Item, Integer> gagne = new LinkedHashMap<>();
		if (reussi || moitie)
			tirer(m, eclat ? 4 + m.difficulte / 2 : reussi ? 3 + m.difficulte / 2 : 1, gagne);
		int rep = eclat ? (m.difficulte + 1) * 4 : reussi ? (m.difficulte + 1) * 3 : moitie ? 1 : -(m.difficulte + 1);
		reputation = Math.max(0, reputation + rep);
		if (reussi)
			reussies++;
		else if (!moitie)
			ratees++;
		c.registre.eco.tresor += argent;
		List<Habitant> blesses = new ArrayList<>(), morts = new ArrayList<>(), montes = new ArrayList<>();
		long heure = w.getGameTime();
		BlockPos ici = null;
		for (int i = 0; i < 16 && ici == null; i++)
			ici = Habitants.frontiere(w, c);
		for (Habitant h : l) {
			Aventurier a = h.aventure;
			a.mission = 0;
			h.pos = ici != null ? ici : Metiers.poste(c, h) != null ? Metiers.poste(c, h).devant() : c.pos.up();
			h.activite = Habitant.Activite.PLACE;
			h.faim = Math.max(h.faim, 55);
			if (reussi)
				a.reussies++;
			if (a.apprendre(HASARD, (m.difficulte + 1) * (eclat ? 15 : reussi ? 11 : moitie ? 6 : 3)))
				montes.add(h);
			h.humeur(reussi ? 10 : moitie ? 2 : -12);
			float peine = (moitie ? 0.25F : reussi ? 0.04F : 0.6F) * (soin ? 0.5F : 1) * (h.caractere == Caractere.CRAINTIF ? 0.6F : 1);
			if (HASARD.nextFloat() >= peine)
				continue;
			if (!reussi && !moitie && m.mortelle() && HASARD.nextInt(100) < Math.max(2, 14 - a.stat(4)) * (soin ? 0.5F : 1))
				morts.add(h);
			else {
				blesses.add(h);
				a.repos = heure + 6000 + 3000 * m.difficulte;
			}
		}
		for (Habitant h : morts) {
			for (ItemStack s : new ItemStack[]{h.aventure.arme, h.aventure.armure})
				if (!s.isEmpty())
					butin.add(s); // les autres rapportent son equipement
			Habitants.mort(w, c, h, h.nom + " ne reviendra pas de sa mission « " + m.titre + " ».");
		}
		for (Map.Entry<Item, Integer> x : gagne.entrySet())
			for (int n = x.getValue(); n > 0; n -= 64)
				butin.add(new ItemStack(x.getKey(), Math.min(n, Math.min(64, new ItemStack(x.getKey()).getMaxStackSize()))));
		// le rapport
		String lieu = "« " + m.titre + " », " + m.lieu;
		StringBuilder t = new StringBuilder(noms(l)).append(eclat ? " : une réussite éclatante !" : reussi ? " : mission accomplie." : moitie ? " : à moitié réussi, il a fallu rentrer plus tôt." : " : échec, il a fallu fuir.");
		if (!blesses.isEmpty())
			t.append(" Blessure pour ").append(noms(blesses)).append(".");
		if (!morts.isEmpty())
			t.append(" La cité pleure ").append(noms(morts)).append(".");
		if (!montes.isEmpty())
			t.append(" Niveau de plus pour ").append(noms(montes)).append(".");
		CompoundNBT r = new CompoundNBT();
		r.putString("titre", m.rang() + " · " + m.titre + ", " + m.lieu);
		r.putString("texte", t.toString());
		r.putInt("argent", argent);
		r.putInt("reputation", rep);
		r.putByte("resultat", (byte) (eclat ? 3 : reussi ? 2 : moitie ? 1 : 0));
		ListNBT o = new ListNBT();
		gagne.forEach((i, n) -> {
			CompoundNBT x = new CompoundNBT();
			x.putString("id", String.valueOf(i.getRegistryName()));
			x.putInt("n", n);
			o.add(x);
		});
		r.put("butin", o);
		rapports.add(0, r);
		while (rapports.size() > RAPPORTS)
			rapports.remove(rapports.size() - 1);
		IFormattableTextComponent msg = new StringTextComponent((reussi ? TextFormatting.GREEN + "✦ " : moitie ? TextFormatting.YELLOW + "✦ " : TextFormatting.RED + "✦ ") + "Retour de mission " + lieu + ". " + TextFormatting.WHITE + t);
		if (argent > 0)
			msg.appendString(" Trésor : +" + Territoires.montant(argent) + ".");
		int k = 0;
		for (Map.Entry<Item, Integer> x : gagne.entrySet())
			msg.appendString(k++ == 0 ? " Butin : " : ", ").appendString(x.getValue() + " ").append(new ItemStack(x.getKey()).getDisplayName());
		dire(w, c, msg);
		w.playSound(null, c.pos, reussi ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : SoundEvents.BLOCK_BELL_USE, SoundCategory.NEUTRAL, 0.7F, 1);
	}

	/** Tire k lots dans ce que rapporte cette sorte de mission. */
	private static void tirer(Mission m, int k, Map<Item, Integer> gagne) {
		List<Integer> l = new ArrayList<>();
		for (int i = 0; i < m.type.butin.length; i += 4)
			if ((Integer) m.type.butin[i + 3] <= m.difficulte)
				l.add(i);
		for (; k > 0 && !l.isEmpty(); k--) {
			// les choses rares du rang sont un peu plus probables que les banales
			int i = l.remove(Math.max(HASARD.nextInt(l.size()), HASARD.nextInt(l.size())));
			Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation((String) m.type.butin[i]));
			int a = (Integer) m.type.butin[i + 1], b = (Integer) m.type.butin[i + 2], d = (Integer) m.type.butin[i + 3];
			if (it != null && it != Items.AIR)
				gagne.merge(it, Math.round((a + HASARD.nextInt(b - a + 1)) * (1 + 0.3F * (m.difficulte - d))), Integer::sum);
		}
	}

	/** Range le butin a la guilde, puis a l'entrepot ; ce qui ne rentre pas attend. */
	private void ranger(ServerWorld w, Territoires.Cite c, Chantier g) {
		for (Iterator<ItemStack> it = butin.iterator(); it.hasNext();) {
			ItemStack s = it.next();
			for (Chantier x : new Chantier[]{g, Habitants.trouver(c, Batiment.ENTREPOT)})
				if (x != null && !s.isEmpty() && Terrain.charge(w, x)) {
					ItemStack reste = Metiers.ranger(w, x, s.copy());
					s.setCount(reste.getCount());
				}
			if (s.isEmpty())
				it.remove();
		}
		if (!butin.isEmpty() && g != null)
			Metiers.souci(w, c, null, "Le butin des missions attend : les coffres de la guilde et de l'entrepôt sont pleins.", g.devant());
	}

	// ---------------------------------------------------------------- chaque seconde

	void seconde(ServerWorld w, Territoires.Cite c) {
		long j = Economie.jour(w);
		boolean matin = jour >= 0 && j > jour;
		jour = j;
		Chantier t = Habitants.trouver(c, Batiment.TAVERNE), g = Habitants.trouver(c, Batiment.GUILDE);
		if (t != null || !voyageurs.isEmpty())
			taverne(w, c, t, matin);
		if (g != null && (matin || offres.isEmpty()))
			afficher(g.niveauUtile());
		if (!encours.isEmpty() && w.isBlockLoaded(c.pos))
			for (Mission m : new ArrayList<>(encours))
				if (w.getGameTime() >= m.fin) {
					encours.remove(m);
					terminer(w, c, m);
					Territoires.garder(w.getServer());
				}
		if (!butin.isEmpty())
			ranger(w, c, g);
		for (Habitant h : c.habitants) // une mission oubliee ne garde personne
			if (h.aventure != null && h.aventure.mission != 0 && encours.stream().noneMatch(m -> m.id == h.aventure.mission))
				h.aventure.mission = 0;
	}

	/** Pour le bras droit ; null s'il n'y a rien a dire. */
	String conseil(ServerWorld w, Territoires.Cite c) {
		Chantier g = Habitants.trouver(c, Batiment.GUILDE);
		if (g == null)
			return null;
		List<Habitant> l = equipe(c);
		if (l.size() < lits(c) && !voyageurs.isEmpty() && c.registre.eco.tresor >= voyageurs.get(0).aventure.prix())
			return "engage " + voyageurs.get(0).nom + " à la taverne : il reste un lit à la guilde.";
		long libres = l.stream().filter(h -> h.aventure.mission == 0 && h.aventure.repos <= w.getGameTime()).count();
		return libres > 0 && !offres.isEmpty() ? "envoie une équipe en mission : clique sur la maison de guilde." : null;
	}

	// ---------------------------------------------------------------- la fenetre du joueur

	/** Vrai si la fenetre s'ouvre : seul le proprietaire de la cite decide. */
	public static boolean ouvrir(ServerPlayerEntity p, Territoires.Cite c, int page) {
		if (!p.getUniqueID().equals(c.proprietaire))
			return false;
		CompoundNBT t = new CompoundNBT();
		t.putString("op", "ouvrir");
		t.putInt("page", page);
		demande(p, p.getServerWorld(), c, t);
		return true;
	}

	static void demande(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, CompoundNBT t) {
		Aventures v = c.registre.aventures;
		String op = t.getString("op"), m = "";
		int n = t.getInt("n");
		switch (op) {
			case "engager" :
				m = v.engager(p, w, c, n);
				break;
			case "installer" :
				m = v.installer(w, c, n);
				break;
			case "renvoyer" :
				m = v.renvoyer(w, c, n);
				break;
			case "partir" :
				m = v.partir(w, c, n, t.getIntArray("equipe"));
				break;
			default :
		}
		if (!op.equals("voir") && !op.equals("ouvrir"))
			Territoires.garder(p.getServer());
		v.envoyer(p, w, c, m, op.equals("ouvrir"), t);
	}

	private Habitant voyageur(int id) {
		for (Habitant h : voyageurs)
			if (h.id == id)
				return h;
		return null;
	}

	/** Un voyageur devient quelqu'un de la cite. */
	private void adopter(Territoires.Cite c, Habitant h) {
		voyageurs.remove(h);
		h.id = 1;
		for (Habitant o : c.habitants)
			h.id = Math.max(h.id, o.id + 1);
		h.activite = Habitant.Activite.PLACE;
		h.jour = -1;
		c.habitants.add(h);
	}

	private String engager(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, int id) {
		Habitant h = voyageur(id);
		if (h == null)
			return "§cParti entre-temps.";
		if (Habitants.trouver(c, Batiment.GUILDE) == null)
			return "§cIl faut une maison de guilde pour loger des aventuriers.";
		if (equipe(c).size() >= lits(c))
			return "§cLa maison de guilde est pleine : agrandis-la.";
		int prix = h.aventure.prix(), tresor = Math.min(prix, c.registre.eco.tresor);
		if (prix > tresor && !Territoires.payer(p, prix - tresor))
			return "§cIl faut " + Territoires.montant(prix) + " (trésor de la cité, puis tes pièces).";
		c.registre.eco.tresor -= tresor;
		h.aventure.jours = 0;
		adopter(c, h);
		w.playSound(null, h.pos, SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.NEUTRAL, 0.6F, 1.2F);
		return "§a" + h.nom + " rejoint ta guilde !";
	}

	private String installer(ServerWorld w, Territoires.Cite c, int id) {
		Habitant h = voyageur(id);
		if (h == null)
			return "§cParti entre-temps.";
		if (civils(c) >= Habitants.lits(w, c).size())
			return "§cAucun lit libre dans les maisons.";
		h.aventure = null;
		adopter(c, h);
		return "§a" + h.nom + " s'installe dans ta cité, et cherchera un métier.";
	}

	private String renvoyer(ServerWorld w, Territoires.Cite c, int id) {
		for (Habitant h : equipe(c))
			if (h.id == id) {
				if (h.aventure.mission != 0)
					return "§cAttends son retour de mission.";
				for (ItemStack s : new ItemStack[]{h.aventure.arme, h.aventure.armure})
					if (!s.isEmpty())
						butin.add(s);
				c.habitants.remove(h);
				return "§e" + h.nom + " quitte la guilde. Son équipement reste ici.";
			}
		return "";
	}

	private String partir(ServerWorld w, Territoires.Cite c, int id, int[] ids) {
		Mission m = null;
		for (Mission x : offres)
			if (x.id == id)
				m = x;
		if (m == null)
			return "§cCette mission n'est plus affichée.";
		List<Habitant> l = new ArrayList<>();
		for (Habitant h : equipe(c))
			for (int i : ids)
				if (h.id == i && !l.contains(h))
					l.add(h);
		if (l.isEmpty())
			return "§cChoisis d'abord qui part.";
		if (l.size() > Mission.EQUIPE)
			return "§c" + Mission.EQUIPE + " au plus.";
		for (Habitant h : l)
			if (h.aventure.mission != 0 || h.aventure.repos > w.getGameTime())
				return "§c" + h.nom + " ne peut pas partir maintenant.";
		offres.remove(m);
		m.chance = m.chance(l);
		m.equipe = l.stream().mapToInt(h -> h.id).toArray();
		m.debut = w.getGameTime();
		m.fin = m.debut + m.duree();
		for (Habitant h : l)
			h.aventure.mission = m.id;
		encours.add(m);
		return "§a" + noms(l) + (l.size() > 1 ? " partent" : " part") + " pour " + m.duree() / 1200 + " min.";
	}

	private void envoyer(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, String message, boolean ouvre, CompoundNBT demande) {
		CompoundNBT t = new CompoundNBT();
		if (demande.contains("page"))
			t.putInt("page", demande.getInt("page"));
		Chantier ta = Habitants.trouver(c, Batiment.TAVERNE), g = Habitants.trouver(c, Batiment.GUILDE);
		t.putBoolean("ouvre", ouvre);
		t.putLong("hotel", c.pos.toLong());
		t.putString("message", message);
		t.putInt("taverne", ta == null ? 0 : ta.niveauUtile());
		t.putBoolean("tenue", ta != null && c.habitants.stream().anyMatch(h -> h.poste == ta.id));
		t.putInt("guilde", g == null ? 0 : g.niveauUtile());
		t.putInt("lits", lits(c));
		t.putBoolean("place", civils(c) < Habitants.lits(w, c).size());
		t.putInt("tresor", c.registre.eco.tresor);
		t.putInt("bourse", Territoires.bourse(p));
		t.putInt("reputation", reputation);
		int max = rangMax(g == null ? 1 : g.niveauUtile());
		t.putInt("prochain", max + 1 < REPUTATION.length ? REPUTATION[max + 1] : 0);
		t.putInt("rang", max);
		t.putInt("reussies", reussies);
		t.putInt("ratees", ratees);
		t.putLong("heure", w.getGameTime());
		t.put("voyageurs", gens(voyageurs));
		t.put("equipe", gens(equipe(c)));
		t.put("offres", missions(offres));
		t.put("encours", missions(encours));
		ListNBT l = new ListNBT();
		l.addAll(rapports);
		t.put("rapports", l);
		GuildeReseau.envoyer(p, GuildeReseau.AVENTURES, t);
	}
}
