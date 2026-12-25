package net.mcreator.lemopemod.plante;

import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.fml.DeferredWorkQueue;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.potion.Potions;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.SwordItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.Food;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.container.Container;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.function.Supplier;
import java.util.List;
import java.util.Arrays;

import io.netty.buffer.Unpooled;

/**
 * Le clan des Piquants : l'amitie de chaque joueur avec les cactus vivants, le troc du chamane (un objet contre un autre,
 * sans monnaie) et les deux objets du clan. Les quetes sont dans data/lemopemodv2/quetes/piquants.json.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class ClanPiquants extends Lemopemodv2ModElements.ModElement {
	public static final int ENNEMI = -5, AMI = 10, FRERE = 25, MIN = -20, MAX = 50;
	private static final String CLE = "PiquantsAmitie";
	private static final String RECUS = "PiquantsRecus", CHOISI = "PiquantsChoix";
	private static final int TOUS = 7;
	private static ContainerType<Menu> type = null;

	/** Une fleur qui soigne ; se recolte aupres du clan (troc, quetes). */
	public static Item fleur;
	/** La lance des guerriers : ses epines ralentissent la cible. Se repare avec du cactus. */
	public static Item lance;
	/** Un enfant du Vieux Geant, confie a un frere des epines : elle devient un cactus gardien. */
	public static Item bouture;
	/** Sept lignes au plus : c'est la place dans la fenetre. */
	public static List<Offre> OFFRES;

	public ClanPiquants(Lemopemodv2ModElements instance) {
		super(instance, 9543);
		type = LemopeMenu.register("troc_piquants", Menu::new);
		ChoixEnfant.declarer();
	}

	@Override
	public void initElements() {
		// ici et non en statique : l'onglet creatif doit deja exister
		fleur = new Item(new Item.Properties().group(CreaturesItemGroup.tab).food(new Food.Builder().hunger(4).saturation(0.6F).setAlwaysEdible()
				.effect(() -> new EffectInstance(Effects.REGENERATION, 100, 1), 1F).build())).setRegistryName("fleur_de_saguaro");
		lance = new SwordItem(ItemTier.IRON, 5, -2.6F, new Item.Properties().group(CreaturesItemGroup.tab).maxDamage(1200)) {
			@Override
			public boolean hitEntity(ItemStack s, LivingEntity cible, LivingEntity qui) {
				cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 50, 1));
				return super.hitEntity(s, cible, qui);
			}

			@Override
			public boolean getIsRepairable(ItemStack s, ItemStack avec) {
				return avec.getItem() == Items.CACTUS;
			}
		}.setRegistryName("lance_de_piquant");
		bouture = new BoutureObjet();
		OFFRES = Arrays.asList(offre(Items.ROTTEN_FLESH, 16, MIN, Items.GOLD_NUGGET, 6),
				offre(Items.HONEY_BOTTLE, 1, MIN, fleur, 2), new Offre(Items.GOLD_INGOT, 3, 3, () -> potion(Potions.LONG_FIRE_RESISTANCE)),
				offre(Items.EMERALD, 6, AMI, Items.SADDLE, 1), offre(Items.EMERALD, 12, AMI, lance, 1), offre(Items.DIAMOND, 1, FRERE, Items.GOLDEN_APPLE, 2),
				new Offre(Items.DIAMOND, 4, FRERE, Enfant.LUNE::bouture));
		elements.items.add(() -> fleur);
		elements.items.add(() -> lance);
		elements.items.add(() -> bouture);
		net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClanPiquants::ecran);
	}

	@OnlyIn(Dist.CLIENT)
	private static void ecran() {
		DeferredWorkQueue.runLater(() -> {
			ScreenManager.registerFactory(type, net.mcreator.lemopemod.plante.client.TrocPiquantsScreen::new);
			ScreenManager.registerFactory(ChoixEnfant.type, net.mcreator.lemopemod.plante.client.ChoixEnfantScreen::new);
		});
	}

	// ------------------------------------------------------------------ amitie
	private static CompoundNBT donnees(PlayerEntity p) {
		CompoundNBT d = p.getPersistentData();
		if (!d.contains(PlayerEntity.PERSISTED_NBT_TAG))
			d.put(PlayerEntity.PERSISTED_NBT_TAG, new CompoundNBT());
		return d.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
	}

	/** Cote serveur seulement. */
	public static int amitie(PlayerEntity p) {
		return donnees(p).getInt(CLE);
	}

	/** Change l'amitie, et previent le joueur quand le clan le regarde autrement. */
	public static void amitie(PlayerEntity p, int delta) {
		int avant = amitie(p), apres = Math.max(MIN, Math.min(MAX, avant + delta));
		donnees(p).putInt(CLE, apres);
		if (!titre(avant).equals(titre(apres)))
			p.sendStatusMessage(new StringTextComponent((apres > avant ? TextFormatting.GREEN : TextFormatting.RED) + "Clan des Piquants : tu es maintenant « "
					+ titre(apres) + " »."), false);
	}

	/** Les enfants du chef deja recus : un bit chacun. Avant ce choix, ils partaient dans l'ordre et seul leur nombre etait note. */
	private static int recus(PlayerEntity p) {
		CompoundNBT d = donnees(p);
		if (d.contains(RECUS))
			return d.getInt(RECUS);
		return (1 << Math.min(3, Math.max(d.getInt("PiquantsEnfants"), d.getBoolean("PiquantsBouture") ? 1 : 0))) - 1;
	}

	/** Quand les trois sont partis, le tour recommence. */
	private static void recu(PlayerEntity p, Enfant e) {
		int r = recus(p);
		donnees(p).putInt(RECUS, (r == TOUS ? 0 : r) | 1 << e.ordinal());
	}

	/** Le prochain a rejoindre les siens par le troc : le premier que le joueur n'a pas. */
	private static Enfant prochain(PlayerEntity p) {
		int r = recus(p);
		return Enfant.de(r == TOUS ? 0 : Integer.numberOfTrailingZeros(~r));
	}

	private static void dire(PlayerEntity p, String qui, String ligne) {
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + qui + TextFormatting.WHITE + ligne), false);
	}

	/** Frere des epines, il n'a pas encore choisi son compagnon (ceux qui ont recu une bouture avant le choix peuvent choisir aussi). */
	public static boolean attendEnfant(PlayerEntity p) {
		return amitie(p) >= FRERE && !donnees(p).getBoolean(CHOISI);
	}

	/** Le chef, un colosse, confie l'enfant choisi a celui qui a apporte l'eau, pour qu'il ait une vie meilleure. Une seule fois. */
	static void confier(ServerPlayerEntity p, Enfant e, boolean chef) {
		donnees(p).putBoolean(CHOISI, true);
		recu(p, e);
		ItemHandlerHelper.giveItemToPlayer(p, e.bouture());
		String le = e.il.equals("Elle") ? "la" : "le";
		dire(p, chef ? "Le Vieux Géant : " : "Le chamane : ", "« Plante-" + le + " près de ta maison et donne-lui de l'eau. " + e.il
				+ " veillera sur toi comme tu as veillé sur nous. »");
		p.world.playSound(null, p.getPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.NEUTRAL, 0.6F, 1.2F);
	}

	public static boolean ennemi(PlayerEntity p) {
		return amitie(p) <= ENNEMI;
	}

	public static String titre(int a) {
		return a >= FRERE ? "Frère des épines" : a >= AMI ? "Ami du clan" : a > ENNEMI ? "Voyageur" : "Ennemi du clan";
	}

	// ------------------------------------------------------------------ troc
	public static class Offre {
		public final Item donne;
		public final int nombre, amitie;
		private final Supplier<ItemStack> recoit;

		Offre(Item donne, int nombre, int amitie, Supplier<ItemStack> recoit) {
			this.donne = donne;
			this.nombre = nombre;
			this.amitie = amitie;
			this.recoit = recoit;
		}

		public ItemStack recoit() {
			return this.recoit.get();
		}
	}

	private static Offre offre(Item donne, int nombre, int amitie, Item recoit, int combien) {
		return new Offre(donne, nombre, amitie, () -> new ItemStack(recoit, combien));
	}

	private static ItemStack potion(Potion p) {
		return PotionUtils.addPotionToItemStack(new ItemStack(Items.POTION), p);
	}

	public static int compter(PlayerEntity p, Item i) {
		int n = 0;
		for (ItemStack s : p.inventory.mainInventory)
			if (s.getItem() == i)
				n += s.getCount();
		return n;
	}

	public static void ouvrir(ServerPlayerEntity p, CactusEntity c) {
		int id = c.getEntityId(), amitie = amitie(p), enfant = prochain(p).ordinal();
		NetworkHooks.openGui(p, new INamedContainerProvider() {
			@Override
			public ITextComponent getDisplayName() {
				return new StringTextComponent("Troc du chamane");
			}

			@Override
			public Container createMenu(int w, PlayerInventory inv, PlayerEntity pl) {
				PacketBuffer b = new PacketBuffer(Unpooled.buffer());
				ecrire(b, c, id, amitie, enfant);
				return new Menu(w, inv, b);
			}
		}, b -> ecrire(b, c, id, amitie, enfant));
	}

	private static void ecrire(PacketBuffer b, CactusEntity c, int id, int amitie, int enfant) {
		b.writeBlockPos(c.getPosition());
		b.writeVarInt(id);
		b.writeInt(amitie);
		b.writeVarInt(enfant);
	}

	public static class Menu extends LemopeMenu {
		private final int chamane;
		public final int amitie;
		/** L'enfant du chef propose cette fois. */
		private final Enfant enfant;

		public Menu(int id, PlayerInventory inv, PacketBuffer extra) {
			super(type, id, inv, extra, 1, false);
			this.chamane = extra.readVarInt();
			this.amitie = extra.readInt();
			this.enfant = Enfant.de(extra.readVarInt());
			playerInventory(inv, 8, 144);
		}

		/** Ce que donne une offre ; pour la bouture, c'est l'enfant dont c'est le tour. */
		public ItemStack recoit(Offre o) {
			ItemStack s = o.recoit();
			return s.getItem() == bouture ? this.enfant.bouture() : s;
		}

		@Override
		public boolean canInteractWith(PlayerEntity player) {
			Entity e = player.world.getEntityByID(this.chamane);
			return e != null && e.isAlive() && player.getDistanceSq(e) < 10 * 10;
		}

		@Override
		public void onButton(ServerPlayerEntity player, int i) {
			Entity e = player.world.getEntityByID(this.chamane);
			if (i < 0 || i >= OFFRES.size() || !canInteractWith(player))
				return;
			Offre o = OFFRES.get(i);
			if (amitie(player) < o.amitie || compter(player, o.donne) < o.nombre)
				return;
			int reste = o.nombre;
			for (ItemStack s : player.inventory.mainInventory)
				if (reste > 0 && s.getItem() == o.donne) {
					int k = Math.min(reste, s.getCount());
					s.shrink(k);
					reste -= k;
				}
			if (o.donne == Items.HONEY_BOTTLE)
				ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(Items.GLASS_BOTTLE, o.nombre));
			ItemHandlerHelper.giveItemToPlayer(player, recoit(o));
			player.world.playSound(null, e.getPosition(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 1F, 0.7F);
			if (o.recoit().getItem() == bouture) {
				if (recus(player) != TOUS)
					dire(player, "Le chamane : ", this.enfant.adieu);
				recu(player, this.enfant);
				ouvrir(player, (CactusEntity) e); // la fenetre montre le suivant
			}
		}
	}
}
