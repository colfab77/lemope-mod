
package net.mcreator.lemopemod.entity.renderer;

import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.geo.render.built.GeoBone;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.procedures.VagabonsqueletteModelProcedure;
import net.mcreator.lemopemod.entity.VagabonsqueletteEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class VagabonsqueletteRenderer extends GeoEntityRenderer<VagabonsqueletteEntity.CustomEntity> implements net.mcreator.lemopemod.client.RenduLeger<VagabonsqueletteEntity.CustomEntity> {
	@Override
	public ResourceLocation getEntityTexture(VagabonsqueletteEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2:textures/entities/texture_vagabon_squelette.png");
	}

	public VagabonsqueletteRenderer(EntityRendererManager renderManager) {
		super(renderManager, new VagabonsqueletteModelProcedure());
		this.shadowSize = 0.5F;
	}

	@Override
	public void renderEarly(VagabonsqueletteEntity.CustomEntity animatable, MatrixStack stackIn, float ticks, IRenderTypeBuffer renderTypeBuffer,
			IVertexBuilder vertexBuilder, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float partialTicks) {
		super.renderEarly(animatable, stackIn, ticks, renderTypeBuffer, vertexBuilder, packedLightIn, packedOverlayIn, red, green, blue,
				partialTicks);
	}

	@Override
	public RenderType getRenderType(VagabonsqueletteEntity.CustomEntity animatable, float partialTicks, MatrixStack stack,
			IRenderTypeBuffer renderTypeBuffer, IVertexBuilder vertexBuilder, int packedLightIn, ResourceLocation textureLocation) {
		return RenderType.getEntityCutoutNoCull(getTextureLocation(animatable));
	}

	@Override
	public void renderRecursively(GeoBone bone, MatrixStack matrixStack, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red,
			float green, float blue, float alpha) {
		super.renderRecursively(bone, matrixStack, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
	}
}
