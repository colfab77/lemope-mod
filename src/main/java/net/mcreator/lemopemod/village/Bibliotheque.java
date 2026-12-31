package net.mcreator.lemopemod.village;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.IItemHandler;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.BarrelTileEntity;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.enchantment.Enchantment;

import net.mcreator.lemopemod.magie.MagieObjets;
import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.GuildeReseau;

import java.util.List;
import java.util.ArrayList;

/**
 * La Bibliotheque des Encriers : des recherches qui ameliorent toute la cite pour toujours, et la copie des livres et parchemins que le joueur
 * met dans les tonneaux. Ses effets se lisent avec {@link #rang}. L'original et sa copie finissent dans les coffres de la bibliotheque.
 */
public final class Bibliotheque {
	/** Une recherche a trois rangs. Le rang n coute n fois les ingredients. Toujours ajouter a la fin. */
	public enum Recherche {
		OUTILS("Outils affûtés", "Les gestes du travail vont %d %% plus vite", 10, "minecraft:iron_ingot", 8, "fer"), //
		BESACE("Grandes besaces", "Chacun porte %d %% de plus avant de rentrer", 25, "minecraft:leather", 6, "cuir"), //
		CUISINE("Bonne cuisine", "Les habitants ont faim %d %% moins vite", 12, "minecraft:sugar", 16, "sucre"), //
		MORTIER("Mortier royal", "Les chantiers avancent %d %% plus vite", 25, "minecraft:clay_ball", 24, "argile"), //
		COMPTES("Livres de comptes", "L'impôt rapporte %d %% de plus", 10, "minecraft:gold_ingot", 6, "or"), //
		RENOM("Récits de voyage", "Les nouveaux arrivent %d %% plus vite", 25, "minecraft:feather", 16, "plumes");

		public final String titre;
		private final String effet, objet, nomObjet;
		final int gain, nombre;

		Recherche(String titre, String effet, int gain, String objet, int nombre, String nomObjet) {
			this.titre = titre;
			this.effet = effet;
			this.gain = gain;
			this.objet = objet;
			this.nombre = nombre;
			this.nomObjet = nomObjet;
		}

		public String effet(int rang) {
			return String.format(effet, gain * rang);
		}

		/** Ce que coute ce rang : { l'objet, combien } deux a deux. */
		Object[] cout(int rang) {
			return new Object[]{Items.PAPER, 16 * rang, Items.BOOK, 2 * rang, ForgeRegistries.ITEMS.getValue(new ResourceLocation(objet)), nombre * rang};
		}

		public String prix(int rang) {
			return 16 * rang + " papier, " + 2 * rang + " livres, " + nombre * rang + " " + nomObjet;
		}
	}

	public static final int RANGS = 3;
	/** Combien de pages a ecrire pour chaque rang : une demi-journee, une journee, deux journees environ, a un Encrier. */
	private static final int[] PAGES = {110, 220, 440};

	private final int[] rangs = new int[Recherche.values().length], pages = new int[Recherche.values().length];
	private final boolean[] paye = new boolean[Recherche.values().length];
	/** La recherche choisie par le joueur, ou -1. */
	private int voulue = -1;
	/** La copie en cours (une a la fois) : qui la fait, l'original, et ce qui reste a ecrire. */
	private int copiste;
	private ItemStack original = ItemStack.EMPTY;
	private int reste, total, copies;
	private long encre = -1;

	public void ecrire(CompoundNBT r) {
		CompoundNBT t = new CompoundNBT();
		t.putIntArray("rangs", rangs);
		t.putIntArray("pages", pages);
		int p = 0;
		for (int i = 0; i < paye.length; i++)
			p |= paye[i] ? 1 << i : 0;
		t.putInt("paye", p);
		t.putInt("voulue", voulue);
		t.putInt("copiste", copiste);
		t.put("original", original.write(new CompoundNBT()));
		t.putInt("reste", reste);
		t.putInt("total", total);
		t.putInt("copies", copies);
		t.putLong("encre", encre);
		r.put("bibliotheque", t);
	}

