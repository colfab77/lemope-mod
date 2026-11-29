package net.mcreator.lemopemod.invocation;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.MobEntity;

import java.util.EnumSet;

/**
 * Mode Défense : le soldat reste à son poste. Il revient quand il s'en éloigne et patrouille autour.
 * Sa priorité passe avant "suivre le maître", mais après "attaquer" : il se bat puis revient.
 */
public class GoalGarde extends Goal {
	private final MobEntity mob;
	private int attente;

	public GoalGarde(MobEntity mob) {
		this.mob = mob;
		this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
	}

	@Override
	public boolean shouldExecute() {
		return Invocations.mode(mob) == Invocations.DEFENSE && mob.getAttackTarget() == null;
	}

	@Override
	public void tick() {
		if (--attente > 0)
			return;
		attente = 20 + mob.getRNG().nextInt(40);
		CompoundNBT d = mob.getPersistentData();
		double gx = d.getDouble(Invocations.GARDE_X), gy = d.getDouble(Invocations.GARDE_Y), gz = d.getDouble(Invocations.GARDE_Z);
		double dist = mob.getDistanceSq(gx, gy, gz);
		// le poste de garde se voit : une petite flamme d'âme au sol
		if (mob.world instanceof net.minecraft.world.server.ServerWorld)
			((net.minecraft.world.server.ServerWorld) mob.world).spawnParticle(net.minecraft.particles.ParticleTypes.SOUL_FIRE_FLAME, gx, gy + 0.1,
					gz, 3, 0.2, 0, 0.2, 0.005);
		if (dist > 40 * 40) {
			mob.setPositionAndUpdate(gx, gy, gz);
		} else if (dist > 3 * 3) {
			mob.getNavigator().tryMoveToXYZ(gx, gy, gz, 1.1);
		} else if (mob.getRNG().nextInt(3) == 0) {
			// petite ronde autour du poste
			mob.getNavigator().tryMoveToXYZ(gx + mob.getRNG().nextInt(7) - 3, gy, gz + mob.getRNG().nextInt(7) - 3, 0.8);
		}
	}
}
