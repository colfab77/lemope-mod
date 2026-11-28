package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.VautourEntity;

//modified for 1.16.5, use at your own risk
public class VautourModelProcedure extends AnimatedGeoModel<VautourEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(VautourEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/vautour.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(VautourEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/vautour.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(VautourEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_vautour.png");
	}

	@Override
	public void setCustomAnimations(VautourEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
		super.setCustomAnimations(animatable, instanceId, animationEvent);
		IBone head = this.getAnimationProcessor().getBone("head");
		EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
		AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
		head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
		head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	/** **/
}
