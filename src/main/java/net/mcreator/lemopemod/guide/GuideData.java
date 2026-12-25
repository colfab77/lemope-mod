package net.mcreator.lemopemod.guide;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.resources.IResource;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;
import java.io.Reader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.google.gson.JsonParser;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import com.google.gson.JsonArray;

/**
 * Le contenu du guide, lu dans les fichiers JSON de assets/lemopemodv2/guide/.
 *
 * livre.json donne la liste des chapitres, et les categories du livre ("categories" : id, titre, icone, couleur, texte ; facultatif).
 * Chaque chapitre est un fichier <id>.json avec un titre, une couleur, une icone, une "categorie" et des pages.
 * Un chapitre sans categorie connue va tout seul dans la categorie « Autres ».
 *
 * En plus, dans le bestiaire : une page avec un "mob" ne se lit qu'une fois la creature decouverte ("aussi" : ses variantes),
 * et les pages "suite" se devoilent avec elle. "lieu" (chapitre ou page) : l'indice montre avant. "cache" (chapitre ou page) : rien ne
 * se voit avant la rencontre (creatures qui n'apparaissent pas encore toutes seules). "index" : la liste des creatures du chapitre.
 * Seulement apres une premiere victoire : "faible" (le point faible), "gain" (le butin, en phrase), "butin" (en objets), et toute la page si
 * elle est marquee "victoire". Une creature qu'on ne combat pas n'a rien de tout ca : sa fiche s'ouvre d'un coup.
 */
@OnlyIn(Dist.CLIENT)
public class GuideData {
	public static final String MODID = "lemopemodv2";

	public static class Butin {
		public String objet;
		public String texte;
	}

	/** Une entree d'un sous-menu : un titre et la page du meme chapitre ou elle mene. */
	public static class Entree {
		public String titre;
		public String mob;
		public int vers;
	}

	public static class Page {
		public List<Entree> sousmenu = new ArrayList<>();
		public String titre;
		public String texte;
		public String apres;
		public List<String> objets = new ArrayList<>();
		public List<Butin> butin = new ArrayList<>();
		public List<String> ancres = new ArrayList<>();
		/** lignes « ingrédient + récipient -> résultat » : chaque ligne est une liste d'ids, "->" sépare les entrées des sorties */
		public List<List<String>> recettes = new ArrayList<>();
		public String craft;
		public String mob;
		public List<String> galerie = new ArrayList<>();
		public float tailleMob = 1F;
		/** hauteur du cadre de la creature (moins de 64 pour laisser la place au texte) */
		public int boite = 64;
		public String image;
		public boolean sommaire;
		/** Bestiaire : les creatures qui devoilent la page (vide : toujours lisible), la suite d'une fiche, l'indice, la liste du chapitre. */
		public List<String> cles = new ArrayList<>();
		public boolean suite, cache, index, victoire;
		public String faible, gain;
		public String lieu;
	}

	/** Un groupe de chapitres : un onglet a gauche du livre. Ses chapitres se suivent dans la liste, de debut a debut + nombre. */
	public static class Categorie {
		public String id, titre, icone, texte;
		public int couleur = 0xFF8A6A3A;
		public int debut, nombre;
	}

	public static class Chapitre {
		/** rang dans categories (-1 : livre sans categories) */
		public int categorie = -1;
		private String nomCategorie;
		private boolean cache;
		private String lieu;
		public String id;
		public String titre;
		public int couleur = 0xFF7A5230;
		public String icone;
		public List<Page> pages = new ArrayList<>();
	}

	public static class Lien {
		public final int chapitre;
		public final int page;

		public Lien(int chapitre, int page) {
			this.chapitre = chapitre;
			this.page = page;
		}
	}

	public final List<Chapitre> chapitres = new ArrayList<>();
	public final List<Categorie> categories = new ArrayList<>();
	/** objet -> page qui en parle (pour cliquer sur une icone) */
	public final Map<String, Lien> liens = new HashMap<>();

	public static GuideData charger() {
		return charger("livre");
	}

	/** livre : le fichier guide/<livre>.json qui liste les chapitres (ex. "livre", "livre_cuisine"). */
	public static GuideData charger(String nomLivre) {
		return charger(nomLivre, false);
	}

