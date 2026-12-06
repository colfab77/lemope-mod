package net.mcreator.lemopemod.nain;

import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.entity.projectile.EvokerFangsEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.outils.MeleeSur;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Base du peuple des nains (clan de Forge-Noire). Fiers et rancuniers, mais pas belliqueux : ils ne lancent jamais le combat.
 * Celui qui frappe l'un d'eux a tout le clan autour (20 blocs) contre lui. Leur magie est celle de la terre :
 * le runiste et le Thane font jaillir des crocs de pierre du sol. 4 pelages par rang. Modeles : outils/nains/fabriquer.py.
 */
public abstract class NainEntity extends RatTribuEntity {
	public static final int NB_PELAGES = 4;

	protected NainEntity(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 10;
	}

	@Override
	protected int nbVariantes() {
		return NB_PELAGES;
	}

	@Override
	protected boolean agressif() {
		return false;
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (e instanceof NainEntity && sauvage() && ((NainEntity) e).sauvage())
			return true;
		if (e instanceof RatTribuEntity && !(e instanceof NainEntity) && sauvage())
			return false;
		return super.memeCamp(e);
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		List<NainEntity> autour = this.world.getEntitiesWithinAABB(NainEntity.class, this.getBoundingBox().grow(20, 8, 20),
				n -> n != this && n.sauvage() && n.getAttackTarget() == null);
		for (NainEntity n : autour)
			n.setAttackTarget(agresseur);
	}

	@Override
	protected String animAttaque() {
		return "attack";
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return this.rand.nextInt(3) == 0 ? SoundEvents.ENTITY_VINDICATOR_AMBIENT : null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_VINDICATOR_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_VINDICATOR_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.6F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.06F;
	}

