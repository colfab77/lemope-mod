package net.mcreator.lemopemod.nord;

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
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Rendu du Yack : modele avec toison ou tondu ; le petit est le meme modele en plus petit. */
@OnlyIn(Dist.CLIENT)
public class YackRendu extends GeoEntityRenderer<YackEntity> implements net.mcreator.lemopemod.client.RenduLeger<YackEntity> {
	public YackRendu(EntityRendererManager manager) {
		super(manager, new Modele());
		this.shadowSize = 1.1F;
	}

	@Override
	public ResourceLocation getEntityTexture(YackEntity e) {
		return Modele.texture(e);
	}

	@Override
	public void renderEarly(YackEntity e, MatrixStack stack, float ticks, IRenderTypeBuffer buffer, IVertexBuilder builder, int light, int overlay,
			float r, float g, float b, float partialTicks) {
		super.renderEarly(e, stack, ticks, buffer, builder, light, overlay, r, g, b, partialTicks);
		if (e.isChild())
			stack.scale(0.4F, 0.4F, 0.4F);
	}

	@Override
	public RenderType getRenderType(YackEntity e, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, IVertexBuilder builder, int light,
			ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	static class Modele extends AnimatedGeoModel<YackEntity> {
		private static final ResourceLocation GEO = new ResourceLocation("lemopemodv2", "geo/yack.geo.json");
		private static final ResourceLocation GEO_TONDU = new ResourceLocation("lemopemodv2", "geo/yack_tondu.geo.json");
		private static final ResourceLocation TEX = new ResourceLocation("lemopemodv2", "textures/entities/yack.png");
		private static final ResourceLocation TEX_TONDU = new ResourceLocation("lemopemodv2", "textures/entities/yack_tondu.png");
		private static final ResourceLocation ANIM = new ResourceLocation("lemopemodv2", "animations/yack.animation.json");

		static ResourceLocation texture(YackEntity e) {
			return e.estTondu() ? TEX_TONDU : TEX;
		}

		@Override
		public ResourceLocation getModelLocation(YackEntity e) {
			return e.estTondu() ? GEO_TONDU : GEO;
		}

		@Override
		public ResourceLocation getTextureLocation(YackEntity e) {
			return texture(e);
		}

		@Override
		public ResourceLocation getAnimationFileLocation(YackEntity e) {
			return ANIM;
		}
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Enregistrement {
		@SubscribeEvent
		public static void rendus(final FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(Yacks.yack, YackRendu::new);
		}
	}
}
