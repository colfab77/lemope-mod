package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.item.SoupItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.Food;
import net.minecraft.item.BlockItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;

/**
 * L'agriculture façon Agricraft : dix nouvelles plantes a 4 stades, graines a qualites, tuteurs et croisements,
 * loupe d'herboriste, plats et elixirs. Tout est enregistre ici.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Agriculture extends Lemopemodv2ModElements.ModElement {
	public static ItemGroup tab;
	public static Block tuteurBlock;
	public static Item tuteurItem;
	public static Item loupe;
	public static TileEntityType<PlanteTE> planteTE;
	private static final List<Block> plantes = new ArrayList<>();

	public Agriculture(Lemopemodv2ModElements instance) {
		super(instance, 9600);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EnregistrementTE());
		MinecraftForge.EVENT_BUS.register(this);
	}

	private static Item.Properties p() {
		return new Item.Properties().group(tab);
	}

	private static Food nourriture(int faim, float sat) {
		return new Food.Builder().hunger(faim).saturation(sat).build();
	}

	private static EffectInstance fx(net.minecraft.potion.Effect e, int secondes, int niveau) {
		return new EffectInstance(e, secondes * 20, niveau);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabagriculture") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				Item t = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation("lemopemodv2", "tomate"));
				return new ItemStack(t != null ? t : Items.WHEAT);
			}
		};
		// --- blocs : les cultures et le tuteur
		for (Espece e : Espece.values())
			elements.blocks.add(() -> {
				PlanteBlock b = e.haute ? new PlanteHauteBlock(e) : new PlanteBlock(e);
				e.bloc = b;
				plantes.add(b);
				return b;
			});
		elements.blocks.add(() -> tuteurBlock = new TuteurBlock());
		elements.items.add(() -> tuteurItem = new BlockItem(tuteurBlock, p()).setRegistryName("tuteur"));
		elements.items.add(() -> loupe = new LoupeItem(p()));
		// --- graines
		for (Espece e : Espece.values())
			elements.items.add(() -> new GraineItem(e, p()));
		// --- recoltes
		elements.items.add(() -> new Item(p()).setRegistryName("avoine"));
		elements.items.add(() -> new Item(p().food(nourriture(3, 0.4f))).setRegistryName("tomate"));
		elements.items.add(() -> new Item(p()).setRegistryName("brin_lavande"));
		elements.items.add(() -> new Item(p().food(new Food.Builder().hunger(1).saturation(0.1f).setAlwaysEdible()
				.effect(() -> fx(Effects.FIRE_RESISTANCE, 20, 0), 1f).build())).setRegistryName("piment_braise"));
		elements.items.add(() -> new Item(p()).setRegistryName("courge_lanterne"));
		elements.items.add(() -> new Item(p()).setRegistryName("feuille_sauge"));
		elements.items.add(() -> new Item(p().food(new Food.Builder().hunger(2).saturation(0.1f).setAlwaysEdible()
				.effect(() -> fx(Effects.POISON, 5, 0), 1f).effect(() -> fx(Effects.NIGHT_VISION, 30, 0), 1f).build()))
				.setRegistryName("baie_belladone"));
		elements.items.add(() -> new Item(p()).setRegistryName("petale_givre"));
		elements.items.add(() -> new Item(p()).setRegistryName("pollen_arcanique"));
		elements.items.add(() -> new Item(p()).setRegistryName("petale_ecarlate"));
		// --- plats
		elements.items.add(() -> new Item(p().food(nourriture(6, 0.7f))).setRegistryName("pain_avoine"));
		elements.items.add(() -> new SoupItem(p().maxStackSize(1).food(new Food.Builder().hunger(7).saturation(0.8f)
				.effect(() -> fx(Effects.REGENERATION, 5, 0), 1f).build())).setRegistryName("bouillie_avoine"));
		elements.items.add(() -> new SoupItem(p().maxStackSize(1).food(nourriture(7, 0.7f))).setRegistryName("soupe_tomate"));
		elements.items.add(() -> new SoupItem(p().maxStackSize(1).food(new Food.Builder().hunger(9).saturation(0.8f)
				.effect(() -> fx(Effects.FIRE_RESISTANCE, 180, 0), 1f).effect(() -> fx(Effects.STRENGTH, 60, 0), 1f).build()))
				.setRegistryName("chili_braise"));
		elements.items.add(() -> new SoupItem(p().maxStackSize(1).food(new Food.Builder().hunger(8).saturation(0.8f)
				.effect(() -> fx(Effects.NIGHT_VISION, 120, 0), 1f).build())).setRegistryName("soupe_courge"));
		// --- tisanes et elixirs
		elements.items.add(() -> new BoissonItem("tisane_lavande", p(), "Régénération (45 s)", () -> fx(Effects.REGENERATION, 45, 0)));
		elements.items.add(() -> new BoissonItem("elixir_sauge", p(), "Soin instantané II, Résistance (1 min)", () -> fx(Effects.INSTANT_HEALTH, 1, 1),
				() -> fx(Effects.RESISTANCE, 60, 0)));
		elements.items.add(() -> new BoissonItem("gouttes_belladone", p(), "Vision nocturne (5 min), Invisibilité (1 min)",
				() -> fx(Effects.NIGHT_VISION, 300, 0), () -> fx(Effects.INVISIBILITY, 60, 0)));
		elements.items.add(() -> new BoissonItem("elixir_givre", p(), "Résistance au feu (5 min)", () -> fx(Effects.FIRE_RESISTANCE, 300, 0)));
		elements.items.add(() -> new BoissonItem("elixir_arcanique", p(), "Chance (5 min), Célérité II (3 min), Absorption", () -> fx(Effects.LUCK, 300, 0),
				() -> fx(Effects.HASTE, 180, 1), () -> fx(Effects.ABSORPTION, 120, 1)));
		elements.items.add(() -> new BoissonItem("elixir_dragon", p(), "Force II, Résistance au feu (3 min), Régénération", () -> fx(Effects.STRENGTH, 180, 1),
				() -> fx(Effects.FIRE_RESISTANCE, 180, 0), () -> fx(Effects.REGENERATION, 20, 0)));
	}

	private static class EnregistrementTE {
		@SubscribeEvent
		public void registerTileEntity(RegistryEvent.Register<TileEntityType<?>> event) {
			planteTE = TileEntityType.Builder.create(PlanteTE::new, plantes.toArray(new Block[0])).build(null);
			planteTE.setRegistryName("plante");
			event.getRegistry().register(planteTE);
		}
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		for (Block b : plantes)
			RenderTypeLookup.setRenderLayer(b, RenderType.getCutout());
		RenderTypeLookup.setRenderLayer(tuteurBlock, RenderType.getCutout());
	}

	/** Les graines des plantes de base se trouvent en arrachant les herbes hautes, selon le biome. */
	@SubscribeEvent
	public void herbeArrachee(BlockEvent.BreakEvent event) {
		Block b = event.getState().getBlock();
		if (b != Blocks.GRASS && b != Blocks.TALL_GRASS && b != Blocks.FERN && b != Blocks.LARGE_FERN)
			return;
		PlayerEntity j = event.getPlayer();
		if (j == null || j.abilities.isCreativeMode || j.getHeldItemMainhand().getItem() == Items.SHEARS)
			return;
		if (!(event.getWorld() instanceof World) || ((World) event.getWorld()).isRemote)
			return;
		World w = (World) event.getWorld();
		Random r = w.rand;
		if (r.nextInt(12) != 0)
			return;
		Biome.Category c = w.getBiome(event.getPos()).getCategory();
		Espece[] choix;
		if (c == Biome.Category.DESERT || c == Biome.Category.SAVANNA || c == Biome.Category.MESA || c == Biome.Category.JUNGLE)
			choix = new Espece[]{Espece.PIMENT, Espece.TOMATE, Espece.MAIS, Espece.COTON};
		else if (c == Biome.Category.PLAINS)
			choix = new Espece[]{Espece.AVOINE, Espece.LAVANDE, Espece.ORGE, Espece.LIN, Espece.CAMOMILLE, Espece.RADIS, Espece.OIGNON,
					Espece.BETTERAVE_SUCRIERE, Espece.NAVET, Espece.TOPINAMBOUR};
		else if (c == Biome.Category.FOREST)
			choix = new Espece[]{Espece.TOMATE, Espece.LAVANDE, Espece.FRAISE, Espece.MYRTILLE, Espece.CHOU, Espece.HARICOT, Espece.AIL, Espece.TOPINAMBOUR};
		else if (c == Biome.Category.TAIGA || c == Biome.Category.EXTREME_HILLS || c == Biome.Category.ICY)
			choix = new Espece[]{Espece.MYRTILLE, Espece.ORGE, Espece.CHOU, Espece.RADIS, Espece.AIL, Espece.PANAIS, Espece.PANAIS, Espece.NAVET};
		else {
			List<Espece> l = new ArrayList<>();
			for (Espece x : Espece.values())
				if (x.palier == 1)
					l.add(x);
			choix = l.toArray(new Espece[0]);
		}
		Espece e = choix[r.nextInt(choix.length)];
		if (e.graine() != null)
			Block.spawnAsEntity(w, event.getPos(), new ItemStack(e.graine()));
	}
}
