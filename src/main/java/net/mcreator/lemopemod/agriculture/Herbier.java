package net.mcreator.lemopemod.agriculture;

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
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;

/**
 * L'herbier : chaque plante ramassee (graine ou recolte) y est notee. Clic droit pour le lire.
 * Les decouvertes sont gardees par joueur (meme apres la mort).
 */
public class Herbier extends Item {
	/** objet ramasse -> plante decouverte */
	static final Map<String, String> OBJETS = new LinkedHashMap<>();
	/** toutes les plantes, dans l'ordre de l'herbier */
	static final List<String> PLANTES = new java.util.ArrayList<>();
	static {
		for (Espece e : Espece.values()) {
			PLANTES.add(e.nom);
			OBJETS.put("graine_" + e.id, e.nom);
			OBJETS.put(e.recolte, e.nom);
		}
		String[][] anciennes = {{"Ortie", "feuilleortie", "ortieseed"}, {"Mandragore", "mandragoreitem", "mandragoreseed"},
				{"Chèvrefeuille", "fleure_chevrefeille", "feuille_chevrefeille", "chevrefeilleseed"}, {"Fleur de lune", "fleuredelunefruit", "fleuredeluneseed"},
				{"Fleur d'étoile", "fruitfleureetoile", "grainefleureetoile"}, {"Gingembre", "gingembre"}, {"Menthe", "menthefeuille", "menthegraine"},
				{"Pissenlit", "grainepicenlie", "latexpicenlie"}, {"Plante du dragon", "gemdelafleurededragon", "grainedefleurededragon"},
				{"Riz", "riz", "rizseed"}, {"Tige d'or", "tigedorfruit", "racinedetigedor"}, {"Salade", "salade", "saladeseed"},
				{"Plantain", "feuilleplantain", "plantainseed"}, {"Gogi", "gogifruit"}};
		for (String[] a : anciennes) {
			PLANTES.add(a[0]);
			for (int i = 1; i < a.length; i++)
				OBJETS.put(a[i], a[0]);
		}
		for (Arbre a : Arbre.values()) {
			PLANTES.add(a.nom);
			OBJETS.put("pousse_" + a.id, a.nom);
			OBJETS.put(a.fruit, a.nom);
		}
	}

	public Herbier(Item.Properties p) {
		super(p.maxStackSize(1));
		setRegistryName("herbier");
	}

	static CompoundNBT notes(PlayerEntity j) {
		CompoundNBT persiste = j.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG);
		CompoundNBT h = persiste.getCompound("lemope_herbier");
		persiste.put("lemope_herbier", h);
		j.getPersistentData().put(PlayerEntity.PERSISTED_NBT_TAG, persiste);
		return h;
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
		int n = h.keySet().size();
		boolean aHerbier = false;
		for (ItemStack x : j.inventory.mainInventory)
			if (x.getItem() instanceof Herbier)
				aHerbier = true;
		if (aHerbier) {
			j.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "Herbier : " + plante + " découverte ! (" + n + "/" + PLANTES.size() + ")"), true);
			j.world.playSound(null, j.getPosition(), SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 1f, 1f);
		}
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity j, Hand main) {
		if (!w.isRemote) {
			CompoundNBT h = notes(j);
			int n = 0;
			StringBuilder ligne = new StringBuilder();
			j.sendStatusMessage(new StringTextComponent(TextFormatting.DARK_GREEN + "=== Herbier ==="), false);
			int k = 0;
			for (String p : PLANTES) {
				boolean vu = h.getBoolean(p);
				if (vu)
					n++;
				ligne.append(vu ? TextFormatting.GREEN + p : TextFormatting.DARK_GRAY + "???").append(TextFormatting.GRAY + ", ");
				if (++k % 6 == 0) {
					j.sendStatusMessage(new StringTextComponent(ligne.toString()), false);
					ligne = new StringBuilder();
				}
			}
			if (ligne.length() > 0)
				j.sendStatusMessage(new StringTextComponent(ligne.toString()), false);
			j.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Plantes découvertes : " + n + "/" + PLANTES.size()
					+ (n == PLANTES.size() ? TextFormatting.LIGHT_PURPLE + " - Herbier complet, bravo !" : "")), false);
		}
		return new ActionResult<>(ActionResultType.SUCCESS, j.getHeldItem(main));
	}

	@Override
	public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
		t.add(new StringTextComponent(TextFormatting.GRAY + "Note chaque plante que tu ramasses. Clic droit pour lire."));
	}
}
