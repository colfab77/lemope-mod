package net.mcreator.lemopemod.village;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.Tags;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.stockage.TiroirTE;
import net.mcreator.lemopemod.stockage.TiroirBlock;
import net.mcreator.lemopemod.stockage.CoffreBlock;
import net.mcreator.lemopemod.stockage.Coffre;
import net.mcreator.lemopemod.stockage.AmeliorationItem;
import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.HotelDeVilleBlock;
import net.mcreator.lemopemod.guilde.GuildeReseau;

import java.util.UUID;
import java.util.Set;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.HashMap;

/**
 * Les chantiers des cites : le terrain est aplani colonne par colonne, puis le batiment monte bloc par bloc.
 * Un seul chantier avance a la fois dans une cite, celui qui a ses materiaux, seulement la ou le monde est charge.
 */
@Mod.EventBusSubscriber
public final class Chantiers {
	/** Changer un bloc sans que ses voisins reagissent : le plan contient deja les bons raccords. */
	private static final int SANS_VOISINS = 2 | 16;
	/** Profondeur maximale du remblai sous le terrain, et hauteur degagee au-dessus. */
	private static final int REMBLAI = 16, DEGAGER = 40;
	/** Joueurs qui regardent leur cite d'en haut. */
	private static final Set<UUID> VUES = new HashSet<>();
	/** Joueurs dont la mini-carte montre une cite. */
	private static final Set<UUID> SUR_CARTE = new HashSet<>();
	private static final String[] FAMILLES = {"bois", "pierre", "verre", "laine"};

	private Chantiers() {
	}

	// ---------------------------------------------------------------- demandes du joueur

	static void demande(ServerPlayerEntity p, CompoundNBT t) {
		String quoi = t.getString("quoi");
		if (quoi.equals(VillageReseau.FERMER)) {
			VUES.remove(p.getUniqueID());
			return;
		}
		if (quoi.equals(VillageReseau.RELAIS)) { // les bornes marchent aussi loin de la cite
			Relais.demande(p, t);
			return;
		}
		Territoires.Cite c = Territoires.citeDe(p.getServer(), p.getUniqueID());
		if (c == null || !c.contient(p.world.getDimensionKey().getLocation().toString(), p.getPosition(), 8)) {
			dire(p, c == null ? TextFormatting.YELLOW + "Tu n'as pas encore de cité : pose un hôtel de ville dans Arcanum Mortem." : TextFormatting.RED + "Tu dois être dans ta cité.");
			return;
		}
		ServerWorld w = p.getServerWorld();
		switch (quoi) {
			case VillageReseau.OUVRIR :
				VUES.add(p.getUniqueID());
				envoyerPlans(p, c);
				envoyer(p, c, true);
				envoyerGraines(p, w, c);
				return;
			case VillageReseau.ROYAUME :
				Royaume.demande(p, w, c, t);
				return;
			case VillageReseau.AVENTURE :
				Aventures.demande(p, w, c, t);
				return;
			case VillageReseau.CARAVANE :
				Caravane.demande(p, w, c, t);
				return;
			case VillageReseau.BIBLIOTHEQUE :
				Bibliotheque.demande(p, w, c, t);
				return;
			case VillageReseau.FILATURE :
				Filature.demande(p, w, c, t);
				return;
			case VillageReseau.GARDES :
				Gardes.demande(p, w, c, t);
				return;
			case VillageReseau.FUMOIR :
				Fumoir.demande(p, w, c, t);
				return;
			case VillageReseau.LABORATOIRE :
				Laboratoire.demande(p, w, c, t);
				return;
			case VillageReseau.ATELIER :
				Atelier.demande(p, w, c, t);
				return;
			case VillageReseau.POSER :
				poser(p, w, c, t);
				break;
			case VillageReseau.RETIRER :
				for (Chantier ch : c.chantiers)
					if (ch.id == t.getInt("id")) {
						rendreGarde(w, ch);
						Pancarte.retirer(w, ch);
					}
				if (c.chantiers.removeIf(ch -> ch.id == t.getInt("id")))
					dire(p, TextFormatting.YELLOW + "Retiré du plan. Les blocs déjà posés restent en place.");
				break;
			case VillageReseau.REPARER :
				for (Chantier ch : c.chantiers)
					if (ch.id == t.getInt("id") && ch.fini) {
						ch.fini = false;
						ch.averti = false;
						Pancarte.retirer(w, ch); // elle revient a la fin, meme cassee
						ch.sansPancarte = false;
						ch.repare = true;
						ch.etape = ch.colonnes(); // les blocs deja en place sont sautes
					}
				break;
			case VillageReseau.AMELIORER :
				for (Chantier ch : c.chantiers)
					if (ch.id == t.getInt("id"))
						ameliorer(p, w, c, ch);
				break;
			case VillageReseau.TRACER : {
				String r = Metiers.tracer(w, c, t);
				boolean champ = !t.getString("sorte").equals("ENCLOS");
				dire(p, r != null ? TextFormatting.RED + r : TextFormatting.GREEN + (champ ? "Champ tracé : choisis ce qu'on y sème en cliquant dessus." : "Enclos tracé : choisis les animaux en cliquant dessus."));
				envoyerGraines(p, w, c);
				break;
			}
			case VillageReseau.ROUTE : {
				String r = Routes.tracer(w, c, t);
				dire(p, r != null ? TextFormatting.RED + r : TextFormatting.GREEN + (Route.Revetement.de(t.getString("sol")).mur ? "Mur tracé : il monte tout seul, avec une porte." : "Route tracée : elle se pose toute seule."));
				break;
			}
			case VillageReseau.EFFACER_ROUTE :
				if (Routes.effacer(w, c, t.getInt("id")))
					dire(p, TextFormatting.YELLOW + "Effacé. Les matériaux reviennent dans le stock.");
				break;
			case VillageReseau.RAID :
				dire(p, c.registre.raids.demande(w, c, p, t.getString("op")));
				break;
			case VillageReseau.IMPOT :
				c.registre.eco.impot = Economie.Impot.values()[Math.floorMod(t.getInt("n"), Economie.Impot.values().length)];
				break;
			case VillageReseau.DECRET : {
				String r = Economie.signer(w, c, t.getInt("n"));
				if (r != null)
					dire(p, r);
				break;
			}
			case VillageReseau.TRESOR :
				dire(p, Economie.prendre(p, c));
				break;
			case VillageReseau.EFFACER :
				if (c.registre.zones.removeIf(z -> z.id == t.getInt("id")))
					dire(p, TextFormatting.YELLOW + "Terrain effacé. Ce qui y pousse ou y vit reste en place.");
				break;
			case VillageReseau.CHOISIR :
				for (Zone z : c.registre.zones)
					if (z.id == t.getInt("id") && t.getString("choix").length() < 100)
						z.choix = t.getString("choix");
				break;
			case VillageReseau.AFFECTER :
				Metiers.affecter(c, t.getInt("id"), t.getInt("poste"));
				break;
			case VillageReseau.DEPOSER :
				deposer(p, c);
				break;
			case VillageReseau.REPRENDRE :
				reprendre(p, c);
				break;
			case VillageReseau.COPIER :
				copier(p, w, c, t);
				break;
			case VillageReseau.OUBLIER :
				for (Chantier ch : c.chantiers)
					if (ch.bat == Batiment.PERSO && ch.plan == t.getInt("id")) {
						dire(p, TextFormatting.RED + "Ce plan sert encore : retire d'abord ses bâtiments.");
						return;
					}
				if (c.plans.removeIf(x -> x.id == t.getInt("id"))) {
					envoyerPlans(p, c);
					dire(p, TextFormatting.YELLOW + "Plan oublié.");
				}
				break;
			default :
				return;
		}
		Territoires.garder(p.getServer());
		envoyer(p, c, false);
	}

