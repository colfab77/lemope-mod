package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.EscargotpolaireEntity;

//modified for 1.16.5, use at your own risk
public class EscargotpolaireModelProcedure extends AnimatedGeoModel<EscargotpolaireEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(EscargotpolaireEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/escargot_polaire.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(EscargotpolaireEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/escargot_polaire.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(EscargotpolaireEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_escargot_polaire.png");
	}
	/**
	@Override
	public void setCustomAnimations(EscargotpolaireEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
