package net.mcreator.lemopemod.elfe.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.elfe.AutelSylve;

/** Cote joueur : fenetre et rendu decoupe de l'autel de la Sylve. */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class AutelClient {
	@SubscribeEvent
	public static void setup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ScreenManager.registerFactory(AutelSylve.menu, AutelScreen::new);
			RenderTypeLookup.setRenderLayer(AutelSylve.autel, RenderType.getCutout());
		});
	}
}
