package net.mcreator.lemopemod.guide;

import org.lwjgl.opengl.GL11;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.Util;
import net.minecraft.util.ResourceLocation;
import net.minecraft.resources.IResource;
import net.minecraft.item.crafting.ShapedRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.AbstractCookingRecipe;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.texture.NativeImage;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.plante.GardienPiquant;
import net.mcreator.lemopemod.ui.client.Livre;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * L'écran des livres du mod (Guide de Lemope, livre de cuisine, bestiaire, livre de la guilde) : un livre ouvert sur deux pages.
 * Onglets de gauche : l'accueil, la recherche, puis les catégories. Onglets de droite : les chapitres de la catégorie ouverte.
 * Tout le contenu vient des fichiers JSON (voir GuideData) : une catégorie ou un chapitre de plus trouve sa place tout seul,
 * et les onglets défilent quand il y en a trop. Les pages d'accueil, de catégorie et de recherche se fabriquent toutes seules.
 */
@OnlyIn(Dist.CLIENT)
public class GuideScreen extends Screen {
	private static final int PAGE_W = Livre.PAGE_W;
	/** Place prise avec les onglets : le tout se réduit si l'écran est plus petit. */
	private static final int TOUT_L = Livre.W + 46, TOUT_H = Livre.H + 12;
	private static final int ONGLETS = 10, H_ONGLET = 20;
	/** Les vues qui ne sont pas un chapitre : l'accueil, la recherche, et CATEGORIE - n pour la catégorie n. */
	private static final int ACCUEIL = -1, RECHERCHE = -2, CATEGORIE = -10;
	private static final int CARTE = 26, RESULTAT = 18, RESULTATS = 8;

	static final String BESTIAIRE = "bestiaire";
	private static final ResourceLocation ICONES = new ResourceLocation("textures/gui/icons.png");

	// On garde la position du lecteur quand il referme le livre
	// (une position et un cache par livre : le guide de Lemope, le livre de cuisine...)
	private static final Map<String, int[]> positions = new HashMap<>();
	/** Les chapitres de ces positions : { ouvert, dernier lu }. Dans le bestiaire, leur rang change quand un peuple caché se dévoile. */
	private static final Map<String, String[]> chapitresGardes = new HashMap<>();
	private static final Map<String, GuideData> caches = new HashMap<>();

	private final Livre L;
	private final int ENCRE, TITRE, GRIS, LIEN;
	private final GuideData data;
	private final String livre, objetLivre;
	private final boolean bestiaire;
	private int chapitre, page; // chapitre : un chapitre (0 et plus) ou une des vues ; page = premiere page (gauche) de la double page
	private int dernierChapitre = -1, dernierePage;
	private final Deque<int[]> historique = new ArrayDeque<>();

	private float k = 1F;
	private int left, top;
	private int premierGauche, premierDroite;
	private long tourneDepuis;
	private boolean versDroite, tourne;
	private String recherche = "";
	private List<GuideRecherche.Trouve> trouves = new ArrayList<>();
	private GuideRecherche index;
	private ItemStack survolObjet = ItemStack.EMPTY;
	private String survolTexte;
	private final List<Zone> zones = new ArrayList<>();
	private final Map<String, LivingEntity> mobs = new HashMap<>();
	private final Map<String, int[]> tailleImages = new HashMap<>();

	private interface Action {
		void faire();
	}

	private static class Zone {
		final int x, y, w, h;
		final Action action;

		Zone(int x, int y, int w, int h, Action action) {
			this.x = x;
			this.y = y;
			this.w = w;
			this.h = h;
			this.action = action;
		}

		boolean dedans(double mx, double my) {
			return mx >= x && my >= y && mx < x + w && my < y + h;
		}
	}

	/** Le Guide de Lemope (guide/livre.json). */
	public static void ouvrir() {
		ouvrir("livre", "Guide de Lemope");
	}

	/** Ouvre le livre decrit par guide/<livre>.json (liste de ses chapitres). */
	public static void ouvrir(String livre, String titre) {
		// Les fichiers sont lus une fois ; Maj + clic droit avec le livre les relit (pratique pour ecrire le guide)
		GuideData d = caches.get(livre);
		// (le bestiaire se relit toujours : ses pages dépendent de ce que le joueur a découvert)
		if (d == null || BESTIAIRE.equals(livre) || Screen.hasShiftDown()) {
			d = GuideData.charger(livre);
			caches.put(livre, d);
		}
		Minecraft.getInstance().displayGuiScreen(new GuideScreen(d, livre, titre));
	}

	public GuideScreen(GuideData data, String livre, String titre) {
		super(new StringTextComponent(titre));
		this.data = data;
		this.livre = livre;
		this.bestiaire = BESTIAIRE.equals(livre);
		boolean cuisine = "livre_cuisine".equals(livre), guilde = "livre_guilde".equals(livre);
		this.L = cuisine ? Livre.CUISINE : guilde ? Livre.GUILDE : bestiaire ? Livre.BESTIAIRE : Livre.GUIDE;
		this.objetLivre = GuideData.complet(cuisine || guilde ? livre : bestiaire ? "livre_bestiaire" : "guide_lemope");
		ENCRE = L.encre;
		TITRE = L.titre;
		GRIS = L.pale;
		LIEN = L.lien;
		GuideLu.ouvrir(livre, data);
		int[] pos = positions.get(livre);
		if (pos != null) {
			String[] ids = chapitresGardes.get(livre);
			if (pos[0] >= 0)
				pos[0] = rangDe(ids[0]);
			dernierChapitre = rangDe(ids[1]);
			dernierePage = pos[3];
		}
		this.chapitre = pos == null || !existe(pos[0]) ? ACCUEIL : pos[0];
		this.page = pos == null ? 0 : pos[1];
		corrigerPage();
		montrerOnglets();
	}

	/** Le rang d'un chapitre, ou ACCUEIL (-1) s'il n'y est pas. */
	private int rangDe(String id) {
		for (int i = 0; i < data.chapitres.size(); i++)
			if (data.chapitres.get(i).id.equals(id))
				return i;
		return ACCUEIL;
	}

