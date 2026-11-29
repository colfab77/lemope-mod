package net.mcreator.lemopemod.invocation;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;

import java.util.EnumSet;

/**
 * Ordre « Reste ici » : le soldat ne bouge plus du tout (ni suivre, ni se promener, ni poursuivre).
 * Il frappe seulement ce qui arrive à son contact.
 */
public class GoalImmobile extends Goal {
	private final MobEntity mob;
	private int recharge;

	public GoalImmobile(MobEntity mob) {
		this.mob = mob;
		this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
	}

	@Override
	public boolean shouldExecute() {
		return Invocations.mode(mob) == Invocations.RESTER;
	}

	@Override
	public void tick() {
		mob.getNavigator().clearPath();
		LivingEntity cible = mob.getAttackTarget();
		if (recharge > 0)
			recharge--;
		if (cible != null && cible.isAlive()) {
			mob.getLookController().setLookPositionWithEntity(cible, 30, 30);
			if (recharge == 0 && mob.getDistanceSq(cible) < 2.2 * 2.2 + cible.getWidth()) {
				mob.swingArm(Hand.MAIN_HAND);
				mob.attackEntityAsMob(cible);
				recharge = 20;
			}
		}
	}
}
