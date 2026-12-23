package net.mcreator.lemopemod.chevalier.client;

import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.List;

/** Rendu des chevaliers corrompus (outils/chevaliers/fabriquer.py) : un modele par chevalier et un calque lumineux. */
@OnlyIn(Dist.CLIENT)
public class ChevalierRendu<T extends LivingEntity & IAnimatable> extends GeoEntityRenderer<T> implements net.mcreator.lemopemod.client.RenduLeger<T> {
	private final Modele<T> modele;

	public ChevalierRendu(EntityRendererManager manager, String nom, float ombre) {
		this(manager, new Modele<T>(nom), ombre);
	}

	private ChevalierRendu(EntityRendererManager manager, Modele<T> modele, float ombre) {
		super(manager, modele);
		this.modele = modele;
		this.shadowSize = ombre;
		this.addLayer(new Lueur<T>(this));
	}

	@Override
	public ResourceLocation getEntityTexture(T entity) {
		return modele.texture;
	}

	/** La chute est animee : le jeu ne doit pas coucher le corps en plus. */
	@Override
	protected float getDeathMaxRotation(T entity) {
		return 0.0F;
	}

	@Override
	public RenderType getRenderType(T animatable, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, IVertexBuilder builder, int light,
			ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	static class Modele<T extends LivingEntity & IAnimatable> extends AnimatedGeoModel<T> {
		private final ResourceLocation geo, anim, texture, lueur;

		Modele(String nom) {
			this.geo = new ResourceLocation("lemopemodv2", "geo/chevalier_" + nom + ".geo.json");
			this.anim = new ResourceLocation("lemopemodv2", "animations/chevalier_" + nom + ".animation.json");
			this.texture = new ResourceLocation("lemopemodv2", "textures/entities/chevaliers/chevalier_" + nom + ".png");
			this.lueur = new ResourceLocation("lemopemodv2", "textures/entities/chevaliers/chevalier_" + nom + "_glow.png");
		}

		@Override
		public ResourceLocation getModelLocation(T e) {
			return geo;
		}

		@Override
		public ResourceLocation getTextureLocation(T e) {
			return texture;
		}

		@Override
		public ResourceLocation getAnimationFileLocation(T e) {
			return anim;
		}

		@Override
		@SuppressWarnings({"unchecked", "rawtypes"})
		public void setCustomAnimations(T e, int id, AnimationEvent event) {
			super.setCustomAnimations(e, id, event);
			if (e.getHealth() <= 0)
				return;
			List<EntityModelData> extra = event.getExtraDataOfType(EntityModelData.class);
			IBone tete = this.getAnimationProcessor().getBone("tete");
			if (extra.isEmpty() || tete == null)
				return;
			tete.setRotationY(tete.getRotationY() + extra.get(0).netHeadYaw * ((float) Math.PI / 180F) * 0.6F);
			tete.setRotationX(tete.getRotationX() + extra.get(0).headPitch * ((float) Math.PI / 180F) * 0.5F);
		}
	}

	private static class Lueur<T extends LivingEntity & IAnimatable> extends GeoLayerRenderer<T> {
		private final ChevalierRendu<T> rendu;

		Lueur(ChevalierRendu<T> r) {
			super(r);
			this.rendu = r;
		}

		@Override
		public void render(MatrixStack stack, IRenderTypeBuffer buffer, int light, T e, float limbSwing, float limbSwingAmount, float partialTicks,
				float ageInTicks, float netHeadYaw, float headPitch) {
			RenderType type = net.mcreator.lemopemod.client.RenduLeger.lueur(rendu.modele.lueur);
			rendu.render(rendu.modele.getModel(rendu.modele.getModelLocation(e)), e, partialTicks, type, stack, buffer, buffer.getBuffer(type), 15728640,
					OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
		}
	}
}
