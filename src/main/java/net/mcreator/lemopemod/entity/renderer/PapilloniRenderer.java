
package net.mcreator.lemopemod.entity.renderer;

import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.geo.render.built.GeoBone;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.procedures.PapilloniModelProcedure;
import net.mcreator.lemopemod.entity.PapilloniEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.entity.Entity;


@OnlyIn(Dist.CLIENT)
public class PapilloniRenderer extends GeoEntityRenderer<PapilloniEntity.CustomEntity> implements net.mcreator.lemopemod.client.RenduLeger<PapilloniEntity.CustomEntity> {
	@Override
	public ResourceLocation getEntityTexture(PapilloniEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2:textures/entities/" + (new StringTextComponent((entity.getPersistentData().getString("Papillon"))) + ".png"));

	}

	public PapilloniRenderer(EntityRendererManager renderManager) {
		super(renderManager, new PapilloniModelProcedure());
		this.shadowSize = 0.1F;
	}

	@Override
	public void renderEarly(PapilloniEntity.CustomEntity animatable, MatrixStack stackIn, float ticks, IRenderTypeBuffer renderTypeBuffer,
			IVertexBuilder vertexBuilder, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float partialTicks) {
		super.renderEarly(animatable, stackIn, ticks, renderTypeBuffer, vertexBuilder, packedLightIn, packedOverlayIn, red, green, blue,
				partialTicks);
	}

	@Override
	public RenderType getRenderType(PapilloniEntity.CustomEntity animatable, float partialTicks, MatrixStack stack,
			IRenderTypeBuffer renderTypeBuffer, IVertexBuilder vertexBuilder, int packedLightIn, ResourceLocation textureLocation) {
		return RenderType.getEntityTranslucent(getTextureLocation(animatable));
	}

	@Override
	public void renderRecursively(GeoBone bone, MatrixStack matrixStack, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red,
			float green, float blue, float alpha) {
		super.renderRecursively(bone, matrixStack, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
	}
}
