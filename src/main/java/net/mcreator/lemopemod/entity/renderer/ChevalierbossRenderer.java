package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.mcreator.lemopemod.entity.ChevalierbossEntity;
import net.mcreator.lemopemod.chevalier.client.ChevalierRendu;

@OnlyIn(Dist.CLIENT)
public class ChevalierbossRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		@SuppressWarnings("unchecked")
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(ChevalierbossEntity.entity,
					manager -> new ChevalierRendu<ChevalierbossEntity.CustomEntity>(manager, "maudit", 0.9F));
		}
	}
}
