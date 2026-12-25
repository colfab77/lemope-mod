package net.mcreator.lemopemod.crafts;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.World;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.crafting.SmithingRecipe;
import net.minecraft.item.crafting.ShapedRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.AbstractCookingRecipe;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.entity.EntityType;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.sort.forge.Transmutation;
import net.mcreator.lemopemod.procedures.ProcedurealambicProcedure;
import net.mcreator.lemopemod.plante.ClanPiquants;
import net.mcreator.lemopemod.gui.TortueCommerce;
import net.mcreator.lemopemod.gui.EmpereurCommerce;
import net.mcreator.lemopemod.elfe.SeveElfes;
import net.mcreator.lemopemod.cuisine.Fumage;
import net.mcreator.lemopemod.cuisine.FromageBlocs;
import net.mcreator.lemopemod.cuisine.Cuisine;
import net.mcreator.lemopemod.boissons.Brassage;
import net.mcreator.lemopemod.agriculture.Recettes;
import net.mcreator.lemopemod.agriculture.Espece;
import net.mcreator.lemopemod.agriculture.Croisements;
import net.mcreator.lemopemod.agriculture.Arbre;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.IdentityHashMap;
import java.util.HashMap;
import java.util.Comparator;
import java.util.Collections;
import java.util.ArrayList;

import io.netty.buffer.Unpooled;

import com.google.gson.JsonParser;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import com.google.gson.JsonArray;

/**
 * Toutes les fiches du guide des crafts, rangées par objet fabriqué et par ingrédient.
 * Rien n'est recopié à la main : les fiches sont lues dans les recettes du jeu et dans les tables des machines du mod, les butins dans
 * les fichiers de butin et de quêtes. Une nouvelle recette apparaît donc toute seule.
 * Nouvelle machine : une valeur dans {@link Lieu}, une méthode ici, son tuto dans assets/lemopemodv2/crafts/tutos.json.
 */
public final class Catalogue {
	private static final List<Fiche> RIEN = Collections.emptyList();
	/** Plantes d'avant (Croisements.ANCIENNES) : ce qu'elles donnent, pour les montrer en image. */
	private static final String[][] PLANTES = {{"ortie", "feuilleortie"}, {"mandragore", "mandragoreitem"}, {"menthe", "menthefeuille"},
			{"fleur_lune", "fleuredelunefruit"}, {"fleur_etoile", "fruitfleureetoile"}, {"plante_dragon", "gemdelafleurededragon"},
			{"gingembre", "gingembre"}, {"riz", "riz"}, {"chevrefeuille", "fleure_chevrefeille"}, {"picenli", "latexpicenlie"}, {"salade", "salade"},
			{"tige_or", "tigedorfruit"}, {"ble", "minecraft:wheat"}, {"carotte", "minecraft:carrot"}, {"patate", "minecraft:potato"},
			{"betterave", "minecraft:beetroot"}};
	private static final String[][] COFFRES = {{"bastion_champignon", "Bastion des champignons"}, {"tresor_champignon", "Trésor des champignons"},
			{"cite_feuilles", "Cité des feuilles"}, {"tresor_feuilles", "Trésor des feuilles"}, {"camp_gobelin", "Camp des gobelins"},
			{"tresor_gobelin", "Trésor des gobelins"}};

	private static Catalogue courant;

	public final List<Fiche> fiches = new ArrayList<>();
	private final Map<Item, List<Fiche>> parSortie = new IdentityHashMap<>(), parEntree = new IdentityHashMap<>();
	private final Map<Item, List<Source>> sources = new IdentityHashMap<>();

	/** Le catalogue du monde ouvert (préparé à la première ouverture, gardé ensuite). */
	public static Catalogue de(World w) {
		if (courant == null)
			courant = new Catalogue(w);
		return courant;
	}

	/** Les recettes ont changé (autre monde, /reload) : on recommencera à la prochaine ouverture. */
	public static void oublier() {
		courant = null;
	}

	private interface Partie {
		void faire();
	}

	/** Une partie qui échoue (objet retiré du mod...) ne doit pas empêcher d'ouvrir le guide. */
	private static void partie(String nom, Partie p) {
		try {
			p.faire();
		} catch (Exception e) {
			Lemopemodv2Mod.LOGGER.error("Guide des crafts : " + nom + " ignore", e);
		}
	}

