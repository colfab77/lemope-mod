package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.SqueletterampantEntity;

//modified for 1.16.5, use at your own risk
public class SqueletterampantModelProcedure extends AnimatedGeoModel<SqueletterampantEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(SqueletterampantEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/squelette_rampant.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(SqueletterampantEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/squelette_rampant.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(SqueletterampantEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texturesquelette_rampant.png");
	}
	/**
	@Override
	public void setCustomAnimations(SqueletterampantEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
