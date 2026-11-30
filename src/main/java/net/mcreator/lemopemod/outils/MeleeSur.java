package net.mcreator.lemopemod.outils;

import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.CreatureEntity;

/**
 * But d'attaque au corps a corps qui ne plante pas si la cible disparait en plein tick d'IA
 * (la version de base lit la cible puis appelle le regard sans verifier : NullPointerException).
 */
public class MeleeSur extends MeleeAttackGoal {
	public MeleeSur(CreatureEntity creature, double speed, boolean useLongMemory) {
		super(creature, speed, useLongMemory);
	}

	@Override
	public void tick() {
		if (this.attacker.getAttackTarget() == null)
			return;
		super.tick();
	}
}
