package net.mcreator.lemopemod.village;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.items.IItemHandler;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.GuildeReseau;

import java.util.function.Predicate;
import java.util.TreeMap;
import java.util.Map;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

/**
 * La Filature : l'Arachne file sa soie chaque jour, tisse ce que le joueur demande a la couleur de la cite, et tend sur les murs des
 * filets qui tombent sur les pillards pendant un raid.
 */
public final class Filature {
	/** Les teintes, dans l'ordre de Minecraft. */
	private static final String[] TEINTES = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
	public static final String[] COULEURS = {"blanc", "orange", "magenta", "bleu clair", "jaune", "vert clair", "rose", "gris", "gris clair", "turquoise", "violet", "bleu", "marron", "vert", "rouge", "noir"};
	/** Les motifs des bannieres : leurs calques, dans les noms courts de Minecraft. */
	private static final String[][] CALQUES = {{"cr", "mc"}, {"sku"}, {"flo"}, {"mr", "bo"}, {"glb"}, {}};
	public static final String[] MOTIFS = {"araignée", "crâne", "fleur", "losange", "globe", "uni"};
	private static final String PRIS = "lemope_filet";
	private static final int NOIR = 15;

	/** Ce qu'elle sait tisser. Toujours ajouter a la fin. */
	public enum Produit {
		LAINE("Laine", 1, 4, "8 ficelles"), //
		TAPIS("Tapis", 1, 8, "4 laines"), //
		LIT("Lit", 1, 1, "3 laines, 3 planches"), //
		BANNIERE("Bannière de la cité", 1, 1, "4 laines, 1 bâton"), //
		VEUVE("Tenture de la Veuve", 1, 2, "2 laines, 4 ficelles"), //
		ARGIOPE("Tenture de l'Argiope", 1, 2, "2 laines, 4 ficelles"), //
		FANTOME("Tenture du Fantôme", 2, 2, "2 laines, 4 ficelles"), //
		FILET("Filets sur les murs", 1, 4, "8 ficelles");

		public final String titre, recette;
		public final int niveau, nombre;

		Produit(String titre, int niveau, int nombre, String recette) {
			this.titre = titre;
			this.niveau = niveau;
			this.nombre = nombre;
			this.recette = recette;
		}

		int[] choix() {
			switch (this) {
				case LAINE :
				case TAPIS :
					return new int[]{0, 16, 32, 64};
				case FILET :
					return new int[]{0, 8, 16, 24};
				case VEUVE :
				case ARGIOPE :
				case FANTOME :
					return new int[]{0, 4, 8, 16};
				default :
					return new int[]{0, 1, 2, 4};
			}
		}

		/** L'objet tisse, a cette couleur. */
		public ItemStack image(int couleur, int motif) {
			switch (this) {
				case LAINE :
					return new ItemStack(item("minecraft:" + TEINTES[couleur] + "_wool"));
				case TAPIS :
					return new ItemStack(item("minecraft:" + TEINTES[couleur] + "_carpet"));
				case LIT :
					return new ItemStack(item("minecraft:" + TEINTES[couleur] + "_bed"));
				case BANNIERE :
					return banniere(couleur, motif);
				case FILET :
					return new ItemStack(Items.COBWEB);
				default :
					return new ItemStack(item("lemopemodv2:tenture_" + name().toLowerCase(java.util.Locale.ROOT)));
			}
		}
	}

	private static final Produit[] ORDRE = {Produit.FILET, Produit.LAINE, Produit.TAPIS, Produit.LIT, Produit.BANNIERE, Produit.VEUVE, Produit.ARGIOPE, Produit.FANTOME};
	private static final int SERIE = 2;

	private final int[] voulu = new int[Produit.values().length];
	/** La laine et la soie sont prises : numero de l'habitant, { produit, combien de fois, couleur }. */
	private final Map<Integer, int[]> enCours = new TreeMap<>();
	/** Les toiles tombees sur les pillards : ou, et jusqu'a quand. Elles disparaissent toutes seules. */
	private final Map<Long, Long> toiles = new TreeMap<>();
	private int couleur = 14, motif, filets, aTendre, lances;
	private long recolte = -1;

	Filature() {
		voulu[Produit.FILET.ordinal()] = 8;
	}

