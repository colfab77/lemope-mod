package net.mcreator.lemopemod.ocean;

import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MobEntity;

/** Deplacement en trois dimensions vers le prochain point du chemin (meme nage que l'hippocampe). */
class NageLibre extends MovementController {
	NageLibre(MobEntity mob) {
		super(mob);
	}

	@Override
	public void tick() {
		if (this.action != MovementController.Action.MOVE_TO || this.mob.getNavigator().noPath()) {
			this.mob.setAIMoveSpeed(0F);
			this.mob.setMoveForward(0F);
			this.mob.setMoveVertical(0F);
			return;
		}
		double dx = this.posX - this.mob.getPosX(), dy = this.posY - this.mob.getPosY(), dz = this.posZ - this.mob.getPosZ();
		if (dx * dx + dy * dy + dz * dz < 2.5E-7) {
			this.mob.setMoveForward(0F);
			return;
		}
		float cap = (float) (MathHelper.atan2(dz, dx) * (180D / Math.PI)) - 90F;
		this.mob.rotationYaw = this.limitAngle(this.mob.rotationYaw, cap, 12F);
		this.mob.renderYawOffset = this.mob.rotationYaw;
		this.mob.rotationYawHead = this.mob.rotationYaw;
		float v = (float) (this.speed * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
		if (!this.mob.isInWater()) {
			this.mob.setAIMoveSpeed(v * 0.4F);
			return;
		}
		this.mob.setAIMoveSpeed(v * 0.1F);
		float pente = (float) -MathHelper.atan2(dy, MathHelper.sqrt(dx * dx + dz * dz));
		this.mob.setMoveForward(MathHelper.cos(pente));
		this.mob.setMoveVertical(-MathHelper.sin(pente));
	}
}
