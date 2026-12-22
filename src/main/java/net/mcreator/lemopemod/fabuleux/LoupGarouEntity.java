package net.mcreator.lemopemod.fabuleux;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.TieredItem;
import net.minecraft.item.ItemTier;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import java.util.EnumSet;

/**
 * Le loup-garou : c'est le bucheron, les nuits de pleine lune. Il court a quatre pattes, bondit, griffe trois fois de suite et hurle
 * (vitesse et force). L'argent et l'or le brulent. Au lever du jour il redevient un homme. Celui d'un oeuf d'apparition reste un loup.
 */
public class LoupGarouEntity extends BeteFabuleuse {
	private static final int DEBOUT = 0, TRANSFORME = 1;
	private static final int GRIFFE_G = 0, GRIFFE_D = 1, HURLE = 2;

	/** Vrai si un bucheron se cache dessous : il redevient humain au matin. */
	private boolean maudit;
	private int metamorphose, hurleDans = 200, fige;

	public LoupGarouEntity(EntityType<? extends LoupGarouEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.2F;
		this.experienceValue = 30;
	}

	/** Le bucheron vient de se changer en loup : il se deploie et hurle avant d'attaquer. */
	void naitre(int robe) {
		setRobe(robe);
		this.maudit = true;
		this.metamorphose = 70;
		setEtat(TRANSFORME);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new Combat());
		this.goalSelector.addGoal(3, new WaterAvoidingRandomWalkingGoal(this, 0.8));
		this.goalSelector.addGoal(4, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
	}

