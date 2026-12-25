package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.MoutonVerdoyantEntity;

/** Le Mouton verdoyant : premiere version de Claude (v1). La version amelioree reste en stockage : fichiers *_v2 dans geo/, textures/ et animations/. */
@OnlyIn(Dist.CLIENT)
public class MoutonVerdoyantRenderer extends LemopeBossRenderer<MoutonVerdoyantEntity.CustomEntity> {
	public MoutonVerdoyantRenderer(EntityRendererManager renderManager) {
		super(renderManager, "mouton_verdoyant_v1", "mouton_verdoyant_v1", 0.6F);
	}

	/** Les agneaux sont deux fois plus petits. */
	@Override
	public void render(MoutonVerdoyantEntity.CustomEntity e, float lacet, float partiel, com.mojang.blaze3d.matrix.MatrixStack pile,
			net.minecraft.client.renderer.IRenderTypeBuffer buffer, int lumiere) {
		pile.push();
		if (e.isChild())
			pile.scale(0.5F, 0.5F, 0.5F);
		super.render(e, lacet, partiel, pile, buffer, lumiere);
		pile.pop();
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
