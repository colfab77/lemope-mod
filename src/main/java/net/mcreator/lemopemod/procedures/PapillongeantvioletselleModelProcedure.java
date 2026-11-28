package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.PapillongeantvioletselleEntity;

//modified for 1.16.5, use at your own risk
public class PapillongeantvioletselleModelProcedure extends AnimatedGeoModel<PapillongeantvioletselleEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(PapillongeantvioletselleEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/papillon_geant.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(PapillongeantvioletselleEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/papillon_geant.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(PapillongeantvioletselleEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_papillon_geant_violet_selle.png");
	}
	/**
	@Override
	public void setCustomAnimations(PapillongeantvioletselleEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
