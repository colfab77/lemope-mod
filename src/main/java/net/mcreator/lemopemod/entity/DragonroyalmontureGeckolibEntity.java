package net.mcreator.lemopemod.entity;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.mcreator.lemopemod.entity.renderer.DragonsqueletteroyalRenderer;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class DragonroyalmontureGeckolibEntity {
	@SubscribeEvent
	public static void registerRenderers(final FMLClientSetupEvent event) {
		RenderingRegistry.registerEntityRenderingHandler(DragonroyalmontureEntity.entity,
				m -> new DragonsqueletteroyalRenderer<DragonroyalmontureEntity.Monture>(m, DragonroyalmontureEntity.Monture::echelle));
	}
}
