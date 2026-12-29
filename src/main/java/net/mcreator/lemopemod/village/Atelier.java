package net.mcreator.lemopemod.village;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.common.Tags;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.BarrelTileEntity;
import net.minecraft.tags.ItemTags;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.item.crafting.ICraftingRecipe;
import net.minecraft.item.TieredItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.ArmorItem;
import net.minecraft.entity.player.ServerPlayerEntity;

import net.mcreator.lemopemod.rat.ArmesRats;
import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.GuildeReseau;

import java.util.function.Predicate;
import java.util.TreeMap;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * L'Atelier-terrier des Rats : ce qu'on met dans ses tonneaux est casse et rendu en matieres ; il fabrique aussi la poudre et les armes que
 * le joueur demande. Tout ce qui est en cours est garde ici (dans le registre de la cite) : rien ne se perd si le monde se ferme.
 */
public final class Atelier {
	/** Ce qu'il sait fabriquer. Les ingredients vont par deux : une sorte, combien. */
	public enum Produit {
		POUDRE("Poudre à canon", "minecraft:gunpowder", 3, 1, new int[]{0, 16, 32, 64, 128}, "1 soufre (ou 4 guanos) et 1 charbon", "soufre", 1, "charbon", 1), //
		CARTOUCHE("Cartouches", "lemopemodv2:cartouche_rat", 8, 1, new int[]{0, 16, 32, 64, 128}, "1 poudre et 1 ferraille", "poudre", 1, "ferraille", 1), //
		BOMBE("Bombes", "lemopemodv2:bombe_rat", 2, 1, new int[]{0, 8, 16, 32, 64}, "2 poudres et 1 ferraille", "poudre", 2, "ferraille", 1), //
		TNT("TNT", "minecraft:tnt", 1, 1, new int[]{0, 4, 8, 16, 32}, "4 poudres et 4 sables", "poudre", 4, "sable", 4), //
		MOUSQUET("Mousquets", "lemopemodv2:mousquet_rat", 1, 2, new int[]{0, 1, 2, 3}, "4 lingots de fer, 2 planches et 2 ferrailles", "fer", 4, "planches", 2, "ferraille", 2);

		public final String titre, id, recette;
		/** Combien il en sort d'un coup, et le niveau du batiment qu'il faut. */
		public final int nombre, niveau;
		final int[] choix;
		private final Object[] besoins;

		Produit(String titre, String id, int nombre, int niveau, int[] choix, String recette, Object... besoins) {
			this.titre = titre;
			this.id = id;
			this.nombre = nombre;
			this.niveau = niveau;
			this.choix = choix;
			this.recette = recette;
			this.besoins = besoins;
		}

		public Item objet() {
			return ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		}
	}

	/** Combien de fois de suite il fait la meme recette. */
	private static final int SERIE = 4;
	/** Combien il doit en rester dans la cite. 0 : il n'en fait pas. */
	private final int[] voulu = new int[Produit.values().length];
	/** Les bouts de matieres pas encore entiers. */
	private final Map<String, Float> restes = new TreeMap<>();
	/** Les ingredients sont deja pris : numero de l'habitant, { produit, combien de fois }. */
	private final Map<Integer, int[]> enCours = new TreeMap<>();
	private long fouille = -1;
	private int casses;
	private String dernier = "";

	void ecrire(CompoundNBT r) {
		CompoundNBT t = new CompoundNBT(), m = new CompoundNBT(), f = new CompoundNBT();
		t.putIntArray("voulu", voulu);
		restes.forEach(m::putFloat);
		t.put("restes", m);
		enCours.forEach((h, x) -> f.putIntArray("" + h, x));
		t.put("enCours", f);
		t.putLong("fouille", fouille);
		t.putInt("casses", casses);
		t.putString("dernier", dernier);
		r.put("atelier", t);
	}

