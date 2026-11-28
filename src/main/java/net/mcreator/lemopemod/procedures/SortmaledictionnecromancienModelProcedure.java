package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.SortmaledictionnecromancienEntity;

//modified for 1.16.5, use at your own risk
public class SortmaledictionnecromancienModelProcedure extends AnimatedGeoModel<SortmaledictionnecromancienEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(SortmaledictionnecromancienEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/sort_necromancien.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(SortmaledictionnecromancienEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/sort_necromancien.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(SortmaledictionnecromancienEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_sort_malediction.png");
	}
	/**
	@Override
	public void setCustomAnimations(SortmaledictionnecromancienEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
