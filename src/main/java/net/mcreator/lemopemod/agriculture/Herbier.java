package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.fml.network.PacketDistributor;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.ActionResult;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.ArrayList;

/**
 * L'herbier : chaque plante ramassee (graine ou recolte) et chaque insecte attrape y est note. Clic droit : le livre illustre,
 * avec la fiche de chaque decouverte. Les decouvertes sont gardees par joueur (meme apres la mort).
 */
public class Herbier extends Item {
	/** objet ramasse -> plante decouverte */
	static final Map<String, String> OBJETS = new LinkedHashMap<>();
	/** toutes les plantes, dans l'ordre de l'herbier */
	public static final List<String> PLANTES = new ArrayList<>();
	/** plante -> objet affiche comme icone */
	public static final Map<String, String> ICONES = new LinkedHashMap<>();
	static {
		for (Espece e : Espece.values()) {
			if (e.ancienne)
				continue;
			PLANTES.add(e.nom);
			OBJETS.put("graine_" + e.id, e.nom);
			OBJETS.put(e.recolte, e.nom);
			ICONES.put(e.nom, e.recolte);
		}
		String[][] anciennes = {{"Ortie", "feuilleortie", "ortieseed"}, {"Mandragore", "mandragoreitem", "mandragoreseed"},
				{"Chèvrefeuille", "fleure_chevrefeille", "feuille_chevrefeille", "chevrefeilleseed"}, {"Fleur de lune", "fleuredelunefruit", "fleuredeluneseed"},
				{"Fleur d'étoile", "fruitfleureetoile", "grainefleureetoile"}, {"Gingembre", "gingembre"}, {"Menthe", "menthefeuille", "menthegraine"},
				{"Pissenlit", "latexpicenlie", "grainepicenlie"}, {"Plante du dragon", "gemdelafleurededragon", "grainedefleurededragon"},
				{"Riz", "riz", "rizseed"}, {"Tige d'or", "tigedorfruit", "racinedetigedor"}, {"Salade", "salade", "saladeseed"},
				{"Plantain", "feuilleplantain", "plantainseed"}, {"Gogi", "gogifruit"}};
		for (String[] a : anciennes) {
			PLANTES.add(a[0]);
			ICONES.put(a[0], a[1]);
			for (int i = 1; i < a.length; i++)
				OBJETS.put(a[i], a[0]);
		}
		for (Arbre a : Arbre.values()) {
			PLANTES.add(a.nom);
			OBJETS.put("pousse_" + a.id, a.nom);
			OBJETS.put(a.fruit, a.nom);
			ICONES.put(a.nom, a.fruit);
		}
	}

	public Herbier(Item.Properties p) {
		super(p.maxStackSize(1));
		setRegistryName("herbier");
	}

