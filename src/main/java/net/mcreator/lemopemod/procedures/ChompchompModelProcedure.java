package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.ChompchompEntity;

//modified for 1.16.5, use at your own risk
public class ChompchompModelProcedure extends AnimatedGeoModel<ChompchompEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(ChompchompEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/chompchomp.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(ChompchompEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/chompchomp.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(ChompchompEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_chompchomp.png");
	}
	/**
	@Override
	public void setCustomAnimations(ChompchompEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
