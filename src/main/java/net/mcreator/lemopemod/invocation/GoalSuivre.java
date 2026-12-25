package net.mcreator.lemopemod.invocation;

import net.minecraft.world.IWorldReader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.material.Material;

import java.util.EnumSet;

/**
 * Suivre le nécromancien en lui laissant de l'espace : la créature vit sa vie autour de lui, le rejoint à pied
 * quand elle s'éloigne trop, et n'est téléportée qu'en dernier recours (Minecraft le fait dès 12 blocs).
 */
public class GoalSuivre extends Goal {
	/** Distance où un soldat laissé libre commence à revenir à pied. */
	public static final double LIBRE = 24;
	/** Distance où un soldat Passif, ou le coffre, commence à revenir : ils restent près du maître. */
	public static final double PROCHE = 10;
	/** Au-delà, téléportation près du maître. */
	public static final double TELEPORT = 44;

	private final TameableEntity mob;
	private final double depart, arret;
	private int attente;

	public GoalSuivre(TameableEntity mob, double depart, double arret) {
		this.mob = mob;
		this.depart = depart;
		this.arret = arret;
		this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	private boolean suit(double distance) {
		LivingEntity maitre = mob.getOwner();
		if (maitre == null || maitre.isSpectator() || mob.isSitting() || mob.getLeashed() || mob.isPassenger())
			return false;
		if (Invocations.SOLDATS.contains(Invocations.id(mob))) {
			int m = Invocations.mode(mob);
			if (m == Invocations.DEFENSE || m == Invocations.RESTER)
				return false;
		}
		return mob.getDistanceSq(maitre) > distance * distance;
	}

	@Override
	public boolean shouldExecute() {
		boolean passif = Invocations.SOLDATS.contains(Invocations.id(mob)) && Invocations.mode(mob) == Invocations.PASSIF;
		return suit(passif ? Math.min(depart, PROCHE) : depart);
	}

	@Override
	public boolean shouldContinueExecuting() {
		return suit(arret);
	}

	@Override
	public void startExecuting() {
		attente = 0;
	}

	@Override
	public void resetTask() {
		mob.getNavigator().clearPath();
	}

	@Override
	public void tick() {
		LivingEntity maitre = mob.getOwner();
		if (maitre == null)
			return;
		mob.getLookController().setLookPositionWithEntity(maitre, 10, mob.getVerticalFaceSpeed());
		if (--attente > 0)
			return;
		attente = 10;
		if (mob.getDistanceSq(maitre) >= TELEPORT * TELEPORT)
			rejoindre(maitre);
		else
			mob.getNavigator().tryMoveToEntityLiving(maitre, 1.25);
	}

	private void rejoindre(LivingEntity maitre) {
		BlockPos centre = maitre.getPosition();
		for (int i = 0; i < 10; i++) {
			int dx = mob.getRNG().nextInt(7) - 3, dy = mob.getRNG().nextInt(3) - 1, dz = mob.getRNG().nextInt(7) - 3;
			if (Math.abs(dx) < 2 && Math.abs(dz) < 2)
				continue;
			BlockPos p = centre.add(dx, dy, dz);
			if (!libre(mob.world, p))
				continue;
			mob.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, mob.rotationYaw, mob.rotationPitch);
			mob.getNavigator().clearPath();
			return;
		}
	}

	private boolean libre(IWorldReader monde, BlockPos p) {
		// un sol plein, ni eau, ni lave, ni feu, et la place de tenir debout
		return monde.getBlockState(p.down()).isSolidSide(monde, p.down(), Direction.UP) && monde.getFluidState(p).isEmpty()
				&& monde.getBlockState(p).getMaterial() != Material.FIRE
				&& monde.hasNoCollisions(mob, mob.getBoundingBox().offset(p.subtract(mob.getPosition())));
	}
}
