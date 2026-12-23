package net.mcreator.lemopemod.fennec;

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

/** Rendu du ver des sables : 4 peaux + lueurs, mis a l'echelle de sa taille (jeune, adulte, ancien). */
@OnlyIn(Dist.CLIENT)
public class VerRendu extends GeoEntityRenderer<VerDesSables> implements net.mcreator.lemopemod.client.RenduLeger<VerDesSables> {
	static final ResourceLocation GEO = new ResourceLocation("lemopemodv2", "geo/ver_des_sables.geo.json");
	static final ResourceLocation ANIM = new ResourceLocation("lemopemodv2", "animations/ver_des_sables.animation.json");
	static final ResourceLocation[] TEX = new ResourceLocation[4], LUEUR = new ResourceLocation[4];
	static {
		for (int i = 0; i < 4; i++) {
			TEX[i] = new ResourceLocation("lemopemodv2", "textures/entities/ver/ver_des_sables_" + i + ".png");
			LUEUR[i] = new ResourceLocation("lemopemodv2", "textures/entities/ver/ver_des_sables_" + i + "_glow.png");
		}
	}

	public VerRendu(EntityRendererManager manager) {
		super(manager, new Modele());
		this.shadowSize = 1.6F;
		this.addLayer(new Lueur(this));
	}

	@Override
	public void render(VerDesSables e, float yaw, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, int light) {
		stack.push();
		float k = e.echelle();
		stack.scale(k, k, k);
		super.render(e, yaw, partialTicks, stack, buffer, light);
		stack.pop();
	}

	@Override
	public ResourceLocation getEntityTexture(VerDesSables e) {
		return TEX[e.getPeau()];
	}

	@Override
	public RenderType getRenderType(VerDesSables animatable, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, IVertexBuilder builder,
			int light, ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	@Override
	protected float getDeathMaxRotation(VerDesSables entity) {
		return 0.0F;
	}

	static class Modele extends AnimatedGeoModel<VerDesSables> {
		@Override
		public ResourceLocation getModelLocation(VerDesSables e) {
			return GEO;
		}

		@Override
		public ResourceLocation getTextureLocation(VerDesSables e) {
			return TEX[e.getPeau()];
		}

		@Override
		public ResourceLocation getAnimationFileLocation(VerDesSables e) {
			return ANIM;
		}
	}

	private static class Lueur extends GeoLayerRenderer<VerDesSables> {
		Lueur(VerRendu r) {
			super(r);
		}

		@Override
		public void render(MatrixStack stack, IRenderTypeBuffer buffer, int light, VerDesSables e, float limbSwing, float limbSwingAmount,
				float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = net.mcreator.lemopemod.client.RenduLeger.lueur(LUEUR[e.getPeau()]);
			this.getRenderer().render(this.getEntityModel().getModel(GEO), e, partialTicks, type, stack, buffer, buffer.getBuffer(type), 15728640,
					OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}
}
