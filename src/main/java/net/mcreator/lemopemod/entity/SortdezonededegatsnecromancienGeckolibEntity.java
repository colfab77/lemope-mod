package net.mcreator.lemopemod.entity;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.mcreator.lemopemod.entity.renderer.SortdezonededegatsnecromancienRenderer;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class SortdezonededegatsnecromancienGeckolibEntity {
	@OnlyIn(Dist.CLIENT)
	@SubscribeEvent
	public static void registerRenderers(final FMLClientSetupEvent event) {
		RenderingRegistry.registerEntityRenderingHandler(SortdezonededegatsnecromancienEntity.entity, m -> new net.mcreator.lemopemod.entity.renderer.CercleRuniqueRenderer<>(m, "cercle_runique_degats", 1.9F));
	}
}
