package net.mcreator.lemopemod.panda;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.dragon.DragonTouches;

import javax.annotation.Nullable;

/**
 * Le tigre aux ailes de feu : le plus rare des tigres des pandas. Au sol il court comme le tigre blanc ; monte par son maitre,
 * Espace le fait decoller et il vole ou regarde le cavalier. Il crache un souffle de feu (touche R, ou de lui-meme contre sa cible).
 */
public class TigreFeu extends TigreBlanc {
	private static final DataParameter<Boolean> VOL = EntityDataManager.createKey(TigreFeu.class, DataSerializers.BOOLEAN);
	private static final int DUREE_SOUFFLE = 18, DEBUT_SOUFFLE = 7, ATTENTE_SOUFFLE = 80;
	private static final double PORTEE_SOUFFLE = 9;
	/** Cote cavalier : il vole (Espace), jusqu'a ce qu'il se repose. */
	private boolean vole;
	private int enLAir, souffle, prochainSouffle;

	public TigreFeu(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 40;
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(VOL, false);
	}

	@Override
	protected String nomEspece() {
		return "tigre aux ailes de feu";
	}

	@Override
	public String nomFamilier() {
		return "Ton tigre aux ailes de feu";
	}

	@Override
	protected String conseilApprivoise() {
		return "Selle pour le monter. Espace = voler, Ctrl = descendre, R = souffle de feu.";
	}

	@Override
	protected int difficulte() {
		return 15;
	}

	// ------------------------------------------------------------------ vol
	@Override
	protected boolean estEnVol() {
		return this.dataManager.get(VOL);
	}

	@Override
	protected String animVol() {
		return this.getMotion().y < -0.06 ? "plane" : "vol";
	}

	@Override
	public boolean onLivingFall(float distance, float multiplier) {
		return false;
	}

	@Override
	protected void updateFallState(double y, boolean onGround, BlockState state, BlockPos pos) {
	}

	/** Au sol, il marche et court comme le tigre blanc. En vol il va ou regarde le cavalier ; Espace monte, Ctrl descend. */
	@Override
	public void travel(Vector3d mouvement) {
		if (!this.isAlive() || !this.isBeingRidden() || !this.canBeSteered()) {
			this.vole = false;
			this.setNoGravity(false);
			super.travel(mouvement);
			return;
		}
		boolean dirige = this.world.isRemote && this.canPassengerSteer();
		boolean monter = dirige && DragonTouches.monter();
		if (monter)
			this.vole = true;
		else if (this.onGround || this.isInWater())
			this.vole = false;
		if (!dirige || !this.vole) {
			if (dirige)
				this.setNoGravity(false);
			super.travel(mouvement);
			return;
		}
		LivingEntity c = (LivingEntity) this.getControllingPassenger();
		this.rotationYaw = c.rotationYaw;
		this.prevRotationYaw = this.rotationYaw;
		this.rotationPitch = c.rotationPitch * 0.5F;
		this.setRotation(this.rotationYaw, this.rotationPitch);
		this.renderYawOffset = this.rotationYaw;
		this.rotationYawHead = this.rotationYaw;
		this.setNoGravity(true);
		this.fallDistance = 0;
		float avant = c.moveForward < 0 ? c.moveForward * 0.4F : c.moveForward, cote = c.moveStrafing * 0.5F;
		double vitesse = c.isSprinting() ? 1.2 : 0.85;
		double vy = monter ? 0.5 : DragonTouches.descendre() ? -0.55 : avant > 0 ? c.getLookVec().y * vitesse * avant : -0.03;
		float r = this.rotationYaw * ((float) Math.PI / 180F);
		double fx = -MathHelper.sin(r), fz = MathHelper.cos(r);
		Vector3d m = this.getMotion();
		this.setMotion(m.x * 0.65 + (fx * avant + fz * cote) * vitesse * 0.35, m.y * 0.5 + vy * 0.5, m.z * 0.65 + (fz * avant - fx * cote) * vitesse * 0.35);
		this.move(MoverType.SELF, this.getMotion());
	}

	// ------------------------------------------------------------------ souffle de feu
	/** Lance le souffle s'il a repris haleine. */
	public void souffler() {
		if (this.world.isRemote || !this.isAlive() || this.ticksExisted < this.prochainSouffle)
			return;
		this.prochainSouffle = this.ticksExisted + ATTENTE_SOUFFLE;
		this.souffle = DEBUT_SOUFFLE + DUREE_SOUFFLE;
		this.world.setEntityState(this, ANIM_SORT);
	}

