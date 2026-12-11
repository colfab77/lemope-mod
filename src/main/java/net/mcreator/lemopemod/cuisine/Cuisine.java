package net.mcreator.lemopemod.cuisine;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.gen.placement.Placement;
import net.minecraft.world.gen.placement.IPlacementConfig;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.IFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.SoupItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.Food;
import net.minecraft.item.BlockItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.horse.AbstractHorseEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.block.Block;
import net.minecraft.util.IntArray;
import net.minecraft.util.IIntArray;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.item.ItemEntity;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.mcreator.lemopemod.ui.LemopeMenu;

import net.mcreator.lemopemod.procedures.MananecromancienProcedure;
import net.mcreator.lemopemod.cuisine.client.CuisineClientOutils;
import net.mcreator.lemopemod.agriculture.BoissonItem;
import net.mcreator.lemopemod.agriculture.Agriculture;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.function.Supplier;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * La cuisine (plan valide le 7 decembre 2026), 1er lot : champignons comestibles, buche de culture, plantes-racines
 * (les blocs et graines sont dans agriculture/Espece), sechoir et plats.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Cuisine extends Lemopemodv2ModElements.ModElement {
	public static Block buche, sechoir, fumoir;
	public static TileEntityType<SechoirBlock.TE> sechoirTE;
	public static TileEntityType<FumoirBlock.TE> fumoirTE;
	public static TileEntityType<FromageBlocs.EtagereTE> etagereTE;
	public static Block baratte, chaudronFromage, etagere, meule;
	public static ContainerType<FumoirMenu> fumoirMenu;
	private static final List<Block> champignons = new ArrayList<>();
	private static ConfiguredFeature<?, ?> champignonsSauvages;

	public Cuisine(Lemopemodv2ModElements instance) {
		super(instance, 9620);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EnregistrementMod());
		MinecraftForge.EVENT_BUS.register(this);
		MinecraftForge.EVENT_BUS.register(new Conservation());
		fumoirMenu = LemopeMenu.register("fumoir_menu", FumoirMenu::new);
	}

	static Item.Properties p() {
		return new Item.Properties().group(Agriculture.tab);
	}

	static EffectInstance fx(net.minecraft.potion.Effect e, int secondes, int niveau) {
		return new EffectInstance(e, secondes * 20, niveau);
	}

	static Food f(int faim, float sat) {
		return new Food.Builder().hunger(faim).saturation(sat).build();
	}

	private static Item nom(Item i, String n) {
		return i.setRegistryName(n);
	}

	@Override
	public void initElements() {
		// --- champignons : le bloc pose et l'objet ont le meme nom
		for (Champignon c : Champignon.values()) {
			elements.blocks.add(() -> {
				ChampignonBlock b = new ChampignonBlock(c);
				c.bloc = b;
				champignons.add(b);
				return b;
			});
			elements.items.add(() -> new ChampignonItem(c, p().food(nourritureChampignon(c))));
		}
		for (Champignon c : Champignon.values())
			if (c.cultivable())
				elements.items.add(() -> nom(new Item(p().food(c == Champignon.PROFONDEURS
						? new Food.Builder().hunger(3).saturation(0.6f).setAlwaysEdible().effect(() -> fx(Effects.NIGHT_VISION, 90, 0), 1f).build()
						: f(3, 0.6f))) {
					@Override
					public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag fl) {
						t.add(new StringTextComponent(TextFormatting.GRAY + "Séché : se garde, pour les soupes et les rations"));
					}
				}, c.idSeche()));
		// --- buche de culture et sechoir
		elements.blocks.add(() -> buche = new BucheCultureBlock());
		elements.blocks.add(() -> sechoir = new SechoirBlock());
		elements.items.add(() -> nom(new BlockItem(buche, p()), "buche_culture"));
		elements.items.add(() -> nom(new BlockItem(sechoir, p()), "sechoir"));
		// --- autres aliments seches
		elements.items.add(() -> nom(new Item(p().food(new Food.Builder().hunger(2).saturation(0.5f).fastToEat().build())), "raisins_secs"));
		elements.items.add(() -> nom(new Item(p().food(f(2, 0.5f))), "tomate_sechee"));
		elements.items.add(() -> nom(new Item(p().food(new Food.Builder().hunger(5).saturation(0.8f).meat().build())), "viande_sechee"));
		elements.items.add(() -> nom(new Item(p().food(f(4, 0.7f))), "poisson_seche"));
		// --- plantes-racines (recoltes)
		elements.items.add(() -> nom(new Item(p().food(f(3, 0.4f))), "panais"));
		elements.items.add(() -> nom(new Info(p().food(f(1, 0.2f)), "Donne du sucre ; base du sirop et des alcools"), "betterave_sucriere"));
		elements.items.add(() -> nom(new Info(p().food(f(2, 0.3f)), "Clic droit sur une monture : la soigne"), "navet"));
		elements.items.add(() -> nom(new Info(p().food(f(2, 0.3f)), "Se répand tout seul si on ne le récolte pas"), "topinambour"));
		elements.items.add(() -> nom(new Info(p(), "Rare : croisement radis + ail"), "racine_raifort"));
		// --- plats
		elements.items.add(() -> nom(new SoupItem(p().maxStackSize(1).food(f(8, 0.8f))), "poelee_cepes"));
		elements.items.add(() -> nom(new Item(p().food(f(7, 0.7f))), "omelette_champignons"));
		elements.items.add(() -> nom(new SoupItem(p().maxStackSize(1).food(new Food.Builder().hunger(8).saturation(0.8f)
				.effect(() -> fx(Effects.SPEED, 90, 0), 1f).build())), "fricassee_girolles"));
		elements.items.add(() -> nom(new SoupItem(p().maxStackSize(1).food(new Food.Builder().hunger(9).saturation(0.9f)
				.effect(() -> fx(Effects.RESISTANCE, 90, 0), 1f).build())), "soupe_pied_mouton"));
		elements.items.add(() -> nom(new SoupItem(p().maxStackSize(1).food(new Food.Builder().hunger(10).saturation(1f)
				.effect(() -> fx(Effects.REGENERATION, 10, 0), 1f).build())), "morilles_creme"));
		elements.items.add(() -> new PlatNoir(p().maxStackSize(1).food(f(6, 0.6f))));
		elements.items.add(() -> nom(new SoupItem(p().maxStackSize(1).food(new Food.Builder().hunger(9).saturation(0.8f)
				.effect(() -> fx(Effects.RESISTANCE, 120, 0), 1f).effect(() -> fx(Effects.REGENERATION, 15, 0), 1f).build())), "soupe_hiver"));
		elements.items.add(() -> nom(new SoupItem(p().maxStackSize(1).food(f(7, 0.7f))), "puree_topinambour"));
		// --- fumoir (lot 2)
		elements.blocks.add(() -> fumoir = new FumoirBlock());
		elements.items.add(() -> nom(new BlockItem(fumoir, p()), "fumoir"));
		elements.items.add(() -> nom(new Item(p().food(new Food.Builder().hunger(4).saturation(0.3f).meat().build())), "viande_dragon"));
		elements.items.add(() -> new Fumage.FumeItem("jambon_fume", p().food(new Food.Builder().hunger(9).saturation(1.0f).meat().build())));
		elements.items.add(() -> new Fumage.FumeItem("saumon_fume", p().food(f(7, 1.0f))));
		elements.items.add(() -> new Fumage.FumeItem("poisson_fume", p().food(f(6, 0.9f))));
		elements.items.add(() -> new Fumage.FumeItem("saucisse_fumee", p().food(new Food.Builder().hunger(7).saturation(1.0f).meat().build())));
		elements.items.add(() -> new Fumage.FumeItem("poulet_fume", p().food(new Food.Builder().hunger(7).saturation(0.9f).meat().build())));
		elements.items.add(() -> new Fumage.FumeItem("boeuf_fume", p().food(new Food.Builder().hunger(9).saturation(1.0f).meat().build())));
		elements.items.add(() -> new Fumage.FumeItem("champignons_fumes", p().food(f(4, 0.8f))));
		elements.items.add(() -> new Fumage.FumeItem("viande_dragon_fumee", p().food(new Food.Builder().hunger(12).saturation(1.2f).meat()
				.effect(() -> fx(Effects.STRENGTH, 60, 0), 1f).build())));
		elements.items.add(() -> nom(new Info(p().maxStackSize(16).food(new Food.Builder().hunger(14).saturation(1.2f).build()),
				"Nourrit à fond ; ne pourrit pas. Idéale pour les donjons"), "ration_voyage"));
		// --- fromages (lot 4)
		elements.blocks.add(() -> baratte = new FromageBlocs.Baratte());
		elements.blocks.add(() -> chaudronFromage = new FromageBlocs.Chaudron());
		elements.blocks.add(() -> etagere = new FromageBlocs.Etagere());
		elements.blocks.add(() -> meule = new FromageBlocs.Meule());
		elements.items.add(() -> nom(new BlockItem(baratte, p()), "baratte"));
		elements.items.add(() -> nom(new BlockItem(chaudronFromage, p()), "chaudron_fromage"));
		elements.items.add(() -> nom(new BlockItem(etagere, p()), "etagere_affinage"));
		elements.items.add(() -> nom(new BlockItem(meule, p().maxStackSize(1)) {
			@Override
			public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag fl) {
				t.add(new StringTextComponent(TextFormatting.GRAY + "Pose-la : 8 parts. Les nains la rachètent cher."));
			}
		}, "meule_naine"));
		elements.items.add(() -> nom(new Info(p().maxStackSize(1), "Lait de brebis : baratte ou chaudron à fromage"), "lait_brebis"));
		elements.items.add(() -> nom(new Info(p(), "Fait cailler le lait chaud du chaudron à fromage"), "presure"));
		elements.items.add(() -> nom(new Item(p().food(f(2, 0.4f))), "creme"));
		elements.items.add(() -> nom(new Info(p(), "Avec le moule à fromage : fromage frais"), "caille"));
		elements.items.add(() -> nom(new Info(p(), "Avec le moule à fromage : fromage de brebis frais"), "caille_brebis"));
		elements.items.add(() -> new Moule(p().maxStackSize(1)));
		elements.items.add(() -> nom(new Info(p(), "Pour le camembert (sur un fromage frais)"), "moisissure_blanche"));
		elements.items.add(() -> nom(new Info(p().food(f(3, 0.3f)), "Affine-le en cave sur l'étagère : tomme en 2 jours"), "fromage_frais"));
		elements.items.add(() -> nom(new Info(p().food(f(3, 0.3f)), "Affine-le en cave : fromage de brebis en 2 jours"), "fromage_brebis_frais"));
		elements.items.add(() -> nom(new Info(p(), "Affine-le en cave : camembert en 3 jours"), "camembert_jeune"));
		elements.items.add(() -> nom(new Info(p(), "Affine-le en cave : bleu des cavernes en 5 jours"), "bleu_jeune"));
		elements.items.add(() -> nom(new Info(p().maxStackSize(16), "Affine-la en cave : meule des nains en 7 jours"), "meule_jeune"));
		elements.items.add(() -> nom(new Item(p().food(f(6, 0.9f))), "tomme"));
		elements.items.add(() -> nom(new Item(p().food(new Food.Builder().hunger(5).saturation(0.8f).setAlwaysEdible()
				.effect(() -> fx(Effects.NIGHT_VISION, 120, 0), 1f).build())), "bleu_cavernes"));
		elements.items.add(() -> nom(new Item(p().food(new Food.Builder().hunger(5).saturation(0.8f).effect(() -> fx(Effects.SPEED, 60, 0), 1f).build())),
				"fromage_brebis"));
		elements.items.add(() -> nom(new Info(p(), "Gâté : appât de pêche, ou compost (poudre d'os)"), "fromage_moisi"));
		elements.items.add(() -> new Fumage.FumeItem("fromage_fume", p().food(f(7, 1.0f))));
		elements.items.add(() -> new BoissonItem("sauce_raifort", p(), "Force (30 s) : ça pique !", () -> fx(Effects.STRENGTH, 30, 0)));
	}

	private static Food nourritureChampignon(Champignon c) {
		Food.Builder b = new Food.Builder().hunger(c.faim).saturation(c.saturation);
		if (c == Champignon.FAUX_CEPE)
			b.setAlwaysEdible().effect(() -> fx(Effects.POISON, 12, 0), 1f).effect(() -> fx(Effects.NAUSEA, 12, 0), 1f);
		else if (c == Champignon.MORILLE) // crue, la morille rend malade : il faut la cuisiner
			b.effect(() -> fx(Effects.NAUSEA, 8, 0), 1f);
		else if (c == Champignon.PROFONDEURS)
			b.setAlwaysEdible().effect(() -> fx(Effects.NIGHT_VISION, 30, 0), 1f);
		return b.build();
	}

	/** Un objet avec une ligne d'explication. */
	public static class Info extends Item {
		private final String info;

		public Info(Item.Properties p, String info) {
			super(p);
			this.info = info;
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			t.add(new StringTextComponent(TextFormatting.GRAY + info));
		}
	}

	/** Un champignon : se mange, ou se pose a l'ombre. Le cepe et le faux-cepe se ressemblent : la loupe les distingue. */
	public static class ChampignonItem extends BlockItem {
		public final Champignon espece;

		public ChampignonItem(Champignon c, Item.Properties p) {
			super(c.bloc, p);
			this.espece = c;
			setRegistryName(c.id);
		}

		@Override
		public String getTranslationKey() {
			return getDefaultTranslationKey();
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			if (espece == Champignon.CEPE || espece == Champignon.FAUX_CEPE) {
				Boolean loupe = net.minecraftforge.fml.DistExecutor.unsafeCallWhenOn(Dist.CLIENT, () -> () -> CuisineClientOutils.joueurALoupe());
				if (loupe == null || !loupe)
					t.add(new StringTextComponent(TextFormatting.GRAY + "Vrai ou faux cèpe ? Une loupe d'herboriste sur soi le dirait."));
				else if (espece == Champignon.CEPE)
					t.add(new StringTextComponent(TextFormatting.GREEN + "Vrai cèpe : comestible"));
				else
					t.add(new StringTextComponent(TextFormatting.RED + "Faux-cèpe : vénéneux !"));
			} else if (espece == Champignon.MORILLE)
				t.add(new StringTextComponent(TextFormatting.GRAY + "Crue, elle rend malade : à cuisiner. Très recherchée."));
			else if (espece == Champignon.PROFONDEURS)
				t.add(new StringTextComponent(TextFormatting.AQUA + "Vision nocturne"));
			else if (espece == Champignon.TROMPETTE)
				t.add(new StringTextComponent(TextFormatting.DARK_PURPLE + "Pour le plat noir du nécromancien"));
			t.add(new StringTextComponent(TextFormatting.DARK_GRAY + "Se pose à l'ombre ; se cultive sur une bûche de culture"));
		}
	}

	/** Plat noir aux trompettes de la mort : rend du mana de necromancien. */
	public static class PlatNoir extends SoupItem {
		public PlatNoir(Item.Properties p) {
			super(p);
			setRegistryName("plat_noir");
		}

		@Override
		public ItemStack onItemUseFinish(ItemStack s, World w, LivingEntity e) {
			if (!w.isRemote && e instanceof PlayerEntity)
				MananecromancienProcedure.ajouter((PlayerEntity) e, 400);
			return super.onItemUseFinish(s, w, e);
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			t.add(new StringTextComponent(TextFormatting.DARK_PURPLE + "Rend 400 de mana de nécromancien"));
		}
	}

	// ------------------------------------------------------------------ sechoir

	private static Map<Item, Item> SECHAGE;

	private static Item it(String id) {
		return ForgeRegistries.ITEMS.getValue(new ResourceLocation(id.contains(":") ? id : "lemopemodv2:" + id));
	}

	/** Ce que donne l'objet une fois seche, ou null s'il ne se seche pas. */
	public static ItemStack seche(ItemStack s) {
		if (SECHAGE == null) {
			Map<Item, Item> m = new HashMap<>();
			for (Champignon c : Champignon.values())
				if (c.cultivable())
					m.put(c.objet(), c.seche());
			m.put(it("grappe_raisin"), it("raisins_secs"));
			m.put(it("tomate"), it("tomate_sechee"));
			for (String v : new String[]{"minecraft:beef", "minecraft:porkchop", "minecraft:mutton", "minecraft:rabbit", "minecraft:chicken"})
				m.put(it(v), it("viande_sechee"));
			m.put(Items.COD, it("poisson_seche"));
			m.put(Items.SALMON, it("poisson_seche"));
			m.put(Items.ROTTEN_FLESH, Items.LEATHER);
			m.remove(null);
			m.remove(Items.AIR);
			SECHAGE = m;
		}
		Item r = SECHAGE.get(s.getItem());
		return r == null || r == Items.AIR ? null : new ItemStack(r);
	}

	// ------------------------------------------------------------------ evenements

	private static final String[] MONTURES = {"dromaxe", "wylkroms", "belbe", "belier", "monture", "chameau"};

	/** Le navet nourrit les montures : clic droit sur un cheval, un dromaxe, un belier... la soigne de 4 coeurs. */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public void navet(PlayerInteractEvent.EntityInteract event) {
		ItemStack s = event.getItemStack();
		Entity cible = event.getTarget();
		if (s.isEmpty() || s.getItem() != it("navet") || !(cible instanceof LivingEntity))
			return;
		LivingEntity m = (LivingEntity) cible;
		boolean monture = m instanceof AbstractHorseEntity;
		ResourceLocation id = m.getType().getRegistryName();
		if (!monture && id != null)
			for (String n : MONTURES)
				if (id.getPath().contains(n))
					monture = true;
		if (!monture || m.getHealth() >= m.getMaxHealth())
			return;
		if (!event.getWorld().isRemote) {
			m.heal(8f);
			if (!event.getPlayer().abilities.isCreativeMode)
				s.shrink(1);
			((ServerWorld) event.getWorld()).spawnParticle(ParticleTypes.HEART, m.getPosX(), m.getPosY() + m.getHeight(), m.getPosZ(), 3, 0.3, 0.2, 0.3, 0);
		}
		event.setCanceled(true);
		event.setCancellationResult(ActionResultType.func_233537_a_(event.getWorld().isRemote));
	}

	/** Moule a fromage : il sert dans la recette et revient dans l'etabli. */
	public static class Moule extends Info {
		public Moule(Item.Properties p) {
			super(p, "Caillé + moule = fromage frais (le moule est rendu)");
			setRegistryName("moule_fromage");
		}

		@Override
		public boolean hasContainerItem(ItemStack s) {
			return true;
		}

		@Override
		public ItemStack getContainerItem(ItemStack s) {
			return new ItemStack(this);
		}
	}

	/** Seau vide sur une brebis : lait de brebis. */
	@SubscribeEvent
	public void traire(PlayerInteractEvent.EntityInteract event) {
		ItemStack s = event.getItemStack();
		if (s.getItem() != Items.BUCKET || !(event.getTarget() instanceof net.minecraft.entity.passive.SheepEntity)
				|| ((net.minecraft.entity.passive.SheepEntity) event.getTarget()).isChild())
			return;
		if (!event.getWorld().isRemote) {
			PlayerEntity j = event.getPlayer();
			Item lait = it("lait_brebis");
			if (lait == null)
				return;
			j.playSound(net.minecraft.util.SoundEvents.ENTITY_COW_MILK, 1f, 1.2f);
			if (!j.abilities.isCreativeMode)
				s.shrink(1);
			ItemStack l = new ItemStack(lait);
			if (!j.inventory.addItemStackToInventory(l))
				j.dropItem(l, false);
		}
		event.setCanceled(true);
		event.setCancellationResult(ActionResultType.func_233537_a_(event.getWorld().isRemote));
	}

	/** Les veaux donnent de la presure. */
	@SubscribeEvent
	public void presure(LivingDropsEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote || !e.isChild() || !(e instanceof net.minecraft.entity.passive.CowEntity))
			return;
		Item p = it("presure");
		if (p != null)
			event.getDrops().add(new ItemEntity(e.world, e.getPosX(), e.getPosY(), e.getPosZ(), new ItemStack(p, 2)));
	}

	/** Les dragons laissent de la viande de dragon (a fumer). */
	@SubscribeEvent
	public void viandeDragon(LivingDropsEvent event) {
		LivingEntity e = event.getEntityLiving();
		ResourceLocation id = e.getType().getRegistryName();
		if (id == null || e.world.isRemote || !id.toString().startsWith("lemopemodv2:dragon"))
			return;
		Item v = it("viande_dragon");
		if (v != null)
			event.getDrops().add(new ItemEntity(e.world, e.getPosX(), e.getPosY(), e.getPosZ(), new ItemStack(v, 1 + e.world.rand.nextInt(3))));
	}

	static TileEntity te(LemopeMenu m) {
		return m.world.getTileEntity(new net.minecraft.util.math.BlockPos(m.x, m.y, m.z));
	}

	/** Fenetre du fumoir : 4 aliments, 1 bois. */
	public static class FumoirMenu extends LemopeMenu {
		public final IIntArray data;

		public FumoirMenu(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(fumoirMenu, id, inv, extraData, FumoirBlock.TE.TAILLE, true);
			TileEntity t = te(this);
			data = !world.isRemote && t instanceof FumoirBlock.TE ? ((FumoirBlock.TE) t).data : new IntArray(7);
			for (int i = 0; i < 4; i++)
				filtered(i, 44 + (i % 2) * 22, 20 + (i / 2) * 22, s -> Fumage.fume(s.getItem()) != null || Fumage.estFume(s));
			filtered(FumoirBlock.TE.BOIS, 116, 52, FumoirBlock::bois);
			playerInventory(inv, 8, 100);
			trackIntArray(data);
		}
	}

	/** Les champignons sauvages poussent dans tout l'Overworld (le tri par biome se fait a la generation). */
	@SubscribeEvent
	public void biomes(BiomeLoadingEvent event) {
		Biome.Category c = event.getCategory();
		if (c == Biome.Category.NETHER || c == Biome.Category.THEEND || c == Biome.Category.NONE || champignonsSauvages == null)
			return;
		event.getGeneration().getFeatures(GenerationStage.Decoration.VEGETAL_DECORATION).add(() -> champignonsSauvages);
	}

	private static class EnregistrementMod {
		@SubscribeEvent
		public void tileEntities(RegistryEvent.Register<TileEntityType<?>> event) {
			sechoirTE = TileEntityType.Builder.create(SechoirBlock.TE::new, sechoir).build(null);
			sechoirTE.setRegistryName("sechoir");
			event.getRegistry().register(sechoirTE);
			fumoirTE = TileEntityType.Builder.create(FumoirBlock.TE::new, fumoir).build(null);
			fumoirTE.setRegistryName("fumoir");
			event.getRegistry().register(fumoirTE);
			etagereTE = TileEntityType.Builder.create(FromageBlocs.EtagereTE::new, etagere).build(null);
			etagereTE.setRegistryName("etagere_affinage");
			event.getRegistry().register(etagereTE);
		}

		@SubscribeEvent
		public void features(RegistryEvent.Register<Feature<?>> event) {
			Feature<NoFeatureConfig> f = new ChampignonsSauvages();
			f.setRegistryName("champignons_sauvages");
			event.getRegistry().register(f);
			champignonsSauvages = f.withConfiguration(IFeatureConfig.NO_FEATURE_CONFIG).withPlacement(Placement.NOPE.configure(IPlacementConfig.NO_PLACEMENT_CONFIG));
			Registry.register(WorldGenRegistries.CONFIGURED_FEATURE, new ResourceLocation("lemopemodv2:champignons_sauvages"), champignonsSauvages);
		}
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		for (Block b : champignons)
			RenderTypeLookup.setRenderLayer(b, RenderType.getCutout());
		RenderTypeLookup.setRenderLayer(buche, RenderType.getCutout());
		RenderTypeLookup.setRenderLayer(sechoir, RenderType.getCutout());
		RenderTypeLookup.setRenderLayer(baratte, RenderType.getCutout());
		RenderTypeLookup.setRenderLayer(chaudronFromage, RenderType.getCutout());
		RenderTypeLookup.setRenderLayer(etagere, RenderType.getCutout());
	}
}
