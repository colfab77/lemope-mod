package net.mcreator.lemopemod.fabuleux;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.mcreator.lemopemod.nord.EpiqueRendu;

/** Rendu des creatures de legende (rendu commun des grandes betes, nord/EpiqueRendu). */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FabuleuxRendus {
	private FabuleuxRendus() {
	}

	private static String suffixe(int robe) {
		return robe == 0 ? "" : "_" + robe;
	}

	@SubscribeEvent
	public static void rendus(final FMLClientSetupEvent event) {
		RenderingRegistry.registerEntityRenderingHandler(Fabuleux.griffon,
				m -> new EpiqueRendu<GriffonEntity>(m, "griffon", 1.4F, 0.5F, e -> e.estSelle() ? "_selle" : "", GriffonEntity::robe));
		RenderingRegistry.registerEntityRenderingHandler(Fabuleux.loup_garou,
				m -> new EpiqueRendu<LoupGarouEntity>(m, "loup_garou", 1.0F, 0.6F, e -> "", e -> suffixe(e.getRobe())));
		RenderingRegistry.registerEntityRenderingHandler(Fabuleux.bucheron,
				m -> new EpiqueRendu<BucheronEntity>(m, "bucheron", 0.5F, 0.8F, e -> "", e -> suffixe(e.getRobe())));
		RenderingRegistry.registerEntityRenderingHandler(Fabuleux.minotaure,
				m -> new EpiqueRendu<MinotaureEntity>(m, "minotaure", 1.4F, 0.4F, e -> "", e -> suffixe(e.getRobe())));
		RenderingRegistry.registerEntityRenderingHandler(Fabuleux.mimique,
				m -> new EpiqueRendu<MimiqueEntity>(m, "mimique", 0.5F, 0.0F, e -> "", e -> suffixe(e.getRobe())));
	}
}
