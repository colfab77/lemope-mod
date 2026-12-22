package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.mcreator.lemopemod.entity.SoldierknighthammerEntity;
import net.mcreator.lemopemod.chevalier.client.ChevalierRendu;

@OnlyIn(Dist.CLIENT)
public class SoldierknighthammerRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		@SuppressWarnings("unchecked")
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(SoldierknighthammerEntity.entity,
					manager -> new ChevalierRendu<SoldierknighthammerEntity.CustomEntity>(manager, "briseur", 0.6F));
		}
	}
}
