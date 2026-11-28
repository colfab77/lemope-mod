package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.LouplicornEntity;

//modified for 1.16.5, use at your own risk
public class LouplicornModelProcedure extends AnimatedGeoModel<LouplicornEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(LouplicornEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/loup_licorn.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(LouplicornEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/loup_licorn.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(LouplicornEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_loup_licorn.png");
	}
	/**
	@Override
	public void setCustomAnimations(LouplicornEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
