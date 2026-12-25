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
	/** Combien d'enfants du chef le joueur a deja recus. */
	private static final String ENFANTS = "PiquantsEnfants";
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
		DeferredWorkQueue.runLater(() -> ScreenManager.registerFactory(type, net.mcreator.lemopemod.plante.client.TrocPiquantsScreen::new));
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

	/** Le chef, un colosse, confie son enfant a celui qui a apporte l'eau, pour qu'il ait une vie meilleure. */
	private static final String[] CONFIE_CHEF = {"« Porteur d'eau... Quand nos racines étaient sèches, tu es venu. »",
			"« Voici mon enfant. Ici, il ne connaîtrait que la soif, et les morts dans le sable. »",
			"« Emmène-le. Plante-le près de ta maison, donne-lui de l'eau, et il veillera sur toi comme tu as veillé sur nous. »"};
	/** Le chamane parle au nom du chef, si le joueur le croise avant lui. */
	private static final String[] CONFIE_CHAMANE = {"« Frère, le Vieux Géant m'a remis ce qu'il a de plus précieux. »",
			"« C'est son enfant. Il veut pour lui une terre où l'eau ne manque pas : la tienne. »",
			"« Plante-le près de ta maison et donne-lui à boire. Un jour, c'est lui qui te gardera. »"};

	/** Les freres et soeurs suivent l'aine par le troc, chacun son tour : le prochain a partir. */
	private static Enfant prochain(PlayerEntity p) {
		return Enfant.de(Math.max(1, donnees(p).getInt(ENFANTS)));
	}

	private static void dire(PlayerEntity p, String qui, String ligne) {
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + qui + TextFormatting.WHITE + ligne), false);
	}

	/** L'aine du chef est confie une seule fois par joueur ; les autres boutures se troquent. */
	public static void offrirBouture(ServerPlayerEntity p, boolean chef) {
		if (!attendBouture(p))
			return;
		donnees(p).putBoolean("PiquantsBouture", true);
		donnees(p).putInt(ENFANTS, 1);
		ItemHandlerHelper.giveItemToPlayer(p, Enfant.LAINE.bouture());
		for (String ligne : chef ? CONFIE_CHEF : CONFIE_CHAMANE)
			dire(p, chef ? "Le Vieux Géant : " : "Le chamane : ", ligne);
	}

	/** Frere des epines, et pas encore d'enfant confie. */
	public static boolean attendBouture(PlayerEntity p) {
		return amitie(p) >= FRERE && !donnees(p).getBoolean("PiquantsBouture");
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
				int deja = Math.max(1, donnees(player).getInt(ENFANTS));
				donnees(player).putInt(ENFANTS, deja + 1);
				if (deja < Enfant.values().length)
					dire(player, "Le chamane : ", this.enfant.adieu);
				ouvrir(player, (CactusEntity) e); // la fenetre montre le suivant
			}
		}
	}
}
