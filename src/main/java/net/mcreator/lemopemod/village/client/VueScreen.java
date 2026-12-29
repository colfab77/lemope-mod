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

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Terrain;
import net.mcreator.lemopemod.village.PlanJoueur;
import net.mcreator.lemopemod.village.Modele;
import net.mcreator.lemopemod.village.Habitant;
import net.mcreator.lemopemod.village.Chantier;
import net.mcreator.lemopemod.village.Bois;
import net.mcreator.lemopemod.village.Batiment;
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
	private int tour = 2, dy;
	private Chantier essai;
	private String refus;
	private int ecart;
	private BlockPos vise;
	private BlockPos force; // essai visuel : place de la souris
	private String message = "";
	private long finMessage;
	private boolean aTourne;
	private int[][] frontiere;

	public VueScreen() {
		super(new StringTextComponent("Vue du dessus"));
	}

	public static void recevoir(int type, CompoundNBT t) {
		Minecraft mc = Minecraft.getInstance();
		VueScreen v = mc.currentScreen instanceof VueScreen ? (VueScreen) mc.currentScreen : null;
		if (type == GuildeReseau.VUE_MESSAGE) {
			if (v != null) {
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
			mc.displayGuiScreen(v);
			VueDuDessus.ouvrir(v.hotel, v.rayon);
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
		int gensAvant = gens.size(), litsAvant = lits;
		gens = t.getList("habitants", 10);
		lits = t.getInt("lits");
		mairie = t.getBoolean("mairie");
		defile = Math.max(0, Math.min(defile, gens.size() - visibles()));
		vise = null; // recalculer la place
		if (minecraft != null && (avant != chantiers.size() || gensAvant != gens.size() || litsAvant != lits || finiAvant != (choisi() != null && choisi().fini)))
			init(minecraft, width, height);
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

	/** Combien de lignes tiennent au-dessus des cartes. */
	private int visibles() {
		return Math.max(2, Math.min(GENS, (carteY() - 18 - 26 - 34) / LIGNE));
	}

	private int hauteurDroite() {
		return choix != null ? 122 : copie ? 112 : voirGens ? 34 + visibles() * LIGNE : plusGrand(choisi()) ? 146 : 104;
	}

	/** Peut-on lui proposer un niveau de plus ? */
	private static boolean plusGrand(Chantier c) {
		return c != null && c.fini && c.bat != Batiment.PERSO && c.niveau < Batiment.NIVEAUX;
	}

	private boolean surInterface(double mx, double my) {
		return my >= carteY() - 4 || mx < 6 + PG && my < 6 + HG + 61 || (choix != null || copie || voirGens || choisi() != null) && mx >= width - PD - 6 && my < 26 + hauteurDroite()
				|| mx >= width - 70 && my < 24;
	}

	@Override
	protected void init() {
		addButton(new LemopeButton(width - 66, 6, 60, 16, "Quitter", LemopeButton.Style.SECONDAIRE, T, b -> closeScreen()));
		addButton(new LemopeButton(10, HG - 14, 66, 16, "Déposer", LemopeButton.Style.OR, T, b -> VillageReseau.demander(VillageReseau.DEPOSER, new CompoundNBT())));
		addButton(new LemopeButton(78, HG - 14, 52, 16, "Reprendre", LemopeButton.Style.SECONDAIRE, T, b -> VillageReseau.demander(VillageReseau.REPRENDRE, new CompoundNBT())));
		addButton(new LemopeButton(6, 6 + HG + 4, PG / 2 - 1, 16, "Bâtiments", mesPlans ? LemopeButton.Style.SECONDAIRE : LemopeButton.Style.PRINCIPAL, T, b -> onglet(false)));
		addButton(new LemopeButton(6 + PG / 2 + 1, 6 + HG + 4, PG / 2 - 1, 16, "Mes plans", mesPlans ? LemopeButton.Style.PRINCIPAL : LemopeButton.Style.SECONDAIRE, T,
				b -> onglet(true)));
		addButton(new LemopeButton(6, 6 + HG + 23, PG, 16, "Copier une construction", LemopeButton.Style.SECONDAIRE, T, b -> commencerCopie()));
		addButton(new LemopeButton(6, 6 + HG + 42, PG, 16, "Habitants : " + gens.size() + " / " + lits, voirGens ? LemopeButton.Style.PRINCIPAL : LemopeButton.Style.SECONDAIRE, T, b -> voirHabitants(!voirGens)));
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
		} else if (!voirGens && choisi() != null) {
			Chantier c = choisi();
			if (plusGrand(c)) {
				LemopeButton a = new LemopeButton(x + 8, y + 88, PD - 16, 14, "Améliorer", LemopeButton.Style.OR, T, b -> agir(VillageReseau.AMELIORER, c.id));
				a.active = niveau > c.niveau;
				addButton(a);
				y += 42;
			}
			LemopeButton r = new LemopeButton(x + 8, y + 64, PD - 16, 14, "Réparer", LemopeButton.Style.PRINCIPAL, T, b -> agir(VillageReseau.REPARER, c.id));
			r.active = c.fini;
			addButton(r);
			addButton(new LemopeButton(x + 8, y + 82, PD - 16, 14, "Retirer du plan", LemopeButton.Style.DANGER, T, b -> {
				agir(VillageReseau.RETIRER, c.id);
				choisi = 0;
			}));
		}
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

	private void hauteur(int pas) {
		dy = Math.max(-6, Math.min(6, dy + pas));
		vise = null;
	}

	private void pivoter() {
		tour = tour + 1 & 3;
		vise = null;
	}

	public void voirHabitants(boolean oui) {
		choix = null;
		choixPlan = null;
		copie = false;
		choisi = 0;
		choisiGens = 0;
		voirGens = oui;
		init(minecraft, width, height);
	}

	private void onglet(boolean plans) {
		mesPlans = plans;
		choisir(null);
	}

	// ---------------------------------------------------------------- copier une construction du joueur

	public void commencerCopie() {
		voirGens = false;
		choix = null;
		choixPlan = null;
		choisi = 0;
		copie = true;
		coinA = coinB = null;
		volume = null;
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
		voirGens = false;
		choix = b;
		choixPlan = null;
		copie = false;
		choisi = 0;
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
				BlockPos p = BlockPos.fromLong(gens.getCompound(i).getLong("pos"));
				VueDuDessus.fx = p.getX() + 0.5;
				VueDuDessus.fz = p.getZ() + 0.5;
			}
			return true;
		}
		if (surInterface(mx, my))
			return true;
		if (copie) {
			coin(VueDuDessus.sous(mx, my, width, height));
			return true;
		}
		if (choix != null) {
			poser();
			return true;
		}
		BlockPos p = VueDuDessus.sous(mx, my, width, height);
		choisi = 0;
		if (p != null)
			for (Chantier c : chantiers)
				if (c.couvre(p.getX(), p.getZ())) {
					choisi = c.id;
					voirGens = false;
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
		// la frontiere : un ruban dore qui suit le relief
		for (int[] f : frontiere)
			ruban(b, m, f[0], f[1], f[2], f[3], f[4]);
		Tessellator.getInstance().draw();
		// un terrain deja plat : son cadre passe derriere les batiments ; sinon il se voit a travers les bosses
		b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
		cadres(b, m, true);
		Tessellator.getInstance().draw();
		RenderSystem.disableDepthTest();
		b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
		cadres(b, m, false);
		if (choix != null && essai != null) {
			int col = refus != null ? 0xFF4040 : ecart > Terrain.DIFFICILE ? 0xFFA030 : 0x50E070;
			cadre(b, m, essai, col, 255, 50);
			if (choix != Batiment.PERSO)
				fleche(b, m, essai, col); // on ne sait pas ou est la facade d'une construction du joueur
		}
		if (copie)
			dessinerCopie(b, m);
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
		int col = v[5] < 0 || v[2] - v[0] >= PlanJoueur.COTE_MAX || v[3] - v[1] >= PlanJoueur.COTE_MAX ? 0xFF4040 : 0x40D8FF;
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
	private static void fleche(BufferBuilder b, Matrix4f m, Chantier c, int col) {
		BlockPos d = c.devant();
		double cx = c.coin.getX() + c.largeur() / 2.0, cz = c.coin.getZ() + c.profondeur() / 2.0, y = c.coin.getY() + 1.06;
		int vx = c.tour == 1 ? 1 : c.tour == 3 ? -1 : 0, vz = c.tour == 0 ? -1 : c.tour == 2 ? 1 : 0;
		double bx = vx != 0 ? d.getX() + 0.5 : cx, bz = vz != 0 ? d.getZ() + 0.5 : cz;
		point(b, m, bx - vz * 1.6, y, bz + vx * 1.6, col, 255);
		point(b, m, bx + vz * 1.6, y, bz - vx * 1.6, col, 255);
		point(b, m, bx + vx * 2.2, y, bz + vz * 2.2, col, 255);
		point(b, m, bx + vx * 2.2, y, bz + vz * 2.2, col, 255);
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
		else if (voirGens)
			panneauGens(ms);
		else if (choisi() != null)
			panneauBatiment(ms, choisi());
		cartes(ms, mx, my);
		String aide = copie ? "Clique sur un coin de ta construction, puis sur le coin opposé" : choix != null ? "Clic : poser   Maj+clic : en poser plusieurs   R : tourner   Ctrl+molette : hauteur   Clic droit : annuler"
				: "Clique sur un bâtiment pour le choisir   Molette : zoom   Clic droit maintenu : tourner la vue";
		LemopeUI.smallCentered(ms, font, aide, width / 2, carteY() - 12, 0xFFFFFFFF);
		if (System.currentTimeMillis() < finMessage) {
			int l = font.getStringWidth(message) / 2 + 8;
			LemopeUI.rect(ms, width / 2 - l, carteY() - 34, l * 2, 16, 0xC0101820);
			font.drawStringWithShadow(ms, message, width / 2F - l + 8, carteY() - 30, 0xFFFFFFFF);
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
			LemopeUI.rect(ms, x + 4, ly, PD - 8, LIGNE - 2, pris ? 0xFF3A4A2A : 0xFF1A2634);
			LemopeUI.small(ms, font, LemopeUI.couper(font, g.getString("nom"), 98), x + 8, ly + 3, Theme.OR_CLAIR);
			Habitant.Activite a = Habitant.Activite.values()[Math.floorMod(g.getByte("act"), Habitant.Activite.values().length)];
			boolean souci = a == Habitant.Activite.FAIM || a == Habitant.Activite.VEILLE || a == Habitant.Activite.FUIT;
			String dit = pris ? Habitant.Caractere.values()[Math.floorMod(g.getByte("car"), Habitant.Caractere.values().length)].titre : a.titre;
			LemopeUI.small(ms, font, LemopeUI.couper(font, dit, 98), x + 8, ly + 11, souci && !pris ? 0xFFFFA050 : T.text);
			jauge(ms, x + PD - 60, ly + 7, g.getByte("faim"));
			jauge(ms, x + PD - 32, ly + 7, g.getByte("moral"));
		}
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
			if (plusGrand(c))
				panneauNiveau(ms, c, x, y);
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
		panneau(ms, x - t - 4, y, t, s.length() == 0 ? t : t + 12);
		if (s.length() > 0)
			LemopeUI.smallCentered(ms, font, LemopeUI.couper(font, "+ " + s, (t - 6) * 4 / 3), x - 4 - t / 2, y + t + 1, 0xFFFFA050);
		Chantier v = new Chantier(c.bat, BlockPos.ZERO, 0);
		v.niveau = n;
		v.murs = c.murs;
		v.toits = c.toits;
		vignettes.computeIfAbsent(-1, k -> new Fantome()).vignette(ms, v, x - t, y + 4, t - 8);
	}

	private static String liste(int[] n, int debut) {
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
