package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.ApzEntity;

//modified for 1.16.5, use at your own risk
public class ApzModelProcedure extends AnimatedGeoModel<ApzEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(ApzEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/apz.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(ApzEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/apz.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(ApzEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2","textures/entities/" + ((entity.getPersistentData().getString("Papillon"))) + ".png");
	}
	/**
	@Override
	public void setCustomAnimations(ApzEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