	void ecrire(CompoundNBT r) {
		CompoundNBT t = new CompoundNBT(), f = new CompoundNBT();
		t.putIntArray("voulu", voulu);
		enCours.forEach((h, x) -> f.putIntArray("" + h, x));
		t.put("enCours", f);
		List<Long> l = new ArrayList<>();
		toiles.forEach((p, q) -> {
			l.add(p);
			l.add(q);
		});
		t.putLongArray("toiles", l);
		t.putIntArray("etat", new int[]{couleur, motif, filets, aTendre, lances});
		t.putLong("recolte", recolte);
		r.put("filature", t);
	}

	void lire(CompoundNBT r) {
		if (!r.contains("filature"))
			return;
		CompoundNBT t = r.getCompound("filature"), f = t.getCompound("enCours");
		int[] v = t.getIntArray("voulu"), e = t.getIntArray("etat");
		System.arraycopy(v, 0, voulu, 0, Math.min(v.length, voulu.length));
		for (String k : f.keySet())
			if (f.getIntArray(k).length == 3 && f.getIntArray(k)[0] < Produit.values().length)
				enCours.put(Integer.parseInt(k), f.getIntArray(k));
		long[] l = t.getLongArray("toiles");
		for (int i = 0; i + 1 < l.length; i += 2)
			toiles.put(l[i], l[i + 1]);
		if (e.length == 5) {
			couleur = Math.floorMod(e[0], TEINTES.length);
			motif = Math.floorMod(e[1], MOTIFS.length);
			filets = e[2];
			aTendre = e[3];
			lances = e[4];
		}
		recolte = t.getLong("recolte");
	}

	private static Item item(String id) {
		Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		return i == null ? Items.AIR : i;
	}

	/** La banniere de la cite : le motif en noir, ou en blanc sur une couleur sombre. */
	private static ItemStack banniere(int couleur, int motif) {
		ItemStack s = new ItemStack(item("minecraft:" + TEINTES[couleur] + "_banner"));
		if (CALQUES[motif].length == 0)
			return s;
		ListNBT l = new ListNBT();
		for (String c : CALQUES[motif]) {
			CompoundNBT x = new CompoundNBT();
			x.putString("Pattern", c);
			x.putInt("Color", couleur == NOIR || couleur == 7 ? 0 : NOIR);
			l.add(x);
		}
		s.getOrCreateChildTag("BlockEntityTag").put("Patterns", l);
		return s;
	}

	// ---------------------------------------------------------------- les reserves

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

	/** La laine blanche se teint toute seule ; elle ne touche pas aux autres couleurs. */
	private Predicate<ItemStack> laine() {
		Item i = Produit.LAINE.image(couleur, 0).getItem();
		return s -> s.getItem() == i || s.getItem() == Items.WHITE_WOOL;
	}

	/** Ce qu'il faut pour une fois : { condition, combien } deux a deux. */
	private List<Object[]> besoins(Produit p) {
		List<Object[]> l = new ArrayList<>();
		int laine = p == Produit.TAPIS || p == Produit.BANNIERE ? 4 : p == Produit.LIT ? 3 : p == Produit.LAINE || p == Produit.FILET ? 0 : 2;
		int ficelle = p == Produit.LAINE || p == Produit.FILET ? 8 : laine == 2 ? 4 : 0;
		if (laine > 0)
			l.add(new Object[]{laine(), laine});
		if (ficelle > 0)
			l.add(new Object[]{(Predicate<ItemStack>) s -> s.getItem() == Items.STRING, ficelle});
		if (p == Produit.LIT)
			l.add(new Object[]{(Predicate<ItemStack>) s -> ItemTags.PLANKS.contains(s.getItem()), 3});
		if (p == Produit.BANNIERE)
			l.add(new Object[]{(Predicate<ItemStack>) s -> s.getItem() == Items.STICK, 1});
		return l;
	}

	@SuppressWarnings("unchecked")
	private int possible(List<IItemHandler> ou, Produit p) {
		int n = 64;
		for (Object[] b : besoins(p))
			n = Math.min(n, compter(ou, (Predicate<ItemStack>) b[0]) / (Integer) b[1]);
		return n;
	}

	private int stock(Territoires.Cite c, List<IItemHandler> ou, Produit p) {
		ItemStack x = p.image(couleur, motif);
		Predicate<ItemStack> f = s -> s.getItem() == x.getItem() && (p != Produit.BANNIERE || ItemStack.areItemStackTagsEqual(s, x));
		int n = p == Produit.FILET ? filets + aTendre : compter(ou, f);
		for (int[] q : enCours.values())
			if (q[0] == p.ordinal())
				n += q[1] * p.nombre;
		if (p != Produit.FILET)
			for (Habitant h : c.habitants)
				for (ItemStack s : h.sac)
					if (!s.isEmpty() && f.test(s))
						n += s.getCount();
		return n;
	}

