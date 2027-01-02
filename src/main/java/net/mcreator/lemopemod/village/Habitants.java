package net.mcreator.lemopemod.village;

import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.tileentity.BarrelTileEntity;
import net.minecraft.state.properties.BedPart;
import net.minecraft.server.MinecraftServer;
import net.minecraft.potion.EffectType;
import net.minecraft.potion.EffectInstance;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.BlockState;
import net.minecraft.block.BedBlock;

import net.mcreator.lemopemod.stockage.CoffreBlock;
import net.mcreator.lemopemod.stockage.Coffre;
import net.mcreator.lemopemod.guilde.Territoires;

import java.util.Random;
import java.util.Map;
import java.util.List;
import java.util.Iterator;
import java.util.HashMap;
import java.util.ArrayList;

import com.mojang.datafixers.util.Pair;

/**
 * La population des cites : arrivees, lits, faim, moral, departs. Tout s'arrete quand l'hotel de ville n'est pas charge :
 * personne n'a faim pendant que le joueur est au loin.
 */
@Mod.EventBusSubscriber
public final class Habitants {
	/** Entre deux arrivees : vite tant que la cite est presque vide, puis environ un quart de journee. */
	private static final int VITE = 1200, NORMAL = 6000;
	private static final Map<String, List<BlockPos>> LITS = new HashMap<>();
	private static final Random HASARD = new Random();

	private Habitants() {
	}

	/** Un lit d'une maison finie. */
	public static final class Lit {
		public final Chantier maison;
		public final int numero;
		/** La tete du lit, dans le monde. */
		public final BlockPos pos;

		Lit(Chantier maison, int numero, BlockPos pos) {
			this.maison = maison;
			this.numero = numero;
			this.pos = pos;
		}
	}

	static List<BlockPos> litsDuPlan(Chantier ch) {
		return LITS.computeIfAbsent(ch.bat.id + ch.niveauUtile(), k -> {
			List<BlockPos> l = new ArrayList<>();
			Modele m = Modele.de(ch.bat, ch.niveauUtile());
			if (m != null)
				for (Modele.Bloc x : m.blocs)
					if (x.etat.getBlock() instanceof BedBlock && x.etat.get(BedBlock.PART) == BedPart.HEAD)
						l.add(x.p);
			return l;
		});
	}

	/** Combien de personnes dorment ici : les maisons et l'hotel de ville. */
	static int places(Chantier ch) {
		return ch.sert() && (ch.bat == Batiment.MAISON_A || ch.bat == Batiment.MAISON_B || ch.bat == Batiment.HOTEL_DE_VILLE) ? litsDuPlan(ch).size() : 0;
	}

	/** Tous les lits des maisons finies ; un lit casse par le joueur ne compte plus. */
	public static List<Lit> lits(ServerWorld w, Territoires.Cite c) {
		List<Lit> l = new ArrayList<>();
		for (Chantier ch : c.chantiers) {
			Modele m = Modele.de(ch.bat, ch.niveauUtile());
			if (!ch.sert() || ch.bat != Batiment.MAISON_A && ch.bat != Batiment.MAISON_B && ch.bat != Batiment.HOTEL_DE_VILLE || m == null)
				continue;
			List<BlockPos> plan = litsDuPlan(ch);
			for (int i = 0; i < plan.size(); i++) {
				BlockPos p = ch.monde(m, plan.get(i));
				if (ch.agrandit || !w.isBlockLoaded(p) || w.getBlockState(p).getBlock() instanceof BedBlock)
					l.add(new Lit(ch, i, p));
			}
		}
		return l;
	}

	public static Chantier trouver(Territoires.Cite c, Batiment b) {
		for (Chantier ch : c.chantiers)
			if (ch.sert() && ch.bat == b)
				return ch;
		return null;
	}

	static Chantier maison(Territoires.Cite c, Habitant h) {
		for (Chantier ch : c.chantiers)
			if (h.maison != 0 && ch.id == h.maison)
				return ch;
		return null;
	}

	/** La tete de son lit, ou null s'il n'en a pas. */
	static BlockPos lit(Territoires.Cite c, Habitant h) {
		Chantier ch = maison(c, h);
		Modele m = ch == null || ch.bat == Batiment.PERSO ? null : Modele.de(ch.bat, ch.niveauUtile());
		if (m == null)
			return null;
		List<BlockPos> l = litsDuPlan(ch);
		return h.lit < l.size() ? ch.monde(m, l.get(h.lit)) : null;
	}