	public void lire(CompoundNBT r) {
		if (!r.contains("bibliotheque"))
			return;
		CompoundNBT t = r.getCompound("bibliotheque");
		int[] a = t.getIntArray("rangs"), b = t.getIntArray("pages");
		System.arraycopy(a, 0, rangs, 0, Math.min(a.length, rangs.length));
		System.arraycopy(b, 0, pages, 0, Math.min(b.length, pages.length));
		for (int i = 0; i < paye.length; i++)
			paye[i] = (t.getInt("paye") >> i & 1) != 0;
		voulue = Math.min(t.getInt("voulue"), rangs.length - 1);
		copiste = t.getInt("copiste");
		original = ItemStack.read(t.getCompound("original"));
		reste = t.getInt("reste");
		total = t.getInt("total");
		copies = t.getInt("copies");
		encre = t.getLong("encre");
	}

	public int rang(Recherche x) {
		return rangs[x.ordinal()];
	}

	/** Le gain total de cette recherche, en %. */
	public int gain(Recherche x) {
		return rang(x) * x.gain;
	}

	/** Une bibliotheque tenue par un Encrier prete ses livres a toute la cite. */
	static boolean ouverte(Territoires.Cite c) {
		Chantier ch = Habitants.trouver(c, Batiment.BIBLIOTHEQUE);
		return ch != null && c.habitants.stream().anyMatch(h -> h.poste == ch.id);
	}

	// ---------------------------------------------------------------- les reserves

	/** Les tonneaux de la bibliotheque gardent les originaux ; ailleurs, un tonneau est une reserve comme une autre. */
	private static boolean original(Chantier ch, TileEntity t) {
		return ch.bat == Batiment.BIBLIOTHEQUE && t instanceof BarrelTileEntity;
	}

	/** Ou il se sert : l'entrepot et les coffres de la bibliotheque, jamais ses tonneaux (ce sont les originaux du joueur). */
	static List<IItemHandler> reserves(ServerWorld w, Territoires.Cite c, Chantier ch) {
		List<IItemHandler> l = new ArrayList<>();
		Chantier e = Habitants.trouver(c, Batiment.ENTREPOT);
		if (e != null && Terrain.charge(w, e))
			l.addAll(Metiers.stocks(w, e));
		for (TileEntity t : Habitants.coffres(w, ch))
			if (!original(ch, t))
				l.add(Habitants.cases(t));
		return l;
	}

	private static boolean assez(List<IItemHandler> ou, Object[] cout) {
		for (int k = 0; k < cout.length; k += 2) {
			int n = 0;
			for (IItemHandler x : ou)
				for (int i = 0; i < x.getSlots(); i++)
					if (x.getStackInSlot(i).getItem() == cout[k])
						n += x.getStackInSlot(i).getCount();
			if (n < (Integer) cout[k + 1])
				return false;
		}
		return true;
	}

	private static boolean payer(List<IItemHandler> ou, Object[] cout) {
		if (!assez(ou, cout))
			return false;
		for (int k = 0; k < cout.length; k += 2) {
			int n = (Integer) cout[k + 1];
			for (IItemHandler x : ou)
				for (int i = 0; i < x.getSlots() && n > 0; i++)
					if (x.getStackInSlot(i).getItem() == cout[k])
						n -= x.extractItem(i, n, false).getCount();
		}
		return true;
	}

	/** Dans les coffres de la bibliotheque, sinon a l'entrepot, sinon devant la porte. */
	static void deposer(ServerWorld w, Territoires.Cite c, Chantier ch, ItemStack s) {
		for (TileEntity t : Habitants.coffres(w, ch))
			if (!original(ch, t) && !s.isEmpty()) {
				s = ItemHandlerHelper.insertItemStacked(Habitants.cases(t), s, false);
				t.markDirty();
			}
		Chantier e = Habitants.trouver(c, Batiment.ENTREPOT);
		if (!s.isEmpty() && e != null && Terrain.charge(w, e))
			s = Metiers.ranger(w, e, s);
		if (!s.isEmpty())
			InventoryHelper.spawnItemStack(w, ch.devant().getX(), ch.devant().getY() + 1, ch.devant().getZ(), s);
	}