	/** entier : garder aussi ce que le joueur n'a pas encore le droit de voir (bestiaire). */
	static GuideData charger(String nomLivre, boolean entier) {
		GuideData data = new GuideData();
		try {
			JsonObject livre = lireJson("guide/" + nomLivre + ".json");
			for (JsonElement e : livre.getAsJsonArray("chapitres")) {
				String id = e.getAsString();
				try {
					Chapitre c = lireChapitre(id);
					if (GuideScreen.BESTIAIRE.equals(nomLivre))
						serrures(c, entier);
					if (!c.pages.isEmpty())
						data.chapitres.add(c);
				} catch (Exception ex) {
					Lemopemodv2Mod.LOGGER.error("Guide : chapitre illisible " + id, ex);
				}
			}
			if (livre.has("categories"))
				data.classer(livre.getAsJsonArray("categories"));
		} catch (Exception ex) {
			Lemopemodv2Mod.LOGGER.error("Guide : impossible de lire guide/" + nomLivre + ".json", ex);
		}
		for (int c = 0; c < data.chapitres.size(); c++) {
			List<Page> pages = data.chapitres.get(c).pages;
			for (int p = 0; p < pages.size(); p++) {
				Page page = pages.get(p);
				Lien lien = new Lien(c, p);
				if (page.craft != null)
					data.liens.putIfAbsent(page.craft, lien);
				for (String a : page.ancres)
					data.liens.putIfAbsent(a, lien);
			}
		}
		return data;
	}

	/** Bestiaire : quelle creature ouvre chaque page, et ce qui reste tout a fait cache. */
	private static void serrures(Chapitre c, boolean entier) {
		List<Page> gardees = new ArrayList<>();
		List<String> cles = new ArrayList<>();
		boolean cache = false, une = false;
		String lieu = null;
		for (Page p : c.pages) {
			if (p.suite) {
				// "aussi" sur une suite : d'autres creatures l'ouvrent
				p.cles.addAll(0, cles);
				p.cache = cache;
				p.lieu = lieu;
			} else if (p.mob != null) {
				p.cles.add(0, p.mob.substring(p.mob.indexOf(':') + 1));
				if (p.lieu == null)
					p.lieu = c.lieu;
				cles = p.cles;
				cache = p.cache;
				lieu = p.lieu;
			}
			boolean connue = DecouvertesClient.connue(p);
			une |= connue && !p.cles.isEmpty();
			if (entier || connue || !p.cache)
				gardees.add(p);
		}
		c.pages = entier || une || !c.cache ? gardees : new ArrayList<>();
	}

	/** Les fiches d'un chapitre du bestiaire : { decouvertes, toutes }. */
	static int[] fiches(Chapitre c) {
		int[] n = new int[2];
		for (Page p : c.pages)
			if (p.mob != null && !p.suite) {
				n[1]++;
				if (DecouvertesClient.connue(p))
					n[0]++;
			}
		return n;
	}

	/** Range les chapitres par categorie (en gardant leur ordre dans chacune). */
	private void classer(JsonArray liste) {
		for (JsonElement e : liste) {
			JsonObject o = e.getAsJsonObject();
			Categorie k = new Categorie();
			k.id = texte(o, "id");
			k.titre = texte(o, "titre");
			k.icone = complet(texte(o, "icone"));
			k.texte = texte(o, "texte");
			if (o.has("couleur"))
				k.couleur = couleur(o);
			categories.add(k);
		}
		Categorie autres = new Categorie();
		autres.id = "autres";
		autres.titre = "Autres";
		autres.icone = "minecraft:book";
		categories.add(autres);
		List<Chapitre> avant = new ArrayList<>(chapitres);
		chapitres.clear();
		for (Categorie k : new ArrayList<>(categories)) {
			k.debut = chapitres.size();
			for (Chapitre c : new ArrayList<>(avant))
				if (k == autres || k.id.equals(c.nomCategorie)) {
					c.categorie = categories.indexOf(k);
					chapitres.add(c);
					avant.remove(c);
				}
			k.nombre = chapitres.size() - k.debut;
			if (k.nombre == 0)
				categories.remove(k);
		}
	}

	private static int couleur(JsonObject o) {
		return 0xFF000000 | Integer.parseInt(o.get("couleur").getAsString().replace("#", ""), 16);
	}

	private static JsonObject lireJson(String chemin) throws Exception {
		IResource res = Minecraft.getInstance().getResourceManager().getResource(new ResourceLocation(MODID, chemin));
		try (Reader r = new InputStreamReader(res.getInputStream(), StandardCharsets.UTF_8)) {
			return new JsonParser().parse(r).getAsJsonObject();
		} finally {
			res.close();
		}
	}

