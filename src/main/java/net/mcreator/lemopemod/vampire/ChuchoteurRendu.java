package net.mcreator.lemopemod.vampire;

import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Rendu du Chuchoteur des Ombres, avec ses yeux et son rubis qui luisent dans le noir. */
@OnlyIn(Dist.CLIENT)
public class ChuchoteurRendu extends GeoEntityRenderer<ChuchoteurOmbres> {
	static final ResourceLocation GEO = new ResourceLocation("lemopemodv2", "geo/chuchoteur_ombres.geo.json");
	static final ResourceLocation ANIM = new ResourceLocation("lemopemodv2", "animations/chuchoteur_ombres.animation.json");
	static final ResourceLocation TEXTURE = new ResourceLocation("lemopemodv2", "textures/entities/vampires/chuchoteur_ombres.png");
	static final ResourceLocation LUEUR = new ResourceLocation("lemopemodv2", "textures/entities/vampires/chuchoteur_ombres_glow.png");

	public ChuchoteurRendu(EntityRendererManager manager) {
		super(manager, new Modele());
		this.shadowSize = 0.35F;
		this.addLayer(new Lueur(this));
	}

	@Override
	public ResourceLocation getEntityTexture(ChuchoteurOmbres entity) {
		return TEXTURE;
	}

	@Override
	public RenderType getRenderType(ChuchoteurOmbres animatable, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer,
			IVertexBuilder builder, int light, ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	static class Modele extends AnimatedGeoModel<ChuchoteurOmbres> {
		@Override
		public ResourceLocation getModelLocation(ChuchoteurOmbres e) {
			return GEO;
		}

		@Override
		public ResourceLocation getTextureLocation(ChuchoteurOmbres e) {
			return TEXTURE;
		}

		@Override
		public ResourceLocation getAnimationFileLocation(ChuchoteurOmbres e) {
			return ANIM;
		}
	}

	private static class Lueur extends GeoLayerRenderer<ChuchoteurOmbres> {
		Lueur(ChuchoteurRendu r) {
			super(r);
		}

		@Override
		public void render(MatrixStack stack, IRenderTypeBuffer buffer, int light, ChuchoteurOmbres e, float limbSwing, float limbSwingAmount,
				float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = RenderType.getEyes(LUEUR);
			this.getRenderer().render(this.getEntityModel().getModel(GEO), e, partialTicks, type, stack, buffer, buffer.getBuffer(type), 15728640,
					OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}
}