	void lire(CompoundNBT r) {
		if (!r.contains("atelier"))
			return;
		CompoundNBT t = r.getCompound("atelier"), m = t.getCompound("restes"), f = t.getCompound("enCours");
		int[] v = t.getIntArray("voulu");
		System.arraycopy(v, 0, voulu, 0, Math.min(v.length, voulu.length));
		for (String k : m.keySet())
			restes.put(k, m.getFloat(k));
		for (String k : f.keySet())
			if (f.getIntArray(k).length == 2 && f.getIntArray(k)[0] < Produit.values().length)
				enCours.put(Integer.parseInt(k), f.getIntArray(k));
		fouille = t.getLong("fouille");
		casses = t.getInt("casses");
		dernier = t.getString("dernier");
	}

	// ---------------------------------------------------------------- casser

	/** Un objet du joueur a casser, et le tonneau ou il est. */
	static final class Epave {
		final Case ou;
		final ItemStack objet;

		Epave(Case ou, ItemStack objet) {
			this.ou = ou;
			this.objet = objet;
		}
	}

	/** Une case d'un tonneau. */
	static final class Case {
		final TileEntity tonneau;
		final int numero;

		Case(TileEntity tonneau, int numero) {
			this.tonneau = tonneau;
			this.numero = numero;
		}
	}

	/** Se casse-t-il ? Ni ce qui a recu un nom, ni un mousquet neuf que le Rat vient de ranger. */
	private static boolean aCasser(ItemStack s) {
		return s.isDamageable() && !s.hasDisplayName() && !(s.getItem() == ArmesRats.mousquet && !s.isDamaged() && !s.isEnchanted());
	}

	/** Le prochain objet a casser dans les tonneaux de l'atelier (pas dans ses coffres), ou null. inconnus : ce dont il ne sait rien faire. */
	static Epave epave(ServerWorld w, Chantier ch, List<ItemStack> inconnus) {
		for (TileEntity t : Habitants.coffres(w, ch))
			if (t instanceof BarrelTileEntity) {
				IItemHandler k = Habitants.cases(t);
				for (int i = 0; i < k.getSlots(); i++) {
					ItemStack s = k.getStackInSlot(i);
					if (s.isEmpty() || !aCasser(s))
						continue;
					if (!matieres(w, s).isEmpty())
						return new Epave(new Case(t, i), s.copy());
					inconnus.add(s);
				}
			}
		return null;
	}

	private static final Map<Item, Map<Item, Float>> CONNUS = new HashMap<>();

	static Map<Item, Float> matieres(ServerWorld w, ItemStack s) {
		return CONNUS.computeIfAbsent(s.getItem(), i -> demonter(w, i));
	}

	/** Ce qu'il a coute, d'apres sa recette ; sinon d'apres ce qui sert a le reparer. Vide si on ne sait pas. */
	private static Map<Item, Float> demonter(ServerWorld w, Item i) {
		String n = i.getRegistryName() == null ? "" : i.getRegistryName().toString();
		if (n.startsWith("minecraft:netherite_")) {
			Item diamant = ForgeRegistries.ITEMS.getValue(new ResourceLocation(n.replace("netherite_", "diamond_")));
			if (diamant != null && diamant != Items.AIR) {
				Map<Item, Float> m = demonter(w, diamant);
				m.put(Items.NETHERITE_SCRAP, 4F); // un lingot de netherite, moins son or
				return m;
			}
		}
		Map<Item, Float> mieux = new LinkedHashMap<>();
		float total = Float.MAX_VALUE;
		for (ICraftingRecipe r : w.getRecipeManager().getRecipesForType(IRecipeType.CRAFTING)) {
			if (r.getRecipeOutput().getItem() != i || r.getRecipeOutput().getCount() != 1)
				continue;
			Map<Item, Float> m = new LinkedHashMap<>();
			float t = 0;
			for (Ingredient g : r.getIngredients()) {
				ItemStack[] l = g.getMatchingStacks();
				if (l.length == 0 || l[0].isDamageable() || l[0].hasContainerItem())
					continue; // un outil qu'on ameliore ou un seau ne se retrouve pas
				m.merge(l[0].getItem(), 1F, Float::sum);
				t++;
			}
			if (t > 0 && t < total) { // la recette la moins chere : on ne rend jamais plus que ce qu'il a coute
				mieux = m;
				total = t;
			}
		}
		if (!mieux.isEmpty())
			return mieux;
		Ingredient g = i instanceof ArmorItem ? ((ArmorItem) i).getArmorMaterial().getRepairMaterial() : i instanceof TieredItem ? ((TieredItem) i).getTier().getRepairMaterial() : null;
		if (g != null && g.getMatchingStacks().length > 0)
			mieux.put(g.getMatchingStacks()[0].getItem(), i instanceof ArmorItem ? new float[]{2, 4, 5, 3}[((ArmorItem) i).getEquipmentSlot().getIndex()] : 2F);
		return mieux;
	}