	private Catalogue(World w) {
		partie("recettes", () -> recettes(w));
		partie("alambic", this::alambic);
		partie("herboriste", this::herboriste);
		partie("cuisine", this::cuisine);
		partie("boissons", this::boissons);
		partie("cultures", this::cultures);
		partie("seves", this::seves);
		partie("transmutations", this::transmutations);
		partie("marchands", this::marchands);
		partie("butins", this::butins);
		partie("quetes", this::quetes);
		fiches.sort(Comparator.comparingInt((Fiche f) -> f.lieu.ordinal()));
		for (Fiche f : fiches) {
			for (ItemStack s : f.sorties)
				ranger(parSortie, s.getItem(), f);
			for (Fiche.Case c : f.entrees)
				for (ItemStack s : c.choix)
					ranger(parEntree, s.getItem(), f);
		}
		// les utilisations : celles qui donnent un objet du mod d'abord
		for (List<Fiche> l : parEntree.values())
			l.sort(Comparator.comparingInt((Fiche f) -> duMod(f.sorties.get(0).getItem()) ? 0 : 1));
	}

	private static void ranger(Map<Item, List<Fiche>> m, Item i, Fiche f) {
		List<Fiche> l = m.computeIfAbsent(i, x -> new ArrayList<>());
		if (l.isEmpty() || l.get(l.size() - 1) != f)
			l.add(f);
	}

	public static boolean duMod(Item i) {
		return i.getRegistryName() != null && "lemopemodv2".equals(i.getRegistryName().getNamespace());
	}

	public List<Fiche> obtenir(Item i) {
		return parSortie.getOrDefault(i, RIEN);
	}

	public List<Fiche> utiliser(Item i) {
		return parEntree.getOrDefault(i, RIEN);
	}

	public List<Source> sources(Item i) {
		return sources.getOrDefault(i, Collections.emptyList());
	}

	/** Tout ce qui se fait à cet endroit, les objets du mod d'abord. */
	public List<Fiche> chez(Lieu lieu) {
		List<Fiche> l = new ArrayList<>();
		for (Fiche f : fiches)
			if (f.lieu == lieu)
				l.add(f);
		l.sort(Comparator.comparingInt((Fiche f) -> duMod(f.sorties.get(0).getItem()) ? 0 : 1));
		return l;
	}

	private void ajouter(Fiche f) {
		if (f.complete())
			fiches.add(f);
	}

	// ------------------------------------------------------------------ recettes du jeu

