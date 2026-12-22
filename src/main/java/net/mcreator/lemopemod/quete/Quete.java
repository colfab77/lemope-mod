package net.mcreator.lemopemod.quete;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Une quete, telle qu'elle est ecrite dans un fichier JSON (voir data/lemopemodv2/quetes/).
 * Rien n'est code en dur : pour ajouter une quete, on ajoute un bloc dans un fichier.
 */
public final class Quete {
	public static final String TUER = "tuer", APPORTER = "apporter", PARLER = "parler";

	public String id = "";
	public String titre = "Quête sans titre";
	/** Univers de la quete : change les couleurs des fenetres (tortues, necromancie, alchimie, vide). */
	public String faction = "tortues";
	/** Court texte affiche dans le journal. */
	public String resume = "";
	/** Nom affiche du PNJ (sinon le nom du mob). */
	public String nomPnj = "";
	/** Mobs qui donnent la quete (ids, ex. "lemopemodv2:tortuewarrior_1passif"). */
	public final List<String> pnj = new ArrayList<>();
	/** Mobs a qui on rend la quete (vide = les memes que pnj). */
	public final List<String> pnjRendu = new ArrayList<>();
	/** Quetes a avoir terminees avant. */
	public final List<String> requis = new ArrayList<>();
	public double reputationMin = 0;
	public boolean tribuRequise = false;
	public boolean repetable = false;
	/** Pour une quete repetable : temps d'attente avant de la refaire, en ticks (24000 = un jour de jeu). */
	public long delai = 24000;

	public final List<String> dialogueDebut = new ArrayList<>();
	public final List<String> dialogueAttente = new ArrayList<>();
	public final List<String> dialogueFin = new ArrayList<>();

	public final List<Objectif> objectifs = new ArrayList<>();

	public final List<String> recompenseObjets = new ArrayList<>();
	public final List<Integer> recompenseNombres = new ArrayList<>();
	public int xp = 0;
	public double reputation = 0;
	/** Amitie avec le clan des Piquants : minimum pour prendre la quete, et gain en la rendant. */
	public int amitiePiquantsMin = -100, amitiePiquants = 0;

	/** Quetes de la Grande Guilde : rang de l'affiche (F, E, D, C, B, A, S, SS+), vide = quete ordinaire. */
	public String rang = "";
	/** Vrai : la quete se prend au tableau des quetes (pas aupres d'un PNJ). */
	public boolean tableau = false;
	/** Points de guilde gagnes en rendant la quete (font monter le rang de la carte d'aventurier). */
	public int pointsGuilde = 0;

	public static final class Objectif {
		public String type = TUER;
		/** Mobs a tuer, objets a apporter (un seul suffit, ils comptent ensemble) ou PNJ a qui parler. */
		public final List<String> cibles = new ArrayList<>();
		public int nombre = 1;
		public String texte = "";
		/** Pour "parler" : ce que dit le PNJ quand on vient le voir. */
		public final List<String> dialogue = new ArrayList<>();
	}

	public List<String> rendu() {
		return pnjRendu.isEmpty() ? pnj : pnjRendu;
	}

	// ---------------------------------------------------------------- lecture du JSON

	public static Quete lire(JsonObject o) {
		Quete q = new Quete();
		q.id = texte(o, "id", "");
		q.titre = texte(o, "titre", q.titre);
		q.faction = texte(o, "faction", q.faction);
		q.resume = texte(o, "resume", "");
		q.nomPnj = texte(o, "nom_pnj", "");
		liste(o, "pnj", q.pnj);
		liste(o, "pnj_rendu", q.pnjRendu);
		liste(o, "requis", q.requis);
		q.reputationMin = o.has("reputation_min") ? o.get("reputation_min").getAsDouble() : 0;
		q.amitiePiquantsMin = o.has("amitie_piquants_min") ? o.get("amitie_piquants_min").getAsInt() : -100;
		q.tribuRequise = o.has("tribu_requise") && o.get("tribu_requise").getAsBoolean();
		q.repetable = o.has("repetable") && o.get("repetable").getAsBoolean();
		if (o.has("delai_jours"))
			q.delai = (long) (o.get("delai_jours").getAsDouble() * 24000);
		q.rang = texte(o, "rang", "").toUpperCase();
		q.tableau = o.has("tableau") && o.get("tableau").getAsBoolean();
		liste(o, "dialogue_debut", q.dialogueDebut);
		liste(o, "dialogue_attente", q.dialogueAttente);
		liste(o, "dialogue_fin", q.dialogueFin);
		if (o.has("objectifs") && o.get("objectifs").isJsonArray()) {
			for (JsonElement e : o.getAsJsonArray("objectifs")) {
				if (!e.isJsonObject())
					continue;
				JsonObject jo = e.getAsJsonObject();
				Objectif ob = new Objectif();
				ob.type = texte(jo, "type", TUER).toLowerCase();
				liste(jo, "cible", ob.cibles);
				liste(jo, "cibles", ob.cibles);
				liste(jo, "objet", ob.cibles);
				liste(jo, "objets", ob.cibles);
				liste(jo, "pnj", ob.cibles);
				ob.nombre = jo.has("nombre") ? Math.max(1, jo.get("nombre").getAsInt()) : 1;
				ob.texte = texte(jo, "texte", "Objectif");
				liste(jo, "dialogue", ob.dialogue);
				if (!ob.cibles.isEmpty())
					q.objectifs.add(ob);
			}
		}
		if (o.has("recompenses") && o.get("recompenses").isJsonObject()) {
			JsonObject r = o.getAsJsonObject("recompenses");
			if (r.has("objets") && r.get("objets").isJsonArray()) {
				for (JsonElement e : r.getAsJsonArray("objets")) {
					if (e.isJsonPrimitive()) {
						q.recompenseObjets.add(e.getAsString());
						q.recompenseNombres.add(1);
					} else if (e.isJsonObject()) {
						JsonObject jo = e.getAsJsonObject();
						q.recompenseObjets.add(texte(jo, "id", texte(jo, "objet", "minecraft:air")));
						q.recompenseNombres.add(jo.has("nombre") ? Math.max(1, jo.get("nombre").getAsInt()) : 1);
					}
				}
			}
			q.xp = r.has("xp") ? r.get("xp").getAsInt() : 0;
			q.reputation = r.has("reputation_tortue") ? r.get("reputation_tortue").getAsDouble() : 0;
			q.amitiePiquants = r.has("amitie_piquants") ? r.get("amitie_piquants").getAsInt() : 0;
			q.pointsGuilde = r.has("points_guilde") ? r.get("points_guilde").getAsInt() : 0;
		}
		return q;
	}

	private static String texte(JsonObject o, String cle, String defaut) {
		return o.has(cle) && o.get(cle).isJsonPrimitive() ? o.get(cle).getAsString() : defaut;
	}

	/** Accepte une valeur seule ou une liste. */
	private static void liste(JsonObject o, String cle, List<String> dest) {
		if (!o.has(cle))
			return;
		JsonElement e = o.get(cle);
		if (e.isJsonArray()) {
			JsonArray a = e.getAsJsonArray();
			for (JsonElement x : a)
				if (x.isJsonPrimitive())
					dest.add(x.getAsString());
		} else if (e.isJsonPrimitive()) {
			dest.add(e.getAsString());
		}
	}
}
