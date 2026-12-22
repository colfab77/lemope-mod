package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.mcreator.lemopemod.entity.SoldierknightswordEntity;
import net.mcreator.lemopemod.chevalier.client.ChevalierRendu;

@OnlyIn(Dist.CLIENT)
public class SoldierknightswordRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		@SuppressWarnings("unchecked")
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(SoldierknightswordEntity.entity,
					manager -> new ChevalierRendu<SoldierknightswordEntity.CustomEntity>(manager, "porte_serment", 0.5F));
		}
	}
}
