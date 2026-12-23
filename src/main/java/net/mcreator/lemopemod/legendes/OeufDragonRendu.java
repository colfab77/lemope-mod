package net.mcreator.lemopemod.legendes;

import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.entity.EntityRendererManager;

/** Rendu des oeufs de dragon : un seul modele, une texture par dragon. */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class OeufDragonRendu {
	private static final ResourceLocation GEO = new ResourceLocation("lemopemodv2", "geo/oeuf_dragon.geo.json");
	private static final ResourceLocation ANIM = new ResourceLocation("lemopemodv2", "animations/oeuf_dragon.animation.json");

	static ResourceLocation texture(OeufDragonEntite e) {
		return new ResourceLocation("lemopemodv2", "textures/entities/dragons/oeuf_dragon_" + e.espece().nom + ".png");
	}

	@SubscribeEvent
	public static void enregistrer(FMLClientSetupEvent event) {
		RenderingRegistry.registerEntityRenderingHandler(OeufsDragons.oeuf_dragon, Rendu::new);
	}

	@OnlyIn(Dist.CLIENT)
	public static class Modele extends AnimatedGeoModel<OeufDragonEntite> {
		@Override
		public ResourceLocation getModelLocation(OeufDragonEntite e) {
			return GEO;
		}

		@Override
		public ResourceLocation getTextureLocation(OeufDragonEntite e) {
			return texture(e);
		}

		@Override
		public ResourceLocation getAnimationFileLocation(OeufDragonEntite e) {
			return ANIM;
		}
	}

	@OnlyIn(Dist.CLIENT)
	public static class Rendu extends GeoEntityRenderer<OeufDragonEntite> implements net.mcreator.lemopemod.client.RenduLeger<OeufDragonEntite> {
		public Rendu(EntityRendererManager m) {
			super(m, new Modele());
			this.shadowSize = 0.3F;
		}

		@Override
		public ResourceLocation getEntityTexture(OeufDragonEntite e) {
			return texture(e);
		}
	}
}
