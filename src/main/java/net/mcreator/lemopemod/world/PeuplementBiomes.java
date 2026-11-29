package net.mcreator.lemopemod.world;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;

import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;

/**
 * Animaux pour les biomes d'Arcanum Mortem qui etaient vides.
 * Orient : pandas dans les bambous, renards, lapins et abeilles sous les cerisiers,
 * perroquets et pandas au Royaume du Dieu-Dragon. Aussi des cubes de magma aux lacs volcaniques
 * et des zombies du desert (husks) et des lapins dans les Dunes sans fin.
 */
@Mod.EventBusSubscriber
public final class PeuplementBiomes {
	private PeuplementBiomes() {
	}

	private static void ajouter(BiomeLoadingEvent e, EntityClassification c, EntityType<?> type, int poids, int min, int max) {
		e.getSpawns().getSpawner(c).add(new MobSpawnInfo.Spawners(type, poids, min, max));
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onBiome(BiomeLoadingEvent e) {
		if (e.getName() == null || !"lemopemodv2".equals(e.getName().getNamespace()))
			return;
		switch (e.getName().getPath()) {
			case "sokono_moriforetdebambou" :
				ajouter(e, EntityClassification.CREATURE, EntityType.PANDA, 10, 1, 2);
				ajouter(e, EntityClassification.CREATURE, EntityType.RABBIT, 4, 2, 3);
				break;
			case "hanabirano_hayashi_forestof_petals" :
				ajouter(e, EntityClassification.CREATURE, EntityType.FOX, 8, 2, 3);
				ajouter(e, EntityClassification.CREATURE, EntityType.RABBIT, 6, 2, 3);
				ajouter(e, EntityClassification.CREATURE, EntityType.BEE, 4, 1, 3);
				break;
			case "ryujinno_okoku_kingdomofthe_dragon_god" :
				ajouter(e, EntityClassification.CREATURE, EntityType.PARROT, 8, 1, 2);
				ajouter(e, EntityClassification.CREATURE, EntityType.PANDA, 3, 1, 2);
				ajouter(e, EntityClassification.CREATURE, EntityType.FOX, 4, 1, 2);
				break;
			case "leslacsdecraterevolcanique" :
				ajouter(e, EntityClassification.MONSTER, EntityType.MAGMA_CUBE, 10, 1, 3);
				break;
			case "les_dunes_sans_fin" :
				ajouter(e, EntityClassification.MONSTER, EntityType.HUSK, 15, 2, 4);
				ajouter(e, EntityClassification.CREATURE, EntityType.RABBIT, 4, 1, 3);
				break;
			default :
				break;
		}
	}
}
