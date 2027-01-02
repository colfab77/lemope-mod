package net.mcreator.lemopemod.village.client;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.Zone;
import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Modele;
import net.mcreator.lemopemod.village.Metier;
import net.mcreator.lemopemod.village.Habitant;
import net.mcreator.lemopemod.village.Economie;
import net.mcreator.lemopemod.village.Chantier;
import net.mcreator.lemopemod.village.Carnet;
import net.mcreator.lemopemod.village.Batiment;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.Decor.Icone;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.guilde.Territoires;

import org.lwjgl.glfw.GLFW;

import java.util.function.Predicate;
import java.util.Map;
import java.util.Locale;
import java.util.List;
import java.util.HashMap;
import java.util.Collections;
import java.util.ArrayList;

import java.text.Normalizer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Le menu du royaume : toute la cite en un regard. Vert, tout va bien ; orange, il faut y penser ; rouge, c'est arrete.
 * Chaque image redessine ses boutons (voir bouton et touche) : rien a remettre en place quand les donnees changent.
 * Donnees et demandes : village/Royaume.java. Portraits : outils/village/portraits.py.
 */
@OnlyIn(Dist.CLIENT)
public class RoyaumeScreen extends Screen {
	private static final Theme T = Theme.GUILDE;
	static final int VERT = 0xFF74DE8C, ORANGE = 0xFFFFB050, ROUGE = 0xFFFF6B6B, BLEU = 0xFF8FB6FF;
	private static final int FOND = 0xFF0D1526, LIGNE = 0xFF18243F, LIGNE_VUE = 0xFF263860;
	private static final ResourceLocation PORTRAITS = new ResourceLocation("lemopemodv2:textures/screens/village/portraits.png");
	private static final ItemStack[] FAMILLES = {new ItemStack(Items.OAK_LOG), new ItemStack(Items.COBBLESTONE), new ItemStack(Items.GLASS), new ItemStack(Items.WHITE_WOOL)};
	private static final ItemStack[] BESOINS = {new ItemStack(Items.RED_BED), new ItemStack(Items.BREAD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.PUMPKIN_PIE), new ItemStack(Items.JUKEBOX), new ItemStack(Items.BOOK), new ItemStack(Items.HONEY_BOTTLE)};

	public enum Page {
		APERCU("Aperçu", Icone.SOLEIL), HABITANTS("Habitants", Icone.MAIN), BATIMENTS("Bâtiments", Icone.FANION), RESERVES("Réserves", Icone.COFFRE), CARNET("Carnet", Icone.PLUME), DEFENSE("Défense", Icone.BOUCLIER), LOIS("Lois", Icone.ETOILE);

		final String titre;
		final Icone icone;

		Page(String titre, Icone icone) {
			this.titre = titre;
			this.icone = icone;
		}
	}

	private enum Genre {
		OR, BLEU, SOMBRE, DANGER
	}

	/** Une place ou l'on peut cliquer, et ce que la souris y apprend. */
	private static final class Touche {
		final int x, y, w, h;
		final String nom, aide;
		final Runnable action;

		Touche(int x, int y, int w, int h, String nom, String aide, Runnable action) {
			this.x = x;
			this.y = y;
			this.w = w;
			this.h = h;
			this.nom = nom;
			this.aide = aide;
			this.action = action;
		}

		boolean sur(double mx, double my) {
			return mx >= x && my >= y && mx < x + w && my < y + h;
		}
	}

	/** Une chose a faire, avec son bouton. */
	private static final class Tache {
		final int couleur;
		final String titre, detail, bouton;
		final Runnable action;
		CompoundNBT gens;
		ItemStack objet = ItemStack.EMPTY;

		Tache(int couleur, String titre, String detail, String bouton, Runnable action) {
			this.couleur = couleur;
			this.titre = titre;
			this.detail = detail;
			this.bouton = bouton;
			this.action = action;
		}

		Tache de(CompoundNBT g) {
			gens = g;
			return this;
		}

		Tache avec(ItemStack s) {
			objet = s;
			return this;
		}
	}

	/** Une ligne de la petite liste qui s'ouvre pour choisir quelqu'un ou un metier. */
	private static final class Choix {
		final String titre, detail;
		final int couleur;
		final Runnable action;
		CompoundNBT gens;
		Batiment bat;

		Choix(String titre, String detail, int couleur, Runnable action) {
			this.titre = titre;
			this.detail = detail;
			this.couleur = couleur;
			this.action = action;
		}
	}

	private static final class Objet {
		final ItemStack s;
		final String nom, cle;
		final int n, depuis;
		final boolean suivi;
		final int[] ou;

		Objet(CompoundNBT t) {
			s = ItemStack.read(t.getCompound("objet"));
			nom = s.getDisplayName().getString();
			cle = simple(nom);
			n = t.getInt("n");
			suivi = t.contains("depuis");
			depuis = t.getInt("depuis");
			ou = t.getIntArray("ou");
		}
	}

	/** La derniere page ouverte, et ce qu'on y regardait. */
	private static Page page = Page.APERCU;
	private static int vuGens, vuBat, filtreGens, filtreBat, filtreObjets;
	private static String cherche = "";

	private CompoundNBT d = new CompoundNBT();
	private BlockPos hotel = BlockPos.ZERO;
	private final List<Chantier> chantiers = new ArrayList<>();
	private final List<CompoundNBT> gens = new ArrayList<>();
	private final List<Objet> objets = new ArrayList<>();
	private final List<Tache> taches = new ArrayList<>();
	private final Map<Integer, Integer> places = new HashMap<>();
	private int lits, postes, pris, repas, civils, niveau;

	private final List<Touche> touches = new ArrayList<>();
	private List<Choix> liste;
	private String titreListe = "";
	private int defile, defileListe, max, maxListe;
	private String vuObjet = "";
	private TextFieldWidget champ;
	private int x, y, W, H, mx, my, tics;
	private String message = "";
	private long finMessage;

	private RoyaumeScreen() {
		super(new StringTextComponent("Menu du royaume"));
	}

	// ---------------------------------------------------------------- donnees

	public static void demander() {
		VillageReseau.royaume("ouvrir", 0, 0);
	}

	public static void recevoir(CompoundNBT t) {
		Minecraft mc = Minecraft.getInstance();
		RoyaumeScreen s = mc.currentScreen instanceof RoyaumeScreen ? (RoyaumeScreen) mc.currentScreen : null;
		if (s == null) {
			if (!t.getBoolean("ouvre"))
				return;
			s = new RoyaumeScreen();
		}
		for (Page p : Page.values())
			if (p.name().equalsIgnoreCase(t.getString("page")))
				page = p;
		if (t.getInt("montre") != 0) {
			vuBat = t.getInt("montre");
			filtreBat = 0;
		}
		s.lire(t);
		if (mc.currentScreen != s)
			mc.displayGuiScreen(s);
	}

	/** Les reponses de la cite (« il manque... », « trop loin... ») s'affichent dans la fenetre. */
	public static void message(CompoundNBT t) {
		Screen s = Minecraft.getInstance().currentScreen;
		if (s instanceof RoyaumeScreen && t.contains("message"))
			((RoyaumeScreen) s).dire(t.getString("message"));
	}

	private void dire(String m) {
		if (m.isEmpty())
			return;
		message = m;
		finMessage = System.currentTimeMillis() + 5000;
	}

	/** Sans accent ni majuscule, pour la recherche. */
	private static String simple(String s) {
		return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
	}

	private void lire(CompoundNBT t) {
		d = t;
		hotel = BlockPos.fromLong(t.getLong("pos"));
		niveau = t.getInt("niveau");
		lits = t.getInt("lits");
		dire(t.getString("message"));
		chantiers.clear();
		for (int i = 0; i < t.getList("chantiers", 10).size(); i++) {
			Chantier c = Chantier.lire(t.getList("chantiers", 10).getCompound(i), VueScreen.PLANS);
			if (c != null)
				chantiers.add(c);
		}
		places.clear();
		int[] p = t.getIntArray("places");
		for (int i = 0; i + 1 < p.length; i += 2)
			places.put(p[i], p[i + 1]);
		gens.clear();
		for (int i = 0; i < t.getList("habitants", 10).size(); i++)
			gens.add(t.getList("habitants", 10).getCompound(i));
		objets.clear();
		for (int i = 0; i < t.getList("reserves", 10).size(); i++)
			objets.add(new Objet(t.getList("reserves", 10).getCompound(i)));
		postes = pris = repas = civils = 0;
		for (Chantier c : chantiers)
			if (embauche(c)) {
				postes += places(c);
				pris += Math.min(places(c), equipe(c).size());
			}
		for (CompoundNBT g : gens)
			civils += g.getBoolean("aventure") ? 0 : 1;
		for (int n : t.getCompound("eco").getIntArray("table"))
			repas += n;
		relireTaches();
	}

	private static boolean embauche(Chantier c) {
		return Metier.de(c.bat) != null && c.bat != Batiment.GUILDE && c.sert();
	}

	private int places(Chantier c) {
		return places.getOrDefault(c.id, 0);
	}

	/** Ceux qui y travaillent, ou qui y dorment. */
	private List<CompoundNBT> equipe(Chantier c) {
		List<CompoundNBT> l = new ArrayList<>();
		for (CompoundNBT g : gens)
			if (g.getInt(Metier.de(c.bat) == null ? "maison" : "poste") == c.id)
				l.add(g);
		return l;
	}

	private CompoundNBT gens(int id) {
		for (CompoundNBT g : gens)
			if (id != 0 && g.getInt("id") == id)
				return g;
		return null;
	}

	private Chantier bat(int id) {
		for (Chantier c : chantiers)
			if (id != 0 && c.id == id)
				return c;
		return null;
	}

	private static boolean libre(CompoundNBT g) {
		return g.getInt("poste") == 0 && !g.getBoolean("aventure");
	}

	private String metier(CompoundNBT g) {
		Chantier c = bat(g.getInt("poste"));
		return g.getBoolean("aventure") ? "Aventurier" : c == null || Metier.de(c.bat) == null ? "Sans métier" : Metier.de(c.bat).titre;
	}

	private static String faire(CompoundNBT g) {
		Habitant.Activite a = Habitant.Activite.values()[Math.floorMod(g.getByte("act"), Habitant.Activite.values().length)];
		return a == Habitant.Activite.TRAVAILLE && !g.getString("fait").isEmpty() ? g.getString("fait") : a.titre;
	}

	private boolean peutGrandir(Chantier c) {
		return c.fini && c.niveau < c.bat.niveaux() && c.niveau < niveau;
	}

	private int vides(Chantier c) {
		return embauche(c) ? Math.max(0, places(c) - equipe(c).size()) : 0;
	}

	// ---------------------------------------------------------------- ce qu'il y a a faire

	private void bande(String op, String cle, String v) {
		CompoundNBT t = new CompoundNBT();
		t.putString(cle, v);
		agir(op, t);
	}

	/** Une demande qui existe deja pour la vue du dessus, puis on relit la cite. */
	private void agir(String quoi, CompoundNBT t) {
		VillageReseau.demander(quoi, t);
		VillageReseau.royaume("lire", 0, 0);
	}

	private void agir(String quoi, String cle, int n) {
		CompoundNBT t = new CompoundNBT();
		t.putInt(cle, n);
		agir(quoi, t);
	}

	private void aller(Page p) {
		page = p;
		defile = 0;
		liste = null;
		init(minecraft, width, height);
	}

