package net.mcreator.lemopemod.crafts.client;

import org.lwjgl.opengl.GL11;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.client.gui.GuiUtils;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.Util;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.NonNullList;
import net.minecraft.item.crafting.ShapedRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.inventory.container.WorkbenchContainer;
import net.minecraft.inventory.container.RecipeBookContainer;
import net.minecraft.inventory.container.PlayerContainer;
import net.minecraft.inventory.container.Container;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.utilitaires.EtabliMenu;
import net.mcreator.lemopemod.Lemopemodv2Mod;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.itemgroup.Onglet;
import net.mcreator.lemopemod.crafts.Textes;
import net.mcreator.lemopemod.crafts.Source;
import net.mcreator.lemopemod.crafts.Lieu;
import net.mcreator.lemopemod.crafts.Fiche;
import net.mcreator.lemopemod.crafts.Catalogue;

import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.HashMap;
import java.util.Deque;
import java.util.Collection;
import java.util.ArrayList;
import java.util.ArrayDeque;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Le guide des crafts (dans l'esprit de NotEnoughItems) : à gauche tous les objets, avec une recherche et des rayons ; à droite l'objet
 * choisi, avec « Obtenir » (crafts, machines, marchands, butins), « Utiliser » et, pour une machine, son mode d'emploi.
 * Sans objet choisi : les petits tutos et la liste des machines.
 */
@OnlyIn(Dist.CLIENT)
public class CraftsScreen extends Screen {
	private static final Theme T = Theme.ALCHIMIE;
	private static final int C = 18, VERT = 0xFF5FBF4A, OBTENIR = 0, UTILISER = 1, EMPLOI = 2;

	/** Ce que montre la page de droite : un objet, un lieu, un tuto, ou l'accueil (rien). */
	private static final class Vue {
		Item objet;
		Lieu lieu;
		int tuto = -1, onglet, defile;
	}

	/** Un rayon de la liste de gauche. */
	private static final class Rayon {
		final String nom;
		final ItemStack icone;
		final List<ItemStack> objets;

		Rayon(String nom, ItemStack icone, List<ItemStack> objets) {
			this.nom = nom;
			this.icone = icone;
			this.objets = objets;
		}
	}

	/** Un morceau de la page de droite, empilé sous le précédent. */
	private abstract static class Bloc {
		final int h;

		Bloc(int h) {
			this.h = h;
		}

		abstract void dessiner(MatrixStack ms, int x, int y, int mx, int my);
	}

	private static final class Zone {
		final int x, y, w, h;
		final ItemStack pile;
		final Runnable action;
		final String bulle;

		Zone(int x, int y, int w, int h, ItemStack pile, Runnable action, String bulle) {
			this.x = x;
			this.y = y;
			this.w = w;
			this.h = h;
			this.pile = pile;
			this.action = action;
			this.bulle = bulle;
		}

		boolean dedans(double mx, double my) {
			return mx >= x && my >= y && mx < x + w && my < y + h;
		}
	}

	// gardés d'une ouverture à l'autre
	private static Vue vue = new Vue();
	private static final Deque<Vue> avant = new ArrayDeque<>();
	private static int rayon, page;
	private static String recherche = "";
	private static final Map<Item, String> noms = new HashMap<>();

	private final Screen parent;
	private final long ouvert = Util.milliTime();
	private Catalogue cat;
	private final List<Rayon> rayons = new ArrayList<>();
	private List<ItemStack> liste = new ArrayList<>();
	private final List<ItemStack> sac = new ArrayList<>();
	private final List<Bloc> blocs = new ArrayList<>();
	private final List<Zone> zones = new ArrayList<>();
	private boolean ecrit, choixRayon, dansPage;
	private long raccourci;
	private int x0, y0, w0, h0, cols, lignes, gx, gy, px, pw, hautPage, basPage, hauteur;

	public CraftsScreen(Screen parent) {
		super(new StringTextComponent("Guide des crafts"));
		this.parent = parent;
	}

	/** Ouvre le guide là où on l'avait laissé. */
	public static void ouvrir(Screen parent) {
		Minecraft.getInstance().displayGuiScreen(new CraftsScreen(parent));
	}

	/** Ouvre le guide sur ce qu'on peut fabriquer tout de suite. */
	public static void ouvrirFaisable(Screen parent) {
		rayon = 1;
		page = 0;
		recherche = "";
		ouvrir(parent);
	}

	/** Ouvre le guide sur un objet : comment l'obtenir, ou à quoi il sert. */
	public static void ouvrir(Screen parent, Item objet, boolean utiliser) {
		Vue v = new Vue();
		v.objet = objet;
		v.onglet = utiliser ? UTILISER : OBTENIR;
		changer(v);
		ouvrir(parent);
	}

	/** Ouvre le guide sur une machine : son mode d'emploi et tout ce qu'elle fait. */
	public static void ouvrir(Screen parent, Lieu lieu) {
		Vue v = new Vue();
		v.lieu = lieu;
		changer(v);
		ouvrir(parent);
	}

	/** Prépare une recherche ou un tuto avant d'ouvrir (essai visuel). */
	public static void preparer(String texte, int tuto) {
		recherche = texte;
		page = 0;
		Vue v = new Vue();
		v.tuto = tuto;
		changer(v);
	}

	/** Les objets de la liste dont le guide ne dit rien (essai visuel). */
	public static List<String> sansSource() {
		CraftsScreen e = (CraftsScreen) Minecraft.getInstance().currentScreen;
		List<String> l = new ArrayList<>();
		for (ItemStack s : e.rayons.get(0).objets) {
			Item i = s.getItem();
			if (e.cat.obtenir(i).isEmpty() && e.cat.sources(i).isEmpty() && Textes.lire().obtenir(i) == null)
				l.add(i.getRegistryName().getPath());
		}
		return l;
	}

	private static void changer(Vue v) {
		avant.push(vue);
		while (avant.size() > 60)
			avant.removeLast();
		vue = v;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void closeScreen() {
		minecraft.displayGuiScreen(parent);
	}

	// ---------------------------------------------------------------- préparation

	@Override
	protected void init() {
		super.init();
		w0 = Math.min(440, width - 20);
		h0 = Math.min(252, height - 28);
		x0 = (width - w0) / 2;
		y0 = (height - h0) / 2 + 5;
		cols = Math.max(5, (int) (w0 * 0.42F) / C);
		gx = x0 + 9;
		gy = y0 + 46;
		lignes = Math.max(3, (h0 - 46 - 22) / C);
		px = gx + cols * C + 9;
		pw = x0 + w0 - 13 - px;
		basPage = y0 + h0 - 8;
		if (cat == null && minecraft.world != null) {
			cat = Catalogue.de(minecraft.world);
			for (ItemStack s : minecraft.player.inventory.mainInventory)
				if (!s.isEmpty())
					sac.add(s);
			// l'etabli relie compte aussi ce qu'il y a dans les coffres autour
			if (parent instanceof ContainerScreen && ((ContainerScreen<?>) parent).getContainer() instanceof EtabliMenu)
				sac.addAll(((EtabliMenu) ((ContainerScreen<?>) parent).getContainer()).proches);
			preparerRayons();
		}
		rayon = Math.min(rayon, rayons.size() - 1);
		lister();
		mettreEnPage();
	}

	private boolean relie() {
		return parent instanceof ContainerScreen && ((ContainerScreen<?>) parent).getContainer() instanceof EtabliMenu
				&& ((EtabliMenu) ((ContainerScreen<?>) parent).getContainer()).relie;
	}

	private void preparerRayons() {
		Textes textes = Textes.lire();
		Set<Item> vus = new LinkedHashSet<>();
		List<Rayon> parOnglet = new ArrayList<>();
		for (ItemGroup g : ItemGroup.GROUPS) {
			if (!(g instanceof Onglet) || "lemope_boss".equals(g.getPath()))
				continue;
			NonNullList<ItemStack> tout = NonNullList.create();
			g.fill(tout);
			List<ItemStack> l = new ArrayList<>();
			for (ItemStack s : tout)
				if (!textes.cache(s.getItem()) && vus.add(s.getItem()))
					l.add(new ItemStack(s.getItem()));
			if (!l.isEmpty())
				parOnglet.add(new Rayon(I18n.format("itemGroup." + g.getPath()), g.createIcon(), l));
		}
		List<ItemStack> mod = new ArrayList<>(), autres = new ArrayList<>(), machines = new ArrayList<>();
		for (Item i : vus)
			mod.add(new ItemStack(i));
		for (Item i : ForgeRegistries.ITEMS)
			if (!Catalogue.duMod(i) && i.getGroup() != null)
				autres.add(new ItemStack(i));
		for (Lieu l : Lieu.values())
			if (!l.marchand() && l != Lieu.CULTURE)
				machines.add(l.icone());
		Set<Item> faisables = new LinkedHashSet<>();
		for (int tour = 0; tour < 2; tour++) // les objets du mod d'abord
			for (Fiche f : cat.fiches) {
				Item i = f.sorties.get(0).getItem();
				if (Catalogue.duMod(i) == (tour == 0) && !faisables.contains(i) && f.faisable(sac))
					faisables.add(i);
			}
		rayons.add(new Rayon("Tout le mod", Lieu.pile("guide_lemope", 1), mod));
		rayons.add(new Rayon(relie() ? "Faisable (sac et coffres)" : "Faisable avec mon sac", Lieu.ETABLI.icone(), piles(faisables)));
		rayons.add(new Rayon("Machines et ateliers", Lieu.ATELIER.icone(), machines));
		rayons.addAll(parOnglet);
		rayons.add(new Rayon("Minecraft", Lieu.pile("minecraft:grass_block", 1), autres));
	}

	private static List<ItemStack> piles(Collection<Item> objets) {
		List<ItemStack> l = new ArrayList<>();
		for (Item i : objets)
			l.add(new ItemStack(i));
		return l;
	}

	/** Sans accents ni majuscules, pour la recherche. */
	private static String simple(String s) {
		return java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").replace("œ", "oe").replace("Œ", "oe")
				.toLowerCase(java.util.Locale.ROOT);
	}

	private void lister() {
		if (rayons.isEmpty())
			return;
		String[] mots = simple(recherche.trim()).split(" +");
		if (recherche.trim().isEmpty())
			liste = rayons.get(rayon).objets;
		else {
			// une recherche regarde partout : le mod d'abord, puis Minecraft
			liste = new ArrayList<>();
			for (Rayon r : new Rayon[]{rayons.get(0), rayons.get(rayons.size() - 1)})
				for (ItemStack s : r.objets) {
					String nom = noms.computeIfAbsent(s.getItem(), i -> simple(new ItemStack(i).getDisplayName().getString()));
					boolean ok = true;
					for (String m : mots)
						ok &= nom.contains(m);
					if (ok)
						liste.add(s);
				}
		}
		page = Math.max(0, Math.min(page, pages() - 1));
	}

	private int pages() {
		return Math.max(1, (liste.size() + cols * lignes - 1) / (cols * lignes));
	}

	private void aller(Vue v) {
		changer(v);
		clic();
		mettreEnPage();
	}

	private void aller(Item i, int onglet) {
		if (vue.objet == i && vue.onglet == onglet)
			return;
		Vue v = new Vue();
		v.objet = i;
		v.onglet = onglet;
		aller(v);
	}

	private void aller(Lieu l) {
		Vue v = new Vue();
		v.lieu = l;
		aller(v);
	}

	private void retour() {
		if (avant.isEmpty())
			return;
		vue = avant.pop();
		clic();
		mettreEnPage();
	}

	private void clic() {
		minecraft.getSoundHandler().play(SimpleSound.master(SoundEvents.UI_BUTTON_CLICK, 1F));
	}

	// ---------------------------------------------------------------- page de droite

	private void mettreEnPage() {
		blocs.clear();
		if (cat == null)
			return;
		hautPage = y0 + 14 + (vue.objet != null ? 42 : 24);
		if (vue.objet != null) {
			if (vue.onglet == EMPLOI && Lieu.de(vue.objet) == null)
				vue.onglet = OBTENIR;
			if (vue.onglet == EMPLOI)
				emploi(Lieu.de(vue.objet));
			else if (vue.onglet == UTILISER)
				utiliser(vue.objet);
			else
				obtenir(vue.objet);
		} else if (vue.lieu != null)
			emploi(vue.lieu);
		else if (vue.tuto >= 0 && vue.tuto < Textes.lire().parcours.size()) {
			Textes.Tuto t = Textes.lire().parcours.get(vue.tuto);
			if (!t.resume.isEmpty())
				texte(t.resume);
			etapes(t);
		} else
			accueil();
		hauteur = 0;
		for (Bloc b : blocs)
			hauteur += b.h;
		vue.defile = Math.max(0, Math.min(vue.defile, defileMax()));
	}

	private int defileMax() {
		return Math.max(0, hauteur - (basPage - hautPage));
	}

	private void obtenir(Item i) {
		String conseil = Textes.lire().obtenir(i);
		if (conseil != null)
			texte(conseil);
		for (Fiche f : cat.obtenir(i))
			fiche(f);
		for (Source s : cat.sources(i))
			source(s);
		if (blocs.isEmpty())
			texte("Pas de craft connu. Cet objet se trouve dans le monde, ou n'existe qu'en mode créatif.");
	}

	private void utiliser(Item i) {
		String conseil = Textes.lire().utiliser(i);
		if (conseil != null)
			texte(conseil);
		for (Fiche f : cat.utiliser(i))
			fiche(f);
		if (blocs.isEmpty())
			texte("Il n'entre dans aucun craft.");
	}

	private void emploi(Lieu l) {
		Textes.Tuto t = Textes.lire().machines.get(l.id());
		if (t != null) {
			if (!t.resume.isEmpty())
				texte(t.resume);
			etapes(t);
		}
		List<Fiche> faites = cat.chez(l);
		if (!faites.isEmpty())
			titre(l.marchand() ? "Ses échanges (" + faites.size() + ")" : "Ce qu'on y fait (" + faites.size() + ")", Decor.Icone.ROUAGE);
		for (Fiche f : faites)
			fiche(f);
	}

	private void accueil() {
		texte("Clique sur un objet de la liste : tu verras comment l'obtenir et à quoi il sert.");
		texte("Dans ton inventaire, pose la souris sur un objet : " + CraftsTouches.nom(CraftsTouches.obtenir) + " montre comment l'obtenir, "
				+ CraftsTouches.nom(CraftsTouches.utiliser) + " à quoi il sert.");
		titre("Petits tutos", Decor.Icone.ETOILE);
		List<Textes.Tuto> l = Textes.lire().parcours;
		for (int i = 0; i < l.size(); i++) {
			final int n = i;
			ligne(Lieu.pile(l.get(i).icone, 1), l.get(i).titre, () -> {
				Vue v = new Vue();
				v.tuto = n;
				aller(v);
			});
		}
		titre("Machines et ateliers", Decor.Icone.ROUAGE);
		for (Lieu x : Lieu.values())
			if (!x.marchand())
				ligne(x.icone(), x.nom, () -> aller(x));
		titre("Marchands", Decor.Icone.SAC);
		for (Lieu x : Lieu.values())
			if (x.marchand())
				ligne(x.icone(), x.nom, () -> aller(x));
	}

	private void titre(String s, Decor.Icone ic) {
		blocs.add(new Bloc(18) {
			@Override
			void dessiner(MatrixStack ms, int x, int y, int mx, int my) {
				Decor.rubrique(ms, font, ic, s, x + 1, y + 6, pw - 4, T.accent);
			}
		});
	}

	private void texte(String s) {
		List<String> l = LemopeUI.wrap(font, s, pw - 14);
		blocs.add(new Bloc(l.size() * 10 + 11) {
			@Override
			void dessiner(MatrixStack ms, int x, int y, int mx, int my) {
				Decor.encart(ms, x, y, pw, h - 3, T);
				for (int i = 0; i < l.size(); i++)
					LemopeUI.text(ms, font, l.get(i), x + 7, y + 5 + i * 10, T.text);
			}
		});
	}

	/** Une ligne de menu : une image, un nom, on clique dessus. */
	private void ligne(ItemStack icone, String nom, Runnable action) {
		blocs.add(new Bloc(21) {
			@Override
			void dessiner(MatrixStack ms, int x, int y, int mx, int my) {
				boolean dessus = sous(mx, my, x, y, pw, 20);
				LemopeUI.carte(ms, x, y, pw, 20, dessus ? T.accent : T.slotEdge, T);
				itemRenderer.renderItemAndEffectIntoGUI(icone, x + 4, y + 2);
				LemopeUI.text(ms, font, LemopeUI.couper(font, nom, pw - 40), x + 25, y + 6, dessus ? T.accent : T.text);
				Decor.icone(ms, Decor.Icone.DROITE, x + pw - 13, y + 6, 8, dessus ? T.accent : T.muted);
				zone(x, y, pw, 20, ItemStack.EMPTY, action, null);
			}
		});
	}

	private void etapes(Textes.Tuto t) {
		for (int i = 0; i < t.etapes.size(); i++) {
			Textes.Etape e = t.etapes.get(i);
			ItemStack s = Lieu.pile(e.objet, 1);
			List<String> l = LemopeUI.wrap(font, (i + 1) + ". " + e.texte, pw - 34);
			blocs.add(new Bloc(Math.max(23, l.size() * 10 + 9)) {
				@Override
				void dessiner(MatrixStack ms, int x, int y, int mx, int my) {
					LemopeUI.carte(ms, x, y, pw, h - 2, T.slotEdge, T);
					objet(ms, s, x + 5, y + (h - 2 - 18) / 2, mx, my, false);
					for (int k = 0; k < l.size(); k++)
						LemopeUI.text(ms, font, l.get(k), x + 28, y + (h - 1 - l.size() * 10) / 2 + k * 10, T.text);
				}
			});
		}
	}

	private void source(Source s) {
		List<String> l = LemopeUI.wrap(font, s.texte, pw - 34);
		blocs.add(new Bloc(Math.max(23, l.size() * 10 + 18)) {
			@Override
			void dessiner(MatrixStack ms, int x, int y, int mx, int my) {
				LemopeUI.carte(ms, x, y, pw, h - 2, T.slotEdge, T);
				itemRenderer.renderItemAndEffectIntoGUI(s.icone, x + 6, y + (h - 18) / 2);
				LemopeUI.text(ms, font, LemopeUI.couper(font, s.titre, pw - 34), x + 28, y + 4, T.accent);
				for (int k = 0; k < l.size(); k++)
					LemopeUI.text(ms, font, l.get(k), x + 28, y + 14 + k * 10, T.text);
			}
		});
	}

	/** Une fiche de craft : le lieu, les ingrédients, la flèche, le résultat, et le bouton « Placer » si on vient d'un établi. */
	private void fiche(Fiche f) {
		boolean grille = f.recette instanceof ShapedRecipe;
		int c = grille ? 3 : f.colonnes(), l = grille ? 3 : f.lignes();
		String note = f.lieu == Lieu.ETABLI && !grille && f.entrees.size() > 1 ? "Dans n'importe quel ordre. " + f.note : f.note;
		List<String> notes = note.trim().isEmpty() ? new ArrayList<>() : LemopeUI.wrap(font, note.trim(), (int) ((pw - 12) / 0.75F));
		boolean placer = placable(f);
		blocs.add(new Bloc(20 + l * C + 4 + notes.size() * 8 + (notes.isEmpty() ? 0 : 2) + 4) {
			@Override
			void dessiner(MatrixStack ms, int x, int y, int mx, int my) {
				boolean dessus = sous(mx, my, x, y, pw, 19);
				LemopeUI.carte(ms, x, y, pw, h - 3, dessus ? T.accent : T.frameDark, T);
				itemRenderer.renderItemAndEffectIntoGUI(f.lieu.icone(), x + 3, y + 2);
				LemopeUI.text(ms, font, LemopeUI.couper(font, f.lieu.nom, pw - 40), x + 22, y + 6, dessus ? T.accent : T.muted);
				Decor.icone(ms, Decor.Icone.OEIL, x + pw - 14, y + 5, 10, dessus ? T.accent : T.muted);
				zone(x, y, pw, 19, ItemStack.EMPTY, () -> aller(f.lieu), "Voir comment ça marche");
				int cx = x + 6, cy = y + 20;
				if (grille)
					for (int i = 0; i < 9; i++)
						LemopeUI.slot(ms, cx + i % 3 * C, cy + i / 3 * C, T, false);
				for (Fiche.Case k : f.entrees)
					objet(ms, montre(k), cx + k.colonne * C, cy + k.ligne * C, mx, my, true);
				int fx = cx + c * C + 5, my2 = cy + (l * C - 16) / 2;
				Decor.icone(ms, Decor.Icone.DROITE, fx, my2, 16, T.accent);
				for (int i = 0; i < f.sorties.size(); i++)
					objet(ms, f.sorties.get(i), fx + 21 + i * 20, my2 - 1, mx, my, false);
				if (placer)
					bouton(ms, x + pw - 42, my2, 37, 15, "Placer", false, mx, my, () -> placer(f),
							"Met les ingrédients dans la grille (Maj : le plus possible)");
				for (int i = 0; i < notes.size(); i++)
					LemopeUI.small(ms, font, notes.get(i), x + 6, cy + l * C + 4 + i * 8, T.muted);
			}
		});
	}

	/** L'objet à montrer dans une case : celui de la page s'il convient, sinon ils défilent. */
	private ItemStack montre(Fiche.Case k) {
		if (vue.objet != null && vue.onglet == UTILISER)
			for (ItemStack s : k.choix)
				if (s.getItem() == vue.objet)
					return s;
		return k.choix.get((int) (Util.milliTime() / 1200 % k.choix.size()));
	}

	private boolean enPoche(ItemStack s) {
		int n = 0;
		for (ItemStack x : sac)
			if (x.getItem() == s.getItem())
				n += x.getCount();
		return n >= s.getCount();
	}

	// ---------------------------------------------------------------- placer dans l'établi

	private boolean placable(Fiche f) {
		if (f.lieu != Lieu.ETABLI || f.recette == null || !(parent instanceof ContainerScreen))
			return false;
		Container c = ((ContainerScreen<?>) parent).getContainer();
		if (c instanceof EtabliMenu)
			return f.recette.canFit(3, 3);
		if (!(c instanceof WorkbenchContainer) && !(c instanceof PlayerContainer))
			return false;
		RecipeBookContainer<?> r = (RecipeBookContainer<?>) c;
		return f.recette.canFit(r.getWidth(), r.getHeight()) && minecraft.player.getRecipeBook().isUnlocked(f.recette);
	}

	private void placer(Fiche f) {
		int fenetre = ((ContainerScreen<?>) parent).getContainer().windowId;
		boolean tout = Screen.hasShiftDown();
		clic();
		closeScreen();
		if (((ContainerScreen<?>) parent).getContainer() instanceof EtabliMenu)
			Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new EtabliMenu.Placer(fenetre, f.recette.getId(), tout));
		else
			minecraft.playerController.sendPlaceRecipePacket(fenetre, f.recette, tout);
	}

	// ---------------------------------------------------------------- dessin

	private static boolean sous(int mx, int my, int x, int y, int w, int h) {
		return mx >= x && my >= y && mx < x + w && my < y + h;
	}

	/** Une zone à cliquer ; sur la page de droite, elle est coupée comme le dessin. */
	private void zone(int x, int y, int w, int h, ItemStack pile, Runnable action, String bulle) {
		if (dansPage) {
			int b = Math.min(y + h, basPage);
			y = Math.max(y, hautPage);
			h = b - y;
		}
		if (w > 0 && h > 0)
			zones.add(new Zone(x, y, w, h, pile, action, bulle));
	}

	/** Une case avec un objet : clic gauche pour l'obtenir, clic droit pour ses utilisations. Bord vert : on en a assez sur soi. */
	private void objet(MatrixStack ms, ItemStack s, int x, int y, int mx, int my, boolean compter) {
		boolean dessus = sous(mx, my, x, y, C, C);
		LemopeUI.slot(ms, x, y, T, false);
		if (compter && enPoche(s))
			LemopeUI.outline(ms, x, y, C, C, VERT);
		if (s.isEmpty())
			return;
		if (dessus)
			LemopeUI.rect(ms, x + 1, y + 1, 16, 16, 0x50FFFFFF);
		itemRenderer.renderItemAndEffectIntoGUI(s, x + 1, y + 1);
		itemRenderer.renderItemOverlayIntoGUI(font, s, x + 1, y + 1, null);
		zone(x, y, C, C, s, () -> aller(s.getItem(), OBTENIR), null);
	}

	private void bouton(MatrixStack ms, int x, int y, int w, int h, String nom, boolean actif, int mx, int my, Runnable action, String bulle) {
		boolean dessus = sous(mx, my, x, y, w, h);
		int fond = actif ? T.buttonBg : LemopeUI.mix(T.bgTop, T.accent, dessus ? 0.25F : 0.08F);
		Decor.plaque(ms, x, y, w, h, dessus || actif ? T.accent : T.frameDark, fond, actif ? T.buttonShade : T.bgBottom);
		int couleur = actif ? T.buttonText : dessus ? T.accent : T.text;
		if (font.getStringWidth(nom) > w - 6)
			LemopeUI.smallCentered(ms, font, LemopeUI.couper(font, nom, (int) ((w - 4) / 0.75F)), x + w / 2, y + (h - 5) / 2, couleur);
		else
			LemopeUI.textCentered(ms, font, nom, x + w / 2, y + (h - 7) / 2, couleur);
		zone(x, y, w, h, ItemStack.EMPTY, action, bulle);
	}

	private void decoupe(int x, int y, int w, int h) {
		double e = minecraft.getMainWindow().getGuiScaleFactor();
		GL11.glEnable(GL11.GL_SCISSOR_TEST);
		GL11.glScissor((int) (x * e), (int) (minecraft.getMainWindow().getFramebufferHeight() - (y + h) * e), (int) (w * e), (int) (h * e));
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		zones.clear();
		dansPage = false;
		LemopeUI.panel(ms, x0, y0, w0, h0, T);
		LemopeUI.titlePlate(ms, font, x0 + w0 / 2, y0 - 6, "Guide des crafts", T);
		gauche(ms, mx, my);
		LemopeUI.rect(ms, px - 5, y0 + 14, 1, h0 - 24, T.frameDark);
		if (cat != null)
			droite(ms, mx, my);
		super.render(ms, mx, my, pt);
		bulle(ms, mx, my);
	}

	private void gauche(MatrixStack ms, int mx, int my) {
		int w = cols * C, y = y0 + 14;
		// recherche
		Decor.plaque(ms, gx, y, w, 14, ecrit ? T.accent : T.slotEdge, T.slotBg, T.slotBg);
		boolean curseur = ecrit && Util.milliTime() / 500 % 2 == 0;
		if (recherche.isEmpty() && !ecrit)
			LemopeUI.text(ms, font, "Chercher...", gx + 5, y + 3, T.muted);
		else {
			String s = recherche;
			while (font.getStringWidth(s) > w - 24)
				s = s.substring(1);
			LemopeUI.text(ms, font, s + (curseur ? "_" : ""), gx + 5, y + 3, T.text);
		}
		zone(gx, y, w, 14, ItemStack.EMPTY, () -> ecrit = true, null);
		if (!recherche.isEmpty()) {
			Decor.icone(ms, Decor.Icone.CROIX, gx + w - 12, y + 3, 8, T.muted);
			zone(gx + w - 14, y, 14, 14, ItemStack.EMPTY, () -> chercher(""), "Effacer");
		}
		// rayon
		if (!rayons.isEmpty())
			bouton(ms, gx, y + 16, w, 14, recherche.trim().isEmpty() ? rayons.get(rayon).nom + (choixRayon ? "" : " ...") : "Résultats : " + liste.size(),
					choixRayon, mx, my, () -> {
						choixRayon = !choixRayon;
						clic();
					}, "Choisir un rayon");
		if (choixRayon) {
			choix(ms, mx, my);
			return;
		}
		for (int i = 0; i < cols * lignes; i++) {
			int x = gx + i % cols * C, cy = gy + i / cols * C, n = page * cols * lignes + i;
			if (n >= liste.size()) {
				LemopeUI.slot(ms, x, cy, T, false);
				continue;
			}
			ItemStack s = liste.get(n);
			objet(ms, s, x, cy, mx, my, false);
			if (s.getItem() == vue.objet)
				LemopeUI.outline(ms, x, cy, C, C, T.accent);
		}
		if (liste.isEmpty())
			LemopeUI.textCentered(ms, font, recherche.trim().isEmpty() ? "Rien pour l'instant" : "Rien trouvé", gx + w / 2, gy + 24, T.text);
		int by = gy + lignes * C + 3;
		LemopeUI.textCentered(ms, font, (page + 1) + " / " + pages(), gx + w / 2, by + 3, T.muted);
		if (page > 0)
			bouton(ms, gx, by, 24, 13, "<", false, mx, my, () -> tourner(-1), "Page précédente (molette)");
		if (page + 1 < pages())
			bouton(ms, gx + w - 24, by, 24, 13, ">", false, mx, my, () -> tourner(1), "Page suivante (molette)");
	}

	/** La liste des rayons, à la place des objets. */
	private void choix(MatrixStack ms, int mx, int my) {
		int w = cols * C, moitie = (rayons.size() + 1) / 2, h = Math.min(17, (basPage - gy) / moitie);
		for (int i = 0; i < rayons.size(); i++) {
			final int n = i;
			int x = gx + i / moitie * (w / 2), y = gy + i % moitie * h;
			boolean dessus = sous(mx, my, x, y, w / 2 - 1, h - 1);
			LemopeUI.rect(ms, x, y, w / 2 - 1, h - 1, i == rayon ? T.frameDark : dessus ? 0x60FFB84D : T.slotBg);
			String nom = rayons.get(i).nom;
			LemopeUI.small(ms, font, LemopeUI.couper(font, nom, (int) ((w / 2 - 6) / 0.75F)), x + 3, y + (h - 6) / 2, T.text);
			zone(x, y, w / 2 - 1, h - 1, ItemStack.EMPTY, () -> {
				rayon = n;
				choixRayon = false;
				clic();
				chercher("");
			}, nom);
		}
	}

	private void droite(MatrixStack ms, int mx, int my) {
		int y = y0 + 14;
		if (vue.objet != null) {
			ItemStack s = new ItemStack(vue.objet);
			objet(ms, s, px, y, mx, my, false);
			entete(ms, s.getDisplayName().getString(), 23, y + 5, mx, my);
			boolean machine = Lieu.de(vue.objet) != null;
			int n = machine ? 3 : 2, w = (pw - (n - 1) * 3) / n;
			String[] mots = {"Obtenir", "Utiliser", "Mode d'emploi"};
			for (int i = 0; i < n; i++) {
				final int o = i;
				bouton(ms, px + i * (w + 3), y + 22, w, 15, mots[i], vue.onglet == i, mx, my, () -> aller(vue.objet, o), null);
			}
		} else if (vue.lieu != null) {
			itemRenderer.renderItemAndEffectIntoGUI(vue.lieu.icone(), px + 1, y + 1);
			entete(ms, vue.lieu.nom, 23, y + 5, mx, my);
		} else if (vue.tuto >= 0 && vue.tuto < Textes.lire().parcours.size()) {
			Textes.Tuto t = Textes.lire().parcours.get(vue.tuto);
			itemRenderer.renderItemAndEffectIntoGUI(Lieu.pile(t.icone, 1), px + 1, y + 1);
			entete(ms, t.titre, 23, y + 5, mx, my);
		} else
			entete(ms, "Tout ce qui se fabrique", 2, y + 5, mx, my);
		// la page, coupée en haut et en bas ; hors d'elle, la souris ne touche rien
		boolean dedans = sous(mx, my, px, hautPage, pw + 8, basPage - hautPage);
		int cx = dedans ? mx : -1000, cy = dedans ? my : -1000;
		decoupe(px - 2, hautPage, pw + 4, basPage - hautPage);
		dansPage = true;
		int by = hautPage - vue.defile;
		for (Bloc b : blocs) {
			if (by + b.h > hautPage && by < basPage)
				b.dessiner(ms, px, by, cx, cy);
			by += b.h;
		}
		dansPage = false;
		GL11.glDisable(GL11.GL_SCISSOR_TEST);
		RenderSystem.color4f(1, 1, 1, 1);
		int max = defileMax();
		if (max > 0) {
			int h = basPage - hautPage, bh = Math.max(12, h * h / (h + max));
			LemopeUI.rect(ms, px + pw + 3, hautPage, 3, h, T.slotBg);
			LemopeUI.rect(ms, px + pw + 3, hautPage + (h - bh) * vue.defile / max, 3, bh, T.accent);
		}
	}

	/** Le nom en haut de la page, et les boutons retour et accueil. */
	private void entete(MatrixStack ms, String nom, int dx, int y, int mx, int my) {
		LemopeUI.text(ms, font, LemopeUI.couper(font, nom, pw - dx - 36), px + dx, y, T.accent);
		boolean accueil = vue.objet == null && vue.lieu == null && vue.tuto < 0;
		if (!avant.isEmpty())
			bouton(ms, px + pw - 33, y - 4, 15, 15, "<", false, mx, my, this::retour, "Retour (touche Effacer)");
		if (!accueil)
			bouton(ms, px + pw - 15, y - 4, 15, 15, "?", false, mx, my, () -> aller(new Vue()), "Tutos et machines");
	}

	private Zone survolee(double mx, double my) {
		for (int i = zones.size() - 1; i >= 0; i--)
			if (zones.get(i).dedans(mx, my))
				return zones.get(i);
		return null;
	}

	private Zone sousSouris() {
		return survolee(minecraft.mouseHelper.getMouseX() * width / minecraft.getMainWindow().getWidth(),
				minecraft.mouseHelper.getMouseY() * height / minecraft.getMainWindow().getHeight());
	}

	private void bulle(MatrixStack ms, int mx, int my) {
		Zone z = survolee(mx, my);
		if (z == null)
			return;
		List<ITextComponent> l = new ArrayList<>();
		if (!z.pile.isEmpty()) {
			l.addAll(getTooltipFromItem(z.pile));
			l.add(new StringTextComponent(TextFormatting.GOLD + "Clic : l'obtenir   " + TextFormatting.YELLOW + "Clic droit : l'utiliser"));
		} else if (z.bulle != null)
			l.add(new StringTextComponent(z.bulle));
		if (!l.isEmpty())
			GuiUtils.drawHoveringText(ms, l, mx, my, width, height, 220, font);
	}

	// ---------------------------------------------------------------- souris et clavier

	private void tourner(int sens) {
		page = Math.max(0, Math.min(pages() - 1, page + sens));
	}

	private void chercher(String s) {
		recherche = s;
		choixRayon = false;
		page = 0;
		lister();
	}

	@Override
	public boolean mouseClicked(double mx, double my, int bouton) {
		ecrit = false;
		Zone z = survolee(mx, my);
		if (bouton == 1) {
			if (z != null && !z.pile.isEmpty())
				aller(z.pile.getItem(), UTILISER);
			else
				retour();
			return true;
		}
		if (z != null && bouton == 0) {
			z.action.run();
			return true;
		}
		return super.mouseClicked(mx, my, bouton);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double d) {
		if (mx < px - 4)
			tourner(d > 0 ? -1 : 1);
		else
			vue.defile = Math.max(0, Math.min(defileMax(), vue.defile - (int) (Math.signum(d) * 26)));
		return true;
	}

	@Override
	public boolean charTyped(char c, int mod) {
		// la lettre de la touche qui vient d'ouvrir le guide ne s'écrit pas
		if (c < ' ' || c == '§' || Util.milliTime() - ouvert < 150)
			return false;
		if (!ecrit) {
			Zone z = sousSouris();
			if (z != null && !z.pile.isEmpty() || Util.milliTime() - raccourci < 150)
				return false;
			ecrit = true;
			recherche = "";
		}
		if (recherche.length() < 40)
			chercher(recherche + c);
		return true;
	}

	@Override
	public boolean keyPressed(int key, int scan, int mod) {
		if (key == 256) { // echap
			if (ecrit || choixRayon) {
				ecrit = choixRayon = false;
				return true;
			}
			closeScreen();
			return true;
		}
		if (key == 70 && Screen.hasControlDown()) { // Ctrl + F
			ecrit = true;
			return true;
		}
		if (ecrit) {
			if (key == 259 && !recherche.isEmpty()) // effacer
				chercher(Screen.hasControlDown() ? "" : recherche.substring(0, recherche.length() - 1));
			else if (key == 257 || key == 335) { // entree : le premier resultat
				ecrit = false;
				if (!liste.isEmpty())
					aller(liste.get(0).getItem(), OBTENIR);
			}
			return true;
		}
		Zone z = sousSouris();
		if (z != null && !z.pile.isEmpty()) {
			boolean o = CraftsTouches.obtenir.matchesKey(key, scan), u = CraftsTouches.utiliser.matchesKey(key, scan);
			if (o || u) {
				raccourci = Util.milliTime();
				aller(z.pile.getItem(), o ? OBTENIR : UTILISER);
				return true;
			}
		}
		if (key == 259) {
			retour();
			return true;
		}
		if (key == 262 || key == 267 || key == 263 || key == 266) { // fleches et pages
			tourner(key == 262 || key == 267 ? 1 : -1);
			return true;
		}
		if (minecraft.gameSettings.keyBindInventory.matchesKey(key, scan)) {
			raccourci = Util.milliTime();
			closeScreen();
			return true;
		}
		return super.keyPressed(key, scan, mod);
	}
}