	// ---------------------------------------------------------------- l'encre

	boolean encrer(ServerWorld w) {
		return encre != Economie.jour(w);
	}

	void encrer(ServerWorld w, Territoires.Cite c, Chantier ch) {
		encre = Economie.jour(w);
		deposer(w, c, ch, new ItemStack(Items.INK_SAC, 4 * ch.niveauUtile()));
	}

	// ---------------------------------------------------------------- les recherches

	/** La recherche a poursuivre, ou null. */
	Recherche etude(int niveau) {
		return voulue < 0 || !permis(voulue, niveau) ? null : Recherche.values()[voulue];
	}

	/** Le dernier rang demande une bibliotheque de niveau 2. */
	private boolean permis(int i, int niveau) {
		return rangs[i] < (niveau >= 2 ? RANGS : RANGS - 1);
	}

	boolean payee(Recherche x) {
		return paye[x.ordinal()];
	}

	String prix(Recherche x) {
		return x.prix(rang(x) + 1);
	}

	boolean peutPayer(ServerWorld w, Territoires.Cite c, Chantier ch, Recherche x) {
		return assez(reserves(w, c, ch), x.cout(rang(x) + 1));
	}

	void payer(ServerWorld w, Territoires.Cite c, Chantier ch, Recherche x) {
		if (!payee(x) && payer(reserves(w, c, ch), x.cout(rang(x) + 1))) {
			paye[x.ordinal()] = true;
			Territoires.garder(w.getServer());
		}
	}

	/** Une page de plus. Vrai quand la recherche est finie. */
	boolean etudier(ServerWorld w, Territoires.Cite c, Recherche x) {
		int i = x.ordinal();
		if (!paye[i] || rangs[i] >= RANGS || ++pages[i] < PAGES[rangs[i]])
			return false;
		pages[i] = 0;
		paye[i] = false;
		rangs[i]++;
		voulue = -1;
		Territoires.garder(w.getServer());
		ServerPlayerEntity p = w.getServer().getPlayerList().getPlayerByUUID(c.proprietaire);
		if (p != null)
			p.sendMessage(new StringTextComponent(TextFormatting.GOLD + "✦ " + TextFormatting.YELLOW + "Recherche finie : " + x.titre + ", rang " + rangs[i] + ". " + TextFormatting.GRAY
					+ x.effet(rangs[i]) + "."), p.getUniqueID());
		return true;
	}

	// ---------------------------------------------------------------- les copies

	private static Item mod(String id) {
		return MagieObjets.item(id);
	}

	/** Ce que coute la copie : { pages a ecrire, niveau demande, objet, combien, ... }, ou null s'il ne sait pas la faire. */
	private static Object[] copie(ItemStack s) {
		String n = s.getItem().getRegistryName() == null ? "" : s.getItem().getRegistryName().getPath();
		if (s.getItem() == Items.WRITTEN_BOOK)
			return new Object[]{40, 1, Items.BOOK, 1, Items.INK_SAC, 1};
		if (s.getItem() == Items.ENCHANTED_BOOK) {
			ListNBT l = EnchantedBookItem.getEnchantments(s);
			int force = 0;
			boolean rare = false;
			for (int i = 0; i < l.size(); i++) {
				Enchantment e = ForgeRegistries.ENCHANTMENTS.getValue(ResourceLocation.tryCreate(l.getCompound(i).getString("id")));
				force += Math.max(1, l.getCompound(i).getInt("lvl"));
				rare |= e != null && e.isTreasureEnchantment();
			}
			if (force == 0)
				return null;
			return new Object[]{Math.min(440, 40 * force * (rare ? 3 : 1)), rare ? 2 : 1, Items.BOOK, 1, Items.INK_SAC, 1, Items.LAPIS_LAZULI, Math.min(64, 4 * force * (rare ? 4 : 1))};
		}
		if (n.startsWith("parchemin_ancien_"))
			return new Object[]{160, 1, Items.PAPER, 8, Items.INK_SAC, 3, Items.LAPIS_LAZULI, 24};
		if (n.startsWith("parchemin_"))
			return new Object[]{60, 1, Items.PAPER, 4, Items.INK_SAC, 1, Items.LAPIS_LAZULI, 8};
		return null;
	}

