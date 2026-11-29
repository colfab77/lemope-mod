package net.mcreator.lemopemod.entity;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.mcreator.lemopemod.entity.renderer.DragonsqueletteroyalRenderer;
import net.mcreator.lemopemod.entity.renderer.DragonsqueletteRenduChoix;

/** Rendus du Dragon Squelette (boss), de son ancien nom « royal » et du petit dragon invoque. */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class DragonsqueletteroyalGeckolibEntity {
	@SubscribeEvent
	public static void registerRenderers(final FMLClientSetupEvent event) {
		RenderingRegistry.registerEntityRenderingHandler(DragonsqueletteEntity.entity, DragonsqueletteRenduChoix<DragonsqueletteEntity.CustomEntity>::new);
		RenderingRegistry.registerEntityRenderingHandler(DragonsqueletteroyalEntity.entity,
				DragonsqueletteRenduChoix<DragonsqueletteroyalEntity.RoyalEntity>::new);
		RenderingRegistry.registerEntityRenderingHandler(DragonsquelettiqueinvocationEntity.entity,
				m -> new DragonsqueletteroyalRenderer<DragonsquelettiqueinvocationEntity.CustomEntity>(m, e -> 0.3F));
	}
}
