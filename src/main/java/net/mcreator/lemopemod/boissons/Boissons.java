package net.mcreator.lemopemod.boissons;

import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.IntArray;
import net.minecraft.util.IIntArray;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.nain.NainEntity;
import net.mcreator.lemopemod.nain.ConfianceNains;
import net.mcreator.lemopemod.cuisine.Cuisine;
import net.mcreator.lemopemod.agriculture.Agriculture;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Les boissons (plan du 7 decembre) : cuve de brassage, tonneau de garde, alambic de cuivre, bieres, hydromels, cidre, vin,
 * eaux-de-vie et alcools rares, ivresse, et vente aux nains (paiement en or et en confiance du clan).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Boissons extends Lemopemodv2ModElements.ModElement {
	public static Block cuve, tonneau, alambic;
	public static TileEntityType<CuveBlock.TE> cuveTE;
	public static TileEntityType<TonneauBlock.TE> tonneauTE;
	public static TileEntityType<AlambicCuivreBlock.TE> alambicTE;
	public static ContainerType<AlambicMenu> alambicMenu;

	public Boissons(Lemopemodv2ModElements instance) {
		super(instance, 9623);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EnregistrementTE());
		MinecraftForge.EVENT_BUS.register(this);
		MinecraftForge.EVENT_BUS.register(new Ivresse());
		alambicMenu = LemopeMenu.register("alambic_cuivre_menu", AlambicMenu::new);
	}

	private static Item.Properties p() {
		return new Item.Properties().group(Agriculture.tab);
	}

	private static EffectInstance fx(net.minecraft.potion.Effect e, int s, int n) {
		return new EffectInstance(e, s * 20, n);
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> cuve = new CuveBlock());
		elements.blocks.add(() -> tonneau = new TonneauBlock());
		elements.blocks.add(() -> alambic = new AlambicCuivreBlock());
		elements.items.add(() -> new BlockItem(cuve, p()).setRegistryName("cuve_brassage"));
		elements.items.add(() -> new BlockItem(tonneau, p()).setRegistryName("tonneau_garde"));
		elements.items.add(() -> new BlockItem(alambic, p()).setRegistryName("alambic_cuivre"));
		elements.items.add(() -> new Cuisine.Info(p(), "Orge grillée au four : pour la bière brune").setRegistryName("orge_grillee"));
		elements.items.add(() -> new Cuisine.Info(p().maxStackSize(16), "À distiller dans l'alambic de cuivre : alcool de racine").setRegistryName("mout_racine"));
		// --- bieres
		elements.items.add(() -> new AlcoolItem("biere_blonde", p(), 2, false, "Force (1 min)", () -> fx(Effects.STRENGTH, 60, 0)));
		elements.items.add(() -> new AlcoolItem("biere_brune", p(), 2, false, "Résistance (1 min)", () -> fx(Effects.RESISTANCE, 60, 0)));
		elements.items.add(() -> new AlcoolItem("biere_profondeurs", p(), 3, false, "Vision nocturne (3 min)", () -> fx(Effects.NIGHT_VISION, 180, 0)));
		// --- hydromels (l'effet du miel utilise)
		elements.items.add(() -> new AlcoolItem("hydromel", p(), 3, false, "Régénération (10 s), Saturation", () -> fx(Effects.REGENERATION, 10, 0),
				() -> fx(Effects.SATURATION, 1, 0)));
		elements.items.add(() -> new AlcoolItem("hydromel_lavande", p(), 3, false, "Régénération (30 s)", () -> fx(Effects.REGENERATION, 30, 0)));
		elements.items.add(() -> new AlcoolItem("hydromel_arcanique", p(), 4, false, "Chance (3 min)", () -> fx(Effects.LUCK, 180, 0)));
		elements.items.add(() -> new AlcoolItem("hydromel_givre", p(), 4, false, "Résistance au feu (3 min)", () -> fx(Effects.FIRE_RESISTANCE, 180, 0)));
		elements.items.add(() -> new AlcoolItem("hydromel_ambre", p(), 4, false, "Vitesse (2 min)", () -> fx(Effects.SPEED, 120, 0)));
		elements.items.add(() -> new AlcoolItem("hydromel_braise", p(), 4, false, "Force (1 min)", () -> fx(Effects.STRENGTH, 60, 0)));
		elements.items.add(() -> new AlcoolItem("hydromel_sanctuaire", p(), 12, true, "Régénération (1 min), Absorption", () -> fx(Effects.REGENERATION, 60, 0),
				() -> fx(Effects.ABSORPTION, 120, 0)));
		// --- cidres, vin
		elements.items.add(() -> new AlcoolItem("cidre", p(), 2, false, "Vitesse (1 min)", () -> fx(Effects.SPEED, 60, 0)));
		elements.items.add(() -> new AlcoolItem("cidre_maudit", p(), 5, false, "Wither (5 s) mais Force (1 min)", () -> fx(Effects.WITHER, 5, 0),
				() -> fx(Effects.STRENGTH, 60, 0)));
		elements.items.add(() -> new AlcoolItem("vin", p(), 3, false, "Régénération (20 s)", () -> fx(Effects.REGENERATION, 20, 0)));
		// --- alcools forts (alambic de cuivre)
		elements.items.add(() -> new AlcoolItem("eau_de_vie", p(), 5, false, "Résistance (1 min), réchauffe", () -> fx(Effects.RESISTANCE, 60, 0),
				() -> fx(Effects.REGENERATION, 5, 0)));
		elements.items.add(() -> new AlcoolItem("alcool_racine", p(), 4, false, "Résistance au feu (45 s)", () -> fx(Effects.FIRE_RESISTANCE, 45, 0)));
		// --- alcools rares
		elements.items.add(() -> new AlcoolItem("liqueur_morille", p(), 12, true, "Chance (5 min), Régénération (10 s)", () -> fx(Effects.LUCK, 300, 0),
				() -> fx(Effects.REGENERATION, 10, 0)));
		elements.items.add(() -> new AlcoolItem("whisky_profondeurs", p(), 15, true, "Vision nocturne (5 min), Célérité (2 min)",
				() -> fx(Effects.NIGHT_VISION, 300, 0), () -> fx(Effects.HASTE, 120, 0)));
		elements.items.add(() -> new AlcoolItem("feu_dragon", p(), 25, true, "Résistance au feu (5 min), Force (1 min)", () -> fx(Effects.FIRE_RESISTANCE, 300, 0),
				() -> fx(Effects.STRENGTH, 60, 0)));
	}

	private static class EnregistrementTE {
		@SubscribeEvent
		public void tileEntities(RegistryEvent.Register<TileEntityType<?>> event) {
			cuveTE = TileEntityType.Builder.create(CuveBlock.TE::new, cuve).build(null);
			cuveTE.setRegistryName("cuve_brassage");
			event.getRegistry().register(cuveTE);
			tonneauTE = TileEntityType.Builder.create(TonneauBlock.TE::new, tonneau).build(null);
			tonneauTE.setRegistryName("tonneau_garde");
			event.getRegistry().register(tonneauTE);
			alambicTE = TileEntityType.Builder.create(AlambicCuivreBlock.TE::new, alambic).build(null);
			alambicTE.setRegistryName("alambic_cuivre");
			event.getRegistry().register(alambicTE);
		}
	}

	/** Fenetre de l'alambic de cuivre : boisson, additif, sortie. */
	public static class AlambicMenu extends LemopeMenu {
		public final IIntArray data;

		public AlambicMenu(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(alambicMenu, id, inv, extraData, 3, true);
			TileEntity t = world.getTileEntity(new BlockPos(x, y, z));
			data = !world.isRemote && t instanceof AlambicCuivreBlock.TE ? ((AlambicCuivreBlock.TE) t).data : new IntArray(3);
			filtered(AlambicCuivreBlock.TE.ENTREE, 44, 26, s -> s.getItem() instanceof AlcoolItem || s.getItem() == Brassage.item("mout_racine"));
			slot(AlambicCuivreBlock.TE.ADDITIF, 44, 50);
			output(AlambicCuivreBlock.TE.SORTIE, 116, 38);
			playerInventory(inv, 8, 100);
			trackIntArray(data);
		}
	}

	// ------------------------------------------------------------------ vente aux nains

	/** Ce que le nain paie (en pepites d'or) pour cet objet, ou 0. */
	static int prix(ItemStack s) {
		if (s.getItem() instanceof AlcoolItem) {
			AlcoolItem a = (AlcoolItem) s.getItem();
			int g = AlcoolItem.garde(s);
			return Math.round(a.prix * (g == 0 ? 1f : g == 1 ? 1.75f : 3f));
		}
		String id = Brassage.id(s);
		if ("meule_naine".equals(id))
			return 30;
		if ("morille".equals(id) || "morille_seche".equals(id))
			return 3;
		if ("sake".equals(id) || "bierre".equals(id))
			return 2;
		return 0;
	}

	/** Clic droit sur un nain avec un alcool, une meule ou des morilles : il l'achete (or), plus cher si le clan a confiance. */
	@SubscribeEvent(priority = EventPriority.NORMAL)
	public void vendre(PlayerInteractEvent.EntityInteract event) {
		Entity cible = event.getTarget();
		ItemStack s = event.getItemStack();
		if (!(cible instanceof NainEntity) || s.isEmpty() || prix(s) <= 0)
			return;
		event.setCanceled(true);
		event.setCancellationResult(ActionResultType.SUCCESS);
		PlayerEntity p = event.getPlayer();
		NainEntity nain = (NainEntity) cible;
		if (p.world.isRemote || event.getHand() != Hand.MAIN_HAND)
			return;
		if (nain.getAttackTarget() == p) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Le nain ne commerce pas avec un ennemi du clan."), true);
			return;
		}
		int confiance = ConfianceNains.get(p);
		boolean rare = s.getItem() instanceof AlcoolItem && ((AlcoolItem) s.getItem()).rare || "meule_naine".equals(Brassage.id(s));
		int pepites = Math.round(prix(s) * (1f + confiance / 100f));
		s.shrink(1);
		if (pepites >= 9)
			ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(Items.GOLD_INGOT, pepites / 9));
		if (pepites % 9 > 0)
			ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(Items.GOLD_NUGGET, pepites % 9));
		String bonus = "";
		if (rare) {
			int apres = ConfianceNains.ajouter(p, 1);
			bonus = TextFormatting.GRAY + " Confiance du clan : " + apres + " %";
			Item mithril = Brassage.item("lingot_mithril");
			if (pepites >= 40 && mithril != null) {
				ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(mithril));
				bonus += TextFormatting.AQUA + " (+1 lingot de mithril !)";
			}
		}
		p.world.playSound(null, nain.getPosition(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 0.8F, 0.6F);
		nain.swingArm(Hand.MAIN_HAND);
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Le nain paie " + (pepites / 9 > 0 ? pepites / 9 + " lingot(s) d'or " : "")
				+ (pepites % 9 > 0 ? pepites % 9 + " pépite(s)" : "") + "." + bonus), false);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		RenderTypeLookup.setRenderLayer(alambic, RenderType.getCutout());
		RenderTypeLookup.setRenderLayer(cuve, RenderType.getCutout());
	}
}
