package net.mcreator.lemopemod.procedures;

import software.bernie.geckolib3.model.AnimatedGeoModel;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.EmpereurdessquelettespassifEntity;

//modified for 1.16.5, use at your own risk
public class EmpereurdessquelettespassifModelProcedure extends AnimatedGeoModel<EmpereurdessquelettespassifEntity.CustomEntity> {
	@Override
	public ResourceLocation getAnimationFileLocation(EmpereurdessquelettespassifEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/empereur_des_squelettes.animation.json");
	}

	@Override
	public ResourceLocation getModelLocation(EmpereurdessquelettespassifEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/empereur_des_squelettes.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(EmpereurdessquelettespassifEntity.CustomEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/texture_empereur_des_squelettes.png");
	}
	/**
	@Override
	public void setCustomAnimations(EmpereurdessquelettespassifEntity.CustomEntity animatable, int instanceId, AnimationEvent animationEvent) {
	super.setCustomAnimations(animatable, instanceId, animationEvent);
	IBone head = this.getAnimationProcessor().getBone("head");
	EntityModelData extraData = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
	AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
	head.setRotationX(head.getRotationX() + extraData.headPitch * ((float) Math.PI / 180F));
	head.setRotationY(head.getRotationY() + extraData.netHeadYaw * ((float) Math.PI / 180F));
	}
	 /** **/
}
