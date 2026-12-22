package net.mcreator.lemopemod.fabuleux;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.Pose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySize;

import java.util.EnumSet;

/**
 * La mimique : un coffre immobile... tant qu'on ne l'ouvre pas, qu'on ne la frappe pas, ou qu'on ne passe pas trop pres sans se baisser.
 * Quand on lui tourne le dos, son couvercle se souleve et ses yeux suivent le joueur. Reveillee, elle mord et attire sa proie avec sa
 * langue. Si la proie s'enfuit, elle se referme et attend la suivante.
 */
public class MimiqueEntity extends BeteFabuleuse {
	private static final int DORT = 0, GUETTE = 1, EVEILLEE = 2;
	private static final int REVEIL = 0, MORD = 1, LANGUE = 2;
	/** Distance (blocs) a laquelle elle se jette sur un joueur debout. */
	private static final double PIEGE = 1.9;

	private int seule, reveil;

	public MimiqueEntity(EntityType<? extends MimiqueEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.1F;
		this.experienceValue = 25;
	}

	private boolean endormie() {
		return getEtat() != EVEILLEE;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new Combat());
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
	}

	// ------------------------------------------------------------------ le faux coffre
	@Override
	public EntitySize getSize(Pose pose) {
		return endormie() ? EntitySize.flexible(0.875F, 0.875F) : super.getSize(pose);
	}

	@Override
	protected boolean isMovementBlocked() {
		return endormie() || super.isMovementBlocked();
	}

	@Override
	public boolean canBePushed() {
		return !endormie() && super.canBePushed();
	}

	/** Dure comme un vrai coffre : on ne passe pas a travers. */
	@Override
	public boolean func_241845_aY() {
		return this.isAlive() && endormie();
	}

	@Override
	public boolean canDespawn(double distanceToClosestPlayer) {
		return false;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (endormie()) {
			// toujours aligne sur les blocs, comme un coffre pose
			float yaw = Math.round(this.rotationYaw / 90F) * 90F;
			this.rotationYaw = yaw;
			this.renderYawOffset = yaw;
			this.rotationYawHead = yaw;
		}
		if (this.world.isRemote() || !this.isAlive())
			return;
		if (this.reveil > 0)
			this.reveil--;
		if (endormie())
			guetter();
		else if (proie(this.getAttackTarget()) && this.getDistanceSq(this.getAttackTarget()) < 24 * 24)
			this.seule = 0;
		else if (++this.seule > 160 && this.onGround)
			seRefermer();
	}

	private void guetter() {
		if (this.ticksExisted % 5 != 0)
			return;
		PlayerEntity j = this.world.getClosestPlayer(this, 9);
		if (j == null || j.isSpectator()) {
			setEtat(DORT);
			return;
		}
		if (proie(j) && !j.isSneaking() && this.getDistanceSq(j) < PIEGE * PIEGE) {
			seReveiller(j);
			return;
		}
		// elle ne regarde que si on ne la regarde pas
		Vector3d vers = this.getPositionVec().add(0, 0.5, 0).subtract(j.getEyePosition(1.0F)).normalize();
		setEtat(j.getLookVec().dotProduct(vers) > 0.55 ? DORT : GUETTE);
	}

	private void seReveiller(LivingEntity cible) {
		if (!endormie())
			return;
		setEtat(EVEILLEE);
		this.seule = 0;
		this.reveil = 18;
		lancer(REVEIL);
		this.playSound(SoundEvents.BLOCK_CHEST_OPEN, 1.6F, 0.6F);
		this.playSound(SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, 1.4F, 0.7F);
		if (proie(cible))
			this.setAttackTarget(cible);
	}

	private void seRefermer() {
		this.setAttackTarget(null);
		this.setRevengeTarget(null);
		this.getNavigator().clearPath();
		this.setPositionAndUpdate(MathHelper.floor(this.getPosX()) + 0.5, this.getPosY(), MathHelper.floor(this.getPosZ()) + 0.5);
		this.setMotion(Vector3d.ZERO);
		setEtat(DORT);
		this.heal(this.getMaxHealth());
		this.playSound(SoundEvents.BLOCK_CHEST_CLOSE, 1.0F, 0.8F);
	}

	/** On croit ouvrir un coffre... */
	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (!endormie())
			return super.func_230254_b_(joueur, main);
		if (!this.world.isRemote()) {
			seReveiller(joueur);
			if (proie(joueur))
				joueur.attackEntityFrom(DamageSource.causeMobDamage(this), 4.0F);
		}
		return ActionResultType.func_233537_a_(this.world.isRemote());
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		boolean touche = super.attackEntityFrom(source, amount);
		if (touche && !this.world.isRemote() && this.isAlive() && endormie())
			seReveiller(source.getTrueSource() instanceof LivingEntity ? (LivingEntity) source.getTrueSource() : null);
		return touche;
	}

	// ------------------------------------------------------------------ se battre
	private class Combat extends Goal {
		private int coup = -1, temps, attente, langueDans, chemin;

		Combat() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			return !endormie() && proie(getAttackTarget());
		}

		@Override
		public void startExecuting() {
			this.coup = -1;
			this.attente = 0;
			this.langueDans = 50;
			this.chemin = 0;
		}

		@Override
		public void resetTask() {
			this.coup = -1;
			getNavigator().clearPath();
		}

		@Override
		public void tick() {
			LivingEntity c = getAttackTarget();
			if (c == null || reveil > 0)
				return;
			getLookController().setLookPositionWithEntity(c, 40.0F, 30.0F);
			double d = getDistanceSq(c);
			if (this.coup >= 0) {
				frapper(c, d);
				return;
			}
			if (this.attente > 0)
				this.attente--;
			if (this.langueDans > 0)
				this.langueDans--;
			double portee = 2.2 + c.getWidth() * 0.5;
			if (d < portee * portee && this.attente == 0)
				commencer(MORD, SoundEvents.ENTITY_EVOKER_PREPARE_ATTACK);
			else if (this.langueDans == 0 && d > 9 && d < 64 && canEntityBeSeen(c)) {
				this.langueDans = 90;
				commencer(LANGUE, SoundEvents.ENTITY_SLIME_ATTACK);
			} else if (--this.chemin <= 0) {
				this.chemin = 4 + getRNG().nextInt(4);
				getNavigator().tryMoveToEntityLiving(c, 1.2);
			}
		}

		private void commencer(int n, SoundEvent son) {
			this.coup = n;
			this.temps = 0;
			lancer(n);
			getNavigator().clearPath();
			playSound(son, 1.0F, 0.8F);
		}

		private void frapper(LivingEntity c, double d) {
			this.temps++;
			faceEntity(c, 40.0F, 30.0F);
			if (this.temps == 8 && proie(c)) {
				if (this.coup == MORD) {
					playSound(SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, 1.4F, 0.9F);
					if (d < 3.2 * 3.2)
						attackEntityAsMob(c);
				} else if (d < 81 && canEntityBeSeen(c) && c.attackEntityFrom(DamageSource.causeMobDamage(MimiqueEntity.this), 3.0F)) {
					// la langue s'enroule et ramene la proie
					Vector3d v = getPositionVec().subtract(c.getPositionVec());
					c.setMotion(v.x * 0.24, 0.28, v.z * 0.24);
					c.velocityChanged = true;
				}
			}
			if (this.temps >= 17) {
				this.attente = this.coup == MORD ? 10 : 0;
				this.coup = -1;
			}
		}
	}

	// ------------------------------------------------------------------ sons et animations
	@Override
	protected SoundEvent getAmbientSound() {
		return endormie() ? null : SoundEvents.BLOCK_CHEST_OPEN;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_ZOMBIE_ATTACK_WOODEN_DOOR;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR;
	}

	@Override
	protected float getSoundVolume() {
		return 0.6F;
	}

	@Override
	protected String mouvement(boolean avance) {
		if (getEtat() == DORT)
			return "dort";
		if (getEtat() == GUETTE)
			return "guette";
		return avance ? "walk" : "idle";
	}

	@Override
	protected String[] actions() {
		return new String[]{"reveil", "mord", "langue"};
	}

	@Override
	protected int[] durees() {
		return new int[]{18, 16, 18};
	}

	@Override
	protected int dureeMort() {
		return 26;
	}
}