	static void dire(ServerPlayerEntity p, String m) {
		p.sendStatusMessage(new StringTextComponent(m), true);
		CompoundNBT t = new CompoundNBT();
		t.putString("message", m);
		GuildeReseau.envoyer(p, GuildeReseau.VUE_MESSAGE, t);
	}

	private static void poser(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, CompoundNBT t) {
		Chantier ch = Chantier.lire(t, c.plans);
		if (ch == null || ch.modele() == null)
			return;
		if (ch.bat == Batiment.HOTEL_DE_VILLE)
			ch.coin = Chantier.coinHotel(c.pos, ch.tour);
		String r = Terrain.refus(w, c.pos, c.rayon(), c.niveau, c.chantiers, ch);
		if (r == null && ch.bat != Batiment.HOTEL_DE_VILLE && Math.abs(Terrain.niveau(w, ch)[0] - ch.coin.getY()) > 8)
			r = "Trop loin du sol.";
		for (Zone z : c.registre.zones)
			if (r == null && ch.bat != Batiment.HOTEL_DE_VILLE && z.touche(ch))
				r = "Il y a un " + z.sorte.titre.toLowerCase(java.util.Locale.ROOT) + " ici : efface-le d'abord.";
		for (Route m : Murs.murs(c))
			for (int[] k : m.cases())
				if (r == null && ch.bat != Batiment.HOTEL_DE_VILLE && ch.couvre(k[0], k[1]))
					r = "Il y a un mur ici : efface-le d'abord.";
		if (r != null) {
			dire(p, TextFormatting.RED + r);
			return;
		}
		int id = 1;
		for (Chantier o : c.chantiers)
			id = Math.max(id, o.id + 1);
		ch.id = id;
		ch.etape = 0;
		ch.fini = false;
		ch.niveau = 1;
		ch.agrandit = false;
		ch.repare = false;
		ch.garde.clear();
		ch.mine = 0;
		ch.surface = surface(w, ch);
		ch.pancarte = null;
		ch.sansPancarte = false;
		c.chantiers.add(ch);
		w.playSound(null, ch.devant(), SoundEvents.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, 0.4F, 1.4F);
		dire(p, TextFormatting.GOLD + ch.titre() + TextFormatting.YELLOW + " : le chantier est ouvert.");
	}

	private static void ameliorer(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, Chantier ch) {
		int n = ch.niveau + 1;
		if (!ch.fini || n > ch.bat.niveaux())
			return;
		String r = n > c.niveau ? "Le niveau " + n + " se débloque à l'âge « " + Territoires.AGES[n - 1] + " »." : !Terrain.charge(w, ch) ? "Trop loin de toi : approche-toi à pied."
				: Modele.agrandir(ch.bat, n) == null ? "Ce plan n'existe pas." : null;
		if (r != null) {
			dire(p, TextFormatting.RED + r);
			return;
		}
		ch.niveau = n;
		ch.agrandit = true;
		ch.repare = false;
		Pancarte.retirer(w, ch);
		ch.fini = false;
		ch.averti = false;
		ch.etape = ch.colonnes(); // le terrain est deja pret
		w.playSound(null, ch.devant(), SoundEvents.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, 0.4F, 1.4F);
		dire(p, TextFormatting.GOLD + ch.titre() + TextFormatting.YELLOW + " : chantier du niveau " + n + " ouvert. Tes affaires sont gardées.");
	}

	/** Enleve un bloc en gardant ce qui en tombe (contenu des coffres, bloc pose par le joueur) pour le batiment agrandi. */
	private static void mettreDeCote(ServerWorld w, Chantier ch, BlockPos p, BlockState la, boolean duPlan) {
		if (w.getTileEntity(p) instanceof TiroirTE)
			viderTiroir(ch, (TiroirTE) w.getTileEntity(p), duPlan);
		w.destroyBlock(p, true);
		boolean lui = duPlan; // le bloc du plan lui-meme ressert deja au chantier
		for (ItemEntity e : w.getEntitiesWithinAABB(ItemEntity.class, new AxisAlignedBB(p).grow(1.5), i -> i.isAlive() && i.ticksExisted == 0)) {
			ItemStack s = e.getItem().copy();
			e.remove();
			if (lui && s.getItem() == la.getBlock().asItem() && !s.hasTag()) {
				s.shrink(1);
				lui = false;
			}
			garder(ch, s);
		}
	}

	private static void garder(Chantier ch, ItemStack s) {
		for (ItemStack g : ch.garde)
			if (!s.isEmpty() && ItemHandlerHelper.canItemStacksStack(g, s) && g.getCount() < g.getMaxStackSize()) {
				int n = Math.min(s.getCount(), g.getMaxStackSize() - g.getCount());
				g.grow(n);
				s.shrink(n);
			}
		if (!s.isEmpty())
			ch.garde.add(s);
	}

	/** Un tiroir casse plein devient un objet qui garde tout dedans : on sort d'abord son contenu et ses ameliorations. */
	private static void viderTiroir(Chantier ch, TiroirTE t, boolean duPlan) {
		for (int c = 0; c < t.cases; c++) {
			for (int n = t.nombre[c]; n > 0 && !t.type[c].isEmpty();) {
				ItemStack s = t.type[c].copy();
				s.setCount(Math.min(n, s.getMaxStackSize()));
				n -= s.getCount();
				garder(ch, s);
			}
			t.type[c] = ItemStack.EMPTY;
			t.nombre[c] = 0;
		}
		garder(ch, AmeliorationItem.capacite(t.multiplicateur));
		if (t.verrou)
			garder(ch, AmeliorationItem.objet("amelioration_verrou"));
		if (t.videTout)
			garder(ch, AmeliorationItem.objet("amelioration_vide_tout"));
		if (t.fermier)
			garder(ch, AmeliorationItem.objet("amelioration_fermier"));
		t.multiplicateur = 1;
		t.verrou = t.videTout = t.fermier = false;
		if (duPlan)
			t.bois = "";
	}

