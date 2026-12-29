package net.mcreator.lemopemod.village;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.common.Tags;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.IFormattableTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.GuildeReseau;

import java.util.Random;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.Collections;
import java.util.ArrayList;

/**
 * La caravane du Comptoir caravanier : le Fennec part le matin avec les surplus de l'entrepot que le joueur accepte de vendre, et
 * revient le lendemain avec des pieces pour le tresor et des marchandises de loin. Pendant le voyage il n'a pas de corps ; tout ce qu'il
 * faut pour le retour est garde ici (dans le registre de la cite).
 */
public final class Caravane {
	/** Ce que la caravane achete a la cite. Le prix est en pieces de cuivre pour 64. */
	public enum Famille {
		BOIS("Bois", "minecraft:oak_log", 4), PIERRE("Pierre", "minecraft:cobblestone", 2), CHARBON("Charbon", "minecraft:charcoal", 8), METAUX("Métaux", "minecraft:iron_ingot", 35), //
		LAINE("Laine et cuir", "minecraft:white_wool", 8), CULTURES("Fruits et légumes", "minecraft:carrot", 5), PLATS("Pain et fromage", "minecraft:bread", 8), //
		VIANDE("Viande et poisson", "minecraft:cooked_beef", 8);

		public final String titre, icone;
		public final int prix;

		Famille(String titre, String icone, int prix) {
			this.titre = titre;
			this.icone = icone;
			this.prix = prix;
		}
	}

	/** Ou elle va : ce qu'on y paie mieux, et ce qu'elle en rapporte. */
	public enum Destination {
		DUNES("Les Dunes", "vers les Dunes", Famille.BOIS, Famille.CULTURES, "lemopemodv2:graine_piment", 3, "lemopemodv2:graine_coton", 3, "lemopemodv2:lampe_dunes", 4, "lemopemodv2:verre_dunes", 16,
				"lemopemodv2:mosaique_oasis", 16, "minecraft:glowstone_dust", 8), //
		LAGON("Le Lagon", "vers le Lagon", Famille.PIERRE, Famille.LAINE, "lemopemodv2:noixdecocobloc", 4, "lemopemodv2:briques_nacre", 16, "minecraft:nautilus_shell", 1, "minecraft:prismarine_crystals", 8,
				"minecraft:sea_pickle", 4, "minecraft:sponge", 1), //
		NORD("Le Grand Nord", "vers le Grand Nord", Famille.VIANDE, Famille.CHARBON, "lemopemodv2:cristal_des_neiges", 12, "lemopemodv2:lampe_givre", 4, "lemopemodv2:graine_myrtille", 3,
				"lemopemodv2:graine_lys_givre", 2, "minecraft:blue_ice", 8, "lemopemodv2:hydromel_ambre", 2);

		public final String titre, vers;
		public final Famille aime1, aime2;
		private final Object[] lots;

		Destination(String titre, String vers, Famille aime1, Famille aime2, Object... lots) {
			this.titre = titre;
			this.vers = vers;
			this.aime1 = aime1;
			this.aime2 = aime2;
			this.lots = lots;
		}

		public boolean aime(Famille f) {
			return f == aime1 || f == aime2;
		}

		/** Tout ce qu'on peut en rapporter. */
		public List<ItemStack> lots() {
			List<ItemStack> l = new ArrayList<>();
			for (int i = 0; i < lots.length; i += 2) {
				Item x = ForgeRegistries.ITEMS.getValue(new ResourceLocation((String) lots[i]));
				if (x != null && x != Items.AIR)
					l.add(new ItemStack(x, (Integer) lots[i + 1]));
			}
			return l;
		}

		private boolean rapporte(String id) {
			for (int i = 0; i < lots.length; i += 2)
				if (lots[i].equals(id))
					return true;
			return false;
		}
	}