	/** Ouvre le livre à un endroit précis : "accueil", une catégorie, un chapitre, ou "?mot" pour une recherche (essai visuel). */
	public void allerA(String ou, int p) {
		if (ou.startsWith("?")) {
			aller(RECHERCHE, 0, false);
			recherche = ou.substring(1);
			chercher();
			return;
		}
		int v = ACCUEIL;
		for (int i = 0; i < data.categories.size(); i++)
			if (ou.equals(data.categories.get(i).id))
				v = CATEGORIE - i;
		for (int i = 0; i < data.chapitres.size(); i++)
			if (ou.equals(data.chapitres.get(i).id))
				v = i;
		aller(v, p, false);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private void mesurer() {
		k = Math.min(1F, Math.min(height / (float) TOUT_H, width / (float) TOUT_L));
		left = ((int) (width / k) - Livre.W) / 2;
		top = ((int) (height / k) - Livre.H) / 2;
	}

	@Override
	protected void init() {
		super.init();
		mesurer();
	}

	// ---------------------------------------------------------------- navigation

	private boolean existe(int vue) {
		return vue <= CATEGORIE ? CATEGORIE - vue < data.categories.size() : vue < data.chapitres.size();
	}

	/** La categorie ouverte, ou -1. */
	private int categorie() {
		return chapitre <= CATEGORIE ? CATEGORIE - chapitre : chapitre >= 0 ? data.chapitres.get(chapitre).categorie : -1;
	}

	/** Nombre de pages de la vue ouverte. */
	private int total() {
		if (chapitre >= 0)
			return data.chapitres.get(chapitre).pages.size();
		if (chapitre <= CATEGORIE) {
			int n = data.categories.get(CATEGORIE - chapitre).nombre;
			return n <= 8 ? 2 : 1 + (n + 5) / 6;
		}
		return chapitre == RECHERCHE ? 1 + (Math.max(0, trouves.size() - RESULTATS + 1) + RESULTATS - 1) / RESULTATS : 2;
	}

	private void corrigerPage() {
		int n = total();
		if (page >= n)
			page = Math.max(0, (n - 1) / 2 * 2);
		page = Math.max(0, page) / 2 * 2;
		if (chapitre >= 0) {
			dernierChapitre = chapitre;
			dernierePage = page;
			GuideLu.lire(livre, data.chapitres.get(chapitre));
		}
		positions.put(livre, new int[]{chapitre == RECHERCHE ? ACCUEIL : chapitre, page, dernierChapitre, dernierePage});
		chapitresGardes.put(livre, new String[]{chapitre >= 0 ? data.chapitres.get(chapitre).id : null,
				dernierChapitre >= 0 ? data.chapitres.get(dernierChapitre).id : null});
	}

	private void aller(int c, int p, boolean memoriser) {
		int avantC = chapitre, avantP = page;
		chapitre = c;
		page = p;
		corrigerPage();
		if (chapitre == avantC && page == avantP)
			return;
		if (memoriser)
			historique.push(new int[]{avantC, avantP});
		tourner(rang(chapitre) > rang(avantC) || chapitre == avantC && page > avantP);
		montrerOnglets();
	}

	/** Place d'une vue dans le livre, pour savoir de quel cote tourner la page. */
	private int rang(int vue) {
		return vue <= CATEGORIE ? data.categories.get(CATEGORIE - vue).debut * 2 + 1 : vue >= 0 ? vue * 2 + 2 : vue == RECHERCHE ? 0 : -1;
	}

	private void tourner(boolean droite) {
		versDroite = droite;
		tourneDepuis = Util.milliTime();
		Livre.sonPage();
	}

	private void retour() {
		if (!historique.isEmpty()) {
			int[] h = historique.pop();
			aller(h[0], h[1], false);
		} else if (chapitre != ACCUEIL)
			aller(ACCUEIL, 0, false);
	}

	/** Page suivante ou precedente, en passant au chapitre voisin au bout du chapitre. */
	private void feuilleter(int sens) {
		if (data.chapitres.isEmpty())
			return;
		if (sens > 0) {
			if (page + 2 < total())
				aller(chapitre, page + 2, false);
			else if (chapitre == ACCUEIL)
				aller(data.categories.isEmpty() ? 0 : CATEGORIE, 0, false);
			else if (chapitre <= CATEGORIE)
				aller(data.categories.get(CATEGORIE - chapitre).debut, 0, false);
			else if (chapitre >= 0 && chapitre + 1 < data.chapitres.size()) {
				int k = data.chapitres.get(chapitre + 1).categorie;
				aller(k != categorie() ? CATEGORIE - k : chapitre + 1, 0, false);
			}
		} else if (page > 0)
			aller(chapitre, page - 2, false);
		else if (chapitre <= CATEGORIE) {
			int d = data.categories.get(CATEGORIE - chapitre).debut;
			aller(d == 0 ? ACCUEIL : d - 1, d == 0 ? 0 : 1000, false);
		} else if (chapitre >= 0) {
			boolean premier = chapitre == 0 || data.chapitres.get(chapitre - 1).categorie != categorie();
			aller(!premier ? chapitre - 1 : categorie() >= 0 ? CATEGORIE - categorie() : ACCUEIL, premier ? 0 : 1000, false);
		}
	}

	private boolean peutFeuilleter(int sens) {
		if (sens < 0)
			return chapitre >= 0 || chapitre <= CATEGORIE || page > 0;
		return !data.chapitres.isEmpty() && (page + 2 < total() || chapitre != RECHERCHE && chapitre + 1 < data.chapitres.size());
	}

	private void chercher() {
		if (index == null)
			index = new GuideRecherche(data);
		trouves = index.chercher(recherche);
		page = 0;
	}

	// ---------------------------------------------------------------- dessin

	@Override
	public void render(MatrixStack ms, int sx, int sy, float pt) {
		renderBackground(ms);
		mesurer();
		zones.clear();
		survolObjet = ItemStack.EMPTY;
		survolTexte = null;
		int mx = (int) (sx / k), my = (int) (sy / k);
		float t = (Util.milliTime() - tourneDepuis) / 260F;
		tourne = t < 1F;
		// les objets et les creatures suivent la matrice du jeu, pas celle du texte : on reduit donc tout ici
		RenderSystem.pushMatrix();
		RenderSystem.scalef(k, k, 1F);

		ongletsGauche(ms, mx, my);
		ongletsDroite(ms, mx, my);
		L.fond(ms, left, top);
		int x1 = left + Livre.GAUCHE, x2 = left + Livre.DROITE, y = top + Livre.HAUT;
		if (data.chapitres.isEmpty())
			font.drawString(ms, "Livre vide : guide/" + livre + ".json", x1, y, TITRE);
		else if (chapitre == ACCUEIL)
			accueil(ms, x1, x2, y, mx, my);
		else if (chapitre == RECHERCHE)
			pagesRecherche(ms, x1, x2, y, mx, my);
		else if (chapitre <= CATEGORIE)
			pagesCategorie(ms, data.categories.get(CATEGORIE - chapitre), x1, x2, y, mx, my);
		else {
			GuideData.Chapitre c = data.chapitres.get(chapitre);
			if (page < c.pages.size())
				dessinerPage(ms, c, c.pages.get(page), x1, y, mx, my);
			if (page + 1 < c.pages.size())
				dessinerPage(ms, c, c.pages.get(page + 1), x2, y, mx, my);
			enTete(ms, c.categorie >= 0 ? data.categories.get(c.categorie).titre : title.getString(), x1);
			enTete(ms, c.titre, x2);
		}
		navigation(ms, x1, x2, mx, my);
		if (tourne)
			L.pageQuiTourne(ms, left, top, versDroite, versDroite ? t : 1F - t);

		if (!survolObjet.isEmpty())
			renderTooltip(ms, survolObjet, mx, my);
		else if (survolTexte != null)
			renderTooltip(ms, new StringTextComponent(survolTexte), mx, my);
		RenderSystem.popMatrix();
		super.render(ms, sx, sy, pt);
	}

	private void enTete(MatrixStack ms, String t, int x) {
		Livre.centre(ms, font, t, x + PAGE_W / 2F, top + 19, 0.75F, PAGE_W, GRIS);
	}

	private void navigation(MatrixStack ms, int x1, int x2, int mx, int my) {
		int y = top + 191, total = total();
		Livre.centre(ms, font, "" + (page + 1), x1 + PAGE_W / 2F, top + 193, 0.9F, 26, GRIS);
		if (page + 1 < total)
			Livre.centre(ms, font, "" + (page + 2), x2 + PAGE_W / 2F, top + 193, 0.9F, 26, GRIS);
		if (peutFeuilleter(-1)) {
			Zone z = new Zone(x1 + 6, y - 2, 20, 16, () -> feuilleter(-1));
			zones.add(z);
			L.fleche(ms, x1 + 8, y, false, z.dedans(mx, my) ? TITRE : 0xFF000000 | L.filet);
		}
		if (peutFeuilleter(1)) {
			Zone z = new Zone(x2 + PAGE_W - 26, y - 2, 20, 16, () -> feuilleter(1));
			zones.add(z);
			L.fleche(ms, x2 + PAGE_W - 24, y, true, z.dedans(mx, my) ? TITRE : 0xFF000000 | L.filet);
		}
		if (!historique.isEmpty()) {
			Zone z = new Zone(x1 - 3, top + 16, 14, 11, this::retour);
			zones.add(z);
			boolean dessus = z.dedans(mx, my);
			L.petite(ms, Livre.SIGNET, x1 - 2, top + 17, 9, dessus ? 0xFFFFFFFF : TITRE);
			if (dessus)
				survolTexte = "Revenir où j'étais (clic droit)";
		}
	}

	// ---------------------------------------------------------------- onglets

	private int nbGauche() {
		return 2 + data.categories.size();
	}

	private int ongletGauche() {
		return chapitre == ACCUEIL ? 0 : chapitre == RECHERCHE ? 1 : categorie() + 2;
	}

	/** Les chapitres montres a droite : { premier, nombre }. */
	private int[] chapitresADroite() {
		if (data.categories.isEmpty())
			return new int[]{0, data.chapitres.size()};
		int c = categorie();
		return c < 0 ? new int[]{0, 0} : new int[]{data.categories.get(c).debut, data.categories.get(c).nombre};
	}

	private static int cadrer(int premier, int choisi, int nombre) {
		if (choisi >= 0)
			premier = MathHelper.clamp(premier, choisi - ONGLETS + 1, choisi);
		return MathHelper.clamp(premier, 0, Math.max(0, nombre - ONGLETS));
	}

	private void montrerOnglets() {
		premierGauche = cadrer(premierGauche, ongletGauche(), nbGauche());
		int[] d = chapitresADroite();
		premierDroite = cadrer(premierDroite, chapitre >= 0 ? chapitre - d[0] : 0, d[1]);
	}

	private void ongletsGauche(MatrixStack ms, int mx, int my) {
		int n = nbGauche();
		for (int i = 0; i < ONGLETS && premierGauche + i < n; i++) {
			int o = premierGauche + i, y = top + 10 + i * H_ONGLET;
			GuideData.Categorie c = o < 2 ? null : data.categories.get(o - 2);
			Zone z = new Zone(left - 22, y, 24, H_ONGLET, () -> aller(o == 0 ? ACCUEIL : o == 1 ? RECHERCHE : CATEGORIE - (o - 2), 0, true));
			zones.add(z);
			boolean dessus = z.dedans(mx, my);
			boolean vif = dessus || o == ongletGauche();
			int sorti = o == ongletGauche() ? 23 : 21;
			L.onglet(ms, left, y, true, sorti, 20, teinte(c == null ? 0xFFD8AE50 : c.couleur, vif));
			if (c == null)
				L.petite(ms, o == 0 ? Livre.MAISON : Livre.LOUPE, left - sorti + 3, y + 4, 12, 0xFFFFF4D0);
			else {
				icone(GuideData.pile(c.icone), left - sorti + 2, y + 3, 13);
				if (nouveaux(c) > 0)
					etoile(ms, left - sorti - 1, y);
			}
			if (dessus)
				survolTexte = o == 0 ? "Accueil" : o == 1 ? "Chercher (Ctrl + F)" : c.titre;
		}
		fleches(ms, left - 9, premierGauche, n);
	}

	private void ongletsDroite(MatrixStack ms, int mx, int my) {
		int[] d = chapitresADroite();
		for (int i = 0; i < ONGLETS && premierDroite + i < d[1]; i++) {
			int ci = d[0] + premierDroite + i, y = top + 10 + i * H_ONGLET;
			GuideData.Chapitre c = data.chapitres.get(ci);
			Zone z = new Zone(left + Livre.W - 2, y, 24, H_ONGLET, () -> aller(ci, 0, true));
			zones.add(z);
			boolean dessus = z.dedans(mx, my);
			int sorti = ci == chapitre ? 23 : 21;
			L.onglet(ms, left, y, false, sorti, 20, teinte(c.couleur, dessus || ci == chapitre));
			icone(GuideData.pile(c.icone), left + Livre.W + sorti - 15, y + 3, 13);
			if (GuideLu.nouveau(livre, c))
				etoile(ms, left + Livre.W + sorti - 8, y);
			if (dessus)
				survolTexte = c.titre + (GuideLu.nouveau(livre, c) ? "  §6Nouveau" : "");
		}
		fleches(ms, left + Livre.W + 9, premierDroite, d[1]);
	}

	/** Les onglets fermes sont plus sombres que celui qu'on lit. */
	private static int teinte(int couleur, boolean vif) {
		return vif ? couleur : LemopeUI.mix(0xFF000000, couleur, 0.7F);
	}

	private void fleches(MatrixStack ms, int cx, int premier, int n) {
		if (premier > 0)
			LemopeUI.textCentered(ms, font, "▲", cx, top, 0xFFE0B860);
		if (premier + ONGLETS < n)
			LemopeUI.textCentered(ms, font, "▼", cx, top + 11 + ONGLETS * H_ONGLET, 0xFFE0B860);
	}

	private void etoile(MatrixStack ms, int x, int y) {
		ms.push();
		ms.translate(0, 0, 300);
		L.petite(ms, Livre.ETOILE, x, y, 9, 0xFFFFD84A);
		ms.pop();
	}

	private int nouveaux(GuideData.Categorie c) {
		int n = 0;
		for (int i = c.debut; i < c.debut + c.nombre; i++)
			if (GuideLu.nouveau(livre, data.chapitres.get(i)))
				n++;
		return n;
	}

	/** Un objet dessine a la taille voulue. */
	private void icone(ItemStack s, int x, int y, int taille) {
		if (s.isEmpty())
			return;
		RenderSystem.pushMatrix();
		RenderSystem.translatef(x, y, 0);
		RenderSystem.scalef(taille / 16F, taille / 16F, 1F);
		itemRenderer.renderItemAndEffectIntoGUI(s, 0, 0);
		RenderSystem.popMatrix();
	}

	// ---------------------------------------------------------------- pages faites toutes seules

	/** Une ligne a cliquer : case avec l'objet, titre, petit texte dessous. */
	private void carte(MatrixStack ms, int x, int y, int h, ItemStack ic, String titre, String sous, int couleur, boolean nouveau, int mx, int my,
			Action a) {
		Zone z = new Zone(x, y, PAGE_W, h - 2, a);
		zones.add(z);
		boolean dessus = z.dedans(mx, my);
		LemopeUI.rect(ms, x, y, PAGE_W, h - 2, dessus ? 0x38A06A20 : 0x16503010);
		LemopeUI.rect(ms, x, y, 2, h - 2, couleur);
		if (dessus)
			LemopeUI.outline(ms, x, y, PAGE_W, h - 2, 0xFF000000 | L.filet);
		int ti = Math.min(16, h - 4);
		if (h >= 24)
			L.caseMetal(ms, x + 4, y + (h - 2 - 22) / 2, 22, 0xFFFFFFFF);
		icone(ic, x + (h >= 24 ? 7 : 5), y + (h - 2 - ti) / 2, ti);
		int tx = x + (h >= 24 ? 31 : 25), place = PAGE_W - (tx - x) - 4 - (nouveau ? 12 : 0);
		float e = Math.min(1F, place / (float) font.getStringWidth(titre));
		boolean deux = sous != null && h >= 17;
		Livre.texte(ms, font, titre, tx, y + (deux ? (h - 2 - 16) / 2F : (h - 2 - 8) / 2F), e, dessus ? TITRE : ENCRE);
		if (deux)
			Livre.texte(ms, font, sous, tx, y + (h - 2 - 16) / 2F + 10, 0.75F, GRIS);
		if (nouveau)
			L.petite(ms, Livre.ETOILE, x + PAGE_W - 13, y + (h - 2 - 10) / 2, 10, 0xFFD89A1A);
	}

	private void carteChapitre(MatrixStack ms, int ci, int x, int y, int h, int mx, int my) {
		GuideData.Chapitre c = data.chapitres.get(ci);
		boolean n = GuideLu.nouveau(livre, c);
		int[] f = GuideData.fiches(c);
		String sous = bestiaire ? f[0] + " / " + f[1] + (f[1] > 1 ? " créatures" : " créature") : c.pages.size() + " pages";
		carte(ms, x, y, h, GuideData.pile(c.icone), c.titre, sous + (n ? " · Nouveau" : ""), c.couleur, n, mx, my,
				() -> aller(ci, 0, true));
	}

	private void carteCategorie(MatrixStack ms, int i, int x, int y, int h, int mx, int my) {
		GuideData.Categorie c = data.categories.get(i);
		int n = nouveaux(c);
		int[] f = fiches(c.debut, c.nombre);
		String sous = bestiaire ? f[0] + " / " + f[1] + " créatures" : c.nombre + (c.nombre > 1 ? " chapitres" : " chapitre");
		carte(ms, x, y, h, GuideData.pile(c.icone), c.titre, sous + (n > 0 ? " · " + n + " à lire" : ""), c.couleur, n > 0, mx, my, () -> aller(CATEGORIE - i, 0, true));
	}

	/** Bestiaire : { découvertes, toutes } pour une suite de chapitres. */
	private int[] fiches(int debut, int nombre) {
		int[] n = new int[2];
		for (int i = debut; i < debut + nombre; i++) {
			int[] f = GuideData.fiches(data.chapitres.get(i));
			n[0] += f[0];
			n[1] += f[1];
		}
		return n;
	}

	private void champ(MatrixStack ms, int x, int y, boolean actif, int mx, int my) {
		Zone z = new Zone(x, y, PAGE_W, 16, () -> aller(RECHERCHE, 0, true));
		zones.add(z);
		LemopeUI.rect(ms, x, y, PAGE_W, 16, 0xFF000000 | L.filet);
		LemopeUI.rect(ms, x + 1, y + 1, PAGE_W - 2, 14, actif || z.dedans(mx, my) ? 0xFFFFF8E4 : 0xFFF2E6C8);
		L.petite(ms, Livre.LOUPE, x + 3, y + 3, 10, TITRE);
		if (recherche.isEmpty() && !actif)
			font.drawString(ms, "Chercher...", x + 17, y + 4, GRIS);
		else {
			String t = recherche;
			while (font.getStringWidth(t) > PAGE_W - 26)
				t = t.substring(1);
			font.drawString(ms, t + (actif && Util.milliTime() / 500 % 2 == 0 ? "_" : ""), x + 17, y + 4, ENCRE);
		}
	}

	private void grandTitre(MatrixStack ms, String t, int x, int y) {
		Livre.centre(ms, font, t, x + PAGE_W / 2F, y, 1.35F, PAGE_W, TITRE);
		L.fleuron(ms, x + PAGE_W / 2, y + 14, 96, 0xFF000000 | L.filet);
	}

	private void accueil(MatrixStack ms, int x1, int x2, int y, int mx, int my) {
		int cx = x1 + PAGE_W / 2;
		grandTitre(ms, title.getString(), x1, y);
		int milieu = y + (bestiaire ? 55 : 66), rayon = bestiaire ? 32 : 38;
		L.cercle(ms, cx, milieu, rayon, Livre.tour(4), 0x70000000 | L.filet);
		L.medaillon(ms, cx, milieu, bestiaire ? 46 : 52);
		icone(GuideData.pile(objetLivre), cx - (bestiaire ? 12 : 14), milieu - (bestiaire ? 12 : 14), bestiaire ? 24 : 28);
		if (bestiaire) {
			int[] f = fiches(0, data.chapitres.size());
			Livre.centre(ms, font, f[0] + " / " + f[1] + " créatures découvertes", cx, y + 89, 0.9F, PAGE_W, ENCRE);
			LemopeUI.rect(ms, x1 + 16, y + 100, PAGE_W - 32, 5, 0xFF000000 | L.filet);
			LemopeUI.rect(ms, x1 + 17, y + 101, PAGE_W - 34, 3, 0xFFE2D2A6);
			LemopeUI.rect(ms, x1 + 17, y + 101, (PAGE_W - 34) * f[0] / Math.max(1, f[1]), 3, 0xFF3F8F4E);
		}
		champ(ms, x1, y + 111, false, mx, my);
		if (dernierChapitre >= 0) {
			GuideData.Chapitre c = data.chapitres.get(dernierChapitre);
			carte(ms, x1, y + 133, CARTE, GuideData.pile(c.icone), "Reprendre ma lecture", c.titre + ", page " + (dernierePage + 1), c.couleur, false,
					mx, my, () -> aller(dernierChapitre, dernierePage, true));
		} else {
			int ly = y + 134;
			for (String l : couper("Ouvre une rubrique, ou écris le nom d'un objet ou d'une créature.", PAGE_W)) {
				Livre.centre(ms, font, l, cx, ly, 1F, PAGE_W, GRIS);
				ly += 10;
			}
		}
		boolean cat = !data.categories.isEmpty();
		int n = cat ? data.categories.size() : data.chapitres.size();
		int h = Math.min(CARTE, (Livre.BAS - Livre.HAUT) / n);
		for (int i = 0; i < n; i++)
			if (cat)
				carteCategorie(ms, i, x2, y + i * h, h, mx, my);
			else
				carteChapitre(ms, i, x2, y + i * h, h, mx, my);
	}

	/** Une categorie : a gauche son titre et son embleme, a droite ses chapitres (jusqu'a 8, sinon 6 par page). */
	private void pagesCategorie(MatrixStack ms, GuideData.Categorie c, int x1, int x2, int y, int mx, int my) {
		int parPage = c.nombre <= 8 ? 8 : 6, h = c.nombre <= 6 || parPage == 6 ? CARTE : (Livre.BAS - Livre.HAUT) / c.nombre;
		for (int cote = 0; cote < 2; cote++) {
			int p = page + cote, x = cote == 0 ? x1 : x2;
			if (p == 0) {
				int cx = x + PAGE_W / 2;
				grandTitre(ms, c.titre, x, y);
				L.cercle(ms, cx, y + 72, 40, Livre.tour(4), 0x90000000 | c.couleur & 0xFFFFFF);
				L.medaillon(ms, cx, y + 72, 56);
				icone(GuideData.pile(c.icone), cx - 15, y + 57, 30);
				int ly = y + 122;
				if (c.texte != null)
					for (String l : couper(c.texte, PAGE_W - 16)) {
						Livre.centre(ms, font, l, cx, ly, 1F, PAGE_W, GRIS);
						ly += 10;
					}
				continue;
			}
			int premier = (p - 1) * parPage;
			for (int i = 0; i < parPage && premier + i < c.nombre; i++)
				carteChapitre(ms, c.debut + premier + i, x, y + i * h, h, mx, my);
		}
	}

	private void pagesRecherche(MatrixStack ms, int x1, int x2, int y, int mx, int my) {
		// la premiere page garde une ligne pour le champ
		if (page == 0)
			champ(ms, x1, y, true, mx, my);
		if (trouves.isEmpty()) {
			String t = recherche.trim().length() < 2 ? "Écris le nom d'un objet, d'une créature ou d'un lieu." : "Rien trouvé. Essaie un mot plus court.";
			texte(ms, t, x1, y + 24, top + Livre.BAS);
			return;
		}
		for (int cote = 0; cote < 2; cote++) {
			int p = page + cote, x = cote == 0 ? x1 : x2;
			int premier = p == 0 ? 0 : RESULTATS - 1 + (p - 1) * RESULTATS, combien = p == 0 ? RESULTATS - 1 : RESULTATS, haut = p == 0 ? y + 22 : y;
			for (int i = 0; i < combien && premier + i < trouves.size(); i++) {
				GuideRecherche.Trouve t = trouves.get(premier + i);
				GuideData.Chapitre c = data.chapitres.get(t.chapitre);
				carte(ms, x, haut + i * RESULTAT, RESULTAT, GuideData.pile(t.objet != null ? t.objet : c.icone), t.titre, c.titre + ", page " + (t.page + 1),
						c.couleur, false, mx, my, () -> aller(t.chapitre, t.page, true));
			}
		}
	}

	// ---------------------------------------------------------------- pages ecrites dans les fichiers

	private void dessinerPage(MatrixStack ms, GuideData.Chapitre c, GuideData.Page p, int x, int y, int mx, int my) {
		int bas = top + Livre.BAS;
		boolean connue = DecouvertesClient.connue(p);
		if (p.titre != null) {
			for (String l : couper(connue ? p.titre : "? ? ?", PAGE_W)) {
				Livre.centre(ms, font, l, x + PAGE_W / 2F, y, 1F, PAGE_W, TITRE);
				y += 10;
			}
			// un filet, avec un losange a la couleur du chapitre
			LemopeUI.rect(ms, x + 8, y + 1, PAGE_W - 16, 1, 0x90000000 | L.filet);
			for (int i = 0; i < 3; i++)
				LemopeUI.rect(ms, x + PAGE_W / 2 - 2 + i, y + 1 - i, 5 - 2 * i, 1 + 2 * i, c.couleur);
			y += 5;
		}
		if (!connue) {
			pageInconnue(ms, p, x, y, bas, mx, my);
			return;
		}
		// points faibles et butin : apres une premiere victoire
		boolean vaincue = DecouvertesClient.vaincue(p);
		if (p.victoire && !vaincue) {
			texte(ms, "Cette page se remplira après ta première victoire.", x, y, bas);
			return;
		}
		// la premiere page d'un chapitre commence par une grande lettre
		y = p == c.pages.get(0) && lettrine(p.texte) ? texteLettrine(ms, p.texte, x, y, bas, c.couleur) : texte(ms, p.texte, x, y, bas);
		y = secret(ms, "Point faible", p.faible, vaincue, x, y, bas);
		y = secret(ms, "Butin", p.gain, vaincue, x, y, bas);
		if (p.sommaire)
			y = sommaire(ms, x, y, mx, my);
		if (!p.sousmenu.isEmpty())
			y = sousMenu(ms, p.sousmenu, x, y, mx, my);
		if (p.mob != null)
			y = mob(ms, p, x, y, mx, my);
		if (bestiaire && p.mob != null)
			y = forces(ms, p, x, y);
		if (p.index)
			y = index(ms, c, x, y, bas, mx, my);
		if (!p.galerie.isEmpty())
			y = galerie(ms, p.galerie, p.tailleMob, x, y, mx, my);
		if (p.image != null) {
			// on garde la place pour ce qui vient sous l'image
			int reserve = 0;
			if (!p.butin.isEmpty())
				reserve += 2 + 19 * p.butin.size();
			if (!p.objets.isEmpty())
				reserve += 22 + 18 * ((p.objets.size() - 1) / 6);
			if (p.apres != null)
				reserve += 5 + 10 * couper(p.apres, PAGE_W).size();
			y = image(ms, p.image, x, y, bas - reserve);
		}
		if (p.craft != null)
			y = craft(ms, p.craft, x, y, mx, my);
		if (!p.recettes.isEmpty())
			y = recettes(ms, p.recettes, x, y, bas, mx, my);
		if (!p.objets.isEmpty())
			y = rangee(ms, p.objets, x, y + 2, mx, my);
		if (!p.butin.isEmpty())
			y = vaincue ? butin(ms, p.butin, x, y + 2, bas, mx, my) : p.gain != null ? y : secret(ms, "Butin", "", false, x, y + 2, bas);
		texte(ms, p.apres, x, y + 2, bas);
	}

	private int texte(MatrixStack ms, String t, int x, int y, int bas) {
		if (t == null)
			return y;
		for (String l : couper(t, PAGE_W)) {
			if (y + 9 > bas)
				break;
			font.drawString(ms, l, x, y, ENCRE);
			y += 10;
		}
		return y + 3;
	}

	/** Bestiaire : une ligne qui ne se lit qu'apres avoir battu la creature. */
	private int secret(MatrixStack ms, String nom, String t, boolean vaincue, int x, int y, int bas) {
		if (t == null)
			return y;
		if (vaincue)
			return texte(ms, "§l" + nom + "§r : " + t, x, y, bas);
		Livre.texte(ms, font, nom + " : à découvrir en la battant.", x, y + 1, 0.75F, GRIS);
		return y + 12;
	}

	private static boolean lettrine(String t) {
		return t != null && t.indexOf('\n') != 0 && t.length() > 60 && Character.isLetter(t.charAt(0));
	}

	private int texteLettrine(MatrixStack ms, String t, int x, int y, int bas, int couleur) {
		L.encadre(ms, x, y, 20, couleur);
		String lettre = t.substring(0, 1);
		Livre.centre(ms, font, lettre, x + 10.5F, y + 4, 1.6F, 18, TITRE);
		// les deux premieres lignes, a cote de la lettre
		String para = t.contains("\n") ? t.substring(0, t.indexOf('\n')) : t, suite = t.substring(para.length());
		List<String> l = couper(para.substring(1), PAGE_W - 23);
		for (int i = 0; i < 2 && i < l.size(); i++)
			font.drawString(ms, l.get(i), x + 23, y + 1 + i * 10, ENCRE);
		y += 21;
		if (l.size() > 2) {
			String style = dernierStyle(l.get(0) + l.get(1), "");
			StringBuilder reste = new StringBuilder();
			for (int i = 2; i < l.size(); i++)
				reste.append(i > 2 ? " " : style).append(l.get(i));
			return texte(ms, reste + suite, x, y, bas);
		}
		return suite.isEmpty() ? y + 3 : texte(ms, suite.substring(1), x, y, bas);
	}

	/** Coupe un texte en lignes qui tiennent dans la largeur (garde les \n et les codes couleur §). */
	private List<String> couper(String t, int largeur) {
		List<String> lignes = new ArrayList<>();
		String style = "";
		for (String para : t.split("\n", -1)) {
			StringBuilder ligne = new StringBuilder(style);
			boolean vide = true;
			for (String mot : para.split(" ")) {
				String essai = vide ? ligne + mot : ligne + " " + mot;
				if (!vide && font.getStringWidth(essai) > largeur) {
					lignes.add(ligne.toString());
					style = dernierStyle(ligne.toString(), style);
					ligne = new StringBuilder(style).append(mot);
				} else {
					ligne = new StringBuilder(essai);
				}
				vide = false;
			}
			lignes.add(ligne.toString());
			style = "";
		}
		return lignes;
	}

	private static String dernierStyle(String s, String avant) {
		String st = avant;
		for (int i = 0; i < s.length() - 1; i++) {
			if (s.charAt(i) == '§') {
				char k = s.charAt(i + 1);
				st = (k == 'r') ? "" : (k >= 'k' && k <= 'o') ? st + "§" + k : "§" + k;
			}
		}
		return st;
	}

	private void objet(MatrixStack ms, ItemStack s, int x, int y, int mx, int my) {
		if (s.isEmpty())
			return;
		itemRenderer.renderItemAndEffectIntoGUI(s, x, y);
		if (s.getCount() > 1)
			itemRenderer.renderItemOverlayIntoGUI(font, s, x, y, null);
		if (mx >= x && my >= y && mx < x + 16 && my < y + 16) {
			survolObjet = s;
			ResourceLocation rl = s.getItem().getRegistryName();
			final GuideData.Lien lien = rl == null ? null : data.liens.get(rl.toString());
			if (lien != null && !(lien.chapitre == chapitre && lien.page / 2 * 2 == page)) {
				AbstractGui.fill(ms, x - 1, y + 16, x + 17, y + 17, LIEN);
				zones.add(new Zone(x, y, 16, 16, () -> aller(lien.chapitre, lien.page, true)));
			}
		}
	}

	private int rangee(MatrixStack ms, List<String> ids, int x, int y, int mx, int my) {
		int cx = x;
		for (String id : ids) {
			if (cx + 16 > x + PAGE_W) {
				cx = x;
				y += 18;
			}
			objet(ms, GuideData.pile(id), cx, y, mx, my);
			cx += 18;
		}
		return y + 20;
	}

	/** Lignes « A + B -> C » avec les icônes des objets. */
	private int recettes(MatrixStack ms, List<List<String>> lignes, int x, int y, int bas, int mx, int my) {
		for (List<String> ligne : lignes) {
			if (y + 16 > bas)
				break;
			int cx = x;
			boolean sortie = false, premier = true;
			for (String id : ligne) {
				if (id.equals("->")) {
					AbstractGui.fill(ms, cx, y + 7, cx + 7, y + 9, 0xFF786E64);
					for (int i = 0; i < 4; i++)
						AbstractGui.fill(ms, cx + 7 + i, y + 4 + i, cx + 8 + i, y + 12 - i, 0xFF786E64);
					cx += 14;
					sortie = true;
					premier = true;
					continue;
				}
				if (!premier) {
					font.drawString(ms, "+", cx, y + 4, GRIS);
					cx += 7;
				}
				if (sortie)
					AbstractGui.fill(ms, cx - 1, y - 1, cx + 17, y + 17, 0x30FFD700);
				objet(ms, GuideData.pile(id), cx, y, mx, my);
				cx += 17;
				premier = false;
			}
			y += 19;
		}
		return y + 2;
	}

	private int butin(MatrixStack ms, List<GuideData.Butin> liste, int x, int y, int bas, int mx, int my) {
		for (GuideData.Butin b : liste) {
			if (y + 16 > bas)
				break;
			objet(ms, GuideData.pile(b.objet), x, y, mx, my);
			ItemStack s = GuideData.pile(b.objet);
			String nom = b.texte != null ? b.texte : (s.isEmpty() ? b.objet : s.getDisplayName().getString());
			List<String> l = couper(nom, PAGE_W - 20);
			font.drawString(ms, l.get(0), x + 20, y + (l.size() > 1 ? 0 : 4), ENCRE);
			if (l.size() > 1)
				font.drawString(ms, l.get(1), x + 20, y + 9, ENCRE);
			y += 19;
		}
		return y;
	}

	/** Sous-menu d'un chapitre : une ligne cliquable par entree, qui mene a une autre page du chapitre. */
	private int sousMenu(MatrixStack ms, List<GuideData.Entree> entrees, int x, int y, int mx, int my) {
		y += 2;
		for (GuideData.Entree en : entrees) {
			boolean dessus = mx >= x && my >= y && mx < x + PAGE_W && my < y + 14;
			AbstractGui.fill(ms, x, y, x + PAGE_W, y + 13, dessus ? 0x38A06A20 : 0x16503010);
			AbstractGui.fill(ms, x, y, x + 2, y + 13, data.chapitres.get(chapitre).couleur);
			font.drawString(ms, en.titre, x + 8, y + 3, dessus ? TITRE : ENCRE);
			final int cible = en.vers;
			final int ch = chapitre;
			zones.add(new Zone(x, y, PAGE_W, 14, () -> aller(ch, cible, true)));
			y += 15;
		}
		return y + 2;
	}

	/** Le sommaire : les categories du livre, ou ses chapitres s'il n'a pas de categories. */
	private int sommaire(MatrixStack ms, int x, int y, int mx, int my) {
		boolean cat = !data.categories.isEmpty();
		int n = cat ? data.categories.size() : data.chapitres.size() - 1;
		int h = Math.min(22, 138 / Math.max(1, n)), i = 0;
		for (int j = 0; j < (cat ? n : n + 1); j++) {
			if (!cat && j == chapitre)
				continue;
			if (cat)
				carteCategorie(ms, j, x, y + i * h, h, mx, my);
			else
				carteChapitre(ms, j, x, y + i * h, h, mx, my);
			i++;
		}
		return y + n * h + 2;
	}

	private int mob(MatrixStack ms, GuideData.Page p, int x, int y, int mx, int my) {
		int boite = p.boite;
		vitrine(ms, x, y, PAGE_W, boite);
		mobDans(p.mob, p.tailleMob, x, y, PAGE_W, boite, mx, my);
		return y + boite + 4;
	}

	/** Bestiaire, creature pas encore decouverte : son ombre, et ou la chercher. */
	private void pageInconnue(MatrixStack ms, GuideData.Page p, int x, int y, int bas, int mx, int my) {
		if (p.suite) {
			texte(ms, "Cette page se remplira en même temps que celle d'avant.", x, y, bas);
			return;
		}
		vitrine(ms, x, y, PAGE_W, 64);
		LivingEntity e = tourne ? null : creature(p.mob);
		if (e != null) {
			// on dessine la creature sans couleur, juste sa profondeur, puis une encre sombre partout ou elle se trouve
			RenderSystem.colorMask(false, false, false, false);
			dessinerMob(p.mob, e, p.tailleMob, x, y, PAGE_W, 64, x + PAGE_W / 2, y + 32);
			RenderSystem.colorMask(true, true, true, true);
			RenderSystem.enableDepthTest();
			RenderSystem.depthFunc(GL11.GL_GREATER);
			ms.push();
			ms.translate(0, 0, 1);
			LemopeUI.rect(ms, x + 1, y + 1, PAGE_W - 2, 62, 0xFF2A2018);
			ms.pop();
			RenderSystem.depthFunc(GL11.GL_LEQUAL);
		}
		y = texte(ms, "Pas encore découverte.", x, y + 70, bas);
		if (p.lieu != null)
			y = texte(ms, "§lOù chercher§r : " + p.lieu + ".", x, y, bas);
		texte(ms, "Regarde-la de près, ou affronte-la : sa page se remplira.", x, y, bas);
	}

	/** Bestiaire : vie, attaque, armure et victoires, sous le portrait. */
	private int forces(MatrixStack ms, GuideData.Page p, int x, int y) {
		int v = DecouvertesClient.valeur(p, "v"), a = DecouvertesClient.valeur(p, "a"), d = DecouvertesClient.valeur(p, "d"), k = DecouvertesClient.valeur(p, "k");
		int cx = x + 1;
		if (v > 0) {
			cx = force(ms, 52, 0, v, cx, y);
			if (a > 0) {
				icone(new ItemStack(Items.IRON_SWORD), cx, y - 1, 10);
				font.drawString(ms, "" + a, cx + 12, y, ENCRE);
				cx += 17 + font.getStringWidth("" + a);
			}
			if (d > 0)
				force(ms, 34, 9, d, cx, y);
		}
		String t = k > 0 ? "Vaincues : " + k : "Jamais vaincue";
		Livre.texte(ms, font, t, x + PAGE_W - 1 - font.getStringWidth(t) * 0.75F, y + 1, 0.75F, GRIS);
		return y + 13;
	}

	private int force(MatrixStack ms, int u, int v, int n, int x, int y) {
		RenderSystem.color4f(1F, 1F, 1F, 1F);
		minecraft.getTextureManager().bindTexture(ICONES);
		if (v == 0)
			AbstractGui.blit(ms, x, y, 16F, 0F, 9, 9, 256, 256); // le contour du coeur
		AbstractGui.blit(ms, x, y, (float) u, (float) v, 9, 9, 256, 256);
		font.drawString(ms, "" + n, x + 11, y, ENCRE);
		return x + 16 + font.getStringWidth("" + n);
	}

	/** Bestiaire : toutes les creatures du chapitre, sur deux colonnes ; un clic ouvre la fiche. */
	private int index(MatrixStack ms, GuideData.Chapitre c, int x, int y, int bas, int mx, int my) {
		List<Integer> l = new ArrayList<>();
		for (int i = 0; i < c.pages.size(); i++)
			if (c.pages.get(i).mob != null && !c.pages.get(i).suite)
				l.add(i);
		int lignes = (l.size() + 1) / 2, h = Math.min(12, (bas - y) / Math.max(1, lignes)), w = PAGE_W / 2;
		for (int i = 0; i < l.size(); i++) {
			int n = l.get(i), px = x + i / lignes * w, py = y + i % lignes * h;
			boolean connue = DecouvertesClient.connue(c.pages.get(n));
			Zone z = new Zone(px, py, w - 2, h, () -> aller(chapitre, n, true));
			zones.add(z);
			boolean dessus = z.dedans(mx, my);
			LemopeUI.rect(ms, px, py + 2, 3, 3, connue ? c.couleur : 0x60000000 | L.filet);
			String t = connue ? c.pages.get(n).titre : "? ? ?";
			float e = Math.min(0.8F, (w - 9) / (float) font.getStringWidth(t));
			Livre.texte(ms, font, t, px + 6, py + (0.8F - e) * 4, e, dessus ? LIEN : connue ? ENCRE : GRIS);
		}
		return y + lignes * h + 2;
	}

	/** Galerie : plusieurs creatures cote a cote, deux par ligne. */
	private int galerie(MatrixStack ms, List<String> ids, float taille, int x, int y, int mx, int my) {
		int cw = PAGE_W / 2 - 2, ch = 62;
		for (int i = 0; i < ids.size(); i++) {
			int cx = x + (i % 2) * (cw + 4), cy = y + (i / 2) * (ch + 3);
			vitrine(ms, cx, cy, cw, ch);
			mobDans(ids.get(i), taille, cx, cy, cw, ch, mx, my);
		}
		return y + ((ids.size() + 1) / 2) * (ch + 3) + 2;
	}

	private void vitrine(MatrixStack ms, int x, int y, int w, int h) {
		LemopeUI.gradient(ms, x, y, w, h, 0x10402808, 0x40402808);
		LemopeUI.outline(ms, x, y, w, h, 0x90000000 | L.filet);
	}

	private void mobDans(String id, float echelle, int x, int y, int w, int boite, int mx, int my) {
		LivingEntity e = tourne ? null : creature(id);
		if (e == null)
			return;
		dessinerMob(id, e, echelle, x, y, w, boite, mx, my);
		if (mx >= x && my >= y && mx < x + w && my < y + boite)
			survolTexte = e.getDisplayName().getString();
	}

	private LivingEntity creature(String id) {
		LivingEntity e = mobs.get(id);
		if (e == null && !mobs.containsKey(id)) {
			try {
				EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(id));
				Entity ent = type == null ? null : type.create(minecraft.world);
				if (ent instanceof GardienPiquant)
					((GardienPiquant) ent).enVitrine();
				e = ent instanceof LivingEntity ? (LivingEntity) ent : null;
			} catch (Throwable t) {
				Lemopemodv2Mod.LOGGER.warn("Guide : impossible d'afficher " + id, t);
			}
			mobs.put(id, e);
		}
		return e;
	}

