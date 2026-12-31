package net.mcreator.lemopemod.village;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.items.IItemHandler;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.potion.Potions;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;

import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.GuildeReseau;
import net.mcreator.lemopemod.agriculture.Espece;

import java.util.function.Predicate;
import java.util.TreeMap;
import java.util.Random;
import java.util.Map;
import java.util.List;
import java.util.Collections;
import java.util.ArrayList;

/**
 * Le Laboratoire du lotus : la Tortue garde en reserve les potions et l'engrais que le joueur demande, tire chaque jour des graines rares,
 * epand l'engrais sur les champs, et ses bassins soignent ceux qui s'en approchent.
 */
public final class Laboratoire {
	private static final int NENUPHAR = 0, FIOLE = 1;

	/** Ce qu'elle sait preparer. Pour les graines, le nombre demande est par jour. Toujours ajouter a la fin. */
	public enum Produit {
		SOIN("Potion de soin", 1, 3, "melon scintillant", "minecraft:glistering_melon_slice", 1), //
		NUIT("Potion de vision nocturne", 1, 3, "carotte dorée", "minecraft:golden_carrot", 1), //
		FEU("Potion de résistance au feu", 1, 3, "crème de magma", "minecraft:magma_cream", 1), //
		SOUFFLE("Potion de respiration", 1, 3, "poisson-globe", "minecraft:pufferfish", 1), //
		FORCE("Potion de force", 2, 3, "poudre de blaze", "minecraft:blaze_powder", 1), //
		REGEN("Potion de régénération", 2, 3, "fleur de lotus", "lemopemodv2:fleuredelotus", 1), //
		ENGRAIS("Compost verdoyant", 1, 8, "farine d'os, 8 graines de blé", "minecraft:bone_meal", 2), //
		GRAINE("Graine rare, au hasard", 1, 1, "compost verdoyant, 4 graines de blé", "lemopemodv2:compost_verdoyant", 4);

		public final String titre, recette;
		public final int niveau, nombre;
		private final String objet;
		private final int combien;

		Produit(String titre, int niveau, int nombre, String nomObjet, String objet, int combien) {
			this.titre = titre;
			this.niveau = niveau;
			this.nombre = nombre;
			this.objet = objet;
			this.combien = combien;
			this.recette = (niveau > 0 && nombre == 3 ? "3 fioles, 2 nénuphars, " : "") + combien + " " + nomObjet;
		}

		boolean potion() {
			return nombre == 3;
		}

		int[] choix() {
			return potion() ? new int[]{0, 3, 6, 12} : this == ENGRAIS ? new int[]{0, 16, 64} : new int[]{0, 1, 2, 4};
		}

		Potion effet(int niveau) {
			boolean fort = niveau >= 2;
			switch (this) {
				case SOIN :
					return fort ? Potions.STRONG_HEALING : Potions.HEALING;
				case NUIT :
					return fort ? Potions.LONG_NIGHT_VISION : Potions.NIGHT_VISION;
				case FEU :
					return fort ? Potions.LONG_FIRE_RESISTANCE : Potions.FIRE_RESISTANCE;
				case SOUFFLE :
					return fort ? Potions.LONG_WATER_BREATHING : Potions.WATER_BREATHING;
				case FORCE :
					return Potions.LONG_STRENGTH;
				default :
					return Potions.LONG_REGENERATION;
			}
		}

		/** L'objet montre dans la fenetre. */
		public ItemStack image(int niveau) {
			return potion() ? PotionUtils.addPotionToItemStack(new ItemStack(Items.POTION), effet(niveau)) : new ItemStack(this == ENGRAIS ? item("lemopemodv2:compost_verdoyant") : Espece.ORCHIDEE.graine());
		}

		/** Est-ce ce produit ? Les potions du joueur au meme effet comptent, quelle que soit leur force. */
		boolean est(ItemStack s) {
			if (this == GRAINE || s.isEmpty())
				return false;
			if (!potion())
				return s.getItem() == image(1).getItem();
			if (s.getItem() != Items.POTION)
				return false;
			List<EffectInstance> a = PotionUtils.getEffectsFromStack(s), b = effet(1).getEffects();
			return !a.isEmpty() && a.get(0).getPotion() == b.get(0).getPotion();
		}
	}

	private static final int SERIE = 2;
	/** Les graines avant l'engrais : sinon il part tout entier sur les champs. */
	private static final Produit[] ORDRE = {Produit.SOIN, Produit.NUIT, Produit.FEU, Produit.SOUFFLE, Produit.FORCE, Produit.REGEN, Produit.GRAINE, Produit.ENGRAIS};

