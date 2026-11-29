package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.entity.ReinetortueavecdressEntity;

/**
 * La Reine des Tortues (nouveau modele GeckoLib, sable, jade et or).
 * L'ancien modele Java est dans l'historique git (Blockbench « tortue_reine »).
 */
@OnlyIn(Dist.CLIENT)
public class ReinetortueavecdressRenderer extends LemopeBossRenderer<ReinetortueavecdressEntity.CustomEntity> {
	public ReinetortueavecdressRenderer(EntityRendererManager renderManager) {
		super(renderManager, "reine_tortue_robe", "reine_tortue", 0.6F);
	}

	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		@SuppressWarnings("unchecked")
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(ReinetortueavecdressEntity.entity, ReinetortueavecdressRenderer::new);
		}
	}
}