	private void dessinerMob(String id, LivingEntity e, float echelle, int x, int y, int w, int boite, int mx, int my) {
		float taille = Math.max(e.getHeight(), e.getWidth() * 0.9F);
		int scale = (int) Math.max(4, Math.min(34, (boite - 10) / taille * echelle));
		int cx = x + w / 2, cy = y + boite - 5;
		try {
			e.ticksExisted = minecraft.player != null ? minecraft.player.ticksExisted : 0;
			InventoryScreen.drawEntityOnScreen(cx, cy, scale, cx - mx, cy - boite / 2 - my, e);
		} catch (Throwable t) {
			mobs.put(id, null);
			Lemopemodv2Mod.LOGGER.warn("Guide : rendu impossible pour " + id, t);
		}
	}

	private int image(MatrixStack ms, String chemin, int x, int y, int bas) {
		ResourceLocation rl = new ResourceLocation(GuideData.complet(chemin));
		int[] dim = tailleImages.get(chemin);
		if (dim == null) {
			dim = new int[]{0, 0};
			try (IResource res = minecraft.getResourceManager().getResource(rl); NativeImage img = NativeImage.read(res.getInputStream())) {
				dim = new int[]{img.getWidth(), img.getHeight()};
			} catch (Exception ex) {
				// pas encore d'image : on dessine un cadre vide
			}
			tailleImages.put(chemin, dim);
		}
		int w = PAGE_W, h;
		if (dim[0] > 0) {
			h = w * dim[1] / dim[0];
			int max = Math.max(30, Math.min(90, bas - y - 4));
			if (h > max) {
				h = max;
				w = h * dim[0] / dim[1];
			}
			int ix = x + (PAGE_W - w) / 2;
			vitrine(ms, ix - 1, y - 1, w + 2, h + 2);
			RenderSystem.color4f(1F, 1F, 1F, 1F);
			minecraft.getTextureManager().bindTexture(rl);
			AbstractGui.blit(ms, ix, y, 0F, 0F, w, h, w, h);
		} else {
			h = Math.max(24, Math.min(50, bas - y - 4));
			AbstractGui.fill(ms, x, y, x + PAGE_W, y + h, 0x18000000);
			String t = "(image \u00e0 venir)";
			font.drawString(ms, t, x + (PAGE_W - font.getStringWidth(t)) / 2, y + h / 2 - 4, GRIS);
		}
		return y + h + 4;
	}