	/** Un livre enchante se nomme par son premier enchantement : ils ont tous le meme nom sinon. */
	static String nom(ItemStack s) {
		ListNBT l = s.getItem() == Items.ENCHANTED_BOOK && !s.hasDisplayName() ? EnchantedBookItem.getEnchantments(s) : new ListNBT();
		Enchantment e = l.isEmpty() ? null : ForgeRegistries.ENCHANTMENTS.getValue(ResourceLocation.tryCreate(l.getCompound(0).getString("id")));
		return e == null ? s.getDisplayName().getString() : e.getDisplayName(l.getCompound(0).getInt("lvl")).getString();
	}

	private static Object[] cout(Object[] copie) {
		return java.util.Arrays.copyOfRange(copie, 2, copie.length);
	}

	private static String dit(Object[] cout) {
		StringBuilder t = new StringBuilder();
		for (int i = 0; i < cout.length; i += 2)
			t.append(i == 0 ? "" : ", ").append(cout[i + 1]).append(" ").append(cout[i] == Items.BOOK ? "livre" : cout[i] == Items.PAPER ? "papier" : cout[i] == Items.INK_SAC ? "encre" : "lapis");
		return t.toString();
	}

	/** Le prochain original qu'il peut copier, ou EMPTY. souci : ce qui bloque, pour le dire. */
	ItemStack aCopier(ServerWorld w, Territoires.Cite c, Chantier ch, StringBuilder souci) {
		for (TileEntity t : Habitants.coffres(w, ch))
			if (t instanceof BarrelTileEntity)
				for (int i = 0; i < ((BarrelTileEntity) t).getSizeInventory(); i++) {
					ItemStack s = ((BarrelTileEntity) t).getStackInSlot(i);
					if (s.isEmpty())
						continue;
					Object[] x = copie(s);
					String nom = nom(s);
					String non = x == null ? s.getItem() == mod("page_legendaire") ? "Une page légendaire ne se copie pas." : "Je ne sais pas copier : " + nom + "."
							: (Integer) x[1] > ch.niveauUtile() ? "Pour copier « " + nom + " », il faut la bibliothèque de niveau 2."
									: !assez(reserves(w, c, ch), cout(x)) ? "Pour copier « " + nom + " », il me faut " + dit(cout(x)) + "." : null;
					if (non == null)
						return s.copy();
					if (souci.length() == 0)
						souci.append(non);
				}
		return ItemStack.EMPTY;
	}

	/** Est-ce lui qui copie ? Si le copiste est parti, il reprend sa copie. */
	boolean copie(Territoires.Cite c, Habitant h) {
		if (original.isEmpty())
			return false;
		if (copiste != h.id && c.habitants.stream().noneMatch(x -> x.id == copiste && x.poste == h.poste))
			copiste = h.id;
		return copiste == h.id;
	}

	boolean copieEnCours() {
		return !original.isEmpty();
	}

	ItemStack original() {
		return original;
	}

	boolean commencer(ServerWorld w, Territoires.Cite c, Chantier ch, Habitant h, ItemStack s) {
		Object[] x = copie(s);
		if (copieEnCours() || x == null || !payer(reserves(w, c, ch), cout(x)))
			return false;
		copiste = h.id;
		original = s.copy();
		original.setCount(1);
		reste = total = (Integer) x[0];
		Territoires.garder(w.getServer());
		return true;
	}