	private static String texte(JsonObject o, String cle) {
		if (!o.has(cle))
			return null;
		JsonElement e = o.get(cle);
		if (e.isJsonArray()) {
			StringBuilder sb = new StringBuilder();
			for (JsonElement l : e.getAsJsonArray()) {
				if (sb.length() > 0)
					sb.append('\n');
				sb.append(l.getAsString());
			}
			return sb.toString();
		}
		return e.getAsString();
	}

	private static boolean vrai(JsonObject o, String cle) {
		return o.has(cle) && o.get(cle).getAsBoolean();
	}

	private static List<String> liste(JsonObject o, String cle) {
		List<String> l = new ArrayList<>();
		if (o.has(cle)) {
			JsonElement e = o.get(cle);
			if (e.isJsonArray()) {
				for (JsonElement x : e.getAsJsonArray())
					l.add(complet(x.getAsString()));
			} else {
				l.add(complet(e.getAsString()));
			}
		}
		return l;
	}

	/** "batonnecromancien_1" -> "lemopemodv2:batonnecromancien_1" */
	static String complet(String id) {
		if (id == null)
			return null;
		return id.contains(":") ? id : MODID + ":" + id;
	}

	private static Chapitre lireChapitre(String id) throws Exception {
		JsonObject o = lireJson("guide/" + id + ".json");
		Chapitre c = new Chapitre();
		c.id = id;
		c.titre = texte(o, "titre");
		if (o.has("couleur"))
			c.couleur = couleur(o);
		c.nomCategorie = texte(o, "categorie");
		c.icone = complet(texte(o, "icone"));
		c.lieu = texte(o, "lieu");
		c.cache = vrai(o, "cache");
		JsonArray pages = o.getAsJsonArray("pages");
		for (JsonElement pe : pages) {
			JsonObject po = pe.getAsJsonObject();
			Page p = new Page();
			p.titre = texte(po, "titre");
			p.texte = texte(po, "texte");
			p.apres = texte(po, "apres");
			p.objets = liste(po, "objets");
			p.ancres = liste(po, "ancres");
			p.galerie = liste(po, "galerie");
			p.craft = complet(texte(po, "craft"));
			p.mob = complet(texte(po, "mob"));
			if (po.has("taille"))
				p.tailleMob = po.get("taille").getAsFloat();
			if (po.has("boite"))
				p.boite = po.get("boite").getAsInt();
			p.image = texte(po, "image");
			p.sommaire = vrai(po, "sommaire");
			p.index = vrai(po, "index");
			p.suite = vrai(po, "suite");
			p.cache = vrai(po, "cache");
			p.victoire = vrai(po, "victoire");
			p.faible = texte(po, "faible");
			p.gain = texte(po, "gain");
			p.lieu = texte(po, "lieu");
			if (po.has("aussi"))
				for (JsonElement x : po.getAsJsonArray("aussi"))
					p.cles.add(x.getAsString());
			if (po.has("sousmenu")) {
				for (JsonElement se : po.getAsJsonArray("sousmenu")) {
					JsonObject so = se.getAsJsonObject();
					Entree en = new Entree();
					en.titre = texte(so, "titre");
					en.mob = complet(texte(so, "mob"));
					en.vers = so.has("vers") ? so.get("vers").getAsInt() : 0;
					p.sousmenu.add(en);
				}
			}
			if (po.has("recettes")) {
				for (JsonElement le : po.getAsJsonArray("recettes")) {
					List<String> ligne = new ArrayList<>();
					for (JsonElement x : le.getAsJsonArray()) {
						String t = x.getAsString();
						ligne.add(t.equals("->") ? t : complet(t));
					}
					p.recettes.add(ligne);
				}
			}
			if (po.has("butin")) {
				for (JsonElement be : po.getAsJsonArray("butin")) {
					Butin b = new Butin();
					if (be.isJsonObject()) {
						b.objet = complet(texte(be.getAsJsonObject(), "objet"));
						b.texte = texte(be.getAsJsonObject(), "texte");
					} else {
						b.objet = complet(be.getAsString());
					}
					p.butin.add(b);
				}
			}
			c.pages.add(p);
		}
		return c;
	}

	public static ItemStack pile(String id) {
		if (id == null)
			return ItemStack.EMPTY;
		Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		if (item == null || item == Items.AIR)
			return ItemStack.EMPTY;
		return new ItemStack(item);
	}
}
