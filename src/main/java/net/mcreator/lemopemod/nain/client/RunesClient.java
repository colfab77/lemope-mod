package net.mcreator.lemopemod.nain.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.nain.Runes;

/** Cote joueur : fenetre de l'enclume runique, rendu decoupe des pierres runiques. */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class RunesClient {
	@SubscribeEvent
	public static void setup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ScreenManager.registerFactory(Runes.enclumeMenu, EnclumeScreen::new);
			RenderTypeLookup.setRenderLayer(Runes.enclume, RenderType.getCutout());
			RenderTypeLookup.setRenderLayer(Runes.pierreGarde, RenderType.getCutout());
			RenderTypeLookup.setRenderLayer(Runes.pierreForge, RenderType.getCutout());
			RenderTypeLookup.setRenderLayer(Runes.pierreBeauTemps, RenderType.getCutout());
		});
	}
}