	/** La place qu'offre un rangement ; 0 pour tout le reste. */
	private static int place(BlockState s) {
		Block b = s.getBlock();
		if (b instanceof CoffreBlock)
			return ((CoffreBlock) b).coffre == Coffre.GARDE_MANGER || ((CoffreBlock) b).coffre == Coffre.GUILDE ? 0 : ((CoffreBlock) b).coffre.taille;
		return b instanceof TiroirBlock ? 1000 : b == Blocks.CHEST || b == Blocks.BARREL ? 27 : 0;
	}

	/** Le joueur a mis ici un meilleur rangement que celui du plan : il reste. */
	private static boolean mieux(BlockState voulu, BlockState la) {
		return place(voulu) > 0 && place(la) > place(voulu);
	}

	/** Travaux finis : rien ne doit rester de l'ancien batiment, ni de ce qui gene portes et fenetres. Ce qu'on enleve va dans les coffres. */
	private static void nettoyer(ServerWorld w, Territoires.Cite c, Chantier ch) {
		Modele plan = Modele.de(ch.bat, ch.niveau), avant = ch.niveau > 1 ? Modele.de(ch.bat, ch.niveau - 1) : null;
		if (plan == null)
			return;
		Set<BlockPos> plein = new HashSet<>();
		for (Modele.Bloc b : plan.blocs)
			if (b.etat.getMaterial() != Material.AIR)
				plein.add(ch.monde(plan, b.p));
		int haut = Math.max(plan.sy, avant == null ? 0 : avant.sy) - ch.sol();
		for (int y = haut; y >= 1; y--)
			for (int x = 0; x < ch.largeur(); x++)
				for (int z = 0; z < ch.profondeur(); z++) {
					BlockPos p = ch.coin.add(x, y, z);
					BlockState s = w.getBlockState(p);
					if (s.getMaterial() == Material.AIR || plein.contains(p) || reste(w, c, p, s))
						continue;
					if (s.isIn(BlockTags.LOGS) || s.isIn(BlockTags.LEAVES)) {
						c.stock[Modele.BOIS] += s.isIn(BlockTags.LOGS) ? 8 : 0;
						w.setBlockState(p, Blocks.AIR.getDefaultState(), SANS_VOISINS);
					} else
						mettreDeCote(w, ch, p, s, false);
				}
	}

	/** Ce bloc, qui n'est pas dans le plan, peut-il rester ? Les herbes, torches et tapis qui tiennent, et les meubles du joueur qui ne bouchent rien. */
	private static boolean reste(ServerWorld w, Territoires.Cite c, BlockPos p, BlockState s) {
		if (p.equals(c.pos) || s.getBlock() instanceof HotelDeVilleBlock || s.getBlock() instanceof Pancarte || s.getBlock() instanceof Reverbere || s.getMaterial().isLiquid() || s.getBlockHardness(w, p) < 0)
			return true;
		if (!s.getMaterial().blocksMovement())
			return s.isValidPosition(w, p);
		if (!s.hasTileEntity() || s.getBlock() instanceof net.minecraft.block.BedBlock || !w.getBlockState(p.down()).getMaterial().blocksMovement())
			return false;
		for (net.minecraft.util.Direction d : net.minecraft.util.Direction.Plane.HORIZONTAL) {
			Block b = w.getBlockState(p.offset(d)).getBlock();
			if (b instanceof net.minecraft.block.DoorBlock || b instanceof net.minecraft.block.LadderBlock || b instanceof net.minecraft.block.PaneBlock || b instanceof net.minecraft.block.AbstractGlassBlock)
				return false;
		}
		return true;
	}

	/** Remet les affaires du joueur dans les coffres du batiment, et le reste devant la porte (sans jamais disparaitre). */
	private static void ranger(ServerWorld w, Chantier ch) {
		ch.garde.removeIf(ItemStack::isEmpty);
		for (int i = 0; i < ch.garde.size(); i++)
			ch.garde.set(i, Metiers.ranger(w, ch, ch.garde.get(i)));
		ch.garde.removeIf(ItemStack::isEmpty);
		rendreGarde(w, ch);
	}

	/** Pose devant la porte ce qui etait garde. */
	public static void rendreGarde(ServerWorld w, Chantier ch) {
		rendreGarde(w, ch, ch.devant());
	}

	public static void rendreGarde(ServerWorld w, Chantier ch, BlockPos d) {
		for (ItemStack s : ch.garde) {
			ItemEntity e = new ItemEntity(w, d.getX() + 0.5, Terrain.sol(w, d.getX(), d.getZ()) + 1.2, d.getZ() + 0.5, s);
			e.setNoDespawn();
			w.addEntity(e);
		}
		ch.garde.clear();
	}

	/** Enregistre une construction du joueur comme plan. */
	private static void copier(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, CompoundNBT t) {
		int x0 = Math.min(t.getInt("xa"), t.getInt("xb")), x1 = Math.max(t.getInt("xa"), t.getInt("xb"));
		int z0 = Math.min(t.getInt("za"), t.getInt("zb")), z1 = Math.max(t.getInt("za"), t.getInt("zb"));
		int r = c.rayon(), prof = Math.max(0, Math.min(PlanJoueur.PROFONDEUR_MAX, t.getInt("prof")));
		String nom = t.getString("nom").replaceAll("[\\p{Cntrl}§]", "").trim();
		if (nom.length() > PlanJoueur.NOM_MAX)
			nom = nom.substring(0, PlanJoueur.NOM_MAX);
		String refus = null;
		if (x0 < c.pos.getX() - r || z0 < c.pos.getZ() - r || x1 > c.pos.getX() + r || z1 > c.pos.getZ() + r)
			refus = "Copie seulement ce qui est dans ton territoire.";
		else if (x1 - x0 >= PlanJoueur.COTE_MAX || z1 - z0 >= PlanJoueur.COTE_MAX)
			refus = "Trop grand : " + PlanJoueur.COTE_MAX + " blocs de côté au plus.";
		else if (c.plans.size() >= PlanJoueur.NOMBRE_MAX)
			refus = "Tu as déjà " + PlanJoueur.NOMBRE_MAX + " plans : oublies-en un.";
		else if (!w.isAreaLoaded(new BlockPos(x0 - 1, 64, z0 - 1), new BlockPos(x1 + 1, 64, z1 + 1)))
			refus = "Trop loin de toi : approche-toi à pied.";
		PlanJoueur pl = refus != null ? null : PlanJoueur.copier(w, x0, z0, x1, z1, prof, nom.isEmpty() ? "Ma construction" : nom);
		if (pl == null) {
			dire(p, TextFormatting.RED + (refus != null ? refus : "Rien à copier ici, ou plus de " + PlanJoueur.BLOCS_MAX + " blocs."));
			return;
		}
		pl.id = 1;
		for (PlanJoueur o : c.plans)
			pl.id = Math.max(pl.id, o.id + 1);
		c.plans.add(pl);
		envoyerPlans(p, c);
		dire(p, TextFormatting.GOLD + pl.nom + TextFormatting.YELLOW + " : plan enregistré, " + pl.modele.blocs.size() + " blocs."
				+ (pl.ignores > 0 ? " Laissés de côté : " + pl.ignores + " (eau, cultures, machines)." : ""));
	}

