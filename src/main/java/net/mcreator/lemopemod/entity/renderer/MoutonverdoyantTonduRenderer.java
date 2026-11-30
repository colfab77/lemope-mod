package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.MoutonverdoyantTonduEntity;

/** Le Mouton verdoyant tondu : premiere version de Claude (v1). La version amelioree reste en stockage : fichiers *_v2 dans geo/, textures/ et animations/. */
@OnlyIn(Dist.CLIENT)
public class MoutonverdoyantTonduRenderer extends LemopeBossRenderer<MoutonverdoyantTonduEntity.CustomEntity> {
	public MoutonverdoyantTonduRenderer(EntityRendererManager renderManager) {
		super(renderManager, "mouton_verdoyant_v1_tondu", "mouton_verdoyant_v1", 0.6F);
	}

	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		@SuppressWarnings("unchecked")
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(MoutonverdoyantTonduEntity.entity, MoutonverdoyantTonduRenderer::new);
		}
	}
}