	private static void dire(MinecraftServer s, Territoires.Cite c, String m) {
		ServerPlayerEntity p = s.getPlayerList().getPlayerByUUID(c.proprietaire);
		if (p != null)
			p.sendMessage(new StringTextComponent(m), p.getUniqueID());
	}

	// ---------------------------------------------------------------- le temps qui passe

	@SubscribeEvent
	public static void onTick(TickEvent.ServerTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		MinecraftServer s = net.minecraftforge.fml.server.ServerLifecycleHooks.getCurrentServer();
		if (s == null || s.getTickCounter() % 20 != 7)
			return;
		for (Territoires.Cite c : Territoires.cites(s)) {
			if (c.chantiers.isEmpty() && c.habitants.isEmpty())
				continue;
			ServerWorld w = Chantiers.monde(s, c.dim);
			if (w == null || !w.isBlockLoaded(c.pos))
				continue;
			seconde(s, w, c);
		}
	}

	private static void seconde(MinecraftServer s, ServerWorld w, Territoires.Cite c) {
		if (s.getTickCounter() % 100 < 20) {
			Chantiers.changerLits(w, c);
			Pancarte.seconde(w, c);
		}
		List<Lit> lits = lits(w, c);
		loger(c, lits);
		Metiers.seconde(s, w, c);
		TourLanterne.seconde(w, c, lits.size());
		c.registre.caravane.seconde(w, c, lits.size());
		c.registre.aventures.seconde(w, c);
		Laboratoire.seconde(w, c);
		c.registre.fumoir.seconde(w, c);
		c.registre.filature.seconde(w, c);
		Infirmerie.seconde(w, c);
		Gardes.seconde(w, c);
		c.registre.raids.seconde(w, c);
		c.registre.alerte.seconde(w, c);
		if (s.getTickCounter() % 200 < 20)
			net.mcreator.lemopemod.guilde.VeloriaEntity.accueillir(w, c);
		boolean fondation = trouver(c, Batiment.HOTEL_DE_VILLE) == null;
		Routes.seconde(w, c);
		Economie.seconde(w, c);
		boolean ration = c.registre.eco.actif(Economie.Decret.RATION);
		long temps = w.getDayTime();
		for (Iterator<Habitant> it = c.habitants.iterator(); it.hasNext();) {
			Habitant h = it.next();
			boolean loin = c.registre.caravane.loin(w, h) || Aventures.loin(h); // en voyage, il mange et dort en route
			if (!loin)
				h.nourrir((h.caractere == Habitant.Caractere.GOURMAND ? -0.055F : -0.04F) * (ration ? 1.6F : 1) * (1 - c.registre.bibliotheque.gain(Bibliotheque.Recherche.CUISINE) / 100F)); // un pain par jour environ
			if (fondation) { // les premiers venus vivent de leurs provisions jusqu'a la mairie
				h.nourrir(Math.max(0, 60 - h.faim));
				h.joursFaim = h.joursDehors = 0;
			}
			long jour = (temps + 1000) / 24000;
			if (h.jour < 0 || jour < h.jour)
				h.jour = jour;
			else if (jour > h.jour) {
				h.jour = jour;
				if (!journee(s, w, c, h)) {
					Entity corps = w.getEntityByUuid(h.corps);
					if (corps != null)
						corps.remove();
					vider(w, h);
					it.remove();
					continue;
				}
			}
			if (!loin)
				incarner(w, c, h);
		}
		Economie.fermerBilan(s, w, c);
		if (trouver(c, Batiment.HOTEL_DE_VILLE) != null && !c.registre.eco.actif(Economie.Decret.PORTES) && (Metier.attendu(c) != null || Aventures.civils(c) < lits.size())) {
			// l'ouvrier d'un batiment reserve a son peuple vient vite, meme sans lit libre
			int attente = c.habitants.size() < 2 || Metier.attendu(c) != null ? VITE : NORMAL;
			c.prochain = Math.min(c.prochain, attente) - 20 * (100 + c.registre.bibliotheque.gain(Bibliotheque.Recherche.RENOM)) / 100;
			long heure = temps % 24000;
			if (c.prochain <= 0 && heure < 11000 && arriver(w, c) != null)
				c.prochain = c.habitants.size() < 2 ? VITE : NORMAL;
		} else
			c.prochain = Math.max(c.prochain, VITE);
		if (!c.habitants.isEmpty() && s.getTickCounter() % 600 < 20)
			Territoires.garder(s);
	}

