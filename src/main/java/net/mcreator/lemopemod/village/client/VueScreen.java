package net.mcreator.lemopemod.village.client;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.Zone;
import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Terrain;
import net.mcreator.lemopemod.village.Route;
import net.mcreator.lemopemod.village.PlanJoueur;
import net.mcreator.lemopemod.village.Modele;
import net.mcreator.lemopemod.village.Metier;
import net.mcreator.lemopemod.village.Habitant;
import net.mcreator.lemopemod.village.Economie;
import net.mcreator.lemopemod.village.Chantier;
import net.mcreator.lemopemod.village.Bois;
import net.mcreator.lemopemod.village.Betail;
import net.mcreator.lemopemod.village.Batiment;
import net.mcreator.lemopemod.village.Aliment;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.GuildeReseau;

import org.lwjgl.opengl.GL11;
import org.lwjgl.glfw.GLFW;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.ArrayList;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * La vue du dessus de la cite : en bas les batiments, a gauche les materiaux, a droite le batiment choisi.
 * Clic : poser. R : tourner. Molette : zoom. Clic droit maintenu : tourner la vue. Touches de marche : se deplacer.
 */
@OnlyIn(Dist.CLIENT)
public class VueScreen extends Screen {
	private static final Theme T = Theme.GUILDE;
	private static final String[] FAMILLES = {"Bois", "Pierre", "Verre", "Laine"};
	private static final ItemStack[] ICONES = {new ItemStack(Items.OAK_LOG), new ItemStack(Items.COBBLESTONE), new ItemStack(Items.GLASS),
			new ItemStack(Items.WHITE_WOOL)};
	/** Les derniers bois choisis servent aux batiments suivants. */
	private static Bois murs = Bois.CHENE, toits = Bois.EPICEA;

	/** Les constructions copiees par le joueur, envoyees par le serveur a l'ouverture. */
	public static final List<PlanJoueur> PLANS = new ArrayList<>();
	/** Le dernier onglet ouvert en bas : nos batiments, ou les plans du joueur. */
	private static boolean mesPlans;

	private final Fantome fantome = new Fantome();
	private final Map<Integer, Fantome> vignettes = new HashMap<>();
	private final List<Chantier> chantiers = new ArrayList<>();
	private BlockPos hotel = BlockPos.ZERO;
	private int rayon = 32, niveau = 1;
	private String nom = "", age = "";
	private int[] stock = new int[Modele.FAMILLES], besoins = new int[Modele.FAMILLES];

	/** Le batiment qu'on est en train de placer, et celui du plan sur lequel on a clique (0 = aucun). */
	private Batiment choix;
	private PlanJoueur choixPlan;
	/** Copie d'une construction : les deux coins, la profondeur sous l'herbe, et la hauteur trouvee { base, sommet }. */
	private boolean copie;
	private BlockPos coinA, coinB;
	private int prof;
	private int[] volume;
	private TextFieldWidget champ;
	private String nomPlan = "";
	private final Map<ItemStack, Integer> speciaux = new LinkedHashMap<>();
	private int choisi;
	/** La liste des habitants : ouverte ou non, son defilement, et celui sur qui on a clique. */
	private boolean voirGens;
	private int defile, choisiGens, lits;
	private boolean mairie;
	private ListNBT gens = new ListNBT();
	/** Champs et enclos : ceux de la cite, celui qu'on est en train de tracer, et celui sur lequel on a clique (0 = aucun). */
	private final List<Zone> zones = new ArrayList<>();
	private Zone.Sorte trace;
	private int choisiZone;
	private List<String> graines = new ArrayList<>();
	/** Le registre : le conseil du bras droit, la production et ce qui ne va pas. */
	private boolean voirRegistre;
	private String conseil = "", brasDroit = "";
	private ListNBT soucis = new ListNBT();
	private CompoundNBT jour = new CompoundNBT(), hier = new CompoundNBT();
	/** Les routes : celles de la cite, le panneau ouvert, celle sur laquelle on a clique, et celle qu'on dessine (avec la hauteur de chaque colonne). */
	private final List<Route> routes = new ArrayList<>();
	private boolean voirRoutes;
	/** Le panneau de la defense, et ce que le serveur en dit. */
	private boolean voirDefense;
	private CompoundNBT raids = new CompoundNBT();
	private int choisiRoute;
	private static Route.Revetement revetement = Route.Revetement.TERRE;
	private static int largeurRoute = 3;
	private Route essaiRoute;
	private int[] solsRoute;
	/** Le panneau « Cite » : bonheur, tresor, impot et lois. */
	private boolean voirCite;
	/** Essai visuel : la loi dont on montre l'aide. */
	public int montre = -1;
	private CompoundNBT eco = new CompoundNBT();
	private int tour = 2, dy;
	private Chantier essai;
	private String refus;
	private int ecart;
	private BlockPos vise;
	private BlockPos force; // essai visuel : place de la souris
	private String message = "";
	private long finMessage;
	private boolean aTourne;
	/** Ouverte depuis un batiment : celui qu'on montre en arrivant. */
	private static Chantier depuis;
	private static BlockPos arrivee;
	private static java.util.function.Consumer<VueScreen> ensuite;
	private int[][] frontiere;

	public VueScreen() {
		super(new StringTextComponent("Vue du dessus"));
	}

	/** Depuis la fenetre d'un batiment : la vue s'ouvre dessus. */
	static void ouvrirSur(BlockPos hotel, Chantier c) {
		depuis = c;
		arrivee = null;
		ensuite = null;
		VillageReseau.ouvrir(hotel);
	}

	/** Depuis le menu du royaume : la vue s'ouvre la (null : sur l'hotel de ville), puis fait ce geste (null : rien). */
	static void ouvrirPuis(BlockPos hotel, BlockPos ou, java.util.function.Consumer<VueScreen> geste) {
		depuis = null;
		arrivee = ou;
		ensuite = geste;
		VillageReseau.ouvrir(hotel);
	}

	public static void recevoir(int type, CompoundNBT t) {
		Minecraft mc = Minecraft.getInstance();
		VueScreen v = mc.currentScreen instanceof VueScreen ? (VueScreen) mc.currentScreen : null;
		if (type == GuildeReseau.VUE_MESSAGE) {
			if (v != null && t.contains("graines")) {
				v.graines = new ArrayList<>();
				for (int i = 0; i < t.getList("graines", 8).size(); i++)
					v.graines.add(t.getList("graines", 8).getString(i));
			} else if (v != null) {
				v.message = t.getString("message");
				v.finMessage = System.currentTimeMillis() + 5000;
			}
			return;
		}
		if (type == GuildeReseau.VUE_PLAN) {
			if (t.getBoolean("debut"))
				PLANS.clear();
			else {
				PlanJoueur pl = PlanJoueur.lire(t);
				if (pl != null)
					PLANS.add(pl);
			}
			if (v != null) {
				v.vise = null;
				if (v.choixPlan != null)
					v.choixPlan = PlanJoueur.parId(PLANS, v.choixPlan.id);
				if (v.choixPlan == null && v.choix == Batiment.PERSO)
					v.choix = null;
				v.init(mc, v.width, v.height);
			}
			return;
		}
		if (v == null) {
			if (!t.getBoolean("ouvre"))
				return;
			v = new VueScreen();
			v.lire(t);
			v.choisi = depuis == null ? 0 : depuis.id;
			mc.displayGuiScreen(v);
			VueDuDessus.ouvrir(v.hotel, v.rayon);
			if (depuis != null) {
				VueDuDessus.fx = depuis.coin.getX() + depuis.largeur() / 2.0;
				VueDuDessus.fz = depuis.coin.getZ() + depuis.profondeur() / 2.0;
			}
			depuis = null;
			if (arrivee != null) {
				VueDuDessus.fx = arrivee.getX() + 0.5;
				VueDuDessus.fz = arrivee.getZ() + 0.5;
			}
			arrivee = null;
			java.util.function.Consumer<VueScreen> geste = ensuite;
			ensuite = null;
			if (geste != null)
				geste.accept(v);
		} else
			v.lire(t);
	}

