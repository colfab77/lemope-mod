package net.mcreator.lemopemod.entity.model;

import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;

import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.entity.DragonsqueletteroyalEntity;

import java.util.List;

public class DragonsqueletteroyalModel extends AnimatedGeoModel<DragonsqueletteroyalEntity.RoyalEntity> {
	@Override
	public ResourceLocation getModelLocation(DragonsqueletteroyalEntity.RoyalEntity entity) {
		return new ResourceLocation("lemopemodv2", "geo/dragon_squelette_royal.geo.json");
	}

	@Override
	public ResourceLocation getTextureLocation(DragonsqueletteroyalEntity.RoyalEntity entity) {
		return new ResourceLocation("lemopemodv2", "textures/entities/dragon_squelette_royal.png");
	}

	@Override
	public ResourceLocation getAnimationFileLocation(DragonsqueletteroyalEntity.RoyalEntity entity) {
		return new ResourceLocation("lemopemodv2", "animations/dragon_squelette_royal.animation.json");
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void setCustomAnimations(DragonsqueletteroyalEntity.RoyalEntity animatable, int instanceId, AnimationEvent animationEvent) {
		super.setCustomAnimations(animatable, instanceId, animationEvent);
		if (animatable.getHealth() <= 0)
			return;
		// le cou et la tete suivent le regard du dragon
		List<EntityModelData> extra = animationEvent.getExtraDataOfType(EntityModelData.class);
		if (extra.isEmpty())
			return;
		float yaw = extra.get(0).netHeadYaw * ((float) Math.PI / 180F);
		float pitch = extra.get(0).headPitch * ((float) Math.PI / 180F);
		IBone neck = this.getAnimationProcessor().getBone("neck2");
		IBone head = this.getAnimationProcessor().getBone("head");
		if (neck != null)
			neck.setRotationY(neck.getRotationY() + yaw * 0.4F);
		if (head != null) {
			head.setRotationY(head.getRotationY() + yaw * 0.6F);
			head.setRotationX(head.getRotationX() + pitch * 0.5F);
		}
	}
}
