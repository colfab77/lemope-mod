package net.mcreator.lemopemod.nord;

import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;

/**
 * Marche des tres grosses betes. Celle de Minecraft pivote jusqu'a 90 degres par tick vers le prochain point du chemin : une bete de
 * 4 blocs de large, qui couvre deja ce point, tourne alors dans tous les sens. Ici elle vire lentement, ralentit dans les virages,
 * et s'arrete face a sa proie quand elle l'a a portee de gueule.
 */
public class PasLourd extends MovementController {
	private final float virage;
	private final double portee;

	public PasLourd(MobEntity mob, float virage, double portee) {
		super(mob);
		this.virage = virage;
		this.portee = portee;
	}

	@Override
	public void tick() {
		LivingEntity c = this.mob.getAttackTarget();
		boolean aPortee = c != null && c.isAlive() && horizontal(c.getPosX(), c.getPosZ()) < this.portee * this.portee;
		if (aPortee) {
			this.action = MovementController.Action.WAIT;
			this.mob.setMoveForward(0F);
			if (horizontal(c.getPosX(), c.getPosZ()) > 1) // en plein sous son ventre, la direction n'a pas de sens
				virer(c.getPosX(), c.getPosZ());
			return;
		}
		if (this.action != MovementController.Action.MOVE_TO) {
			super.tick();
			return;
		}
		double dy = this.posY - this.mob.getPosY();
		if (horizontal(this.posX, this.posZ) < 0.25) {
			this.action = MovementController.Action.WAIT;
			this.mob.setMoveForward(0F);
			return;
		}
		this.action = MovementController.Action.WAIT;
		float ecart = virer(this.posX, this.posZ);
		float frein = MathHelper.clamp(1.15F - ecart / 80F, 0.1F, 1F);
		this.mob.setAIMoveSpeed((float) (this.speed * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)) * frein);
		if (dy > this.mob.stepHeight && this.mob.collidedHorizontally)
			this.mob.getJumpController().setJumping();
	}

	private double horizontal(double x, double z) {
		double dx = x - this.mob.getPosX(), dz = z - this.mob.getPosZ();
		return dx * dx + dz * dz;
	}

	/** Tourne un peu vers ce point ; renvoie l'angle qui reste. */
	private float virer(double x, double z) {
		float cap = (float) (MathHelper.atan2(z - this.mob.getPosZ(), x - this.mob.getPosX()) * (180D / Math.PI)) - 90F;
		this.mob.rotationYaw = this.limitAngle(this.mob.rotationYaw, cap, this.virage);
		this.mob.renderYawOffset = this.mob.rotationYaw;
		return Math.abs(MathHelper.wrapDegrees(cap - this.mob.rotationYaw));
	}
}
