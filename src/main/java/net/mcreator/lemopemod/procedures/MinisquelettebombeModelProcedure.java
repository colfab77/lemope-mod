package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.MinisquelettebombeEntity;

//modified for 1.16.5, use at your own risk
public class MinisquelettebombeModelProcedure extends AnimatedGeoModel<MinisquelettebombeEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(MinisquelettebombeEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/mini_squelette_bombe.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(MinisquelettebombeEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/mini_squelette_bombe.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(MinisquelettebombeEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_mini_squelette_bombe.png");
	}

	@Override
	public void setCustomAnimations(MinisquelettebombeEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
		super.setCustomAnimations(animatable, instanceId, animationEvent);
		IBone head = this.getAnimationProcessor().getBone("Head"); if (head == null) return;
		EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
		AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
		head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
		head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	/** **/
}
