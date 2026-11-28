package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.SortgenerateurdesqueletteultraagressifnecromancienEntity;

//modified for 1.16.5, use at your own risk
public class SortgenerateurdesqueletteultraagressifnecromancienModelProcedure
		extends
			AnimatedGeoModel<SortgenerateurdesqueletteultraagressifnecromancienEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(SortgenerateurdesqueletteultraagressifnecromancienEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/sort_necromancien.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(SortgenerateurdesqueletteultraagressifnecromancienEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/sort_necromancien.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(SortgenerateurdesqueletteultraagressifnecromancienEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_sort_squelette.png");
	}
	/**
	@Override
	public void setCustomAnimations(SortgenerateurdesqueletteultraagressifnecromancienEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
