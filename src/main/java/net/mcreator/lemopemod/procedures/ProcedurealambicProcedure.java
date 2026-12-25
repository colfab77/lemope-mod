package net.mcreator.lemopemod.procedures;

import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.IInventory;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.concurrent.ThreadLocalRandom;
import java.util.List;
import java.util.ArrayList;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.DirectoryStream;
import java.nio.charset.StandardCharsets;
import java.io.Reader;
import java.io.InputStreamReader;
import java.io.InputStream;

import com.google.gson.JsonParser;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import com.google.gson.JsonArray;

/**
 * L'ancien alambic (saké, soupes, potions). Il distille tout seul sur un feu (voir AlambicBlock) ; le bouton « Distiller » a disparu le 25 decembre.
 * Audit du 13 decembre : les 1 470 lignes generees par MCreator (une condition geante par recette) sont remplacees par
 * des recettes en JSON (data/lemopemodv2/alambic/recettes.json, plus config/lemope_alambic/*.json). Memes recettes,
 * memes bonus. Deux vieux bugs disparaissent : le cafe et l'essence de plantain ecrasaient ce qui etait deja dans la
 * case de sortie, et les sorties etaient bloquees a 5 objets.
 */
public class ProcedurealambicProcedure {
	private static final String FICHIER = "data/lemopemodv2/alambic/recettes.json";
	private static List<Recette> recettes;

	/** Une recette : un ingredient (parmi plusieurs possibles), un contenant (ou aucun), un resultat, un bonus au hasard. */
	public static final class Recette {
		public final List<Item> ingredients = new ArrayList<>();
		public Item contenant, pasContenant, resultat, bonus;
		public int bonusMin, bonusMax;

		boolean accepte(ItemStack ing, ItemStack cont) {
			if (ing.isEmpty() || !this.ingredients.contains(ing.getItem()))
				return false;
			if (this.contenant != null)
				return !cont.isEmpty() && cont.getItem() == this.contenant;
			return this.pasContenant == null || cont.getItem() != this.pasContenant;
		}
	}

	public static synchronized List<Recette> recettes() {
		if (recettes == null) {
			List<Recette> l = new ArrayList<>();
			lire(ProcedurealambicProcedure.class.getClassLoader().getResourceAsStream(FICHIER), FICHIER, l);
			try {
				Path dossier = FMLPaths.CONFIGDIR.get().resolve("lemope_alambic");
				if (Files.isDirectory(dossier))
					try (DirectoryStream<Path> ds = Files.newDirectoryStream(dossier, "*.json")) {
						for (Path p : ds)
							lire(Files.newInputStream(p), p.toString(), l);
					}
			} catch (Exception e) {
				Lemopemodv2Mod.LOGGER.warn("Alambic : dossier config/lemope_alambic illisible (" + e.getMessage() + ")");
			}
			recettes = l;
		}
		return recettes;
	}

	private static void lire(InputStream in, String nom, List<Recette> l) {
		if (in == null) {
			Lemopemodv2Mod.LOGGER.error("Alambic : recettes introuvables (" + nom + ")");
			return;
		}
		try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
			JsonObject o = new JsonParser().parse(r).getAsJsonObject();
			JsonArray a = o.getAsJsonArray("recettes");
			for (JsonElement e : a) {
				JsonObject j = e.getAsJsonObject();
				Recette rc = new Recette();
				JsonElement ing = j.get("ingredient");
				if (ing.isJsonArray())
					for (JsonElement i : ing.getAsJsonArray())
						ajouter(rc.ingredients, objet(i.getAsString()));
				else
					ajouter(rc.ingredients, objet(ing.getAsString()));
				rc.contenant = j.has("contenant") ? objet(j.get("contenant").getAsString()) : null;
				rc.pasContenant = j.has("pas_contenant") ? objet(j.get("pas_contenant").getAsString()) : null;
				rc.resultat = objet(j.get("resultat").getAsString());
				rc.bonus = j.has("bonus") ? objet(j.get("bonus").getAsString()) : null;
				rc.bonusMin = j.has("bonus_min") ? j.get("bonus_min").getAsInt() : 1;
				rc.bonusMax = j.has("bonus_max") ? j.get("bonus_max").getAsInt() : rc.bonusMin;
				if (rc.ingredients.isEmpty() || rc.resultat == null || j.has("contenant") && rc.contenant == null) {
					Lemopemodv2Mod.LOGGER.warn("Alambic : recette ignoree dans " + nom + " : " + j);
					continue;
				}
				l.add(rc);
			}
		} catch (Exception e) {
			Lemopemodv2Mod.LOGGER.error("Alambic : fichier illisible " + nom + " (" + e.getMessage() + ")");
		}
	}

	private static void ajouter(List<Item> l, Item i) {
		if (i != null)
			l.add(i);
	}

	private static Item objet(String id) {
		Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		return i == null || i == Items.AIR ? null : i;
	}

	/** L'objet est-il l'ingredient (ou le contenant) d'au moins une recette ? */
	public static boolean utile(ItemStack s, boolean contenant) {
		for (Recette r : recettes())
			if (contenant ? r.contenant != null && r.contenant == s.getItem() : r.ingredients.contains(s.getItem()))
				return true;
		return false;
	}

	/** La recette que l'alambic peut faire maintenant (il y a de la place pour le resultat), ou null. Cases : ingredient, contenant, resultat, bonus. */
	public static Recette prete(IInventory inv) {
		for (Recette r : recettes())
			if (r.accepte(inv.getStackInSlot(0), inv.getStackInSlot(1)) && place(inv.getStackInSlot(2), r.resultat, 1))
				return r;
		return null;
	}

	public static void distiller(IInventory inv, Recette r) {
		inv.decrStackSize(0, 1);
		if (r.contenant != null)
			inv.decrStackSize(1, 1);
		ajouter(inv, 2, r.resultat, 1);
		int bonus = r.bonus == null ? 0 : r.bonusMin + ThreadLocalRandom.current().nextInt(Math.max(1, r.bonusMax - r.bonusMin + 1));
		if (bonus > 0 && place(inv.getStackInSlot(3), r.bonus, bonus)) // case du bonus pleine ou prise : on distille quand meme, sans bonus
			ajouter(inv, 3, r.bonus, bonus);
	}

	/** La case peut-elle recevoir n objets de ce type ? */
	private static boolean place(ItemStack dans, Item i, int n) {
		return dans.isEmpty() || dans.getItem() == i && dans.getCount() + n <= dans.getMaxStackSize();
	}

	private static void ajouter(IInventory inv, int case_, Item i, int n) {
		ItemStack s = inv.getStackInSlot(case_);
		inv.setInventorySlotContents(case_, new ItemStack(i, s.getCount() + n));
	}
}
