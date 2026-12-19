package net.mcreator.lemopemod.procedures;

import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.IWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.container.Slot;
import net.minecraft.inventory.container.Container;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;
import java.util.concurrent.ThreadLocalRandom;
import java.util.Map;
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
 * L'ancien alambic (saké, soupes, potions) : bouton « Distiller » avec un feu dessous.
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

	public static void executeProcedure(Map<String, Object> dependencies) {
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		Object ox = dependencies.get("x"), oy = dependencies.get("y"), oz = dependencies.get("z");
		if (world == null || !(entity instanceof ServerPlayerEntity) || ox == null || oy == null || oz == null)
			return;
		BlockPos pos = new BlockPos(((Number) ox).doubleValue(), ((Number) oy).doubleValue(), ((Number) oz).doubleValue());
		Block feu = world.getBlockState(pos.down()).getBlock();
		if (feu != Blocks.FIRE && feu != Blocks.CAMPFIRE)
			return;
		Container c = ((ServerPlayerEntity) entity).openContainer;
		if (!(c instanceof Supplier) || !(((Supplier<?>) c).get() instanceof Map))
			return;
		Map<?, ?> cases = (Map<?, ?>) ((Supplier<?>) c).get();
		Slot ing = net.mcreator.lemopemod.SlotSur.get(cases, 0), cont = net.mcreator.lemopemod.SlotSur.get(cases, 1);
		Slot sortie = net.mcreator.lemopemod.SlotSur.get(cases, 2), sortie2 = net.mcreator.lemopemod.SlotSur.get(cases, 3);
		for (Recette r : recettes()) {
			if (!r.accepte(ing.getStack(), cont.getStack()) || !place(sortie.getStack(), r.resultat, 1))
				continue;
			int bonus = r.bonus == null ? 0 : r.bonusMin + ThreadLocalRandom.current().nextInt(Math.max(1, r.bonusMax - r.bonusMin + 1));
			if (bonus > 0 && !place(sortie2.getStack(), r.bonus, bonus))
				bonus = 0; // la case du bonus est pleine ou prise : on distille quand meme, sans bonus
			ing.decrStackSize(1);
			if (r.contenant != null)
				cont.decrStackSize(1);
			ajouter(sortie, r.resultat, 1);
			if (bonus > 0)
				ajouter(sortie2, r.bonus, bonus);
			c.detectAndSendChanges();
			return;
		}
	}

	/** La case peut-elle recevoir n objets de ce type ? */
	private static boolean place(ItemStack dans, Item i, int n) {
		return dans.isEmpty() || dans.getItem() == i && dans.getCount() + n <= dans.getMaxStackSize();
	}

	private static void ajouter(Slot s, Item i, int n) {
		ItemStack st = s.getStack();
		if (st.isEmpty())
			s.putStack(new ItemStack(i, n));
		else {
			st.grow(n);
			s.putStack(st);
		}
	}
}