	/** La part rendue, en %. */
	static int part(int niveau) {
		return niveau >= 2 ? 75 : 50;
	}

	/** Le casse : l'objet disparait du tonneau, ses matieres reviennent. Vide si quelqu'un l'a repris entre-temps. */
	List<ItemStack> casser(ServerWorld w, Epave x, int niveau) {
		List<ItemStack> l = new ArrayList<>();
		IItemHandler k = Habitants.cases(x.ou.tonneau);
		if (x.ou.tonneau.isRemoved() || !ItemStack.areItemStacksEqual(k.getStackInSlot(x.ou.numero), x.objet))
			return l;
		k.extractItem(x.ou.numero, 1, false);
		x.ou.tonneau.markDirty();
		ItemStack s = x.objet;
		// un objet use rend moins, mais jamais rien
		float etat = 0.3F + 0.7F * (1 - s.getDamage() / (float) Math.max(1, s.getMaxDamage()));
		for (Map.Entry<Item, Float> m : matieres(w, s).entrySet()) {
			String id = m.getKey().getRegistryName().toString();
			float n = restes.getOrDefault(id, 0F) + m.getValue() * part(niveau) / 100F * etat;
			int entier = (int) (n + 0.001F);
			restes.put(id, Math.max(0, n - entier));
			if (entier > 0)
				l.add(new ItemStack(m.getKey(), entier));
		}
		l.add(new ItemStack(ingredient("ferraille")));
		int magie = s.getEnchantmentTagList().size();
		if (magie > 0)
			l.add(new ItemStack(Items.EXPERIENCE_BOTTLE, magie));
		casses++;
		StringBuilder t = new StringBuilder(s.getDisplayName().getString() + " : ");
		for (int i = 0; i < l.size(); i++)
			t.append(i == 0 ? "" : ", ").append(l.get(i).getCount()).append(" ").append(l.get(i).getDisplayName().getString());
		dernier = t.toString();
		return l;
	}

	// ---------------------------------------------------------------- fabriquer

	private static Item ingredient(String nom) {
		Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", nom));
		return i == null ? Items.AIR : i;
	}

	private static Predicate<ItemStack> sorte(String nom) {
		switch (nom) {
			case "poudre" :
				return s -> s.getItem() == Items.GUNPOWDER;
			case "charbon" :
				return s -> s.getItem().isIn(ItemTags.COALS);
			case "sable" :
				return s -> s.getItem().isIn(Tags.Items.SAND);
			case "fer" :
				return s -> s.getItem().isIn(Tags.Items.INGOTS_IRON);
			case "planches" :
				return s -> s.getItem().isIn(ItemTags.PLANKS);
			default :
				Item i = ingredient(nom);
				return s -> s.getItem() == i;
		}
	}

	/** Ou il prend et compte ce qu'il lui faut : l'entrepot et son atelier. */
	private static List<Chantier> reserves(ServerWorld w, Territoires.Cite c, Chantier ch) {
		List<Chantier> l = new ArrayList<>();
		Chantier e = Habitants.trouver(c, Batiment.ENTREPOT);
		if (e != null && Terrain.charge(w, e))
			l.add(e);
		if (ch != null && Terrain.charge(w, ch))
			l.add(ch);
		return l;
	}