	/** Chacun garde son lit ; ceux qui n'en ont plus prennent le premier libre. */
	private static void loger(Territoires.Cite c, List<Lit> lits) {
		List<Lit> libres = new ArrayList<>(lits);
		Chantier guilde = trouver(c, Batiment.GUILDE);
		int n = 0, max = guilde == null ? 0 : litsDuPlan(guilde).size();
		for (Habitant h : c.habitants)
			if (h.aventure != null) { // les aventuriers dorment a la guilde
				h.maison = n < max ? guilde.id : 0;
				h.lit = n++;
			} else if (h.maison != 0 && !libres.removeIf(l -> l.maison.id == h.maison && l.numero == h.lit))
				h.maison = 0;
		for (Habitant h : c.habitants)
			if (h.aventure == null && h.maison == 0 && !libres.isEmpty()) {
				Lit l = libres.remove(0);
				h.maison = l.maison.id;
				h.lit = l.numero;
			}
	}

	/** Le bilan d'une journee. Faux : il quitte la cite. */
	private static boolean journee(MinecraftServer s, ServerWorld w, Territoires.Cite c, Habitant h) {
		h.joursFaim = h.aMange || h.faim > 30 ? 0 : h.joursFaim + 1;
		h.joursDehors = h.maison != 0 || Metier.dortAuPoste(c, h) ? 0 : h.joursDehors + 1;
		Economie.journee(w, c, h);
		Gardes.journee(w, c, h);
		h.aMange = h.aDormi = false;
		if (h.joursFaim < 3 && h.joursDehors < 3) {
			if (h.joursFaim == 2 || h.joursDehors == 2)
				dire(s, c, TextFormatting.GOLD + h.nom + TextFormatting.YELLOW + " pense à partir : " + (h.joursFaim > 0 ? "il n'y a rien à manger dans la cité." : "aucun lit pour dormir."));
			return true;
		}
		dire(s, c, TextFormatting.GOLD + h.nom + TextFormatting.YELLOW + " quitte la cité : " + (h.joursFaim > 0 ? "trop longtemps sans manger." : "trop longtemps sans lit."));
		return false;
	}

	/** Un endroit au hasard, au bord du territoire, ou l'on tient debout ; null si celui-la ne va pas. */
	static BlockPos frontiere(ServerWorld w, Territoires.Cite c) {
		int r = Math.min(c.rayon() - 3, 44);
		double a = HASARD.nextDouble() * Math.PI * 2;
		int x = c.pos.getX() + (int) (Math.cos(a) * r), z = c.pos.getZ() + (int) (Math.sin(a) * r);
		if (!w.isBlockLoaded(new BlockPos(x, 64, z)) || c.chantiers.stream().anyMatch(ch -> ch.couvre(x, z)))
			return null;
		BlockPos p = new BlockPos(x, Terrain.sol(w, x, z) + 1, z);
		return p.getY() < 2 || !w.getFluidState(p.down()).isEmpty() || !libre(w, p) || !libre(w, p.up()) ? null : p;
	}

	/** Un nouveau venu arrive a pied par la frontiere. null si aucun endroit ne va. */
	public static Habitant arriver(ServerWorld w, Territoires.Cite c) {
		for (int essai = 0; essai < 16; essai++) {
			BlockPos p = frontiere(w, c);
			if (p == null)
				continue;
			Habitant h = Habitant.nouveau(HASARD, c.habitants, Metier.attendu(c));
			h.pos = p;
			c.habitants.add(h);
			incarner(w, c, h);
			Territoires.garder(w.getServer());
			dire(w.getServer(), c, TextFormatting.GOLD + "✦ " + h.nom + TextFormatting.YELLOW + " arrive dans ta cité. " + TextFormatting.GRAY + "(" + h.caractere.titre + ")");
			return h;
		}
		return null;
	}