	private final int[] voulu = new int[Produit.values().length];
	/** Les ingredients sont pris : numero de l'habitant, { produit, combien de fois }. */
	private final Map<Integer, int[]> enCours = new TreeMap<>();
	private boolean epandre;
	private long cueilli = -1, jourGraines = -1;
	private int graines, epandus;
	private String derniere = "";

	void ecrire(CompoundNBT r) {
		CompoundNBT t = new CompoundNBT(), f = new CompoundNBT();
		t.putIntArray("voulu", voulu);
		enCours.forEach((h, x) -> f.putIntArray("" + h, x));
		t.put("enCours", f);
		t.putBoolean("epandre", epandre);
		t.putLong("cueilli", cueilli);
		t.putLong("jourGraines", jourGraines);
		t.putInt("graines", graines);
		t.putInt("epandus", epandus);
		t.putString("derniere", derniere);
		r.put("laboratoire", t);
	}

	void lire(CompoundNBT r) {
		if (!r.contains("laboratoire"))
			return;
		CompoundNBT t = r.getCompound("laboratoire"), f = t.getCompound("enCours");
		int[] v = t.getIntArray("voulu");
		System.arraycopy(v, 0, voulu, 0, Math.min(v.length, voulu.length));
		for (String k : f.keySet())
			if (f.getIntArray(k).length == 2 && f.getIntArray(k)[0] < Produit.values().length)
				enCours.put(Integer.parseInt(k), f.getIntArray(k));
		epandre = t.getBoolean("epandre");
		cueilli = t.getLong("cueilli");
		jourGraines = t.getLong("jourGraines");
		graines = t.getInt("graines");
		epandus = t.getInt("epandus");
		derniere = t.getString("derniere");
	}

	private static Item item(String id) {
		Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		return i == null ? Items.AIR : i;
	}

	// ---------------------------------------------------------------- les reserves

	private static Predicate<ItemStack> commun(int quoi) {
		if (quoi == FIOLE)
			return s -> s.getItem() == Items.GLASS_BOTTLE;
		Item n = item("lemopemodv2:nenuphare");
		return s -> s.getItem() == Items.LILY_PAD || s.getItem() == n;
	}

	private static int compter(List<IItemHandler> ou, Predicate<ItemStack> f) {
		int n = 0;
		for (IItemHandler k : ou)
			for (int i = 0; i < k.getSlots(); i++)
				if (!k.getStackInSlot(i).isEmpty() && f.test(k.getStackInSlot(i)))
					n += k.getStackInSlot(i).getCount();
		return n;
	}

	private static void prendre(List<IItemHandler> ou, Predicate<ItemStack> f, int n) {
		for (IItemHandler k : ou)
			for (int i = 0; i < k.getSlots() && n > 0; i++)
				if (!k.getStackInSlot(i).isEmpty() && f.test(k.getStackInSlot(i)))
					n -= k.extractItem(i, n, false).getCount();
	}

	/** Ce qu'il faut pour une fois : { condition, combien } deux a deux. */
	private static List<Object[]> besoins(Produit p) {
		List<Object[]> l = new ArrayList<>();
		if (p.potion()) {
			l.add(new Object[]{commun(FIOLE), 3});
			l.add(new Object[]{commun(NENUPHAR), 2});
		} else
			l.add(new Object[]{(Predicate<ItemStack>) s -> s.getItem() == Items.WHEAT_SEEDS, p == Produit.ENGRAIS ? 8 : 4});
		Item i = item(p.objet);
		l.add(new Object[]{(Predicate<ItemStack>) s -> s.getItem() == i, p.combien});
		return l;
	}

	@SuppressWarnings("unchecked")
	private static int possible(List<IItemHandler> ou, Produit p) {
		int n = 64;
		for (Object[] b : besoins(p))
			n = Math.min(n, compter(ou, (Predicate<ItemStack>) b[0]) / (Integer) b[1]);
		return n;
	}

	private int stock(ServerWorld w, Territoires.Cite c, List<IItemHandler> ou, Produit p) {
		int n = p == Produit.GRAINE ? jourGraines == Economie.jour(w) ? graines : 0 : compter(ou, p::est);
		for (int[] x : enCours.values())
			if (x[0] == p.ordinal())
				n += x[1] * p.nombre;
		if (p != Produit.GRAINE)
			for (Habitant h : c.habitants)
				for (ItemStack s : h.sac)
					if (p.est(s))
						n += s.getCount();
		return n;
	}

	// ---------------------------------------------------------------- les commandes