	/** Cri de guerre quand il prend une cible. */
	@Override
	public void setAttackTarget(@Nullable LivingEntity cible) {
		boolean nouveau = cible != null && cible != this.getAttackTarget();
		super.setAttackTarget(cible);
		if (nouveau && !this.world.isRemote && sauvage() && this.rand.nextInt(2) == 0) {
			this.world.setEntityState(this, ANIM_CRI);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_VINDICATOR_CELEBRATE, SoundCategory.HOSTILE, 1.3F, 0.55F);
		}
	}

	@Override
	protected int dureeSpeciale(byte id) {
		return id == ANIM_TIR ? 26 : id == ANIM_SORT ? 30 : super.dureeSpeciale(id);
	}

	// ================================================================== magie de terre
	/** Crocs de pierre qui jaillissent du sol, en ligne du lanceur vers la cible (et autour d'elle). */
	static void crocsDePierre(LivingEntity lanceur, LivingEntity cible, int nb, boolean cercle) {
		double dx = cible.getPosX() - lanceur.getPosX(), dz = cible.getPosZ() - lanceur.getPosZ();
		float yaw = (float) MathHelper.atan2(dz, dx);
		double y = Math.min(cible.getPosY(), lanceur.getPosY());
		for (int i = 0; i < nb; i++) {
			double d = 1.25 * (i + 1);
			lanceur.world.addEntity(new EvokerFangsEntity(lanceur.world, lanceur.getPosX() + MathHelper.cos(yaw) * d, y,
					lanceur.getPosZ() + MathHelper.sin(yaw) * d, yaw, i, lanceur));
		}
		if (cercle)
			for (int i = 0; i < 5; i++) {
				float a = yaw + i * (float) Math.PI * 0.4F;
				lanceur.world.addEntity(new EvokerFangsEntity(lanceur.world, cible.getPosX() + MathHelper.cos(a) * 1.5, cible.getPosY(),
						cible.getPosZ() + MathHelper.sin(a) * 1.5, a, 6, lanceur));
			}
		if (lanceur.world instanceof ServerWorld)
			((ServerWorld) lanceur.world).spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.STONE.getDefaultState()), lanceur.getPosX(),
					lanceur.getPosY() + 0.1, lanceur.getPosZ(), 40, 0.8, 0.1, 0.8, 0.1);
		lanceur.world.playSound(null, lanceur.getPosition(), SoundEvents.BLOCK_STONE_BREAK, SoundCategory.HOSTILE, 1.6F, 0.5F);
	}

	static class Frapper extends MeleeSur {
		private final Guerrier g;

		Frapper(Guerrier g, double vitesse) {
			super(g, vitesse, true);
			this.g = g;
		}

		@Override
		protected double getAttackReachSqr(LivingEntity cible) {
			return this.g.portee * this.g.portee + cible.getWidth();
		}
	}

	/** Corps a corps : fouisseur (pioche), gardien (marteau), Thane (grande hache : un coup sur trois fait jaillir la pierre). */
	public static class Guerrier extends NainEntity {
		final double portee;
		private final int terre;
		private int coups;

		Guerrier(EntityType<? extends MonsterEntity> type, World world, double portee, int terre) {
			super(type, world);
			this.portee = portee;
			this.terre = terre;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.2));
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok && this.terre > 0 && cible instanceof LivingEntity && ++this.coups % this.terre == 0)
				crocsDePierre(this, (LivingEntity) cible, 4, true);
			return ok;
		}
	}

	/** Brasseur de guerre : se bat au maillet ; au combat, il boit et fait boire : force et resistance au clan autour. */
	public static class Brasseur extends Guerrier {
		private int prochain = 60;

		Brasseur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 2.3, 0);
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || !sauvage() || this.getAttackTarget() == null || --this.prochain > 0)
				return;
			this.prochain = 300;
			this.world.setEntityState(this, ANIM_CRI);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.HOSTILE, 1.6F, 0.7F);
			this.heal(6.0F);
			for (NainEntity n : this.world.getEntitiesWithinAABB(NainEntity.class, this.getBoundingBox().grow(12, 5, 12), n -> n.memeCamp(this))) {
				n.addPotionEffect(new EffectInstance(Effects.STRENGTH, 200, 0));
				n.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 200, 0));
			}
			LivingEntity cible = this.getAttackTarget();
			if (cible.getDistanceSq(this) < 36)
				cible.addPotionEffect(new EffectInstance(Effects.NAUSEA, 140, 0));
		}
	}

	/** Arbaletrier des remparts : carreaux lourds qui repoussent ; le carreau part a 0,5 s de l'animation « tir ». */
	public static class Arbaletrier extends NainEntity implements IRangedAttackMob {
		private LivingEntity visee;
		private int tirDans;

		Arbaletrier(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 40, 24F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			this.world.setEntityState(this, ANIM_TIR);
			this.visee = cible;
			this.tirDans = 10;
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || this.tirDans <= 0 || --this.tirDans > 0)
				return;
			LivingEntity cible = this.visee;
			this.visee = null;
			if (cible == null || !cible.isAlive() || !this.isAlive())
				return;
			ArrowEntity a = new ArrowEntity(this.world, this);
			a.setDamage(6.5);
			a.setKnockbackStrength(1);
			a.pickupStatus = AbstractArrowEntity.PickupStatus.DISALLOWED;
			double dx = cible.getPosX() - this.getPosX(), dz = cible.getPosZ() - this.getPosZ();
			double dy = cible.getPosYHeight(0.4) - a.getPosY();
			double d = MathHelper.sqrt(dx * dx + dz * dz);
			a.shoot(dx, dy + d * 0.12, dz, 2.6F, 2.0F);
			this.world.addEntity(a);
			this.world.playSound(null, this.getPosition(), SoundEvents.ITEM_CROSSBOW_SHOOT, SoundCategory.HOSTILE, 1.2F, 0.8F);
		}
	}

	/** Runiste de la terre : abat son baton, des crocs de pierre jaillissent sous la cible ; la pierre protege le clan (resistance). */
	public static class Runiste extends NainEntity implements IRangedAttackMob {
		private LivingEntity visee;
		private int frappeDans;

		Runiste(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 0.9, 60, 14F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			this.world.setEntityState(this, ANIM_SORT);
			this.visee = cible;
			this.frappeDans = 14;
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || this.frappeDans <= 0 || --this.frappeDans > 0)
				return;
			LivingEntity cible = this.visee;
			this.visee = null;
			if (cible == null || !cible.isAlive() || !this.isAlive())
				return;
			crocsDePierre(this, cible, 0, true);
			cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 80, 1));
			for (NainEntity n : this.world.getEntitiesWithinAABB(NainEntity.class, this.getBoundingBox().grow(10, 4, 10), n -> n.memeCamp(this)))
				n.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 120, 0));
		}
	}
}