	/** Le bloc le plus courant a la surface du terrain. */
	private static String surface(ServerWorld w, Chantier ch) {
		Map<String, Integer> n = new HashMap<>();
		String mieux = "minecraft:grass_block";
		for (int x = 0; x < ch.largeur(); x++)
			for (int z = 0; z < ch.profondeur(); z++) {
				int wx = ch.coin.getX() + x, wz = ch.coin.getZ() + z;
				BlockState s = w.getBlockState(new BlockPos(wx, Terrain.sol(w, wx, wz), wz));
				if (s.getMaterial().isLiquid() || s.hasTileEntity() || s.isIn(Tags.Blocks.ORES) || s.getBlock().getRegistryName() == null)
					continue;
				String id = s.getBlock().getRegistryName().toString();
				if (n.merge(id, 1, Integer::sum) > n.getOrDefault(mieux, 0) || n.size() == 1)
					mieux = id;
			}
		return mieux;
	}

	// ---------------------------------------------------------------- materiaux

	/** Ce qui manque encore pour finir tous les chantiers, en demi-unites. */
	static int[] besoins(Territoires.Cite c) {
		int[] b = new int[Modele.FAMILLES];
		for (Chantier ch : c.chantiers) {
			int[] r = ch.reste();
			for (int f = 0; f < b.length; f++)
				b[f] += r[f];
		}
		for (Route r : c.registre.routes)
			b[r.sol.famille] += (Math.max(0, r.cases().size() - r.etape) + r.brisees.size()) * r.sol.cout;
		for (int f = 0; f < b.length; f++)
			b[f] = Math.max(0, b[f] - c.stock[f]);
		return b;
	}

	/** Les objets exacts qui manquent encore (constructions du joueur). */
	static Map<Item, Integer> besoinsSpeciaux(Territoires.Cite c) {
		Map<Item, Integer> b = new LinkedHashMap<>();
		for (Chantier ch : c.chantiers)
			ch.resteSpecial().forEach((i, n) -> b.merge(i, n, Integer::sum));
		b.replaceAll((i, n) -> n - c.reserve.getOrDefault(cle(i), 0));
		b.values().removeIf(n -> n <= 0);
		return b;
	}

	private static String cle(Item i) {
		return String.valueOf(i.getRegistryName());
	}

