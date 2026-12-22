package net.mcreator.lemopemod.guide;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.resources.IResource;
import net.minecraft.item.crafting.ShapedRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.AbstractCookingRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.texture.NativeImage;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.Minecraft;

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
 * L'ecran du Guide de Lemope : un livre ouvert sur deux pages, avec un onglet par univers.
 * Tout le contenu vient des fichiers JSON (voir GuideData).
 */
@OnlyIn(Dist.CLIENT)
public class GuideScreen extends Screen {
	// Taille du livre (en pixels de l'interface)
	private static final int W = 300, H = 190;
	private static final int PAGE_W = 122;
	private static final int ENCRE = 0xFF3C281E, TITRE = 0xFF82202A, GRIS = 0xFF7A6A5A, LIEN = 0xFF2A4A8A;
	private static final int PAPIER = 0xFFECDEBA, COUVERTURE = 0xFF4A261E, CASE = 0xFF8B8B8B, CASE_BORD = 0xFF373737;

	// On garde la position du lecteur quand il referme le livre
	// (une position et un cache par livre : le guide de Lemope, le livre de cuisine...)
	private static final Map<String, int[]> positions = new HashMap<>();
	private static final Map<String, GuideData> caches = new HashMap<>();

	private final GuideData data;
	private int chapitre, page; // page = premiere page (gauche) de la double page
	private final Deque<int[]> historique = new ArrayDeque<>();

