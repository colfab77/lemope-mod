package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.CharsquelettiqueEntity;

//modified for 1.16.5, use at your own risk
public class CharsquelettiqueModelProcedure extends AnimatedGeoModel<CharsquelettiqueEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(CharsquelettiqueEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/char_squelettique.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(CharsquelettiqueEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/char_squelettique.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(CharsquelettiqueEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_char_squelettique.png");
	}
	/**
	@Override
	public void setCustomAnimations(CharsquelettiqueEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