	private void voirBat(int id, int filtre) {
		vuBat = id;
		filtreBat = filtre;
		aller(Page.BATIMENTS);
	}

	private void relireTaches() {
		taches.clear();
		CompoundNBT raids = d.getCompound("raids"), eco = d.getCompound("eco");
		if (raids.getBoolean("alerte"))
			taches.add(new Tache(ROUGE, "Alerte !", raids.getString("etat"), "Défense", () -> aller(Page.DEFENSE)).avec(new ItemStack(Items.IRON_SWORD)));
		if (trouver(Batiment.HOTEL_DE_VILLE) == null)
			taches.add(new Tache(ROUGE, "Pas d'hôtel de ville", "C'est lui qui attire les habitants", "Le poser", () -> poser(Batiment.HOTEL_DE_VILLE)).avec(Batiment.HOTEL_DE_VILLE.icone()));
		if (civils > 0 && repas < civils)
			taches.add(new Tache(ROUGE, "Presque plus rien à manger", repas + " repas pour " + civils + " habitants", "Réserves", () -> {
				filtreObjets = 1;
				aller(Page.RESERVES);
			}).avec(new ItemStack(Items.BREAD)));
		ListNBT s = d.getList("soucis", 10);
		for (int i = 0; i < s.size(); i++) {
			CompoundNBT x = s.getCompound(i);
			CompoundNBT g = gens(x.getInt("qui"));
			if (g != null && libre(g))
				continue; // il vient de quitter ce poste
			String t = x.getString("texte");
			BlockPos ou = BlockPos.fromLong(x.getLong("pos"));
			boolean attente = t.contains("en route"), champ = t.contains("pas de champ"), enclos = t.contains("pas d'enclos"), caravane = t.contains("quoi vendre");
			taches.add(new Tache(attente ? BLEU : ORANGE, g == null ? attente ? "Bientôt" : "La cité" : g.getString("nom") + ", " + metier(g).toLowerCase(Locale.ROOT), champ ? "Il lui faut un champ." : enclos ? "Il lui faut un enclos." : caravane ? "Choisis ce qu'il vend." : t, attente ? "" : champ || enclos ? "Tracer" : caravane ? "Choisir" : "Voir", () -> {
				if (caravane)
					fenetre(Batiment.COMPTOIR);
				else
					VueScreen.ouvrirPuis(hotel, ou, v -> {
						if (champ || enclos)
							v.tracer(champ ? Zone.Sorte.CHAMP : Zone.Sorte.ENCLOS);
					});
			}).de(g).avec(new ItemStack(Items.WRITABLE_BOOK)));
		}
		ListNBT c = d.getList("carnet", 10);
		for (int i = 0; i < c.size(); i++) {
			CompoundNBT x = c.getCompound(i);
			if (x.getByte("etat") != Carnet.Etat.JOUEUR.ordinal())
				continue;
			Batiment b = Batiment.de(x.getString("bat"));
			Chantier ch = b == null ? null : trouver(b);
			String quoi = nomDemande(x) + " × " + x.getInt("n");
			if (b != null)
				taches.add(new Tache(ORANGE, quoi, ch == null ? "À bâtir : " + b.titre : "Poste vide : " + b.titre, ch == null ? "Bâtir" : "Embaucher", () -> {
					if (ch == null)
						poser(b);
					else
						choisirQuelquun(ch);
				}).avec(objet(x.getString("objet"))));
			else
				taches.add(new Tache(ORANGE, quoi, "À apporter toi-même", "Déposer", () -> agir(VillageReseau.DEPOSER, new CompoundNBT())).avec(objet(x.getString("objet"))));
		}
		int dehors = 0, oisifs = 0;
		CompoundNBT sans = null, oisif = null;
		for (CompoundNBT g : gens) {
			if (!g.getBoolean("lit") && !g.getBoolean("aventure")) {
				dehors++;
				sans = g;
			}
			if (libre(g)) {
				oisifs++;
				oisif = g;
			}
		}
		if (dehors > 0)
			taches.add(new Tache(ORANGE, dehors > 1 ? dehors + " habitants sans lit" : sans.getString("nom") + " n'a pas de lit", "Il faut une maison", "Poser", () -> poser(Batiment.MAISON_A)).de(sans));
		if (oisifs > 0 && pris < postes)
			taches.add(new Tache(ORANGE, oisifs > 1 ? oisifs + " habitants sans métier" : oisif.getString("nom") + " n'a pas de métier", postes - pris > 1 ? postes - pris + " postes sont vides" : "Un poste est vide", "Les placer", () -> VillageReseau.royaume("placer", 0, 0)).de(oisif));
		else if (oisifs > 0)
			taches.add(new Tache(BLEU, oisifs > 1 ? oisifs + " habitants sans métier" : oisif.getString("nom") + " n'a pas de métier", "Tous les postes sont pris", "Bâtir", () -> VueScreen.ouvrirPuis(hotel, null, null)).de(oisif));
		else if (pris < postes && dehors == 0)
			taches.add(new Tache(BLEU, postes - pris > 1 ? postes - pris + " postes vides" : "Un poste vide", "Une maison de plus amènera du monde", "Poser", () -> poser(Batiment.MAISON_A)).avec(Batiment.MAISON_A.icone()));
		int n = 0;
		Chantier grand = null;
		for (Chantier ch : chantiers)
			if (peutGrandir(ch)) {
				n++;
				if (grand == null || ch.niveau < grand.niveau)
					grand = ch;
			}
		if (n > 0) {
			int id = grand.id;
			taches.add(new Tache(BLEU, n > 1 ? n + " bâtiments peuvent grandir" : grand.titre() + " peut grandir", "D'abord : " + grand.titre() + ", niveau " + (grand.niveau + 1), "Voir", () -> voirBat(id, 1)).avec(grand.bat.icone()));
		}
		if (niveau < Territoires.AGES.length && d.getInt("bourse") >= Territoires.COUTS[niveau])
			taches.add(new Tache(BLEU, "Nouvel âge : " + Territoires.AGES[niveau], "Tu as de quoi payer", "Y passer", () -> VillageReseau.royaume("agrandir", 0, 0)).avec(new ItemStack(Items.NETHER_STAR)));
		if (eco.getInt("tresor") >= 100)
			taches.add(new Tache(BLEU, "Le trésor se remplit", Territoires.montant(eco.getInt("tresor")), "Prendre", () -> agir(VillageReseau.TRESOR, new CompoundNBT())).avec(new ItemStack(Items.GOLD_INGOT)));
		taches.sort((a, b) -> rang(a.couleur) - rang(b.couleur));
	}

	private static int rang(int couleur) {
		return couleur == ROUGE ? 0 : couleur == ORANGE ? 1 : 2;
	}

	private Chantier trouver(Batiment b) {
		for (Chantier c : chantiers)
			if (c.bat == b)
				return c;
		return null;
	}

	private void poser(Batiment b) {
		VueScreen.ouvrirPuis(hotel, hotel, v -> v.choisir(b));
	}

	private static ItemStack objet(String id) {
		Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		return i == null ? ItemStack.EMPTY : new ItemStack(i);
	}

	private static String nomDemande(CompoundNBT x) {
		return x.getString("titre").isEmpty() ? objet(x.getString("objet")).getDisplayName().getString() : x.getString("titre");
	}

	/** La fenetre propre a un batiment (commandes, missions...) ; on revient ici en la fermant. */
	private void fenetre(Batiment b) {
		RoyaumeHud.revenir();
		VueScreen.ouvrir(b);
	}

	private boolean garde(CompoundNBT g) {
		Chantier ch = g.getBoolean("aventure") ? null : bat(g.getInt("poste"));
		return ch != null && ch.bat == Batiment.GARDE;
	}

	private void equiper(int id) {
		RoyaumeHud.revenir();
		GardesScreen.ouvrir(id);
	}

	private void demande(String op, int id, int n) {
		liste = null;
		VillageReseau.royaume(op, id, n);
	}

	/** Qui mettre dans ce batiment : les plus doues d'abord, ceux qui n'ont rien a faire avant les autres. */
	private void choisirQuelquun(Chantier c) {
		Metier m = Metier.de(c.bat);
		List<CompoundNBT> l = new ArrayList<>();
		for (CompoundNBT g : gens)
			if (!g.getBoolean("aventure") && g.getInt("poste") != c.id && Metier.peut(c.bat, g.getString("peuple")))
				l.add(g);
		l.sort((a, b) -> libre(a) != libre(b) ? libre(a) ? -1 : 1 : don(m, b) - don(m, a));
		liste = new ArrayList<>();
		titreListe = c.titre() + " : qui embaucher ?";
		defileListe = 0;
		for (CompoundNBT g : l) {
			Choix x = new Choix(g.getString("nom"), (libre(g) ? "Libre" : "Déjà : " + metier(g)) + don(don(m, g)), libre(g) ? VERT : T.muted, () -> demande("embaucher", g.getInt("id"), c.id));
			x.gens = g;
			liste.add(x);
		}
	}

	private static int don(Metier m, CompoundNBT g) {
		return m.gout(g.getString("peuple"), g.getByte("visage"), Habitant.Caractere.values()[Math.floorMod(g.getByte("car"), Habitant.Caractere.values().length)]);
	}

	private static String don(int n) {
		return n >= 4 ? "  ·  très doué" : n > 0 ? "  ·  aime ce métier" : n < 0 ? "  ·  n'aime pas ça" : "";
	}

	/** Le metier de quelqu'un : tous les postes, les vides et les plus adaptes d'abord. */
	private void choisirMetier(CompoundNBT g) {
		int id = g.getInt("id");
		liste = new ArrayList<>();
		titreListe = "Quel métier pour " + g.getString("nom") + " ?";
		defileListe = 0;
		List<Chantier> l = new ArrayList<>();
		for (Chantier c : chantiers)
			if (embauche(c) && places(c) > 0 && Metier.peut(c.bat, g.getString("peuple")))
				l.add(c);
		l.sort((a, b) -> vides(a) > 0 != vides(b) > 0 ? vides(a) > 0 ? -1 : 1 : don(Metier.de(b.bat), g) - don(Metier.de(a.bat), g));
		for (Chantier c : l) {
			boolean ici = c.id == g.getInt("poste");
			Choix x = new Choix(Metier.de(c.bat).titre, (ici ? "Il y travaille" : vides(c) > 0 ? "Une place libre" : "Complet : il remplacera quelqu'un") + don(don(Metier.de(c.bat), g)), ici ? BLEU : vides(c) > 0 ? VERT : T.muted, () -> demande("embaucher", id, c.id));
			x.bat = c.bat;
			liste.add(x);
		}
		liste.add(new Choix("La cité choisit", "Il prendra la place qui lui va le mieux", T.text, () -> demande("embaucher", id, 0)));
		liste.add(new Choix("Sans métier", "Il reste libre jusqu'à ce que tu décides", T.text, () -> demande("embaucher", id, -1)));
	}