	private int left, top;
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
		if (d == null || Screen.hasShiftDown()) {
			d = GuideData.charger(livre);
			caches.put(livre, d);
		}
		Minecraft.getInstance().displayGuiScreen(new GuideScreen(d, livre, titre));
	}

	private final String livre;

	public GuideScreen(GuideData data, String livre, String titre) {
		super(new StringTextComponent(titre));
		this.data = data;
		this.livre = livre;
		int[] pos = positions.get(livre);
		this.chapitre = pos == null ? 0 : Math.min(pos[0], Math.max(0, data.chapitres.size() - 1));
		this.page = pos == null ? 0 : pos[1];
		corrigerPage();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		super.init();
		left = (width - W) / 2 - 8;
		top = (height - H) / 2;
	}

	private void corrigerPage() {
		if (data.chapitres.isEmpty()) {
			page = 0;
			return;
		}
		int n = data.chapitres.get(chapitre).pages.size();
		if (page >= n)
			page = Math.max(0, (n - 1) / 2 * 2);
		if (page < 0)
			page = 0;
		page = page / 2 * 2;
		positions.put(livre, new int[]{chapitre, page});
	}

	private void aller(int c, int p, boolean memoriser) {
		if (memoriser)
			historique.push(new int[]{chapitre, page});
		chapitre = c;
		page = p;
		corrigerPage();
	}

	private void retour() {
		if (!historique.isEmpty()) {
			int[] h = historique.pop();
			chapitre = h[0];
			page = h[1];
			corrigerPage();
		}
	}

	// ---------------------------------------------------------------- dessin

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		zones.clear();
		survolObjet = ItemStack.EMPTY;
		survolTexte = null;

		dessinerOnglets(ms, mx, my);
		// couverture et papier
		AbstractGui.fill(ms, left, top, left + W, top + H, COUVERTURE);
		AbstractGui.fill(ms, left + 6, top + 5, left + W / 2 - 1, top + H - 5, PAPIER);
		AbstractGui.fill(ms, left + W / 2 + 1, top + 5, left + W - 6, top + H - 5, PAPIER);
		AbstractGui.fill(ms, left + W / 2 - 1, top + 5, left + W / 2 + 1, top + H - 5, 0xFF9A7850);

		if (data.chapitres.isEmpty()) {
			font.drawString(ms, "Livre vide : guide/" + livre + ".json introuvable.", left + 14, top + 14, TITRE);
			super.render(ms, mx, my, pt);
			return;
		}
		GuideData.Chapitre c = data.chapitres.get(chapitre);
		// petit ruban de couleur du chapitre
		AbstractGui.fill(ms, left + 14, top + 5, left + 20, top + 18, c.couleur);

		int x1 = left + 14, x2 = left + W / 2 + 9, y = top + 12;
		if (page < c.pages.size())
			dessinerPage(ms, c, c.pages.get(page), x1, y, mx, my);
		if (page + 1 < c.pages.size())
			dessinerPage(ms, c, c.pages.get(page + 1), x2, y, mx, my);

		// navigation
		int total = c.pages.size();
		String num = (page + 1) + "-" + Math.min(page + 2, total) + " / " + total;
		font.drawString(ms, num, left + W / 2 - font.getStringWidth(num) / 2, top + H - 16, GRIS);
		if (page > 0)
			bouton(ms, "<", left + 16, top + H - 17, mx, my, () -> aller(chapitre, page - 2, false));
		else if (chapitre > 0)
			bouton(ms, "<", left + 16, top + H - 17, mx, my, () -> aller(chapitre - 1, 1000, false));
		if (page + 2 < total)
			bouton(ms, ">", left + W - 22, top + H - 17, mx, my, () -> aller(chapitre, page + 2, false));
		else if (chapitre + 1 < data.chapitres.size())
			bouton(ms, ">", left + W - 22, top + H - 17, mx, my, () -> aller(chapitre + 1, 0, false));
		if (!historique.isEmpty())
			bouton(ms, "Retour", left + 30, top + H - 17, mx, my, this::retour);

		super.render(ms, mx, my, pt);

		if (!survolObjet.isEmpty())
			renderTooltip(ms, survolObjet, mx, my);
		else if (survolTexte != null)
			renderTooltip(ms, new StringTextComponent(survolTexte), mx, my);
	}

	private void bouton(MatrixStack ms, String t, int x, int y, int mx, int my, Action a) {
		int w = font.getStringWidth(t);
		boolean dessus = mx >= x - 2 && my >= y - 2 && mx < x + w + 2 && my < y + 10;
		font.drawString(ms, t, x, y, dessus ? TITRE : GRIS);
		zones.add(new Zone(x - 2, y - 2, w + 4, 12, a));
	}

	private void dessinerOnglets(MatrixStack ms, int mx, int my) {
		int n = data.chapitres.size();
		if (n == 0)
			return;
		int h = Math.min(20, (H - 10) / n);
		for (int i = 0; i < n; i++) {
			GuideData.Chapitre c = data.chapitres.get(i);
			int x = left + W - 4, y = top + 6 + i * h;
			int larg = (i == chapitre) ? 26 : 20;
			AbstractGui.fill(ms, x, y, x + larg, y + h - 2, c.couleur);
			AbstractGui.fill(ms, x + larg - 1, y, x + larg, y + h - 2, 0x40000000);
			ItemStack ic = GuideData.pile(c.icone);
			if (!ic.isEmpty() && h >= 16) {
				itemRenderer.renderItemAndEffectIntoGUI(ic, x + larg - 19, y + (h - 2 - 16) / 2);
			}
			final int ci = i;
			Zone z = new Zone(x, y, larg, h - 2, () -> aller(ci, 0, true));
			zones.add(z);
			if (z.dedans(mx, my))
				survolTexte = c.titre;
		}
	}

	private void dessinerPage(MatrixStack ms, GuideData.Chapitre c, GuideData.Page p, int x, int y, int mx, int my) {
		int bas = top + H - 22;
		if (p.titre != null) {
			for (String l : couper(p.titre, PAGE_W)) {
				font.drawString(ms, l, x, y, TITRE);
				y += 10;
			}
			AbstractGui.fill(ms, x, y, x + PAGE_W, y + 1, 0x60823020);
			y += 5;
		}
		y = texte(ms, p.texte, x, y, bas);
		if (p.sommaire)
			y = sommaire(ms, x, y, mx, my);
		if (!p.sousmenu.isEmpty())
			y = sousMenu(ms, p.sousmenu, x, y, mx, my);
		if (p.mob != null)
			y = mob(ms, p, x, y, mx, my);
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
			y = butin(ms, p.butin, x, y + 2, bas, mx, my);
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
			AbstractGui.fill(ms, x, y, x + PAGE_W, y + 13, dessus ? 0x30000000 : 0x14000000);
			font.drawString(ms, "> " + en.titre, x + 4, y + 3, dessus ? TITRE : ENCRE);
			final int cible = en.vers;
			final int ch = chapitre;
			zones.add(new Zone(x, y, PAGE_W, 14, () -> aller(ch, cible, true)));
			y += 15;
		}
		return y + 2;
	}

	/** Hauteur d'une ligne du sommaire : 14 jusqu'a 11 chapitres, puis 12, 11, et au-dela de 13 de quoi tenir dans la page (9 au moins). */
	static int pasSommaire(int n) {
		if (n <= 11)
			return 14;
		if (n == 12)
			return 12;
		if (n == 13)
			return 11;
		return Math.max(8, Math.min(11, 138 / (n - 1)));
	}

	private int sommaire(MatrixStack ms, int x, int y, int mx, int my) {
		// plus il y a de chapitres, plus les lignes sont serrees (icones reduites) pour que tout tienne dans la page
		int pas = pasSommaire(data.chapitres.size());
		for (int i = 0; i < data.chapitres.size(); i++) {
			GuideData.Chapitre c = data.chapitres.get(i);
			if (i == chapitre)
				continue;
			if (pas < 14) {
				RenderSystem.pushMatrix();
				RenderSystem.translatef(x + 2, y, 0);
				float e = pas >= 11 ? 0.75F : pas >= 9 ? 0.6F : 0.5F;
				RenderSystem.scalef(e, e, 1F);
				itemRenderer.renderItemAndEffectIntoGUI(GuideData.pile(c.icone), 0, 0);
				RenderSystem.popMatrix();
			} else
				objet(ms, GuideData.pile(c.icone), x, y, -1, -1);
			boolean dessus = mx >= x && my >= y && mx < x + PAGE_W && my < y + pas;
			font.drawString(ms, c.titre, x + 20, y + pas / 2 - 3, dessus ? TITRE : ENCRE);
			final int ci = i;
			zones.add(new Zone(x, y, PAGE_W, pas, () -> aller(ci, 0, true)));
			y += pas;
		}
		return y + 2;
	}

	private int mob(MatrixStack ms, GuideData.Page p, int x, int y, int mx, int my) {
		int boite = 64;
		AbstractGui.fill(ms, x, y, x + PAGE_W, y + boite, 0x20000000);
		mobDans(p.mob, p.tailleMob, x, y, PAGE_W, boite, mx, my);
		return y + boite + 4;
	}

	/** Galerie : plusieurs creatures cote a cote, deux par ligne. */
	private int galerie(MatrixStack ms, List<String> ids, float taille, int x, int y, int mx, int my) {
		int cw = PAGE_W / 2 - 2, ch = 62;
		for (int i = 0; i < ids.size(); i++) {
			int cx = x + (i % 2) * (cw + 4), cy = y + (i / 2) * (ch + 3);
			AbstractGui.fill(ms, cx, cy, cx + cw, cy + ch, 0x20000000);
			mobDans(ids.get(i), taille, cx, cy, cw, ch, mx, my);
		}
		return y + ((ids.size() + 1) / 2) * (ch + 3) + 2;
	}

	private void mobDans(String id, float echelle, int x, int y, int w, int boite, int mx, int my) {
		LivingEntity e = mobs.get(id);
		if (e == null && !mobs.containsKey(id)) {
			try {
				EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(id));
				Entity ent = type == null ? null : type.create(minecraft.world);
				e = ent instanceof LivingEntity ? (LivingEntity) ent : null;
			} catch (Throwable t) {
				Lemopemodv2Mod.LOGGER.warn("Guide : impossible d'afficher " + id, t);
			}
			mobs.put(id, e);
		}
		if (e != null) {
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
			if (mx >= x && my >= y && mx < x + w && my < y + boite)
				survolTexte = e.getDisplayName().getString();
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
			AbstractGui.fill(ms, ix - 1, y - 1, ix + w + 1, y + h + 1, 0xFF5A4030);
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
		for (int i = 0; i < 9; i++) {
			int cx = x + (i % 3) * 18, cy = y + (i / 3) * 18;
			caseVide(ms, cx, cy);
		}
		for (int i = 0; i < ing.size(); i++) {
			int col = (recette instanceof ShapedRecipe) ? i % lw : i % 3;
			int lig = (recette instanceof ShapedRecipe) ? i / lw : i / 3;
			objet(ms, cycle(ing.get(i), tour), x + col * 18, y + lig * 18, mx, my);
		}
		fleche(ms, x + 60, y + 22);
		caseVide(ms, x + 90, y + 18);
		objet(ms, recette.getRecipeOutput(), x + 90, y + 18, mx, my);
		return y + 58;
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
		AbstractGui.fill(ms, x - 1, y - 1, x + 17, y + 17, CASE_BORD);
		AbstractGui.fill(ms, x, y, x + 16, y + 16, CASE);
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

	@Override
	public boolean mouseClicked(double mx, double my, int bouton) {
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
		if (data.chapitres.isEmpty())
			return false;
		int total = data.chapitres.get(chapitre).pages.size();
		if (delta < 0 && page + 2 < total)
			aller(chapitre, page + 2, false);
		else if (delta > 0 && page > 0)
			aller(chapitre, page - 2, false);
		return true;
	}

	@Override
	public boolean keyPressed(int key, int scan, int mod) {
		if (data.chapitres.isEmpty())
			return super.keyPressed(key, scan, mod);
		int total = data.chapitres.get(chapitre).pages.size();
		if (key == 262 && page + 2 < total) { // fleche droite
			aller(chapitre, page + 2, false);
			return true;
		}
		if (key == 263 && page > 0) { // fleche gauche
			aller(chapitre, page - 2, false);
			return true;
		}
		if (key == 259) { // retour arriere
			retour();
			return true;
		}
		return super.keyPressed(key, scan, mod);
	}
}
