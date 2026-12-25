package net.mcreator.lemopemod.gui;

import io.netty.buffer.Unpooled;

import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.IItemProvider;
import net.minecraft.util.Hand;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.container.Container;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.tortue.ReputationTortue;
import net.mcreator.lemopemod.tortue.ComportementTortue;
import net.mcreator.lemopemod.item.*;
import net.mcreator.lemopemod.block.*;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;

import java.util.List;
import java.util.Arrays;

/**
 * Commerce de la Tribu des Tortues.
 * - Les marchands tortues : le « Marché » (produits de la tribu et de la mer), payé en pièces tortue.
 * - La Reine : le Marché, plus « Trésors de la Reine » (rang Allié minimum) et « Change », payés en pièces de la Reine.
 * La méfiance de la tribu (voir ComportementTortue) ajoute une surtaxe à chaque prix.
 */
public final class TortueCommerce {
	private TortueCommerce() {
	}

	public static final int MARCHAND = 0, REINE = 1;
	public static final String[] ONGLETS = {"Marché", "Trésors de la Reine", "Change"};
	/** Rang minimum (index de ReputationTortue.RANGS, -1 = simple membre) pour acheter dans chaque onglet. */
	public static final int[] RANG_MIN = {-1, 1, -1};

	public static final class Offre {
		public final IItemProvider prix, objet;
		public final int nbPrix, nbObjet;
		/** Rang minimum pour cette offre (en plus de celui de l'onglet), -1 = aucun. */
		public int rang = -1;

		Offre(int nbPrix, IItemProvider prix, int nbObjet, IItemProvider objet) {
			this.prix = prix;
			this.nbPrix = nbPrix;
			this.objet = objet;
			this.nbObjet = nbObjet;
		}

		Offre rang(int rang) {
			this.rang = rang;
			return this;
		}

		/** Le Dromaxe est livre vivant, apprivoise et selle (son oeuf ne sert que d'image). */
		public boolean dromaxe() {
			return objet.asItem() == DROMAXE.get();
		}

		public ItemStack objetStack() {
			ItemStack s = new ItemStack(objet, nbObjet);
			return dromaxe() ? s.setDisplayName(new StringTextComponent("Dromaxe apprivoisé et sellé")) : s;
		}
	}

	private static final java.util.function.Supplier<Item> DROMAXE = () -> net.minecraftforge.registries.ForgeRegistries.ITEMS
			.getValue(new net.minecraft.util.ResourceLocation("lemopemodv2", "dromaxe_spawn_egg"));
	private static List<List<Offre>> offres;

	private static Offre o(int nbPrix, IItemProvider prix, int nbObjet, IItemProvider objet) {
		return new Offre(nbPrix, prix, nbObjet, objet);
	}

	public static List<List<Offre>> offres() {
		if (offres == null) {
			Item pt = PiecetortueItem.block, pr = PiecedelareinetortueItem.block;
			offres = Arrays.asList(Arrays.asList( // Marche : la culture de la tribu, la mer et le jardin
					o(2, pt, 2, Sushi1Item.block), o(2, pt, 2, Sushi2Item.block), o(3, pt, 2, Sushi3gingembreItem.block),
					o(3, pt, 1, SakeItem.block), o(1, pt, 4, RizseedItem.block), o(2, pt, 3, GingembreItem.block),
					o(1, pt, 3, MenthegraineItem.block), o(2, pt, 2, MandragoreseedItem.block), o(25, pt, 1, FleuredelotusBlock.block),
					o(2, pt, 2, HibiscusrougeBlock.block), o(2, pt, 2, HibiscusbleuBlock.block), o(3, pt, 1, ChapeaudepailleItem.helmet),
					o(4, pt, 2, ZabutonredBlock.block), o(6, pt, 1, TambourtortueBlock.block), o(5, pt, 1, VasetortuepetitBlock.block),
					o(1, pt, 8, Items.KELP), o(2, pt, 4, Items.SEA_PICKLE), o(3, pt, 2, Items.SCUTE), o(2, pt, 6, Items.COD),
					o(8, pt, 1, Items.NAUTILUS_SHELL), o(10, pt, 1, DaguetortueItem.block)),
					Arrays.asList( // Tresors de la Reine
							o(2, pr, 1, PierreDeTeleportationItem.block), o(2, pr, 1, PierreDeRespirationItem.block),
							o(1, pr, 1, Items.TURTLE_HELMET), o(3, pr, 1, Items.HEART_OF_THE_SEA), o(4, pr, 1, Items.TRIDENT),
							o(1, pr, 1, PoterietributtortuereineBlock.block), o(2, pr, 1, Statuewarriortortue1Block.block),
							o(2, pr, 1, Statuewarriortortue2Block.block), o(2, pr, 3, TigedorfruitItem.block),
							o(3, pr, 1, ElexirederesurectionItem.block), o(5, pr, 1, AmulettemananecromancienItem.block),
							o(6, pr, 1, Items.CONDUIT), o(3, pr, 1, net.mcreator.lemopemod.item.BoussoleArenesItem.block),
							o(6, pr, 1, DROMAXE.get()).rang(2)),
					Arrays.asList( // Change
							o(16, pt, 1, pr), o(1, pr, 12, pt), o(5, pt, 1, Items.EMERALD), o(1, Items.EMERALD, 4, pt),
							o(3, pr, 1, PieceempereurdessquelettesItem.block)));
		}
		return offres;
	}