	static CompoundNBT notes(PlayerEntity j, String cle) {
		CompoundNBT persiste = j.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG);
		CompoundNBT h = persiste.getCompound(cle);
		persiste.put(cle, h);
		j.getPersistentData().put(PlayerEntity.PERSISTED_NBT_TAG, persiste);
		return h;
	}

	static CompoundNBT notes(PlayerEntity j) {
		return notes(j, "lemope_herbier");
	}

	private static boolean aHerbier(PlayerEntity j) {
		for (ItemStack x : j.inventory.mainInventory)
			if (x.getItem() instanceof Herbier)
				return true;
		return j.getHeldItemOffhand().getItem() instanceof Herbier;
	}

	/** Appele quand le joueur ramasse un objet : note la plante si elle est nouvelle. */
	public static void ramasse(PlayerEntity j, ItemStack s) {
		String plante = OBJETS.get(Recettes.id(s.getItem()));
		if (plante == null)
			return;
		CompoundNBT h = notes(j);
		if (h.getBoolean(plante))
			return;
		h.putBoolean(plante, true);
		if (aHerbier(j)) {
			j.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "Herbier : " + plante + " découverte ! (" + h.keySet().size() + "/" + PLANTES.size()
					+ ")"), true);
			j.world.playSound(null, j.getPosition(), SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 1f, 1f);
		}
	}

	/** Un insecte attrape ou ne dans une ruche : il entre dans l'herbier. */
	public static void decouvreInsecte(PlayerEntity j, Insecte e) {
		CompoundNBT h = notes(j, "lemope_insectes");
		if (h.getBoolean(e.id))
			return;
		h.putBoolean(e.id, true);
		if (aHerbier(j))
			j.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Herbier : " + e.nom + " notée ! (" + h.keySet().size() + "/"
					+ Insecte.values().length + " insectes)"), false);
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity j, Hand main) {
		if (!w.isRemote && j instanceof ServerPlayerEntity) {
			CompoundNBT h = notes(j);
			List<String> plantes = new ArrayList<>();
			for (String p : PLANTES)
				if (h.getBoolean(p))
					plantes.add(p);
			CompoundNBT hi = notes(j, "lemope_insectes");
			List<String> insectes = new ArrayList<>();
			for (Insecte e : Insecte.values())
				if (hi.getBoolean(e.id))
					insectes.add(e.id);
			Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity) j), new Apiculture.HerbierPaquet(plantes, insectes));
			w.playSound(null, j.getPosition(), SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 1f, 1f);
		}
		return new ActionResult<>(ActionResultType.SUCCESS, j.getHeldItem(main));
	}

	// ------------------------------------------------------------------ fiches

	private static String nomCroisement(String id) {
		Espece e = Espece.parId(id);
		if (e != null)
			return e.nom;
		for (String[] a : Croisements.ANCIENNES)
			if (a[0].equals(id))
				return a[3];
		return id;
	}

	/** La fiche d'une plante : lignes de texte (le code couleur § est permis). */
	public static List<String> fiche(String plante) {
		List<String> l = new ArrayList<>();
		for (Espece e : Espece.values()) {
			if (e.ancienne || !e.nom.equals(plante))
				continue;
			l.add("§2Culture" + (e.haute ? " haute (2 blocs, tuteur)" : ""));
			if (e.palier == 1)
				l.add("Graine trouvée en arrachant les herbes hautes, ou dans les coffres.");
			for (Object[] r : Croisements.RECETTES)
				if (r[2].equals(e.id))
					l.add("Croisement : " + nomCroisement((String) r[0]) + " × " + nomCroisement((String) r[1]) + " (" + Math.round((float) r[3] * 100)
							+ " %)");
			if (e.lumiere > 0)
				l.add("A besoin de lumière (" + e.lumiere + " au moins).");
			l.add("Récolte : " + e.recolteMin + " à " + e.recolteMax + " par plant.");
			ajoutUsages(l, e.recolte);
			if (e == Espece.LAVANDE || e == Espece.ORCHIDEE || e == Espece.LYS_GIVRE || e == Espece.ROSE_DRAGON || e == Espece.CAMOMILLE)
				l.add("§6Mellifère : les abeilles l'adorent.");
			return l;
		}
		for (Arbre a : Arbre.values()) {
			if (!a.nom.equals(plante))
				continue;
			l.add("§2Arbre fruitier");
			l.add("Plante la pousse : l'arbre grandit et donne " + a.fruitsMin + " à " + a.fruitsMax + " fruits à la fois.");
			l.add("§6En fleur, il nourrit les abeilles.");
			return l;
		}
		l.add("§2Ancienne plante du monde de Lemope");
		String icone = ICONES.get(plante);
		if (icone != null)
			ajoutUsages(l, icone);
		l.add("Sème-la sur un tuteur : ses qualités s'améliorent et elle se croise.");
		return l;
	}

	private static void ajoutUsages(List<String> l, String objet) {
		String e = Recettes.ALAMBIC.get(objet);
		if (e != null)
			l.add("§5Alambic : essence de " + Recettes.NOMS_ESSENCES[Recettes.ESSENCES.indexOf(e)].toLowerCase() + ".");
		for (String[] r : Recettes.CHAUDRON)
			for (int i = 1; i < r.length; i++)
				if (r[i].equals(objet)) {
					l.add("§5Chaudron : entre dans une potion.");
					return;
				}
	}

	/** La fiche d'un insecte. */
	public static List<String> fiche(Insecte e) {
		List<String> l = new ArrayList<>();
		l.add("§2" + e.origine);
		l.add("Climat : " + Insecte.CLIMATS[e.climat] + ", " + Insecte.HUMIDITES[e.humidite].toLowerCase() + ".");
		l.add("Travaille : " + e.activite.nom.toLowerCase() + (e.pluie ? ", même sous la pluie." : ", pas sous la pluie."));
		StringBuilder n = new StringBuilder();
		for (Fleurs.Famille f : e.nourriture)
			n.append(n.length() == 0 ? "" : ", ").append(f.nom.toLowerCase());
		l.add("Se nourrit de : " + n + " (" + e.besoin + " au moins).");
		l.add("§6Produit : " + ("*".equals(e.produit) ? "rayons (le miel dépend des fleurs)" : e.produit.replace('_', ' ')) + ".");
		for (int i = 0; i + 1 < e.extras.length; i += 2)
			l.add("§6Parfois : " + ((String) e.extras[i]).replace("minecraft:", "").replace('_', ' ') + ".");
		if (e.pollinise())
			l.add("Pollinise les cultures" + (e == Insecte.BOURDON ? " (deux fois plus)" : "") + " et ressème les fleurs.");
		return l;
	}

	@Override
	public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
		t.add(new StringTextComponent(TextFormatting.GRAY + "Note chaque plante et chaque insecte. Clic droit pour le lire."));
	}
}
