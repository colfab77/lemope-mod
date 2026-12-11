package net.mcreator.lemopemod.nain;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.TridentItem;
import net.minecraft.item.ToolItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ArmorItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.itemgroup.ClanNainsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;
import java.util.ArrayList;

/**
 * Les runes des nains (clan de Forge-Noire).
 *
 * - Enclume runique : on y pose une arme, un outil ou une armure et une rune, puis on frappe 3 fois au bon moment
 *   (mini-jeu de rythme). Plus les coups sont justes, plus la rune est forte (niveau I, II ou III).
 * - Emplacements de runes selon le metal : 1 de base (fer...), 2 apres un renfort de ferrocendre, 3 apres un renfort de mithril.
 * - Pierres runiques posees : garde (monstres), forge (fours), beau temps (pluie).
 *
 * Les effets sont dans EffetsRunes, l'enclume dans EnclumeRuniqueBlock et EnclumeMenu, les pierres dans PierreRuneBlock.
 * Textures, modeles, recettes et noms : python3 outils/nains/runes.py
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Runes extends Lemopemodv2ModElements.ModElement {
	public static final String CLE_RUNES = "LemopeRunes";
	public static final String CLE_METAL = "LemopeMetal";
	public static final int MAX_EMPLACEMENTS = 3;

	public enum Categorie {
		ARME("Arme"), OUTIL("Outil"), ARMURE("Armure");

		public final String nom;

		Categorie(String nom) {
			this.nom = nom;
		}
	}

	public enum Rune {
		TONNERRE("tonnerre", "Tonnerre", Categorie.ARME, TextFormatting.AQUA, "Coup critique : la foudre frappe la cible.",
				"chance de foudre : 35 % / 65 % / 100 %"),
		FRACAS("fracas", "Fracas", Categorie.ARME, TextFormatting.GOLD, "Coup chargé : onde de choc autour de la cible.",
				"rayon 3 / 4 / 5 blocs"),
		BRAISE("braise", "Braise", Categorie.ARME, TextFormatting.RED, "Enflamme la cible et ronge son armure.", "feu 3 / 6 / 9 s"),
		BRISE_BOUCLIER("brise_bouclier", "Brise-bouclier", Categorie.ARME, TextFormatting.GRAY, "Brise les boucliers et perce l'armure.",
				"perce 15 % / 30 % / 45 % de l'armure"),
		FILON("filon", "Filon", Categorie.OUTIL, TextFormatting.YELLOW, "Mine toute la veine de minerai d'un coup.", "jusqu'à 8 / 16 / 32 blocs"),
		GALERIE("galerie", "Galerie", Categorie.OUTIL, TextFormatting.DARK_AQUA, "Creuse un tunnel 3×3.", "3×3 / 3×3 sur 2 de fond / 5×5"),
		FONTE("fonte", "Fonte", Categorie.OUTIL, TextFormatting.GOLD, "Le minerai sort déjà fondu.", "même effet à tous les niveaux"),
		ECHO("echo", "Écho", Categorie.OUTIL, TextFormatting.LIGHT_PURPLE, "Accroupi, l'outil en main : indique le minerai le plus proche.",
				"portée 8 / 12 / 16 blocs"),
		MONTAGNE("montagne", "Montagne", Categorie.ARMURE, TextFormatting.DARK_GRAY, "Réduit les dégâts reçus.",
				"-5 % / -10 % / -15 % par pièce (45 % max)"),
		RACINE("racine", "Racine-de-pierre", Categorie.ARMURE, TextFormatting.DARK_GREEN, "Réduit le recul : on ne te pousse plus.",
				"-30 % / -60 % / -90 % de recul par pièce"),
		ANCETRES("ancetres", "Ancêtres", Categorie.ARMURE, TextFormatting.YELLOW, "Te sauve de la mort.",
				"une fois par jour / par 3/4 de jour / par demi-jour");

		public final String id, nom, effet, niveaux;
		public final Categorie categorie;
		public final TextFormatting couleur;
		public Item item;

		Rune(String id, String nom, Categorie categorie, TextFormatting couleur, String effet, String niveaux) {
			this.id = id;
			this.nom = nom;
			this.categorie = categorie;
			this.couleur = couleur;
			this.effet = effet;
			this.niveaux = niveaux;
		}

		public static Rune de(String id) {
			for (Rune r : values())
				if (r.id.equals(id))
					return r;
			return null;
		}
	}

	/** Une rune gravee sur un objet, avec son niveau (1 a 3). */
	public static class Gravure {
		public final Rune rune;
		public final int niveau;

		public Gravure(Rune rune, int niveau) {
			this.rune = rune;
			this.niveau = niveau;
		}
	}

	public static Block enclume, pierreGarde, pierreForge, pierreBeauTemps;
	public static ContainerType<EnclumeMenu> enclumeMenu;

	public Runes(Lemopemodv2ModElements instance) {
		super(instance, 9391);
		enclumeMenu = LemopeMenu.register("enclume_runique_menu", EnclumeMenu::new);
		MinecraftForge.EVENT_BUS.register(this);
		MinecraftForge.EVENT_BUS.register(new EffetsRunes());
		MinecraftForge.EVENT_BUS.register(new PierreRuneBlock.Apparitions());
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> enclume = new EnclumeRuniqueBlock());
		elements.blocks.add(() -> pierreGarde = new PierreRuneBlock(PierreRuneBlock.Sorte.GARDE));
		elements.blocks.add(() -> pierreForge = new PierreRuneBlock(PierreRuneBlock.Sorte.FORGE));
		elements.blocks.add(() -> pierreBeauTemps = new PierreRuneBlock(PierreRuneBlock.Sorte.BEAU_TEMPS));
		elements.items.add(() -> new BlockItem(enclume, p()).setRegistryName(enclume.getRegistryName()));
		elements.items.add(() -> new ObjetPierre(pierreGarde).setRegistryName(pierreGarde.getRegistryName()));
		elements.items.add(() -> new ObjetPierre(pierreForge).setRegistryName(pierreForge.getRegistryName()));
		elements.items.add(() -> new ObjetPierre(pierreBeauTemps).setRegistryName(pierreBeauTemps.getRegistryName()));
		for (Rune r : Rune.values())
			elements.items.add(() -> r.item = new RuneItem(r).setRegistryName("rune_" + r.id));
	}

	private static Item.Properties p() {
		return new Item.Properties().group(ClanNainsItemGroup.tab);
	}

	// ------------------------------------------------------------------ objets

	public static class RuneItem extends Item {
		public final Rune rune;

		RuneItem(Rune rune) {
			super(p().maxStackSize(16));
			this.rune = rune;
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			t.add(new StringTextComponent(TextFormatting.GRAY + "Rune d'" + rune.categorie.nom.toLowerCase()));
			t.add(new StringTextComponent(rune.couleur + rune.effet));
			t.add(new StringTextComponent(TextFormatting.DARK_GRAY + "Niveaux I / II / III : " + rune.niveaux));
			t.add(new StringTextComponent(TextFormatting.GRAY + "À graver sur l'enclume runique."));
		}
	}

	static class ObjetPierre extends BlockItem {
		ObjetPierre(Block b) {
			super(b, p());
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			t.add(new StringTextComponent(TextFormatting.GOLD + ((PierreRuneBlock) getBlock()).sorte.effet));
		}
	}

	// ------------------------------------------------------------------ objets gravables

	/** Ce qu'est l'objet pour les runes (arme, outil, armure), ou null s'il ne peut pas en porter. */
	@Nullable
	public static Categorie categorie(ItemStack s) {
		if (s.isEmpty() || s.getMaxStackSize() > 1)
			return null;
		Item i = s.getItem();
		if (i instanceof ArmorItem)
			return Categorie.ARMURE;
		if (i instanceof SwordItem || i instanceof TridentItem)
			return Categorie.ARME;
		if (i instanceof ToolItem)
			return Categorie.OUTIL;
		if (s.getAttributeModifiers(EquipmentSlotType.MAINHAND).containsKey(Attributes.ATTACK_DAMAGE))
			return Categorie.ARME;
		return null;
	}

	/** Une hache est a la fois une arme et un outil. */
	public static boolean accepte(ItemStack objet, Rune r) {
		Categorie c = categorie(objet);
		if (c == null)
			return false;
		if (c == r.categorie)
			return true;
		return objet.getItem() instanceof net.minecraft.item.AxeItem && r.categorie == Categorie.ARME;
	}

	/** 1 = fer (de base), 2 = renforce au ferrocendre, 3 = renforce au mithril. */
	public static int metal(ItemStack s) {
		CompoundNBT t = s.getTag();
		return t == null ? 1 : Math.max(1, Math.min(3, t.getInt(CLE_METAL)));
	}

	public static void setMetal(ItemStack s, int m) {
		s.getOrCreateTag().putInt(CLE_METAL, m);
	}

	public static String nomMetal(int m) {
		return m >= 3 ? "mithril" : m == 2 ? "ferrocendre" : "fer";
	}

	public static List<Gravure> gravures(ItemStack s) {
		List<Gravure> l = new ArrayList<>();
		CompoundNBT t = s.getTag();
		if (t == null || !t.contains(CLE_RUNES))
			return l;
		ListNBT ln = t.getList(CLE_RUNES, 10);
		for (int i = 0; i < ln.size(); i++) {
			CompoundNBT c = ln.getCompound(i);
			Rune r = Rune.de(c.getString("id"));
			if (r != null)
				l.add(new Gravure(r, Math.max(1, Math.min(3, c.getInt("niv")))));
		}
		return l;
	}

	static void ecrire(ItemStack s, List<Gravure> l) {
		ListNBT ln = new ListNBT();
		for (Gravure g : l) {
			CompoundNBT c = new CompoundNBT();
			c.putString("id", g.rune.id);
			c.putInt("niv", g.niveau);
			ln.add(c);
		}
		s.getOrCreateTag().put(CLE_RUNES, ln);
	}

	/** Niveau de la rune sur l'objet (0 si absente). */
	public static int niveau(ItemStack s, Rune r) {
		if (s.isEmpty() || s.getTag() == null)
			return 0;
		for (Gravure g : gravures(s))
			if (g.rune == r)
				return g.niveau;
		return 0;
	}

	/** Pourquoi on ne peut pas graver cette rune sur cet objet (null = c'est possible). */
	@Nullable
	public static String refus(ItemStack objet, ItemStack rune) {
		if (objet.isEmpty())
			return "Pose une arme, un outil ou une armure.";
		if (categorie(objet) == null)
			return "Cet objet ne peut pas porter de rune.";
		if (rune.isEmpty() || !(rune.getItem() instanceof RuneItem))
			return "Pose une rune à graver.";
		Rune r = ((RuneItem) rune.getItem()).rune;
		if (!accepte(objet, r))
			return "Rune d'" + r.categorie.nom.toLowerCase() + " : elle ne va pas sur cet objet.";
		List<Gravure> l = gravures(objet);
		for (Gravure g : l)
			if (g.rune == r)
				return "Cet objet porte déjà la rune " + r.nom + ".";
		if (l.size() >= metal(objet))
			return metal(objet) < MAX_EMPLACEMENTS ? "Plus de place. Renforce l'objet (ferrocendre ou mithril)." : "Les 3 emplacements sont pris.";
		return null;
	}

	public static String romain(int n) {
		return n >= 3 ? "III" : n == 2 ? "II" : "I";
	}

	// ------------------------------------------------------------------ bulles d'aide sur les objets graves
	@SubscribeEvent
	public void bulle(ItemTooltipEvent event) {
		ItemStack s = event.getItemStack();
		CompoundNBT t = s.getTag();
		if (t == null || (!t.contains(CLE_RUNES) && !t.contains(CLE_METAL)))
			return;
		List<ITextComponent> l = event.getToolTip();
		List<Gravure> g = gravures(s);
		int pos = Math.min(1, l.size());
		l.add(pos++, new StringTextComponent(TextFormatting.GOLD + "Runes " + g.size() + "/" + metal(s) + TextFormatting.DARK_GRAY + " (" + nomMetal(metal(s))
				+ ")"));
		for (Gravure x : g)
			l.add(pos++, new StringTextComponent(x.rune.couleur + "  • " + x.rune.nom + " " + romain(x.niveau)));
	}
}