	/** Ce qu'il faut preparer maintenant : { produit, combien de fois }, ou null. */
	int[] commande(ServerWorld w, Territoires.Cite c, Chantier ch, StringBuilder manque) {
		List<IItemHandler> ou = Bibliotheque.reserves(w, c, ch);
		for (Produit p : ORDRE) {
			int faut = p.niveau > ch.niveauUtile() || voulu[p.ordinal()] == 0 ? 0 : voulu[p.ordinal()] - stock(w, c, ou, p);
			if (faut <= 0)
				continue;
			int n = Math.min(possible(ou, p), Math.min(SERIE, (faut + p.nombre - 1) / p.nombre));
			if (n > 0)
				return new int[]{p.ordinal(), n};
			if (manque.length() == 0)
				manque.append("Pour « ").append(p.titre).append(" », il me faut : ").append(p.recette).append(".");
		}
		return null;
	}

	@SuppressWarnings("unchecked")
	boolean prendre(ServerWorld w, Territoires.Cite c, Chantier ch, Habitant h, int[] commande) {
		List<IItemHandler> ou = Bibliotheque.reserves(w, c, ch);
		Produit p = Produit.values()[commande[0]];
		if (possible(ou, p) < commande[1] || stock(w, c, ou, p) >= voulu[p.ordinal()]) // l'autre Tortue s'en est peut-etre chargee
			return false;
		for (Object[] b : besoins(p))
			prendre(ou, (Predicate<ItemStack>) b[0], (Integer) b[1] * commande[1]);
		enCours.put(h.id, commande);
		Territoires.garder(w.getServer());
		return true;
	}

	/** Ce qu'elle prepare ; elle reprend l'ouvrage d'une Tortue partie. */
	int[] enCours(Territoires.Cite c, Habitant h) {
		if (!enCours.containsKey(h.id))
			for (Integer n : new ArrayList<>(enCours.keySet()))
				if (c.habitants.stream().noneMatch(x -> x.id == n && x.poste == h.poste)) {
					enCours.put(h.id, enCours.remove(n));
					break;
				}
		return enCours.get(h.id);
	}

	/** C'est pret : tout va dans les coffres. */
	void finir(ServerWorld w, Territoires.Cite c, Chantier ch, Habitant h) {
		int[] x = enCours.remove(h.id);
		if (x == null)
			return;
		Produit p = Produit.values()[x[0]];
		if (p == Produit.GRAINE) {
			if (jourGraines != Economie.jour(w)) {
				jourGraines = Economie.jour(w);
				graines = 0;
			}
			for (int i = 0; i < x[1]; i++) {
				ItemStack g = new ItemStack(tirer(w.rand, ch.niveauUtile()).graine());
				derniere = g.getDisplayName().getString();
				graines++;
				Bibliotheque.deposer(w, c, ch, g);
			}
		} else if (p == Produit.ENGRAIS)
			Bibliotheque.deposer(w, c, ch, new ItemStack(item("lemopemodv2:compost_verdoyant"), x[1] * p.nombre));
		else
			for (int i = 0; i < x[1] * p.nombre; i++)
				Bibliotheque.deposer(w, c, ch, p.image(ch.niveauUtile()));
		Territoires.garder(w.getServer());
	}

	/** Une plante du mod au hasard ; les plus rares seulement au niveau 2. */
	private static Espece tirer(Random r, int niveau) {
		List<Espece> l = new ArrayList<>();
		for (Espece e : Espece.values())
			if (!e.ancienne && e.palier <= niveau + 1)
				for (int i = 0; i < (e.palier == 1 ? 2 : e.palier == 2 ? 3 : 2); i++)
					l.add(e);
		Collections.shuffle(l, r);
		return l.get(0);
	}

	// ---------------------------------------------------------------- les bassins et les champs

	boolean cueillir(ServerWorld w) {
		return cueilli != Economie.jour(w);
	}

	/** Chaque jour, les bassins donnent des nenuphars, et une fleur de lotus au niveau 2. */
	void cueillir(ServerWorld w, Territoires.Cite c, Chantier ch) {
		cueilli = Economie.jour(w);
		Bibliotheque.deposer(w, c, ch, new ItemStack(Items.LILY_PAD, 4 * ch.niveauUtile()));
		if (ch.niveauUtile() >= 2)
			Bibliotheque.deposer(w, c, ch, new ItemStack(item("lemopemodv2:fleuredelotus"), 2));
	}

