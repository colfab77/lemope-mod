package net.mcreator.lemopemod.invocation;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;

import java.util.EnumSet;

/**
 * Garde l'invocation "en laisse" : elle ne poursuit pas un ennemi trop loin de son maître
 * (ou de son poste de garde), n'attaque jamais un allié, et le dragon en mode Passif oublie ses cibles.
 * Ne prend aucun contrôle (pas de drapeau) : tourne à côté des autres comportements.
 */
public class GoalLaisse extends Goal {
	private final MobEntity mob;

	public GoalLaisse(MobEntity mob) {
		this.mob = mob;
		this.setMutexFlags(EnumSet.noneOf(Goal.Flag.class));
	}

	/**
	 * Appelé avant l'IA (événement de mise à jour), jamais pendant : effacer la cible au milieu du tick faisait planter
	 * le but d'attaque (NullPointerException dans LookController).
	 */
	public static void verifier(MobEntity mob) {
		LivingEntity cible = mob.getAttackTarget();
		if (cible == null)
			return;
		boolean dragon = Invocations.DRAGON.equals(Invocations.id(mob));
		LivingEntity maitre = Invocations.maitre(mob);
		boolean oublier = Invocations.estAmi(cible) || cible == maitre;
		if (dragon && Invocations.mode(mob) == Invocations.D_PASSIF)
			oublier = true;
		if (!dragon && Invocations.mode(mob) == Invocations.PASSIF)
			oublier = true;
		if (!dragon && Invocations.mode(mob) == Invocations.DEFENSE) {
			double gx = mob.getPersistentData().getDouble(Invocations.GARDE_X), gy = mob.getPersistentData().getDouble(Invocations.GARDE_Y),
					gz = mob.getPersistentData().getDouble(Invocations.GARDE_Z);
			if (cible.getDistanceSq(gx, gy, gz) > 20 * 20)
				oublier = true;
		} else if (maitre != null && cible.getDistanceSq(maitre) > 24 * 24) {
			oublier = true;
		}
		if (oublier)
			mob.setAttackTarget(null);
	}
}