	private int craft(MatrixStack ms, String id, int x, int y, int mx, int my) {
		ItemStack cible = GuideData.pile(id);
		IRecipe<?> recette = trouverRecette(cible);
		int tour = (int) ((minecraft.world != null ? minecraft.world.getGameTime() : 0) / 30);
		if (recette == null) {
			objet(ms, cible, x, y, mx, my);
			font.drawString(ms, "Pas de recette", x + 20, y + 4, GRIS);
			return y + 20;
		}
		List<Ingredient> ing = recette.getIngredients();
		if (recette instanceof AbstractCookingRecipe) {
			// four : ingredient -> resultat
			caseVide(ms, x + 10, y + 10);
			objet(ms, cycle(ing.isEmpty() ? null : ing.get(0), tour), x + 10, y + 10, mx, my);
			font.drawString(ms, "Four", x + 6, y, GRIS);
			fleche(ms, x + 36, y + 13);
			caseVide(ms, x + 66, y + 10);
			objet(ms, recette.getRecipeOutput(), x + 66, y + 10, mx, my);
			return y + 34;
		}
		int lw = 3;
		if (recette instanceof ShapedRecipe)
			lw = ((ShapedRecipe) recette).getRecipeWidth();
		x += 15;
		for (int i = 0; i < 9; i++)
			caseVide(ms, x + (i % 3) * 19, y + 2 + (i / 3) * 19);
		for (int i = 0; i < ing.size(); i++) {
			int col = (recette instanceof ShapedRecipe) ? i % lw : i % 3;
			int lig = (recette instanceof ShapedRecipe) ? i / lw : i / 3;
			objet(ms, cycle(ing.get(i), tour), x + col * 19, y + 2 + lig * 19, mx, my);
		}
		fleche(ms, x + 65, y + 25);
		L.caseMetal(ms, x + 94, y + 16, 26, 0xFFFFFFFF);
		objet(ms, recette.getRecipeOutput(), x + 99, y + 21, mx, my);
		return y + 62;
	}