	/** Prix reel, surtaxe comprise. */
	public static int prix(PlayerEntity p, Offre o) {
		return o.nbPrix + ComportementTortue.surtaxe(p);
	}

	public static int compter(PlayerEntity player, Item item) {
		int n = 0;
		for (ItemStack s : player.inventory.mainInventory)
			if (s.getItem() == item)
				n += s.getCount();
		return n;
	}

	static void retirer(PlayerEntity player, Item item, int nombre) {
		for (ItemStack s : player.inventory.mainInventory) {
			if (nombre <= 0)
				break;
			if (s.getItem() == item) {
				int pris = Math.min(nombre, s.getCount());
				s.shrink(pris);
				nombre -= pris;
			}
		}
	}

	public static boolean ongletPermis(PlayerEntity p, int onglet) {
		return ReputationTortue.rang(Lemopemodv2ModVariables.pv(p).nv_tortue) >= RANG_MIN[onglet];
	}

	public static boolean offrePermise(PlayerEntity p, int onglet, Offre o) {
		return ReputationTortue.rang(Lemopemodv2ModVariables.pv(p).nv_tortue) >= Math.max(RANG_MIN[onglet], o.rang);
	}

	/** Un Dromaxe apprivoise et selle arrive a cote du joueur. */
	private static boolean livrerDromaxe(ServerPlayerEntity player) {
		net.minecraft.entity.Entity e = net.mcreator.lemopemod.entity.DromaxeEntity.entity.create(player.world);
		if (!(e instanceof net.mcreator.lemopemod.rat.MontureTribu))
			return false;
		net.mcreator.lemopemod.rat.MontureTribu d = (net.mcreator.lemopemod.rat.MontureTribu) e;
		d.setLocationAndAngles(player.getPosX(), player.getPosY(), player.getPosZ(), player.rotationYaw, 0);
		d.onInitialSpawn(player.getServerWorld(), player.world.getDifficultyForLocation(player.getPosition()), net.minecraft.entity.SpawnReason.EVENT, null, null);
		d.apprivoiser(player);
		d.poserSelle(false);
		return player.world.addEntity(d);
	}

