package net.mcreator.lemopemod.crafts;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Item;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.ArrayList;
import java.nio.charset.StandardCharsets;
import java.io.Reader;
import java.io.InputStreamReader;
import java.io.InputStream;

import com.google.gson.JsonParser;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;

/**
 * Les textes du guide des crafts, écrits à la main dans assets/lemopemodv2/crafts/ :
 * tutos.json (le mode d'emploi de chaque machine et les petits parcours) et conseils.json (où trouver ce qui ne se fabrique pas).
 */
public final class Textes {
	/** Une étape d'un tuto : un objet en image et une phrase. */
	public static final class Etape {
		public final String objet, texte;

		Etape(String objet, String texte) {
			this.objet = objet;
			this.texte = texte;
		}
	}

	public static final class Tuto {
		public String titre = "", icone = "", resume = "";
		public final List<Etape> etapes = new ArrayList<>();
	}

	/** Un tuto par machine (nom de Lieu en minuscules). */
	public final Map<String, Tuto> machines = new HashMap<>();
	public final List<Tuto> parcours = new ArrayList<>();
	private final Map<String, String> obtenir = new LinkedHashMap<>(), utiliser = new LinkedHashMap<>();
	private final List<String> caches = new ArrayList<>();
	private static Textes textes;

	private Textes() {
	}

	public static Textes lire() {
		if (textes == null) {
			Textes t = new Textes();
			JsonObject tutos = json("assets/lemopemodv2/crafts/tutos.json"), conseils = json("assets/lemopemodv2/crafts/conseils.json");
			if (tutos != null) {
				for (Map.Entry<String, JsonElement> e : tutos.getAsJsonObject("machines").entrySet())
					t.machines.put(e.getKey(), tuto(e.getValue().getAsJsonObject()));
				for (JsonElement e : tutos.getAsJsonArray("parcours"))
					t.parcours.add(tuto(e.getAsJsonObject()));
			}
			if (conseils != null) {
				remplir(t.obtenir, conseils.getAsJsonObject("obtenir"));
				remplir(t.utiliser, conseils.getAsJsonObject("utiliser"));
				for (JsonElement e : conseils.getAsJsonArray("caches"))
					for (String m : e.getAsString().split(" "))
						t.caches.add(m);
			}
			textes = t;
		}
		return textes;
	}

	private static void remplir(Map<String, String> m, JsonObject o) {
		for (Map.Entry<String, JsonElement> e : o.entrySet())
			for (String motif : e.getKey().split(" "))
				m.put(motif, e.getValue().getAsString());
	}

	private static Tuto tuto(JsonObject o) {
		Tuto t = new Tuto();
		t.titre = o.has("titre") ? o.get("titre").getAsString() : "";
		t.icone = o.has("icone") ? o.get("icone").getAsString() : "";
		t.resume = o.has("resume") ? o.get("resume").getAsString() : "";
		for (JsonElement e : o.getAsJsonArray("etapes"))
			t.etapes.add(new Etape(e.getAsJsonArray().get(0).getAsString(), e.getAsJsonArray().get(1).getAsString()));
		return t;
	}

	/** Lit un fichier JSON du mod (assets ou data), ou null. */
	static JsonObject json(String chemin) {
		InputStream in = Textes.class.getClassLoader().getResourceAsStream(chemin);
		if (in == null)
			return null;
		try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
			return new JsonParser().parse(r).getAsJsonObject();
		} catch (Exception e) {
			Lemopemodv2Mod.LOGGER.error("Guide des crafts : " + chemin + " illisible (" + e + ")");
			return null;
		}
	}

	private static boolean va(String motif, String id) {
		int e = motif.indexOf('*');
		return e < 0 ? motif.equals(id)
				: id.length() >= motif.length() - 1 && id.startsWith(motif.substring(0, e)) && id.endsWith(motif.substring(e + 1));
	}

	private static String nom(Item i) {
		ResourceLocation r = i.getRegistryName();
		return r == null ? "" : "lemopemodv2".equals(r.getNamespace()) ? r.getPath() : r.toString();
	}

	/** Le conseil écrit pour cet objet : son nom exact d'abord, sinon le motif le plus précis. */
	private static String conseil(Map<String, String> m, Item i) {
		String id = nom(i), mieux = null;
		for (String motif : m.keySet())
			if (va(motif, id) && (mieux == null || motif.equals(id) || !mieux.equals(id) && motif.length() > mieux.length()))
				mieux = motif;
		return mieux == null ? null : m.get(mieux);
	}

	public String obtenir(Item i) {
		return conseil(obtenir, i);
	}

	public String utiliser(Item i) {
		return conseil(utiliser, i);
	}

	/** Un objet technique (stade de plante, projectile...) : il n'a rien à faire dans la liste. */
	public boolean cache(Item i) {
		String id = nom(i);
		for (String m : caches)
			if (va(m, id))
				return true;
		return false;
	}
}