	/** Les reglages proposes : ne vend pas, puis ce qui reste toujours dans l'entrepot. */
	private static final int[] RESERVES = {-1, 64, 128, 256};
	private static final float BAISSE = 0.1F, MINIMUM = 0.5F;
	/** L'heure du retour, et celle apres laquelle on attend le lendemain. */
	private static final int RETOUR = 1000, TARD = 9000;

	/** Par famille : ce qu'on garde dans l'entrepot, ou -1 si le joueur ne veut pas vendre ; et le cours du moment. */
	public final int[] garde = new int[Famille.values().length];
	private final float[] cours = new float[Famille.values().length];
	private long jourCours = -1;
	private Destination vers = Destination.DUNES, partieVers = Destination.DUNES;
	/** Celui qui voyage (0 : personne), le jour de son depart et l'endroit d'ou il est parti. */
	private int voyageur;
	private long depart;
	private BlockPos frontiere = BlockPos.ZERO;
	/** Celui qui revient et n'a pas encore vide ses sacoches. */
	private int porteur;
	private int gain;
	private final List<ItemStack> achats = new ArrayList<>();
	private String dernier = "";
	/** Sa bete de bat, jamais sauvegardee. */
	private BeteCaravane bete;

	Caravane() {
		java.util.Arrays.fill(garde, -1);
		java.util.Arrays.fill(cours, 1);
	}

	void ecrire(CompoundNBT r) {
		CompoundNBT t = new CompoundNBT();
		t.putIntArray("garde", garde);
		int[] c = new int[cours.length];
		for (int i = 0; i < c.length; i++)
			c[i] = Math.round(cours[i] * 1000);
		t.putIntArray("cours", c);
		t.putLong("jourCours", jourCours);
		t.putInt("vers", vers.ordinal());
		t.putInt("partieVers", partieVers.ordinal());
		t.putInt("voyageur", voyageur);
		t.putLong("depart", depart);
		t.putLong("frontiere", frontiere.toLong());
		t.putInt("porteur", porteur);
		t.putInt("gain", gain);
		ListNBT l = new ListNBT();
		for (ItemStack s : achats)
			l.add(s.write(new CompoundNBT()));
		t.put("achats", l);
		t.putString("dernier", dernier);
		r.put("caravane", t);
	}

	void lire(CompoundNBT r) {
		if (!r.contains("caravane"))
			return;
		CompoundNBT t = r.getCompound("caravane");
		int[] g = t.getIntArray("garde"), c = t.getIntArray("cours");
		for (int i = 0; i < garde.length; i++) {
			if (i < g.length)
				garde[i] = g[i];
			if (i < c.length)
				cours[i] = c[i] / 1000F;
		}
		jourCours = t.getLong("jourCours");
		vers = destination(t.getInt("vers"));
		partieVers = destination(t.getInt("partieVers"));
		voyageur = t.getInt("voyageur");
		depart = t.getLong("depart");
		frontiere = BlockPos.fromLong(t.getLong("frontiere"));
		porteur = t.getInt("porteur");
		gain = t.getInt("gain");
		ListNBT l = t.getList("achats", 10);
		for (int i = 0; i < l.size(); i++) {
			ItemStack s = ItemStack.read(l.getCompound(i));
			if (!s.isEmpty())
				achats.add(s);
		}
		dernier = t.getString("dernier");
	}

	private static Destination destination(int n) {
		return Destination.values()[Math.floorMod(n, Destination.values().length)];
	}

	// ---------------------------------------------------------------- les marchandises