	private static int compter(ServerWorld w, List<Chantier> ou, Predicate<ItemStack> f) {
		int n = 0;
		for (Chantier x : ou)
			for (IItemHandler k : Metiers.stocks(w, x))
				for (int i = 0; i < k.getSlots(); i++)
					if (f.test(k.getStackInSlot(i)))
						n += k.getStackInSlot(i).getCount();
		return n;
	}

	private int stock(ServerWorld w, Territoires.Cite c, List<Chantier> ou, Produit p) {
		Item i = p.objet();
		int n = compter(w, ou, s -> s.getItem() == i && !s.isDamaged());
		for (int[] x : enCours.values())
			if (x[0] == p.ordinal())
				n += x[1] * p.nombre;
		for (Habitant h : c.habitants) // ce que les Rats et le magasinier transportent
			for (ItemStack s : h.sac)
				if (s.getItem() == i)
					n += s.getCount();
		return n;
	}

	/** Les ingredients de cette recette avec ce qu'il y a (le guano remplace le soufre). */
	private static Object[] besoins(ServerWorld w, List<Chantier> ou, Produit p) {
		return p == Produit.POUDRE && compter(w, ou, sorte("soufre")) == 0 ? new Object[]{"guano_rat", 4, "charbon", 1} : p.besoins;
	}

	/** Combien de fois on peut la faire avec les reserves. */
	private static int possible(ServerWorld w, List<Chantier> ou, Produit p) {
		Object[] b = besoins(w, ou, p);
		int n = Integer.MAX_VALUE;
		for (int i = 0; i < b.length; i += 2)
			n = Math.min(n, compter(w, ou, sorte((String) b[i])) / (Integer) b[i + 1]);
		return n;
	}

	/** Ce qu'il faut fabriquer maintenant : { produit, combien de fois }, ou null. manque : ce qui bloque, pour le dire. */
	int[] commande(ServerWorld w, Territoires.Cite c, Chantier ch, StringBuilder manque) {
		List<Chantier> ou = reserves(w, c, ch);
		for (Produit p : Produit.values()) {
			if (voulu[p.ordinal()] <= 0 || p.niveau > ch.niveauUtile())
				continue;
			int faut = voulu[p.ordinal()] - stock(w, c, ou, p);
			if (faut <= 0)
				continue;
			int n = Math.min(possible(w, ou, p), Math.min(SERIE, (faut + p.nombre - 1) / p.nombre));
			if (n > 0)
				return new int[]{p.ordinal(), n};
			if (manque.length() == 0)
				manque.append("Pour « ").append(p.titre).append(" », il me faut : ").append(p.recette).append(".");
		}
		return null;
	}

	/** Prend les ingredients ; faux s'il en manque (rien n'est pris). */
	boolean prendre(ServerWorld w, Territoires.Cite c, Chantier ch, Habitant h, int[] commande) {
		List<Chantier> ou = reserves(w, c, ch);
		Produit p = Produit.values()[commande[0]];
		if (possible(w, ou, p) < commande[1] || stock(w, c, ou, p) >= voulu[p.ordinal()]) // l'autre Rat s'en est peut-etre charge entre-temps
			return false;
		Object[] b = besoins(w, ou, p);
		for (int i = 0; i < b.length; i += 2) {
			int n = (Integer) b[i + 1] * commande[1];
			for (Chantier x : ou)
				for (ItemStack s : n > 0 ? Metiers.prendre(w, x, sorte((String) b[i]), n) : new ArrayList<ItemStack>())
					n -= s.getCount();
		}
		enCours.put(h.id, commande);
		Territoires.garder(w.getServer());
		return true;
	}

	int[] enCours(Habitant h) {
		return enCours.get(h.id);
	}

	/** C'est fait : il l'a dans les mains. */
	ItemStack finir(Habitant h) {
		int[] x = enCours.remove(h.id);
		return x == null ? ItemStack.EMPTY : new ItemStack(Produit.values()[x[0]].objet(), x[1] * Produit.values()[x[0]].nombre);
	}

