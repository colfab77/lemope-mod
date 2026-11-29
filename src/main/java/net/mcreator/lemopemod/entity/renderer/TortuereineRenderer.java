package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.TortuereineEntity;

/**
 * La Reine des Tortues (nouveau modele GeckoLib, sable, jade et or).
 * L'ancien modele Java est dans l'historique git (Blockbench « tortue_reine »).
 */
@OnlyIn(Dist.CLIENT)
public class TortuereineRenderer extends LemopeBossRenderer<TortuereineEntity.CustomEntity> {
	public TortuereineRenderer(EntityRendererManager renderManager) {
		super(renderManager, "reine_tortue", "reine_tortue", 0.6F);
	}

	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		@SuppressWarnings("unchecked")
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(TortuereineEntity.entity, TortuereineRenderer::new);
		}
	}
}
