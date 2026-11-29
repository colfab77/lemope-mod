package net.mcreator.lemopemod.quete;

import net.minecraftforge.fml.loading.FMLPaths;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Toutes les quetes connues. Elles viennent de deux endroits :
 * 1. les fichiers du mod : data/lemopemodv2/quetes/ (liste dans index.json) ;
 * 2. le dossier config/lemope_quetes/ du jeu : on peut y deposer ses propres fichiers .json,
 * sans recompiler le mod. La commande /quetes recharger les relit.
 */
public final class QueteRegistre {
	private static final Logger LOG = LogManager.getLogger("Lemope quetes");
	private static final String DOSSIER_MOD = "data/lemopemodv2/quetes/";
	private static Map<String, Quete> quetes;
	private static Set<String> pnjs = new HashSet<>();

	private QueteRegistre() {
	}

	public static synchronized Map<String, Quete> toutes() {
		if (quetes == null)
			recharger();
		return quetes;
	}

	public static Quete get(String id) {
		return toutes().get(id);
	}

	public static Collection<Quete> liste() {
		return toutes().values();
	}

	/** Tous les mobs qui ont quelque chose a dire (donneurs, receveurs, "parler"). */
	public static Set<String> pnjs() {
		toutes();
		return pnjs;
	}

	public static synchronized int recharger() {
		Map<String, Quete> m = new LinkedHashMap<>();
		// 1. fichiers du mod
		JsonElement index = lireRessource(DOSSIER_MOD + "index.json");
		if (index != null && index.isJsonArray())
			for (JsonElement f : index.getAsJsonArray())
				ajouter(m, lireRessource(DOSSIER_MOD + f.getAsString()), f.getAsString());
		// 2. dossier config
		try {
			Path dossier = FMLPaths.CONFIGDIR.get().resolve("lemope_quetes");
			if (!Files.isDirectory(dossier)) {
				Files.createDirectories(dossier);
				Files.write(dossier.resolve("LISEZMOI.txt"), ("Deposez ici vos propres fichiers de quetes (.json), au meme format que ceux du mod.\n"
						+ "Une quete avec le meme \"id\" qu'une quete du mod la remplace.\n" + "En jeu : /quetes recharger pour relire les fichiers.\n")
						.getBytes(StandardCharsets.UTF_8));
			}
			try (DirectoryStream<Path> ds = Files.newDirectoryStream(dossier, "*.json")) {
				for (Path p : ds) {
					try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
						ajouter(m, new JsonParser().parse(r), p.getFileName().toString());
					} catch (Exception e) {
						LOG.error("Fichier de quetes illisible : " + p + " (" + e.getMessage() + ")");
					}
				}
			}
		} catch (Exception e) {
			LOG.warn("Dossier config/lemope_quetes inaccessible : " + e.getMessage());
		}
		Set<String> p = new HashSet<>();
		for (Quete q : m.values()) {
			p.addAll(q.pnj);
			p.addAll(q.rendu());
			for (Quete.Objectif o : q.objectifs)
				if (Quete.PARLER.equals(o.type))
					p.addAll(o.cibles);
		}
		quetes = m;
		pnjs = p;
		LOG.info(m.size() + " quetes chargees");
		return m.size();
	}

	private static void ajouter(Map<String, Quete> m, JsonElement racine, String fichier) {
		if (racine == null)
			return;
		List<JsonElement> blocs = new ArrayList<>();
		if (racine.isJsonArray()) {
			for (JsonElement e : racine.getAsJsonArray())
				blocs.add(e);
		} else if (racine.isJsonObject()) {
			JsonObject o = racine.getAsJsonObject();
			if (o.has("quetes") && o.get("quetes").isJsonArray()) {
				JsonArray a = o.getAsJsonArray("quetes");
				for (JsonElement e : a)
					blocs.add(e);
			} else {
				blocs.add(o);
			}
		}
		for (JsonElement e : blocs) {
			if (!e.isJsonObject())
				continue;
			try {
				Quete q = Quete.lire(e.getAsJsonObject());
				if (q.id.isEmpty()) {
					LOG.error("Quete sans \"id\" dans " + fichier);
					continue;
				}
				m.put(q.id, q);
			} catch (Exception ex) {
				LOG.error("Quete mal ecrite dans " + fichier + " : " + ex.getMessage());
			}
		}
	}

	private static JsonElement lireRessource(String chemin) {
		InputStream in = QueteRegistre.class.getClassLoader().getResourceAsStream(chemin);
		if (in == null)
			in = Thread.currentThread().getContextClassLoader().getResourceAsStream(chemin);
		if (in == null) {
			LOG.error("Fichier introuvable dans le mod : " + chemin);
			return null;
		}
		try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
			return new JsonParser().parse(r);
		} catch (Exception e) {
			LOG.error("Fichier de quetes illisible : " + chemin + " (" + e.getMessage() + ")");
			return null;
		}
	}
}
