
package net.mcreator.lemopemod.entity.renderer;

import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.geo.render.built.GeoBone;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.procedures.CharsquelettiqueModelProcedure;
import net.mcreator.lemopemod.entity.CharsquelettiqueEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class CharsquelettiqueRenderer extends GeoEntityRenderer<CharsquelettiqueEntity.CustomEntity> implements net.mcreator.lemopemod.client.RenduLeger<CharsquelettiqueEntity.CustomEntity> {
	@Override
	public ResourceLocation getEntityTexture(CharsquelettiqueEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2:textures/entities/texture_char_squelettique.png");
	}

	public CharsquelettiqueRenderer(EntityRendererManager renderManager) {
		super(renderManager, new CharsquelettiqueModelProcedure());
		this.shadowSize = 0.7000000000000001F;
	}

	@Override
	public void renderEarly(CharsquelettiqueEntity.CustomEntity animatable, MatrixStack stackIn, float ticks, IRenderTypeBuffer renderTypeBuffer,
			IVertexBuilder vertexBuilder, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float partialTicks) {
		super.renderEarly(animatable, stackIn, ticks, renderTypeBuffer, vertexBuilder, packedLightIn, packedOverlayIn, red, green, blue,
				partialTicks);
	}

	@Override
	public RenderType getRenderType(CharsquelettiqueEntity.CustomEntity animatable, float partialTicks, MatrixStack stack,
			IRenderTypeBuffer renderTypeBuffer, IVertexBuilder vertexBuilder, int packedLightIn, ResourceLocation textureLocation) {
		return RenderType.getEntityCutoutNoCull(getTextureLocation(animatable));
	}

	@Override
	public void renderRecursively(GeoBone bone, MatrixStack matrixStack, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red,
			float green, float blue, float alpha) {
		super.renderRecursively(bone, matrixStack, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
	}

	@Override
	protected float getDeathMaxRotation(CharsquelettiqueEntity.CustomEntity entity) {
		return 0.0F;
	}
}
