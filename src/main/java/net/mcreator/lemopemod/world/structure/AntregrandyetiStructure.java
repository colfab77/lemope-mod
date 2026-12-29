
package net.mcreator.lemopemod.world.structure;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.RegistryEvent;

import net.minecraft.world.gen.placement.Placement;
import net.minecraft.world.gen.placement.IPlacementConfig;
import net.minecraft.world.gen.feature.template.Template;
import net.minecraft.world.gen.feature.template.PlacementSettings;
import net.minecraft.world.gen.feature.template.BlockIgnoreStructureProcessor;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.IFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.World;
import net.minecraft.world.ISeedReader;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Rotation;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.Mirror;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.entity.GrandyetiEntity;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobEntity;

import java.util.Random;

@Mod.EventBusSubscriber
/** L'Antre du Grand Yeti (fichier fait par outils/yeti/arene.py) : arene de glace dans le Grand Froid, avec son boss. */
public class AntregrandyetiStructure {
	private static Feature<NoFeatureConfig> feature = null;
	private static ConfiguredFeature<?, ?> configuredFeature = null;

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
	private static class FeatureRegisterHandler {
		@SubscribeEvent
		public static void registerFeature(RegistryEvent.Register<Feature<?>> event) {
			feature = new Feature<NoFeatureConfig>(NoFeatureConfig.field_236558_a_) {
				@Override
				public boolean generate(ISeedReader world, ChunkGenerator generator, Random random, BlockPos pos, NoFeatureConfig config) {
					int ci = (pos.getX() >> 4) << 4;
					int ck = (pos.getZ() >> 4) << 4;
					RegistryKey<World> dimensionType = world.getWorld().getDimensionKey();
					boolean dimensionCriteria = false;
					if (dimensionType == RegistryKey.getOrCreateKey(Registry.WORLD_KEY, new ResourceLocation("lemopemodv2:arcanum_mortem")))
						dimensionCriteria = true;
					if (!dimensionCriteria)
						return false;
					if ((random.nextInt(1000000) + 1) > 2500)
						return true;
					// au centre du chunk : l'arene (31 x 31) reste dans la zone que le monde laisse construire
					int i = ci + 8, k = ck + 8;
					int j = world.getHeight(Heightmap.Type.OCEAN_FLOOR_WG, i, k);
					if (!net.mcreator.lemopemod.deco.SolsBiomes.neige(world.getBlockState(new BlockPos(i, j - 1, k))))
						return true;
					Template template = world.getWorld().getStructureTemplateManager()
							.getTemplateDefaulted(new ResourceLocation("lemopemodv2", "antre_grand_yeti"));
					if (template == null)
						return false;
					BlockPos spawnTo = new BlockPos(i - 15, j - 3, k - 15);
					template.func_237144_a_(world, spawnTo,
							new PlacementSettings().setRotation(Rotation.NONE).setRandom(random).setMirror(Mirror.NONE)
									.addProcessor(BlockIgnoreStructureProcessor.STRUCTURE_BLOCK).setChunk(null).setIgnoreEntities(false),
							random);
					// comble le vide sous l'arene (pentes, falaises) avec de la neige
					for (int dx = -15; dx <= 15; dx++)
						for (int dz = -15; dz <= 15; dz++) {
							if (dx * dx + dz * dz > 14 * 14)
								continue;
							for (int y = spawnTo.getY() - 1; y > spawnTo.getY() - 14 && y > 1; y--) {
								BlockPos p = new BlockPos(i + dx, y, k + dz);
								BlockState st = world.getBlockState(p);
								if (!st.isAir() && st.getFluidState().isEmpty() && st.getBlock() != Blocks.SNOW)
									break;
								world.setBlockState(p, net.mcreator.lemopemod.deco.BlocsPeuples.BLOCS.get("neige_tassee").getDefaultState(), 2);
							}
						}
					Entity boss = GrandyetiEntity.entity.create(world.getWorld());
					if (boss != null) {
						boss.setLocationAndAngles(i + 0.5, j, k + 0.5, random.nextFloat() * 360F, 0);
						if (boss instanceof MobEntity)
							((MobEntity) boss).enablePersistence();
						world.addEntity(boss);
					}
					if (world.getWorld() instanceof net.minecraft.world.server.ServerWorld)
						net.mcreator.lemopemod.outils.ArenesConnues.noter((net.minecraft.world.server.ServerWorld) world.getWorld(), "yeti",
								new BlockPos(i, j, k));
					return true;
				}
			};
			configuredFeature = feature.withConfiguration(IFeatureConfig.NO_FEATURE_CONFIG)
					.withPlacement(Placement.NOPE.configure(IPlacementConfig.NO_PLACEMENT_CONFIG));
			event.getRegistry().register(feature.setRegistryName("antregrandyeti"));
			Registry.register(WorldGenRegistries.CONFIGURED_FEATURE, new ResourceLocation("lemopemodv2:antregrandyeti"),
					configuredFeature);
		}
	}

	@SubscribeEvent
	public static void addFeatureToBiomes(BiomeLoadingEvent event) {
		boolean biomeCriteria = false;
		for (String b : new String[]{"froidhiver", "givrelame", "montblizard", "valleedu_blizzard"})
			if (new ResourceLocation("lemopemodv2", b).equals(event.getName()))
				biomeCriteria = true;
		if (!biomeCriteria)
			return;
		event.getGeneration().getFeatures(GenerationStage.Decoration.SURFACE_STRUCTURES).add(() -> configuredFeature);
	}
}
