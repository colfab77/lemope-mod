package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.PolarpuffleEntity;

//modified for 1.16.5, use at your own risk
public class PolarpuffleModelProcedure extends AnimatedGeoModel<PolarpuffleEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(PolarpuffleEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/polar_puffle.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(PolarpuffleEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/polar_puffle.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(PolarpuffleEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_polar_puffle.png");
	}
	/**
	@Override
	public void setCustomAnimations(PolarpuffleEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
