package net.mcreator.lemopemod.fabuleux;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.block.BlockState;

import java.util.HashSet;
import java.util.EnumSet;
import java.util.Set;

/**
 * Le minotaure : gardien a la grande hache. De pres, il abat sa hache ou balaie devant lui. De loin, il gratte le sol puis charge tout
 * droit, cornes baissees : si on l'esquive et qu'il percute un mur, il reste assomme et encaisse 50 % de degats en plus.
 */
public class MinotaureEntity extends BeteFabuleuse {
	private static final int DEBOUT = 0, GRATTE = 1, CHARGE = 2, ASSOMME = 3;
	private static final int ABAT = 0, BALAIE = 1, CRI = 2;
	private static final int TEMPS_GRATTE = 26, TEMPS_CHARGE = 40, TEMPS_ASSOMME = 60;

	private int prochainCri;

	public MinotaureEntity(EntityType<? extends MinotaureEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.2F;
		this.experienceValue = 60;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new Combat());
		this.goalSelector.addGoal(3, new WaterAvoidingRandomWalkingGoal(this, 0.7));
		this.goalSelector.addGoal(4, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (!this.world.isRemote() && this.prochainCri > 0)
			this.prochainCri--;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		return super.attackEntityFrom(source, getEtat() == ASSOMME ? amount * 1.5F : amount);
	}

