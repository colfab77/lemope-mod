
package net.mcreator.lemopemod.entity.renderer;

import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.geo.render.built.GeoBone;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.procedures.SortdezonededegatsnecromancienModelProcedure;
import net.mcreator.lemopemod.entity.SortdezonededegatsnecromancienEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class SortdezonededegatsnecromancienRenderer extends GeoEntityRenderer<SortdezonededegatsnecromancienEntity.CustomEntity> implements net.mcreator.lemopemod.client.RenduLeger<SortdezonededegatsnecromancienEntity.CustomEntity> {
	@Override
	public ResourceLocation getEntityTexture(SortdezonededegatsnecromancienEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2:textures/entities/texture_sort_degat.png");
	}

	public SortdezonededegatsnecromancienRenderer(EntityRendererManager renderManager) {
		super(renderManager, new SortdezonededegatsnecromancienModelProcedure());
		this.shadowSize = 0.5F;
	}

	@Override
	public void renderEarly(SortdezonededegatsnecromancienEntity.CustomEntity animatable, MatrixStack stackIn, float ticks,
			IRenderTypeBuffer renderTypeBuffer, IVertexBuilder vertexBuilder, int packedLightIn, int packedOverlayIn, float red, float green,
			float blue, float partialTicks) {
		super.renderEarly(animatable, stackIn, ticks, renderTypeBuffer, vertexBuilder, packedLightIn, packedOverlayIn, red, green, blue,
				partialTicks);
	}

	@Override
	public RenderType getRenderType(SortdezonededegatsnecromancienEntity.CustomEntity animatable, float partialTicks, MatrixStack stack,
			IRenderTypeBuffer renderTypeBuffer, IVertexBuilder vertexBuilder, int packedLightIn, ResourceLocation textureLocation) {
		return RenderType.getEntityTranslucent(getTextureLocation(animatable));
	}

	@Override
	public void renderRecursively(GeoBone bone, MatrixStack matrixStack, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red,
			float green, float blue, float alpha) {
		super.renderRecursively(bone, matrixStack, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
	}
}