	/** La famille de cet objet, ou null s'il ne se vend pas (precieux, enchante, graines, ou rapporte par une caravane). */
	static Famille famille(ItemStack s) {
		if (s.isEmpty() || s.hasTag() || s.isDamageable() || s.getItem().getRegistryName() == null)
			return null;
		Item i = s.getItem();
		String id = i.getRegistryName().toString(), n = i.getRegistryName().getPath();
		for (Destination d : Destination.values())
			if (d.rapporte(id))
				return null;
		if (i.isIn(ItemTags.LOGS) || i.isIn(ItemTags.PLANKS))
			return Famille.BOIS;
		if (i.isIn(Tags.Items.COBBLESTONE) || i.isIn(Tags.Items.STONE))
			return Famille.PIERRE;
		if (i.isIn(ItemTags.COALS))
			return Famille.CHARBON;
		if (i.isIn(Tags.Items.INGOTS_IRON) || i.isIn(Tags.Items.INGOTS_GOLD) || i.isIn(Tags.Items.ORES_IRON) || i.isIn(Tags.Items.ORES_GOLD) || n.equals("coopperingot") || n.equals("lingot_argent"))
			return Famille.METAUX;
		if (i.isIn(ItemTags.WOOL) || i.isIn(Tags.Items.LEATHER) || i.isIn(Tags.Items.STRING) || n.equals("coton") || n.equals("fibre_lin"))
			return Famille.LAINE;
		if (i == Items.WHEAT || i == Items.SUGAR_CANE || i == Items.PUMPKIN)
			return Famille.CULTURES;
		if (!Habitants.mangeable(s))
			return null;
		switch (Aliment.de(s)) {
			case VIANDE :
			case POISSON :
				return Famille.VIANDE;
			case LEGUME :
			case FRUIT :
				return Famille.CULTURES;
			default :
				return Famille.PLATS;
		}
	}

	/** Ce qui partage une meme reserve : chaque sorte de nourriture a la sienne, pour que la table reste variee. */
	private static String reserve(ItemStack s, Famille f) {
		return Habitants.mangeable(s) ? "a" + Aliment.de(s).ordinal() : "f" + f.ordinal();
	}

	/** Une planche vaut un quart de buche. */
	private static float poids(ItemStack s) {
		return s.getItem().isIn(ItemTags.PLANKS) ? 0.25F : 1;
	}

	/** Combien de piles elle emporte. */
	static int charge(int niveau) {
		return niveau >= 2 ? 10 : 4;
	}

	private static Chantier entrepot(ServerWorld w, Territoires.Cite c) {
		Chantier e = Habitants.trouver(c, Batiment.ENTREPOT);
		return e != null && Terrain.charge(w, e) ? e : null;
	}

	private static Map<String, Integer> compter(ServerWorld w, Chantier e) {
		Map<String, Integer> m = new HashMap<>();
		for (IItemHandler k : Metiers.stocks(w, e))
			for (int i = 0; i < k.getSlots(); i++) {
				ItemStack s = k.getStackInSlot(i);
				Famille f = famille(s);
				if (f != null)
					m.merge(reserve(s, f), s.getCount(), Integer::sum);
			}
		return m;
	}

	/** Veut-on vendre quelque chose ? */
	boolean ouverte() {
		for (int g : garde)
			if (g >= 0)
				return true;
		return false;
	}

	/** Prend une pile de surplus dans l'entrepot, la mieux payee d'abord ; vide s'il n'y a rien en trop. */
	ItemStack surplus(ServerWorld w, Chantier e, boolean prendre) {
		Map<String, Integer> m = compter(w, e);
		ItemStack mieux = ItemStack.EMPTY;
		int combien = 0;
		float valeur = 0;
		for (IItemHandler k : Metiers.stocks(w, e))
			for (int i = 0; i < k.getSlots(); i++) {
				ItemStack s = k.getStackInSlot(i);
				Famille f = famille(s);
				if (f == null || garde[f.ordinal()] < 0)
					continue;
				int trop = Math.min(m.get(reserve(s, f)) - garde[f.ordinal()], s.getMaxStackSize());
				float v = trop * prix(f, vers) * poids(s);
				if (trop > 0 && v > valeur) {
					mieux = s.copy();
					combien = trop;
					valeur = v;
				}
			}
		if (mieux.isEmpty())
			return mieux;
		if (prendre) {
			ItemStack modele = mieux;
			combien = 0;
			for (ItemStack s : Metiers.prendre(w, e, x -> ItemStack.areItemsEqual(x, modele) && ItemStack.areItemStackTagsEqual(x, modele), Math.min(modele.getMaxStackSize(), trop(m, modele))))
				combien += s.getCount();
		}
		if (combien <= 0)
			return ItemStack.EMPTY;
		mieux.setCount(combien);
		return mieux;
	}

