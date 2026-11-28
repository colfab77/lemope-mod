package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.BebepinguinEntity;

//modified for 1.16.5, use at your own risk
public class BebepinguinModelProcedure extends AnimatedGeoModel<BebepinguinEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(BebepinguinEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/pinguin_bebe.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(BebepinguinEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/pinguin_bebe.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(BebepinguinEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_bebe_pinguin.png");
	}
	/**
	@Override
	public void setCustomAnimations(BebepinguinEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