	/** Les trois premiers habitants : ils arrivent ensemble des que la cite est fondee, et batissent la mairie. */
	public static void cortege(ServerWorld w, Territoires.Cite c) {
		BlockPos p = null;
		for (int i = 0; i < 60 && p == null; i++)
			p = frontiere(w, c);
		if (p == null)
			p = c.pos.add(4, 0, 0);
		Habitant premier = null;
		for (int i = 0; i < 3; i++) {
			Habitant h = Habitant.nouveau(HASARD, c.habitants, null);
			h.pos = p;
			for (int k = 0; k < 12; k++) {
				int x = p.getX() + HASARD.nextInt(5) - 2, z = p.getZ() + HASARD.nextInt(5) - 2;
				if (!w.isBlockLoaded(new BlockPos(x, 64, z)))
					continue;
				BlockPos q = new BlockPos(x, Terrain.sol(w, x, z) + 1, z);
				if (Math.abs(q.getY() - p.getY()) < 3 && libre(w, q) && libre(w, q.up())) {
					h.pos = q;
					break;
				}
			}
			c.habitants.add(h);
			incarner(w, c, h);
			premier = premier == null ? h : premier;
		}
		Territoires.garder(w.getServer());
		dire(w.getServer(), c, TextFormatting.GOLD + "✦ " + c.habitants.stream().map(h -> h.nom).collect(java.util.stream.Collectors.joining(", ")) + TextFormatting.YELLOW + " t'ont suivi jusqu'ici.");
		dire(w.getServer(), c, TextFormatting.GOLD + premier.nom + ", ton bras droit : " + TextFormatting.WHITE
				+ "nous avons des provisions, mais pas de toit. Pose le plan de l'hôtel de ville et apporte du bois et de la pierre : nous t'aiderons à le bâtir, et nous y dormirons.");
	}

	/** La mairie est finie : le pain qui leur reste va dans son tonneau. */
	static void installer(ServerWorld w, Chantier ch) {
		for (TileEntity t : coffres(w, ch)) {
			net.minecraftforge.items.ItemHandlerHelper.insertItemStacked(cases(t), new ItemStack(net.minecraft.item.Items.BREAD, 24), false);
			t.markDirty();
			return;
		}
	}

	private static boolean libre(ServerWorld w, BlockPos p) {
		return w.getBlockState(p).getCollisionShape(w, p).isEmpty() && w.getFluidState(p).isEmpty();
	}

	/** Lui donne un corps s'il n'en a pas et que l'endroit est charge. */
	static void incarner(ServerWorld w, Territoires.Cite c, Habitant h) {
		if (!w.isBlockLoaded(h.pos) || w.getEntityByUuid(h.corps) != null)
			return;
		HabitantEntity e = VillageModule.habitant.create(w);
		if (e == null)
			return;
		e.setUniqueId(h.corps);
		e.adopter(c, h);
		for (BlockPos lit : new BlockPos[]{lit(c, h), Infirmerie.lit(c, h)})
			if (lit != null && w.isBlockLoaded(lit)) {
				// un lit reste marque « occupe » si la zone s'est dechargee pendant la nuit
				BlockState b = w.getBlockState(lit);
				if (b.getBlock() instanceof BedBlock && b.get(BedBlock.OCCUPIED))
					w.setBlockState(lit, b.with(BedBlock.OCCUPIED, false), 3);
			}
		e.setLocationAndAngles(h.pos.getX() + 0.5, h.pos.getY(), h.pos.getZ() + 0.5, HASARD.nextFloat() * 360, 0);
		w.addEntity(e);
	}

	/** Ce qu'il portait reste par terre. */
	private static void vider(ServerWorld w, Habitant h) {
		for (ItemStack s : h.sac)
			if (!s.isEmpty())
				net.minecraft.block.Block.spawnAsEntity(w, h.pos, s);
		h.sac.clear();
		if (h.garde != null)
			for (int i = 0; i < h.garde.tenue.length; i++) {
				if (!h.garde.tenue[i].isEmpty())
					net.minecraft.block.Block.spawnAsEntity(w, h.pos, h.garde.tenue[i]);
				h.garde.tenue[i] = ItemStack.EMPTY;
			}
	}

	static void mort(ServerWorld w, Territoires.Cite c, Habitant h, String cause) {
		if (!c.habitants.remove(h) && !c.registre.aventures.voyageurs.remove(h))
			return;
		vider(w, h);
		for (Habitant o : c.habitants)
			o.humeur(-8);
		c.registre.alerte.perte();
		Territoires.garder(w.getServer());
		dire(w.getServer(), c, TextFormatting.RED + "☠ " + cause + (h.garde != null && c.niveau >= Batiment.INFIRMERIE.age && trouver(c, Batiment.INFIRMERIE) == null ? TextFormatting.GRAY + " Une infirmerie l'aurait sauvé." : ""));
	}