	// ---------------------------------------------------------------- les commandes

	/** Ce qu'il faut tisser maintenant : { produit, combien de fois }, ou null. */
	int[] commande(ServerWorld w, Territoires.Cite c, Chantier ch, StringBuilder manque) {
		List<IItemHandler> ou = Bibliotheque.reserves(w, c, ch);
		for (Produit p : ORDRE) {
			int faut = p.niveau > ch.niveauUtile() || voulu[p.ordinal()] == 0 ? 0 : voulu[p.ordinal()] - stock(c, ou, p);
			if (faut <= 0 || p == Produit.FILET && faut < p.nombre)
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
		if (possible(ou, p) < commande[1] || stock(c, ou, p) >= voulu[p.ordinal()]) // l'autre Arachne s'en est peut-etre chargee
			return false;
		for (Object[] b : besoins(p))
			prendre(ou, (Predicate<ItemStack>) b[0], (Integer) b[1] * commande[1]);
		enCours.put(h.id, new int[]{commande[0], commande[1], couleur});
		Territoires.garder(w.getServer());
		return true;
	}

	/** Ce qu'elle tisse ; elle reprend l'ouvrage d'une Arachne partie. */
	int[] enCours(Territoires.Cite c, Habitant h) {
		if (!enCours.containsKey(h.id))
			for (Integer n : new ArrayList<>(enCours.keySet()))
				if (c.habitants.stream().noneMatch(x -> x.id == n && x.poste == h.poste)) {
					enCours.put(h.id, enCours.remove(n));
					break;
				}
		return enCours.get(h.id);
	}

	/** C'est tisse : tout va dans les coffres, sauf les filets, qu'il faut aller tendre. */
	void finir(ServerWorld w, Territoires.Cite c, Chantier ch, Habitant h) {
		int[] x = enCours.remove(h.id);
		if (x == null)
			return;
		Produit p = Produit.values()[x[0]];
		if (p == Produit.FILET)
			aTendre += x[1] * p.nombre;
		else
			for (int i = 0; i < x[1]; i++) {
				ItemStack s = p.image(Math.floorMod(x[2], TEINTES.length), motif);
				s.setCount(p.nombre);
				Bibliotheque.deposer(w, c, ch, s);
			}
		Territoires.garder(w.getServer());
	}

	boolean recolter(ServerWorld w) {
		return recolte != Economie.jour(w);
	}

	/** Chaque jour, l'Arachne file sa propre soie. */
	void recolter(ServerWorld w, Territoires.Cite c, Chantier ch) {
		recolte = Economie.jour(w);
		Bibliotheque.deposer(w, c, ch, new ItemStack(Items.STRING, 24 * ch.niveauUtile()));
	}

	// ---------------------------------------------------------------- les filets

	int aTendre() {
		return aTendre;
	}

	void tendre(ServerWorld w) {
		filets += aTendre;
		aTendre = 0;
		Territoires.garder(w.getServer());
	}

	/** Ou tendre les filets : a une porte des murs, sinon devant ce que les pillards visent. */
	static BlockPos ouTendre(ServerWorld w, Territoires.Cite c) {
		List<BlockPos> l = Murs.portes(c);
		BlockPos p = l.isEmpty() ? Raids.cible(c) : l.get(w.rand.nextInt(l.size()));
		return new BlockPos(p.getX(), w.isBlockLoaded(p) ? Terrain.sol(w, p.getX(), p.getZ()) + 1 : p.getY(), p.getZ());
	}

	/** Ce pillard est-il encore pris dans un filet ? */
	static boolean pris(LivingEntity e) {
		return e.getPersistentData().getLong(PRIS) > e.world.getGameTime();
	}

	private static boolean sousUnFilet(Territoires.Cite c, BlockPos p, boolean murs, BlockPos but) {
		if (!murs)
			return p.distanceSq(but) < 64;
		for (int x = -3; x <= 3; x++)
			for (int z = -3; z <= 3; z++)
				if (Murs.mur(c, p.getX() + x, p.getZ() + z) != null)
					return true;
		return false;
	}

	/** Une fois par seconde : les vieilles toiles s'en vont, et les filets tombent sur les pillards qui touchent aux murs. */
	void seconde(ServerWorld w, Territoires.Cite c) {
		long t = w.getGameTime();
		for (Iterator<Map.Entry<Long, Long>> it = toiles.entrySet().iterator(); it.hasNext();) {
			Map.Entry<Long, Long> x = it.next();
			BlockPos p = BlockPos.fromLong(x.getKey());
			if (x.getValue() > t || !w.isBlockLoaded(p))
				continue;
			if (w.getBlockState(p).getBlock() == Blocks.COBWEB)
				w.setBlockState(p, Blocks.AIR.getDefaultState(), 3);
			it.remove();
		}
		if (filets <= 0 || !c.registre.raids.combat())
			return;
		Chantier ch = Habitants.trouver(c, Batiment.FILATURE);
		if (ch == null)
			return;
		boolean murs = !Murs.portes(c).isEmpty();
		int duree = ch.niveauUtile() >= 2 ? 240 : 160;
		for (LivingEntity e : c.registre.raids.ennemis(w)) {
			BlockPos p = e.getPosition();
			// une fois pris, il n'y retombe pas tout de suite
			if (filets <= 0 || e.getPersistentData().getLong(PRIS) + 400 > t || !sousUnFilet(c, p, murs, Raids.cible(c)))
				continue;
			if (!c.registre.raids.exercice())
				filets--;
			lances++;
			e.getPersistentData().putLong(PRIS, t + duree);
			e.addPotionEffect(new EffectInstance(Effects.SLOWNESS, duree, 3, false, false));
			if (w.isAirBlock(p)) {
				w.setBlockState(p, Blocks.COBWEB.getDefaultState(), 3);
				toiles.put(p.toLong(), t + duree);
			}
			w.spawnParticle(ParticleTypes.CLOUD, e.getPosX(), e.getPosY() + 1.4, e.getPosZ(), 14, 0.6, 0.5, 0.6, 0.01);
			w.playSound(null, p, SoundEvents.ENTITY_SPIDER_AMBIENT, SoundCategory.NEUTRAL, 1, 1.5F);
			Territoires.garder(w.getServer());
		}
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
		Chantier ch = Habitants.trouver(c, Batiment.FILATURE);
		if (ch == null)
			return;
		Filature a = c.registre.filature;
		String op = t.getString("op");
		if (op.equals("voulu")) {
			Produit x = Produit.values()[Math.floorMod(t.getInt("n"), Produit.values().length)];
			int[] l = x.choix();
			int i = 0;
			while (i < l.length - 1 && l[i] != a.voulu[x.ordinal()])
				i++;
			if (x.niveau <= ch.niveauUtile())
				a.voulu[x.ordinal()] = l[(i + 1) % l.length];
		} else if (op.equals("couleur"))
			a.couleur = Math.floorMod(a.couleur + (t.getInt("n") < 0 ? -1 : 1), TEINTES.length);
		else if (op.equals("motif"))
			a.motif = (a.motif + 1) % MOTIFS.length;
		Territoires.garder(p.getServer());
		a.envoyer(p, w, c, ch, op.equals("ouvrir"));
	}

	private void envoyer(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, Chantier ch, boolean ouvre) {
		CompoundNBT t = new CompoundNBT();
		List<IItemHandler> ou = Bibliotheque.reserves(w, c, ch);
		Produit[] l = Produit.values();
		int[] stock = new int[l.length], peut = new int[l.length];
		for (Produit x : l) {
			stock[x.ordinal()] = stock(c, ou, x);
			peut[x.ordinal()] = possible(ou, x) * x.nombre;
		}
		t.putBoolean("ouvre", ouvre);
		t.putLong("hotel", c.pos.toLong());
		t.putInt("niveau", ch.niveauUtile());
		t.putIntArray("voulu", voulu);
		t.putIntArray("stock", stock);
		t.putIntArray("peut", peut);
		t.putInt("couleur", couleur);
		t.putInt("motif", motif);
		t.putInt("filets", filets);
		t.putInt("lances", lances);
		t.putBoolean("murs", !Murs.portes(c).isEmpty());
		StringBuilder gens = new StringBuilder();
		for (Habitant h : c.habitants)
			if (h.poste == ch.id)
				gens.append(gens.length() == 0 ? "" : "   ").append(h.nom).append(" : ").append(h.activite == Habitant.Activite.TRAVAILLE && !h.fait.isEmpty() ? h.fait : h.activite.titre);
		t.putString("etat", gens.length() == 0 ? "Une Arachne est en route : elle arrive de jour, en une minute environ." : gens.toString());
		GuildeReseau.envoyer(p, GuildeReseau.FILATURE, t);
	}
}
