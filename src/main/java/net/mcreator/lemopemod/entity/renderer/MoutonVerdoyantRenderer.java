package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.MoutonVerdoyantEntity;

/** Le Mouton verdoyant, laine de mousse (nouveau modele GeckoLib). L'ancien modele Java est dans l'historique git. */
@OnlyIn(Dist.CLIENT)
public class MoutonVerdoyantRenderer extends LemopeBossRenderer<MoutonVerdoyantEntity.CustomEntity> {
	public MoutonVerdoyantRenderer(EntityRendererManager renderManager) {
		super(renderManager, "mouton_verdoyant_v2", "mouton_verdoyant_v2", 0.6F);
	}

	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		@SuppressWarnings("unchecked")
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(MoutonVerdoyantEntity.entity, MoutonVerdoyantRenderer::new);
		}
	}
}
