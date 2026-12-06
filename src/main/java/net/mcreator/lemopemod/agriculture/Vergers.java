package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.loot.conditions.RandomChance;
import net.minecraft.loot.RandomValueRange;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.ItemLootEntry;
import net.minecraft.item.SoupItem;
import net.minecraft.item.Item;
import net.minecraft.item.Food;
import net.minecraft.item.BlockItem;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Arrays;
import java.util.List;

/**
 * Les vergers : cinq arbres fruitiers (cerisier, oranger, citronnier, pecher, poirier), leurs fruits et quelques recettes.
 * Les pousses se trouvent rarement en cassant les feuilles des arbres vanilla et dans les coffres.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Vergers extends Lemopemodv2ModElements.ModElement {
	public Vergers(Lemopemodv2ModElements instance) {
		super(instance, 9602);
		MinecraftForge.EVENT_BUS.register(this);
	}

	private static Item.Properties p() {
		return new Item.Properties().group(Agriculture.tab);
	}

	private static Food f(int faim, float sat) {
		return new Food.Builder().hunger(faim).saturation(sat).build();
	}

	private static EffectInstance fx(net.minecraft.potion.Effect e, int secondes, int niveau) {
		return new EffectInstance(e, secondes * 20, niveau);
	}

	private static Item nom(Item i, String n) {
		i.setRegistryName(n);
		return i;
	}

	@Override
	public void initElements() {
		for (Arbre a : Arbre.values()) {
			elements.blocks.add(() -> a.feuilles = new FeuillesFruitierBlock(a));
			elements.blocks.add(() -> a.pousse = new PousseFruitierBlock(a));
			elements.items.add(() -> new BlockItem(a.pousse, p()).setRegistryName("pousse_" + a.id));
			elements.items.add(() -> new BlockItem(a.feuilles, p()).setRegistryName("feuilles_" + a.id));
		}
		// --- fruits
		elements.items.add(() -> nom(new Item(p().food(new Food.Builder().hunger(2).saturation(0.3f).fastToEat().build())), "cerises"));
		elements.items.add(() -> nom(new Item(p().food(f(4, 0.4f))), "orange"));
		elements.items.add(() -> nom(new Item(p().food(f(2, 0.2f))), "citron"));
		elements.items.add(() -> nom(new Item(p().food(f(4, 0.5f))), "peche"));
		elements.items.add(() -> nom(new Item(p().food(f(4, 0.4f))), "poire"));
		// --- plats et boissons
		elements.items.add(() -> new BoissonItem("jus_orange", p(), "Vitesse (1 min)", () -> fx(Effects.SPEED, 60, 0)).nourrit(4));
		elements.items.add(() -> new BoissonItem("limonade", p(), "Célérité (2 min)", () -> fx(Effects.HASTE, 120, 0)).nourrit(3));
		elements.items.add(() -> nom(new Item(p().food(f(8, 0.6f))), "tarte_cerises"));
		elements.items.add(() -> nom(new SoupItem(p().maxStackSize(1).food(f(6, 0.6f))), "compote_poire"));
		elements.items.add(() -> nom(new SoupItem(p().maxStackSize(1).food(new Food.Builder().hunger(9).saturation(0.8f)
				.effect(() -> fx(Effects.REGENERATION, 8, 0), 1f).build())), "salade_fruits"));
		elements.items.add(() -> nom(new Item(p().food(f(7, 0.6f))), "peches_miel"));
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		for (Arbre a : Arbre.values()) {
			RenderTypeLookup.setRenderLayer(a.feuilles, RenderType.getCutoutMipped());
			RenderTypeLookup.setRenderLayer(a.pousse, RenderType.getCutout());
		}
	}

	private static final List<String> FEUILLES = Arrays.asList("blocks/oak_leaves", "blocks/birch_leaves", "blocks/jungle_leaves",
			"blocks/dark_oak_leaves", "blocks/acacia_leaves", "blocks/spruce_leaves");

	/** Une chance sur 150 de trouver une pousse d'arbre fruitier en cassant des feuilles vanilla. */
	@SubscribeEvent
	public void feuillesVanilla(LootTableLoadEvent event) {
		ResourceLocation n = event.getName();
		if (!"minecraft".equals(n.getNamespace()) || !FEUILLES.contains(n.getPath()))
			return;
		LootPool.Builder b = LootPool.builder().name("lemope_vergers").rolls(RandomValueRange.of(1, 1)).acceptCondition(RandomChance.builder(1f / 150));
		for (Arbre a : Arbre.values()) {
			Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", "pousse_" + a.id));
			if (it != null)
				b.addEntry(ItemLootEntry.builder(it));
		}
		event.getTable().addPool(b.build());
	}
}