	private int trop(Map<String, Integer> m, ItemStack s) {
		Famille f = famille(s);
		return m.get(reserve(s, f)) - garde[f.ordinal()];
	}

	/** Le prix d'un objet la-bas, en pieces de cuivre. */
	private float prix(Famille f, Destination d) {
		return f.prix / 64F * cours[f.ordinal()] * (d.aime(f) ? 1.3F : 1);
	}

	/** Vend tout : le cours baisse a mesure. */
	private int vendre(List<ItemStack> l, int niveau) {
		float total = 0;
		for (ItemStack s : l) {
			Famille f = famille(s);
			if (f == null)
				continue;
			total += s.getCount() * poids(s) * prix(f, partieVers) * (niveau >= 2 ? 1.1F : 1);
			cours[f.ordinal()] = Math.max(MINIMUM, cours[f.ordinal()] - BAISSE * s.getCount() * poids(s) / 64F);
		}
		return Math.round(total);
	}

	// ---------------------------------------------------------------- le voyage

	boolean chargee() {
		return gain > 0 || !achats.isEmpty();
	}

	/** Est-ce lui qui revient avec les sacoches pleines ? */
	boolean porte(Habitant h) {
		return porteur == h.id && chargee();
	}

	boolean enVoyage() {
		return voyageur != 0;
	}

	BeteCaravane bete() {
		return bete != null && bete.isAlive() ? bete : null;
	}

	/** Il passe la frontiere : son sac est vendu la-bas, et il disparait jusqu'au lendemain. */
	void partir(ServerWorld w, Territoires.Cite c, Habitant h, int niveau) {
		partieVers = vers;
		int piles = h.sac.size();
		gain = vendre(h.sac, niveau);
		List<ItemStack> lots = partieVers.lots();
		Collections.shuffle(lots, new Random());
		for (int i = 0; i < lots.size() && i < (piles >= 6 ? 2 : 1); i++)
			achats.add(lots.get(i));
		h.sac.clear();
		h.activite = Habitant.Activite.VOYAGE;
		voyageur = h.id;
		depart = Economie.jour(w);
		frontiere = h.pos;
		w.playSound(null, h.pos, SoundEvents.ENTITY_LLAMA_CHEST, SoundCategory.NEUTRAL, 1, 0.9F);
		dire(w, c, new StringTextComponent(TextFormatting.GOLD + h.nom + TextFormatting.YELLOW + " part " + partieVers.vers + " avec " + piles + (piles > 1 ? " piles" : " pile") + " de marchandises. Retour demain matin."));
		Territoires.garder(w.getServer());
	}

	/** Est-il sur les routes ? Le lendemain matin, il est de retour a la frontiere. */
	boolean loin(ServerWorld w, Habitant h) {
		if (voyageur != h.id)
			return false;
		long heure = w.getDayTime() % 24000, jour = Economie.jour(w);
		if (jour < depart)
			depart = jour; // l'heure du monde a ete reculee
		if (jour <= depart || heure < RETOUR || heure > TARD) {
			h.aMange = h.aDormi = true;
			return true;
		}
		voyageur = 0;
		porteur = h.id;
		h.pos = frontiere;
		h.activite = Habitant.Activite.PLACE;
		h.faim = Math.max(h.faim, 65);
		return false;
	}

