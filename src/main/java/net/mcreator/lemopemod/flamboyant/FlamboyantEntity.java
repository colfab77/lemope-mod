package net.mcreator.lemopemod.flamboyant;

import net.minecraft.world.World;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.world.server.ServerWorld;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.outils.MeleeSur;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Le peuple des Flamboyants : une troupe de bal nomade d'oiseaux de feu (cardinal, coq-de-roche, oiseaux de paradis).
 * Ils n'attaquent jamais les premiers ; ils dansent quand rien ne se passe. Frapper l'un d'eux jette toute la troupe
 * autour (24 blocs) sur l'agresseur. 4 plumages par caste. Modeles faits par outils/flamboyants/fabriquer.py.
 */
public abstract class FlamboyantEntity extends RatTribuEntity {
	public static final int NB_PLUMAGES = 4;

	protected FlamboyantEntity(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 10;
	}

	@Override
	protected int nbVariantes() {
		return NB_PLUMAGES;
	}

	@Override
	protected boolean agressif() {
		return false;
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (e instanceof FlamboyantEntity && sauvage() && ((FlamboyantEntity) e).sauvage())
			return true;
		if (e instanceof RatTribuEntity && !(e instanceof FlamboyantEntity) && sauvage())
			return false;
		return super.memeCamp(e);
	}

