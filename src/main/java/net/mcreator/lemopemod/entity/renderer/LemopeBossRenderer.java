package net.mcreator.lemopemod.entity.renderer;

import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.entity.model.LemopeBossModel;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Rendu des nouveaux boss squelettes : texture + calque lumineux (yeux, braises, rubis). */
@OnlyIn(Dist.CLIENT)
public class LemopeBossRenderer<T extends LivingEntity & IAnimatable> extends GeoEntityRenderer<T> implements net.mcreator.lemopemod.client.RenduLeger<T> {
	private final ResourceLocation texture, lueur;

	public LemopeBossRenderer(EntityRendererManager renderManager, String nom, float ombre) {
		this(renderManager, nom, nom, ombre);
	}

	public LemopeBossRenderer(EntityRendererManager renderManager, String nom, String animations, float ombre) {
		super(renderManager, new LemopeBossModel<T>(nom, animations));
		this.texture = new ResourceLocation("lemopemodv2", "textures/entities/" + nom + ".png");
		this.lueur = new ResourceLocation("lemopemodv2", "textures/entities/" + nom + "_glow.png");
		this.shadowSize = ombre;
		this.addLayer(new Lueur<T>(this));
	}

	@Override
	protected void applyRotations(T bete, MatrixStack stack, float age, float yaw, float partialTicks) {
		super.applyRotations(bete, stack, age, yaw, partialTicks);
		net.mcreator.lemopemod.monture.Inclinaison.appliquer(stack, bete, partialTicks, bete instanceof net.minecraft.entity.passive.TameableEntity && ((net.minecraft.entity.passive.TameableEntity) bete).isTamed() ? PapillonRenderer.ECHELLE_APPRIVOISE : 1F);
	}

	@Override
	public ResourceLocation getEntityTexture(T entity) {
		return texture;
	}

	/** Le calque lumineux de cette bete (les papillons en ont un par couleur). */
	protected ResourceLocation getLueur(T entity) {
		return lueur;
	}

	@Override
	public RenderType getRenderType(T animatable, float partialTicks, MatrixStack stack, IRenderTypeBuffer renderTypeBuffer,
			IVertexBuilder vertexBuilder, int packedLightIn, ResourceLocation textureLocation) {
		// pagnes, capes et voiles sont des plans dechires : visibles des deux cotes
		return RenderType.getEntityCutoutNoCull(textureLocation);
	}

	private static class Lueur<T extends LivingEntity & IAnimatable> extends GeoLayerRenderer<T> {
		private final LemopeBossRenderer<T> rendu;

		Lueur(LemopeBossRenderer<T> renderer) {
			super(renderer);
			this.rendu = renderer;
		}

		@Override
		public void render(MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn, T entity, float limbSwing,
				float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = net.mcreator.lemopemod.client.RenduLeger.lueur(rendu.getLueur(entity));
			this.getRenderer().render(this.getEntityModel().getModel(this.getEntityModel().getModelLocation(entity)), entity, partialTicks, type,
					matrixStackIn, bufferIn, bufferIn.getBuffer(type), 15728640, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}
}
