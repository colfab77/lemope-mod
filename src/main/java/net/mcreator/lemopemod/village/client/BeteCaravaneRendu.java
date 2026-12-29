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
import net.mcreator.lemopemod.village.BeteCaravane;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Le scarabee du Comptoir : le modele de celui du marchand fennec (outils/fennecs/scarabee.py), avec son pavillon. */
@OnlyIn(Dist.CLIENT)
public class BeteCaravaneRendu extends GeoEntityRenderer<BeteCaravane> {
	private static final ResourceLocation GEO = new ResourceLocation("lemopemodv2", "geo/scarabee_bat_marchand.geo.json"),
			ANIM = new ResourceLocation("lemopemodv2", "animations/scarabee_bat.animation.json"), IMAGE = new ResourceLocation("lemopemodv2", "textures/entities/desert/scarabee_bat_0.png");

	public BeteCaravaneRendu(EntityRendererManager m) {
		super(m, new AnimatedGeoModel<BeteCaravane>() {
			@Override
			public ResourceLocation getModelLocation(BeteCaravane e) {
				return GEO;
			}

			@Override
			public ResourceLocation getTextureLocation(BeteCaravane e) {
				return IMAGE;
			}

			@Override
			public ResourceLocation getAnimationFileLocation(BeteCaravane e) {
				return ANIM;
			}
		});
		this.shadowSize = 1;
	}

	@Override
	public ResourceLocation getEntityTexture(BeteCaravane e) {
		return IMAGE;
	}

	@Override
	public RenderType getRenderType(BeteCaravane e, float pt, MatrixStack ms, IRenderTypeBuffer buf, IVertexBuilder b, int lumiere, ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static final class Enregistrement {
		@SubscribeEvent
		public static void client(FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(VillageModule.bete, BeteCaravaneRendu::new);
		}
	}
}