	private ItemStack cycle(Ingredient ing, int tour) {
		if (ing == null)
			return ItemStack.EMPTY;
		ItemStack[] s = ing.getMatchingStacks();
		if (s.length == 0)
			return ItemStack.EMPTY;
		return s[Math.abs(tour) % s.length];
	}

	private void caseVide(MatrixStack ms, int x, int y) {
		L.caseMetal(ms, x - 1, y - 1, 18, 0xFFFFFFFF);
	}

	private void fleche(MatrixStack ms, int x, int y) {
		AbstractGui.fill(ms, x, y + 2, x + 14, y + 6, 0xFF786E64);
		for (int i = 0; i < 5; i++)
			AbstractGui.fill(ms, x + 14 + i, y - 2 + i, x + 15 + i, y + 10 - i, 0xFF786E64);
	}

	private final Map<String, IRecipe<?>> recettes = new HashMap<>();

	private IRecipe<?> trouverRecette(ItemStack cible) {
		if (cible.isEmpty() || minecraft.world == null)
			return null;
		String cle = String.valueOf(cible.getItem().getRegistryName());
		if (recettes.containsKey(cle))
			return recettes.get(cle);
		IRecipe<?> trouve = null;
		for (IRecipe<?> r : minecraft.world.getRecipeManager().getRecipes()) {
			ItemStack out = r.getRecipeOutput();
			if (out.isEmpty() || out.getItem() != cible.getItem())
				continue;
			if (!(r instanceof AbstractCookingRecipe)) {
				trouve = r;
				break; // on prefere l'etabli
			}
			if (trouve == null)
				trouve = r;
		}
		recettes.put(cle, trouve);
		return trouve;
	}