	@Override
	protected int dureeSpeciale(byte id) {
		return id == ANIM_SORT ? 28 : super.dureeSpeciale(id);
	}

	/** Sa cible, ou celle de son cavalier. */
	@Nullable
	private LivingEntity cible() {
		Entity c = this.getControllingPassenger();
		LivingEntity t = c instanceof MobEntity ? ((MobEntity) c).getAttackTarget() : null;
		return t != null ? t : this.getAttackTarget();
	}

	/** Il epargne son camp, ses cavaliers et les familiers de son maitre ; sans joueur sur le dos, il ne vise que sa cible et ce qui l'attaque. */
	private boolean aBruler(LivingEntity l) {
		if (l == this || !l.isAlive() || this.isPassenger(l) || memeCamp(l) || l.isSpectator())
			return false;
		if (!(this.getControllingPassenger() instanceof PlayerEntity))
			return l == cible() || l instanceof MobEntity && (((MobEntity) l).getAttackTarget() == this || this.isPassenger(((MobEntity) l).getAttackTarget()));
		return !(l instanceof TameableEntity && this.getMaitre() != null && ((TameableEntity) l).isOwner(this.getMaitre()));
	}

	private void cracher(ServerWorld sw) {
		Entity cavalier = this.getControllingPassenger();
		float r = this.renderYawOffset * ((float) Math.PI / 180F);
		Vector3d gueule = this.getPositionVec().add(-MathHelper.sin(r) * 2.9, 2.7, MathHelper.cos(r) * 2.9);
		LivingEntity c = cible();
		Vector3d dir = cavalier instanceof PlayerEntity ? cavalier.getLookVec()
				: c != null ? c.getPositionVec().add(0, c.getHeight() * 0.5, 0).subtract(gueule).normalize() : this.getLookVec();
		for (int i = 0; i < 9; i++) {
			double k = 0.35 + this.rand.nextDouble() * 0.35;
			sw.spawnParticle(this.rand.nextInt(7) == 0 ? ParticleTypes.LAVA : ParticleTypes.FLAME, gueule.x, gueule.y, gueule.z, 0, dir.x + this.rand.nextGaussian() * 0.12,
					dir.y + this.rand.nextGaussian() * 0.12, dir.z + this.rand.nextGaussian() * 0.12, k);
		}
		if (this.souffle % 6 != 0)
			return;
		for (LivingEntity l : sw.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(gueule, gueule).grow(PORTEE_SOUFFLE), this::aBruler)) {
			Vector3d v = l.getPositionVec().add(0, l.getHeight() * 0.5, 0).subtract(gueule);
			double d = v.length();
			if (d > PORTEE_SOUFFLE + l.getWidth() / 2 || d > 1.5 && v.dotProduct(dir) / d < 0.82 || !this.canEntityBeSeen(l))
				continue;
			l.hurtResistantTime = 0;
			if (l.attackEntityFrom(DamageSource.causeMobDamage(this), 4.0F))
				l.setFire(5);
		}
	}

	@Override
	public void livingTick() {
		super.livingTick();
		// sans pilote, ses ailes ralentissent sa chute
		Vector3d m = this.getMotion();
		if (!this.isBeingRidden() && !this.onGround && m.y < -0.08)
			this.setMotion(m.x, m.y * 0.7, m.z);
		if (!(this.world instanceof ServerWorld))
			return;
		this.enLAir = this.onGround || this.isInWater() ? 0 : this.enLAir + 1;
		this.dataManager.set(VOL, this.enLAir > 7);
		if (!this.isAlive())
			return;
		Entity cavalier = this.getControllingPassenger();
		if (this.ticksExisted % 40 == 0 && cavalier instanceof LivingEntity)
			((LivingEntity) cavalier).addPotionEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 100, 0, true, false));
		if (this.souffle > 0) {
			if (this.souffle == DUREE_SOUFFLE)
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.NEUTRAL, 1.4F, 0.6F);
			if (this.souffle <= DUREE_SOUFFLE)
				cracher((ServerWorld) this.world);
			this.souffle--;
			return;
		}
		// de lui-meme : a bonne distance, et pas pendant qu'il rugit
		LivingEntity c = cavalier instanceof PlayerEntity ? null : cible();
		if (c != null && c.isAlive() && this.ticksExisted % 10 == 0 && this.ticksExisted > this.prochainRugissement - 225 && c.getDistanceSq(this) < 8 * 8
				&& this.canEntityBeSeen(c))
			souffler();
	}

	/** Les ailes debordent largement de sa boite. */
	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(6, 4, 6);
	}
}