	/** Vide les sacoches : les pieces au tresor, le reste dans les coffres du comptoir ou de l'entrepot. */
	void livrer(ServerWorld w, Territoires.Cite c, String nom) {
		Chantier ch = Habitants.trouver(c, Batiment.COMPTOIR);
		IFormattableTextComponent m = new StringTextComponent(TextFormatting.GOLD + "✦ La caravane revient" + (nom.isEmpty() ? "" : " avec " + nom) + " : " + TextFormatting.WHITE + Territoires.montant(gain) + " au trésor");
		StringBuilder texte = new StringBuilder(partieVers.titre + " : " + Territoires.montant(gain));
		c.registre.eco.tresor += gain;
		for (ItemStack s : achats) {
			m.appendString(", " + s.getCount() + " ").append(s.getDisplayName());
			texte.append(", ").append(s.getCount()).append(" ").append(s.getDisplayName().getString());
			ItemStack reste = s.copy();
			for (Chantier x : new Chantier[]{ch, Habitants.trouver(c, Batiment.ENTREPOT)})
				if (x != null && !reste.isEmpty() && Terrain.charge(w, x))
					reste = Metiers.ranger(w, x, reste);
			if (!reste.isEmpty())
				net.minecraft.block.Block.spawnAsEntity(w, ch == null ? c.pos.up() : ch.devant(), reste);
		}
		dernier = texte.toString();
		gain = 0;
		porteur = 0;
		achats.clear();
		dire(w, c, m.appendString("."));
		Territoires.garder(w.getServer());
	}

	private static void dire(ServerWorld w, Territoires.Cite c, net.minecraft.util.text.ITextComponent m) {
		ServerPlayerEntity p = w.getServer().getPlayerList().getPlayerByUUID(c.proprietaire);
		if (p != null)
			p.sendMessage(m, p.getUniqueID());
	}

	private static Habitant parId(Territoires.Cite c, int id) {
		for (Habitant h : c.habitants)
			if (h.id == id)
				return h;
		return null;
	}