	// ---------------------------------------------------------------- souris et clavier

	/** L'objet sous la souris, pour le guide des crafts (touches R et U). Rien là où on tape une recherche. */
	public ItemStack objetSurvole() {
		return chapitre == ACCUEIL || chapitre == RECHERCHE ? ItemStack.EMPTY : survolObjet;
	}

	@Override
	public boolean mouseClicked(double mx, double my, int bouton) {
		mx /= k;
		my /= k;
		if (bouton == 1) {
			retour();
			return true;
		}
		for (Zone z : new ArrayList<>(zones)) {
			if (z.dedans(mx, my)) {
				z.action.faire();
				return true;
			}
		}
		return super.mouseClicked(mx, my, bouton);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double delta) {
		int sens = delta < 0 ? 1 : -1;
		mx /= k;
		// sur les onglets : ils defilent ; sur le livre : on tourne les pages de la vue ouverte
		if (mx < left)
			premierGauche = cadrer(premierGauche + sens, -1, nbGauche());
		else if (mx > left + Livre.W)
			premierDroite = cadrer(premierDroite + sens, -1, chapitresADroite()[1]);
		else if (sens > 0 ? page + 2 < total() : page > 0)
			aller(chapitre, page + 2 * sens, false);
		return true;
	}

	@Override
	public boolean charTyped(char c, int mod) {
		if ((chapitre == ACCUEIL || chapitre == RECHERCHE) && c >= ' ' && c != '§' && recherche.length() < 40) {
			if (chapitre == ACCUEIL) {
				recherche = "";
				aller(RECHERCHE, 0, true);
			}
			recherche += c;
			chercher();
			return true;
		}
		return super.charTyped(c, mod);
	}

	@Override
	public boolean keyPressed(int key, int scan, int mod) {
		if (data.chapitres.isEmpty())
			return super.keyPressed(key, scan, mod);
		if (key == 70 && Screen.hasControlDown()) { // Ctrl + F
			aller(RECHERCHE, 0, true);
			return true;
		}
		if (key == 262 || key == 267) { // fleche droite, page suivante
			feuilleter(1);
			return true;
		}
		if (key == 263 || key == 266) { // fleche gauche, page precedente
			feuilleter(-1);
			return true;
		}
		if (key == 268) { // debut
			aller(ACCUEIL, 0, true);
			return true;
		}
		if (key == 259) { // retour arriere : efface une lettre, ou revient en arriere
			if (chapitre == RECHERCHE && !recherche.isEmpty()) {
				recherche = recherche.substring(0, recherche.length() - 1);
				chercher();
			} else
				retour();
			return true;
		}
		if ((key == 257 || key == 335) && chapitre == RECHERCHE && !trouves.isEmpty()) { // entree : le premier resultat
			aller(trouves.get(0).chapitre, trouves.get(0).page, true);
			return true;
		}
		return super.keyPressed(key, scan, mod);
	}
}