	/** Une fois par jour, il fouille les decharges des environs. */
	boolean fouiller(ServerWorld w) {
		return fouille != Economie.jour(w);
	}

	List<ItemStack> trouvailles(ServerWorld w, int niveau) {
		fouille = Economie.jour(w);
		List<ItemStack> l = new ArrayList<>();
		l.add(new ItemStack(ingredient("ferraille"), 2 * niveau));
		l.add(new ItemStack(ingredient("guano_rat"), 4 * niveau));
		return l;
	}

	/** Un rat parti sans finir : un autre reprend son ouvrage. */
	void reprendre(Territoires.Cite c, Habitant h) {
		if (enCours.containsKey(h.id))
			return;
		for (Integer n : new ArrayList<>(enCours.keySet()))
			if (c.habitants.stream().noneMatch(x -> x.id == n && x.poste == h.poste)) {
				enCours.put(h.id, enCours.remove(n));
				return;
			}
	}

	// ---------------------------------------------------------------- la fenetre du joueur

	/** Vrai si la fenetre s'ouvre : seul le proprietaire de la cite decide. */
	static boolean ouvrir(ServerPlayerEntity p, Territoires.Cite c) {
		if (!p.getUniqueID().equals(c.proprietaire))
			return false;
		CompoundNBT t = new CompoundNBT();
		t.putString("op", "ouvrir");
		demande(p, p.getServerWorld(), c, t);
		return true;
	}

	static void demande(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, CompoundNBT t) {
		Chantier ch = Habitants.trouver(c, Batiment.ATELIER);
		if (ch == null)
			return;
		Atelier a = c.registre.atelier;
		if (t.getString("op").equals("voulu")) {
			Produit x = Produit.values()[Math.floorMod(t.getInt("n"), Produit.values().length)];
			int i = 0;
			while (i < x.choix.length - 1 && x.choix[i] != a.voulu[x.ordinal()])
				i++;
			if (x.niveau <= ch.niveauUtile())
				a.voulu[x.ordinal()] = x.choix[(i + 1) % x.choix.length];
			Territoires.garder(p.getServer());
		}
		a.envoyer(p, w, c, ch, t.getString("op").equals("ouvrir"));
	}

	private void envoyer(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, Chantier ch, boolean ouvre) {
		CompoundNBT t = new CompoundNBT();
		List<Chantier> ou = reserves(w, c, ch);
		Produit[] l = Produit.values();
		int[] stock = new int[l.length], peut = new int[l.length];
		for (Produit x : l) {
			stock[x.ordinal()] = stock(w, c, ou, x);
			peut[x.ordinal()] = possible(w, ou, x) * x.nombre;
		}
		int attend = 0;
		for (TileEntity b : Habitants.coffres(w, ch))
			if (b instanceof BarrelTileEntity)
				for (int i = 0; i < ((BarrelTileEntity) b).getSizeInventory(); i++)
					if (aCasser(((BarrelTileEntity) b).getStackInSlot(i)))
						attend++;
		t.putBoolean("ouvre", ouvre);
		t.putLong("hotel", c.pos.toLong());
		t.putInt("niveau", ch.niveauUtile());
		t.putIntArray("voulu", voulu);
		t.putIntArray("stock", stock);
		t.putIntArray("peut", peut);
		t.putInt("attend", attend);
		t.putInt("casses", casses);
		t.putInt("part", part(ch.niveauUtile()));
		t.putString("dernier", dernier);
		String etat = "Aucun Rat ne tient l'atelier pour l'instant.";
		for (Habitant h : c.habitants)
			if (h.poste == ch.id)
				etat = h.nom + " : " + (h.activite == Habitant.Activite.TRAVAILLE && !h.fait.isEmpty() ? h.fait : h.activite.titre);
		t.putString("etat", etat);
		GuildeReseau.envoyer(p, GuildeReseau.ATELIER, t);
	}
}
