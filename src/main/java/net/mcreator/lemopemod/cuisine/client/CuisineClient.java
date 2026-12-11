package net.mcreator.lemopemod.cuisine.client;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.mcreator.lemopemod.cuisine.Cuisine;

/** Cote joueur de la cuisine : rendu du sechoir. */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CuisineClient {
	@SubscribeEvent
	public static void setup(FMLClientSetupEvent event) {
		ClientRegistry.bindTileEntityRenderer(Cuisine.sechoirTE, SechoirRendu::new);
	}
}
