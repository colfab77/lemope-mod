package net.mcreator.lemopemod.entity.renderer;

import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.IGeoRenderer;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.entity.model.DragonsqueletteroyalModel;

import java.util.function.Function;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Rendu du Dragon Squelette Royal : sert au boss (taille 1) et a la monture (taille selon l'age). */
@OnlyIn(Dist.CLIENT)
public class DragonsqueletteroyalRenderer<T extends LivingEntity & IAnimatable> extends GeoEntityRenderer<T> {
	public static final ResourceLocation TEXTURE = new ResourceLocation("lemopemodv2", "textures/entities/dragon_squelette_royal.png");
	public static final ResourceLocation LUEUR = new ResourceLocation("lemopemodv2", "textures/entities/dragon_squelette_royal_glow.png");
	private final Function<T, Float> echelle;

	public DragonsqueletteroyalRenderer(EntityRendererManager renderManager) {
		this(renderManager, e -> 1.0F);
	}

	public DragonsqueletteroyalRenderer(EntityRendererManager renderManager, Function<T, Float> echelle) {
		super(renderManager, new DragonsqueletteroyalModel<T>());
		this.echelle = echelle;
		this.shadowSize = 3.0F;
		this.addLayer(new Lueur<T>(this));
	}

	@Override
	public ResourceLocation getEntityTexture(T entity) {
		return TEXTURE;
	}

	@Override
	public void render(T entity, float entityYaw, float partialTicks, MatrixStack stack, IRenderTypeBuffer bufferIn, int packedLightIn) {
		float s = this.echelle.apply(entity);
		this.shadowSize = 3.0F * s;
		stack.push();
		stack.scale(s, s, s);
		super.render(entity, entityYaw, partialTicks, stack, bufferIn, packedLightIn);
		stack.pop();
	}

	@Override
	public RenderType getRenderType(T animatable, float partialTicks, MatrixStack stack, IRenderTypeBuffer renderTypeBuffer,
			IVertexBuilder vertexBuilder, int packedLightIn, ResourceLocation textureLocation) {
		// les membranes des ailes sont des plans dechires : on les voit des deux cotes
		return RenderType.getEntityCutoutNoCull(textureLocation);
	}

	/** Yeux, gemmes et coeur d'ames qui brillent dans le noir. */
	private static class Lueur<T extends LivingEntity & IAnimatable> extends GeoLayerRenderer<T> {
		Lueur(DragonsqueletteroyalRenderer<T> renderer) {
			super(renderer);
		}

		@Override
		public void render(MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn, T entity, float limbSwing,
				float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = RenderType.getEyes(LUEUR);
			this.getRenderer().render(this.getEntityModel().getModel(this.getEntityModel().getModelLocation(entity)), entity, partialTicks, type,
					matrixStackIn, bufferIn, bufferIn.getBuffer(type), 15728640, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}
}