	private void recettes(World w) {
		Map<String, Fiche> fours = new HashMap<>();
		List<AbstractCookingRecipe> autresFours = new ArrayList<>();
		for (IRecipe<?> r : w.getRecipeManager().getRecipes()) {
			Lieu lieu = Lieu.de(r.getType());
			ItemStack sortie = r.getRecipeOutput();
			if (lieu == null || sortie.isEmpty())
				continue;
			if (r instanceof AbstractCookingRecipe && lieu != Lieu.FOUR) {
				autresFours.add((AbstractCookingRecipe) r);
				continue;
			}
			Fiche f = new Fiche(lieu).donne(sortie);
			f.recette = r;
			if (r instanceof SmithingRecipe) {
				// la base et l'ajout sont prives : on les relit comme le fait le jeu en reseau
				PacketBuffer b = new PacketBuffer(Unpooled.buffer());
				ecrire(r.getSerializer(), b, r);
				f.avec(Ingredient.read(b), 0, 0).avec(Ingredient.read(b), 1, 0);
			} else {
				int large = r instanceof ShapedRecipe ? ((ShapedRecipe) r).getRecipeWidth() : 3, n = 0;
				for (Ingredient i : r.getIngredients()) {
					f.avec(i, n % large, n / large);
					n++;
				}
			}
			if (r instanceof AbstractCookingRecipe)
				fours.put(cleFour((AbstractCookingRecipe) r), f);
			ajouter(f);
		}
		// le meme objet cuit aussi au haut fourneau, au fumoir ou au feu de camp : une ligne suffit
		for (AbstractCookingRecipe r : autresFours) {
			Lieu lieu = Lieu.de(r.getType());
			Fiche f = fours.get(cleFour(r));
			if (f != null)
				f.note((f.note.isEmpty() ? "Aussi : " : "et ") + lieu.nom.toLowerCase(java.util.Locale.ROOT));
			else {
				f = new Fiche(lieu).donne(r.getRecipeOutput());
				f.recette = r;
				ajouter(f.avec(r.getIngredients().get(0), 0, 0));
			}
		}
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void ecrire(IRecipeSerializer s, PacketBuffer b, IRecipe r) {
		s.write(b, r);
	}

	private static String cleFour(AbstractCookingRecipe r) {
		StringBuilder b = new StringBuilder().append(r.getRecipeOutput().getItem().getRegistryName());
		for (ItemStack s : r.getIngredients().get(0).getMatchingStacks())
			b.append(' ').append(s.getItem().getRegistryName());
		return b.toString();
	}

	// ------------------------------------------------------------------ machines du mod

	private void alambic() {
		for (ProcedurealambicProcedure.Recette r : ProcedurealambicProcedure.recettes()) {
			List<ItemStack> l = new ArrayList<>();
			for (Item i : r.ingredients)
				l.add(new ItemStack(i));
			Fiche f = new Fiche(Lieu.ALAMBIC).avec(l).donne(new ItemStack(r.resultat));
			if (r.contenant != null)
				f.avec(new ItemStack(r.contenant));
			if (r.bonus != null && r.bonusMax > 0) {
				f.donne(new ItemStack(r.bonus));
				f.note("Bonus : " + (r.bonusMin == r.bonusMax ? "" + r.bonusMin : r.bonusMin + " à " + r.bonusMax) + ".");
			}
			ajouter(f);
		}
	}

	private void herboriste() {
		Map<String, List<ItemStack>> plantes = new LinkedHashMap<>();
		for (Item i : ForgeRegistries.ITEMS) {
			String e = Recettes.essence(new ItemStack(i));
			if (e != null && !Textes.lire().cache(i))
				plantes.computeIfAbsent(e, x -> new ArrayList<>()).add(new ItemStack(i));
		}
		for (Map.Entry<String, List<ItemStack>> e : plantes.entrySet())
			ajouter(new Fiche(Lieu.ALAMBIC_HERBORISTE).avec(e.getValue()).avec(new ItemStack(Items.GLASS_BOTTLE)).donne(Lieu.pile(e.getKey(), 1))
					.note(e.getValue().size() + " plantes possibles."));
		for (String[] r : Recettes.CHAUDRON) {
			Fiche f = new Fiche(Lieu.CHAUDRON).donne(Lieu.pile(r[0], 3));
			for (int i = 1; i < r.length; i++)
				f.avec(Lieu.pile(r[i], 1));
			ajouter(f.note("Puis 3 bouteilles en verre."));
		}
	}

	private void cuisine() {
		ajouter(new Fiche(Lieu.BARATTE).avec(new ItemStack(Items.MILK_BUCKET), Lieu.pile("lait_brebis", 1)).avec(new ItemStack(Items.GLASS_BOTTLE))
				.donne(Lieu.pile("creme", 1)).note("5 clics main vide."));
		ajouter(new Fiche(Lieu.BARATTE).avec(new ItemStack(Items.MILK_BUCKET), Lieu.pile("lait_brebis", 1)).donne(Lieu.pile("beurre", 1))
				.note("6 clics main vide."));
		ajouter(new Fiche(Lieu.CHAUDRON_FROMAGE).avec(new ItemStack(Items.MILK_BUCKET)).avec(Lieu.pile("presure", 1)).donne(Lieu.pile("caille", 2)));
		ajouter(new Fiche(Lieu.CHAUDRON_FROMAGE).avec(Lieu.pile("lait_brebis", 1)).avec(Lieu.pile("presure", 1)).donne(Lieu.pile("caille_brebis", 2)));
		for (Map.Entry<String, Object[]> e : FromageBlocs.AFFINAGE.entrySet())
			ajouter(new Fiche(Lieu.ETAGERE).avec(Lieu.pile(e.getKey(), 1)).donne(Lieu.pile((String) e.getValue()[0], 1))
					.note(e.getValue()[1] + " jours en cave."));
		// sechoir et fumoir : une fiche par resultat, avec tous les aliments qui le donnent
		Map<Item, List<ItemStack>> seches = new LinkedHashMap<>(), fumes = new LinkedHashMap<>();
		for (Item i : ForgeRegistries.ITEMS) {
			ItemStack s = Cuisine.seche(new ItemStack(i));
			if (s != null)
				seches.computeIfAbsent(s.getItem(), x -> new ArrayList<>()).add(new ItemStack(i));
			Item f = Fumage.fume(i);
			if (f != null)
				fumes.computeIfAbsent(f, x -> new ArrayList<>()).add(new ItemStack(i));
		}
		for (Map.Entry<Item, List<ItemStack>> e : seches.entrySet())
			ajouter(new Fiche(Lieu.SECHOIR).avec(e.getValue()).donne(new ItemStack(e.getKey())).note("2 minutes."));
		for (Map.Entry<Item, List<ItemStack>> e : fumes.entrySet())
			ajouter(new Fiche(Lieu.FUMOIR).avec(e.getValue()).donne(new ItemStack(e.getKey())).note("2 minutes, avec du bois."));
	}

	private void boissons() {
		for (String[] r : Brassage.CUVE) {
			Fiche f = new Fiche(Lieu.CUVE).donne(Lieu.pile(r[0], 3));
			for (int i = 1; i + 1 < r.length; i += 2)
				f.avec(Lieu.pile(r[i], Integer.parseInt(r[i + 1])));
			ajouter(f.note("Avec de l'eau et 3 bouteilles, 5 min."));
		}
		for (String[] r : Brassage.ALAMBIC) {
			Fiche f = new Fiche(Lieu.ALAMBIC_CUIVRE).avec(Lieu.pile(r[0], 1)).donne(Lieu.pile(r[2], 1));
			if (!r[1].isEmpty())
				f.avec(Lieu.pile(r[1], 1));
			ajouter(f.note("30 secondes."));
		}
	}

	private static ItemStack plante(String id) {
		Espece e = Espece.parId(id);
		if (e != null)
			return Lieu.pile(e.recolte, 1);
		for (String[] p : PLANTES)
			if (p[0].equals(id))
				return Lieu.pile(p[1], 1);
		return ItemStack.EMPTY;
	}

	private void cultures() {
		for (Espece e : Espece.values())
			if (e.graine() != null)
				ajouter(new Fiche(Lieu.CULTURE).avec(new ItemStack(e.graine())).donne(Lieu.pile(e.recolte, 1))
						.note((e.recolteMin == e.recolteMax ? "" + e.recolteMin : e.recolteMin + " à " + e.recolteMax) + " par cueillette, elle repousse."
								+ (e.lumiere > 0 ? " Lumière " + e.lumiere + " au moins." : "")));
		for (Arbre a : Arbre.values())
			ajouter(new Fiche(Lieu.CULTURE).avec(Lieu.pile("pousse_" + a.id, 1)).donne(new ItemStack(a.fruit()))
					.note("Arbre : clic droit sur les fruits mûrs."));
		for (Object[] r : Croisements.RECETTES) {
			Espece e = Espece.parId((String) r[2]);
			if (e == null || e.graine() == null)
				continue;
			ajouter(new Fiche(Lieu.CROISEMENT).avec(plante((String) r[0])).avec(plante((String) r[1])).donne(new ItemStack(e.graine()))
					.donne(Lieu.pile(e.recolte, 1)).note(Croisements.nom((String) r[0]) + " + " + Croisements.nom((String) r[1]) + " mûres."));
		}
	}

	private void seves() {
		Map<Item, List<ItemStack>> m = new LinkedHashMap<>();
		for (Item i : ForgeRegistries.ITEMS)
			if (i instanceof BlockItem && i.isIn(ItemTags.LOGS)) {
				Item s = SeveElfes.seveDe(((BlockItem) i).getBlock().getDefaultState());
				if (s != null)
					m.computeIfAbsent(s, x -> new ArrayList<>()).add(new ItemStack(i));
			}
		for (Map.Entry<Item, List<ItemStack>> e : m.entrySet())
			ajouter(new Fiche(Lieu.SEVE).avec(e.getValue()).avec(new ItemStack(Items.GLASS_BOTTLE)).donne(new ItemStack(e.getKey()))
					.note("Sur le tronc d'un arbre."));
	}

	/** La même liste pour la fleur et pour le sort : une fiche par bloc obtenu. */
	private void transmutations() {
		Map<Item, List<ItemStack>> m = new LinkedHashMap<>();
		for (Map.Entry<Block, Block> e : Transmutation.blocs().entrySet())
			m.computeIfAbsent(e.getValue().asItem(), x -> new ArrayList<>()).add(new ItemStack(e.getKey()));
		for (Map.Entry<Item, List<ItemStack>> e : m.entrySet()) {
			ajouter(new Fiche(Lieu.FLEUR_MORT).avec(e.getValue()).donne(new ItemStack(e.getKey())).note("Posé à côté de la fleur."));
			ajouter(new Fiche(Lieu.TRANSMUTATION).avec(e.getValue()).donne(new ItemStack(e.getKey())).note("40 mana le bloc, 300 la vague."));
		}
		ajouter(new Fiche(Lieu.TRANSMUTATION).avec(new ItemStack(Items.PLAYER_HEAD)).donne(new ItemStack(Items.SKELETON_SKULL)).note("Accroupi, 300 mana."));
		ajouter(new Fiche(Lieu.TRANSMUTATION).avec(new ItemStack(Items.SKELETON_SKULL)).donne(new ItemStack(Items.WITHER_SKELETON_SKULL))
				.note("Accroupi, 300 mana, 1 fois sur 10."));
		ajouter(new Fiche(Lieu.TRANSMUTATION).avec(new ItemStack(Items.SKELETON_SKULL)).donne(Lieu.pile("cranedecrystalnecromancien", 1))
				.note("Accroupi, 300 mana, 1 fois sur 25."));
	}

	private void marchands() {
		List<List<TortueCommerce.Offre>> tortues = TortueCommerce.offres();
		for (int k = 0; k < tortues.size(); k++)
			for (TortueCommerce.Offre o : tortues.get(k))
				ajouter(new Fiche(k == 1 ? Lieu.REINE : Lieu.TORTUES).avec(new ItemStack(o.prix, o.nbPrix)).donne(o.objetStack())
						.note(o.rang >= 0 ? "Rang « " + net.mcreator.lemopemod.tortue.ReputationTortue.RANGS[o.rang] + " » dans la tribu."
								: k == 1 ? "Il faut un bon rang dans la tribu." : k > 2 ? "Chez la " + TortueCommerce.TITRES[k - 1].toLowerCase() + "." : ""));
		for (List<EmpereurCommerce.Offre> l : EmpereurCommerce.offres())
			for (EmpereurCommerce.Offre o : l)
				ajouter(new Fiche(Lieu.EMPEREUR).avec(o.prixStack()).donne(o.objetStack()));
		if (ClanPiquants.OFFRES != null)
			for (ClanPiquants.Offre o : ClanPiquants.OFFRES)
				ajouter(new Fiche(Lieu.PIQUANTS).avec(new ItemStack(o.donne, o.nombre)).donne(o.recoit()).note("Amitié du clan : " + o.amitie + "."));
	}

	// ------------------------------------------------------------------ butins et quêtes

	private void source(Item i, Source s) {
		if (i != null)
			sources.computeIfAbsent(i, x -> new ArrayList<>()).add(s);
	}

	private void butins() {
		String racine = "data/lemopemodv2/loot_tables/";
		for (EntityType<?> t : ForgeRegistries.ENTITIES) {
			ResourceLocation id = t.getRegistryName();
			if (id == null || !"lemopemodv2".equals(id.getNamespace()))
				continue;
			ItemStack oeuf = Lieu.pile(id.getPath() + "_spawn_egg", 1);
			for (Map.Entry<String, String> e : butin(Textes.json(racine + "entities/" + id.getPath() + ".json")).entrySet())
				source(Lieu.item(e.getKey()), new Source(oeuf.isEmpty() ? new ItemStack(Items.IRON_SWORD) : oeuf, "Butin : " + t.getName().getString(), e.getValue()));
		}
		for (Block b : ForgeRegistries.BLOCKS) {
			ResourceLocation id = b.getRegistryName();
			if (id == null || !"lemopemodv2".equals(id.getNamespace()))
				continue;
			ItemStack bloc = new ItemStack(b);
			for (Map.Entry<String, String> e : butin(Textes.json(racine + "blocks/" + id.getPath() + ".json")).entrySet()) {
				Item i = Lieu.item(e.getKey());
				if (i != null && i != bloc.getItem())
					source(i, new Source(bloc.isEmpty() ? new ItemStack(Items.IRON_PICKAXE) : bloc, "Casser : " + b.getTranslatedName().getString(), e.getValue()));
			}
		}
		for (String[] c : COFFRES)
			for (Map.Entry<String, String> e : butin(Textes.json(racine + "chests/" + c[0] + ".json")).entrySet())
				source(Lieu.item(e.getKey()), new Source(new ItemStack(Items.CHEST), "Coffre : " + c[1], e.getValue()));
	}

	private static float nombre(JsonElement e, boolean max) {
		if (e == null)
			return 1;
		if (e.isJsonObject()) {
			JsonObject o = e.getAsJsonObject();
			String k = max ? "max" : "min";
			return o.has(k) ? o.get(k).getAsFloat() : o.has("n") ? o.get("n").getAsFloat() : 1;
		}
		return e.getAsFloat();
	}

	/** La chance écrite dans les conditions (1 s'il n'y en a pas). */
	private static float chance(JsonObject o) {
		float p = 1;
		if (o.has("conditions"))
			for (JsonElement c : o.getAsJsonArray("conditions"))
				if (c.getAsJsonObject().has("chance"))
					p *= c.getAsJsonObject().get("chance").getAsFloat();
		return p;
	}

	/** Objet -> « 1 à 3, 30 % de chance », lu dans un fichier de butin. */
	private static Map<String, String> butin(JsonObject table) {
		Map<String, String> m = new LinkedHashMap<>();
		if (table == null || !table.has("pools"))
			return m;
		for (JsonElement pe : table.getAsJsonArray("pools")) {
			JsonObject pool = pe.getAsJsonObject();
			if (!pool.has("entries"))
				continue;
			JsonArray entrees = pool.getAsJsonArray("entries");
			float total = 0;
			for (JsonElement e : entrees)
				total += e.getAsJsonObject().has("weight") ? e.getAsJsonObject().get("weight").getAsFloat() : 1;
			float tours = Math.max(1, (nombre(pool.get("rolls"), false) + nombre(pool.get("rolls"), true)) / 2);
			for (JsonElement ee : entrees) {
				JsonObject e = ee.getAsJsonObject();
				float poids = e.has("weight") ? e.get("weight").getAsFloat() : 1;
				float p = chance(pool) * (1 - (float) Math.pow(1 - Math.min(1, poids / total * chance(e)), tours));
				List<JsonObject> objets = new ArrayList<>();
				if (e.has("children"))
					for (JsonElement c : e.getAsJsonArray("children"))
						objets.add(c.getAsJsonObject());
				else
					objets.add(e);
				for (JsonObject o : objets) {
					if (!o.has("name") || !o.has("type") || !o.get("type").getAsString().endsWith("item"))
						continue;
					int min = 1, max = 1;
					if (o.has("functions"))
						for (JsonElement f : o.getAsJsonArray("functions"))
							if (f.getAsJsonObject().has("count") && f.getAsJsonObject().get("function").getAsString().endsWith("set_count")) {
								min = Math.round(nombre(f.getAsJsonObject().get("count"), false));
								max = Math.round(nombre(f.getAsJsonObject().get("count"), true));
							}
					String n = min == max ? max == 1 ? "" : "" + max : min + " à " + max;
					String c = p > 0.95F ? "à chaque fois" : p < 0.01F ? "très rare (moins de 1 %)" : "environ " + Math.round(p * 100) + " % de chance";
					String nom = o.get("name").getAsString();
					if (!m.containsKey(nom))
						m.put(nom, (n.isEmpty() ? Character.toUpperCase(c.charAt(0)) + c.substring(1) : n + ", " + c) + ".");
				}
			}
		}
		return m;
	}

	private void quetes() {
		java.io.InputStream in = Catalogue.class.getClassLoader().getResourceAsStream("data/lemopemodv2/quetes/index.json");
		if (in == null)
			return;
		JsonArray liste = new JsonParser().parse(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonArray();
		for (JsonElement f : liste) {
			JsonObject o = Textes.json("data/lemopemodv2/quetes/" + f.getAsString());
			if (o == null || !o.has("quetes"))
				continue;
			for (JsonElement qe : o.getAsJsonArray("quetes")) {
				JsonObject q = qe.getAsJsonObject();
				if (!q.has("recompenses") || !q.getAsJsonObject("recompenses").has("objets"))
					continue;
				for (JsonElement r : q.getAsJsonObject("recompenses").getAsJsonArray("objets")) {
					JsonObject x = r.getAsJsonObject();
					source(Lieu.item(x.get("id").getAsString()), new Source(new ItemStack(Items.WRITABLE_BOOK), "Quête : " + q.get("titre").getAsString(),
							(q.has("nom_pnj") ? "Donnée par : " + q.get("nom_pnj").getAsString() + "." : "Récompense de la quête.")));
				}
			}
		}
	}
}