	/** Les bassins soignent doucement les joueurs et les habitants tout pres, tant qu'une Tortue tient le laboratoire. */
	static void seconde(ServerWorld w, Territoires.Cite c) {
		Chantier ch = Habitants.trouver(c, Batiment.LABORATOIRE);
		if (ch == null || w.getServer().getTickCounter() % 60 >= 20 || c.habitants.stream().noneMatch(h -> h.poste == ch.id))
			return;
		BlockPos p = Caravane.place(ch, 6, 1, 1);
		if (!w.isBlockLoaded(p))
			return;
		for (net.minecraft.entity.LivingEntity e : w.getEntitiesWithinAABB(net.minecraft.entity.LivingEntity.class, new net.minecraft.util.math.AxisAlignedBB(p).grow(7, 4, 7)))
			if ((e instanceof ServerPlayerEntity || e instanceof HabitantEntity) && e.getHealth() < e.getMaxHealth() && !e.isPotionActive(Effects.REGENERATION))
				e.addPotionEffect(new EffectInstance(Effects.REGENERATION, 100, ch.niveauUtile() - 1, true, true));
	}

	boolean epandre() {
		return epandre;
	}

	/** Prend de l'engrais pour les champs. */
	int engrais(ServerWorld w, Territoires.Cite c, Chantier ch, int n) {
		List<IItemHandler> ou = Bibliotheque.reserves(w, c, ch);
		int la = Math.max(0, Math.min(n, compter(ou, Produit.ENGRAIS::est) - pourGraines(w, c, ch, ou)));
		prendre(ou, Produit.ENGRAIS::est, la);
		return la;
	}

	boolean aEngrais(ServerWorld w, Territoires.Cite c, Chantier ch) {
		List<IItemHandler> ou = Bibliotheque.reserves(w, c, ch);
		return compter(ou, Produit.ENGRAIS::est) > pourGraines(w, c, ch, ou);
	}

	/** L'engrais garde pour les graines qu'il reste a tirer aujourd'hui. */
	private int pourGraines(ServerWorld w, Territoires.Cite c, Chantier ch, List<IItemHandler> ou) {
		return Math.max(0, voulu[Produit.GRAINE.ordinal()] - stock(w, c, ou, Produit.GRAINE)) * Produit.GRAINE.combien;
	}

	void epandu() {
		epandus++;
	}

	// ---------------------------------------------------------------- la fenetre du joueur

	static boolean ouvrir(ServerPlayerEntity p, Territoires.Cite c) {
		if (!p.getUniqueID().equals(c.proprietaire))
			return false;
		CompoundNBT t = new CompoundNBT();
		t.putString("op", "ouvrir");
		demande(p, p.getServerWorld(), c, t);
		return true;
	}

	static void demande(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, CompoundNBT t) {
		Chantier ch = Habitants.trouver(c, Batiment.LABORATOIRE);
		if (ch == null)
			return;
		Laboratoire a = c.registre.laboratoire;
		if (t.getString("op").equals("voulu")) {
			Produit x = Produit.values()[Math.floorMod(t.getInt("n"), Produit.values().length)];
			int[] l = x.choix();
			int i = 0;
			while (i < l.length - 1 && l[i] != a.voulu[x.ordinal()])
				i++;
			if (x.niveau <= ch.niveauUtile())
				a.voulu[x.ordinal()] = l[(i + 1) % l.length];
			Territoires.garder(p.getServer());
		} else if (t.getString("op").equals("epandre")) {
			a.epandre = !a.epandre;
			Territoires.garder(p.getServer());
		}
		a.envoyer(p, w, c, ch, t.getString("op").equals("ouvrir"));
	}

	private void envoyer(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, Chantier ch, boolean ouvre) {
		CompoundNBT t = new CompoundNBT();
		List<IItemHandler> ou = Bibliotheque.reserves(w, c, ch);
		Produit[] l = Produit.values();
		int[] stock = new int[l.length], peut = new int[l.length];
		for (Produit x : l) {
			stock[x.ordinal()] = stock(w, c, ou, x);
			peut[x.ordinal()] = possible(ou, x) * x.nombre;
		}
		t.putBoolean("ouvre", ouvre);
		t.putLong("hotel", c.pos.toLong());
		t.putInt("niveau", ch.niveauUtile());
		t.putIntArray("voulu", voulu);
		t.putIntArray("stock", stock);
		t.putIntArray("peut", peut);
		t.putBoolean("epandre", epandre);
		t.putInt("epandus", epandus);
		t.putString("derniere", derniere);
		StringBuilder gens = new StringBuilder();
		for (Habitant h : c.habitants)
			if (h.poste == ch.id)
				gens.append(gens.length() == 0 ? "" : "   ").append(h.nom).append(" : ").append(h.activite == Habitant.Activite.TRAVAILLE && !h.fait.isEmpty() ? h.fait : h.activite.titre);
		t.putString("etat", gens.length() == 0 ? "Une Tortue est en route : elle arrive de jour, en une minute environ." : gens.toString());
		GuildeReseau.envoyer(p, GuildeReseau.LABORATOIRE, t);
	}
}