	@Override
	protected boolean isMovementBlocked() {
		return getEtat() == TRANSFORME || super.isMovementBlocked();
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote())
			return;
		if (this.metamorphose > 0) {
			if (this.metamorphose == 45)
				this.playSound(SoundEvents.ENTITY_WOLF_HOWL, 4.0F, 0.6F);
			if (--this.metamorphose == 0)
				setEtat(DEBOUT);
			return;
		}
		if (this.hurleDans > 0)
			this.hurleDans--;
		if (this.fige > 0)
			this.fige--;
		LivingEntity cible = this.getAttackTarget();
		boolean court = cible != null && this.getDistanceSq(cible) > 16;
		if (this.isSprinting() != court)
			this.setSprinting(court);
		if (this.maudit && this.ticksExisted % 20 == 0 && !Fabuleux.pleineLune(this.world))
			redevenirHomme();
	}

	private void redevenirHomme() {
		int robe = getRobe();
		if (this.world instanceof ServerWorld)
			((ServerWorld) this.world).spawnParticle(ParticleTypes.POOF, this.getPosX(), this.getPosY() + 1.2, this.getPosZ(), 30, 0.5, 0.8, 0.5, 0.02);
		float vie = this.getHealth() / this.getMaxHealth();
		BucheronEntity homme = this.func_233656_b_(Fabuleux.bucheron, false);
		if (homme != null) {
			homme.setRobe(robe);
			homme.setHealth(Math.max(1, homme.getMaxHealth() * vie));
			homme.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 200, 1));
		}
	}

	/** L'argent (epee, lingot, piece...) et les armes en or lui font deux fois plus mal. */
	private static boolean leBrule(Item arme) {
		String nom = arme.getRegistryName() == null ? "" : arme.getRegistryName().getPath();
		return nom.contains("argent") && !nom.contains("feuille") || arme instanceof TieredItem && ((TieredItem) arme).getTier() == ItemTier.GOLD;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (this.metamorphose > 0 && source != DamageSource.OUT_OF_WORLD)
			amount *= 0.2F;
		Entity e = source.getImmediateSource();
		if (e instanceof LivingEntity && leBrule(((LivingEntity) e).getHeldItemMainhand().getItem())) {
			amount *= 2;
			if (this.world instanceof ServerWorld)
				((ServerWorld) this.world).spawnParticle(ParticleTypes.FLAME, this.getPosX(), this.getPosY() + 1.6, this.getPosZ(), 14, 0.4, 0.6, 0.4, 0.03);
		}
		return super.attackEntityFrom(source, amount);
	}

	@Override
	public boolean onLivingFall(float distance, float damageMultiplier) {
		return distance > 10 && super.onLivingFall(distance - 7, damageMultiplier);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putBoolean("Maudit", this.maudit);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.maudit = nbt.getBoolean("Maudit");
	}

	// ------------------------------------------------------------------ se battre
	private class Combat extends Goal {
		private int temps = -1, main, serie, attente, chemin, bond;

		Combat() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			return getEtat() == DEBOUT && proie(getAttackTarget());
		}

		@Override
		public void startExecuting() {
			this.temps = -1;
			this.serie = 0;
			this.attente = 0;
			this.chemin = 0;
			this.bond = 30;
		}

		@Override
		public void resetTask() {
			getNavigator().clearPath();
		}

		@Override
		public void tick() {
			LivingEntity c = getAttackTarget();
			if (c == null)
				return;
			getLookController().setLookPositionWithEntity(c, 30.0F, 30.0F);
			if (fige > 0) {
				getNavigator().clearPath();
				return;
			}
			double d = getDistanceSq(c), portee = 2.8 + c.getWidth() * 0.5;
			if (this.temps >= 0) {
				griffer(c, d);
				return;
			}
			if (this.bond > 0)
				this.bond--;
			if (this.attente > 0)
				this.attente--;
			if (hurleDans == 0 && d > 25) {
				hurler();
				return;
			}
			if (d < portee * portee && this.attente == 0) {
				this.temps = 0;
				this.main = 1 - this.main;
				lancer(this.main == 0 ? GRIFFE_G : GRIFFE_D);
				playSound(SoundEvents.ENTITY_WOLF_GROWL, 1.4F, 0.6F);
				getNavigator().clearPath();
				return;
			}
			if (this.bond == 0 && onGround && d > 16 && d < 81 && canEntityBeSeen(c)) {
				this.bond = 90;
				Vector3d v = c.getPositionVec().subtract(getPositionVec());
				double l = Math.max(0.1, Math.sqrt(v.x * v.x + v.z * v.z));
				setMotion(v.x / l * Math.min(1.1, l * 0.15), 0.42 + Math.max(0, Math.min(0.3, v.y * 0.1)), v.z / l * Math.min(1.1, l * 0.15));
				isAirBorne = true;
				playSound(SoundEvents.ENTITY_WOLF_GROWL, 1.6F, 0.5F);
			}
			if (--this.chemin <= 0) {
				this.chemin = 4 + getRNG().nextInt(4);
				getNavigator().tryMoveToEntityLiving(c, 1.3);
			}
		}

		/** Trois coups de suite, puis il souffle. */
		private void griffer(LivingEntity c, double d) {
			this.temps++;
			faceEntity(c, 30.0F, 30.0F);
			if (this.temps == 8 && d < 3.8 * 3.8 && proie(c) && canEntityBeSeen(c))
				attackEntityAsMob(c);
			if (this.temps >= 14) {
				this.temps = -1;
				this.serie = (this.serie + 1) % 3;
				this.attente = this.serie == 0 ? 24 : 2;
			}
		}

		private void hurler() {
			hurleDans = 500;
			fige = 45;
			lancer(HURLE);
			playSound(SoundEvents.ENTITY_WOLF_HOWL, 4.0F, 0.65F);
			addPotionEffect(new EffectInstance(Effects.SPEED, 200, 0));
			addPotionEffect(new EffectInstance(Effects.STRENGTH, 200, 0));
		}
	}

	// ------------------------------------------------------------------ sons et animations
	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_WOLF_GROWL;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_WOLF_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_WOLF_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.55F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	protected String mouvement(boolean avance) {
		if (getEtat() == TRANSFORME)
			return "transforme";
		return !avance ? "idle" : this.isSprinting() ? "course" : "walk";
	}

	@Override
	protected String[] actions() {
		return new String[]{"griffe_l", "griffe_r", "hurle"};
	}

	@Override
	protected int[] durees() {
		return new int[]{17, 17, 52};
	}

	@Override
	protected int dureeMort() {
		return 28;
	}
}