	/** Rend au joueur ce qui reste dans le stock des chantiers. */
	private static void reprendre(ServerPlayerEntity p, Territoires.Cite c) {
		int bois = c.stock[Modele.BOIS];
		int n = rendre(p, Items.OAK_LOG, bois / 8) + rendre(p, Items.OAK_PLANKS, bois % 8 / 2) + rendre(p, Items.COBBLESTONE, c.stock[Modele.PIERRE] / 2)
				+ rendre(p, Items.GLASS, c.stock[Modele.VERRE] / 2) + rendre(p, Items.WHITE_WOOL, c.stock[Modele.LAINE] / 2);
		java.util.Arrays.fill(c.stock, 0);
		for (Map.Entry<String, Integer> e : c.reserve.entrySet()) {
			Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(e.getKey()));
			if (i != null && i != Items.AIR)
				n += rendre(p, i, e.getValue());
		}
		c.reserve.clear();
		dire(p, n > 0 ? TextFormatting.GREEN + "Repris : " + n + (n > 1 ? " objets." : " objet.") : TextFormatting.YELLOW + "Le stock est vide.");
	}

	private static int rendre(ServerPlayerEntity p, Item i, int n) {
		int max = new ItemStack(i).getMaxStackSize();
		for (int r = n; r > 0; r -= max)
			ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(i, Math.min(max, r)));
		return n;
	}

	/** { famille, valeur en demi-unites } de cet objet, ou null s'il ne sert pas aux chantiers. */
	static int[] valeur(Item i) {
		if (i.isIn(ItemTags.PLANKS))
			return new int[]{Modele.BOIS, 2};
		if (i.isIn(ItemTags.LOGS))
			return new int[]{Modele.BOIS, 8};
		if (i.isIn(Tags.Items.COBBLESTONE) || i.isIn(Tags.Items.STONE) || i.isIn(ItemTags.STONE_BRICKS))
			return new int[]{Modele.PIERRE, 2};
		if (i.isIn(Tags.Items.GLASS))
			return new int[]{Modele.VERRE, 2};
		if (i.isIn(Tags.Items.GLASS_PANES))
			return new int[]{Modele.VERRE, 1};
		if (i.isIn(ItemTags.WOOL))
			return new int[]{Modele.LAINE, 2};
		return null;
	}

	/** Prend dans le sac (pas dans la barre rapide) seulement ce dont les chantiers ont besoin. */
	private static void deposer(ServerPlayerEntity p, Territoires.Cite c) {
		int[] b = besoins(c);
		if (p.isCreative()) {
			for (int f = 0; f < b.length; f++)
				c.stock[f] += b[f];
			besoinsSpeciaux(c).forEach((i, n) -> c.reserve.merge(cle(i), n, Integer::sum));
			dire(p, TextFormatting.GREEN + "Mode créatif : tous les matériaux sont fournis.");
			return;
		}
		int pris = 0;
		Map<Item, Integer> sp = besoinsSpeciaux(c);
		for (int i = 9; i < p.inventory.mainInventory.size(); i++) {
			ItemStack s = p.inventory.mainInventory.get(i);
			int exact = s.isEmpty() || s.hasTag() ? 0 : Math.min(s.getCount(), sp.getOrDefault(s.getItem(), 0));
			if (exact > 0) {
				Item objet = s.getItem();
				s.shrink(exact);
				sp.merge(objet, -exact, Integer::sum);
				c.reserve.merge(cle(objet), exact, Integer::sum);
				pris += exact;
			}
			int[] v = s.isEmpty() || s.hasTag() ? null : valeur(s.getItem());
			if (v == null || b[v[0]] <= 0)
				continue;
			int n = Math.min(s.getCount(), (b[v[0]] + v[1] - 1) / v[1]);
			s.shrink(n);
			b[v[0]] -= n * v[1];
			c.stock[v[0]] += n * v[1];
			pris += n;
		}
		p.inventory.markDirty();
		p.container.detectAndSendChanges();
		for (Chantier ch : c.chantiers)
			ch.averti = false;
		dire(p, pris > 0 ? TextFormatting.GREEN + "Déposé : " + pris + (pris > 1 ? " objets." : " objet.")
				: TextFormatting.YELLOW + "Rien d'utile dans ton sac (la barre rapide n'est pas touchée).");
	}

	// ---------------------------------------------------------------- envoi au joueur

	private static void envoyerPlans(ServerPlayerEntity p, Territoires.Cite c) {
		CompoundNBT vide = new CompoundNBT();
		vide.putBoolean("debut", true);
		GuildeReseau.envoyer(p, GuildeReseau.VUE_PLAN, vide);
		for (PlanJoueur pl : c.plans)
			GuildeReseau.envoyer(p, GuildeReseau.VUE_PLAN, pl.ecrire());
	}

	/** Les graines de la cite, pour le choix de chaque champ (seulement a l'ouverture : il faut lire tous les coffres). */
	private static void envoyerGraines(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c) {
		CompoundNBT t = new CompoundNBT();
		t.put("graines", Metiers.graines(w, c));
		GuildeReseau.envoyer(p, GuildeReseau.VUE_MESSAGE, t);
	}

	private static void envoyer(ServerPlayerEntity p, Territoires.Cite c, boolean ouvre) {
		CompoundNBT t = new CompoundNBT();
		t.putBoolean("ouvre", ouvre);
		ListNBT sp = new ListNBT();
		besoinsSpeciaux(c).forEach((i, n) -> {
			CompoundNBT x = new CompoundNBT();
			x.putString("id", cle(i));
			x.putInt("n", n);
			sp.add(x);
		});
		t.put("speciaux", sp);
		resume(t, c);
		GuildeReseau.envoyer(p, GuildeReseau.VUE, t);
	}

	/** Ce que la vue du dessus et la mini-carte ont besoin de savoir de la cite. */
	static CompoundNBT resume(CompoundNBT t, Territoires.Cite c) {
		t.putString("dim", c.dim);
		t.putLong("pos", c.pos.toLong());
		t.putString("nom", c.nom());
		t.putString("age", c.age());
		t.putInt("niveau", c.niveau);
		t.putInt("rayon", c.rayon());
		t.putIntArray("stock", c.stock);
		t.putIntArray("besoins", besoins(c));
		ListNBT l = new ListNBT();
		for (Chantier ch : c.chantiers)
			l.add(ch.ecrire());
		t.put("chantiers", l);
		ListNBT g = new ListNBT();
		for (Habitant h : c.habitants) {
			CompoundNBT x = new CompoundNBT();
			x.putInt("id", h.id);
			x.putString("nom", h.nom);
			x.putByte("car", (byte) h.caractere.ordinal());
			x.putByte("act", (byte) h.activite.ordinal());
			x.putByte("faim", (byte) h.faim);
			x.putByte("moral", (byte) h.moral);
			x.putBoolean("lit", h.maison != 0);
			x.putInt("maison", h.maison);
			x.putByte("visage", (byte) h.visage);
			x.putByte("vie", (byte) h.vie);
			x.putBoolean("aventure", h.aventure != null);
			x.putInt("poste", h.poste);
			x.putString("peuple", h.peuple);
			x.putInt("voulu", h.voulu);
			x.putByte("rang", (byte) h.rang);
			x.putInt("manques", h.manques);
			x.putString("fait", h.activite == Habitant.Activite.TRAVAILLE ? h.fait : "");
			x.putLong("pos", h.pos.toLong());
			g.add(x);
		}
		t.put("habitants", g);
		int lits = 0;
		ServerWorld w = monde(net.minecraftforge.fml.server.ServerLifecycleHooks.getCurrentServer(), c.dim);
		if (w != null)
			lits = Habitants.lits(w, c).size() + Aventures.lits(c);
		t.putInt("lits", lits);
		t.putBoolean("mairie", Habitants.trouver(c, Batiment.HOTEL_DE_VILLE) != null);
		Metiers.resume(t, c);
		return t;
	}

	// ---------------------------------------------------------------- travail

	@SubscribeEvent
	public static void onTick(TickEvent.ServerTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		MinecraftServer s = net.minecraftforge.fml.server.ServerLifecycleHooks.getCurrentServer();
		if (s == null)
			return;
		int tic = s.getTickCounter();
		if (tic % 60 == 0) // la mini-carte de chaque joueur montre sa propre cite
			for (ServerPlayerEntity p : s.getPlayerList().getPlayers()) {
				Territoires.Cite c = Territoires.citeDe(s, p.getUniqueID());
				boolean ici = c != null && c.dim.equals(p.world.getDimensionKey().getLocation().toString());
				if (ici || SUR_CARTE.contains(p.getUniqueID()))
					GuildeReseau.envoyer(p, GuildeReseau.CARTE_CITE, ici ? resume(new CompoundNBT(), c) : new CompoundNBT());
				if (ici)
					SUR_CARTE.add(p.getUniqueID());
				else
					SUR_CARTE.remove(p.getUniqueID());
			}
		for (Territoires.Cite c : Territoires.cites(s)) {
			if (c.chantiers.isEmpty())
				continue;
			boolean ouvert = false;
			int builder = 0, aide = 0;
			for (Chantier ch : c.chantiers) {
				if (ch.sert() && ch.bat == Batiment.BUILDER)
					builder = Math.max(builder, ch.niveauUtile());
				ouvert |= !ch.fini;
				if (!ch.fini && ch.aide > tic)
					aide = Math.max(aide, ch.aides); // un builder est sur place
			}
			if (!ouvert || builder + aide == 0 && tic % 2 != 0)
				continue;
			ServerWorld w = monde(s, c.dim);
			if (w == null)
				continue;
			// le mortier royal : la part de bloc en trop se pose un tic sur quelques-uns
			int centiemes = Math.max(1, builder + aide) * (100 + c.registre.bibliotheque.gain(Bibliotheque.Recherche.MORTIER));
			int blocs = centiemes / 100 + (tic * 37 % 100 < centiemes % 100 ? 1 : 0);
			for (int pas = 0; pas < blocs; pas++)
				for (Chantier ch : c.chantiers)
					if (!ch.fini && Terrain.charge(w, ch) && avancer(w, c, ch)) {
						Territoires.garder(s);
						break;
					}
		}
		if (tic % 10 == 0 && !VUES.isEmpty())
			VUES.removeIf(id -> {
				ServerPlayerEntity p = s.getPlayerList().getPlayerByUUID(id);
				Territoires.Cite c = p == null ? null : Territoires.citeDe(s, id);
				if (c == null)
					return true;
				envoyer(p, c, false);
				return false;
			});
	}

	static ServerWorld monde(MinecraftServer s, String dim) {
		for (ServerWorld w : s.getWorlds())
			if (w.getDimensionKey().getLocation().toString().equals(dim))
				return w;
		return null;
	}

	/** Un pas de travail. Faux si ce chantier attend des materiaux. */
	private static boolean avancer(ServerWorld w, Territoires.Cite c, Chantier ch) {
		Modele m = ch.modele();
		if (m == null)
			return false;
		int colonnes = ch.colonnes();
		if (ch.etape < colonnes) {
			for (int i = 0; i < 3 && ch.etape < colonnes; i++)
				colonne(w, c, ch, m, ch.etape++);
			return true;
		}
		if (ch.agrandit && ch.etape == colonnes) { // on ne demonte rien tant que tout n'est pas la : le batiment reste entier et utilisable
			int[] r = ch.reste();
			for (int f = 0; f < r.length; f++)
				if (r[f] > c.stock[f]) {
					manque(w, c, ch, FAMILLES[f]);
					return false;
				}
			for (Map.Entry<Item, Integer> x : ch.resteSpecial().entrySet())
				if (c.reserve.getOrDefault(cle(x.getKey()), 0) < x.getValue()) {
					manque(w, c, ch, new ItemStack(x.getKey()).getDisplayName().getString());
					return false;
				}
		}
		int demolis = 0;
		for (int saut = 0; saut < 300 && ch.etape - colonnes < m.blocs.size(); saut++) {
			Modele.Bloc b = m.blocs.get(ch.etape - colonnes);
			BlockPos p = ch.monde(m, b.p);
			BlockState voulu = ch.etat(b.etat), la = w.getBlockState(p);
			if (ch.agrandit && b.etat.getBlock() == Blocks.GRASS_BLOCK)
				voulu = surface(ch);
			else if (ch.agrandit && ch.bat.pilotis() && voulu.getMaterial() == Material.AIR && (dansLEau(w, p.north()) || dansLEau(w, p.south()) || dansLEau(w, p.east()) || dansLEau(w, p.west())))
				voulu = Blocks.WATER.getDefaultState(); // un pilotis enleve : l'eau revient
			if (b.etat.getBlock() instanceof HotelDeVilleBlock) {
				// le bloc de la cite ne se remplace jamais : on le tourne seulement vers la facade
				if (la.getBlock() == voulu.getBlock() && la != voulu)
					w.setBlockState(p, voulu, SANS_VOISINS);
				ch.etape++;
				continue;
			}
			if ((ch.agrandit || ch.repare && la.getBlock() instanceof net.minecraft.block.DoorBlock) && la.getBlock() == voulu.getBlock() && la != voulu)
				w.setBlockState(p, voulu, SANS_VOISINS); // le meme bloc, tourne autrement
			if (la.getBlock() == voulu.getBlock() || p.equals(c.pos) || la.getBlockHardness(w, p) < 0 || mieux(voulu, la)) {
				ch.etape++;
				continue;
			}
			for (int f = 0; f < b.cout.length; f++)
				if (b.cout[f] > c.stock[f]) {
					manque(w, c, ch, FAMILLES[f]);
					return false;
				}
			if (b.nombre > 0) {
				int reste = c.reserve.getOrDefault(cle(b.special), 0) - b.nombre;
				if (reste < 0) {
					manque(w, c, ch, new ItemStack(b.special).getDisplayName().getString());
					return false;
				}
				if (reste == 0)
					c.reserve.remove(cle(b.special));
				else
					c.reserve.put(cle(b.special), reste);
			}
			for (int f = 0; f < b.cout.length; f++)
				c.stock[f] -= b.cout[f];
			if ((ch.agrandit || ch.repare) && la.getMaterial() != Material.AIR) {
				boolean duPlan = b.ancien != null && la.getBlock() == Bois.changer(b.ancien.getDefaultState(), ch.murs, ch.toits).getBlock();
				if (la.hasTileEntity() || !duPlan && b.p.getY() > ch.sol() && !la.getMaterial().isLiquid() && !la.getMaterial().isReplaceable()) {
					mettreDeCote(w, ch, p, la, duPlan);
					la = Blocks.AIR.getDefaultState();
				}
			}
			mettre(w, ch, p, voulu, la);
			if (ch.agrandit && ch.bat.pilotis() && b.p.getY() == 0 && b.ancien != null && b.ancien.isIn(BlockTags.LOGS) && !b.etat.isIn(BlockTags.LOGS))
				for (BlockPos q = p.down(); q.getY() > p.getY() - REMBLAI && w.getBlockState(q).isIn(BlockTags.LOGS); q = q.down()) // l'ancien pilotis, jusqu'au fond
					w.setBlockState(q, dansLEau(w, q.north()) || dansLEau(w, q.south()) || dansLEau(w, q.east()) || dansLEau(w, q.west()) ? Blocks.WATER.getDefaultState() : Blocks.AIR.getDefaultState(), SANS_VOISINS);
			if (ch.bat.pilotis() && b.p.getY() == 0 && b.etat.isIn(BlockTags.LOGS))
				for (BlockPos q = p.down(); q.getY() > p.getY() - REMBLAI && !w.getBlockState(q).getMaterial().blocksMovement(); q = q.down())
					w.setBlockState(q, voulu, SANS_VOISINS); // les pilotis descendent jusqu'au fond
			ch.etape++;
			ch.averti = false;
			if (ch.agrandit && voulu.getMaterial() == Material.AIR && ++demolis < 4)
				continue; // demonter va plus vite que construire
			return true;
		}
		if (ch.etape - colonnes >= m.blocs.size())
			finir(w, c, ch, m);
		return true;
	}

	/** Un bloc va se poser ici : ceux qui s'y trouvent sont mis a cote, du cote de ce point. Jamais mures dedans. */
	static void ecarter(ServerWorld w, BlockPos p, BlockPos vers) {
		for (LivingEntity e : w.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(p), v -> !v.isSpectator() && v.isAlive())) {
			BlockPos d = libre(w, e, vers);
			e.stopRiding();
			e.setPositionAndUpdate(d.getX() + 0.5, d.getY(), d.getZ() + 0.5);
		}
	}

	/** La place libre la plus proche, de preference du cote de ce point. */
	private static BlockPos libre(ServerWorld w, LivingEntity e, BlockPos vers) {
		BlockPos ici = e.getPosition(), mieux = null;
		double note = Double.MAX_VALUE;
		for (int dx = -6; dx <= 6; dx++)
			for (int dz = -6; dz <= 6; dz++) {
				int x = ici.getX() + dx, z = ici.getZ() + dz;
				if (dx == 0 && dz == 0 || !w.isBlockLoaded(new BlockPos(x, 64, z)))
					continue;
				BlockPos q = new BlockPos(x, Terrain.sol(w, x, z) + 1, z);
				double n = Math.sqrt(q.distanceSq(ici)) + Math.sqrt(q.distanceSq(vers));
				if (n < note && Math.abs(q.getY() - ici.getY()) <= 4 && w.getFluidState(q).isEmpty() && w.hasNoCollisions(e, e.getBoundingBox().offset(x + 0.5 - e.getPosX(), q.getY() + 0.01 - e.getPosY(), z + 0.5 - e.getPosZ()))) {
					note = n;
					mieux = q;
				}
			}
		return mieux != null ? mieux : new BlockPos(vers.getX(), Terrain.sol(w, vers.getX(), vers.getZ()) + 1, vers.getZ());
	}

	private static void mettre(ServerWorld w, Chantier ch, BlockPos p, BlockState voulu, BlockState la) {
		if (voulu.getMaterial().blocksMovement())
			ecarter(w, p, ch.devant());
		if (la.hasTileEntity())
			w.destroyBlock(p, true); // un coffre pose entre-temps : son contenu tombe
		w.setBlockState(p, voulu, SANS_VOISINS);
		if (voulu.getMaterial() == Material.AIR)
			return;
		w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, voulu), p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 6, 0.4, 0.4, 0.4, 0);
		if (ch.etape % 3 == 0) {
			SoundType st = voulu.getSoundType();
			w.playSound(null, p, st.getPlaceSound(), SoundCategory.BLOCKS, 0.7F, st.getPitch() * 0.8F);
		}
	}

	private static void manque(ServerWorld w, Territoires.Cite c, Chantier ch, String quoi) {
		if (ch.averti)
			return;
		ch.averti = true;
		ServerPlayerEntity p = w.getServer().getPlayerList().getPlayerByUUID(c.proprietaire);
		if (p != null)
			dire(p, TextFormatting.YELLOW + ch.titre() + " : le chantier attend, il manque de quoi continuer (" + quoi + ").");
	}

	/** Demonter un vieux lit peut emporter la moitie d'un lit deja pose a cote : on remet les moities perdues. */
	private static void completer(ServerWorld w, Chantier ch) {
		Modele plan = Modele.de(ch.bat, ch.niveau);
		if (plan == null)
			return;
		for (Modele.Bloc b : plan.blocs)
			if (b.etat.getBlock() instanceof net.minecraft.block.BedBlock || b.etat.getBlock() instanceof net.minecraft.block.DoorBlock) {
				BlockPos p = ch.monde(plan, b.p);
				if (w.getBlockState(p).getMaterial() == Material.AIR)
					w.setBlockState(p, ch.etat(b.etat), SANS_VOISINS);
			}
	}

	/** Ou etaient les lits de l'hotel de ville, au rez-de-chaussee, avant qu'on les monte (par niveau : x, z dans le plan). */
	private static final int[][][] VIEUX_LITS = {{}, {}, {}, {{2, 18}, {3, 18}, {4, 16}, {4, 17}, {7, 17}, {7, 18}, {8, 17}, {8, 18}},
			{{5, 12}, {5, 13}, {7, 11}, {8, 11}, {7, 16}, {7, 17}, {8, 6}, {8, 7}}, {{1, 19}, {2, 19}, {1, 20}, {2, 20}, {2, 16}, {2, 17}, {2, 21}, {3, 21}}};

	/** Batiments finis avant : leurs lits deviennent ceux de la dimension, et la mairie recoit les siens la ou la place est libre. */
	static void changerLits(ServerWorld w, Territoires.Cite c) {
		for (Chantier ch : c.chantiers) {
			Modele plan = !ch.fini || ch.litsPoses || ch.bat == Batiment.PERSO ? null : Modele.de(ch.bat, ch.niveau);
			if (plan == null || !Terrain.charge(w, ch))
				continue;
			boolean attend = false;
			if (ch.bat == Batiment.HOTEL_DE_VILLE) { // ses lits sont montes a l'etage : ceux du bas s'en vont
				Set<BlockPos> prevus = new HashSet<>();
				for (Modele.Bloc b : plan.blocs)
					if (b.etat.getBlock() instanceof net.minecraft.block.BedBlock)
						prevus.add(ch.monde(plan, b.p));
				for (int[] v : ch.niveau < VIEUX_LITS.length ? VIEUX_LITS[ch.niveau] : new int[0][]) { // un lit mis ailleurs par le joueur reste
					BlockPos q = ch.monde(plan, new BlockPos(v[0], 1, v[1]));
					BlockState s = w.getBlockState(q);
					if (!(s.getBlock() instanceof net.mcreator.lemopemod.pratique.LitLaine) || prevus.contains(q))
						continue;
					if (s.get(net.minecraft.block.BedBlock.OCCUPIED))
						attend = true;
					else
						w.setBlockState(q, Blocks.AIR.getDefaultState(), SANS_VOISINS);
				}
			}
			for (Modele.Bloc b : plan.blocs) {
				boolean lit = b.etat.getBlock() instanceof net.minecraft.block.BedBlock;
				if (!lit && !(ch.bat == Batiment.HOTEL_DE_VILLE && b.etat.getBlock() == Blocks.BARREL))
					continue;
				BlockPos p = ch.monde(plan, b.p);
				BlockState la = w.getBlockState(p), voulu = ch.etat(b.etat);
				if (la.getBlock() == voulu.getBlock())
					continue;
				boolean vieux = lit && la.getBlock() instanceof net.minecraft.block.BedBlock;
				if (vieux && la.get(net.minecraft.block.BedBlock.OCCUPIED))
					attend = true; // on ne reveille personne
				else if (vieux || ch.bat == Batiment.HOTEL_DE_VILLE && la.getMaterial() == Material.AIR && (!lit || moitieLibre(w, p, voulu)))
					w.setBlockState(p, voulu, SANS_VOISINS);
			}
			ch.litsPoses = !attend;
			Territoires.garder(w.getServer());
		}
	}

	/** L'autre moitie du lit a-t-elle aussi sa place ? */
	private static boolean moitieLibre(ServerWorld w, BlockPos p, BlockState lit) {
		net.minecraft.util.Direction d = lit.get(net.minecraft.block.BedBlock.HORIZONTAL_FACING);
		BlockState o = w.getBlockState(p.offset(lit.get(net.minecraft.block.BedBlock.PART) == net.minecraft.state.properties.BedPart.FOOT ? d : d.getOpposite()));
		return o.getMaterial() == Material.AIR || o.getBlock() == lit.getBlock();
	}

	private static void finir(ServerWorld w, Territoires.Cite c, Chantier ch, Modele m) {
		boolean agrandi = ch.agrandit, repare = ch.repare;
		ch.litsPoses = true;
		if (ch.bat == Batiment.HOTEL_DE_VILLE && !agrandi)
			Habitants.installer(w, ch);
		ch.fini = true;
		ch.agrandit = false;
		ch.repare = false;
		if (agrandi || repare) {
			if (ch.bat != Batiment.PERSO) {
				nettoyer(w, c, ch);
				completer(w, ch);
			}
			ranger(w, ch);
		}
		BlockPos d = ch.devant();
		w.playSound(null, d, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.BLOCKS, 0.8F, 1.1F);
		double x = ch.coin.getX() + ch.largeur() / 2.0, z = ch.coin.getZ() + ch.profondeur() / 2.0;
		w.spawnParticle(ParticleTypes.HAPPY_VILLAGER, x, ch.coin.getY() + m.sy / 2.0, z, 80, ch.largeur() / 2.5, m.sy / 3.0, ch.profondeur() / 2.5, 0);
		ServerPlayerEntity p = w.getServer().getPlayerList().getPlayerByUUID(c.proprietaire);
		if (p != null) {
			dire(p, TextFormatting.GOLD + "✦ " + ch.titre() + " : terminé !");
			p.sendMessage(new StringTextComponent(TextFormatting.GOLD + "✦ " + ch.titre() + TextFormatting.YELLOW + (agrandi ? " : le niveau " + ch.niveau + " est terminé !" : " : le bâtiment est terminé !") + TextFormatting.GRAY + " Ses réglages : clic droit sur sa pancarte."), p.getUniqueID());
		}
	}

	// ---------------------------------------------------------------- terrain

	/** Une colonne du terrain : on degage au-dessus, on remblaie en dessous, et on remet la surface. */
	private static void colonne(ServerWorld w, Territoires.Cite c, Chantier ch, Modele m, int n) {
		int x = ch.coin.getX() + n % ch.largeur(), z = ch.coin.getZ() + n / ch.largeur(), y0 = ch.coin.getY();
		int haut = Math.max(y0 + m.sy, Math.min(y0 + DEGAGER, w.getHeight(Heightmap.Type.WORLD_SURFACE, x, z)));
		boolean creuse = Terrain.sol(w, x, z) > y0;
		for (int y = haut; y > y0; y--) {
			BlockPos p = new BlockPos(x, y, z);
			BlockState s = w.getBlockState(p);
			if (s.getMaterial() == Material.AIR || p.equals(c.pos) || s.getBlock() instanceof HotelDeVilleBlock || s.getBlockHardness(w, p) < 0)
				continue;
			if (s.isIn(BlockTags.LOGS))
				c.stock[Modele.BOIS] += 8; // les arbres abattus servent au chantier
			if (s.hasTileEntity())
				w.destroyBlock(p, true);
			else
				w.setBlockState(p, Blocks.AIR.getDefaultState(), SANS_VOISINS);
		}
		if (ch.bat.pilotis())
			return;
		BlockState dessus = surface(ch);
		BlockState dessous = dessus.getMaterial() == Material.ROCK ? dessus : Blocks.DIRT.getDefaultState();
		int fond = y0 - 1;
		while (fond > 1 && fond > y0 - REMBLAI && !porte(w, new BlockPos(x, fond, z)))
			fond--;
		for (int y = fond + 1; y < y0; y++) {
			BlockPos p = new BlockPos(x, y, z);
			if (!w.getBlockState(p).hasTileEntity())
				w.setBlockState(p, dessous, SANS_VOISINS);
		}
		BlockPos p = new BlockPos(x, y0, z);
		BlockState s = w.getBlockState(p);
		if (!s.hasTileEntity() && s.getBlockHardness(w, p) >= 0 && (creuse || !porte(w, p)))
			w.setBlockState(p, dessus, SANS_VOISINS);
		if (n % 4 == 0)
			w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, dessus), x + 0.5, y0 + 1.1, z + 0.5, 8, 0.6, 0.2, 0.6, 0);
		if (n % 9 == 0)
			w.playSound(null, p, dessus.getSoundType().getBreakSound(), SoundCategory.BLOCKS, 0.7F, 0.8F);
	}

	private static BlockState surface(Chantier ch) {
		Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(ch.surface));
		return (b == null || b == Blocks.AIR ? Blocks.GRASS_BLOCK : b).getDefaultState();
	}

	private static boolean dansLEau(ServerWorld w, BlockPos p) {
		return w.getBlockState(p).getBlock() == Blocks.WATER;
	}

	/** Finit tout de suite et sans rien payer tous les chantiers de la cite (commande /guilde batir et essais). Rend leur nombre. */
	public static int toutFinir(ServerWorld w, Territoires.Cite c) {
		int n = 0;
		int[] stock = c.stock.clone();
		Map<String, Integer> reserve = new HashMap<>(c.reserve);
		for (Chantier ch : new java.util.ArrayList<>(c.chantiers)) {
			if (ch.fini || ch.modele() == null || !Terrain.charge(w, ch))
				continue;
			java.util.Arrays.fill(c.stock, 1 << 24);
			ch.resteSpecial().forEach((i, k) -> c.reserve.merge(cle(i), k, Integer::sum));
			for (int i = 0; i < 40000 && !ch.fini && avancer(w, c, ch); i++)
				;
			n += ch.fini ? 1 : 0;
		}
		System.arraycopy(stock, 0, c.stock, 0, stock.length);
		c.reserve.clear();
		c.reserve.putAll(reserve);
		Territoires.garder(w.getServer());
		return n;
	}

	/** Pour les essais : combien de blocs du batiment fini ne sont pas ceux du plan, et les premiers. */
	public static String differences(ServerWorld w, Chantier ch) {
		int n = 0;
		StringBuilder s = new StringBuilder();
		Modele m = ch.modele();
		for (Modele.Bloc b : m.blocs) {
			BlockPos p = ch.monde(m, b.p);
			if (w.getBlockState(p).getBlock() != ch.etat(b.etat).getBlock() && n++ < 4)
				s.append(" ").append(b.p.getX()).append(",").append(b.p.getY()).append(",").append(b.p.getZ()).append(" ").append(ch.etat(b.etat).getBlock().getRegistryName()).append("/")
						.append(w.getBlockState(p).getBlock().getRegistryName());
		}
		return n + s.toString();
	}

	private static boolean porte(ServerWorld w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		return !Terrain.pasLeSol(s) && !s.getMaterial().isLiquid();
	}
}