	static void acheter(ServerPlayerEntity player, int boutique, int onglet, int index) {
		if (boutique == MARCHAND && onglet != 0)
			return;
		if (onglet < 0 || onglet >= offres().size() || index < 0 || index >= offres().get(onglet).size())
			return;
		if (!ongletPermis(player, onglet)) {
			player.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Il faut le rang « " + ReputationTortue.RANGS[RANG_MIN[onglet]]
					+ " » pour ces trésors."), true);
			return;
		}
		Offre offre = offres().get(onglet).get(index);
		if (!offrePermise(player, onglet, offre)) {
			player.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Il faut le rang « " + ReputationTortue.RANGS[offre.rang] + " »."), true);
			return;
		}
		Item prix = offre.prix.asItem();
		int n = prix(player, offre);
		if (compter(player, prix) < n) {
			player.sendStatusMessage(new StringTextComponent(
					TextFormatting.RED + "Il te manque de quoi payer : " + n + " × " + new ItemStack(prix).getDisplayName().getString()), false);
			return;
		}
		if (offre.dromaxe()) {
			if (!livrerDromaxe(player))
				return;
			player.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "Ton Dromaxe t'attend, déjà sellé. Clic droit à main vide pour le monter."), false);
		} else
			ItemHandlerHelper.giveItemToPlayer(player, offre.objetStack());
		retirer(player, prix, n);
		player.container.detectAndSendChanges();
		player.openContainer.detectAndSendChanges();
		player.world.playSound(null, player.getPosX(), player.getPosY(), player.getPosZ(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL,
				0.6f, 0.7f);
		if (Lemopemodv2ModVariables.pv(player).afiliation_tortue)
			ReputationTortue.ajouterPoints(player, ReputationTortue.POINTS_COMMERCE);
	}

	/**
	 * Clic droit sur un marchand ou sur la Reine. Renvoie true si l'interaction est traitee ici
	 * (fenetre ouverte ou refus) ; false pour laisser l'ancien echange « piece en main » se faire.
	 */
	public static boolean interagir(MobEntity tortue, PlayerEntity player, Hand hand, int boutique) {
		if (hand != Hand.MAIN_HAND)
			return true;
		if (player.world.isRemote() || !(player instanceof ServerPlayerEntity))
			return true;
		ServerPlayerEntity p = (ServerPlayerEntity) player;
		if (ComportementTortue.enColereContre(tortue, p)) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Elle ne veut pas commercer avec toi pour l'instant !"), true);
			return true;
		}
		if (boutique == REINE && !Lemopemodv2ModVariables.pv(p).afiliation_tortue) {
			p.sendStatusMessage(new StringTextComponent(
					TextFormatting.GOLD + "La Reine ne commerce qu'avec les membres de la tribu. Rejoins-la à la tablette diplomatique."), true);
			return true;
		}
		ItemStack main = p.getHeldItemMainhand();
		if (boutique == MARCHAND && main.getItem() == PiecetortueItem.block) {
			// echange rapide historique : une piece contre un panier surprise (+ surtaxe)
			int sur = ComportementTortue.surtaxe(p);
			if (sur > 0) {
				if (compter(p, PiecetortueItem.block) < 1 + sur) {
					p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "La tribu se méfie : il faut " + (1 + sur) + " pièces."), true);
					return true;
				}
				retirer(p, PiecetortueItem.block, sur);
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Surtaxe de méfiance : " + sur + " pièce(s) en plus."), true);
			}
			return false;
		}
		ouvrir(p, tortue, boutique);
		return true;
	}

	public static void ouvrir(ServerPlayerEntity p, MobEntity tortue, int boutique) {
		BlockPos pos = tortue.getPosition();
		NetworkHooks.openGui(p, new INamedContainerProvider() {
			@Override
			public ITextComponent getDisplayName() {
				return new StringTextComponent(boutique == REINE ? "La Reine des Tortues" : "Marchand tortue");
			}

			@Override
			public Container createMenu(int id, PlayerInventory inventory, PlayerEntity player) {
				PacketBuffer b = new PacketBuffer(Unpooled.buffer());
				b.writeBlockPos(pos);
				b.writeByte(boutique);
				b.writeByte(ComportementTortue.surtaxe(p));
				return new TortueCommerceGui.GuiContainerMod(id, inventory, b);
			}
		}, buf -> {
			buf.writeBlockPos(pos);
			buf.writeByte(boutique);
			buf.writeByte(ComportementTortue.surtaxe(p));
		});
	}

	/** Fenetre de commerce : aucune case, les offres sont dessinees par l'ecran. */
	public static class Menu extends LemopeMenu {
		public final int boutique;
		/** Surtaxe de mefiance : calculee par le serveur, car le joueur ne connait pas sa mefiance. */
		public final int surtaxe;

		public Menu(ContainerType<?> type, int id, PlayerInventory inv, PacketBuffer extraData) {
			super(type, id, inv, extraData, 0, false);
			// cases du joueur cachees hors de l'ecran : elles font synchroniser l'inventaire apres chaque achat
			playerInventory(inv, -4000, -4000);
			this.boutique = extraData != null && extraData.readableBytes() >= 1 ? extraData.readByte() : MARCHAND;
			this.surtaxe = extraData != null && extraData.readableBytes() >= 1 ? extraData.readByte() : 0;
		}

		/** Bouton = onglet * 100 + numero de l'offre. */
		@Override
		public void onButton(ServerPlayerEntity player, int buttonId) {
			acheter(player, boutique, buttonId / 100, buttonId % 100);
		}
	}
}