	/** Un monstre tombe : l'alerte de la cite le compte. */
	@SubscribeEvent
	public static void tombe(net.minecraftforge.event.entity.living.LivingDeathEvent e) {
		if (e.getEntity().world.isRemote || !(e.getEntity() instanceof net.minecraft.entity.MobEntity))
			return;
		Territoires.Cite c = Territoires.citeA(e.getEntity().world, e.getEntity().getPosition());
		if (c != null)
			c.registre.alerte.tombe(e.getEntity());
	}

	// ---------------------------------------------------------------- la nourriture

	/** Ce qu'un habitant accepte de manger : rien de precieux, rien qui rende malade. */
	static boolean mangeable(ItemStack s) {
		if (s.isEmpty() || !s.isFood() || s.isEnchanted() || s.getItem().getFood() == null || s.getRarity() != Rarity.COMMON)
			return false;
		for (Pair<EffectInstance, Float> e : s.getItem().getFood().getEffects())
			if (e.getFirst().getPotion().getEffectType() == EffectType.HARMFUL)
				return false;
		return true;
	}

	static List<TileEntity> coffres(ServerWorld w, Chantier ch) {
		return rangements(w, ch, t -> false);
	}

	/** Les coffres et les tonneaux de ce batiment, du sous-sol au dernier etage, et ce que le filtre accepte en plus. */
	static List<TileEntity> rangements(ServerWorld w, Chantier ch, java.util.function.Predicate<TileEntity> aussi) {
		List<TileEntity> l = new ArrayList<>();
		int x1 = ch.coin.getX() + ch.largeur() - 1, z1 = ch.coin.getZ() + ch.profondeur() - 1;
		for (int cx = ch.coin.getX() >> 4; cx <= x1 >> 4; cx++)
			for (int cz = ch.coin.getZ() >> 4; cz <= z1 >> 4; cz++)
				if (w.isBlockLoaded(new BlockPos(cx << 4, 64, cz << 4)))
					for (TileEntity t : w.getChunk(cx, cz).getTileEntityMap().values())
						if (!t.isRemoved() && ch.couvre(t.getPos().getX(), t.getPos().getZ()) && t.getPos().getY() > ch.coin.getY() - 24 && t.getPos().getY() < ch.coin.getY() + 72
								&& (t instanceof ChestTileEntity || t instanceof BarrelTileEntity || t instanceof CoffreBlock.TE && ((CoffreBlock.TE) t).coffre != Coffre.GUILDE || aussi.test(t)))
							l.add(t);
		return l;
	}

	static IItemHandler cases(TileEntity t) {
		return t instanceof CoffreBlock.TE ? ((CoffreBlock.TE) t).poignee() : new InvWrapper((net.minecraft.inventory.IInventory) t);
	}

	/** Le coffre ou il y a a manger : d'abord chez lui, puis a son travail, a l'entrepot et chez les autres. null si tout est vide. */
	static BlockPos repas(ServerWorld w, Territoires.Cite c, Habitant h) {
		List<Chantier> ou = new ArrayList<>();
		ou.add(maison(c, h));
		ou.add(Metiers.poste(c, h));
		ou.addAll(Metiers.reserves(c)); // l'entrepot, puis les postes de travail
		for (Chantier ch : ou)
			if (ch != null && ch.sert())
				for (TileEntity t : coffres(w, ch)) {
					IItemHandler k = cases(t);
					for (int i = 0; i < k.getSlots(); i++)
						if (mangeable(k.getStackInSlot(i)))
							return t.getPos();
				}
		return null;
	}

	/** Prend une part dans ce coffre ; vide s'il n'y a plus rien. */
	static ItemStack servir(ServerWorld w, BlockPos p, Habitant h) {
		TileEntity t = w.getTileEntity(p);
		if (!(t instanceof ChestTileEntity || t instanceof BarrelTileEntity || t instanceof CoffreBlock.TE))
			return ItemStack.EMPTY;
		IItemHandler k = cases(t);
		// un nouveau venu se contente de pain ; les autres varient
		int mieux = -1;
		float note = -1;
		for (int i = 0; i < k.getSlots(); i++)
			if (mangeable(k.getStackInSlot(i))) {
				float n = w.rand.nextFloat() + (h.rang == 0 && Aliment.de(k.getStackInSlot(i)) == Aliment.PAIN ? 1 : 0);
				if (n > note) {
					note = n;
					mieux = i;
				}
			}
		if (mieux < 0)
			return ItemStack.EMPTY;
		ItemStack s = k.extractItem(mieux, 1, false);
		t.markDirty();
		return s;
	}
}