	/** Toute la troupe accourt (et seulement elle). */
	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		List<FlamboyantEntity> autour = this.world.getEntitiesWithinAABB(FlamboyantEntity.class, this.getBoundingBox().grow(24, 8, 24),
				f -> f != this && f.sauvage() && f.getAttackTarget() == null);
		for (FlamboyantEntity f : autour)
			f.setAttackTarget(agresseur);
	}

	/** Au repos, ils dansent un moment sur trois (chacun a son rythme). */
	@Override
	protected String animRepos() {
		if (enCombat())
			return "idle";
		return ((this.ticksExisted / 160) + this.getEntityId()) % 3 == 0 ? "danse" : "idle";
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return this.rand.nextInt(3) == 0 ? SoundEvents.ENTITY_PARROT_AMBIENT : null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_PARROT_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PARROT_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.75F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
	}

	@Override
	public void setAttackTarget(@Nullable LivingEntity cible) {
		boolean nouveau = cible != null && cible != this.getAttackTarget();
		super.setAttackTarget(cible);
		if (nouveau && !this.world.isRemote && sauvage()) {
			this.world.setEntityState(this, ANIM_CRI);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_PARROT_IMITATE_BLAZE, SoundCategory.HOSTILE, 1.2F, 0.9F);
		}
	}

	static void braises(LivingEntity e, int n) {
		if (e.world instanceof ServerWorld)
			((ServerWorld) e.world).spawnParticle(ParticleTypes.FLAME, e.getPosX(), e.getPosYHeight(0.5), e.getPosZ(), n, 0.6, 0.6, 0.6, 0.04);
	}

	// ================================================================== castes
	/**
	 * Danseurs au corps a corps. « Tour » : la danseuse (eventails a lames) et la voltigeuse (rubans de feu) tournent sur
	 * elles-memes et touchent tout ce qui est autour ; la voltigeuse enflamme. « Estoc » : le duelliste se fend, et rate
	 * rarement (gros degats, recul). La Diva : son eventail d'or, et un coup sur trois, un cercle de flammes autour d'elle.
	 */
	public static class Danseur extends FlamboyantEntity {
		private final double portee;
		private final String anim;
		private int coups;

		Danseur(EntityType<? extends MonsterEntity> type, World world, double portee, String anim) {
			super(type, world);
			this.portee = portee;
			this.anim = anim;
		}

		@Override
		protected String animAttaque() {
			return this.anim;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new MeleeSur(this, 1.25, true) {
				@Override
				protected double getAttackReachSqr(LivingEntity cible) {
					return Danseur.this.portee * Danseur.this.portee + cible.getWidth();
				}
			});
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (!ok || this.world.isRemote)
				return ok;
			this.coups++;
			boolean diva = this.getType() == FlamboyantsTroupe.diva;
			if ("attack_tour".equals(this.anim) || (diva && this.coups % 3 == 0)) {
				float degats = (float) this.getAttributeValue(net.minecraft.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * 0.6F;
				double r = diva ? 4.5 : 3.0;
				for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(r, 1, r),
						e -> e != cible && e != this && !memeCamp(e) && e.isAlive()))
					if (e == this.getAttackTarget() || e instanceof MonsterEntity || e instanceof PlayerEntity) {
						e.attackEntityFrom(DamageSource.causeMobDamage(this), degats);
						if (diva || this.getType() == FlamboyantsTroupe.voltigeuse)
							e.setFire(3);
					}
				if (diva || this.getType() == FlamboyantsTroupe.voltigeuse) {
					if (cible instanceof LivingEntity)
						cible.setFire(3);
					braises(this, diva ? 40 : 16);
					this.world.playSound(null, this.getPosition(), SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.HOSTILE, 1F, 1.2F);
				}
			}
			if ("attack_estoc".equals(this.anim) && cible instanceof LivingEntity)
				((LivingEntity) cible).applyKnockback(0.6F, this.getPosX() - cible.getPosX(), this.getPosZ() - cible.getPosZ());
			return ok;
		}
	}

	/** Menestrel aux Six Brins : sa musique donne force et vitesse a la troupe, et une dissonance qui etourdit l'ennemi. */
	public static class Musicien extends FlamboyantEntity implements IRangedAttackMob {
		Musicien(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 60, 16F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			this.world.setEntityState(this, ANIM_SORT);
			cible.addPotionEffect(new EffectInstance(Effects.NAUSEA, 120, 0));
			cible.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 120, 0));
			cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 3.0F);
			for (FlamboyantEntity f : this.world.getEntitiesWithinAABB(FlamboyantEntity.class, this.getBoundingBox().grow(16, 6, 16), f -> f.memeCamp(this))) {
				f.addPotionEffect(new EffectInstance(Effects.SPEED, 140, 0));
				f.addPotionEffect(new EffectInstance(Effects.STRENGTH, 140, 0));
			}
			if (this.world instanceof ServerWorld)
				((ServerWorld) this.world).spawnParticle(ParticleTypes.NOTE, this.getPosX(), this.getPosYHeight(1.0), this.getPosZ(), 12, 1.2, 0.6, 1.2, 1.0);
			this.world.playSound(null, this.getPosition(), SoundEvents.BLOCK_NOTE_BLOCK_GUITAR, SoundCategory.HOSTILE, 1.4F, 0.8F + this.rand.nextFloat() * 0.6F);
		}
	}

	/** Charmeuse Masquee : petales de braise (boules de feu), et son charme ralentit et aveugle un instant. */
	public static class Charmeuse extends FlamboyantEntity implements IRangedAttackMob {
		Charmeuse(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 0.9, 40, 18F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			this.world.setEntityState(this, ANIM_SORT);
			double dx = cible.getPosX() - this.getPosX(), dy = cible.getPosYHeight(0.5) - this.getPosYHeight(0.7), dz = cible.getPosZ() - this.getPosZ();
			for (int i = 0; i < 2; i++) {
				SmallFireballEntity b = new SmallFireballEntity(this.world, this, dx + this.rand.nextGaussian() * 0.5, dy, dz + this.rand.nextGaussian() * 0.5);
				b.setPosition(b.getPosX(), this.getPosYHeight(0.7), b.getPosZ());
				this.world.addEntity(b);
			}
			if (this.rand.nextInt(3) == 0) {
				cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 80, 2));
				cible.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 30, 0));
				if (this.world instanceof ServerWorld)
					((ServerWorld) this.world).spawnParticle(ParticleTypes.HEART, cible.getPosX(), cible.getPosYHeight(1.0), cible.getPosZ(), 5, 0.4, 0.3, 0.4, 0.1);
			}
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.HOSTILE, 1F, 1.3F);
		}
	}
}
