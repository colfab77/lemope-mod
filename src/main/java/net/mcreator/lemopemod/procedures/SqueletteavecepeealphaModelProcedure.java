package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.SqueletteavecepeealphaEntity;

//modified for 1.16.5, use at your own risk
public class SqueletteavecepeealphaModelProcedure extends AnimatedGeoModel<SqueletteavecepeealphaEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(SqueletteavecepeealphaEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/mini_squelette_2epee.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(SqueletteavecepeealphaEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/mini_squelette_2epee.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(SqueletteavecepeealphaEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_mini_squelette_2_epee_alpha.png");
	}
	/**
	@Override
	public void setCustomAnimations(SqueletteavecepeealphaEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