	private void poussiere(int n, double rayon) {
		BlockState sol = this.world.getBlockState(this.getPosition().down());
		if (!sol.isAir() && this.world instanceof ServerWorld)
			((ServerWorld) this.world).spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, sol), this.getPosX(), this.getPosY() + 0.1, this.getPosZ(), n, rayon,
					0.1, rayon, 0.15);
	}

	// ------------------------------------------------------------------ se battre
	private class Combat extends Goal {
		private int coup = -1, temps, attente, chemin, chargeDans;
		private Vector3d cap = Vector3d.ZERO;
		private final Set<LivingEntity> touches = new HashSet<>();

		Combat() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			return proie(getAttackTarget());
		}

		@Override
		public boolean shouldContinueExecuting() {
			return getEtat() != DEBOUT || this.coup >= 0 || proie(getAttackTarget());
		}

		@Override
		public void startExecuting() {
			this.coup = -1;
			this.temps = 0;
			this.attente = 0;
			this.chemin = 0;
			this.chargeDans = 50;
			if (prochainCri == 0) {
				prochainCri = 600;
				this.coup = CRI;
				lancer(CRI);
				playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 3.0F, 0.7F);
			}
		}

		@Override
		public void resetTask() {
			this.coup = -1;
			setEtat(DEBOUT);
			getNavigator().clearPath();
		}

		private void etat(int e) {
			setEtat(e);
			this.temps = 0;
			this.touches.clear();
			getNavigator().clearPath();
		}

		@Override
		public void tick() {
			LivingEntity c = getAttackTarget();
			this.temps++;
			if (getEtat() == GRATTE) {
				gratter(c);
				return;
			}
			if (getEtat() == CHARGE) {
				charger();
				return;
			}
			if (getEtat() == ASSOMME) {
				if (this.temps >= TEMPS_ASSOMME)
					etat(DEBOUT);
				return;
			}
			if (this.coup >= 0) {
				frapper(c);
				return;
			}
			if (c == null)
				return;
			getLookController().setLookPositionWithEntity(c, 30.0F, 30.0F);
			if (this.attente > 0)
				this.attente--;
			if (this.chargeDans > 0)
				this.chargeDans--;
			double d = getDistanceSq(c), portee = 3.8 + c.getWidth() * 0.5;
			boolean vue = canEntityBeSeen(c);
			if (d < portee * portee && vue && this.attente == 0) {
				this.coup = getRNG().nextInt(5) < 3 ? ABAT : BALAIE;
				this.temps = 0;
				lancer(this.coup);
				getNavigator().clearPath();
				playSound(SoundEvents.ENTITY_RAVAGER_ATTACK, 1.4F, 0.7F);
			} else if (this.chargeDans == 0 && vue && onGround && d > 36 && d < 324 && Math.abs(c.getPosY() - getPosY()) < 2.5) {
				etat(GRATTE);
				playSound(SoundEvents.ENTITY_RAVAGER_AMBIENT, 2.0F, 0.6F);
			} else if (--this.chemin <= 0) {
				this.chemin = 5 + getRNG().nextInt(5);
				getNavigator().tryMoveToEntityLiving(c, 1.15);
			}
		}

		private void frapper(LivingEntity c) {
			if (c != null && this.temps < 9) {
				getLookController().setLookPositionWithEntity(c, 30.0F, 30.0F);
				faceEntity(c, 30.0F, 30.0F);
			}
			float force = (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
			if (this.coup == ABAT && this.temps == 12) {
				// la hache s'ecrase devant lui : fort, mais etroit
				for (LivingEntity e : devant(3.0, 1.8))
					if (e.attackEntityFrom(DamageSource.causeMobDamage(MinotaureEntity.this), force * 1.4F))
						e.applyKnockback(0.6F, getPosX() - e.getPosX(), getPosZ() - e.getPosZ());
				playSound(SoundEvents.ENTITY_GENERIC_EXPLODE, 0.6F, 1.3F);
				poussiere(40, 1.6);
			} else if (this.coup == BALAIE && this.temps == 10) {
				for (LivingEntity e : devant(2.0, 3.2))
					if (e.attackEntityFrom(DamageSource.causeMobDamage(MinotaureEntity.this), force * 0.9F))
						e.applyKnockback(1.4F, getPosX() - e.getPosX(), getPosZ() - e.getPosZ());
				playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.6F, 0.6F);
			}
			if (this.temps >= (this.coup == ABAT ? 26 : this.coup == BALAIE ? 23 : 32)) {
				this.coup = -1;
				this.attente = 8;
			}
		}

		/** Il baisse les cornes et vise : c'est le moment de se mettre devant un mur. */
		private void gratter(LivingEntity c) {
			if (c != null && this.temps < TEMPS_GRATTE - 6) {
				getLookController().setLookPositionWithEntity(c, 30.0F, 30.0F);
				faceEntity(c, 30.0F, 30.0F);
				Vector3d v = c.getPositionVec().subtract(getPositionVec());
				this.cap = new Vector3d(v.x, 0, v.z).normalize();
			}
			if (this.temps % 8 == 2) {
				poussiere(10, 0.5);
				playSound(SoundEvents.BLOCK_GRASS_BREAK, 1.2F, 0.6F);
			}
			if (this.temps >= TEMPS_GRATTE) {
				etat(CHARGE);
				playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 2.0F, 0.9F);
			}
		}

		private void charger() {
			float yaw = (float) (MathHelper.atan2(this.cap.z, this.cap.x) * (180F / Math.PI)) - 90F;
			rotationYaw = yaw;
			renderYawOffset = yaw;
			rotationYawHead = yaw;
			setMotion(this.cap.x * 0.78, Math.min(getMotion().y, 0.1), this.cap.z * 0.78);
			poussiere(4, 0.6);
			if (this.temps % 5 == 0)
				playSound(SoundEvents.ENTITY_RAVAGER_STEP, 1.4F, 0.8F);
			for (LivingEntity e : devant(1.8, 1.5))
				if (this.touches.add(e) && e.attackEntityFrom(DamageSource.causeMobDamage(MinotaureEntity.this),
						(float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.2F)) {
					e.setMotion(this.cap.x * 1.3, 0.55, this.cap.z * 1.3);
					e.velocityChanged = true;
				}
			if (this.temps > 3 && collidedHorizontally) {
				playSound(SoundEvents.ENTITY_GENERIC_EXPLODE, 1.0F, 0.8F);
				poussiere(50, 1.2);
				setMotion(this.cap.x * -0.3, 0.2, this.cap.z * -0.3);
				finir();
				etat(ASSOMME);
			} else if (this.temps >= TEMPS_CHARGE || this.temps > 6 && getMotion().y < -0.6) {
				finir();
				etat(DEBOUT);
			}
		}

		private void finir() {
			this.chargeDans = 140;
			this.attente = 10;
		}
	}

	// ------------------------------------------------------------------ sons et animations
	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_RAVAGER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_RAVAGER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_RAVAGER_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.75F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	protected String mouvement(boolean avance) {
		switch (getEtat()) {
			case GRATTE :
				return "gratte";
			case CHARGE :
				return "charge";
			case ASSOMME :
				return "assomme";
			default :
				return avance ? "walk" : "idle";
		}
	}

	@Override
	protected String[] actions() {
		return new String[]{"abat", "balaie", "cri"};
	}

	@Override
	protected int[] durees() {
		return new int[]{26, 23, 34};
	}
}
