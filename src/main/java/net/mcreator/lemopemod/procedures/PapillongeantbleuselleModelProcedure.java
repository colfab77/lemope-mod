package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.PapillongeantbleuselleEntity;

//modified for 1.16.5, use at your own risk
public class PapillongeantbleuselleModelProcedure extends AnimatedGeoModel<PapillongeantbleuselleEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(PapillongeantbleuselleEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/papillon_geant.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(PapillongeantbleuselleEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/papillon_geant.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(PapillongeantbleuselleEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_papillon_geant_bleu_selle.png");
	}
	/**
	@Override
	public void setCustomAnimations(PapillongeantbleuselleEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
