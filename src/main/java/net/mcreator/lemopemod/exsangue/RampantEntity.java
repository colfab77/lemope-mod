package net.mcreator.lemopemod.exsangue;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;

import net.mcreator.lemopemod.LemopeBossMMO;

/**
 * Le Rampant : une goule aveugle qui chasse a la chaleur, en petite meute.
 * Il sent sa proie a travers les murs, mais la perd des qu'elle est dans l'eau. Affame (outre noire), il est tres rapide ;
 * apres trois morsures il est repu (outre rouge) : il se soigne et devient lent pendant une minute. Le soleil le brule.
 */
public class RampantEntity extends ExsangueEntity {
	private static final DataParameter<Boolean> REPU = EntityDataManager.createKey(RampantEntity.class, DataSerializers.BOOLEAN);
	private static final double VITE = 0.35, LENT = 0.23, FLAIR = 18;
	private int gorgees, digere, bond, recharge;

	public RampantEntity(EntityType<? extends RampantEntity> type, World world) {
		super(type, world, 10);
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(REPU, false);
	}

	public boolean repu() {
		return this.dataManager.get(REPU);
	}

	private void setRepu(boolean repu) {
		this.dataManager.set(REPU, repu);
		this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(repu ? LENT : VITE);
	}

	@Override
	protected double portee() {
		return 2.4;
	}

	@Override
	protected boolean chasseALaVue() {
		return false;
	}

	private boolean senti(LivingEntity c) {
		return proie(c) && !c.isInWater();
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive())
			return;
		LivingEntity cible = this.getAttackTarget();
		if (this.ticksExisted % 10 == 0) {
			if (cible != null && (!senti(cible) || this.getDistanceSq(cible) > 32 * 32)) {
				this.setAttackTarget(null);
				this.getNavigator().clearPath();
				cible = null;
			}
			if (cible == null) {
				PlayerEntity p = this.world.getClosestPlayer(this.getPosX(), this.getPosY(), this.getPosZ(), FLAIR, e -> senti((LivingEntity) e));
				if (p != null)
					this.setAttackTarget(p);
			}
		}
		if (this.digere > 0 && --this.digere == 0) {
			this.gorgees = 0;
			setRepu(false);
		}
		if (this.ticksExisted % 20 == 0 && auSoleil()) {
			this.attackEntityFrom(DamageSource.MAGIC, 2F);
			((net.minecraft.world.server.ServerWorld) this.world).spawnParticle(ParticleTypes.LARGE_SMOKE, this.getPosX(), this.getPosYHeight(0.8), this.getPosZ(), 8, 0.5, 0.3, 0.5, 0.02);
		}
		bondir(cible);
	}

	/** Affame, il se tapit une demi-seconde puis saute sur sa proie. */
	private void bondir(LivingEntity cible) {
		if (this.recharge > 0)
			this.recharge--;
		if (this.bond == 0) {
			if (this.recharge > 0 || repu() || cible == null || !this.onGround || !this.canEntityBeSeen(cible))
				return;
			double d = this.getDistance(cible);
			if (d < 4 || d > 9)
				return;
			this.bond = 1;
			this.leve = 12;
			this.getNavigator().clearPath();
			LemopeBossMMO.jouer(this, "leap");
			this.playSound(SoundEvents.ENTITY_SPIDER_HURT, 1.4F, 0.5F);
			return;
		}
		this.bond++;
		if (this.bond == 11 && cible != null) {
			this.faceEntity(cible, 180, 60);
			Vector3d v = new Vector3d(cible.getPosX() - this.getPosX(), 0, cible.getPosZ() - this.getPosZ());
			double d = v.length();
			v = v.normalize().scale(Math.min(1.1, 0.25 + d * 0.11));
			this.setMotion(v.x, 0.42, v.z);
			this.isAirBorne = true;
		}
		if (this.bond > 12 && cible != null && this.getBoundingBox().grow(0.5).intersects(cible.getBoundingBox())) {
			this.attackEntityAsMob(cible);
			this.bond = 40;
		}
		if (this.bond >= 30) {
			this.bond = 0;
			this.recharge = 90 + this.rand.nextInt(50);
		}
	}

	@Override
	public void boire(LivingEntity victime, float soin) {
		super.boire(victime, soin);
		if (!repu() && ++this.gorgees >= 3) {
			setRepu(true);
			this.digere = 1200;
			this.heal(12F);
			this.playSound(SoundEvents.ENTITY_GENERIC_DRINK, 1.6F, 0.5F);
		}
	}

	@Override
	public int getMaxSpawnedInChunk() {
		return 3;
	}

	@Override
	protected int dureeMort() {
		return 45;
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Digere", this.digere);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.digere = nbt.getInt("Digere");
		setRepu(this.digere > 0);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_FOX_SNIFF;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_HOGLIN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_ZOGLIN_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.6F + this.rand.nextFloat() * 0.15F;
	}
}
