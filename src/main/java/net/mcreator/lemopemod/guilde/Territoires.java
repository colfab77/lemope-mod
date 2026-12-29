package net.mcreator.lemopemod.guilde;

import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.storage.WorldSavedData;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;

import net.mcreator.lemopemod.village.PlanJoueur;
import net.mcreator.lemopemod.village.Modele;
import net.mcreator.lemopemod.village.Habitant;
import net.mcreator.lemopemod.village.Chantiers;
import net.mcreator.lemopemod.village.Chantier;
import net.mcreator.lemopemod.village.Batiment;
import net.mcreator.lemopemod.portail.PortailArcanum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Les cites des joueurs et leur territoire (un carre autour de l'hotel de ville, qui grandit a chaque age).
 * - Une seule cite par joueur, dans Arcanum Mortem.
 * - Dans le territoire, seuls le proprietaire (et les ops) peuvent casser ou poser des blocs.
 * - Agrandir la cite coute des pieces de la guilde et fait passer a l'age suivant.
 */
@Mod.EventBusSubscriber
public final class Territoires {
	public static final String[] AGES = {"Fondation", "Village", "Bourg", "Ville", "Royaume", "Empire"};
	/** Demi-cote du territoire a chaque niveau (en blocs, autour de l'hotel de ville). */
	public static final int[] RAYONS = {32, 48, 64, 80, 96, 128};
	/** Cout pour passer au niveau suivant, en pieces de cuivre (1 argent = 10, 1 or = 100, 1 mithril = 1000). */
	public static final int[] COUTS = {0, 100, 500, 2000, 6000, 20000};
	private static final int[] VALEURS = {1, 10, 100, 1000};
	/** Ecart minimum entre deux territoires. */
	private static final int MARGE = 16;

	private Territoires() {
	}

	// ---------------------------------------------------------------- donnees

	public static class Cite {
		public UUID proprietaire;
		public String nomProprietaire = "";
		public String dim = "";
		public BlockPos pos = BlockPos.ZERO;
		public int niveau = 1;
		/** Les batiments poses depuis la vue du dessus, et le stock de materiaux des chantiers (en demi-unites, voir village/Modele). */
		public final List<Chantier> chantiers = new ArrayList<>();
		public final int[] stock = new int[Modele.FAMILLES];
		/** Les constructions copiees par le joueur, et les objets exacts deja fournis pour elles (identifiant : nombre). */
		public final List<PlanJoueur> plans = new ArrayList<>();
		public final Map<String, Integer> reserve = new java.util.TreeMap<>();

		/** Ceux qui vivent la (voir village/Habitants), et le temps avant la prochaine arrivee. */
		public final List<Habitant> habitants = new ArrayList<>();
		public int prochain = 1200;
		/** Champs, enclos, production et soucis de la cite (voir village/Metiers). */
		public final net.mcreator.lemopemod.village.Metiers.Registre registre = new net.mcreator.lemopemod.village.Metiers.Registre();

		public int rayon() {
			return RAYONS[Math.max(0, Math.min(RAYONS.length - 1, niveau - 1))];
		}

		public String age() {
			return AGES[Math.max(0, Math.min(AGES.length - 1, niveau - 1))];
		}

		public String nom() {
			return "Cité de " + nomProprietaire;
		}

		public boolean contient(String d, BlockPos p, int marge) {
			int r = rayon() + marge;
			return dim.equals(d) && Math.abs(p.getX() - pos.getX()) <= r && Math.abs(p.getZ() - pos.getZ()) <= r;
		}

		CompoundNBT ecrire() {
			CompoundNBT t = new CompoundNBT();
			t.putUniqueId("proprio", proprietaire);
			t.putString("nomProprio", nomProprietaire);
			t.putString("dim", dim);
			t.putInt("x", pos.getX());
			t.putInt("y", pos.getY());
			t.putInt("z", pos.getZ());
			t.putInt("niveau", niveau);
			ecrireVillage(t);
			return t;
		}

		void ecrireVillage(CompoundNBT t) {
			ListNBT l = new ListNBT();
			for (Chantier ch : chantiers)
				l.add(ch.ecrireTout());
			t.put("chantiers", l);
			t.putIntArray("stock", stock);
			ListNBT p = new ListNBT();
			for (PlanJoueur pl : plans)
				p.add(pl.ecrire());
			t.put("plans", p);
			CompoundNBT r = new CompoundNBT();
			reserve.forEach(r::putInt);
			t.put("reserve", r);
			ListNBT g = new ListNBT();
			for (Habitant h : habitants)
				g.add(h.ecrire());
			t.put("habitants", g);
			t.putInt("prochain", prochain);
			CompoundNBT g2 = new CompoundNBT();
			registre.ecrire(g2);
			t.put("registre", g2);
		}

		void lireVillage(CompoundNBT t) {
			ListNBT p = t.getList("plans", 10);
			for (int i = 0; i < p.size(); i++) {
				PlanJoueur pl = PlanJoueur.lire(p.getCompound(i));
				if (pl != null)
					plans.add(pl);
			}
			CompoundNBT r = t.getCompound("reserve");
			for (String k : r.keySet())
				reserve.put(k, r.getInt(k));
			ListNBT l = t.getList("chantiers", 10);
			for (int i = 0; i < l.size(); i++) {
				Chantier ch = Chantier.lire(l.getCompound(i), plans);
				if (ch != null)
					chantiers.add(ch);
			}
			ListNBT g = t.getList("habitants", 10);
			for (int i = 0; i < g.size(); i++)
				habitants.add(Habitant.lire(g.getCompound(i)));
			if (t.contains("prochain"))
				prochain = t.getInt("prochain");
			registre.lire(t.getCompound("registre"));
			int[] st = t.getIntArray("stock");
			System.arraycopy(st, 0, stock, 0, Math.min(st.length, stock.length));
		}

		static Cite lire(CompoundNBT t) {
			Cite c = new Cite();
			c.proprietaire = t.getUniqueId("proprio");
			c.nomProprietaire = t.getString("nomProprio");
			c.dim = t.getString("dim");
			c.pos = new BlockPos(t.getInt("x"), t.getInt("y"), t.getInt("z"));
			c.niveau = Math.max(1, t.getInt("niveau"));
			c.lireVillage(t);
			return c;
		}
	}

	public static class Donnees extends WorldSavedData {
		static final String NOM = "lemope_cites";
		final List<Cite> cites = new ArrayList<>();
		/** Le village des cites dont l'hotel de ville a ete casse : il revient si le joueur le repose au meme endroit ou a cote. */
		CompoundNBT anciens = new CompoundNBT();

		public Donnees() {
			super(NOM);
		}

		@Override
		public void read(CompoundNBT nbt) {
			cites.clear();
			ListNBT l = nbt.getList("cites", 10);
			for (int i = 0; i < l.size(); i++)
				cites.add(Cite.lire(l.getCompound(i)));
			anciens = nbt.getCompound("anciens");
		}

		@Override
		public CompoundNBT write(CompoundNBT nbt) {
			ListNBT l = new ListNBT();
			for (Cite c : cites)
				l.add(c.ecrire());
			nbt.put("cites", l);
			nbt.put("anciens", anciens);
			return nbt;
		}
	}

	private static Donnees donnees(MinecraftServer s) {
		return s.getWorld(World.OVERWORLD).getSavedData().getOrCreate(Donnees::new, Donnees.NOM);
	}

	/** Toutes les cites (pour les chantiers). */
	public static List<Cite> cites(MinecraftServer s) {
		return donnees(s).cites;
	}

	/** A appeler apres avoir change une cite, pour qu'elle soit sauvegardee. */
	public static void garder(MinecraftServer s) {
		donnees(s).markDirty();
	}

	private static String dimDe(World w) {
		return w.getDimensionKey().getLocation().toString();
	}

	/** La cite dont le territoire contient cette position, ou null. */
	public static Cite citeA(World w, BlockPos p) {
		if (w.isRemote() || w.getServer() == null)
			return null;
		String d = dimDe(w);
		for (Cite c : donnees(w.getServer()).cites)
			if (c.contient(d, p, 0))
				return c;
		return null;
	}

	public static Cite citeDe(MinecraftServer s, UUID joueur) {
		for (Cite c : donnees(s).cites)
			if (c.proprietaire.equals(joueur))
				return c;
		return null;
	}

	private static Cite citeDuBloc(World w, BlockPos pos) {
		String d = dimDe(w);
		for (Cite c : donnees(w.getServer()).cites)
			if (c.dim.equals(d) && c.pos.equals(pos))
				return c;
		return null;
	}

	/** Un autre territoire empeche-t-il une cite de ce rayon a cet endroit ? */
	private static Cite gene(MinecraftServer s, String dim, BlockPos pos, int rayon, Cite sauf) {
		for (Cite c : donnees(s).cites) {
			if (c == sauf || !c.dim.equals(dim))
				continue;
			int ecart = c.rayon() + rayon + MARGE;
			if (Math.abs(c.pos.getX() - pos.getX()) <= ecart && Math.abs(c.pos.getZ() - pos.getZ()) <= ecart)
				return c;
		}
		return null;
	}

	/** Raison qui empeche de fonder une cite ici, ou null si c'est possible. */
	private static String refus(ServerPlayerEntity p, World w, BlockPos pos) {
		if (w.getDimensionKey() != PortailArcanum.ARCANUM && !p.isCreative())
			return "L'hôtel de ville se pose seulement dans Arcanum Mortem.";
		if (citeDe(p.getServer(), p.getUniqueID()) != null)
			return "Tu as déjà une cité. Casse son hôtel de ville pour la déplacer.";
		Cite g = gene(p.getServer(), dimDe(w), pos, RAYONS[0], null);
		if (g != null)
			return "Trop près de la " + g.nom() + ".";
		return null;
	}

	private static Cite fonder(ServerPlayerEntity p, World w, BlockPos pos) {
		Cite c = new Cite();
		c.proprietaire = p.getUniqueID();
		c.nomProprietaire = p.getGameProfile().getName();
		c.dim = dimDe(w);
		c.pos = pos.toImmutable();
		Donnees d = donnees(p.getServer());
		String cle = c.proprietaire.toString();
		if (d.anciens.contains(cle)) {
			CompoundNBT t = d.anciens.getCompound(cle);
			c.lireVillage(t);
			// ce qui est hors du nouveau territoire est oublie, et l'hotel de ville ne tient qu'autour du meme bloc
			List<Chantier> avant = new ArrayList<>(c.chantiers);
			c.chantiers.removeIf(ch -> !t.getString("dim").equals(c.dim) || !c.contient(c.dim, ch.coin, 0)
					|| !c.contient(c.dim, ch.coin.add(ch.largeur() - 1, 0, ch.profondeur() - 1), 0)
					|| (ch.bat == Batiment.HOTEL_DE_VILLE ? !Chantier.coinHotel(c.pos, ch.tour).equals(ch.coin) : ch.couvre(pos.getX(), pos.getZ())));
			avant.removeAll(c.chantiers);
			if (w instanceof ServerWorld)
				for (Chantier ch : avant)
					Chantiers.rendreGarde((ServerWorld) w, ch, pos);
			d.anciens.remove(cle);
		}
		d.cites.add(c);
		d.markDirty();
		p.sendMessage(new StringTextComponent(TextFormatting.GOLD + "✦ Tu fondes ta cité ! " + TextFormatting.YELLOW + "Âge de la Fondation, territoire de "
				+ (c.rayon() * 2 + 1) + " × " + (c.rayon() * 2 + 1) + " blocs."), p.getUniqueID());
		p.sendMessage(new StringTextComponent(TextFormatting.GRAY + "Personne d'autre ne peut y casser ni y poser de blocs. Clic droit sur l'hôtel de ville : ta cité."),
				p.getUniqueID());
		w.playSound(null, pos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.BLOCKS, 1f, 1f);
		if (w instanceof ServerWorld) {
			VeloriaEntity.accueillir((ServerWorld) w, pos);
			p.sendMessage(new StringTextComponent(TextFormatting.GOLD + "Véloria : " + TextFormatting.WHITE
					+ "Bienvenue chez toi ! Je tiendrai ta cité. Viens me parler quand tu veux."), p.getUniqueID());
		}
		montrer(p);
		return c;
	}

	public static void retirer(ServerWorld w, BlockPos pos) {
		Cite c = citeDuBloc(w, pos);
		if (c == null)
			return;
		Donnees d = donnees(w.getServer());
		d.cites.remove(c);
		net.mcreator.lemopemod.world.ZonesSansMonstres.retirer(w, c.pos);
		CompoundNBT village = new CompoundNBT();
		village.putString("dim", c.dim);
		c.ecrireVillage(village);
		d.anciens.put(c.proprietaire.toString(), village);
		d.markDirty();
		ServerPlayerEntity p = w.getServer().getPlayerList().getPlayerByUUID(c.proprietaire);
		if (p != null)
			p.sendMessage(new StringTextComponent(TextFormatting.RED + "L'hôtel de ville est détruit : ta cité n'a plus de territoire."), p.getUniqueID());
	}

	// ---------------------------------------------------------------- fenetre de la cite

	public static void ouvrir(ServerPlayerEntity p, BlockPos pos) {
		Cite c = citeDuBloc(p.world, pos);
		if (c == null) {
			// bloc pose sans passer par la main du joueur (commande) : on fonde la cite maintenant
			String r = refus(p, p.world, pos);
			if (r != null) {
				p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + r), true);
				return;
			}
			c = fonder(p, p.world, pos);
		} else if (p.world instanceof ServerWorld)
			VeloriaEntity.accueillir((ServerWorld) p.world, pos); // revient si elle a disparu
		CompoundNBT t = new CompoundNBT();
		t.putString("nom", c.nom());
		t.putString("proprio", c.nomProprietaire);
		t.putBoolean("moi", c.proprietaire.equals(p.getUniqueID()));
		t.putInt("niveau", c.niveau);
		t.putString("age", c.age());
		t.putInt("rayon", c.rayon());
		t.putInt("niveauMax", AGES.length);
		if (c.niveau < AGES.length) {
			t.putString("ageSuivant", AGES[c.niveau]);
			t.putInt("rayonSuivant", RAYONS[c.niveau]);
			t.putInt("cout", COUTS[c.niveau]);
		}
		t.putInt("bourse", bourse(p));
		t.putLong("pos", pos.toLong());
		GuildeReseau.envoyer(p, GuildeReseau.CITE, t);
	}

	/** Valeur des pieces du joueur, en pieces de cuivre. */
	public static int bourse(PlayerEntity p) {
		int v = 0;
		for (ItemStack s : p.inventory.mainInventory)
			if (s.getItem() instanceof PieceItem)
				v += s.getCount() * VALEURS[((PieceItem) s.getItem()).metal];
		return v;
	}

	/** Paie un montant (en cuivre) avec les pieces du joueur et lui rend la monnaie. */
	public static boolean payer(PlayerEntity p, int montant) {
		int total = bourse(p);
		if (total < montant)
			return false;
		for (ItemStack s : p.inventory.mainInventory)
			if (s.getItem() instanceof PieceItem)
				s.setCount(0);
		donner(p, total - montant);
		return true;
	}

	/** Donne un montant (en cuivre) avec les plus grosses pieces. */
	public static void donner(PlayerEntity p, int reste) {
		for (int m = 3; m >= 0; m--) {
			int n = reste / VALEURS[m];
			reste -= n * VALEURS[m];
			while (n > 0) {
				int pile = Math.min(64, n);
				ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(GuildeModule.pieces[m], pile));
				n -= pile;
			}
		}
	}

	/** Ecrit un montant en cuivre avec les plus grosses pieces : « 2 or 5 argent ». */
	public static String montant(int cuivre) {
		String[] noms = {"cuivre", "argent", "or", "mithril"};
		StringBuilder sb = new StringBuilder();
		for (int m = 3; m >= 0; m--) {
			int n = cuivre / VALEURS[m];
			cuivre -= n * VALEURS[m];
			if (n > 0)
				sb.append(sb.length() > 0 ? " " : "").append(n).append(" ").append(noms[m]);
		}
		return sb.length() == 0 ? "0" : sb.toString();
	}

	public static void action(ServerPlayerEntity p, int action, BlockPos pos) {
		if (p.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 10 * 10)
			return;
		Cite c = citeDuBloc(p.world, pos);
		if (c == null)
			return;
		if (action == GuildeReseau.LIMITES) {
			montrer(p);
			return;
		}
		if (action != GuildeReseau.AGRANDIR || !c.proprietaire.equals(p.getUniqueID()) || c.niveau >= AGES.length)
			return;
		Cite g = gene(p.getServer(), c.dim, c.pos, RAYONS[c.niveau], c);
		if (g != null) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Impossible de s'agrandir : la " + g.nom() + " est trop proche."), true);
			return;
		}
		if (!payer(p, COUTS[c.niveau])) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Il te faut " + montant(COUTS[c.niveau]) + " en pièces de la guilde."), true);
			return;
		}
		c.niveau++;
		donnees(p.getServer()).markDirty();
		p.sendMessage(new StringTextComponent(TextFormatting.GOLD + "✦ Ta cité entre dans l'âge : " + TextFormatting.YELLOW + c.age() + TextFormatting.GOLD
				+ ". Territoire de " + (c.rayon() * 2 + 1) + " × " + (c.rayon() * 2 + 1) + " blocs. ✦"), p.getUniqueID());
		p.world.playSound(null, pos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.BLOCKS, 1f, 1.1f);
		((ServerWorld) p.world).spawnParticle(ParticleTypes.TOTEM_OF_UNDYING, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 80, 0.5, 1, 0.5, 0.4);
		montrer(p);
		ouvrir(p, pos);
	}

	// ---------------------------------------------------------------- frontieres visibles

	private static final Map<UUID, Long> MONTRER = new HashMap<>();
	private static final Map<UUID, BlockPos> DERNIERE = new HashMap<>();

	public static void montrer(ServerPlayerEntity p) {
		MONTRER.put(p.getUniqueID(), p.world.getGameTime() + 600);
	}

	private static void dessinerFrontiere(ServerPlayerEntity p, Cite c) {
		ServerWorld w = p.getServerWorld();
		int r = c.rayon();
		int x0 = c.pos.getX() - r, x1 = c.pos.getX() + r + 1, z0 = c.pos.getZ() - r, z1 = c.pos.getZ() + r + 1;
		RedstoneParticleData or = new RedstoneParticleData(1f, 0.82f, 0.25f, 1.6f);
		double y = p.getPosY() + 0.3;
		for (int i = 0; i <= 2 * r + 1; i += 2) {
			double[][] pts = {{x0 + i, z0}, {x0 + i, z1}, {x0, z0 + i}, {x1, z0 + i}};
			for (double[] q : pts) {
				double dx = q[0] - p.getPosX(), dz = q[1] - p.getPosZ();
				if (dx * dx + dz * dz > 56 * 56)
					continue;
				w.spawnParticle(p, or, true, q[0], y, q[1], 1, 0, 0.6, 0, 0);
				w.spawnParticle(p, or, true, q[0], y + 1.2, q[1], 1, 0, 0.6, 0, 0);
			}
		}
	}

	// ---------------------------------------------------------------- evenements

	/** Poser l'hotel de ville fonde la cite (ou le refuse). Poser ailleurs dans un territoire : seulement le proprietaire. */
	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onPoser(BlockEvent.EntityPlaceEvent e) {
		if (e.isCanceled() || !(e.getWorld() instanceof World) || ((World) e.getWorld()).isRemote())
			return;
		World w = (World) e.getWorld();
		Entity en = e.getEntity();
		if (e.getPlacedBlock().getBlock() instanceof HotelDeVilleBlock) {
			if (!(en instanceof ServerPlayerEntity)) {
				e.setCanceled(true);
				return;
			}
			ServerPlayerEntity p = (ServerPlayerEntity) en;
			String r = refus(p, w, e.getPos());
			if (r != null) {
				e.setCanceled(true);
				p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + r), true);
				return;
			}
			fonder(p, w, e.getPos());
			return;
		}
		if (en instanceof ServerPlayerEntity && interdit((ServerPlayerEntity) en, w, e.getPos()))
			e.setCanceled(true);
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onCasser(BlockEvent.BreakEvent e) {
		if (e.isCanceled() || !(e.getWorld() instanceof World) || !(e.getPlayer() instanceof ServerPlayerEntity))
			return;
		if (interdit((ServerPlayerEntity) e.getPlayer(), (World) e.getWorld(), e.getPos()))
			e.setCanceled(true);
	}

	/** Vrai si cet endroit est le territoire d'un autre joueur (sans message : pour les outils qui changent beaucoup de blocs). */
	public static boolean chezUnAutre(PlayerEntity p, World w, BlockPos pos) {
		Cite c = citeA(w, pos);
		return c != null && !c.proprietaire.equals(p.getUniqueID()) && !p.hasPermissionLevel(2);
	}

	private static boolean interdit(ServerPlayerEntity p, World w, BlockPos pos) {
		Cite c = citeA(w, pos);
		if (c == null || c.proprietaire.equals(p.getUniqueID()) || p.hasPermissionLevel(2))
			return false;
		p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Ici, c'est la " + c.nom() + "."), true);
		return true;
	}

	/** Messages quand on entre ou sort d'un territoire, et frontieres dorees quand on les demande. */
	@SubscribeEvent
	public static void onTick(TickEvent.PlayerTickEvent e) {
		if (e.phase != TickEvent.Phase.END || e.player.world.isRemote() || !(e.player instanceof ServerPlayerEntity) || e.player.ticksExisted % 10 != 0)
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) e.player;
		Cite c = citeA(p.world, p.getPosition());
		Long jusqua = MONTRER.get(p.getUniqueID());
		if (jusqua != null) {
			if (p.world.getGameTime() > jusqua)
				MONTRER.remove(p.getUniqueID());
			else {
				Cite m = c != null ? c : citeDe(p.getServer(), p.getUniqueID());
				if (m != null && m.dim.equals(dimDe(p.world)))
					dessinerFrontiere(p, m);
			}
		}
		if (p.ticksExisted % 20 != 0)
			return;
		BlockPos avant = DERNIERE.get(p.getUniqueID());
		BlockPos maintenant = c == null ? null : c.pos;
		if (avant == null ? maintenant == null : avant.equals(maintenant))
			return;
		if (maintenant == null) {
			DERNIERE.remove(p.getUniqueID());
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Tu quittes le territoire de la cité."), true);
		} else {
			DERNIERE.put(p.getUniqueID(), maintenant);
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "⚑ " + c.nom() + TextFormatting.GRAY + " — âge : " + c.age()), true);
		}
	}
}