	private void lire(CompoundNBT t) {
		hotel = BlockPos.fromLong(t.getLong("pos"));
		if (rayon != t.getInt("rayon"))
			frontiere = null;
		rayon = t.getInt("rayon");
		niveau = t.getInt("niveau");
		nom = t.getString("nom");
		age = t.getString("age");
		if (t.getIntArray("stock").length == Modele.FAMILLES)
			stock = t.getIntArray("stock");
		if (t.getIntArray("besoins").length == Modele.FAMILLES)
			besoins = t.getIntArray("besoins");
		int avant = chantiers.size();
		boolean finiAvant = choisi() != null && choisi().fini;
		chantiers.clear();
		ListNBT l = t.getList("chantiers", 10);
		for (int i = 0; i < l.size(); i++) {
			Chantier c = Chantier.lire(l.getCompound(i), PLANS);
			if (c != null)
				chantiers.add(c);
		}
		speciaux.clear();
		ListNBT sp = t.getList("speciaux", 10);
		for (int i = 0; i < sp.size(); i++)
			speciaux.put(new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(sp.getCompound(i).getString("id")))), sp.getCompound(i).getInt("n"));
		int gensAvant = gens.size(), litsAvant = lits, soucisAvant = soucis.size(), zonesAvant = zones.size();
		String posteAvant = posteChoisi();
		zones.clear();
		for (int i = 0; i < t.getList("zones", 10).size(); i++) {
			Zone z = Zone.lire(t.getList("zones", 10).getCompound(i));
			if (z != null)
				zones.add(z);
		}
		if (zone() == null)
			choisiZone = 0;
		int routesAvant = routes.size(), impotAvant = eco.getInt("impot"), decretsAvant = eco.getInt("decrets");
		boolean richeAvant = eco.getInt("tresor") > 0;
		int bonheurAvant = eco.getInt("bonheur");
		routes.clear();
		for (int i = 0; i < t.getList("routes", 10).size(); i++) {
			Route x = Route.lire(t.getList("routes", 10).getCompound(i));
			if (x != null)
				routes.add(x);
		}
		if (route() == null)
			choisiRoute = 0;
		eco = t.getCompound("eco");
		CompoundNBT raidsAvant = raids;
		raids = t.getCompound("raids");
		boolean change = routesAvant != routes.size() || impotAvant != eco.getInt("impot") || decretsAvant != eco.getInt("decrets") || richeAvant != eco.getInt("tresor") > 0 || bonheurAvant != eco.getInt("bonheur") || !raidsAvant.equals(raids);
		soucis = t.getList("soucis", 10);
		conseil = t.getString("conseil");
		brasDroit = t.getString("brasDroit");
		jour = t.getCompound("jour");
		hier = t.getCompound("hier");
		gens = t.getList("habitants", 10);
		lits = t.getInt("lits");
		mairie = t.getBoolean("mairie");
		defile = Math.max(0, Math.min(defile, gens.size() - visibles()));
		vise = null; // recalculer la place
		if (minecraft != null && (change || avant != chantiers.size() || gensAvant != gens.size() || litsAvant != lits || soucisAvant != soucis.size() || zonesAvant != zones.size() || !posteAvant.equals(posteChoisi()) || finiAvant != (choisi() != null && choisi().fini)))
			init(minecraft, width, height);
	}

	private Route route() {
		for (Route x : routes)
			if (x.id == choisiRoute && choisiRoute != 0)
				return x;
		return null;
	}

	private Zone zone() {
		for (Zone z : zones)
			if (z.id == choisiZone)
				return z;
		return null;
	}

	/** L'habitant choisi dans la liste, ou null. */
	private CompoundNBT gensChoisi() {
		for (int i = 0; i < gens.size(); i++)
			if (gens.getCompound(i).getInt("id") == choisiGens && choisiGens != 0)
				return gens.getCompound(i);
		return null;
	}

	private String posteChoisi() {
		CompoundNBT g = gensChoisi();
		return g == null ? "" : g.getInt("poste") + "/" + g.getInt("voulu");
	}

	private Chantier parId(int id) {
		for (Chantier c : chantiers)
			if (id != 0 && c.id == id)
				return c;
		return null;
	}

	private Chantier choisi() {
		for (Chantier c : chantiers)
			if (c.id == choisi)
				return c;
		return null;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		VueDuDessus.fermer();
		fantome.vider();
		vignettes.values().forEach(Fantome::vider);
		vignettes.clear();
		if (minecraft != null && minecraft.getConnection() != null)
			VillageReseau.demander(VillageReseau.FERMER, new CompoundNBT());
		super.onClose();
	}

	// ---------------------------------------------------------------- places

	private int nombre() {
		return mesPlans ? Math.min(PLANS.size(), PlanJoueur.NOMBRE_MAX) : Batiment.cartes().length;
	}

	private int carte() {
		return Math.min(48, (width - 10) / Batiment.cartes().length - 2);
	}

	private int carteX(int i) {
		int pas = carte() + 2;
		return (width - Math.max(1, nombre()) * pas + 2) / 2 + i * pas;
	}

	private int carteY() {
		return height - carte() - 6;
	}

	/** Le numero de la carte sous la souris, ou -1. */
	private int carteSous(double mx, double my) {
		if (my >= carteY() && my < carteY() + carte())
			for (int i = 0; i < nombre(); i++)
				if (mx >= carteX(i) && mx < carteX(i) + carte())
					return i;
		return -1;
	}

	private static final int PG = 128, PD = 142, HG = 104;
	/** Habitants montres a la fois, et hauteur d'une ligne. */
	private static final int GENS = 7, LIGNE = 21;
	/** Hauteur de la ligne « metier » sous la liste, et du panneau du registre. */
	private static final int METIER = 27, REGISTRE = 150, CITE = 182, DEFENSE = 158;

	/** Combien de lignes tiennent au-dessus des cartes. */
	private int visibles() {
		return Math.max(2, Math.min(GENS, (carteY() - 18 - 26 - 34 - METIER) / LIGNE));
	}

	private int hauteurDroite() {
		return choix != null ? 122 : copie ? 112 : trace != null ? 62 : voirRoutes ? 106 : voirDefense ? DEFENSE : voirCite ? CITE : route() != null ? 58 : voirGens ? 34 + visibles() * LIGNE + METIER : voirRegistre ? REGISTRE : zone() != null ? 76
				: 64 + hauteurMetier(choisi()) + (plusGrand(choisi()) ? 58 : 0) + (choisi() != null && !choisi().fini ? 10 : 0);
	}

	/** La partie « metier » du panneau d'un batiment : qui y travaille, et le bouton pour tracer un terrain. */
	private static int hauteurMetier(Chantier c) {
		return c == null || !c.fini || Metier.de(c.bat) == null ? 0 : sorte(c) == null && bouton(c.bat) == null ? 11 : 28;
	}

	/** Le bouton d'un batiment qui a sa propre fenetre, ou null. Une ligne ici, et une dans « ouvrir ». */
	static String bouton(Batiment b) {
		switch (b) {
			case COMPTOIR :
				return "Choisir ce qu'on vend";
			case ATELIER :
				return "Passer commande au Rat";
			case FILATURE :
				return "Commander un tissage";
			case GARDE :
				return "Équiper les gardes";
			case FUMOIR :
				return "Choisir la viande";
			case LABORATOIRE :
				return "Passer commande";
			case BIBLIOTHEQUE :
				return "Choisir une recherche";
			case RELAIS :
				return "Voir les arrêts";
			case TAVERNE :
				return "Voir les voyageurs";
			case GUILDE :
				return "Équipes et missions";
			default :
				return null;
		}
	}

	static void ouvrir(Batiment b) {
		switch (b) {
			case COMPTOIR :
				CaravaneScreen.demander("ouvrir", 0);
				break;
			case ATELIER :
				AtelierTerrierScreen.demander("ouvrir", 0);
				break;
			case FILATURE :
				FilatureScreen.demander("ouvrir", 0);
				break;
			case GARDE :
				GardesScreen.ouvrir(0);
				break;
			case FUMOIR :
				FumoirScreen.demander("ouvrir", 0);
				break;
			case LABORATOIRE :
				LaboratoireScreen.demander("ouvrir", 0);
				break;
			case BIBLIOTHEQUE :
				BibliothequeScreen.demander("ouvrir", 0);
				break;
			case RELAIS :
				RelaisScreen.ouvrir();
				break;
			case TAVERNE :
			case GUILDE :
				AventuresScreen.demander("ouvrir", 0, b == Batiment.TAVERNE ? 0 : 1);
				break;
			default :
		}
	}

	private static Zone.Sorte sorte(Chantier c) {
		for (Zone.Sorte x : Zone.Sorte.values())
			if (x.bat == c.bat)
				return x;
		return null;
	}

	/** Un panneau est-il ouvert a droite ? */
	private boolean aDroite() {
		return choix != null || copie || trace != null || voirRoutes || voirDefense || voirCite || route() != null || voirGens || voirRegistre || zone() != null || choisi() != null;
	}

	/** Peut-on lui proposer un niveau de plus ? */
	private static boolean plusGrand(Chantier c) {
		return c != null && c.fini && c.niveau < c.bat.niveaux();
	}

	private boolean surInterface(double mx, double my) {
		return my >= carteY() - 4 || mx < 6 + PG && my < 6 + HG + 54 || aDroite() && mx >= width - PD - 6 && my < 26 + hauteurDroite()
				|| mx >= width - 70 && my < 24;
	}

	@Override
	protected void init() {
		addButton(new LemopeButton(width - 66, 6, 60, 16, "Quitter", LemopeButton.Style.SECONDAIRE, T, b -> closeScreen()));
		addButton(new LemopeButton(10, HG - 14, 66, 16, "Déposer", LemopeButton.Style.OR, T, b -> VillageReseau.demander(VillageReseau.DEPOSER, new CompoundNBT())));
		addButton(new LemopeButton(78, HG - 14, 52, 16, "Reprendre", LemopeButton.Style.SECONDAIRE, T, b -> VillageReseau.demander(VillageReseau.REPRENDRE, new CompoundNBT())));
		int gy = 6 + HG + 3;
		addButton(new LemopeButton(6, gy, PG / 2 - 1, 14, "Bâtiments", mesPlans ? LemopeButton.Style.SECONDAIRE : LemopeButton.Style.PRINCIPAL, T, b -> onglet(false)));
		addButton(new LemopeButton(6 + PG / 2 + 1, gy, PG / 2 - 1, 14, "Mes plans", mesPlans ? LemopeButton.Style.PRINCIPAL : LemopeButton.Style.SECONDAIRE, T, b -> onglet(true)));
		addButton(new LemopeButton(6, gy + 16, PG / 2 - 1, 14, "Copier", copie ? LemopeButton.Style.PRINCIPAL : LemopeButton.Style.SECONDAIRE, T, b -> commencerCopie()));
		addButton(new LemopeButton(6 + PG / 2 + 1, gy + 16, PG / 2 - 1, 14, "Routes, murs", voirRoutes ? LemopeButton.Style.PRINCIPAL : LemopeButton.Style.SECONDAIRE, T, b -> voirRoutes(!voirRoutes)));
		addButton(new LemopeButton(6, gy + 32, PG, 16, "Menu du royaume", LemopeButton.Style.OR, T, b -> RoyaumeScreen.demander()));
		champ = null;
		int x = width - PD - 6, y = 26;
		if (choix != null) {
			if (choix == Batiment.PERSO)
				addButton(new LemopeButton(x + 8, y + 60, PD - 16, 14, "Oublier ce plan", LemopeButton.Style.DANGER, T, b -> {
					agir(VillageReseau.OUBLIER, choixPlan.id);
					choisir(null);
				}));
			else {
				bois(x, y + 34, true);
				bois(x, y + 60, false);
			}
			addButton(new LemopeButton(x + 8, y + 82, 20, 14, "−", LemopeButton.Style.SECONDAIRE, T, b -> hauteur(-1)));
			addButton(new LemopeButton(x + PD - 28, y + 82, 20, 14, "+", LemopeButton.Style.SECONDAIRE, T, b -> hauteur(1)));
			addButton(new LemopeButton(x + 8, y + 101, 60, 14, "Tourner (R)", LemopeButton.Style.SECONDAIRE, T, b -> pivoter()));
			addButton(new LemopeButton(x + PD - 68, y + 101, 60, 14, "Annuler", LemopeButton.Style.SECONDAIRE, T, b -> choisir(null)));
		} else if (copie) {
			if (coinB != null) {
				champ = new TextFieldWidget(font, x + 9, y + 33, PD - 18, 14, new StringTextComponent("Nom du plan"));
				champ.setMaxStringLength(PlanJoueur.NOM_MAX);
				champ.setText(nomPlan);
				champ.setResponder(t -> nomPlan = t);
				children.add(champ);
				addButton(new LemopeButton(x + 8, y + 54, 20, 14, "−", LemopeButton.Style.SECONDAIRE, T, b -> creuser(-1)));
				addButton(new LemopeButton(x + PD - 28, y + 54, 20, 14, "+", LemopeButton.Style.SECONDAIRE, T, b -> creuser(1)));
				addButton(new LemopeButton(x + 8, y + 74, PD - 16, 14, "Enregistrer le plan", LemopeButton.Style.OR, T, b -> enregistrer()));
			}
			addButton(new LemopeButton(x + 8, y + 92, PD - 16, 14, "Annuler", LemopeButton.Style.SECONDAIRE, T, b -> finirCopie()));
		} else if (trace != null) {
			addButton(new LemopeButton(x + 8, y + 42, PD - 16, 14, "Annuler", LemopeButton.Style.SECONDAIRE, T, b -> tracer(null)));
		} else if (voirRoutes) {
			addButton(new LemopeButton(x + 8, y + 20, 16, 14, "<", LemopeButton.Style.SECONDAIRE, T, b -> revetement(-1)));
			addButton(new LemopeButton(x + PD - 24, y + 20, 16, 14, ">", LemopeButton.Style.SECONDAIRE, T, b -> revetement(1)));
			if (!revetement.mur) {
				addButton(new LemopeButton(x + 8, y + 38, 20, 14, "−", LemopeButton.Style.SECONDAIRE, T, b -> largeurRoute(-2)));
				addButton(new LemopeButton(x + PD - 28, y + 38, 20, 14, "+", LemopeButton.Style.SECONDAIRE, T, b -> largeurRoute(2)));
			}
			addButton(new LemopeButton(x + 8, y + 86, PD - 16, 14, coinA == null ? "Fermer" : "Annuler", LemopeButton.Style.SECONDAIRE, T, b -> voirRoutes(coinA != null)));
		} else if (voirDefense) {
			addButton(new LemopeButton(x + 8, y + 106, PD - 16, 14, raids.getBoolean("exercice") ? "Arrêter l'exercice" : "Exercice d'attaque", LemopeButton.Style.OR, T, b -> raid("exercice")));
			addButton(new LemopeButton(x + 8, y + 122, PD - 16, 14, "Tracer un mur", LemopeButton.Style.PRINCIPAL, T, b -> tracerMur()));
			addButton(new LemopeButton(x + 8, y + 138, PD - 16, 14, raids.getBoolean("actifs") ? "Raids : oui" : "Raids : non", LemopeButton.Style.SECONDAIRE, T, b -> raid("choix")));
		} else if (voirCite) {
			int i = Math.floorMod(eco.getInt("impot"), Economie.Impot.values().length);
			LemopeButton p = new LemopeButton(x + PD - 50, y + 65, 42, 14, "Prendre", LemopeButton.Style.OR, T, b -> VillageReseau.demander(VillageReseau.TRESOR, new CompoundNBT()));
			p.active = eco.getInt("tresor") > 0;
			addButton(p);
			LemopeButton moins = new LemopeButton(x + 38, y + 82, 16, 14, "<", LemopeButton.Style.SECONDAIRE, T, b -> impot(i - 1)), plus = new LemopeButton(x + PD - 24, y + 82, 16, 14, ">", LemopeButton.Style.SECONDAIRE, T, b -> impot(i + 1));
			moins.active = i > 0;
			plus.active = i < Economie.Impot.values().length - 1;
			addButton(moins);
			addButton(plus);
			for (Economie.Decret d : Economie.Decret.values()) {
				boolean oui = (eco.getInt("decrets") >> d.ordinal() & 1) != 0;
				addButton(new LemopeButton(x + 8, y + 113 + d.ordinal() * 16, PD - 16, 14, (oui ? "✔ " : "") + d.titre, oui ? LemopeButton.Style.OR : LemopeButton.Style.SECONDAIRE, T, b -> decret(d)));
			}
		} else if (route() != null) {
			addButton(new LemopeButton(x + 8, y + 37, PD - 16, 14, "Effacer", LemopeButton.Style.DANGER, T, b -> agir(VillageReseau.EFFACER_ROUTE, choisiRoute)));
		} else if (voirGens) {
			CompoundNBT g = gensChoisi();
			if (g != null) {
				int my = y + 32 + visibles() * LIGNE;
				addButton(new LemopeButton(x + 6, my, 16, 14, "<", LemopeButton.Style.SECONDAIRE, T, b -> metier(-1)));
				addButton(new LemopeButton(x + PD - 22, my, 16, 14, ">", LemopeButton.Style.SECONDAIRE, T, b -> metier(1)));
			}
		} else if (voirRegistre) {
			return;
		} else if (zone() != null) {
			addButton(new LemopeButton(x + 8, y + 32, 16, 14, "<", LemopeButton.Style.SECONDAIRE, T, b -> choisirZone(-1)));
			addButton(new LemopeButton(x + PD - 24, y + 32, 16, 14, ">", LemopeButton.Style.SECONDAIRE, T, b -> choisirZone(1)));
			addButton(new LemopeButton(x + 8, y + 54, PD - 16, 14, "Effacer", LemopeButton.Style.DANGER, T, b -> agir(VillageReseau.EFFACER, choisiZone)));
		} else if (choisi() != null) {
			Chantier c = choisi();
			if (hauteurMetier(c) > 11)
				addButton(new LemopeButton(x + 8, y + 54, PD - 16, 14, bouton(c.bat) != null ? bouton(c.bat) : sorte(c) == Zone.Sorte.CHAMP ? "Tracer un champ" : "Tracer un enclos", LemopeButton.Style.PRINCIPAL, T, b -> {
					if (bouton(c.bat) != null)
						ouvrir(c.bat);
					else
						tracer(sorte(c));
				}));
			y += hauteurMetier(c);
			if (plusGrand(c)) {
				LemopeButton a = new LemopeButton(x + 8, y + 88, PD - 16, 14, "Améliorer", LemopeButton.Style.OR, T, b -> agir(VillageReseau.AMELIORER, c.id));
				a.active = niveau > c.niveau;
				addButton(a);
				y += 58;
			}
			y += c.fini ? 0 : 10;
			LemopeButton r = new LemopeButton(x + 8, y + 46, PD / 2 - 9, 14, "Réparer", LemopeButton.Style.SECONDAIRE, T, b -> agir(VillageReseau.REPARER, c.id));
			r.active = c.fini;
			addButton(r);
			addButton(new LemopeButton(x + PD / 2 + 1, y + 46, PD / 2 - 9, 14, "Retirer", LemopeButton.Style.DANGER, T, b -> {
				agir(VillageReseau.RETIRER, c.id);
				choisi = 0;
			}));
		}
	}

	// ---------------------------------------------------------------- routes et cite

	/** Ferme tous les panneaux de droite. */
	private void toutFermer() {
		choix = null;
		choixPlan = null;
		copie = voirGens = voirRegistre = voirRoutes = voirDefense = voirCite = false;
		trace = null;
		choisi = choisiZone = choisiGens = choisiRoute = 0;
		coinA = coinB = null;
		volume = null;
		essaiRoute = null;
		vise = null;
	}

	public void voirRoutes(boolean oui) {
		toutFermer();
		voirRoutes = oui;
		init(minecraft, width, height);
	}

	public void voirCite(boolean oui) {
		toutFermer();
		voirCite = oui;
		init(minecraft, width, height);
	}

	public void voirDefense(boolean oui) {
		toutFermer();
		voirDefense = oui;
		init(minecraft, width, height);
	}

	void tracerMur() {
		if (!revetement.mur)
			revetement = niveau >= 3 ? Route.Revetement.REMPART : Route.Revetement.PALISSADE;
		voirRoutes(true);
	}

	public void raid(String op) {
		CompoundNBT t = new CompoundNBT();
		t.putString("op", op);
		VillageReseau.demander(VillageReseau.RAID, t);
	}

	private void panneauDefense(MatrixStack ms) {
		int x = width - PD - 6, y = 26, force = raids.getInt("force"), d = raids.getInt("defenseurs"), portes = raids.getInt("portes");
		panneau(ms, x, y, PD, hauteurDroite());
		font.drawStringWithShadow(ms, "Défense", x + 8, y + 6, Theme.OR_CLAIR);
		lignes(ms, raids.getString("etat"), x + 8, y + 19, 3, 9, raids.getBoolean("alerte") ? 0xFFFF7060 : T.text);
		LemopeUI.small(ms, font, "Force de la bande : " + force, x + 8, y + 48, T.text);
		LemopeUI.small(ms, font, "Défenseurs : " + d + (d == 0 ? " (tour de garde, guilde)" : ""), x + 8, y + 57, d * 4 >= force ? 0xFF70D080 : 0xFFFFA050);
		LemopeUI.small(ms, font, portes == 0 ? "Pas de mur" : "Portes qui se ferment : " + portes, x + 8, y + 66, portes == 0 ? T.muted : 0xFF70D080);
		LemopeUI.small(ms, font, "Attaques repoussées " + raids.getInt("gagnes") + ", subies " + raids.getInt("perdus"), x + 8, y + 75, T.muted);
		lignes(ms, raids.getString("dernier"), x + 8, y + 85, 2, 9, T.muted);
	}

	public void revetement(int pas) {
		revetement = Route.Revetement.values()[Math.floorMod(revetement.ordinal() + pas, Route.Revetement.values().length)];
		vise = null;
	}

	public void largeurRoute(int pas) {
		largeurRoute = Math.max(1, Math.min(5, largeurRoute + pas));
		vise = null;
	}

	private void impot(int n) {
		CompoundNBT t = new CompoundNBT();
		t.putInt("n", n);
		VillageReseau.demander(VillageReseau.IMPOT, t);
	}

	public void decret(Economie.Decret d) {
		CompoundNBT t = new CompoundNBT();
		t.putInt("n", d.ordinal());
		VillageReseau.demander(VillageReseau.DECRET, t);
	}

	/** Un clic pour une route : le debut, puis la fin ; la route suivante part de la. */
	private void coinRoute(BlockPos p) {
		if (coinA != null) {
			CompoundNBT t = new CompoundNBT();
			t.putInt("xa", coinA.getX());
			t.putInt("za", coinA.getZ());
			t.putInt("xb", p.getX());
			t.putInt("zb", p.getZ());
			t.putInt("largeur", largeurRoute);
			t.putString("sol", revetement.name());
			VillageReseau.demander(VillageReseau.ROUTE, t);
		}
		coinA = coinA == null ? p : null;
		essaiRoute = null;
		init(minecraft, width, height);
	}

	/** Essai visuel : une route, comme si on cliquait aux deux bouts. */
	public void route(int xa, int za, int xb, int zb) {
		coinA = null;
		coinRoute(new BlockPos(xa, 64, za));
		coinRoute(new BlockPos(xb, 64, zb));
	}

	private void panneauRoutes(MatrixStack ms) {
		int x = width - PD - 6, y = 26;
		panneau(ms, x, y, PD, hauteurDroite());
		font.drawStringWithShadow(ms, revetement.mur ? "Murs" : "Routes", x + 8, y + 6, Theme.OR_CLAIR);
		LemopeUI.small(ms, font, routes.size() + " / " + Route.NOMBRE, x + PD - 34, y + 7, T.muted);
		LemopeUI.textCentered(ms, font, revetement.titre, x + PD / 2, y + 23, T.text);
		LemopeUI.textCentered(ms, font, revetement.mur ? "Épaisseur " + revetement.epais : "Largeur " + largeurRoute, x + PD / 2, y + 41, T.text);
		boolean tot = revetement.age > niveau;
		LemopeUI.small(ms, font, tot ? "À partir de l'âge « " + Territoires.AGES[revetement.age - 1] + " »." : revetement.mur ? "Porte là où passe une route." : "On y marche " + Math.round(revetement.vitesse * 100 - 100) + " % plus vite.", x + 8, y + 57, tot ? 0xFFFFA050 : 0xFF70D080);
		String nom = revetement.famille == Modele.BOIS ? "bois" : "pierre";
		int enStock = stock[revetement.famille];
		String t = revetement.cout == 0 ? "Gratuit." : revetement.mur ? "Se paie en " + nom + "." : "Une pierre pour " + (revetement.cout == 1 ? "deux blocs." : "chaque bloc.");
		int c = T.muted;
		if (essaiRoute != null) {
			int n = essaiRoute.cases().size() * revetement.cout, l = essaiRoute.longueur();
			t = l > Route.LONG ? "Trop long : " + Route.LONG + " blocs au plus" : l + " blocs de long" + (n == 0 ? "" : ", " + nom + " : " + compte(revetement.famille, n) + " (stock : " + compte(revetement.famille, enStock) + ")");
			c = l > Route.LONG ? Theme.DANGER : n > enStock ? 0xFFFFA050 : T.text;
		}
		LemopeUI.small(ms, font, t, x + 8, y + 66, c);
		LemopeUI.small(ms, font, coinA == null ? revetement.mur ? "Clique là où le mur commence." : "Clique là où la route commence." : "Clique là où elle finit.", x + 8, y + 75, Theme.OR_CLAIR);
	}

	private void panneauRoute(MatrixStack ms, Route r) {
		int x = width - PD - 6, y = 26;
		panneau(ms, x, y, PD, hauteurDroite());
		font.drawStringWithShadow(ms, r.sol.mur ? "Mur" : "Route", x + 8, y + 6, Theme.OR_CLAIR);
		LemopeUI.small(ms, font, r.sol.titre + ", " + r.longueur() + " blocs de long", x + 8, y + 18, T.text);
		LemopeUI.small(ms, font, r.finie() ? "Terminée" : "En travaux : " + 100 * r.etape / Math.max(1, r.cases().size()) + " %", x + 8, y + 27, r.finie() ? 0xFF70D080 : T.muted);
	}

	private void panneauCite(MatrixStack ms, int mx, int my) {
		int x = width - PD - 6, y = 26, b = eco.getInt("bonheur");
		panneau(ms, x, y, PD, hauteurDroite());
		font.drawStringWithShadow(ms, "Cité", x + 8, y + 6, Theme.OR_CLAIR);
		LemopeUI.small(ms, font, "Bonheur " + b + " %", x + PD - 88, y + 7, T.text);
		jauge(ms, x + PD - 32, y + 8, b);
		int[] n = new int[Economie.Rang.values().length], manque = new int[Economie.Besoin.values().length];
		for (int i = 0; i < gens.size(); i++) {
			n[Economie.Rang.de(gens.getCompound(i).getByte("rang")).ordinal()]++;
			for (int k = 0; k < manque.length; k++)
				manque[k] += gens.getCompound(i).getInt("manques") >> k & 1;
		}
		StringBuilder s = new StringBuilder(), m = new StringBuilder();
		String[] courts = {"Venus", "Artisans", "Notables"};
		for (int i = 0; i < n.length; i++)
			s.append(i == 0 ? "" : "   ").append(courts[i]).append(" ").append(n[i]);
		LemopeUI.small(ms, font, s.toString(), x + 8, y + 19, T.text);
		for (Economie.Besoin k : Economie.Besoin.values())
			if (manque[k.ordinal()] > 0)
				m.append(m.length() == 0 ? "Il manque " : ", ").append(k.titre).append(" (").append(manque[k.ordinal()]).append(")");
		lignes(ms, gens.isEmpty() ? "Personne ne vit encore ici." : m.length() == 0 ? "Personne ne manque de rien." : m.toString(), x + 8, y + 29, 2, 8, m.length() == 0 ? 0xFF70D080 : 0xFFFFA050);
		int[] table = eco.getIntArray("table");
		StringBuilder mets = new StringBuilder();
		int sortes = 0;
		for (Aliment a : Aliment.values())
			if (table.length > a.ordinal() && table[a.ordinal()] > 0)
				mets.append(sortes++ == 0 ? "" : ", ").append(a.titre).append(" ").append(table[a.ordinal()]);
		lignes(ms, sortes == 0 ? "Rien à manger dans les réserves !" : "À table : " + mets, x + 8, y + 47, 2, 8, sortes == 0 ? 0xFFFFA050 : T.muted);
		LemopeUI.small(ms, font, "Trésor (ce matin +" + eco.getInt("recette") + ") :", x + 8, y + 66, T.muted);
		LemopeUI.small(ms, font, Territoires.montant(eco.getInt("tresor") >= 100 ? eco.getInt("tresor") / 10 * 10 : eco.getInt("tresor")), x + 8, y + 74, Theme.OR_CLAIR);
		LemopeUI.small(ms, font, "Impôt", x + 8, y + 86, T.text);
		LemopeUI.textCentered(ms, font, Economie.Impot.values()[Math.floorMod(eco.getInt("impot"), Economie.Impot.values().length)].titre, x + 38 + (PD - 46) / 2, y + 85, T.text);
		LemopeUI.small(ms, font, "Décrets (" + Economie.lois(niveau) + " à la fois, et une fête)", x + 8, y + 103, T.muted);
	}

	/** Ce que fait la loi sous la souris. */
	private void aideDecret(MatrixStack ms, int mx, int my) {
		int x = width - PD - 6, y = 26 + 113, i = montre >= 0 ? montre : (my - y) / 16;
		if (montre < 0 && (mx < x + 8 || mx > x + PD - 8 || my < y || i >= Economie.Decret.values().length))
			return;
		Economie.Decret d = Economie.Decret.values()[i];
		String t = d.effet + (d == Economie.Decret.FETE ? " Prix : " + Territoires.montant(Economie.prixFete(gens.size())) + "." : "");
		List<String> l = new ArrayList<>(LemopeUI.wrap(font, t, 186));
		int effet = l.size();
		l.addAll(LemopeUI.wrap(font, d.avis(), 186));
		int h = 10 + l.size() * 9, bx = x - 156, by = Math.min(y + i * 16, height - h - 4);
		panneau(ms, bx, by, 152, h);
		for (int k = 0; k < l.size(); k++)
			LemopeUI.small(ms, font, l.get(k), bx + 6, by + 6 + k * 9, k < effet ? T.text : T.muted);
	}

	// ---------------------------------------------------------------- metiers, champs et enclos

	/** Le poste suivant pour l'habitant choisi : la cite choisit, sans metier, puis chaque batiment de travail. */
	public void metier(int pas) {
		CompoundNBT g = gensChoisi();
		if (g == null)
			return;
		List<Integer> l = new ArrayList<>();
		l.add(0);
		l.add(-1);
		for (Chantier c : chantiers)
			if (Metier.places(c) > 0 && Metier.peut(c.bat, g.getString("peuple")))
				l.add(c.id);
		int i = Math.max(0, l.indexOf(g.getInt("voulu")));
		CompoundNBT t = new CompoundNBT();
		t.putInt("id", g.getInt("id"));
		t.putInt("poste", l.get(Math.floorMod(i + pas, l.size())));
		VillageReseau.demander(VillageReseau.AFFECTER, t);
	}

	/** Commence a tracer un champ ou un enclos (null : annule). */
	public void tracer(Zone.Sorte s) {
		choix = null;
		choixPlan = null;
		copie = voirGens = voirRegistre = voirRoutes = voirDefense = voirCite = false;
		choisi = choisiZone = choisiRoute = 0;
		trace = s;
		coinA = coinB = null;
		volume = null;
		init(minecraft, width, height);
	}

	private List<String> choixDeZone(Zone z) {
		List<String> l = new ArrayList<>();
		if (z.sorte == Zone.Sorte.ENCLOS)
			for (Betail b : Betail.values())
				l.add(b.name());
		else {
			l.add("");
			l.addAll(graines);
			if (!l.contains(z.choix))
				l.add(z.choix);
		}
		return l;
	}

	/** La graine ou l'animal suivant. */
	public void choisirZone(int pas) {
		Zone z = zone();
		if (z == null)
			return;
		List<String> l = choixDeZone(z);
		z.choix = l.get(Math.floorMod(l.indexOf(z.choix) + pas, l.size()));
		CompoundNBT t = new CompoundNBT();
		t.putInt("id", z.id);
		t.putString("choix", z.choix);
		VillageReseau.demander(VillageReseau.CHOISIR, t);
	}

	/** Essai visuel : le premier terrain de cette sorte, comme si on cliquait dessus. */
	public void toucherZone(Zone.Sorte s) {
		choisir(null);
		for (Zone z : zones)
			if (z.sorte == s)
				choisiZone = z.id;
		init(minecraft, width, height);
	}

	/** Essai visuel : cet habitant, comme si on cliquait dessus. */
	public void toucherGens(int i) {
		voirHabitants(true);
		choisiGens = gens.getCompound(i).getInt("id");
		init(minecraft, width, height);
	}

	public void voirRegistre(boolean oui) {
		voirHabitants(false);
		voirRegistre = oui;
		init(minecraft, width, height);
	}

	private static String nomZone(Zone z) {
		if (z.sorte == Zone.Sorte.ENCLOS)
			return Betail.de(z.choix).titre;
		if (z.choix.isEmpty())
			return "Au choix du fermier";
		return new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(z.choix))).getDisplayName().getString();
	}

	private void agir(String quoi, int id) {
		CompoundNBT t = new CompoundNBT();
		t.putInt("id", id);
		VillageReseau.demander(quoi, t);
	}

	private void bois(int x, int y, boolean m) {
		addButton(new LemopeButton(x + 8, y, 16, 14, "<", LemopeButton.Style.SECONDAIRE, T, b -> changerBois(m, -1)));
		addButton(new LemopeButton(x + PD - 24, y, 16, 14, ">", LemopeButton.Style.SECONDAIRE, T, b -> changerBois(m, 1)));
	}

	private void changerBois(boolean m, int pas) {
		Bois[] l = Bois.values();
		if (m)
			murs = l[(murs.ordinal() + pas + l.length) % l.length];
		else
			toits = l[(toits.ordinal() + pas + l.length) % l.length];
		vise = null;
	}

	/** Hauteur ou dessiner une route dans cette colonne ; -1 : un batiment ou un terrain est la. */
	private int hauteur(int x, int z) {
		for (Chantier c : chantiers)
			if (c.couvre(x, z))
				return -1;
		for (Zone o : zones)
			if (o.couvre(x, z))
				return -1;
		return minecraft.world.isBlockLoaded(new BlockPos(x, 64, z)) ? Terrain.sol(minecraft.world, x, z) : -1;
	}

	private void hauteur(int pas) {
		dy = Math.max(-6, Math.min(6, dy + pas));
		vise = null;
	}

	private void pivoter() {
		tour = tour + 1 & 3;
		vise = null;
	}

	public void voirHabitants(boolean oui) {
		toutFermer();
		voirGens = oui;
		init(minecraft, width, height);
	}

	private void onglet(boolean plans) {
		mesPlans = plans;
		choisir(null);
	}

	// ---------------------------------------------------------------- copier une construction du joueur

	public void commencerCopie() {
		toutFermer();
		copie = true;
		prof = 0;
		nomPlan = "";
		init(minecraft, width, height);
	}

	private void finirCopie() {
		copie = false;
		coinA = coinB = null;
		volume = null;
		init(minecraft, width, height);
	}

	private void creuser(int pas) {
		prof = Math.max(0, Math.min(PlanJoueur.PROFONDEUR_MAX, prof + pas));
	}

	/** Un clic pendant la copie : le premier coin, puis le deuxieme ; un troisieme recommence. */
	public void coin(BlockPos p) {
		if (p == null)
			return;
		if (voirRoutes) {
			coinRoute(p);
			return;
		}
		if (trace != null && coinA != null) {
			CompoundNBT t = new CompoundNBT();
			t.putString("sorte", trace.name());
			t.putInt("xa", coinA.getX());
			t.putInt("za", coinA.getZ());
			t.putInt("xb", p.getX());
			t.putInt("zb", p.getZ());
			VillageReseau.demander(VillageReseau.TRACER, t);
			tracer(null);
			return;
		}
		if (coinA == null || coinB != null) {
			coinA = p;
			coinB = null;
			volume = null;
		} else {
			coinB = p;
			volume = mesurer(p);
		}
		init(minecraft, width, height);
	}

	/** { x0, z0, x1, z1, base, sommet } entre le premier coin et ce point. */
	private int[] mesurer(BlockPos b) {
		int x0 = Math.min(coinA.getX(), b.getX()), x1 = Math.max(coinA.getX(), b.getX()), z0 = Math.min(coinA.getZ(), b.getZ()), z1 = Math.max(coinA.getZ(), b.getZ());
		if (x1 - x0 >= PlanJoueur.COTE_MAX || z1 - z0 >= PlanJoueur.COTE_MAX)
			return new int[]{x0, z0, x1, z1, coinA.getY(), -1};
		int base = PlanJoueur.base(minecraft.world, x0, z0, x1, z1);
		return new int[]{x0, z0, x1, z1, base, PlanJoueur.sommet(minecraft.world, x0, z0, x1, z1, base)};
	}

	public void enregistrer() {
		if (volume == null)
			return;
		if (volume[5] < 0) {
			message = TextFormatting.RED + "Trop grand : " + PlanJoueur.COTE_MAX + " blocs de côté au plus.";
			finMessage = System.currentTimeMillis() + 4000;
			return;
		}
		CompoundNBT t = new CompoundNBT();
		t.putInt("xa", volume[0]);
		t.putInt("za", volume[1]);
		t.putInt("xb", volume[2]);
		t.putInt("zb", volume[3]);
		t.putInt("prof", prof);
		t.putString("nom", nomPlan);
		VillageReseau.demander(VillageReseau.COPIER, t);
		mesPlans = true;
		finirCopie();
	}

	public void nommer(String n) {
		nomPlan = n;
		init(minecraft, width, height);
	}

	public void choisirPlan(int i) {
		if (i < 0 || i >= PLANS.size())
			return;
		choisir(Batiment.PERSO);
		choixPlan = PLANS.get(i);
	}

	/** Vrai quand le joueur ecrit un nom : les touches de marche ne doivent pas bouger la camera. */
	boolean ecrit() {
		return champ != null && champ.isFocused();
	}

	@Override
	public void tick() {
		if (champ != null)
			champ.tick();
	}

	@Override
	public boolean charTyped(char c, int mod) {
		return ecrit() && champ.charTyped(c, mod);
	}

	// ---------------------------------------------------------------- choisir et poser (publics : l'essai visuel s'en sert)

	public void choisir(Batiment b) {
		toutFermer();
		choix = b;
		dy = 0;
		essai = null;
		vise = null;
		init(minecraft, width, height);
	}

	public void viser(BlockPos p, int t) {
		force = p;
		tour = t;
		vise = null;
	}

	/** Essai visuel : le premier batiment de cette sorte, comme si on cliquait dessus. */
	public void toucher(Batiment b) {
		choisir(null);
		for (Chantier c : chantiers)
			if (c.bat == b)
				choisi = c.id;
		init(minecraft, width, height);
	}

	public void bois(Bois m, Bois t) {
		murs = m;
		toits = t;
		vise = null;
	}

	public void regarder(double x, double z, double distance, float angle, float pente) {
		VueDuDessus.fx = x;
		VueDuDessus.fz = z;
		VueDuDessus.distance = distance;
		VueDuDessus.angle = angle;
		VueDuDessus.pente = pente;
	}

	public boolean poser() {
		if (vise == null && force != null)
			suivre(0, 0); // essai visuel : pas d'image dessinee entre-temps
		if (choix == null || essai == null)
			return false;
		if (refus != null) {
			message = TextFormatting.RED + refus;
			finMessage = System.currentTimeMillis() + 4000;
			return false;
		}
		VillageReseau.demander(VillageReseau.POSER, essai.ecrire());
		if (!hasShiftDown())
			choisir(null);
		return true;
	}

	/** Replace le fantome sous la souris (seulement quand elle change de bloc). */
	private void suivre(int mx, int my) {
		BlockPos p = force != null ? force : surInterface(mx, my) ? null : VueDuDessus.sous(mx, my, width, height);
		if (choix == null) {
			if (voirRoutes && coinA != null && p != null && (essaiRoute == null || !p.equals(vise))) {
				essaiRoute = new Route(coinA.getX(), coinA.getZ(), p.getX(), p.getZ(), largeurRoute, revetement);
				List<int[]> l = essaiRoute.longueur() > Route.LONG * 2 ? new ArrayList<>() : essaiRoute.cases();
				solsRoute = new int[l.size()];
				for (int i = 0; i < solsRoute.length; i++)
					solsRoute[i] = hauteur(l.get(i)[0], l.get(i)[1]);
			}
			vise = p;
			return;
		}
		if (choix == Batiment.HOTEL_DE_VILLE)
			p = hotel; // sa place est fixe, on choisit seulement son sens
		if (p == null || vise != null && vise.equals(p) || choix == Batiment.PERSO && choixPlan == null)
			return;
		vise = p;
		Chantier c = choix == Batiment.PERSO ? Chantier.de(choixPlan, BlockPos.ZERO, tour) : new Chantier(choix, BlockPos.ZERO, tour);
		c.murs = murs;
		c.toits = toits;
		if (choix == Batiment.HOTEL_DE_VILLE) {
			c.coin = Chantier.coinHotel(hotel, tour);
			ecart = Terrain.charge(minecraft.world, c) ? Terrain.niveau(minecraft.world, c)[1] : 0;
		} else {
			c.coin = new BlockPos(p.getX() - c.largeur() / 2, 64, p.getZ() - c.profondeur() / 2);
			if (Terrain.charge(minecraft.world, c)) {
				int[] n = Terrain.niveau(minecraft.world, c);
				c.coin = new BlockPos(c.coin.getX(), n[0] + dy, c.coin.getZ());
				ecart = n[1] + Math.abs(dy);
			}
		}
		essai = c;
		refus = Terrain.refus(minecraft.world, hotel, rayon, niveau, chantiers, c);
	}

	// ---------------------------------------------------------------- souris et clavier

	@Override
	public boolean mouseClicked(double mx, double my, int bouton) {
		aTourne = false;
		if (super.mouseClicked(mx, my, bouton))
			return true;
		if (bouton != 0)
			return true;
		int carte = carteSous(mx, my);
		if (carte >= 0 && mesPlans) {
			if (choixPlan == PLANS.get(carte))
				choisir(null);
			else
				choisirPlan(carte);
			return true;
		}
		if (carte >= 0) {
			Batiment b = Batiment.cartes()[carte];
			if (b.age > niveau) {
				message = TextFormatting.YELLOW + b.titre + " : se débloque à l'âge « " + Territoires.AGES[b.age - 1] + " ».";
				finMessage = System.currentTimeMillis() + 4000;
			} else
				choisir(b == choix ? null : b);
			return true;
		}
		if (champ != null && champ.isFocused() && !champ.isMouseOver(mx, my))
			champ.setFocused2(false);
		if (voirGens && mx >= width - PD - 6 && my >= 26 + 30 && my < 26 + 30 + visibles() * LIGNE) {
			int i = defile + (int) (my - 56) / LIGNE;
			if (i < gens.size()) {
				choisiGens = gens.getCompound(i).getInt("id");
				init(minecraft, width, height);
				BlockPos p = BlockPos.fromLong(gens.getCompound(i).getLong("pos"));
				VueDuDessus.fx = p.getX() + 0.5;
				VueDuDessus.fz = p.getZ() + 0.5;
			}
			return true;
		}
		if (voirRegistre && mx >= width - PD - 6 && my >= 26 + YS && my < 26 + REGISTRE) {
			int i = (int) (my - 26 - YS) / LS;
			if (i < soucis.size()) {
				BlockPos p = BlockPos.fromLong(soucis.getCompound(i).getLong("pos"));
				VueDuDessus.fx = p.getX() + 0.5;
				VueDuDessus.fz = p.getZ() + 0.5;
			}
			return true;
		}
		if (surInterface(mx, my))
			return true;
		if (copie || trace != null || voirRoutes) {
			coin(VueDuDessus.sous(mx, my, width, height));
			return true;
		}
		if (choix != null) {
			poser();
			return true;
		}
		BlockPos p = VueDuDessus.sous(mx, my, width, height);
		choisi = choisiZone = choisiRoute = 0;
		if (p != null) {
			for (Chantier c : chantiers)
				if (c.couvre(p.getX(), p.getZ()))
					choisi = c.id;
			for (Zone z : zones)
				if (choisi == 0 && z.couvre(p.getX(), p.getZ()))
					choisiZone = z.id;
			for (Route o : routes)
				if (choisi == 0 && choisiZone == 0 && o.couvre(p.getX(), p.getZ()))
					choisiRoute = o.id;
			if (choisi != 0 || choisiZone != 0 || choisiRoute != 0)
				voirGens = voirRegistre = voirDefense = voirCite = false;
		}
		init(minecraft, width, height);
		return true;
	}

	@Override
	public boolean mouseDragged(double mx, double my, int bouton, double dx, double dy) {
		if (bouton == 1 || bouton == 2) {
			aTourne = true;
			VueDuDessus.tourner(dx, dy);
			return true;
		}
		return super.mouseDragged(mx, my, bouton, dx, dy);
	}

	@Override
	public boolean mouseReleased(double mx, double my, int bouton) {
		if (bouton == 1 && !aTourne && choix != null) {
			choisir(null); // clic droit court : on repose le plan
			return true;
		}
		return super.mouseReleased(mx, my, bouton);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double pas) {
		if (voirGens && mx >= width - PD - 6 && my >= 26 && my < 26 + hauteurDroite())
			defile = Math.max(0, Math.min(gens.size() - visibles(), defile - (int) Math.signum(pas)));
		else if (hasControlDown() && choix != null)
			hauteur(pas > 0 ? 1 : -1);
		else
			VueDuDessus.zoomer(pas);
		return true;
	}

	@Override
	public boolean keyPressed(int touche, int scan, int mod) {
		if (ecrit()) {
			if (touche == GLFW.GLFW_KEY_ESCAPE || touche == GLFW.GLFW_KEY_ENTER)
				champ.setFocused2(false);
			else
				champ.keyPressed(touche, scan, mod);
			return true;
		}
		if (touche == GLFW.GLFW_KEY_ESCAPE && trace != null) {
			tracer(null);
			return true;
		}
		if (touche == GLFW.GLFW_KEY_ESCAPE && voirRoutes) {
			voirRoutes(coinA != null);
			return true;
		}
		if (touche == GLFW.GLFW_KEY_ESCAPE && copie) {
			finirCopie();
			return true;
		}
		if (touche == GLFW.GLFW_KEY_ESCAPE && choix != null) {
			choisir(null);
			return true;
		}
		if (touche == GLFW.GLFW_KEY_R && choix != null) {
			pivoter();
			return true;
		}
		if (touche == GLFW.GLFW_KEY_PAGE_UP || touche == GLFW.GLFW_KEY_PAGE_DOWN) {
			hauteur(touche == GLFW.GLFW_KEY_PAGE_UP ? 1 : -1);
			return true;
		}
		if (touche == GLFW.GLFW_KEY_ESCAPE)
			return super.keyPressed(touche, scan, mod);
		return true; // les fleches et Tab ne se promenent pas dans les boutons
	}

	// ---------------------------------------------------------------- dans le monde

	void dessinerMonde(MatrixStack ms, Vector3d cam) {
		if (minecraft == null || minecraft.world == null)
			return;
		if (frontiere == null || minecraft.world.getGameTime() % 100 == 0)
			frontiere = lireFrontiere();
		ms.push();
		ms.translate(-cam.x, -cam.y, -cam.z);
		Matrix4f m = ms.getLast().getMatrix();
		RenderSystem.disableTexture();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableCull();
		RenderSystem.disableAlphaTest();
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.disableFog();
		BufferBuilder b = Tessellator.getInstance().getBuffer();
		b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
		// la frontiere : un ruban dore qui suit le relief, seulement pendant qu'on pose ou trace
		if (choix != null || copie || trace != null || voirRoutes)
			for (int[] f : frontiere)
				ruban(b, m, f[0], f[1], f[2], f[3], f[4]);
		Tessellator.getInstance().draw();
		// un terrain deja plat : son cadre passe derriere les batiments ; sinon il se voit a travers les bosses
		b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
		for (Zone z : zones) {
			boolean vu = z.id == choisiZone || choix == null && vise != null && z.couvre(vise.getX(), vise.getZ());
			bords(b, m, z.x0, z.z0, z.x1 + 1, z.z1 + 1, z.y + 1.1, couleur(z.sorte), vu ? 240 : 150, vu ? 60 : 22);
		}
		cadres(b, m, true);
		Tessellator.getInstance().draw();
		RenderSystem.disableDepthTest();
		b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
		cadres(b, m, false);
		// de quel cote est la porte de chaque batiment
		for (Chantier c : chantiers)
			if (c.bat != Batiment.PERSO)
				fleche(b, m, c, c.id == choisi ? 0xFFFFFF : 0xFFD76A, choix == null && c.id != choisi ? 150 : 230);
		if (choix != null && essai != null) {
			int col = refus != null ? 0xFF4040 : ecart > Terrain.DIFFICILE ? 0xFFA030 : 0x50E070;
			cadre(b, m, essai, col, 255, 50);
			if (choix != Batiment.PERSO)
				fleche(b, m, essai, col, 255); // on ne sait pas ou est la facade d'une construction du joueur
		}
		if (copie || trace != null)
			dessinerCopie(b, m);
		if (route() != null)
			for (int[] k : route().cases()) {
				int y = hauteur(k[0], k[1]);
				if (y >= 0)
					plat(b, m, k[0], k[1], k[0] + 1, k[1] + 1, y + 1.06, 0xFFD040, 90);
			}
		if (voirRoutes && essaiRoute != null && coinA != null) {
			List<int[]> l = essaiRoute.cases();
			int col = essaiRoute.longueur() > Route.LONG ? 0xFF4040 : 0xFFE08A;
			for (int i = 0; i < solsRoute.length && i < l.size(); i++)
				if (solsRoute[i] >= 0)
					plat(b, m, l.get(i)[0], l.get(i)[1], l.get(i)[0] + 1, l.get(i)[1] + 1, solsRoute[i] + 1.06, col, 130);
		} else if (voirRoutes && vise != null)
			plat(b, m, vise.getX(), vise.getZ(), vise.getX() + 1, vise.getZ() + 1, vise.getY() + 1.06, 0xFFE08A, 200);
		Tessellator.getInstance().draw();
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(true);
		RenderSystem.enableAlphaTest();
		RenderSystem.enableCull();
		RenderSystem.disableBlend();
		RenderSystem.enableTexture();
		ms.pop();
		if (choix != null && essai != null)
			fantome.dessiner(ms, cam, essai, refus == null); // apres son cadre, pour rester devant
	}

	/** Le volume a copier : le cadre au sol, le cadre au sommet et quatre poteaux. */
	private void dessinerCopie(BufferBuilder b, Matrix4f m) {
		int[] v = volume;
		if (v == null && coinA != null && vise != null)
			v = new int[]{Math.min(coinA.getX(), vise.getX()), Math.min(coinA.getZ(), vise.getZ()), Math.max(coinA.getX(), vise.getX()), Math.max(coinA.getZ(), vise.getZ()),
					coinA.getY(), coinA.getY()};
		if (v == null && vise != null)
			v = new int[]{vise.getX(), vise.getZ(), vise.getX(), vise.getZ(), vise.getY(), vise.getY()};
		if (v == null)
			return;
		int max = trace != null ? coteMax() : PlanJoueur.COTE_MAX;
		int col = v[5] < 0 || v[2] - v[0] >= max || v[3] - v[1] >= max ? 0xFF4040 : trace != null ? couleur(trace) : 0x40D8FF;
		double x0 = v[0], z0 = v[1], x1 = v[2] + 1, z1 = v[3] + 1, y0 = v[4] + 1.05 - prof, y1 = Math.max(v[5], v[4]) + 1.05;
		bords(b, m, x0, z0, x1, z1, y0, col, 230, 45);
		if (y1 - y0 < 0.5)
			return;
		bords(b, m, x0, z0, x1, z1, y1, col, 230, 25);
		for (double x : new double[]{x0, x1})
			for (double z : new double[]{z0, z1}) {
				poteau(b, m, x - 0.1, z, x + 0.1, z, y0, y1, col);
				poteau(b, m, x, z - 0.1, x, z + 0.1, y0, y1, col);
			}
	}

	private static int couleur(Zone.Sorte s) {
		return s == Zone.Sorte.CHAMP ? 0x8CE04A : 0xE09A4A;
	}

	/** Le plus grand cote du terrain qu'on trace, selon le niveau du poste. */
	private int coteMax() {
		int n = 1;
		for (Chantier c : chantiers)
			if (trace != null && c.bat == trace.bat && c.sert())
				n = Math.max(n, c.niveauUtile());
		return Zone.max(n);
	}

	private static void poteau(BufferBuilder b, Matrix4f m, double xa, double za, double xb, double zb, double y0, double y1, int col) {
		point(b, m, xa, y0, za, col, 230);
		point(b, m, xb, y0, zb, col, 230);
		point(b, m, xb, y1, zb, col, 230);
		point(b, m, xa, y1, za, col, 230);
	}

	private void cadres(BufferBuilder b, Matrix4f m, boolean plats) {
		for (Chantier c : chantiers) {
			if (plats != (c.fini || c.etape >= c.colonnes()))
				continue;
			boolean vu = c.id == choisi || choix == null && vise != null && c.couvre(vise.getX(), vise.getZ());
			int col = c.fini ? 0x58B4E8 : 0xE8B43C;
			cadre(b, m, c, col, vu ? 230 : 110, choix != null ? 70 : vu ? 40 : 0);
		}
	}

	private int[][] lireFrontiere() {
		List<int[]> l = new ArrayList<>();
		int x0 = hotel.getX() - rayon, x1 = hotel.getX() + rayon + 1, z0 = hotel.getZ() - rayon, z1 = hotel.getZ() + rayon + 1;
		for (int i = 0; i <= 2 * rayon; i++) {
			bout(l, x0 + i, z0, x0 + i + 1, z0);
			bout(l, x0 + i, z1, x0 + i + 1, z1);
			bout(l, x0, z0 + i, x0, z0 + i + 1);
			bout(l, x1, z0 + i, x1, z0 + i + 1);
		}
		return l.toArray(new int[0][]);
	}

	private void bout(List<int[]> l, int xa, int za, int xb, int zb) {
		if (minecraft.world.isBlockLoaded(new BlockPos(xa, 64, za)))
			l.add(new int[]{xa, za, xb, zb, Terrain.sol(minecraft.world, xa, za) + 1});
	}

	private static void ruban(BufferBuilder b, Matrix4f m, int xa, int za, int xb, int zb, int y) {
		point(b, m, xa, y, za, 0xFFD040, 210);
		point(b, m, xb, y, zb, 0xFFD040, 210);
		point(b, m, xb, y + 1.4, zb, 0xFFD040, 40);
		point(b, m, xa, y + 1.4, za, 0xFFD040, 40);
	}

	private static void point(BufferBuilder b, Matrix4f m, double x, double y, double z, int c, int a) {
		b.pos(m, (float) x, (float) y, (float) z).color(c >> 16 & 255, c >> 8 & 255, c & 255, a).endVertex();
	}

	private static void plat(BufferBuilder b, Matrix4f m, double x0, double z0, double x1, double z1, double y, int c, int a) {
		point(b, m, x0, y, z0, c, a);
		point(b, m, x0, y, z1, c, a);
		point(b, m, x1, y, z1, c, a);
		point(b, m, x1, y, z0, c, a);
	}

	private static void cadre(BufferBuilder b, Matrix4f m, Chantier c, int col, int bord, int fond) {
		bords(b, m, c.coin.getX(), c.coin.getZ(), c.coin.getX() + c.largeur(), c.coin.getZ() + c.profondeur(), c.coin.getY() + 1.05, col, bord, fond);
	}

	private static void bords(BufferBuilder b, Matrix4f m, double x0, double z0, double x1, double z1, double y, int col, int bord, int fond) {
		double e = 0.22;
		plat(b, m, x0, z0, x1, z0 + e, y, col, bord);
		plat(b, m, x0, z1 - e, x1, z1, y, col, bord);
		plat(b, m, x0, z0 + e, x0 + e, z1 - e, y, col, bord);
		plat(b, m, x1 - e, z0 + e, x1, z1 - e, y, col, bord);
		if (fond > 0)
			plat(b, m, x0 + e, z0 + e, x1 - e, z1 - e, y, col, fond);
	}

	/** Une fleche au sol, du cote de la porte. */
	private static void fleche(BufferBuilder b, Matrix4f m, Chantier c, int col, int a) {
		BlockPos d = c.devant();
		double cx = c.coin.getX() + c.largeur() / 2.0, cz = c.coin.getZ() + c.profondeur() / 2.0, y = c.coin.getY() + 1.06;
		int vx = c.tour == 1 ? 1 : c.tour == 3 ? -1 : 0, vz = c.tour == 0 ? -1 : c.tour == 2 ? 1 : 0;
		double bx = vx != 0 ? d.getX() + 0.5 : cx, bz = vz != 0 ? d.getZ() + 0.5 : cz;
		point(b, m, bx - vz * 1.6, y, bz + vx * 1.6, col, a);
		point(b, m, bx + vz * 1.6, y, bz - vx * 1.6, col, a);
		point(b, m, bx + vx * 2.2, y, bz + vz * 2.2, col, a);
		point(b, m, bx + vx * 2.2, y, bz + vz * 2.2, col, a);
	}

	// ---------------------------------------------------------------- l'interface

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		suivre(mx, my);
		if (voirGens)
			nomsGens(ms);
		else
			etiquettes(ms);
		panneauGauche(ms);
		if (choix != null)
			panneauChoix(ms);
		else if (copie)
			panneauCopie(ms);
		else if (trace != null)
			panneauTrace(ms);
		else if (voirRoutes)
			panneauRoutes(ms);
		else if (voirDefense)
			panneauDefense(ms);
		else if (voirCite)
			panneauCite(ms, mx, my);
		else if (route() != null)
			panneauRoute(ms, route());
		else if (voirGens)
			panneauGens(ms);
		else if (voirRegistre)
			panneauRegistre(ms);
		else if (zone() != null)
			panneauZone(ms, zone());
		else if (choisi() != null)
			panneauBatiment(ms, choisi());
		cartes(ms, mx, my);
		String aide = voirRoutes ? revetement.mur ? "Clique au début du mur, puis à la fin. Une porte s'ouvre là où passe une route" : "Clique au début de la route, puis à la fin. Elle s'arrête au bord des bâtiments et des champs" : trace != null ? "Clique sur un coin du terrain, puis sur le coin opposé" : copie ? "Clique sur un coin de ta construction, puis sur le coin opposé" : choix != null ? "Clic : poser   Maj+clic : en poser plusieurs   R : tourner   Ctrl+molette : hauteur   Clic droit : annuler"
				: "Clique sur un bâtiment pour le choisir   Molette : zoom   Clic droit maintenu : tourner la vue";
		boolean serre = carteY() - 12 < 6 + HG + 54; // les boutons de gauche descendent jusque-la
		int gauche = serre ? PG + 12 : 6, place = (width - gauche - 6) * 4 / 3;
		int coupe = aide.length();
		while (font.getStringWidth(aide.substring(0, coupe)) > place && aide.lastIndexOf(' ', coupe - 1) > 0)
			coupe = aide.lastIndexOf(' ', coupe - 1);
		String[] lignes = coupe == aide.length() ? new String[]{aide} : new String[]{aide.substring(0, coupe).trim(), aide.substring(coupe).trim()};
		for (int i = 0; i < lignes.length; i++) {
			int demi = font.getStringWidth(lignes[i]) * 3 / 8;
			LemopeUI.smallCentered(ms, font, lignes[i], Math.max(width / 2, gauche + demi), carteY() - 12 - 8 * (lignes.length - 1 - i), 0xFFFFFFFF);
		}
		if (System.currentTimeMillis() < finMessage) {
			int l = font.getStringWidth(message) / 2 + 8, cx = Math.max(width / 2, PG + 10 + l);
			LemopeUI.rect(ms, cx - l, carteY() - 34, l * 2, 16, 0xC0101820);
			font.drawStringWithShadow(ms, message, cx - l + 8, carteY() - 30, 0xFFFFFFFF);
		} else if (choix != null && refus != null) {
			int l = font.getStringWidth(refus) / 2 + 8;
			LemopeUI.rect(ms, width / 2 - l, carteY() - 34, l * 2, 16, 0xC0101820);
			font.drawStringWithShadow(ms, refus, width / 2F - l + 8, carteY() - 30, Theme.DANGER);
		}
		super.render(ms, mx, my, pt);
		if (champ != null) {
			champ.render(ms, mx, my, pt);
			if (nomPlan.isEmpty() && !champ.isFocused())
				font.drawStringWithShadow(ms, "Nom du plan", champ.x + 4, champ.y + 3, T.muted);
		}
		if (voirCite)
			aideDecret(ms, mx, my);
		int carte = carteSous(mx, my);
		if (carte >= 0 && mesPlans) {
			Modele m = PLANS.get(carte).modele;
			infobulle(ms, carte, PLANS.get(carte).nom, "Ta construction, refaite par le builder.",
					"Taille : " + m.sx + " × " + m.sz + ", hauteur " + (m.sy - m.sol - 1), m);
		} else if (carte >= 0) {
			Batiment b = Batiment.cartes()[carte];
			infobulle(ms, carte, b.titre, b.description, "Terrain : " + b.tx + " × " + b.tz + (b.max == 1 ? "   Un seul par cité" : "")
					+ (b.age > niveau ? "   Âge : " + Territoires.AGES[b.age - 1] : ""), Modele.de(b));
		}
	}

	/** Le nom et l'avancement au-dessus de chaque batiment. */
	private void etiquettes(MatrixStack ms) {
		for (Chantier c : chantiers) {
			Modele m = c.modele();
			double[] e = VueDuDessus.ecran(c.coin.getX() + c.largeur() / 2.0, c.coin.getY() + (c.fini && m != null ? m.sy - m.sol + 1 : 3), c.coin.getZ() + c.profondeur() / 2.0,
					width, height);
			if (e == null || e[0] < -40 || e[0] > width + 40 || e[1] < 0 || e[1] > carteY() - 24 || surInterface(e[0] - 20, e[1] - 10))
				continue;
			int x = (int) e[0], y = (int) e[1], l = Math.max(34, font.getStringWidth(c.titre()) * 3 / 4 + 6);
			LemopeUI.rect(ms, x - l / 2 - 1, y - 9, l + 2, c.fini ? 8 : 13, 0xB0101820);
			LemopeUI.smallCentered(ms, font, c.titre(), x, y - 7, c.fini ? 0xFFBFE4FF : Theme.OR_CLAIR);
			if (!c.fini) {
				double part = c.etape / (double) Math.max(1, c.total());
				LemopeUI.rect(ms, x - l / 2 + 1, y, l - 2, 2, 0xFF2A3038);
				LemopeUI.rect(ms, x - l / 2 + 1, y, (int) ((l - 2) * part), 2, Theme.OR);
			}
		}
	}

	/** Hauteur du premier souci dans le registre, et d'une ligne. */
	private static final int YS = 90, LS = 19;

	private void panneauTrace(MatrixStack ms) {
		int x = width - PD - 6, y = 26, max = coteMax();
		panneau(ms, x, y, PD, hauteurDroite());
		font.drawStringWithShadow(ms, trace.titre, x + 8, y + 6, Theme.OR_CLAIR);
		LemopeUI.small(ms, font, coinA == null ? "Clique sur un coin du terrain." : "Clique sur le coin opposé.", x + 8, y + 19, T.text);
		String t = "De " + Zone.MIN + " à " + max + " blocs de côté";
		if (coinA != null && vise != null)
			t = (Math.abs(vise.getX() - coinA.getX()) + 1) + " × " + (Math.abs(vise.getZ() - coinA.getZ()) + 1) + "   (au plus " + max + ")";
		LemopeUI.small(ms, font, t, x + 8, y + 29, T.muted);
	}

	private void panneauZone(MatrixStack ms, Zone z) {
		int x = width - PD - 6, y = 26;
		panneau(ms, x, y, PD, hauteurDroite());
		font.drawStringWithShadow(ms, z.sorte.titre, x + 8, y + 6, Theme.OR_CLAIR);
		LemopeUI.small(ms, font, (z.x1 - z.x0 + 1) + " × " + (z.z1 - z.z0 + 1), x + PD - 34, y + 7, T.muted);
		LemopeUI.small(ms, font, z.sorte == Zone.Sorte.CHAMP ? "On y sème :" : "On y élève :", x + 8, y + 20, T.muted);
		LemopeUI.smallCentered(ms, font, LemopeUI.couper(font, nomZone(z), 122), x + PD / 2, y + 37, T.text);
	}

	private static String compter(CompoundNBT n) {
		List<String> ids = new ArrayList<>(n.keySet());
		ids.sort((a, b) -> n.getInt(b) - n.getInt(a));
		StringBuilder s = new StringBuilder();
		for (int i = 0; i < ids.size() && i < 4; i++)
			s.append(i == 0 ? "" : ", ").append(n.getInt(ids.get(i))).append(" ").append(new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(ids.get(i)))).getDisplayName().getString());
		return ids.isEmpty() ? "rien encore" : s + (ids.size() > 4 ? "..." : "");
	}

	private int lignes(MatrixStack ms, String t, int x, int y, int max, int pas, int couleur) {
		List<String> l = LemopeUI.wrap(font, t, (PD - 16) * 4 / 3);
		for (int i = 0; i < l.size() && i < max; i++, y += pas)
			LemopeUI.small(ms, font, i == max - 1 && l.size() > max ? LemopeUI.couper(font, l.get(i) + " ...", (PD - 16) * 4 / 3) : l.get(i), x, y, couleur);
		return y;
	}

	private void panneauRegistre(MatrixStack ms) {
		int x = width - PD - 6, y = 26;
		panneau(ms, x, y, PD, hauteurDroite());
		font.drawStringWithShadow(ms, "Registre", x + 8, y + 6, Theme.OR_CLAIR);
		LemopeUI.small(ms, font, brasDroit.isEmpty() ? "Ton bras droit conseille :" : brasDroit + ", ton bras droit, conseille :", x + 8, y + 18, T.muted);
		lignes(ms, conseil, x + 8, y + 26, 3, 8, Theme.OR_CLAIR);
		int yy = lignes(ms, "Aujourd'hui : " + compter(jour), x + 8, y + 51, 2, 7, T.text);
		lignes(ms, "Hier : " + compter(hier), x + 8, yy + 1, 2, 7, T.muted);
		LemopeUI.rect(ms, x + 6, y + YS - 9, PD - 12, 1, T.frame);
		if (soucis.isEmpty())
			LemopeUI.small(ms, font, "Aucun souci.", x + 8, y + YS - 3, 0xFF70D080);
		for (int i = 0; i < soucis.size() && i < 3; i++) {
			LemopeUI.rect(ms, x + 4, y + YS - 5 + i * LS, PD - 8, LS - 2, 0xFF1A2634);
			lignes(ms, soucis.getCompound(i).getString("texte"), x + 8, y + YS - 3 + i * LS, 2, 7, 0xFFFFA050);
		}
	}

	private void panneau(MatrixStack ms, int x, int y, int l, int h) {
		LemopeUI.rect(ms, x, y, l, h, 0xF0101A26);
		LemopeUI.outline(ms, x, y, l, h, T.frame);
	}

	/** Un compte en demi-unites, ecrit en objets : des buches pour le bois, des blocs pour le reste. */
	private static String compte(int famille, int demi) {
		int n = famille == Modele.BOIS ? MathHelper.ceil(demi / 8F) : MathHelper.ceil(demi / 2F);
		return n + (famille == Modele.BOIS ? n > 1 ? " bûches" : " bûche" : "");
	}

	private void panneauGauche(MatrixStack ms) {
		panneau(ms, 6, 6, PG, HG);
		font.drawStringWithShadow(ms, LemopeUI.couper(font, nom, PG - 12), 12, 11, Theme.OR_CLAIR);
		LemopeUI.small(ms, font, "Âge : " + age + "   (" + (2 * rayon + 1) + " × " + (2 * rayon + 1) + ")", 12, 22, T.muted);
		boolean travail = false;
		for (Chantier c : chantiers)
			travail |= !c.fini;
		for (int f = 0; f < Modele.FAMILLES; f++) {
			int y = 29 + f * 15;
			minecraft.getItemRenderer().renderItemAndEffectIntoGUI(ICONES[f], 10, y);
			LemopeUI.small(ms, font, FAMILLES[f] + " : " + compte(f, stock[f]), 29, y + 1, T.text);
			if (besoins[f] > 0)
				LemopeUI.small(ms, font, "manque " + compte(f, besoins[f]), 29, y + 8, 0xFFFFA050);
			else if (travail)
				LemopeUI.small(ms, font, "assez", 29, y + 8, 0xFF70D080);
		}
		if (speciaux.isEmpty())
			return;
		// les objets exacts des constructions copiees
		int bx = 6 + PG + 4, y = 6, n = Math.min(12, speciaux.size()), i = 0;
		panneau(ms, bx, y, PG, 14 + (n + 5) / 6 * 20);
		LemopeUI.small(ms, font, "Aussi à fournir" + (speciaux.size() > n ? " (" + speciaux.size() + " sortes)" : "") + " :", bx + 5, y + 4, 0xFFFFA050);
		for (Map.Entry<ItemStack, Integer> e : speciaux.entrySet()) {
			if (i >= n)
				break;
			int x = bx + 5 + i % 6 * 20, yy = y + 12 + i / 6 * 20;
			minecraft.getItemRenderer().renderItemAndEffectIntoGUI(e.getKey(), x, yy);
			minecraft.getItemRenderer().renderItemOverlayIntoGUI(font, e.getKey(), x, yy, e.getValue() > 999 ? "999+" : String.valueOf(e.getValue()));
			i++;
		}
	}

	private void panneauChoix(MatrixStack ms) {
		int x = width - PD - 6, y = 26;
		panneau(ms, x, y, PD, hauteurDroite());
		font.drawStringWithShadow(ms, choixPlan != null ? LemopeUI.couper(font, choixPlan.nom, PD - 16) : choix.titre, x + 8, y + 6, Theme.OR_CLAIR);
		boolean dur = ecart > Terrain.DIFFICILE;
		String etat = refus != null ? "Impossible ici" : dur ? "Terrain difficile (" + ecart + " blocs)" : "Bonne place";
		LemopeUI.small(ms, font, etat, x + 8, y + 17, refus != null ? Theme.DANGER : dur ? 0xFFFFA050 : 0xFF70D080);
		if (choixPlan != null) {
			LemopeUI.small(ms, font, liste(choixPlan.modele.restes[0], 0), x + 8, y + 30, T.text);
			LemopeUI.small(ms, font, liste(choixPlan.modele.restes[0], 2), x + 8, y + 39, T.text);
			int autres = choixPlan.modele.speciaux(0).values().stream().mapToInt(Integer::intValue).sum();
			if (autres > 0)
				LemopeUI.small(ms, font, "Autres blocs exacts : " + autres, x + 8, y + 48, 0xFFFFA050);
		} else {
			LemopeUI.smallCentered(ms, font, "Bois des murs", x + PD / 2, y + 27, T.muted);
			LemopeUI.textCentered(ms, font, murs.nom, x + PD / 2, y + 37, T.text);
			LemopeUI.smallCentered(ms, font, "Bois du toit", x + PD / 2, y + 53, T.muted);
			LemopeUI.textCentered(ms, font, toits.nom, x + PD / 2, y + 63, T.text);
		}
		LemopeUI.textCentered(ms, font, choix == Batiment.HOTEL_DE_VILLE ? "Hauteur fixe" : "Hauteur " + (dy > 0 ? "+" : "") + dy, x + PD / 2, y + 85, T.text);
	}

	private void panneauGens(MatrixStack ms) {
		int x = width - PD - 6, y = 26;
		panneau(ms, x, y, PD, hauteurDroite());
		font.drawStringWithShadow(ms, "Habitants", x + 8, y + 6, Theme.OR_CLAIR);
		LemopeUI.small(ms, font, gens.size() + " pour " + lits + (lits > 1 ? " lits" : " lit"), x + 66, y + 7, T.muted);
		if (gens.isEmpty()) {
			String t = !mairie ? "Personne ne vit encore ici. Finis d'abord l'hôtel de ville." : lits == 0 ? "Construis une maison : chaque lit attire quelqu'un."
					: "Quelqu'un est en route. Les nouveaux arrivent à pied, dans la journée.";
			int ty = y + 34;
			for (String l : LemopeUI.wrap(font, t, (PD - 16) * 4 / 3)) {
				LemopeUI.small(ms, font, l, x + 8, ty, T.text);
				ty += 9;
			}
			return;
		}
		LemopeUI.small(ms, font, "Ventre", x + PD - 60, y + 20, T.muted);
		LemopeUI.small(ms, font, "Moral", x + PD - 30, y + 20, T.muted);
		for (int i = 0; i < visibles() && i + defile < gens.size(); i++) {
			CompoundNBT g = gens.getCompound(i + defile);
			int ly = y + 30 + i * LIGNE;
			boolean pris = g.getInt("id") == choisiGens;
			Chantier poste = parId(g.getInt("poste"));
			LemopeUI.rect(ms, x + 4, ly, PD - 8, LIGNE - 2, pris ? 0xFF3A4A2A : 0xFF1A2634);
			LemopeUI.small(ms, font, LemopeUI.couper(font, g.getString("nom") + (poste == null || Metier.de(poste.bat) == null ? "" : " · " + Metier.de(poste.bat).titre), 98), x + 8, ly + 3, Theme.OR_CLAIR);
			Habitant.Activite a = Habitant.Activite.values()[Math.floorMod(g.getByte("act"), Habitant.Activite.values().length)];
			boolean souci = a == Habitant.Activite.FAIM || a == Habitant.Activite.VEILLE || a == Habitant.Activite.FUIT;
			String quoi = a == Habitant.Activite.TRAVAILLE && !g.getString("fait").isEmpty() ? g.getString("fait") : a.titre;
			String dit = pris ? Economie.Rang.de(g.getByte("rang")).titre + " · " + Habitant.Caractere.values()[Math.floorMod(g.getByte("car"), Habitant.Caractere.values().length)].titre : quoi;
			LemopeUI.small(ms, font, LemopeUI.couper(font, dit, 98), x + 8, ly + 11, souci && !pris ? 0xFFFFA050 : T.text);
			jauge(ms, x + PD - 60, ly + 7, g.getByte("faim"));
			jauge(ms, x + PD - 32, ly + 7, g.getByte("moral"));
		}
		CompoundNBT g = gensChoisi();
		int my = y + 32 + visibles() * LIGNE;
		if (g != null) {
			StringBuilder m = new StringBuilder();
			for (Economie.Besoin k : Economie.Besoin.values())
				if ((g.getInt("manques") >> k.ordinal() & 1) != 0)
					m.append(m.length() == 0 ? "Voudrait " : ", ").append(k.titre);
			LemopeUI.smallCentered(ms, font, m.length() == 0 ? "Ne manque de rien" : LemopeUI.couper(font, m.toString(), (PD - 12) * 4 / 3), x + PD / 2, my + 16, m.length() == 0 ? 0xFF70D080 : 0xFFFFA050);
		}
		if (g == null) {
			LemopeUI.smallCentered(ms, font, "Clique sur quelqu'un pour choisir son métier", x + PD / 2, my + 5, T.muted);
			return;
		}
		int v = g.getInt("voulu");
		Chantier p = parId(v == 0 ? g.getInt("poste") : v);
		String nomPoste = p == null || Metier.de(p.bat) == null ? "aucun" : Metier.de(p.bat).titre;
		LemopeUI.smallCentered(ms, font, v == 0 ? "La cité choisit : " + nomPoste : v < 0 ? "Pas de métier" : "Ton choix : " + nomPoste, x + PD / 2, my + 5, v == 0 ? T.text : Theme.OR_CLAIR);
	}

	private static void jauge(MatrixStack ms, int x, int y, int n) {
		LemopeUI.rect(ms, x, y, 24, 5, 0xFF0A0E14);
		LemopeUI.rect(ms, x + 1, y + 1, 22 * Math.max(0, Math.min(100, n)) / 100, 3, n < 30 ? 0xFFE05040 : n < 60 ? 0xFFE8B43C : 0xFF70D080);
	}

	/** Le nom au-dessus de chaque habitant, quand la liste est ouverte. */
	private void nomsGens(MatrixStack ms) {
		for (int i = 0; i < gens.size(); i++) {
			BlockPos p = BlockPos.fromLong(gens.getCompound(i).getLong("pos"));
			double[] e = VueDuDessus.ecran(p.getX() + 0.5, p.getY() + 2.4, p.getZ() + 0.5, width, height);
			if (e == null || e[0] < 0 || e[0] > width || e[1] < 0 || e[1] > carteY() - 24 || surInterface(e[0], e[1]))
				continue;
			String n = gens.getCompound(i).getString("nom");
			int l = font.getStringWidth(n) * 3 / 4 + 4, x = (int) e[0], y = (int) e[1];
			LemopeUI.rect(ms, x - l / 2, y - 4, l, 9, 0xB0183010);
			LemopeUI.smallCentered(ms, font, n, x, y - 2, gens.getCompound(i).getInt("id") == choisiGens ? Theme.OR_CLAIR : 0xFFC8FFB8);
		}
	}

	private void panneauCopie(MatrixStack ms) {
		int x = width - PD - 6, y = 26;
		panneau(ms, x, y, PD, hauteurDroite());
		font.drawStringWithShadow(ms, "Copier", x + 8, y + 6, Theme.OR_CLAIR);
		if (volume == null) {
			int ty = y + 20;
			for (String l : LemopeUI.wrap(font, coinA == null ? "Clique sur un coin de ta construction, sur l'herbe." : "Clique maintenant sur le coin opposé.", (PD - 16) * 4 / 3)) {
				LemopeUI.small(ms, font, l, x + 8, ty, T.text);
				ty += 9;
			}
			return;
		}
		String t = volume[5] < 0 ? "Trop grand (" + PlanJoueur.COTE_MAX + " au plus)"
				: (volume[2] - volume[0] + 1) + " × " + (volume[3] - volume[1] + 1) + ", hauteur " + (volume[5] - volume[4]);
		LemopeUI.small(ms, font, t, x + 8, y + 20, volume[5] < 0 ? Theme.DANGER : T.text);
		LemopeUI.smallCentered(ms, font, prof == 0 ? "Sans la cave" : "Cave : " + prof + " blocs", x + PD / 2, y + 58, T.text);
	}

	private void panneauBatiment(MatrixStack ms, Chantier c) {
		int x = width - PD - 6, y = 26;
		panneau(ms, x, y, PD, hauteurDroite());
		font.drawStringWithShadow(ms, c.titre(), x + 8, y + 6, Theme.OR_CLAIR);
		if (c.fini) {
			LemopeUI.small(ms, font, "Terminé, niveau " + c.niveau, x + 8, y + 18, 0xFF70D080);
			int ty = y + 28;
			for (String s : LemopeUI.wrap(font, c.bat.apport(c.niveau), (PD - 16) * 4 / 3)) {
				LemopeUI.small(ms, font, s, x + 8, ty, T.muted);
				ty += 7;
			}
			if (hauteurMetier(c) > 0) {
				StringBuilder qui = new StringBuilder();
				int n = 0;
				for (int i = 0; i < gens.size(); i++)
					if (gens.getCompound(i).getInt("poste") == c.id) {
						qui.append(n++ == 0 ? "" : ", ").append(gens.getCompound(i).getString("nom"));
					}
				LemopeUI.small(ms, font, LemopeUI.couper(font, n == 0 ? "Personne n'y travaille" : "Au travail (" + n + "/" + Metier.places(c) + ") : " + qui, (PD - 16) * 4 / 3), x + 8, y + 45, n == 0 ? 0xFFFFA050 : 0xFF70D080);
			}
			if (plusGrand(c))
				panneauNiveau(ms, c, x, y + hauteurMetier(c));
		} else {
			LemopeUI.small(ms, font, c.etape == 0 ? "En attente" : c.etape < c.colonnes() ? "Le terrain est aplani..." : (c.agrandit ? "Vers le niveau " + c.niveau + " : " : "En construction : ") + 100 * c.etape / c.total() + " %", x + 8,
					y + 18, T.text);
			LemopeUI.small(ms, font, "Reste à fournir pour ce bâtiment :", x + 8, y + 27, T.muted);
			LemopeUI.small(ms, font, liste(c.reste(), 0), x + 8, y + 36, T.text);
			LemopeUI.small(ms, font, liste(c.reste(), 2), x + 8, y + 45, T.text);
		}
	}

	/** Le niveau suivant : ce qu'il apporte, son prix, et le batiment en petit sous le panneau. */
	private void panneauNiveau(MatrixStack ms, Chantier c, int x, int y) {
		int n = c.niveau + 1;
		LemopeUI.rect(ms, x + 6, y + 44, PD - 12, 1, T.frame);
		LemopeUI.small(ms, font, niveau >= n ? "Niveau " + n + " :" : "Niveau " + n + ", à l'âge « " + Territoires.AGES[n - 1] + " » :", x + 8, y + 48, niveau >= n ? Theme.OR_CLAIR : 0xFFFFA050);
		int ty = y + 56;
		for (String s : LemopeUI.wrap(font, c.bat.apport(n), (PD - 16) * 4 / 3)) {
			LemopeUI.small(ms, font, s, x + 8, ty, T.text);
			ty += 7;
		}
		Modele m = Modele.agrandir(c.bat, n);
		if (m == null)
			return;
		LemopeUI.small(ms, font, liste(m.restes[0], 0), x + 8, y + 72, T.muted);
		LemopeUI.small(ms, font, liste(m.restes[0], 2), x + 8, y + 79, T.muted);
		StringBuilder s = new StringBuilder();
		m.speciaux(0).forEach((i, k) -> s.append(s.length() == 0 ? "" : ", ").append(k).append(" ").append(new ItemStack(i).getDisplayName().getString()));
		int t = 84;
		y = 26;
		panneau(ms, x - t - 4, y, t, s.length() == 0 ? t : t + 12);
		if (s.length() > 0)
			LemopeUI.smallCentered(ms, font, LemopeUI.couper(font, "+ " + s, (t - 6) * 4 / 3), x - 4 - t / 2, y + t + 1, 0xFFFFA050);
		Chantier v = new Chantier(c.bat, BlockPos.ZERO, 0);
		v.niveau = n;
		v.murs = c.murs;
		v.toits = c.toits;
		vignettes.computeIfAbsent(-1, k -> new Fantome()).vignette(ms, v, x - t, y + 4, t - 8);
	}

	static String liste(int[] n, int debut) {
		StringBuilder s = new StringBuilder();
		for (int f = debut; f < debut + 2; f++)
			s.append(s.length() > 0 ? "   " : "").append(FAMILLES[f]).append(" : ").append(compte(f, n[f]));
		return s.toString();
	}

	private void cartes(MatrixStack ms, int mx, int my) {
		int c = carte(), y = carteY(), sous = carteSous(mx, my);
		if (nombre() == 0) {
			String t = "Aucun plan pour l'instant : construis quelque chose, puis « Copier une construction ».";
			int l = font.getStringWidth(t) * 3 / 4 + 16;
			LemopeUI.rect(ms, (width - l) / 2, y + 8, l, 20, 0xC0101A26);
			LemopeUI.smallCentered(ms, font, t, width / 2, y + 15, T.text);
			return;
		}
		LemopeUI.rect(ms, carteX(0) - 4, y - 4, carteX(nombre() - 1) + c + 8 - carteX(0), c + 8, 0xC0101A26);
		for (int i = 0; i < nombre(); i++) {
			int x = carteX(i);
			boolean pris = mesPlans ? choixPlan == PLANS.get(i) : choix == Batiment.cartes()[i];
			LemopeUI.rect(ms, x, y, c, c, pris ? 0xFF3A4A2A : i == sous ? 0xFF2A3A4E : T.slotBg);
			LemopeUI.outline(ms, x, y, c, c, pris ? Theme.OR : i == sous ? T.accent : T.slotEdge);
			if (mesPlans)
				cartePlan(ms, PLANS.get(i), x, y, c);
			else
				carteBatiment(ms, Batiment.cartes()[i], x, y, c);
		}
	}

	private void cartePlan(MatrixStack ms, PlanJoueur p, int x, int y, int c) {
		vignettes.computeIfAbsent(p.id, k -> new Fantome()).vignette(ms, Chantier.de(p, BlockPos.ZERO, 0), x + 3, y + 1, c - 10);
		ms.push();
		ms.translate(0, 0, 300);
		LemopeUI.smallCentered(ms, font, LemopeUI.couper(font, p.nom, c * 4 / 3 - 4), x + c / 2, y + c - 8, T.text);
		ms.pop();
	}

	private void carteBatiment(MatrixStack ms, Batiment b, int x, int y, int c) {
		boolean ferme = b.age > niveau, fait = false;
		for (Chantier ch : chantiers)
			fait |= b.max == 1 && ch.bat == b;
		minecraft.getTextureManager().bindTexture(new ResourceLocation("lemopemodv2", "textures/screens/village/" + b.id + ".png"));
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		float l = ferme || fait ? 0.35F : 1F;
		RenderSystem.color4f(l, l, l, 1F);
		blit(ms, x + 2, y + 2, c - 4, c - 4, 0F, 0F, 96, 96, 96, 96);
		RenderSystem.color4f(1F, 1F, 1F, 1F);
		if (ferme)
			LemopeUI.smallCentered(ms, font, Territoires.AGES[b.age - 1], x + c / 2, y + c - 8, 0xFFFFA050);
		else if (fait)
			LemopeUI.smallCentered(ms, font, "posé", x + c / 2, y + c - 8, 0xFFBFE4FF);
	}

	private void infobulle(MatrixStack ms, int carte, String titre, String texte, String taille, Modele m) {
		List<String> l = LemopeUI.wrap(font, texte, 200);
		int w = 166, h = 46 + l.size() * 8, x = MathHelper.clamp(carteX(carte) + carte() / 2 - w / 2, 4, width - w - 4), y = carteY() - h - 6;
		ms.push();
		ms.translate(0, 0, 400);
		LemopeUI.rect(ms, x, y, w, h, 0xF0101A26);
		LemopeUI.outline(ms, x, y, w, h, T.frame);
		font.drawStringWithShadow(ms, titre, x + 7, y + 6, Theme.OR_CLAIR);
		int ty = y + 18;
		for (String s : l) {
			LemopeUI.small(ms, font, s, x + 7, ty, T.text);
			ty += 8;
		}
		LemopeUI.small(ms, font, taille, x + 7, ty, T.muted);
		if (m != null) {
			LemopeUI.small(ms, font, liste(m.restes[0], 0), x + 7, ty + 9, T.muted);
			LemopeUI.small(ms, font, liste(m.restes[0], 2), x + 7, ty + 17, T.muted);
		}
		ms.pop();
	}
}
