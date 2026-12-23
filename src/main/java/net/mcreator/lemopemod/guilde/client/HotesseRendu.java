package net.mcreator.lemopemod.guilde.client;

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
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import java.util.List;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Rendu des deux hotesses (maitresse de la Grande Guilde, Veloria) : modeles GeckoLib fabriques par outils/hotesses.
 * La tete suit le regard ; l'os 'arme' (main droite) est vide et cache.
 */
@OnlyIn(Dist.CLIENT)
public class HotesseRendu<T extends LivingEntity & IAnimatable> extends GeoEntityRenderer<T> implements net.mcreator.lemopemod.client.RenduLeger<T> {
	private final ResourceLocation texture;

	public HotesseRendu(EntityRendererManager manager, String nom) {
		super(manager, new Modele<T>(nom));
		this.shadowSize = 0.5F;
		this.texture = new ResourceLocation("lemopemodv2", "textures/entities/hotesses/" + nom + ".png");
	}

	@Override
	public ResourceLocation getEntityTexture(T e) {
		return texture;
	}

	@Override
	public RenderType getRenderType(T animatable, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, IVertexBuilder builder, int light,
			ResourceLocation texture) {
		return RenderType.getEntityCutoutNoCull(texture);
	}

	static class Modele<T extends LivingEntity & IAnimatable> extends AnimatedGeoModel<T> {
		private final ResourceLocation geo, texture, anim;

		Modele(String nom) {
			geo = new ResourceLocation("lemopemodv2", "geo/" + nom + ".geo.json");
			texture = new ResourceLocation("lemopemodv2", "textures/entities/hotesses/" + nom + ".png");
			anim = new ResourceLocation("lemopemodv2", "animations/" + nom + ".animation.json");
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
}
