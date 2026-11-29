package net.mcreator.lemopemod.entity.renderer;

import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.IGeoRenderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.entity.model.DragonsqueletteroyalModel;
import net.mcreator.lemopemod.entity.DragonsqueletteroyalEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class DragonsqueletteroyalRenderer extends GeoEntityRenderer<DragonsqueletteroyalEntity.RoyalEntity> {
	public static final ResourceLocation TEXTURE = new ResourceLocation("lemopemodv2", "textures/entities/dragon_squelette_royal.png");
	public static final ResourceLocation LUEUR = new ResourceLocation("lemopemodv2", "textures/entities/dragon_squelette_royal_glow.png");

	public DragonsqueletteroyalRenderer(EntityRendererManager renderManager) {
		super(renderManager, new DragonsqueletteroyalModel());
		this.shadowSize = 3.0F;
		this.addLayer(new Lueur(this));
	}

	@Override
	public ResourceLocation getEntityTexture(DragonsqueletteroyalEntity.RoyalEntity entity) {
		return TEXTURE;
	}

	@Override
	public RenderType getRenderType(DragonsqueletteroyalEntity.RoyalEntity animatable, float partialTicks, MatrixStack stack,
			IRenderTypeBuffer renderTypeBuffer, IVertexBuilder vertexBuilder, int packedLightIn, ResourceLocation textureLocation) {
		// les membranes des ailes sont des plans dechires : on les voit des deux cotes
		return RenderType.getEntityCutoutNoCull(textureLocation);
	}

	/** Yeux, gemmes et coeur d'ames qui brillent dans le noir. */
	private static class Lueur extends GeoLayerRenderer<DragonsqueletteroyalEntity.RoyalEntity> {
		Lueur(IGeoRenderer<DragonsqueletteroyalEntity.RoyalEntity> renderer) {
			super(renderer);
		}

		@Override
		public void render(MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn, DragonsqueletteroyalEntity.RoyalEntity entity,
				float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = RenderType.getEyes(LUEUR);
			this.getRenderer().render(this.getEntityModel().getModel(this.getEntityModel().getModelLocation(entity)), entity, partialTicks, type,
					matrixStackIn, bufferIn, bufferIn.getBuffer(type), 15728640, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}
}
