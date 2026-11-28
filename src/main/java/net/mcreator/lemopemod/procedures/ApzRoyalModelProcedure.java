package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.ApzRoyalEntity;

//modified for 1.16.5, use at your own risk
public class ApzRoyalModelProcedure extends AnimatedGeoModel<ApzRoyalEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(ApzRoyalEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/apz_royal.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(ApzRoyalEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/apz_royal.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(ApzRoyalEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_apz_royal.png");
	}
	/**
	@Override
	public void setCustomAnimations(ApzRoyalEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
