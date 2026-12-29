package net.mcreator.lemopemod.village.client;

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

import net.mcreator.lemopemod.village.VillageModule;
import net.mcreator.lemopemod.village.SanglierTrait;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Le sanglier du Fumoir : celui du clan porcin (outils/porcins/sanglier.py), selle avec ses coffres, en plus petit. */
@OnlyIn(Dist.CLIENT)
public class SanglierTraitRendu extends GeoEntityRenderer<SanglierTrait> {
	private static final ResourceLocation GEO = new ResourceLocation("lemopemodv2", "geo/sanglier_guerre_selle_coffre.geo.json"),
			ANIM = new ResourceLocation("lemopemodv2", "animations/sanglier_guerre.animation.json"), IMAGE = new ResourceLocation("lemopemodv2", "textures/entities/porcins/sanglier_guerre_1.png");

	public SanglierTraitRendu(EntityRendererManager m) {
		super(m, new AnimatedGeoModel<SanglierTrait>() {
			@Override
			public ResourceLocation getModelLocation(SanglierTrait e) {
				return GEO;
			}

			@Override
			public ResourceLocation getTextureLocation(SanglierTrait e) {
				return IMAGE;
			}

			@Override
			public ResourceLocation getAnimationFileLocation(SanglierTrait e) {
				return ANIM;
			}
		});
		this.shadowSize = 1;
	}

	@Override
	public void renderEarly(SanglierTrait e, MatrixStack pile, float ticks, IRenderTypeBuffer buffer, IVertexBuilder vb, int lumiere, int overlay, float r, float g, float b, float partialTicks) {
		super.renderEarly(e, pile, ticks, buffer, vb, lumiere, overlay, r, g, b, partialTicks);
		pile.scale(0.6F, 0.6F, 0.6F);
	}

	@Override
	public ResourceLocation getEntityTexture(SanglierTrait e) {
		return IMAGE;
	}

	@Override
	public RenderType getRenderType(SanglierTrait e, float pt, MatrixStack ms, IRenderTypeBuffer buf, IVertexBuilder b, int lumiere, ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static final class Enregistrement {
		@SubscribeEvent
		public static void client(FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(VillageModule.sanglier, SanglierTraitRendu::new);
		}
	}
}
