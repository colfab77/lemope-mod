package net.mcreator.lemopemod.gui;

import net.minecraftforge.items.ItemHandlerHelper;

import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.IItemProvider;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.item.*;
import net.mcreator.lemopemod.block.CranedecrystalnecromancienBlock;
import net.mcreator.lemopemod.block.BlackdeathlogBlock;
import net.mcreator.lemopemod.block.AutelnecromancienBlock;

import java.util.List;
import java.util.Arrays;

/**
 * Le commerce de l'Empereur des Squelettes.
 *
 * Avant : 3 fenetres de 64 a 72 cases et 3 procedures de 2 500 lignes qui tournaient a chaque tick
 * des deux cotes (le joueur voyait parfois apparaitre des objets fantomes), 4 echanges inutilisables
 * a la page 1 (cases manquantes), et a la page 2 la robe donnait un livre de char.
 *
 * Maintenant : une liste d'offres. On clique une offre, le prix est retire de l'inventaire
 * et l'objet est donne (ou pose au sol si l'inventaire est plein). Tout est verifie sur le serveur.
 */
public final class EmpereurCommerce {
	private EmpereurCommerce() {
	}

	public static final String[] ONGLETS = {"Grimoires", "Armures", "Armes et trésors"};

	public static final class Offre {
		public final IItemProvider prix, objet;
		public final int nbPrix, nbObjet;

		Offre(int nbPrix, IItemProvider prix, int nbObjet, IItemProvider objet) {
			this.prix = prix;
			this.nbPrix = nbPrix;
			this.objet = objet;
			this.nbObjet = nbObjet;
		}

		public ItemStack prixStack() {
			return new ItemStack(prix, nbPrix);
		}

		public ItemStack objetStack() {
			return new ItemStack(objet, nbObjet);
		}
	}

	private static List<List<Offre>> offres;

	private static Offre o(int nbPrix, IItemProvider prix, IItemProvider objet) {
		return new Offre(nbPrix, prix, 1, objet);
	}

	/** Les offres de chaque onglet (memes prix qu'avant). */
	public static List<List<Offre>> offres() {
		if (offres == null) {
			Item p1 = PieceempereurdessquelettesItem.block, p2 = Pieceempereurdessquelettes2Item.block, sang = SangtereitemItem.block;
			offres = Arrays.asList(Arrays.asList( // Grimoires
					o(2, Items.BOOK, LivrenecromancieviergeItem.block), o(16, sang, LivreminionsqueletteT1Item.block),
					o(24, sang, LivreminionsqueletteT2Item.block), o(2, p2, LivreminionsqueletteT3Item.block),
					o(3, p1, LivrenecromanciemonturesquelettiqueItem.block), o(1, p2, LivrenecromanciecharsquelettiqueItem.block),
					o(2, p1, LivrenecromancienloupssquelettiqueItem.block), o(7, p1, LivrenecromancienfermiersquelettiqueItem.block),
					o(12, p2, LivrenecromancieinvocationchestsqueletiqueItem.block), o(3, p1, LivresortmaledictionnecromancienItem.block),
					o(12, p1, LivresortemprisonementnecromancieItem.block), o(10, p1, LivresortgenerateurdesqueletteultraagressifItem.block),
					o(5, p2, LivresortdrenagedevienecromancienItem.block), o(50, sang, LivresortdezonededegatnecromancienItem.block),
					o(9, p2, LivresortdetransmutationnecromancienItem.block), o(30, p2, LivrenecromanciedragonsquelettiqueItem.block),
					o(39, p2, LivrenecromancienepeesquelettiqueItem.block), o(20, p2, LivresortnecromancienarmuresquelettiqueItem.block)),
					Arrays.asList( // Armures
							o(13, p1, ArmuresquelettiquedebaseItem.helmet), o(16, p1, ArmuresquelettiquedebaseItem.body),
							o(24, p1, ArmuresquelettiquedebaseItem.legs), o(13, p1, ArmuresquelettiquedebaseItem.boots),
							o(3, p2, RobenecromancienItem.helmet), o(5, p2, RobenecromancienItem.body), o(2, p2, RobenecromancienItem.legs),
							o(7, p2, RobenecromancienItem.boots), o(8, p2, ArmuresqueletteItem.helmet), o(10, p2, ArmuresqueletteItem.body),
							o(9, p2, ArmuresqueletteItem.legs), o(8, p2, ArmuresqueletteItem.boots), o(15, p2, ArmureguerriernecomancienItem.helmet),
							o(20, sang, ArmureguerriernecomancienItem.body), o(18, p2, ArmureguerriernecomancienItem.legs),
							o(15, p2, ArmureguerriernecomancienItem.boots)),
					Arrays.asList( // Armes et tresors
							o(20, p1, LamedoublefauxnecromancieItem.block), o(12, p1, HachesquelettiqueItem.block), o(5, p2, LancesquelettiqueItem.block),
							o(5, p1, EpeesqueletiqueItem.block), o(2, p2, Epeesquelettique4Item.block), o(20, p2, Epeequeletique2Item.block),
							o(40, p2, EpeesqueletiquelegendaireItem.block), o(20, p1, Batonnecromancien1Item.block),
							o(5, p1, AmulettemananecromancienItem.block), o(10, sang, BouteildemananecromancienItem.block),
							o(10, sang, ElexirederesurectionItem.block), o(5, sang, AutelnecromancienBlock.block),
							o(5, p1, CranedecrystalnecromancienBlock.block), o(5, p1, p2), new Offre(1, p2, 5, p1), o(10, PiecetortueItem.block, p1),
							new Offre(5, sang, 10, BlackdeathlogBlock.block), o(3, PiecedelareinetortueItem.block, p2)));
		}
		return offres;
	}