	// ---------------------------------------------------------------- l'ecran

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		W = Math.min(600, width - 20);
		H = Math.min(330, height - 36);
		x = (width - W) / 2;
		y = (height - H) / 2 + 5;
		children.clear();
		champ = null;
		if (page == Page.RESERVES) {
			champ = new TextFieldWidget(font, cx() + 18, cy() + 4, Math.max(70, gauche() - 24), 12, new StringTextComponent("Chercher"));
			champ.setMaxStringLength(40);
			champ.setEnableBackgroundDrawing(false);
			champ.setText(cherche);
			champ.setResponder(s -> {
				cherche = s;
				defile = 0;
			});
			children.add(champ);
		}
	}

	@Override
	public void tick() {
		if (champ != null)
			champ.tick();
		if (++tics % 20 == 0)
			VillageReseau.royaume("lire", 0, 0);
	}

	private int cote() {
		return W < 460 ? 72 : 88;
	}

	private int cx() {
		return x + 10 + cote() + 7;
	}

	private int cy() {
		return y + 16;
	}

	private int cw() {
		return x + W - 11 - cx();
	}

	private int ch() {
		return y + H - 12 - cy();
	}

	/** Largeur de la liste, a gauche de la fiche. */
	private int gauche() {
		return cw() - fiche() - 5;
	}

	private int fiche() {
		return Math.max(132, Math.min(190, cw() * 2 / 5));
	}

	@Override
	public void render(MatrixStack ms, int sx, int sy, float pt) {
		renderBackground(ms);
		touches.clear();
		boolean choix = liste != null;
		mx = choix ? -1000 : sx;
		my = choix ? -1000 : sy;
		Decor.cadre(ms, x, y, W, H, T);
		Decor.titre(ms, font, x + W / 2, y, d.getString("nom"), T);
		onglets(ms);
		switch (page) {
			case APERCU :
				apercu(ms);
				break;
			case HABITANTS :
				habitants(ms);
				break;
			case BATIMENTS :
				batiments(ms);
				break;
			case RESERVES :
				reserves(ms, sx, sy, pt);
				break;
			case CARNET :
				carnet(ms);
				break;
			case DEFENSE :
				defense(ms);
				break;
			default :
				lois(ms);
		}
		if (System.currentTimeMillis() < finMessage) {
			int l = Math.min(W - 20, font.getStringWidth(message) + 16);
			ms.push();
			ms.translate(0, 0, 420);
			LemopeUI.rect(ms, width / 2 - l / 2, y + H - 9, l, 14, 0xF0101A26);
			LemopeUI.outline(ms, width / 2 - l / 2, y + H - 9, l, 14, T.frame);
			font.drawStringWithShadow(ms, LemopeUI.couper(font, message, l - 10), width / 2F - Math.min(l - 10, font.getStringWidth(message)) / 2F, y + H - 6, 0xFFFFFFFF);
			ms.pop();
		}
		if (choix) {
			mx = sx;
			my = sy;
			choixOuvert(ms);
		}
		for (int i = touches.size() - 1; i >= 0; i--)
			if (touches.get(i).sur(sx, sy)) {
				if (!touches.get(i).aide.isEmpty()) {
					List<StringTextComponent> l = new ArrayList<>();
					for (String s : touches.get(i).aide.split("\n"))
						for (String t : LemopeUI.wrap(font, s, 190))
							l.add(new StringTextComponent(t));
					net.minecraftforge.fml.client.gui.GuiUtils.drawHoveringText(ms, l, sx, sy, width, height, 210, font);
				}
				break;
			}
	}

	private void onglets(MatrixStack ms) {
		int n = Page.values().length, h = Math.min(22, (ch() - 24) / n - 2), ox = x + 10;
		for (Page p : Page.values()) {
			int oy = cy() + p.ordinal() * (h + 2);
			bouton(ms, ox, oy, cote(), h, p.titre, p.icone, p == page ? Genre.OR : Genre.SOMBRE, true, "", () -> aller(p), false);
			int alertes = p == Page.APERCU ? 0 : alertes(p);
			if (alertes > 0) {
				String s = alertes > 9 ? "9+" : "" + alertes;
				int l = font.getStringWidth(s) + 4;
				LemopeUI.rect(ms, ox + cote() - l, oy - 2, l + 2, 10, 0xFF5A1018);
				LemopeUI.rect(ms, ox + cote() - l + 1, oy - 1, l, 8, 0xFFE0444C);
				font.drawString(ms, s, ox + cote() - l + 3, oy - 1, 0xFFFFFFFF);
			}
		}
		bouton(ms, ox, cy() + ch() - 20, cote(), 20, "Bâtir", Icone.CUBE, Genre.OR, true, "La vue du dessus : poser, tourner, tracer.", () -> VueScreen.ouvrirPuis(hotel, null, null), true);
	}

	private int alertes(Page p) {
		int n = 0;
		switch (p) {
			case HABITANTS :
				for (CompoundNBT g : gens)
					n += libre(g) && pris < postes || !g.getBoolean("lit") && !g.getBoolean("aventure") ? 1 : 0;
				return n;
			case CARNET :
				for (int i = 0; i < d.getList("carnet", 10).size(); i++)
					n += d.getList("carnet", 10).getCompound(i).getByte("etat") == Carnet.Etat.JOUEUR.ordinal() ? 1 : 0;
				for (int i = 0; i < d.getList("soucis", 10).size(); i++) {
					CompoundNBT s = d.getList("soucis", 10).getCompound(i), g = gens(s.getInt("qui"));
					n += s.getString("texte").contains("en route") || g != null && libre(g) ? 0 : 1;
				}
				return n;
			case DEFENSE :
				return d.getCompound("raids").getBoolean("alerte") ? 1 : 0;
			default :
				return 0;
		}
	}

	// ---------------------------------------------------------------- les pieces du dessin

	private void panneau(MatrixStack ms, int px, int py, int w, int h, int bord) {
		LemopeUI.rect(ms, px, py, w, h, FOND);
		LemopeUI.outline(ms, px, py, w, h, bord);
	}

	private void touche(int tx, int ty, int w, int h, String nom, String aide, Runnable action) {
		touches.add(new Touche(tx, ty, w, h, nom, aide, action));
	}

	private boolean sous(int px, int py, int w, int h) {
		return mx >= px && my >= py && mx < px + w && my < py + h;
	}

	private void bouton(MatrixStack ms, int bx, int by, int w, int h, String mot, Icone ic, Genre g, boolean actif, String aide, Runnable action) {
		bouton(ms, bx, by, w, h, mot, ic, g, actif, aide, action, true);
	}

	private void bouton(MatrixStack ms, int bx, int by, int w, int h, String mot, Icone ic, Genre g, boolean actif, String aide, Runnable action, boolean centre) {
		boolean vu = actif && sous(bx, by, w, h);
		int haut, bas, bord, texte;
		if (!actif) {
			haut = bas = 0xFF1B2233;
			bord = 0xFF2A3348;
			texte = 0xFF66708A;
		} else if (g == Genre.OR) {
			haut = vu ? 0xFFFFDF80 : 0xFFE9BD55;
			bas = vu ? 0xFFDDA93C : 0xFFBE8A28;
			bord = vu ? 0xFFFFF2C4 : 0xFFF6D583;
			texte = 0xFF2B1D06;
		} else {
			haut = g == Genre.BLEU ? 0xFF33529A : g == Genre.DANGER ? 0xFF5A1C28 : 0xFF1B2846;
			bas = g == Genre.BLEU ? 0xFF223A74 : g == Genre.DANGER ? 0xFF38101A : 0xFF131D35;
			if (vu)
				haut = LemopeUI.mix(haut, 0xFFFFFFFF, 0.15F);
			bord = vu ? T.accent : g == Genre.BLEU ? 0xFF6688D0 : g == Genre.DANGER ? 0xFFB04050 : T.slotEdge;
			texte = vu ? 0xFFFFFFFF : g == Genre.SOMBRE ? 0xFFC4D0EA : 0xFFF2F5FF;
		}
		LemopeUI.rect(ms, bx, by, w, h, bord);
		LemopeUI.gradient(ms, bx + 1, by + 1, w - 2, h - 2, haut, bas);
		int ti = ic == null ? 0 : Math.min(12, h - 3), l = font.getStringWidth(mot), place = w - 6 - (ti == 0 ? 0 : ti + 3);
		float e = l > place ? Math.max(0.6F, place / (float) Math.max(1, l)) : 1;
		float tx = centre ? bx + (w - l * e - (ti == 0 ? 0 : ti + 3)) / 2F : bx + 6;
		if (ti > 0) {
			Decor.icone(ms, ic, Math.round(tx), by + (h - ti) / 2, ti, texte);
			tx += ti + 3;
		}
		ms.push();
		ms.translate(tx, by + (h - 8 * e) / 2F + 0.5F, 0);
		ms.scale(e, e, 1);
		font.drawString(ms, mot, 0, 0, texte);
		ms.pop();
		touche(bx, by, w, h, actif ? mot : mot + " (inactif)", aide, actif ? action : null);
	}

	/** Le visage d'un habitant dans son cadre. */
	private void portrait(MatrixStack ms, CompoundNBT g, int px, int py, int t, int bord) {
		LemopeUI.rect(ms, px, py, t, t, bord);
		int v = Math.max(0, g.getByte("visage"));
		minecraft.getTextureManager().bindTexture(PORTRAITS);
		RenderSystem.color4f(1, 1, 1, 1);
		blit(ms, px + 1, py + 1, t - 2, t - 2, v % 8 * 48, v / 8 * 48, 48, 48, 384, PORTRAIT_HAUT);
	}

	/** Hauteur de l'image des portraits (8 par ligne). */
	private static final int PORTRAIT_HAUT = (net.mcreator.lemopemod.village.Apparence.nombre() + 7) / 8 * 48;

	private void vignette(MatrixStack ms, Batiment b, int px, int py, int t) {
		if (b == Batiment.PERSO) {
			objet(b.icone(), px + t / 6, py + t / 6, t * 2 / 3);
			return;
		}
		minecraft.getTextureManager().bindTexture(new ResourceLocation("lemopemodv2", "textures/screens/village/" + b.id + ".png"));
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.color4f(1, 1, 1, 1);
		blit(ms, px, py, t, t, 0, 0, 96, 96, 96, 96);
		if (t >= 18) // les toits se ressemblent : son objet, dans le coin
			objet(b.icone(), px + t - t * 9 / 20, py + t - t * 9 / 20, t * 9 / 20);
	}

	private void objet(ItemStack s, int px, int py, int t) {
		if (s.isEmpty())
			return;
		RenderSystem.pushMatrix();
		RenderSystem.translatef(px, py, 0);
		RenderSystem.scalef(t / 16F, t / 16F, 1);
		itemRenderer.renderItemAndEffectIntoGUI(s, 0, 0);
		RenderSystem.popMatrix();
	}

	private void petit(MatrixStack ms, String s, int px, int py, int largeur, int couleur) {
		LemopeUI.small(ms, font, LemopeUI.couper(font, s, largeur * 4 / 3), px, py, couleur);
	}

	/** Un petit texte sur plusieurs lignes ; rend la hauteur prise. */
	private int lignes(MatrixStack ms, String s, int px, int py, int largeur, int maximum, int couleur) {
		List<String> l = LemopeUI.wrap(font, s, largeur * 4 / 3);
		for (int i = 0; i < l.size() && i < maximum; i++)
			LemopeUI.small(ms, font, i == maximum - 1 && l.size() > maximum ? LemopeUI.couper(font, l.get(i) + " " + l.get(i + 1), largeur * 4 / 3) : l.get(i), px, py + i * 8, couleur);
		return Math.min(maximum, l.size()) * 8;
	}

	private void barre(MatrixStack ms, int px, int py, int w, int h, double part, int couleur) {
		LemopeUI.rect(ms, px, py, w, h, 0xFF2C3A5C);
		LemopeUI.rect(ms, px + 1, py + 1, w - 2, h - 2, 0xFF070B14);
		LemopeUI.rect(ms, px + 1, py + 1, (int) Math.round((w - 2) * Math.max(0, Math.min(1, part))), h - 2, couleur);
	}

	private static int humeur(double v) {
		return v >= 0.6 ? VERT : v >= 0.35 ? ORANGE : ROUGE;
	}

	/** Les niveaux d'un batiment : des losanges pleins ou vides. */
	private void niveaux(MatrixStack ms, Chantier c, int px, int py) {
		for (int i = 0; i < c.bat.niveaux() && c.bat.niveaux() > 1; i++) {
			int col = i < c.niveauUtile() ? T.accent : i < niveau ? 0xFF4A5C88 : 0xFF27324E;
			LemopeUI.rect(ms, px + i * 7 + 1, py, 3, 5, col);
			LemopeUI.rect(ms, px + i * 7, py + 1, 5, 3, col);
		}
	}

	/** Les filtres en haut d'une liste. */
	private void filtres(MatrixStack ms, String[] mots, int choisi, int px, int py, int w, java.util.function.IntConsumer f) {
		int total = 0;
		for (String m : mots)
			total += font.getStringWidth(m) + 8;
		int fx = px, libre = Math.max(0, w - (mots.length - 1) * 2);
		for (int i = 0; i < mots.length; i++) {
			int n = i, l = i == mots.length - 1 && total > libre ? px + w - fx : Math.min(font.getStringWidth(mots[i]) + 8, (font.getStringWidth(mots[i]) + 8) * libre / total);
			bouton(ms, fx, py, l, 14, mots[i], null, i == choisi ? Genre.OR : Genre.SOMBRE, true, "", () -> {
				f.accept(n);
				defile = 0;
			});
			fx += l + 2;
		}
	}

	/** Regle le defilement d'une liste et dessine son curseur ; rend la premiere ligne. */
	private int defiler(MatrixStack ms, int total, int visibles, int px, int py, int h) {
		max = Math.max(0, total - visibles);
		defile = Math.max(0, Math.min(max, defile));
		if (max > 0) {
			int c = Math.max(10, h * visibles / total);
			LemopeUI.rect(ms, px, py, 2, h, 0xFF1B2846);
			LemopeUI.rect(ms, px, py + (h - c) * defile / max, 2, c, T.accent);
		}
		return defile;
	}

	private void vide(MatrixStack ms, String s, int px, int py, int w) {
		lignes(ms, s, px + 8, py + 8, w - 16, 4, T.muted);
	}

	// ---------------------------------------------------------------- apercu

	private void apercu(MatrixStack ms) {
		int gx = cx(), gy = cy(), gw = (cw() - 16) / 5, gh = ch() > 230 ? 66 : 56;
		CompoundNBT raids = d.getCompound("raids");
		int bonheur = d.getCompound("eco").getInt("bonheur"), dehors = Math.max(0, gens.size() - lits), vides = postes - pris;
		double jours = civils == 0 ? 0 : repas / (double) civils;
		int besoin = Math.max(1, (raids.getInt("force") + 3) / 4), def = raids.getInt("defenseurs");
		cadran(ms, gx, gy, gw, gh, BESOINS[0], gens.size() + " / " + lits, gens.isEmpty() ? 1 : lits / (double) gens.size(), "Lits", dehors > 0 ? "Il en manque " + dehors : lits - gens.size() > 0 ? lits - gens.size() + (lits - gens.size() > 1 ? " libres" : " libre") : "Tous pris", dehors > 0 ? ORANGE : VERT, "Habitants, et lits pour dormir. Un lit libre attire quelqu'un.", () -> aller(Page.HABITANTS));
		cadran(ms, gx + gw + 4, gy, gw, gh, new ItemStack(Items.IRON_AXE), pris + " / " + postes, postes == 0 ? 0 : pris / (double) postes, "Métiers", postes == 0 ? "Aucun poste" : vides > 0 ? vides + (vides > 1 ? " postes vides" : " poste vide") : "Tous pris", vides > 0 || postes == 0 ? ORANGE : VERT, "Postes de travail occupés, sur tous ceux de la cité.", () -> voirBat(vuBat, vides > 0 ? 2 : 0));
		cadran(ms, gx + 2 * (gw + 4), gy, gw, gh, BESOINS[1], civils == 0 ? "" + repas : jours >= 10 ? "10+ jours" : (int) jours + (jours >= 2 ? " jours" : " jour"), jours / 10, "Nourriture", civils == 0 ? "Personne" : jours < 1 ? "Presque rien" : jours < 4 ? "Un peu juste" : "Ça va", civils == 0 || jours >= 4 ? VERT : jours < 1 ? ROUGE : ORANGE, repas + " repas dans les réserves.", () -> {
			filtreObjets = 1;
			aller(Page.RESERVES);
		});
		cadran(ms, gx + 3 * (gw + 4), gy, gw, gh, new ItemStack(Items.POPPY), bonheur + " %", bonheur / 100.0, "Bonheur", gens.isEmpty() ? "Personne" : bonheur >= 60 ? "Bon" : bonheur >= 35 ? "Moyen" : "Triste", gens.isEmpty() ? T.muted : humeur(bonheur / 100.0), "La moyenne du moral de tous.", () -> {
			filtreGens = 3;
			aller(Page.HABITANTS);
		});
		cadran(ms, gx + 4 * (gw + 4), gy, cw() - 4 * (gw + 4), gh, new ItemStack(Items.IRON_SWORD), def + " / " + besoin, def / (double) besoin, "Défense", raids.getBoolean("alerte") ? "Alerte !" : def >= besoin ? "Solide" : "Trop faible", raids.getBoolean("alerte") || def * 2 < besoin ? ROUGE : def < besoin ? ORANGE : VERT, "Défenseurs, et combien il en faudrait contre la prochaine bande.", () -> aller(Page.DEFENSE));
		int by = gy + gh + 5, bh = cy() + ch() - by, dw = Math.max(112, cw() * 3 / 10), lw = cw() - dw - 5;
		// a faire
		panneau(ms, gx, by, lw, bh, T.slotEdge);
		font.drawStringWithShadow(ms, "À faire maintenant", gx + 7, by + 5, Theme.OR_CLAIR);
		if (taches.size() > 3)
			bouton(ms, gx + lw - 62, by + 3, 57, 12, "Tout voir (" + taches.size() + ")", null, Genre.SOMBRE, true, "", () -> aller(Page.CARNET));
		int conseil = 24, n = Math.max(1, Math.min(4, (bh - 19 - conseil) / 29));
		for (int i = 0; i < n && i < taches.size(); i++)
			tache(ms, taches.get(i), gx + 5, by + 17 + i * 29, lw - 10);
		if (taches.isEmpty())
			vide(ms, "Rien ne presse : tout va bien dans la cité.", gx, by + 14, lw);
		int ky = by + bh - conseil;
		LemopeUI.rect(ms, gx + 6, ky - 1, lw - 12, 1, T.slotEdge);
		CompoundNBT bras = null;
		for (CompoundNBT g : gens)
			if (g.getString("nom").equals(d.getString("brasDroit")))
				bras = g;
		if (bras != null)
			portrait(ms, bras, gx + 6, ky + 2, 19, T.frame);
		String c = d.getString("conseil");
		lignes(ms, (bras == null ? "Conseil : " : bras.getString("nom") + ", ton bras droit : ") + c, gx + (bras == null ? 7 : 29), ky + 4, lw - 36, 2, T.text);
		touche(gx, ky, lw, conseil, "conseil", c, null);
		// ce matin
		int px = gx + lw + 5;
		panneau(ms, px, by, dw, bh, T.slotEdge);
		font.drawStringWithShadow(ms, LemopeUI.couper(font, "Fait aujourd'hui", dw - 12), px + 6, by + 5, Theme.OR_CLAIR);
		boolean age = niveau < Territoires.AGES.length;
		int bas = by + bh - (age ? 50 : 18), ly = by + 17;
		List<Map.Entry<String, Integer>> l = production(d.getCompound("jour"));
		for (int i = 0; i < l.size() && ly + 14 <= bas - 14; i++, ly += 14) {
			ItemStack s = objet(l.get(i).getKey());
			objet(s, px + 5, ly, 12);
			petit(ms, s.getDisplayName().getString(), px + 20, ly + 3, dw - 50, T.text);
			LemopeUI.textRight(ms, font, "+" + l.get(i).getValue(), px + dw - 6, ly + 2, VERT);
		}
		if (l.isEmpty())
			lignes(ms, "Rien pour l'instant.", px + 6, ly + 2, dw - 12, 2, T.muted);
		petit(ms, "Trésor", px + 6, bas - 9, 40, T.muted);
		String or = Territoires.montant(d.getCompound("eco").getInt("tresor"));
		LemopeUI.small(ms, font, LemopeUI.couper(font, or, (dw - 42) * 4 / 3), px + dw - 6 - Math.min((dw - 42), font.getStringWidth(or) * 3 / 4), bas - 9, Theme.OR_CLAIR);
		if (age) {
			int cout = Territoires.COUTS[niveau], bourse = d.getInt("bourse");
			LemopeUI.rect(ms, px + 6, bas, dw - 12, 1, T.slotEdge);
			petit(ms, "Prochain âge : " + Territoires.AGES[niveau], px + 6, bas + 5, dw - 12, T.text);
			barre(ms, px + 6, bas + 14, dw - 12, 7, bourse / (double) cout, T.accent);
			petit(ms, Territoires.montant(bourse) + " sur " + Territoires.montant(cout), px + 6, bas + 24, dw - 12, T.muted);
			bouton(ms, px + 6, bas + 33, dw - 12, 13, "Passer à cet âge", Icone.ETOILE, Genre.OR, bourse >= cout, "Territoire de " + (2 * Territoires.RAYONS[niveau] + 1) + " blocs de côté, et de nouveaux bâtiments et niveaux. Se paie avec les pièces de ton sac.", () -> demande("agrandir", 0, 0));
		} else
			petit(ms, "Dernier âge atteint", px + 6, bas + 5, dw - 12, Theme.OR_CLAIR);
	}

	private void cadran(MatrixStack ms, int px, int py, int w, int h, ItemStack icone, String valeur, double part, String nom, String dit, int couleur, String aide, Runnable action) {
		boolean vu = sous(px, py, w, h);
		panneau(ms, px, py, w, h, vu ? couleur : LemopeUI.mix(couleur, FOND, 0.45F));
		int bh = h - 26, r = (int) Math.round((bh - 2) * Math.max(0, Math.min(1, part)));
		LemopeUI.rect(ms, px + 5, py + 5, 8, bh, 0xFF2C3A5C);
		LemopeUI.rect(ms, px + 6, py + 6, 6, bh - 2, 0xFF070B14);
		LemopeUI.rect(ms, px + 6, py + 5 + bh - 1 - r, 6, r, couleur);
		int mi = px + 13 + (w - 15) / 2;
		objet(icone, mi - 8, py + 3, 16);
		float e = Math.min(1, (w - 18) / (float) Math.max(1, font.getStringWidth(valeur)));
		ms.push();
		ms.translate(mi, py + bh - 4, 0);
		ms.scale(e, e, 1);
		font.drawStringWithShadow(ms, valeur, -font.getStringWidth(valeur) / 2F, 0, 0xFFFFFFFF);
		ms.pop();
		LemopeUI.smallCentered(ms, font, nom, px + w / 2, py + h - 18, T.text);
		LemopeUI.smallCentered(ms, font, LemopeUI.couper(font, dit, (w - 4) * 4 / 3), px + w / 2, py + h - 9, couleur);
		touche(px, py, w, h, nom, aide, action);
	}

	private void tache(MatrixStack ms, Tache t, int px, int py, int w) {
		int bw = t.bouton.isEmpty() ? 0 : Math.max(44, font.getStringWidth(t.bouton) + 10);
		LemopeUI.rect(ms, px, py, w, 27, LIGNE);
		LemopeUI.rect(ms, px, py, 2, 27, t.couleur);
		if (t.gens != null)
			portrait(ms, t.gens, px + 5, py + 3, 21, T.frame);
		else
			objet(t.objet, px + 7, py + 5, 16);
		int tw = w - 36 - bw;
		if (font.getStringWidth(t.titre) > tw)
			petit(ms, t.titre, px + 30, py + 3, tw, 0xFFFFFFFF);
		else
			font.drawString(ms, t.titre, px + 30, py + 2, 0xFFFFFFFF);
		lignes(ms, t.detail, px + 30, py + 11, tw, 2, T.muted);
		touche(px, py, w, 27, "tache", t.detail, null);
		if (bw > 0)
			bouton(ms, px + w - bw - 4, py + 6, bw, 15, t.bouton, null, t.couleur == BLEU ? Genre.BLEU : Genre.OR, true, t.detail, t.action);
	}

	private static List<Map.Entry<String, Integer>> production(CompoundNBT t) {
		Map<String, Integer> m = new HashMap<>();
		for (String k : t.keySet())
			m.put(k, t.getInt(k));
		List<Map.Entry<String, Integer>> l = new ArrayList<>(m.entrySet());
		l.sort((a, b) -> b.getValue() - a.getValue());
		return l;
	}

	// ---------------------------------------------------------------- habitants

	private void habitants(MatrixStack ms) {
		List<Predicate<CompoundNBT>> f = new ArrayList<>();
		f.add(g -> true);
		f.add(RoyaumeScreen::libre);
		f.add(g -> !g.getBoolean("lit") && !g.getBoolean("aventure"));
		f.add(g -> g.getByte("moral") < 50);
		String[] mots = {"Tous", "Sans métier", "Sans lit", "Mécontents"};
		for (int i = 0; i < mots.length; i++)
			mots[i] += " " + gens.stream().filter(f.get(i)).count();
		int gx = cx(), gy = cy(), lw = gauche();
		filtres(ms, mots, filtreGens, gx, gy, lw, n -> filtreGens = n);
		List<CompoundNBT> l = new ArrayList<>();
		for (CompoundNBT g : gens)
			if (f.get(filtreGens).test(g))
				l.add(g);
		int col = Math.max(1, (lw - 4) / 98), w = (lw - 4) / col, h = 31, hy = gy + 18, rangs = (cy() + ch() - hy) / h;
		int debut = defiler(ms, (l.size() + col - 1) / col, rangs, gx + lw - 2, hy, rangs * h - 2) * col;
		for (int i = debut; i < l.size() && i < debut + rangs * col; i++) {
			CompoundNBT g = l.get(i);
			int px = gx + (i - debut) % col * w, py = hy + (i - debut) / col * h, id = g.getInt("id");
			boolean vu = id == vuGens;
			LemopeUI.rect(ms, px, py, w - 3, h - 3, vu ? LIGNE_VUE : sous(px, py, w - 3, h - 3) ? 0xFF1F2D50 : LIGNE);
			LemopeUI.outline(ms, px, py, w - 3, h - 3, vu ? T.accent : T.slotEdge);
			portrait(ms, g, px + 2, py + 2, h - 7, T.frame);
			petit(ms, g.getString("nom"), px + h - 1, py + 3, w - h - 4, 0xFFFFFFFF);
			petit(ms, metier(g), px + h - 1, py + 11, w - h - 4, libre(g) ? ORANGE : T.muted);
			barre(ms, px + h - 1, py + 20, w - h - 6, 5, g.getByte("moral") / 100.0, humeur(g.getByte("moral") / 100.0));
			touche(px, py, w - 3, h - 3, g.getString("nom"), "", () -> vuGens = id);
		}
		if (l.isEmpty())
			vide(ms, gens.isEmpty() ? "Personne ne vit encore ici. Il faut un hôtel de ville et un lit libre." : "Personne : tant mieux !", gx, hy, lw);
		// la fiche
		int px = gx + lw + 5, pw = fiche(), ph = ch();
		panneau(ms, px, gy, pw, ph, T.slotEdge);
		CompoundNBT g = gens(vuGens);
		if (g == null) {
			vide(ms, "Clique sur quelqu'un pour voir sa fiche, le retrouver ou changer son métier.", px, gy, pw);
			return;
		}
		int id = g.getInt("id");
		portrait(ms, g, px + 6, gy + 6, 40, T.frame);
		font.drawStringWithShadow(ms, LemopeUI.couper(font, g.getString("nom"), pw - 58), px + 51, gy + 7, 0xFFFFFFFF);
		petit(ms, metier(g), px + 51, gy + 18, pw - 56, libre(g) ? ORANGE : BLEU);
		petit(ms, Economie.Rang.de(g.getByte("rang")).titre, px + 51, gy + 27, pw - 56, T.muted);
		petit(ms, faire(g), px + 51, gy + 36, pw - 56, T.text);
		int fy = gy + 51;
		String[] noms = {"Ventre", "Moral"};
		for (int i = 0; i < 2; i++) {
			double v = g.getByte(i == 0 ? "faim" : "moral") / 100.0;
			petit(ms, noms[i], px + 7, fy + 1 + i * 9, 32, T.muted);
			barre(ms, px + 40, fy + i * 9, pw - 48, 7, v, humeur(v));
		}
		petit(ms, Habitant.Caractere.values()[Math.floorMod(g.getByte("car"), Habitant.Caractere.values().length)].titre, px + 7, fy + 20, pw - 14, T.text);
		fy += 32;
		font.drawStringWithShadow(ms, "Ce qu'il lui faut", px + 7, fy, Theme.OR_CLAIR);
		Economie.Besoin[] b = Economie.Rang.de(g.getByte("rang")).besoins;
		StringBuilder manque = new StringBuilder();
		for (int i = 0; i < b.length; i++) {
			boolean non = (g.getInt("manques") >> b[i].ordinal() & 1) != 0;
			int bx = px + 7 + i * 17;
			LemopeUI.rect(ms, bx, fy + 11, 16, 16, non ? ROUGE : LemopeUI.mix(VERT, FOND, 0.35F));
			LemopeUI.rect(ms, bx + 1, fy + 12, 14, 14, FOND);
			objet(BESOINS[b[i].ordinal()], bx + 2, fy + 13, 12);
			touche(bx, fy + 11, 16, 16, "besoin", (non ? "Il lui manque " : "Il a ") + b[i].titre + (non ? " : " + b[i].conseil : "."), null);
			if (non)
				manque.append(manque.length() == 0 ? "Il lui manque " : ", ").append(b[i].titre);
		}
		lignes(ms, manque.length() == 0 ? "Il ne manque de rien." : manque + ".", px + 7, fy + 30, pw - 14, 2, manque.length() == 0 ? VERT : ORANGE);
		int by = gy + ph - 20;
		boolean aventure = g.getBoolean("aventure");
		bouton(ms, px + 6, by, pw - 12, 15, aventure ? "Équipes et missions" : libre(g) ? "Lui donner un métier" : "Changer de métier", Icone.HACHE, Genre.OR, true, "", () -> {
			if (aventure)
				fenetre(Batiment.GUILDE);
			else
				choisirMetier(g);
		});
		boolean garde = garde(g);
		if (garde)
			bouton(ms, px + 6, by - 36, pw - 12, 15, "Équiper", Icone.BOUCLIER, Genre.OR, true, "Son niveau, son arme et son armure.", () -> equiper(id));
		int m = (pw - 14) / 2;
		bouton(ms, px + 6, by - 18, m, 15, "Montrer", Icone.BOUSSOLE, Genre.BLEU, true, "Il brille à travers les murs pendant 20 secondes.", () -> {
			VillageReseau.royaume("montrer", id, 0);
			closeScreen();
		});
		if (!aventure && !libre(g))
			bouton(ms, px + 8 + m, by - 18, m, 15, "Libérer", Icone.CROIX, Genre.SOMBRE, true, "Il quitte son poste et reste libre.", () -> demande("embaucher", id, -1));
		else
			bouton(ms, px + 8 + m, by - 18, m, 15, "D'en haut", Icone.OEIL, Genre.SOMBRE, true, "", () -> VueScreen.ouvrirPuis(hotel, BlockPos.fromLong(g.getLong("pos")), null));
	}

	// ---------------------------------------------------------------- batiments

	private void batiments(MatrixStack ms) {
		List<Predicate<Chantier>> f = new ArrayList<>();
		f.add(c -> true);
		f.add(this::peutGrandir);
		f.add(c -> vides(c) > 0);
		f.add(c -> !c.fini);
		String[] mots = {"Tous", "À améliorer", "Places vides", "Travaux"};
		for (int i = 0; i < mots.length; i++)
			mots[i] += " " + chantiers.stream().filter(f.get(i)).count();
		int gx = cx(), gy = cy(), lw = gauche();
		filtres(ms, mots, filtreBat, gx, gy, lw, n -> filtreBat = n);
		List<Chantier> l = new ArrayList<>();
		for (Chantier c : chantiers)
			if (f.get(filtreBat).test(c))
				l.add(c);
		int h = 29, hy = gy + 18, n = (cy() + ch() - hy) / h;
		int debut = defiler(ms, l.size(), n, gx + lw - 2, hy, n * h - 2);
		for (int i = debut; i < l.size() && i < debut + n; i++)
			ligneBatiment(ms, l.get(i), gx, hy + (i - debut) * h, lw - 4, h - 2);
		if (l.isEmpty())
			vide(ms, chantiers.isEmpty() ? "Aucun bâtiment : « Bâtir » ouvre la vue du dessus." : filtreBat == 1 ? "Rien à améliorer à cet âge. Le prochain âge débloque le niveau suivant." : "Aucun.", gx, hy, lw);
		int px = gx + lw + 5, pw = fiche();
		panneau(ms, px, gy, pw, ch(), T.slotEdge);
		Chantier c = bat(vuBat);
		if (c == null)
			vide(ms, "Clique sur un bâtiment pour voir sa fiche, y embaucher ou l'améliorer.", px, gy, pw);
		else
			ficheBatiment(ms, c, px, gy, pw, ch());
	}

	private void ligneBatiment(MatrixStack ms, Chantier c, int px, int py, int w, int h) {
		boolean vu = c.id == vuBat;
		LemopeUI.rect(ms, px, py, w, h, vu ? LIGNE_VUE : sous(px, py, w, h) ? 0xFF1F2D50 : LIGNE);
		LemopeUI.outline(ms, px, py, w, h, vu ? T.accent : T.slotEdge);
		touche(px, py, w, h, c.titre(), "", () -> vuBat = c.id);
		vignette(ms, c.bat, px + 2, py + 1, h - 2);
		int bw = 52, tx = px + h + 2;
		petit(ms, c.titre(), tx, py + 4, w - h - bw - 8, 0xFFFFFFFF);
		niveaux(ms, c, tx, py + 15);
		// qui y est, et les places vides
		List<CompoundNBT> e = equipe(c);
		int fx = tx + (c.bat.niveaux() > 1 ? c.bat.niveaux() * 7 + 4 : 0), fin = px + w - bw - 6, pl = embauche(c) ? places(c) : e.size();
		for (int i = 0; i < Math.max(pl, e.size()) && fx + 12 <= fin; i++, fx += 13) {
			if (i < e.size()) {
				portrait(ms, e.get(i), fx, py + 12, 12, T.frame);
				continue;
			}
			LemopeUI.outline(ms, fx, py + 12, 12, 12, ORANGE);
			font.drawString(ms, "+", fx + 4, py + 14, ORANGE);
			touche(fx, py + 12, 12, 12, "+", "Embaucher quelqu'un", () -> {
				vuBat = c.id;
				choisirQuelquun(c);
			});
		}
		int bx = px + w - bw - 3;
		if (!c.fini) {
			double part = c.etape / (double) Math.max(1, c.total());
			LemopeUI.smallCentered(ms, font, (int) (100 * Math.min(1, part)) + " %", bx + bw / 2, py + 5, ORANGE);
			barre(ms, bx, py + 14, bw, 6, part, T.accent);
		} else if (peutGrandir(c))
			bouton(ms, bx, py + 6, bw, 15, "Améliorer", null, Genre.OR, true, "Niveau " + (c.niveau + 1) + " : " + c.bat.apport(c.niveau + 1) + "\n" + prix(c), () -> {
				vuBat = c.id;
				agir(VillageReseau.AMELIORER, "id", c.id);
			});
		else
			LemopeUI.smallCentered(ms, font, LemopeUI.couper(font, c.niveau >= c.bat.niveaux() ? c.bat == Batiment.PERSO ? "" : "Au maximum" : "Âge " + Territoires.AGES[Math.min(c.niveau, Territoires.AGES.length - 1)], bw * 4 / 3), bx + bw / 2, py + 10, T.muted);
	}

	private static int compte(int famille, int demi) {
		return (demi + (famille == Modele.BOIS ? 7 : 1)) / (famille == Modele.BOIS ? 8 : 2);
	}

	private static String prix(Chantier c) {
		Modele m = Modele.agrandir(c.bat, c.niveau + 1);
		return m == null ? "" : VueScreen.liste(m.restes[0], 0) + "   " + VueScreen.liste(m.restes[0], 2);
	}

	private void ficheBatiment(MatrixStack ms, Chantier c, int px, int py, int w, int h) {
		vignette(ms, c.bat, px + 4, py + 3, 40);
		font.drawStringWithShadow(ms, LemopeUI.couper(font, c.titre(), w - 52), px + 47, py + 7, Theme.OR_CLAIR);
		int total = Math.max(1, c.total());
		petit(ms, c.fini ? "Niveau " + c.niveau : (c.agrandit ? "Niveau " + c.niveau : c.etape == 0 ? "En attente" : "En construction") + " : " + Math.min(100, 100 * c.etape / total) + " %", px + 47, py + 18, w - 52, c.fini ? VERT : ORANGE);
		niveaux(ms, c, px + 47, py + 28);
		int fy = py + 45 + lignes(ms, c.bat.apport(c.niveauUtile()), px + 7, py + 45, w - 14, 3, T.muted) + 3;
		// les gens
		List<CompoundNBT> e = equipe(c);
		int pl = places(c);
		if (c.sert() && (pl > 0 || !e.isEmpty())) {
			petit(ms, (Metier.de(c.bat) == null ? "Y habitent : " : "Y travaillent : ") + e.size() + " / " + pl, px + 7, fy, w - 14, T.text);
			int t = 20, fx = px + 7;
			for (int i = 0; i < Math.max(pl, e.size()) && fx + t <= px + w - 4; i++, fx += t + 2) {
				if (i < e.size()) {
					CompoundNBT g = e.get(i);
					portrait(ms, g, fx, fy + 9, t, T.frame);
					touche(fx, fy + 9, t, t, g.getString("nom"), g.getString("nom") + " : " + faire(g) + "\nClic : sa fiche", () -> {
						vuGens = g.getInt("id");
						filtreGens = 0;
						aller(Page.HABITANTS);
					});
					if (embauche(c)) {
						LemopeUI.rect(ms, fx + t - 7, fy + 9, 7, 7, 0xFF8A2434);
						LemopeUI.small(ms, font, "x", fx + t - 5, fy + 9, 0xFFFFFFFF);
						touche(fx + t - 7, fy + 9, 7, 7, "x", "Libérer " + g.getString("nom"), () -> demande("embaucher", g.getInt("id"), -1));
					}
				} else if (embauche(c)) {
					LemopeUI.rect(ms, fx, fy + 9, t, t, sous(fx, fy + 9, t, t) ? 0xFF3A3020 : FOND);
					LemopeUI.outline(ms, fx, fy + 9, t, t, ORANGE);
					font.drawString(ms, "+", fx + 8, fy + 15, ORANGE);
					touche(fx, fy + 9, t, t, "+", "Embaucher quelqu'un", () -> choisirQuelquun(c));
				}
			}
			fy += 33;
		}
		// en bas, de bas en haut : les boutons, puis le prix
		int by = py + h - 17, m = (w - 14) / 2;
		bouton(ms, px + 6, by, m, 13, "D'en haut", Icone.OEIL, Genre.SOMBRE, true, "Le montrer dans la vue du dessus.", () -> VueScreen.ouvrirSur(hotel, c));
		bouton(ms, px + 8 + m, by, m, 13, "Réparer", Icone.ROUAGE, Genre.SOMBRE, c.fini, "Remet les blocs du plan, et sa pancarte.", () -> agir(VillageReseau.REPARER, "id", c.id));
		Zone.Sorte zone = c.bat == Batiment.FERMIER ? Zone.Sorte.CHAMP : c.bat == Batiment.ELEVEUR ? Zone.Sorte.ENCLOS : null;
		String propre = zone != null ? zone == Zone.Sorte.CHAMP ? "Tracer un champ" : "Tracer un enclos" : VueScreen.bouton(c.bat);
		if (propre != null && c.sert()) {
			by -= 16;
			bouton(ms, px + 6, by, w - 12, 13, propre, null, Genre.BLEU, true, "", () -> {
				if (zone != null)
					VueScreen.ouvrirPuis(hotel, c.coin, v -> v.tracer(zone));
				else
					fenetre(c.bat);
			});
		}
		if (c.fini && c.niveau >= c.bat.niveaux())
			return;
		boolean peut = c.fini && peutGrandir(c);
		by -= 18;
		if (!c.fini)
			bouton(ms, px + 6, by, w - 12, 15, "Déposer les matériaux", Icone.SAC, Genre.OR, true, "Prend dans ton sac ce que les chantiers attendent.", () -> agir(VillageReseau.DEPOSER, new CompoundNBT()));
		else
			bouton(ms, px + 6, by, w - 12, 15, peut ? "Améliorer" : "À l'âge « " + Territoires.AGES[Math.min(c.niveau, Territoires.AGES.length - 1)] + " »", peut ? Icone.ETOILE : Icone.CADENAS, Genre.OR, peut, c.bat.apport(c.niveau + 1), () -> agir(VillageReseau.AMELIORER, "id", c.id));
		Modele g = c.fini ? Modele.agrandir(c.bat, c.niveau + 1) : null;
		int[] prix = c.fini ? g == null ? new int[0] : g.restes[0] : c.reste(), dispo = d.getIntArray("dispo");
		if (prix.length == 0 || by - 22 < fy)
			return;
		by -= 20;
		int k = 0, pas = (w - 12) / 4;
		for (int i = 0; i < prix.length && i < FAMILLES.length; i++) {
			if (prix[i] <= 0)
				continue;
			int a = i < dispo.length ? dispo[i] : 0;
			objet(FAMILLES[i], px + 6 + k * pas, by, 12);
			LemopeUI.small(ms, font, nombre(compte(i, a)), px + 19 + k * pas, by, a >= prix[i] ? VERT : ORANGE);
			LemopeUI.small(ms, font, "/" + compte(i, prix[i]), px + 19 + k * pas, by + 8, T.text);
			touche(px + 6 + k * pas, by, pas, 16, "prix", "Il en faut " + compte(i, prix[i]) + ", la cité en a " + compte(i, a) + ".", null);
			k++;
		}
		if (c.fini && by - 9 - fy >= 16) {
			petit(ms, "Niveau " + (c.niveau + 1), px + 7, fy + 2, w - 14, Theme.OR_CLAIR);
			lignes(ms, c.bat.apport(c.niveau + 1), px + 7, fy + 11, w - 14, (by - fy - 12) / 8, T.text);
		}
	}

	// ---------------------------------------------------------------- reserves

	private static boolean genre(Objet o, int filtre) {
		Item i = o.s.getItem();
		boolean outil = i.isDamageable();
		return filtre == 0 || (filtre == 1 ? i.isFood() : filtre == 2 ? i instanceof BlockItem && !i.isFood() : filtre == 3 ? outil : !i.isFood() && !(i instanceof BlockItem) && !outil);
	}

	private void reserves(MatrixStack ms, int sx, int sy, float pt) {
		int gx = cx(), gy = cy(), lw = gauche();
		panneau(ms, gx, gy, lw, 15, champ != null && champ.isFocused() ? T.accent : T.slotEdge);
		Decor.icone(ms, Icone.OEIL, gx + 4, gy + 3, 10, T.muted);
		if (champ != null) {
			champ.render(ms, sx, sy, pt);
			if (cherche.isEmpty() && !champ.isFocused())
				font.drawString(ms, "Chercher un objet...", gx + 18, gy + 4, T.muted);
		}
		filtres(ms, new String[]{"Tout", "À manger", "Blocs", "Outils", "Reste"}, filtreObjets, gx, gy + 18, lw, n -> filtreObjets = n);
		String q = simple(cherche.trim());
		List<Objet> l = new ArrayList<>();
		int somme = 0;
		for (Objet o : objets)
			if (genre(o, filtreObjets) && (q.isEmpty() || o.cle.contains(q))) {
				l.add(o);
				somme += o.n;
			}
		int hy = gy + 36, h = 19, col = lw >= 270 ? 2 : 1, w = (lw - 4) / col, n = (cy() + ch() - hy - 10) / h;
		int debut = defiler(ms, (l.size() + col - 1) / col, n, gx + lw - 2, hy, n * h - 2) * col;
		for (int i = debut; i < l.size() && i < debut + n * col; i++) {
			Objet o = l.get(i);
			String cle = String.valueOf(o.s.write(new CompoundNBT()));
			int px = gx + (i - debut) % col * w, py = hy + (i - debut) / col * h;
			boolean vu = cle.equals(vuObjet);
			LemopeUI.rect(ms, px, py, w - 2, h - 2, vu ? LIGNE_VUE : sous(px, py, w - 2, h - 2) ? 0xFF1F2D50 : LIGNE);
			if (vu)
				LemopeUI.outline(ms, px, py, w - 2, h - 2, T.accent);
			objet(o.s, px + 2, py + 1, 15);
			String nb = nombre(o.n);
			petit(ms, o.nom, px + 20, py + (o.suivi && o.depuis != 0 ? 2 : 5), w - 28 - font.getStringWidth(nb), T.text);
			if (o.suivi && o.depuis != 0)
				petit(ms, (o.depuis > 0 ? "+" : "") + o.depuis + " depuis ce matin", px + 20, py + 9, w - 28 - font.getStringWidth(nb), o.depuis > 0 ? VERT : ORANGE);
			LemopeUI.textRight(ms, font, nb, px + w - 6, py + 5, 0xFFFFFFFF);
			touche(px, py, w - 2, h - 2, o.nom, "", () -> vuObjet = cle);
		}
		if (l.isEmpty())
			vide(ms, d.getBoolean("loin") ? "L'entrepôt est trop loin pour lire ses coffres : approche-toi." : objets.isEmpty() ? "Les coffres de la cité sont vides." : "Rien de ce nom dans la cité.", gx, hy, lw);
		petit(ms, l.size() + (l.size() > 1 ? " sortes, " : " sorte, ") + nombre(somme) + (somme > 1 ? " objets" : " objet"), gx + 2, cy() + ch() - 8, lw - 4, T.muted);
		// la fiche
		int px = gx + lw + 5, pw = fiche();
		panneau(ms, px, gy, pw, ch(), T.slotEdge);
		Objet o = null;
		for (Objet z : objets)
			if (String.valueOf(z.s.write(new CompoundNBT())).equals(vuObjet))
				o = z;
		if (o == null) {
			vide(ms, "Tous les coffres de la cité, réunis. Clique sur un objet pour savoir où il est rangé et combien la cité en fabrique.", px, gy, pw);
			return;
		}
		objet(o.s, px + 6, gy + 6, 24);
		lignes(ms, o.nom, px + 34, gy + 6, pw - 40, 2, 0xFFFFFFFF);
		font.drawStringWithShadow(ms, nombre(o.n), px + 34, gy + 23, Theme.OR_CLAIR);
		int fy = gy + 37;
		font.drawStringWithShadow(ms, "Où c'est rangé", px + 7, fy, Theme.OR_CLAIR);
		fy += 11;
		for (int i = 0; i + 1 < o.ou.length && i < 8; i += 2) {
			Chantier c = bat(o.ou[i]);
			if (c == null)
				continue;
			vignette(ms, c.bat, px + 6, fy, 12);
			petit(ms, c.titre(), px + 21, fy + 3, pw - 54, T.text);
			LemopeUI.small(ms, font, nombre(o.ou[i + 1]), px + pw - 7 - font.getStringWidth(nombre(o.ou[i + 1])) * 3 / 4, fy + 3, T.muted);
			touche(px + 6, fy, pw - 12, 12, c.titre(), "Voir ce bâtiment", () -> voirBat(c.id, 0));
			fy += 13;
		}
		// la production : hier a droite de la semaine, aujourd'hui tout au bout
		String id = String.valueOf(o.s.getItem().getRegistryName());
		ListNBT s = d.getList("semaine", 10);
		int[] v = new int[8];
		v[7] = d.getCompound("jour").getInt(id);
		int haut = Math.max(1, v[7]), tout = v[7];
		for (int i = 0; i < 7 && i < s.size(); i++) {
			v[6 - i] = s.getCompound(i).getInt(id);
			haut = Math.max(haut, v[6 - i]);
			tout += v[6 - i];
		}
		int bas = gy + ch() - 16, place = Math.min(60, bas - fy - 16);
		if (place < 14)
			return;
		int ty = bas - place - 13;
		font.drawStringWithShadow(ms, LemopeUI.couper(font, "Fabriqué par jour", pw - 12), px + 7, ty, Theme.OR_CLAIR);
		if (tout == 0) {
			lignes(ms, "La cité n'en fabrique pas en ce moment.", px + 7, ty + 13, pw - 14, 2, T.muted);
			return;
		}
		int bw = (pw - 14) / 8;
		for (int i = 0; i < 8; i++) {
			int b = v[i] == 0 ? 1 : Math.max(2, v[i] * place / haut);
			LemopeUI.rect(ms, px + 7 + i * bw, bas - b, bw - 2, b, i == 7 ? VERT : 0xFF6F8FD8);
			touche(px + 7 + i * bw, bas - place, bw - 2, place, "jour", (i == 7 ? "Aujourd'hui : " : i == 6 ? "Hier : " : "Il y a " + (7 - i) + " jours : ") + v[i], null);
		}
		petit(ms, "7 jours, et aujourd'hui : " + v[7], px + 7, bas + 4, pw - 14, T.muted);
	}

	private static String nombre(int n) {
		return n < 10000 ? "" + n : n / 1000 + "k";
	}

	// ---------------------------------------------------------------- carnet

	private void carnet(MatrixStack ms) {
		int gx = cx(), gy = cy(), lw = Math.max(130, cw() * 9 / 20), rw = cw() - lw - 5;
		panneau(ms, gx, gy, lw, ch(), T.slotEdge);
		font.drawStringWithShadow(ms, LemopeUI.couper(font, "Ce que la cité attend", lw - 12), gx + 7, gy + 5, Theme.OR_CLAIR);
		ListNBT l = d.getList("carnet", 10);
		int h = 32, n = (ch() - 42) / h;
		for (int i = 0; i < l.size() && i < n; i++) {
			CompoundNBT t = l.getCompound(i);
			int py = gy + 18 + i * h, etat = t.getByte("etat");
			CompoundNBT g = gens(t.getInt("qui"));
			int c = etat == Carnet.Etat.JOUEUR.ordinal() ? ROUGE : etat == Carnet.Etat.METIER.ordinal() ? BLEU : VERT;
			LemopeUI.rect(ms, gx + 5, py, lw - 10, h - 2, LIGNE);
			LemopeUI.rect(ms, gx + 5, py, 2, h - 2, c);
			objet(objet(t.getString("objet")), gx + 10, py + 7, 16);
			petit(ms, nomDemande(t) + " : " + t.getInt("n"), gx + 30, py + 3, lw - 62, 0xFFFFFFFF);
			petit(ms, "Pour : " + t.getString("pour"), gx + 30, py + 11, lw - 62, T.muted);
			petit(ms, etat == Carnet.Etat.JOUEUR.ordinal() ? Batiment.de(t.getString("bat")) == null ? "À toi de l'apporter" : "Il manque : " + Batiment.de(t.getString("bat")).titre : g == null ? "" : g.getString("nom") + (etat == Carnet.Etat.METIER.ordinal() ? " s'en occupe" : " l'apporte"), gx + 30, py + 20, lw - 62, c);
			if (g != null)
				portrait(ms, g, gx + lw - 29, py + 4, 22, T.frame);
		}
		if (l.isEmpty())
			vide(ms, "Rien ne manque : les chantiers sont servis et les réserves suffisent.", gx, gy + 12, lw);
		lignes(ms, "Les métiers lisent ce carnet : celui qui sait faire travaille plus vite, et le magasinier passe chez lui en premier.", gx + 7, gy + ch() - 25, lw - 14, 3, T.muted);
		int px = gx + lw + 5;
		panneau(ms, px, gy, rw, ch(), T.slotEdge);
		font.drawStringWithShadow(ms, "À toi de jouer", px + 7, gy + 5, Theme.OR_CLAIR);
		int k = (ch() - 20) / 29, debut = defiler(ms, taches.size(), k, px + rw - 4, gy + 18, ch() - 22);
		for (int i = debut; i < taches.size() && i < debut + k; i++)
			tache(ms, taches.get(i), px + 5, gy + 18 + (i - debut) * 29, rw - 11);
		if (taches.isEmpty())
			vide(ms, "Rien ne presse.", px, gy + 12, rw);
	}

	// ---------------------------------------------------------------- defense

	private void defense(MatrixStack ms) {
		CompoundNBT r = d.getCompound("raids");
		int gx = cx(), gy = cy(), lw = cw() * 11 / 20, rw = cw() - lw - 5, force = r.getInt("force"), def = r.getInt("defenseurs"), besoin = Math.max(1, (force + 3) / 4), portes = r.getInt("portes");
		boolean alerte = r.getBoolean("alerte");
		panneau(ms, gx, gy, lw, ch(), alerte ? ROUGE : T.slotEdge);
		font.drawStringWithShadow(ms, "La menace", gx + 7, gy + 5, Theme.OR_CLAIR);
		lignes(ms, r.getString("etat"), gx + 7, gy + 17, lw - 14, 3, alerte ? ROUGE : VERT);
		int fy = gy + 44;
		String[] noms = {"Force de la bande", "Tes défenseurs"};
		int[] v = {force, def * 4}, c = {ROUGE, def >= besoin ? VERT : ORANGE};
		int haut = Math.max(1, Math.max(v[0], v[1]));
		for (int i = 0; i < 2; i++) {
			petit(ms, noms[i], gx + 7, fy + i * 20, lw - 40, T.text);
			LemopeUI.small(ms, font, "" + (i == 0 ? force : def), gx + lw - 22, fy + i * 20, c[i]);
			barre(ms, gx + 7, fy + 8 + i * 20, lw - 14, 8, v[i] / (double) haut, c[i]);
		}
		fy += 42;
		petit(ms, def >= besoin ? "De quoi tenir." : "Il en faudrait " + besoin + " : embauche ou équipe des gardes.", gx + 7, fy, lw - 14, def >= besoin ? VERT : ORANGE);
		petit(ms, portes == 0 ? "Pas de mur autour de la cité." : portes + (portes > 1 ? " portes se ferment" : " porte se ferme") + " pendant l'attaque.", gx + 7, fy + 10, lw - 14, portes == 0 ? ORANGE : VERT);
		petit(ms, "Repoussées : " + r.getInt("gagnes") + "   Subies : " + r.getInt("perdus"), gx + 7, fy + 20, lw - 14, T.muted);
		if (fy + 48 < gy + ch() - 20)
			lignes(ms, r.getString("dernier"), gx + 7, fy + 30, lw - 14, 2, T.muted);
		int m = (lw - 16) / 2, by = gy + ch() - 19;
		bouton(ms, gx + 6, by, m, 14, r.getBoolean("exercice") ? "Arrêter" : "Exercice", Icone.COR, Genre.BLEU, true, "Une fausse attaque, pour voir tes défenses à l'œuvre.", () -> bande(VillageReseau.RAID, "op", "exercice"));
		bouton(ms, gx + 10 + m, by, m, 14, "Tracer un mur", Icone.CUBE, Genre.OR, true, "", () -> VueScreen.ouvrirPuis(hotel, null, VueScreen::tracerMur));
		int px = gx + lw + 5;
		panneau(ms, px, gy, rw, ch(), T.slotEdge);
		font.drawStringWithShadow(ms, "Qui se bat", px + 7, gy + 5, Theme.OR_CLAIR);
		List<CompoundNBT> l = new ArrayList<>();
		for (CompoundNBT g : gens) {
			Chantier ch = bat(g.getInt("poste"));
			if (g.getBoolean("aventure") || ch != null && (ch.bat == Batiment.GARDE || ch.bat == Batiment.FUMOIR))
				l.add(g);
		}
		int k = (ch() - 56) / 23, debut = defiler(ms, l.size(), k, px + rw - 4, gy + 18, k * 23);
		for (int i = debut; i < l.size() && i < debut + k; i++) {
			CompoundNBT g = l.get(i);
			int py = gy + 18 + (i - debut) * 23;
			LemopeUI.rect(ms, px + 5, py, rw - 11, 21, sous(px + 5, py, rw - 11, 21) ? 0xFF1F2D50 : LIGNE);
			portrait(ms, g, px + 7, py + 1, 19, T.frame);
			int place = garde(g) ? rw - 92 : rw - 40;
			petit(ms, g.getString("nom"), px + 30, py + 3, place, 0xFFFFFFFF);
			petit(ms, metier(g) + ", " + faire(g).toLowerCase(Locale.ROOT), px + 30, py + 12, place, T.muted);
			touche(px + 5, py, rw - 11, 21, g.getString("nom"), "", () -> {
				vuGens = g.getInt("id");
				filtreGens = 0;
				aller(Page.HABITANTS);
			});
			if (garde(g))
				bouton(ms, px + rw - 58, py + 3, 50, 15, "Équiper", null, Genre.OR, true, "Son niveau, son arme et son armure.", () -> equiper(g.getInt("id")));
		}
		if (l.isEmpty())
			vide(ms, "Personne ! Il faut une tour de garde, ou des aventuriers à la guilde.", px, gy + 12, rw);
		Chantier garde = trouver(Batiment.GARDE);
		bouton(ms, px + 6, by - 17, rw - 12, 14, garde == null ? "Bâtir une tour de garde" : vides(garde) > 0 ? "Embaucher un garde" : "La tour de garde", Icone.BOUCLIER, Genre.OR, true, "", () -> {
			if (garde == null)
				poser(Batiment.GARDE);
			else if (vides(garde) > 0)
				choisirQuelquun(garde);
			else
				voirBat(garde.id, 0);
		});
		bouton(ms, px + 6, by, rw - 12, 14, r.getBoolean("actifs") ? "Attaques : oui" : "Attaques : non", null, Genre.SOMBRE, true, "Les gobelins viennent-ils piller la cité ?", () -> bande(VillageReseau.RAID, "op", "choix"));
	}

	// ---------------------------------------------------------------- lois

	private void lois(MatrixStack ms) {
		CompoundNBT eco = d.getCompound("eco");
		int gx = cx(), gy = cy(), lw = Math.max(124, cw() * 2 / 5), rw = cw() - lw - 5;
		panneau(ms, gx, gy, lw, ch(), T.slotEdge);
		font.drawStringWithShadow(ms, "Le trésor", gx + 7, gy + 5, Theme.OR_CLAIR);
		lignes(ms, Territoires.montant(eco.getInt("tresor")), gx + 7, gy + 17, lw - 14, 2, 0xFFFFFFFF);
		petit(ms, "Ce matin : +" + Territoires.montant(eco.getInt("recette")), gx + 7, gy + 34, lw - 14, VERT);
		bouton(ms, gx + 6, gy + 44, lw - 12, 15, "Prendre", Icone.SAC, Genre.OR, eco.getInt("tresor") > 0, "Les pièces vont dans ton sac.", () -> agir(VillageReseau.TRESOR, new CompoundNBT()));
		font.drawStringWithShadow(ms, "L'impôt", gx + 7, gy + 68, Theme.OR_CLAIR);
		String[] dit = {"Rien à payer : le moral monte.", "La moitié de l'impôt, sans râler.", "Le moral baisse un peu.", "Deux fois plus de pièces, mais ils sont en colère."};
		int impot = Math.floorMod(eco.getInt("impot"), Economie.Impot.values().length), m = (lw - 14) / 2;
		for (Economie.Impot i : Economie.Impot.values())
			bouton(ms, gx + 6 + i.ordinal() % 2 * (m + 2), gy + 80 + i.ordinal() / 2 * 17, m, 15, i.titre, null, i.ordinal() == impot ? Genre.OR : Genre.SOMBRE, true, dit[i.ordinal()], () -> agir(VillageReseau.IMPOT, "n", i.ordinal()));
		lignes(ms, dit[impot], gx + 7, gy + 117, lw - 14, 2, impot == 3 ? ORANGE : T.muted);
		int fy = gy + 138;
		for (Economie.Rang r : Economie.Rang.values()) {
			long n = gens.stream().filter(g -> g.getByte("rang") == r.ordinal()).count();
			if (fy + 9 > gy + ch())
				break;
			petit(ms, (n > 1 ? r.pluriel : r.titre) + " : " + n, gx + 7, fy, lw - 14, T.muted);
			fy += 9;
		}
		int px = gx + lw + 5, n = Economie.Decret.values().length, h = Math.min(48, (ch() - 19) / n);
		panneau(ms, px, gy, rw, ch(), T.slotEdge);
		font.drawStringWithShadow(ms, "Les décrets", px + 7, gy + 5, Theme.OR_CLAIR);
		petit(ms, Economie.lois(niveau) + " à la fois, et une fête", px + 72, gy + 7, rw - 78, T.muted);
		for (Economie.Decret e : Economie.Decret.values()) {
			int py = gy + 17 + e.ordinal() * h;
			boolean oui = (eco.getInt("decrets") >> e.ordinal() & 1) != 0;
			LemopeUI.rect(ms, px + 5, py, rw - 10, h - 2, oui ? LIGNE_VUE : LIGNE);
			LemopeUI.rect(ms, px + 5, py, 2, h - 2, oui ? T.accent : T.slotEdge);
			font.drawString(ms, e.titre, px + 11, py + 3, 0xFFFFFFFF);
			String t = e.effet;
			if (e == Economie.Decret.FETE)
				LemopeUI.smallCentered(ms, font, Territoires.montant(Economie.prixFete(gens.size())), px + rw - 33, py + 24, Theme.OR_CLAIR);
			int l = lignes(ms, t, px + 11, py + 13, rw - 72, 2, T.text);
			if (h >= 44)
				lignes(ms, e.avis(), px + 11, py + 14 + l, rw - 22, 1, T.muted);
			bouton(ms, px + rw - 57, py + 5, 48, 15, oui ? "En place" : "Signer", oui ? Icone.COCHE : null, oui ? Genre.OR : Genre.SOMBRE, true, t + "\n" + e.avis(), () -> agir(VillageReseau.DECRET, "n", e.ordinal()));
		}
	}

	// ---------------------------------------------------------------- la petite liste

	private void choixOuvert(MatrixStack ms) {
		touches.clear();
		touche(0, 0, width, height, "fermer la liste", "", () -> liste = null);
		int w = Math.min(250, W - 30), n = Math.max(1, Math.min(Math.max(1, liste.size()), (H - 50) / 25)), h = 26 + n * 25, px = (width - w) / 2, py = y + (H - h) / 2;
		maxListe = Math.max(0, liste.size() - n);
		defileListe = Math.max(0, Math.min(maxListe, defileListe));
		ms.push();
		ms.translate(0, 0, 300);
		LemopeUI.rect(ms, x + 2, y + 2, W - 4, H - 4, 0xB0060A14);
		panneau(ms, px, py, w, h, T.frame);
		touche(px, py, w, h, "", "", null);
		font.drawStringWithShadow(ms, LemopeUI.couper(font, titreListe, w - 30), px + 8, py + 7, Theme.OR_CLAIR);
		bouton(ms, px + w - 18, py + 4, 14, 14, "", Icone.CROIX, Genre.SOMBRE, true, "", () -> liste = null);
		for (int i = defileListe; i < liste.size() && i < defileListe + n; i++) {
			Choix c = liste.get(i);
			int ly = py + 22 + (i - defileListe) * 25;
			boolean vu = sous(px + 5, ly, w - 12, 23);
			LemopeUI.rect(ms, px + 5, ly, w - 12, 23, vu ? LIGNE_VUE : LIGNE);
			if (vu)
				LemopeUI.outline(ms, px + 5, ly, w - 12, 23, T.accent);
			if (c.gens != null)
				portrait(ms, c.gens, px + 7, ly + 1, 21, T.frame);
			else if (c.bat != null)
				vignette(ms, c.bat, px + 7, ly + 1, 21);
			font.drawString(ms, c.titre, px + 33, ly + 3, 0xFFFFFFFF);
			petit(ms, c.detail, px + 33, ly + 14, w - 46, c.couleur);
			touche(px + 5, ly, w - 12, 23, c.titre, "", c.action);
		}
		if (liste.isEmpty())
			vide(ms, "Personne ne sait faire ce métier pour l'instant. Une place vide et un lit libre attirent le bon peuple.", px, py + 14, w);
		if (maxListe > 0) {
			int c = Math.max(10, n * 25 * n / liste.size());
			LemopeUI.rect(ms, px + w - 5, py + 22 + (n * 25 - c) * defileListe / maxListe, 2, c, T.accent);
		}
		ms.pop();
	}

	// ---------------------------------------------------------------- souris et clavier

	@Override
	public boolean mouseClicked(double sx, double sy, int bouton) {
		if (champ != null && liste == null) {
			boolean sur = sx >= cx() && sx < cx() + gauche() && sy >= cy() && sy < cy() + 15;
			champ.setFocused2(sur);
			if (sur)
				return true;
		}
		for (int i = touches.size() - 1; i >= 0; i--) {
			Touche t = touches.get(i);
			if (!t.sur(sx, sy))
				continue;
			if (t.action != null && bouton == 0) {
				minecraft.getSoundHandler().play(SimpleSound.master(SoundEvents.UI_BUTTON_CLICK, 1F));
				t.action.run();
			}
			return true;
		}
		return true;
	}

	@Override
	public boolean mouseScrolled(double sx, double sy, double pas) {
		if (liste != null)
			defileListe = Math.max(0, Math.min(maxListe, defileListe - (int) Math.signum(pas)));
		else
			defile = Math.max(0, Math.min(max, defile - (int) Math.signum(pas)));
		return true;
	}

	@Override
	public boolean charTyped(char c, int mod) {
		return champ != null && champ.isFocused() && champ.charTyped(c, mod);
	}

	@Override
	public boolean keyPressed(int touche, int scan, int mod) {
		if (champ != null && champ.isFocused()) {
			if (touche == GLFW.GLFW_KEY_ESCAPE || touche == GLFW.GLFW_KEY_ENTER)
				champ.setFocused2(false);
			else
				champ.keyPressed(touche, scan, mod);
			return true;
		}
		if (touche == GLFW.GLFW_KEY_ESCAPE && liste != null) {
			liste = null;
			return true;
		}
		if (touche == GLFW.GLFW_KEY_ESCAPE || RoyaumeHud.touche.matchesKey(touche, scan) || minecraft.gameSettings.keyBindInventory.matchesKey(touche, scan)) {
			closeScreen();
			return true;
		}
		return true;
	}

	// ---------------------------------------------------------------- essai visuel

	public void voir(Page p) {
		aller(p);
	}

	public void chercher(String s) {
		cherche = s;
		init(minecraft, width, height);
	}

	/** Clique sur la premiere place qui porte ce nom. Faux si elle n'est pas a l'ecran. */
	public boolean appuyer(String nom) {
		for (Touche t : new ArrayList<>(touches))
			if (t.nom.startsWith(nom) && t.action != null) {
				t.action.run();
				return true;
			}
		return false;
	}

	public void voirFiche(Batiment b) {
		voirBat(trouver(b) == null ? 0 : trouver(b).id, 0);
	}

	/** Choisit une ligne de la petite liste ouverte (-1 : la derniere). */
	public void choisirLigne(int i) {
		if (liste != null && !liste.isEmpty())
			liste.get(Math.floorMod(i, liste.size())).action.run();
	}

	/** Ce sur quoi on peut cliquer en ce moment. */
	public List<String> noms() {
		List<String> l = new ArrayList<>();
		for (Touche t : touches)
			l.add(t.nom);
		return Collections.unmodifiableList(l);
	}
}
