package net.mcreator.lemopemod.village;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.items.IItemHandler;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;

import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.GuildeReseau;
import net.mcreator.lemopemod.cuisine.Fumage;

import java.util.function.Predicate;
import java.util.TreeMap;
import java.util.Map;
import java.util.List;
import java.util.Arrays;
import java.util.ArrayList;

/**
 * Le Fumoir et halle de guerre des Porcins : la viande crue de la cite devient de la viande fumee, qui ne pourrit pas. Pendant un raid,
 * le Porcin sonne le cor (les defenseurs vont plus vite et frappent plus fort), nourrit les blesses et se bat avec son sanglier.
 */
public final class Fumoir {
	/** Ce qui se fume ici (voir Fumage pour le resultat). Toujours ajouter a la fin. */
	public enum Viande {
		PORC("Porc", "minecraft:porkchop"), BOEUF("Bœuf", "minecraft:beef"), MOUTON("Mouton", "minecraft:mutton"), LAPIN("Lapin", "minecraft:rabbit"), //
		POULET("Poulet", "minecraft:chicken"), MORUE("Morue", "minecraft:cod"), SAUMON("Saumon", "minecraft:salmon"), DRAGON("Dragon", "lemopemodv2:viande_dragon");

		public final String titre;
		private final String cru;

		Viande(String titre, String cru) {
			this.titre = titre;
			this.cru = cru;
		}

		Item cru() {
			Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(cru));
			return i == null ? Items.AIR : i;
		}