	/** Une ligne de plus. A la fin, l'original quitte le tonneau et rejoint sa copie dans un coffre. */
	boolean copier(ServerWorld w, Territoires.Cite c, Chantier ch) {
		if (original.isEmpty() || --reste > 0)
			return false;
		ItemStack copie = original;
		original = ItemStack.EMPTY;
		copies++;
		cherche : for (TileEntity t : Habitants.coffres(w, ch))
			if (t instanceof BarrelTileEntity) {
				IItemHandler k = Habitants.cases(t);
				for (int i = 0; i < k.getSlots(); i++)
					if (ItemStack.areItemsEqual(k.getStackInSlot(i), copie) && ItemStack.areItemStackTagsEqual(k.getStackInSlot(i), copie)) {
						deposer(w, c, ch, k.extractItem(i, 1, false));
						break cherche;
					}
			}
		deposer(w, c, ch, copie);
		Territoires.garder(w.getServer());
		return true;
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
		Chantier ch = Habitants.trouver(c, Batiment.BIBLIOTHEQUE);
		if (ch == null)
			return;
		Bibliotheque b = c.registre.bibliotheque;
		if (t.getString("op").equals("etudier")) {
			int i = Math.floorMod(t.getInt("n"), Recherche.values().length);
			if (b.permis(i, ch.niveauUtile()))
				b.voulue = b.voulue == i ? -1 : i;
			Territoires.garder(p.getServer());
		}
		b.envoyer(p, w, c, ch, t.getString("op").equals("ouvrir"));
	}

	private void envoyer(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, Chantier ch, boolean ouvre) {
		CompoundNBT t = new CompoundNBT();
		List<IItemHandler> ou = reserves(w, c, ch);
		int[] avance = new int[rangs.length], etats = new int[rangs.length];
		for (Recherche x : Recherche.values()) {
			int i = x.ordinal();
			avance[i] = rangs[i] >= RANGS ? 100 : pages[i] * 100 / PAGES[rangs[i]];
			// 0 : il manque des ingredients, 1 : tout est la, 2 : deja paye, 3 : fini, 4 : niveau 2 demande
			etats[i] = rangs[i] >= RANGS ? 3 : !permis(i, ch.niveauUtile()) ? 4 : paye[i] ? 2 : assez(ou, x.cout(rangs[i] + 1)) ? 1 : 0;
		}
		int attend = 0;
		for (TileEntity b : Habitants.coffres(w, ch))
			if (b instanceof BarrelTileEntity)
				for (int i = 0; i < ((BarrelTileEntity) b).getSizeInventory(); i++)
					attend += copie(((BarrelTileEntity) b).getStackInSlot(i)) != null ? ((BarrelTileEntity) b).getStackInSlot(i).getCount() : 0;
		StringBuilder souci = new StringBuilder();
		if (original.isEmpty())
			aCopier(w, c, ch, souci);
		t.putBoolean("ouvre", ouvre);
		t.putLong("hotel", c.pos.toLong());
		t.putIntArray("rangs", rangs);
		t.putIntArray("avance", avance);
		t.putIntArray("etats", etats);
		t.putInt("voulue", voulue);
		t.putInt("attend", attend);
		t.putInt("copies", copies);
		t.putString("souci", souci.toString());
		t.putString("copie", original.isEmpty() ? "" : nom(original));
		t.putInt("copieAvance", total == 0 ? 0 : (total - reste) * 100 / total);
		String etat = "Un Encrier est en route : il arrive de jour, en une minute environ.";
		StringBuilder gens = new StringBuilder();
		for (Habitant h : c.habitants)
			if (h.poste == ch.id)
				gens.append(gens.length() == 0 ? "" : "   ").append(h.nom).append(" : ").append(h.activite == Habitant.Activite.TRAVAILLE && !h.fait.isEmpty() ? h.fait : h.activite.titre);
		t.putString("etat", gens.length() == 0 ? etat : gens.toString());
		GuildeReseau.envoyer(p, GuildeReseau.BIBLIOTHEQUE, t);
	}
}
