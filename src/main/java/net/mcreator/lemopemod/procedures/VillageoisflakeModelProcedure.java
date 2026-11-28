package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.VillageoisflakeEntity;

//modified for 1.16.5, use at your own risk
public class VillageoisflakeModelProcedure extends AnimatedGeoModel<VillageoisflakeEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(VillageoisflakeEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/villageois_flake.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(VillageoisflakeEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/villageois_flake.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(VillageoisflakeEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_villageois_flake.png");
	}
	/**
	@Override
	public void setCustomAnimations(VillageoisflakeEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
