package net.mcreator.lemopemod.nain;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.items.ItemHandlerHelper;

import net.minecraft.world.gen.feature.template.RuleTest;
import net.minecraft.world.gen.feature.template.BlockMatchRuleTest;
import net.minecraft.world.gen.feature.OreFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.itemgroup.MineraisItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Les nouveaux minerais (peuple des nains, guilde, donjon, futurs mondes grec et asiatique).
 * Chaque minerai : un bloc de minerai, ce qu'il donne (metal brut, gemme, poudre...), un lingot pour les metaux, un bloc de stockage.
 * Textures et fichiers json : python3 outils/nains/minerais.py
 *
 * Regle du mithril : le mithril brut ne se fond PAS au four. On l'apporte a un nain (clic droit) : il garde une taxe
 * et rend des lingots. Chaque echange fait monter la confiance du clan (ConfianceNains). A 100 % de confiance,
 * le haut fourneau des nains (a venir) permettra de le fondre soi-meme.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class MineraisNains extends Lemopemodv2ModElements.ModElement {

	public enum Sorte {
		/** minerai -> metal brut -> lingot */
		METAL,
		/** minerai -> gemme (ou eclat, poudre, combustible) */
		GEMME
	}

	public enum Ou {
		/** la dimension du mod seulement (jamais l'Overworld) */
		ARCANUM,
		/** la dimension du mod et l'Overworld */
		PARTOUT, NETHER, END
	}

	public enum Minerai {
		// id, nom, sorte, outil (0 bois, 1 pierre, 2 fer, 3 diamant, 4 netherite), durete, lumiere, monde, hauteur max, taille du filon, filons par chunk, biomes, usage
		ETAIN("etain", "Étain", Sorte.METAL, 1, 3F, 0, Ou.PARTOUT, 64, 9, 10, null, "Métal commun et tendre. Alliages, outils des nains."),
		ARGENT("argent", "Argent", Sorte.METAL, 2, 3F, 0, Ou.ARCANUM, 40, 8, 5, null, "Redouté des loups-garous et des vampires."),
		ORICHALQUE("orichalque", "Orichalque", Sorte.METAL, 2, 3.5F, 0, Ou.ARCANUM, 48, 6, 3, null, "Métal doré des anciens. Aussi dans le futur monde grec."),
		PLATINE("platine", "Platine", Sorte.METAL, 2, 4F, 0, Ou.ARCANUM, 24, 5, 3, null, "Métal précieux et inaltérable. Bijoux, commerce, runes."),
		LIHRIUM("lihrium", "Lihrium", Sorte.METAL, 2, 3.5F, 0, Ou.ARCANUM, 40, 6, 4, "eau", "Métal turquoise, sous les mers et les rivières. Ne rouille jamais."),
		FERROCENDRE("ferrocendre", "Ferrocendre", Sorte.METAL, 3, 5F, 0, Ou.ARCANUM, 16, 6, 4, null, "Fer noir des profondeurs, près de la lave. Armes lourdes, enclume runique."),
		ITHILDIN("ithildin", "Ithildin", Sorte.METAL, 3, 4.5F, 4, Ou.ARCANUM, 100, 4, 3, "montagne", "Argent-de-lune des montagnes. Brille sous la lune."),
		MITHRIL("mithril", "Mithril", Sorte.METAL, 3, 5F, 0, Ou.ARCANUM, 20, 4, 2, null, "Seuls les nains savent le travailler. Léger et presque indestructible."),
		IRIDIUM("iridium", "Iridium", Sorte.METAL, 3, 6F, 0, Ou.ARCANUM, 16, 3, 1, null, "Métal rare et irisé, très dense."),
		ADAMANTIUM("adamantium", "Adamantium", Sorte.METAL, 4, 8F, 0, Ou.ARCANUM, 12, 3, 1, null, "Le métal le plus dur du monde. Pioche en netherite requise."),
		ORICRON("oricron", "Oricron", Sorte.METAL, 4, 8F, 0, Ou.ARCANUM, 14, 3, 1, null, "Métal rouge sang veiné d'émeraude. Lame et lance d'Oricron. Pioche en netherite requise."),
		SAPHIR("saphir", "Saphir", Sorte.GEMME, 2, 3F, 0, Ou.ARCANUM, 30, 3, 2, null, "Gemme bleue. Magie de l'eau et de la glace, joaillerie."),
		SOMBRELITE("sombrelite", "Sombrelite", Sorte.GEMME, 3, 5F, 0, Ou.ARCANUM, 10, 4, 2, null, "Cristal noir du fond du monde. Magie de l'ombre."),
		PIERRE_RUNIQUE("pierre_runique", "Pierre-runique", Sorte.GEMME, 2, 3.5F, 3, Ou.ARCANUM, 40, 8, 3, null, "Base de toutes les runes des nains (enclume runique)."),
		PYROCHARBON("pyrocharbon", "Pyrocharbon", Sorte.GEMME, 1, 3F, 0, Ou.ARCANUM, 32, 10, 5, null, "Combustible : brûle 4 fois plus longtemps que le charbon."),
		AMBREFEU("ambrefeu", "Ambrefeu", Sorte.GEMME, 2, 3F, 6, Ou.NETHER, 120, 5, 6, null, "Gemme de feu du Nether. Cœur des runes de feu, carburant de forge."),
		SOUFRE("soufre", "Soufre", Sorte.GEMME, 0, 2F, 0, Ou.NETHER, 120, 10, 8, null, "Avec du charbon : poudre à canon. Plus tard : dynamite des nains."),
		AETHERIUM("aetherium", "Aetherium", Sorte.GEMME, 3, 5F, 7, Ou.END, 80, 5, 5, null, "Cristal céleste de l'End. Magie la plus haute.");

		public final String id, nom, usage, biomes;
		public final Sorte sorte;
		public final int outil, lumiere, hauteur, filon, nombre;
		public final float durete;
		public final Ou ou;
		public Block minerai, bloc;
		/** ce que donne le minerai (metal brut, gemme, eclat, poudre, combustible) */
		public Item produit;
		/** lingot (metaux seulement) */
		public Item lingot;
		ConfiguredFeature<?, ?> filonConfigure;

		Minerai(String id, String nom, Sorte sorte, int outil, float durete, int lumiere, Ou ou, int hauteur, int filon, int nombre, String biomes,
				String usage) {
			this.id = id;
			this.nom = nom;
			this.sorte = sorte;
			this.outil = outil;
			this.durete = durete;
			this.lumiere = lumiere;
			this.ou = ou;
			this.hauteur = hauteur;
			this.filon = filon;
			this.nombre = nombre;
			this.biomes = biomes;
			this.usage = usage;
		}

		/** nom du produit (registre) : mithril_brut, saphir, eclat_runique... */
		public String idProduit() {
			if (this == PIERRE_RUNIQUE)
				return "eclat_runique";
			return sorte == Sorte.METAL ? id + "_brut" : id;
		}
	}

	public static final int TEMPS_PYROCHARBON = 6400;

	public MineraisNains(Lemopemodv2ModElements instance) {
		super(instance, 9390);
		MinecraftForge.EVENT_BUS.register(this);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Filons());
	}

	@Override
	public void initElements() {
		for (Minerai m : Minerai.values()) {
			elements.blocks.add(() -> m.minerai = new BlocMinerai(m));
			elements.blocks.add(() -> m.bloc = new BlocStockage(m));
			elements.items.add(() -> new ObjetBloc(m.minerai, m, true).setRegistryName(m.minerai.getRegistryName()));
			elements.items.add(() -> new ObjetBloc(m.bloc, m, false).setRegistryName(m.bloc.getRegistryName()));
			elements.items.add(() -> m.produit = new Produit(m, false).setRegistryName(m.idProduit()));
			if (m.sorte == Sorte.METAL)
				elements.items.add(() -> m.lingot = new Produit(m, true).setRegistryName("lingot_" + m.id));
		}
	}

	// ------------------------------------------------------------------ blocs
	private static final java.util.Random HASARD = new java.util.Random();

	static class BlocMinerai extends Block {
		final Minerai m;

		BlocMinerai(Minerai m) {
			super(Block.Properties.create(Material.ROCK, m.ou == Ou.NETHER ? MaterialColor.NETHERRACK : m.ou == Ou.END ? MaterialColor.SAND : MaterialColor.STONE)
					.sound(m.ou == Ou.NETHER ? SoundType.NETHER_ORE : SoundType.STONE).hardnessAndResistance(m.durete, 3F + m.durete)
					.setLightLevel(s -> m.lumiere).harvestLevel(m.outil).harvestTool(ToolType.PICKAXE).setRequiresTool());
			this.m = m;
			setRegistryName("minerai_" + m.id);
		}

		@Override
		public int getExpDrop(net.minecraft.block.BlockState state, net.minecraft.world.IWorldReader world, net.minecraft.util.math.BlockPos pos,
				int fortune, int silktouch) {
			if (silktouch > 0 || m.sorte == Sorte.METAL)
				return 0;
			return 2 + HASARD.nextInt(3 + m.outil * 2);
		}
	}

	static class BlocStockage extends Block {
		BlocStockage(Minerai m) {
			super(Block.Properties.create(m.sorte == Sorte.METAL ? Material.IRON : Material.ROCK)
					.sound(m.sorte == Sorte.METAL ? SoundType.METAL : SoundType.STONE).hardnessAndResistance(5F, 6F + m.durete)
					.setLightLevel(s -> m.lumiere).harvestLevel(Math.min(m.outil, 2)).harvestTool(ToolType.PICKAXE).setRequiresTool());
			setRegistryName("bloc_" + m.id);
		}
	}

	// ------------------------------------------------------------------ objets
	static class ObjetBloc extends BlockItem {
		final Minerai m;
		final boolean minerai;

		ObjetBloc(Block b, Minerai m, boolean minerai) {
			super(b, new Item.Properties().group(MineraisItemGroup.tab));
			this.m = m;
			this.minerai = minerai;
		}

		@Override
		public int getBurnTime(ItemStack s) {
			return !minerai && m == Minerai.PYROCHARBON ? TEMPS_PYROCHARBON * 10 : -1;
		}
	}

	static class Produit extends Item {
		final Minerai m;
		final boolean lingot;

		Produit(Minerai m, boolean lingot) {
			super(new Item.Properties().group(MineraisItemGroup.tab));
			this.m = m;
			this.lingot = lingot;
		}

		@Override
		public int getBurnTime(ItemStack s) {
			return m == Minerai.PYROCHARBON ? TEMPS_PYROCHARBON : -1;
		}

		@Override
		public boolean hasEffect(ItemStack s) {
			return m == Minerai.AETHERIUM || (lingot && m == Minerai.ADAMANTIUM);
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			t.add(new StringTextComponent(TextFormatting.GRAY + m.usage));
			if (m == Minerai.MITHRIL && !lingot) {
				t.add(new StringTextComponent(TextFormatting.GOLD + "Ne se fond pas au four. Clic droit sur un nain : il garde une taxe"));
				t.add(new StringTextComponent(TextFormatting.GOLD + "et te rend des lingots. La taxe baisse avec la confiance du clan."));
			}
		}
	}

	// ------------------------------------------------------------------ generation
	private static class Filons {
		@SubscribeEvent
		public void enregistrer(RegistryEvent.Register<Feature<?>> event) {
			for (Minerai m : Minerai.values()) {
				RuleTest cible = m.ou == Ou.NETHER ? OreFeatureConfig.FillerBlockType.NETHERRACK
						: m.ou == Ou.END ? new BlockMatchRuleTest(Blocks.END_STONE) : OreFeatureConfig.FillerBlockType.BASE_STONE_OVERWORLD;
				m.filonConfigure = Feature.ORE.withConfiguration(new OreFeatureConfig(cible, m.minerai.getDefaultState(), m.filon)).range(m.hauteur).square()
						.func_242731_b(m.nombre);
				Registry.register(WorldGenRegistries.CONFIGURED_FEATURE, new ResourceLocation("lemopemodv2:filon_" + m.id), m.filonConfigure);
			}
		}
	}

	@SubscribeEvent
	public void ajouterAuxBiomes(BiomeLoadingEvent event) {
		Biome.Category c = event.getCategory();
		for (Minerai m : Minerai.values()) {
			boolean ok;
			if (m.ou == Ou.NETHER)
				ok = c == Biome.Category.NETHER;
			else if (m.ou == Ou.END)
				ok = c == Biome.Category.THEEND;
			else if (m.ou == Ou.PARTOUT)
				ok = c != Biome.Category.NETHER && c != Biome.Category.THEEND;
			else if (event.getName() == null || !"lemopemodv2".equals(event.getName().getNamespace()))
				ok = false; // les biomes du mod n'existent que dans Arcanum Mortem
			else if ("eau".equals(m.biomes))
				ok = c == Biome.Category.OCEAN || c == Biome.Category.RIVER || c == Biome.Category.BEACH || c == Biome.Category.SWAMP;
			else if ("montagne".equals(m.biomes))
				ok = c == Biome.Category.EXTREME_HILLS || c == Biome.Category.ICY || c == Biome.Category.TAIGA;
			else
				ok = true;
			if (ok && m.filonConfigure != null)
				event.getGeneration().getFeatures(GenerationStage.Decoration.UNDERGROUND_ORES).add(() -> m.filonConfigure);
		}
	}

	// ------------------------------------------------------------------ le mithril chez les nains
	@SubscribeEvent(priority = EventPriority.HIGH)
	public void echangeMithril(PlayerInteractEvent.EntityInteract event) {
		Entity cible = event.getTarget();
		ItemStack s = event.getItemStack();
		if (!(cible instanceof NainEntity) || s.isEmpty() || s.getItem() != Minerai.MITHRIL.produit)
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
		int n = s.getCount();
		if (n < 2) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "Le nain ricane : « Apporte-moi au moins 2 morceaux de mithril brut. »"), true);
			return;
		}
		int confiance = ConfianceNains.get(p);
		int taxe = Math.max(1, Math.round(n * ConfianceNains.taux(confiance)));
		int rendu = n - taxe;
		s.shrink(n);
		ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(Minerai.MITHRIL.lingot, rendu));
		int apres = ConfianceNains.ajouter(p, 1);
		p.world.playSound(null, nain.getPosition(), SoundEvents.BLOCK_ANVIL_USE, SoundCategory.NEUTRAL, 0.8F, 0.9F);
		nain.swingArm(Hand.MAIN_HAND);
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Le nain garde " + taxe + " mithril brut comme taxe et te rend " + rendu
				+ " lingot" + (rendu > 1 ? "s" : "") + " de mithril. Confiance du clan : " + apres + " %"), false);
	}

	@SubscribeEvent
	public void nainTue(LivingDeathEvent event) {
		if (event.getEntityLiving() instanceof NainEntity && event.getSource().getTrueSource() instanceof PlayerEntity
				&& !event.getEntityLiving().world.isRemote)
			ConfianceNains.ajouter((PlayerEntity) event.getSource().getTrueSource(), -10);
	}
}