	/** Chaque seconde, pour chaque cite chargee : les cours remontent, la bete est la, et rien ne se perd si le marchand s'en va. */
	void seconde(ServerWorld w, Territoires.Cite c, int lits) {
		long jour = Economie.jour(w);
		if (jourCours < 0 || jour < jourCours)
			jourCours = jour;
		for (; jourCours < jour; jourCours++)
			for (int i = 0; i < cours.length; i++)
				cours[i] = Math.min(1, cours[i] + BAISSE);
		Chantier ch = Habitants.trouver(c, Batiment.COMPTOIR);
		if (voyageur != 0 && parId(c, voyageur) == null)
			voyageur = 0;
		if (voyageur == 0 && chargee()) {
			Habitant h = parId(c, porteur);
			if (h == null || ch == null || h.poste != ch.id)
				livrer(w, c, "");
		}
		if (ch == null)
			return;
		Habitant marchand = null;
		for (Habitant h : c.habitants)
			if (h.poste == ch.id && (marchand == null || h.id == porteur))
				marchand = h;
		if (marchand == null) {
			Metiers.souci(w, c, null, Aventures.civils(c) < lits ? "Un Fennec est en route vers le Comptoir caravanier." : "Le Comptoir caravanier attend un Fennec : il lui faut un lit libre.", ch.devant());
			return;
		}
		if (voyageur != 0 || bete != null && w.getEntityByUuid(bete.getUniqueID()) == bete && bete.isAlive())
			return;
		Entity corps = porteur != 0 ? w.getEntityByUuid(marchand.corps) : null;
		if (porteur != 0 && corps == null)
			return;
		BlockPos p = corps != null ? corps.getPosition() : etable(ch);
		if (!w.isBlockLoaded(p))
			return;
		bete = VillageModule.bete.create(w);
		if (bete == null)
			return;
		bete.adopter(c, etable(ch));
		bete.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 180, 0);
		w.addEntity(bete);
	}

	/** Un endroit du plan, dans le monde. */
	static BlockPos place(Chantier ch, int x, int y, int z) {
		Modele m = Modele.de(ch.bat, ch.niveauUtile());
		return m == null ? ch.devant() : ch.monde(m, new BlockPos(x, y, z));
	}

	private static BlockPos etable(Chantier ch) {
		return place(ch, 10, 1, 6);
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
		Caravane v = c.registre.caravane;
		Chantier ch = Habitants.trouver(c, Batiment.COMPTOIR);
		if (ch == null)
			return;
		String message = "";
		switch (t.getString("op")) {
			case "garde" : {
				int f = Math.floorMod(t.getInt("n"), Famille.values().length), i = 0;
				while (i < RESERVES.length - 1 && RESERVES[i] != v.garde[f])
					i++;
				v.garde[f] = RESERVES[(i + 1) % RESERVES.length];
				break;
			}
			case "vers" :
				v.vers = destination(t.getInt("n"));
				break;
			case "changer" : {
				int n = Territoires.bourse(p);
				Territoires.payer(p, 0); // la monnaie est rendue avec les plus grosses pieces
				message = n == 0 ? "Tu n'as pas de pièces sur toi." : "Tes pièces sont changées : " + Territoires.montant(n) + ".";
				break;
			}
			default :
		}
		Territoires.garder(p.getServer());
		v.envoyer(p, w, c, ch, message, t.getString("op").equals("ouvrir"));
	}

	private void envoyer(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, Chantier ch, String message, boolean ouvre) {
		CompoundNBT t = new CompoundNBT();
		int n = Famille.values().length;
		int[] stock = new int[n], trop = new int[n], prix = new int[n * Destination.values().length];
		Chantier e = entrepot(w, c);
		if (e != null) {
			Map<String, Integer> m = compter(w, e);
			Map<String, Famille> familles = new HashMap<>();
			for (IItemHandler k : Metiers.stocks(w, e))
				for (int i = 0; i < k.getSlots(); i++) {
					Famille f = famille(k.getStackInSlot(i));
					if (f != null)
						familles.put(reserve(k.getStackInSlot(i), f), f);
				}
			m.forEach((cle, x) -> {
				int f = familles.get(cle).ordinal();
				stock[f] += x;
				trop[f] += garde[f] < 0 ? 0 : Math.max(0, x - garde[f]);
			});
		}
		for (Destination d : Destination.values())
			for (Famille f : Famille.values())
				prix[d.ordinal() * n + f.ordinal()] = Math.round(prix(f, d) * 64 * (ch.niveauUtile() >= 2 ? 1.1F : 1) * 10); // en dixiemes de piece
		t.putBoolean("ouvre", ouvre);
		t.putLong("hotel", c.pos.toLong());
		t.putBoolean("entrepot", e != null);
		t.putIntArray("stock", stock);
		t.putIntArray("trop", trop);
		t.putIntArray("prix", prix);
		t.putIntArray("garde", garde);
		t.putInt("vers", vers.ordinal());
		t.putInt("charge", charge(ch.niveauUtile()));
		t.putInt("bourse", Territoires.bourse(p));
		t.putInt("tresor", c.registre.eco.tresor);
		t.putString("message", message);
		t.putString("dernier", dernier);
		Habitant qui = parId(c, voyageur);
		String etat = "Aucun Fennec ne tient le comptoir pour l'instant.";
		for (Habitant h : c.habitants)
			if (h.poste == ch.id && qui == null)
				etat = h.nom + " : " + (h.activite == Habitant.Activite.TRAVAILLE && !h.fait.isEmpty() ? h.fait : h.activite.titre);
		t.putString("etat", qui != null ? qui.nom + " est en route " + partieVers.vers + ", retour demain matin." : etat);
		GuildeReseau.envoyer(p, GuildeReseau.CARAVANE, t);
	}
}
