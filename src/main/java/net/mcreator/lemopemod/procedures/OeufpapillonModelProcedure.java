package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.OeufpapillonEntity;

//modified for 1.16.5, use at your own risk
public class OeufpapillonModelProcedure extends AnimatedGeoModel<OeufpapillonEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(OeufpapillonEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/oeuf_papillon_entite.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(OeufpapillonEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/oeuf_papillon_entite.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(OeufpapillonEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_oeuf_papillon.png");
	}
	/**
	@Override
	public void setCustomAnimations(OeufpapillonEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
