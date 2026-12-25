package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.player.UseHoeEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.loot.RandomValueRange;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.ItemLootEntry;
import net.minecraft.item.SoupItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.Food;
import net.minecraft.item.BlockItem;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Arrays;
import java.util.List;

/**
 * Le potager (2e partie de l'agriculture) : recoltes et plats des 15 plantes du potager, outils (faucille, arrosoir,
 * sac de graines, herbier), engrais des peuples, miels, essences, terreau, ruche, chaudron et alambic d'herboriste.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Potager extends Lemopemodv2ModElements.ModElement {
	public static Block terreau, terreauLaboure, ruche, insectarium, chaudron, alambic;
	public static TileEntityType<ChaudronBlock.TE> chaudronTE;
	public static TileEntityType<AlambicHerboristeBlock.TE> alambicTE;
	public static TileEntityType<RucheTE> rucheTE;

	public Potager(Lemopemodv2ModElements instance) {
		super(instance, 9601);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EnregistrementTE());
		MinecraftForge.EVENT_BUS.register(this);
	}

	private static Item.Properties p() {
		return new Item.Properties().group(Agriculture.tab);
	}

	private static Item nom(Item i, String n) {
		return i.setRegistryName(n);
	}

	private static Food f(int faim, float sat) {
		return new Food.Builder().hunger(faim).saturation(sat).build();
	}

	private static EffectInstance fx(net.minecraft.potion.Effect e, int secondes, int niveau) {
		return new EffectInstance(e, secondes * 20, niveau);
	}

	@Override
	public void initElements() {
		// --- blocs
		elements.blocks.add(() -> terreau = new TerreauBlock());
		elements.blocks.add(() -> terreauLaboure = new TerreauLaboureBlock());
		elements.blocks.add(() -> ruche = new RucheBlock());
		elements.blocks.add(() -> insectarium = new InsectariumBlock());
		elements.blocks.add(() -> chaudron = new ChaudronBlock());
		elements.blocks.add(() -> alambic = new AlambicHerboristeBlock());
		elements.items.add(() -> nom(new BlockItem(terreau, p()), "terreau"));
		elements.items.add(() -> nom(new BlockItem(ruche, p()), "ruche_herboriste"));
		elements.items.add(() -> nom(new BlockItem(insectarium, p()), "insectarium"));
		elements.items.add(() -> nom(new BlockItem(chaudron, p()), "chaudron_herboriste"));
		elements.items.add(() -> nom(new BlockItem(alambic, p()), "alambic_herboriste"));
		// --- outils
		elements.items.add(() -> new OutilsItems.Faucille(p()));
		elements.items.add(() -> new OutilsItems.Arrosoir(p()));
		elements.items.add(() -> new OutilsItems.SacGraines(p()));
		elements.items.add(() -> new Herbier(p()));
		// --- engrais des peuples
		elements.items.add(() -> new OutilsItems.Engrais("fumier", 1, "Fumier des montures (belbe, dromaxe, wylkroms...) : + Récolte", p()));
		elements.items.add(() -> new OutilsItems.Engrais("cendre_dragon", 0, "Cendre de dragon : + Vigueur", p()));
		elements.items.add(() -> new OutilsItems.Engrais("compost_verdoyant", 2, "Compost du monde verdoyant : + Résistance", p()));
		elements.items.add(() -> new OutilsItems.Engrais("guano_rat", 3, "Guano des rats : une qualité au hasard", p()));
		// --- recoltes du potager
		elements.items.add(() -> nom(new Item(p().food(f(2, 0.3f))), "fraise"));
		elements.items.add(() -> nom(new Item(p().food(new Food.Builder().hunger(2).saturation(0.3f).fastToEat().build())), "myrtille"));
		elements.items.add(() -> nom(new Item(p()), "oignon"));
		elements.items.add(() -> nom(new Item(p()), "gousse_ail"));
		elements.items.add(() -> nom(new Item(p().food(f(3, 0.4f))), "chou"));
		elements.items.add(() -> nom(new Item(p()), "epi_mais"));
		elements.items.add(() -> nom(new Item(p()), "haricots"));
		elements.items.add(() -> nom(new Item(p().food(f(3, 0.5f))), "radis"));
		elements.items.add(() -> nom(new Item(p()), "orge"));
		elements.items.add(() -> nom(new Item(p()), "coton"));
		elements.items.add(() -> nom(new Item(p()), "fibre_lin"));
		elements.items.add(() -> nom(new Item(p()), "fleur_camomille"));
		elements.items.add(() -> nom(new Item(p()), "feuille_the"));
		elements.items.add(() -> nom(new Item(p()), "cone_houblon"));
		elements.items.add(() -> nom(new Item(p().food(f(3, 0.4f))), "grappe_raisin"));
		// --- plats
		elements.items.add(() -> nom(new Item(p().maxStackSize(16).food(f(6, 0.6f))), "confiture_fraise"));
		elements.items.add(() -> nom(new Item(p().food(f(8, 0.6f))), "tarte_myrtille"));
		elements.items.add(() -> nom(new SoupItem(p().maxStackSize(1).food(f(8, 0.8f))), "soupe_oignon"));
		elements.items.add(() -> nom(new Item(p().food(f(7, 0.7f))), "pain_ail"));
		elements.items.add(() -> nom(new SoupItem(p().maxStackSize(1).food(f(7, 0.7f))), "soupe_chou"));
		elements.items.add(() -> nom(new Item(p().food(new Food.Builder().hunger(4).saturation(0.3f).fastToEat().build())), "pop_corn"));
		elements.items.add(() -> nom(new Item(p().food(f(6, 0.6f))), "pain_mais"));
		elements.items.add(() -> nom(new SoupItem(p().maxStackSize(1).food(new Food.Builder().hunger(11).saturation(0.9f)
				.effect(() -> fx(Effects.RESISTANCE, 60, 0), 1f).build())), "cassoulet"));
		elements.items.add(() -> nom(new SoupItem(p().maxStackSize(1).food(f(6, 0.6f))), "salade_radis"));
		elements.items.add(() -> nom(new Item(p().food(f(5, 0.6f))), "galette_orge"));
		elements.items.add(() -> nom(new SoupItem(p().maxStackSize(1).food(f(9, 0.8f))), "riz_saute"));
		elements.items.add(() -> nom(new Item(p()), "toile_lin"));
		elements.items.add(() -> new BoissonItem("tisane_camomille", p(), "Régénération (30 s), apaise", () -> fx(Effects.REGENERATION, 30, 0)));
		elements.items.add(() -> new BoissonItem("tasse_the", p(), "Célérité (2 min), Vitesse (1 min)", () -> fx(Effects.HASTE, 120, 0),
				() -> fx(Effects.SPEED, 60, 0)));
		elements.items.add(() -> new BoissonItem("jus_raisin", p(), "Régénération (10 s)", () -> fx(Effects.REGENERATION, 10, 0)).nourrit(4));
		elements.items.add(() -> new BoissonItem("philtre_vie", p(), "Régénération II (45 s), Absorption II (2 min)",
				() -> fx(Effects.REGENERATION, 45, 1), () -> fx(Effects.ABSORPTION, 120, 1)));
		// --- miels de la ruche
		elements.items.add(() -> new BoissonItem("miel_fleurs", p(), "Miel de fleurs : nourrit bien").nourrit(6));
		elements.items.add(() -> new BoissonItem("miel_lavande", p(), "Régénération (20 s)", () -> fx(Effects.REGENERATION, 20, 0)).nourrit(5));
		elements.items.add(() -> new BoissonItem("miel_arcanique", p(), "Chance (3 min)", () -> fx(Effects.LUCK, 180, 0)).nourrit(5));
		// --- essences de l'alambic (ingredients de magie)
		for (String e : new String[]{"essence_vie", "essence_feu", "essence_givre", "essence_arcane", "essence_ombre"})
			elements.items.add(() -> nom(new EssenceItem(p().maxStackSize(16)), e));
	}

	/** Une essence : ingredient de magie (chaudron, et plus tard les grimoires). */
	public static class EssenceItem extends Item {
		public EssenceItem(Item.Properties p) {
			super(p);
		}

		@Override
		public void addInformation(ItemStack s, World w, List<net.minecraft.util.text.ITextComponent> t, net.minecraft.client.util.ITooltipFlag f) {
			t.add(new net.minecraft.util.text.StringTextComponent(net.minecraft.util.text.TextFormatting.LIGHT_PURPLE + "Ingrédient de magie (chaudron d'herboriste, grimoires)"));
		}

		@Override
		public boolean hasEffect(ItemStack s) {
			return true;
		}
	}

	private static class EnregistrementTE {
		@SubscribeEvent
		public void registerTileEntity(RegistryEvent.Register<TileEntityType<?>> event) {
			chaudronTE = TileEntityType.Builder.create(ChaudronBlock.TE::new, chaudron).build(null);
			chaudronTE.setRegistryName("chaudron_herboriste");
			event.getRegistry().register(chaudronTE);
			alambicTE = TileEntityType.Builder.create(AlambicHerboristeBlock.TE::new, alambic).build(null);
			alambicTE.setRegistryName("alambic_herboriste");
			event.getRegistry().register(alambicTE);
			rucheTE = TileEntityType.Builder.create(RucheTE::new, ruche, insectarium).build(null);
			rucheTE.setRegistryName("ruche_herboriste");
			event.getRegistry().register(rucheTE);
		}
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		RenderTypeLookup.setRenderLayer(insectarium, RenderType.getCutout());
		RenderTypeLookup.setRenderLayer(alambic, RenderType.getCutout());
		RenderTypeLookup.setRenderLayer(chaudron, RenderType.getCutout());
	}

	/** La houe transforme le terreau en terreau laboure. */
	@SubscribeEvent
	public void houe(UseHoeEvent event) {
		World w = event.getContext().getWorld();
		BlockPos p = event.getContext().getPos();
		if (w.getBlockState(p).getBlock() != terreau || event.getContext().getFace() == Direction.DOWN || !w.isAirBlock(p.up()))
			return;
		if (!w.isRemote) {
			w.setBlockState(p, terreauLaboure.getDefaultState(), 11);
			w.playSound(null, p, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1f, 1f);
		}
		event.setResult(Event.Result.ALLOW);
	}

	/** L'herbier note les plantes ramassees. */
	@SubscribeEvent
	public void ramasse(EntityItemPickupEvent event) {
		if (event.getPlayer() != null && !event.getPlayer().world.isRemote)
			Herbier.ramasse(event.getPlayer(), event.getItem().getItem());
	}

	private static String id(LivingEntity e) {
		ResourceLocation r = e.getType().getRegistryName();
		return r == null ? "" : r.toString();
	}

	private static final List<String> MONTURES = Arrays.asList("lemopemodv2:dromaxe", "lemopemodv2:wylkroms", "lemopemodv2:monturesquelettiquenonsquelettique",
			"lemopemodv2:mouton_verdoyant", "minecraft:cow", "minecraft:horse");

	/** Les montures laissent du fumier de temps en temps (environ toutes les 5 minutes). */
	@SubscribeEvent
	public void fumier(LivingEvent.LivingUpdateEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote || (e.ticksExisted + e.getEntityId()) % 6000 != 0 || e.isChild() || !MONTURES.contains(id(e)))
			return;
		ItemStack f = Recettes.pile("fumier", 1);
		if (!f.isEmpty())
			e.entityDropItem(f);
	}

	/** Dragons : cendre de dragon. Rats : guano. */
	@SubscribeEvent
	public void butin(LivingDropsEvent event) {
		LivingEntity e = event.getEntityLiving();
		String id = id(e);
		ItemStack s = ItemStack.EMPTY;
		if (id.startsWith("lemopemodv2:dragon_"))
			s = Recettes.pile("cendre_dragon", 2 + e.world.rand.nextInt(3));
		else if (id.startsWith("lemopemodv2:rat_") && e.world.rand.nextBoolean())
			s = Recettes.pile("guano_rat", 1 + e.world.rand.nextInt(2));
		if (!s.isEmpty())
			event.getDrops().add(new ItemEntity(e.world, e.getPosX(), e.getPosY(), e.getPosZ(), s));
	}

	private static final List<String> COFFRES = Arrays.asList("chests/simple_dungeon", "chests/abandoned_mineshaft", "chests/village/village_plains_house",
			"chests/village/village_taiga_house", "chests/village/village_savanna_house", "chests/village/village_snowy_house",
			"chests/village/village_desert_house", "chests/shipwreck_supply", "chests/pillager_outpost", "chests/woodland_mansion");

	/** Graines, engrais et recoltes dans les coffres des villages, donjons, mines et epaves. */
	@SubscribeEvent
	public void coffres(LootTableLoadEvent event) {
		ResourceLocation n = event.getName();
		if (!"minecraft".equals(n.getNamespace()) || !COFFRES.contains(n.getPath()))
			return;
		LootPool.Builder b = LootPool.builder().name("lemope_agriculture").rolls(RandomValueRange.of(0, 3));
		for (Espece e : Espece.values())
			if (e.ancienne)
				continue;
			else if (e.palier == 1)
				ajout(b, "graine_" + e.id, 10);
			else
				ajout(b, "graine_" + e.id, 2);
		for (Arbre a : Arbre.values())
			ajout(b, "pousse_" + a.id, 2);
		for (String s : new String[]{"fumier", "compost_verdoyant", "guano_rat"})
			ajout(b, s, 6);
		for (String s : new String[]{"tomate", "oignon", "gousse_ail", "orge", "coton", "miel_fleurs", "essence_vie"})
			ajout(b, s, 4);
		event.getTable().addPool(b.build());
	}

	private static void ajout(LootPool.Builder b, String id, int poids) {
		Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", id));
		if (it != null)
			b.addEntry(ItemLootEntry.builder(it).weight(poids));
	}
}
