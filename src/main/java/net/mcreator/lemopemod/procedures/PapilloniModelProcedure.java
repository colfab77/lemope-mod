package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.entity.Entity;



import net.mcreator.lemopemod.entity.PapilloniEntity;

//modified for 1.16.5, use at your own risk
public class PapilloniModelProcedure extends AnimatedGeoModel<PapilloniEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(PapilloniEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/papillon.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(PapilloniEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/papillon.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(PapilloniEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2","textures/entities/" + (entity.getPersistentData().getString("Papillon")) + ".png");

	}
	/**
	@Override
	public void setCustomAnimations(PapilloniEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