	/** Combien d'exemplaires de cet objet le joueur a-t-il dans son inventaire. */
	public static int compter(PlayerEntity player, Item item) {
		int n = 0;
		for (ItemStack s : player.inventory.mainInventory)
			if (s.getItem() == item)
				n += s.getCount();
		return n;
	}

	/** Effectue un achat cote serveur, apres verification. */
	static void acheter(ServerPlayerEntity player, int onglet, int index) {
		if (onglet < 0 || onglet >= offres().size() || index < 0 || index >= offres().get(onglet).size())
			return;
		Offre offre = offres().get(onglet).get(index);
		Item prix = offre.prix.asItem();
		if (compter(player, prix) < offre.nbPrix) {
			player.sendStatusMessage(new StringTextComponent(
					TextFormatting.RED + "Il te manque de quoi payer : " + offre.nbPrix + " × " + new ItemStack(prix).getDisplayName().getString()), false);
			return;
		}
		int reste = offre.nbPrix;
		for (ItemStack s : player.inventory.mainInventory) {
			if (reste <= 0)
				break;
			if (s.getItem() == prix) {
				int pris = Math.min(reste, s.getCount());
				s.shrink(pris);
				reste -= pris;
			}
		}
		ItemHandlerHelper.giveItemToPlayer(player, offre.objetStack());
		player.container.detectAndSendChanges();
		player.openContainer.detectAndSendChanges();
		player.world.playSound(null, player.getPosX(), player.getPosY(), player.getPosZ(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
				SoundCategory.PLAYERS, 0.5f, 0.8f);
	}

	/** Fenetre de commerce : aucune case, les offres sont dessinees par l'ecran. */
	public static class Menu extends LemopeMenu {
		public final int ongletDepart;

		public Menu(ContainerType<?> type, int id, PlayerInventory inv, PacketBuffer extraData, int ongletDepart) {
			super(type, id, inv, extraData, 0, false);
			// cases du joueur cachees hors de l'ecran : elles font synchroniser l'inventaire apres chaque achat
			playerInventory(inv, -4000, -4000);
			this.ongletDepart = ongletDepart;
			this.checkDistanceToPos = true;
		}

		/** Bouton = onglet * 100 + numero de l'offre. */
		@Override
		public void onButton(ServerPlayerEntity player, int buttonId) {
			acheter(player, buttonId / 100, buttonId % 100);
		}
	}
}
