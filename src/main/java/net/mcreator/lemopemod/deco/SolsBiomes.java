package net.mcreator.lemopemod.deco;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.gen.surfacebuilders.SurfaceBuilderConfig;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilder;
import net.minecraft.world.gen.surfacebuilders.ConfiguredSurfaceBuilder;
import net.minecraft.world.gen.placement.Placement;
import net.minecraft.world.gen.placement.IPlacementConfig;
import net.minecraft.world.gen.feature.IFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.chunk.IChunk;
import net.minecraft.world.biome.Biome;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.block.SableblancBlock;
import net.mcreator.lemopemod.block.GresblancBlock;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;

/**
 * Les sols et les roches des deserts et des neiges d'Arcanum Mortem : du haut du terrain jusqu'a la hauteur FOND, plus rien n'est en bloc de
 * Minecraft. Plus bas, on retrouve la pierre ordinaire. Les decors poses dessus (rochers, arbres, ruines) sont dans DecorsBiomes.
 * Les roches sont dans l'etiquette base_stone_overworld : tous les filons y naissent comme avant.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class SolsBiomes extends Lemopemodv2ModElements.ModElement {
	/** Sous cette hauteur, la pierre de Minecraft revient (melange sur 5 blocs). */
	private static final int FOND = 26;
	/** Les couches des mesas, de bas en haut ; elles se repetent. */
	private static final String[] COUCHES = {"roche_mesa", "roche_mesa", "roche_mesa", "argile_ocre", "argile_ocre", "roche_mesa", "argile_creme",
			"gres_rouille", "gres_rouille", "gres_rouille", "roche_mesa", "argile_ocre", "gres_rouille", "gres_rouille", "argile_creme", "argile_creme"};

	enum Pays {
		RATS("les_terres_de_secheresse"), DUNES("les_dunes_sans_fin"), BRAISES("le_desertde_braises_blanches"), MONTBLIZARD("montblizard"), FROIDHIVER(
				"froidhiver"), VALLEE("valleedu_blizzard"), GIVRELAME("givrelame"), CRISTALFIGE("lacde_cristalfige"), VOLCANS("leslacsdecraterevolcanique");

		final String id;
		ConfiguredSurfaceBuilder<?> sol;
		ConfiguredFeature<?, ?> decor;

		Pays(String id) {
			this.id = id;
		}

		boolean neige() {
			return this.ordinal() >= MONTBLIZARD.ordinal() && this.ordinal() <= CRISTALFIGE.ordinal();
		}
	}

	public SolsBiomes(Lemopemodv2ModElements instance) {
		super(instance, 9771);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Registre());
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, SolsBiomes::onBiome);
	}

	// ------------------------------------------------------------------ reconnaitre un sol
	static BlockState etat(String id) {
		return BlocsPeuples.BLOCS.get(id).getDefaultState();
	}

	/** Un bloc de neige : celui de Minecraft ou ceux de la dimension. */
	public static boolean neige(BlockState s) {
		Block b = s.getBlock();
		return b == Blocks.SNOW_BLOCK || b == BlocsPeuples.BLOCS.get("neige_scintillante") || b == BlocsPeuples.BLOCS.get("neige_tassee");
	}

	/** Le sable et le gres d'un desert, ou vivent les fennecs, les rats et le ver des sables. */
	public static boolean desert(BlockState s) {
		Block b = s.getBlock();
		return b == Blocks.SAND || b == Blocks.RED_SAND || b == Blocks.SANDSTONE || b == Blocks.RED_SANDSTONE || b == BlocsPeuples.BLOCS.get("sable_rouille")
				|| b == BlocsPeuples.BLOCS.get("sable_dunes") || b == BlocsPeuples.BLOCS.get("gres_rouille") || b == BlocsPeuples.BLOCS.get("gres_dunes");
	}

	/** Les sols et les roches naturels de la dimension (ce que la magie et les compagnons ont le droit de creuser). */
	public static boolean naturel(BlockState s) {
		if (neige(s) || desert(s))
			return true;
		Block b = s.getBlock();
		for (String id : new String[]{"roche_mesa", "argile_ocre", "argile_creme", "roche_ambree", "granit_givre", "glace_cristal", "terre_craquelee_rouge"})
			if (b == BlocsPeuples.BLOCS.get(id))
				return true;
		return false;
	}

	/** Ce que les grottes et les ravins traversent. */
	public static List<Block> creusables() {
		List<Block> l = new ArrayList<>();
		for (String id : new String[]{"sable_rouille", "gres_rouille", "terre_craquelee_rouge", "roche_mesa", "argile_ocre", "argile_creme", "sable_dunes",
				"gres_dunes", "roche_ambree", "neige_scintillante", "neige_tassee", "granit_givre", "glace_cristal", "glace_ancienne"})
			l.add(BlocsPeuples.BLOCS.get(id));
		return l;
	}

	/** La roche d'une mesa a cette hauteur. */
	static BlockState couche(int y) {
		return etat(COUCHES[Math.floorMod(y, COUCHES.length)]);
	}

	// ------------------------------------------------------------------ enregistrement
	private static void onBiome(BiomeLoadingEvent event) {
		if (event.getName() == null || !"lemopemodv2".equals(event.getName().getNamespace()))
			return;
		for (Pays p : Pays.values())
			if (p.id.equals(event.getName().getPath())) {
				if (p.sol != null)
					event.getGeneration().withSurfaceBuilder(p.sol);
				event.getGeneration().getFeatures(GenerationStage.Decoration.TOP_LAYER_MODIFICATION).add(() -> p.decor);
			}
	}

	private static class Registre {
		@SubscribeEvent
		public void sols(RegistryEvent.Register<SurfaceBuilder<?>> event) {
			for (Pays p : Pays.values()) {
				if (p == Pays.VOLCANS)
					continue;
				Sol s = new Sol(p);
				event.getRegistry().register(s.setRegistryName("sol_" + p.id));
				p.sol = s.func_242929_a(s.config());
				Registry.register(WorldGenRegistries.CONFIGURED_SURFACE_BUILDER, new ResourceLocation("lemopemodv2", "sol_" + p.id), p.sol);
			}
		}

		@SubscribeEvent
		public void decors(RegistryEvent.Register<Feature<?>> event) {
			for (Pays p : Pays.values()) {
				DecorsBiomes d = new DecorsBiomes(p);
				event.getRegistry().register(d.setRegistryName("decor_" + p.id));
				p.decor = d.withConfiguration(IFeatureConfig.NO_FEATURE_CONFIG).withPlacement(Placement.NOPE.configure(IPlacementConfig.NO_PLACEMENT_CONFIG));
				Registry.register(WorldGenRegistries.CONFIGURED_FEATURE, new ResourceLocation("lemopemodv2", "decor_" + p.id), p.decor);
			}
		}
	}

	/** Le sol habituel de Minecraft (dessus, dessous), puis toute la pierre qui reste en dessous devient la roche du biome. */
	private static class Sol extends SurfaceBuilder<SurfaceBuilderConfig> {
		private final Pays pays;

		Sol(Pays pays) {
			super(SurfaceBuilderConfig.field_237203_a_);
			this.pays = pays;
		}

		SurfaceBuilderConfig config() {
			switch (this.pays) {
				case RATS :
					return new SurfaceBuilderConfig(etat("sable_rouille"), etat("gres_rouille"), etat("sable_rouille"));
				case DUNES :
					return new SurfaceBuilderConfig(etat("sable_dunes"), etat("gres_dunes"), etat("sable_dunes"));
				case BRAISES :
					return new SurfaceBuilderConfig(SableblancBlock.block.getDefaultState(), GresblancBlock.block.getDefaultState(),
							GresblancBlock.block.getDefaultState());
				case CRISTALFIGE :
					return new SurfaceBuilderConfig(etat("glace_cristal"), etat("glace_ancienne"), etat("glace_ancienne"));
				default :
					return new SurfaceBuilderConfig(etat("neige_scintillante"), etat("neige_tassee"), etat("neige_tassee"));
			}
		}

		private BlockState roche(int y) {
			switch (this.pays) {
				case RATS :
					return y >= 48 ? couche(y) : etat("roche_mesa");
				case DUNES :
					return etat("roche_ambree");
				case BRAISES :
					return GresblancBlock.block.getDefaultState();
				default :
					return etat("granit_givre");
			}
		}

		@Override
		public void buildSurface(Random r, IChunk chunk, Biome biome, int x, int z, int haut, double bruit, BlockState pierre, BlockState eau, int mer, long graine,
				SurfaceBuilderConfig config) {
			SurfaceBuilderConfig c = config;
			// par plaques : terre craquelee chez les rats, bancs de neige sur le lac gele
			if (this.pays == Pays.RATS && bruit > 2.2)
				c = new SurfaceBuilderConfig(etat("terre_craquelee_rouge"), config.getUnder(), config.getUnder());
			else if (this.pays == Pays.CRISTALFIGE && bruit > 0.6)
				c = new SurfaceBuilderConfig(etat("neige_scintillante"), etat("neige_tassee"), config.getUnder());
			SurfaceBuilder.DEFAULT.buildSurface(r, chunk, biome, x, z, haut, bruit, pierre, eau, mer, graine, c);
			BlockPos.Mutable p = new BlockPos.Mutable();
			int fond = FOND + r.nextInt(5);
			for (int y = haut; y >= fond; y--) {
				p.setPos(x & 15, y, z & 15);
				if (chunk.getBlockState(p).getBlock() == pierre.getBlock())
					chunk.setBlockState(p, this.roche(y), false);
			}
		}
	}
}