		public Item fume() {
			Item i = Fumage.fume(cru());
			return i == null ? Items.AIR : i;
		}
	}

	/** Le bois brule : le bois ordinaire, ou un bois qui donne son bonus a la viande. */
	public static final String[] BOIS = {"ordinaire", "cerisier", "cocotier", "bois noir"};
	private static final String[] BONUS = {null, "cerisier", "cocotier", "noir"};
	private static final int LAISSE = 0, GARDE = 1, GARDES = 16, PAR_BUCHE = 8, COR = 500, ELAN = 260;

	private final int[] choix = new int[Viande.values().length];
	private int bois, total;
	/** Au feu : numero de l'habitant, { viande, combien, bois }. */
	private final Map<Integer, int[]> enCours = new TreeMap<>();
	/** Pas sauvegarde : jusqu'a quand le cor donne de l'elan, et quand il peut sonner de nouveau (heure du monde). */
	private long elan, pret;
	private int force;
	private SanglierTrait bete;

	Fumoir() {
		Arrays.fill(choix, GARDE);
		choix[Viande.DRAGON.ordinal()] = LAISSE;
	}

	void ecrire(CompoundNBT r) {
		CompoundNBT t = new CompoundNBT(), f = new CompoundNBT();
		t.putIntArray("choix", choix);
		t.putInt("bois", bois);
		t.putInt("total", total);
		enCours.forEach((h, x) -> f.putIntArray("" + h, x));
		t.put("enCours", f);
		r.put("fumoir", t);
	}

	void lire(CompoundNBT r) {
		if (!r.contains("fumoir"))
			return;
		CompoundNBT t = r.getCompound("fumoir"), f = t.getCompound("enCours");
		int[] v = t.getIntArray("choix");
		System.arraycopy(v, 0, choix, 0, Math.min(v.length, choix.length));
		bois = Math.floorMod(t.getInt("bois"), BOIS.length);
		total = t.getInt("total");
		for (String k : f.keySet())
			if (f.getIntArray(k).length == 3 && f.getIntArray(k)[0] < choix.length)
				enCours.put(Integer.parseInt(k), f.getIntArray(k));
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

	private static Predicate<ItemStack> buche(int bois) {
		return s -> s.getItem().isIn(ItemTags.LOGS) && s.getItem().getRegistryName() != null
				&& java.util.Objects.equals(Fumage.bonus(s.getItem().getRegistryName().getPath()), BONUS[bois]);
	}

	/** De la viande a fumer ? La Tournee en ramasse dans les postes. */
	boolean aFumer(ItemStack s) {
		for (Viande v : Viande.values())
			if (choix[v.ordinal()] != LAISSE && s.getItem() == v.cru())
				return true;
		return false;
	}

	/** Ce qu'il faut mettre au feu maintenant : { viande, combien, bois }, ou null. */
	int[] commande(ServerWorld w, Territoires.Cite c, Chantier ch, StringBuilder manque) {
		List<IItemHandler> ou = Bibliotheque.reserves(w, c, ch);
		int mieux = 0;
		int[] x = null;
		for (Viande v : Viande.values()) {
			int n = choix[v.ordinal()] == LAISSE ? 0 : compter(ou, s -> s.getItem() == v.cru()) - (choix[v.ordinal()] == GARDE ? GARDES : 0);
			if (n > mieux) {
				mieux = n;
				x = new int[]{v.ordinal(), Math.min(n, 16 * ch.niveauUtile()), bois};
			}
		}
		if (x == null)
			return null;
		x[1] = Math.min(x[1], compter(ou, buche(bois)) * PAR_BUCHE);
		if (x[1] > 0)
			return x;
		manque.append("J'ai de la viande, mais pas de bûches (").append(BOIS[bois]).append(") pour la fumer.");
		return null;
	}

	boolean prendre(ServerWorld w, Territoires.Cite c, Chantier ch, Habitant h, int[] x) {
		List<IItemHandler> ou = Bibliotheque.reserves(w, c, ch);
		Item cru = Viande.values()[x[0]].cru();
		int buches = (x[1] + PAR_BUCHE - 1) / PAR_BUCHE;
		if (compter(ou, s -> s.getItem() == cru) < x[1] || compter(ou, buche(x[2])) < buches) // l'autre Porcin l'a peut-etre prise
			return false;
		prendre(ou, s -> s.getItem() == cru, x[1]);
		prendre(ou, buche(x[2]), buches);
		enCours.put(h.id, x);
		Territoires.garder(w.getServer());
		return true;
	}

	/** Ce qu'il surveille ; il reprend le feu d'un Porcin parti. */
	int[] enCours(Territoires.Cite c, Habitant h) {
		if (!enCours.containsKey(h.id))
			for (Integer n : new ArrayList<>(enCours.keySet()))
				if (c.habitants.stream().noneMatch(a -> a.id == n && a.poste == h.poste)) {
					enCours.put(h.id, enCours.remove(n));
					break;
				}
		return enCours.get(h.id);
	}

	/** C'est fume. Au niveau 2, une part de plus sur quatre : rien ne se perd. */
	void finir(ServerWorld w, Territoires.Cite c, Chantier ch, Habitant h) {
		int[] x = enCours.remove(h.id);
		if (x == null)
			return;
		int n = x[1] + (ch.niveauUtile() >= 2 ? x[1] / 4 : 0);
		total += n;
		ItemStack s = new ItemStack(Viande.values()[x[0]].fume(), n);
		if (BONUS[x[2]] != null)
			s.getOrCreateTag().putString("bois", BONUS[x[2]]);
		Bibliotheque.deposer(w, c, ch, s);
		Territoires.garder(w.getServer());
	}

	// ---------------------------------------------------------------- le raid

	boolean peutSonner(ServerWorld w) {
		return w.getGameTime() >= pret || pret > w.getGameTime() + COR;
	}

	/** Combien les defenseurs frappent plus fort en ce moment. */
	float elan(ServerWorld w) {
		return w.getGameTime() < elan && elan <= w.getGameTime() + ELAN ? 1 + 0.25F * force : 1;
	}

	/** Le cor : vitesse et force autour de lui, et de la viande fumee pour les defenseurs blesses (gratuite a l'exercice). */
	void sonner(ServerWorld w, Territoires.Cite c, Chantier ch, HabitantEntity e) {
		pret = w.getGameTime() + COR;
		elan = w.getGameTime() + ELAN;
		force = Math.min(2, ch.niveauUtile());
		w.playSound(null, e.getPosition(), SoundEvents.EVENT_RAID_HORN, SoundCategory.NEUTRAL, 24, 0.9F);
		w.spawnParticle(ParticleTypes.NOTE, e.getPosX(), e.getPosY() + 2.6, e.getPosZ(), 8, 0.6, 0.3, 0.6, 1);
		AxisAlignedBB autour = e.getBoundingBox().grow(48, 24, 48);
		for (ServerPlayerEntity p : w.getEntitiesWithinAABB(ServerPlayerEntity.class, autour)) {
			p.addPotionEffect(new EffectInstance(Effects.SPEED, ELAN, 0, true, true));
			p.addPotionEffect(new EffectInstance(Effects.STRENGTH, ELAN, force - 1, true, true));
		}
		List<IItemHandler> ou = Bibliotheque.reserves(w, c, ch);
		for (HabitantEntity h : w.getEntitiesWithinAABB(HabitantEntity.class, autour, h -> h.isAlive() && h.defend())) {
			h.addPotionEffect(new EffectInstance(Effects.SPEED, ELAN, 0, true, false));
			if (h.getHealth() >= h.getMaxHealth() * 0.75F)
				continue;
			if (!c.registre.raids.exercice()) {
				if (compter(ou, Fumage::estFume) == 0)
					continue;
				prendre(ou, Fumage::estFume, 1);
			}
			h.heal(8);
			w.spawnParticle(ParticleTypes.HEART, h.getPosX(), h.getPosY() + 2, h.getPosZ(), 4, 0.4, 0.3, 0.4, 0);
			w.playSound(null, h.getPosition(), SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.NEUTRAL, 0.8F, 1);
		}
	}

	// ---------------------------------------------------------------- le sanglier de trait

	SanglierTrait bete() {
		return bete != null && bete.isAlive() ? bete : null;
	}

	/** Chaque seconde : le sanglier est la tant qu'un Porcin tient le fumoir. */
	void seconde(ServerWorld w, Territoires.Cite c) {
		if (bete != null && bete.isAlive() && w.getEntityByUuid(bete.getUniqueID()) == bete)
			return;
		Chantier ch = Habitants.trouver(c, Batiment.FUMOIR);
		if (ch == null || c.habitants.stream().noneMatch(h -> h.poste == ch.id))
			return;
		BlockPos p = Caravane.place(ch, 11, 1, 7);
		if (!w.isBlockLoaded(p))
			return;
		bete = VillageModule.sanglier.create(w);
		if (bete == null)
			return;
		bete.adopter(c, p);
		bete.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 180, 0);
		w.addEntity(bete);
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
		Chantier ch = Habitants.trouver(c, Batiment.FUMOIR);
		if (ch == null)
			return;
		Fumoir f = c.registre.fumoir;
		String op = t.getString("op");
		if (op.equals("choix")) {
			int n = Math.floorMod(t.getInt("n"), f.choix.length);
			f.choix[n] = (f.choix[n] + 1) % 3;
			Territoires.garder(p.getServer());
		} else if (op.equals("bois")) {
			f.bois = (f.bois + 1) % BOIS.length;
			Territoires.garder(p.getServer());
		}
		f.envoyer(p, w, c, ch, op.equals("ouvrir"));
	}

	private void envoyer(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, Chantier ch, boolean ouvre) {
		CompoundNBT t = new CompoundNBT();
		List<IItemHandler> ou = Bibliotheque.reserves(w, c, ch);
		int[] cru = new int[choix.length], fume = new int[choix.length];
		for (Viande v : Viande.values()) {
			cru[v.ordinal()] = compter(ou, s -> s.getItem() == v.cru());
			fume[v.ordinal()] = compter(ou, s -> s.getItem() == v.fume());
		}
		t.putBoolean("ouvre", ouvre);
		t.putLong("hotel", c.pos.toLong());
		t.putInt("niveau", ch.niveauUtile());
		t.putIntArray("choix", choix);
		t.putIntArray("cru", cru);
		t.putIntArray("fume", fume);
		t.putInt("bois", bois);
		t.putInt("buches", compter(ou, buche(bois)));
		t.putInt("total", total);
		StringBuilder gens = new StringBuilder();
		for (Habitant h : c.habitants)
			if (h.poste == ch.id)
				gens.append(gens.length() == 0 ? "" : "   ").append(h.nom).append(" : ").append(h.activite == Habitant.Activite.TRAVAILLE && !h.fait.isEmpty() ? h.fait : h.activite.titre);
		t.putString("etat", gens.length() == 0 ? "Un Porcin est en route : il arrive de jour, en une minute environ." : gens.toString());
		GuildeReseau.envoyer(p, GuildeReseau.FUMOIR, t);
	}
}
