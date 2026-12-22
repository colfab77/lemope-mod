
package net.mcreator.lemopemod.entity.renderer;

import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.geo.render.built.GeoBone;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.procedures.PinguinModelProcedure;
import net.mcreator.lemopemod.entity.PinguinEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class PinguinRenderer extends GeoEntityRenderer<PinguinEntity.CustomEntity> {
	@Override
	public ResourceLocation getEntityTexture(PinguinEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2:textures/entities/texture_pinguin.png");
	}

	public PinguinRenderer(EntityRendererManager renderManager) {
		super(renderManager, new PinguinModelProcedure());
		this.shadowSize = 0.5F;
		this.addLayer(new Bec(this));
	}

	/** Ce qu'il rapporte a son ami, en travers du bec. */
	private static class Bec extends GeoLayerRenderer<PinguinEntity.CustomEntity> {
		Bec(PinguinRenderer r) {
			super(r);
		}

		@Override
		public void render(MatrixStack stack, IRenderTypeBuffer buffer, int light, PinguinEntity.CustomEntity e, float limbSwing, float limbSwingAmount,
				float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			ItemStack s = e.getHeldItemMainhand();
			if (s.isEmpty())
				return;
			boolean nage = e.isInWaterOrBubbleColumn();
			stack.push();
			stack.translate(0, nage ? 0.45 : 1.42, nage ? -1.85 : -0.75);
			stack.rotate(Vector3f.XP.rotationDegrees(90F));
			stack.scale(0.6F, 0.6F, 0.6F);
			Minecraft.getInstance().getItemRenderer().renderItem(s, ItemCameraTransforms.TransformType.FIXED, light, OverlayTexture.NO_OVERLAY, stack, buffer);
			stack.pop();
		}
	}

	@Override
	public void renderEarly(PinguinEntity.CustomEntity animatable, MatrixStack stackIn, float ticks, IRenderTypeBuffer renderTypeBuffer,
			IVertexBuilder vertexBuilder, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float partialTicks) {
		super.renderEarly(animatable, stackIn, ticks, renderTypeBuffer, vertexBuilder, packedLightIn, packedOverlayIn, red, green, blue,
				partialTicks);
	}

	@Override
	public RenderType getRenderType(PinguinEntity.CustomEntity animatable, float partialTicks, MatrixStack stack, IRenderTypeBuffer renderTypeBuffer,
			IVertexBuilder vertexBuilder, int packedLightIn, ResourceLocation textureLocation) {
		return RenderType.getEntityTranslucent(getTextureLocation(animatable));
	}

	@Override
	public void renderRecursively(GeoBone bone, MatrixStack matrixStack, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red,
			float green, float blue, float alpha) {
		super.renderRecursively(bone, matrixStack, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
	}
}
