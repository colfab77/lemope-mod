package net.mcreator.lemopemod.porcin;

import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.outils.MeleeSur;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Le clan porcin : hommes-sangliers du grand froid, poilus et couverts de fourrures.
 * Territoriaux : ils chargent ceux qui s'approchent trop de leur campement (portee de poursuite courte).
 * Celui qui frappe l'un des leurs a tout le clan autour contre lui (et leurs betes : sangliers, mastodontes).
 * 4 pelages (brun, gris, roux, suie) x 2 configurations par troupe (tirees au sort, gardees dans « Marques »).
 * Modeles faits par outils/porcins/fabriquer.py.
 */
public abstract class PorcinEntity extends RatTribuEntity {
	public static final int NB_PELAGES = 4;

	protected PorcinEntity(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 10;
		this.stepHeight = 1.0F;
	}

	@Override
	protected int nbVariantes() {
		return NB_PELAGES;
	}

	/** Deux configurations par troupe (casque ou capuche, harpon ou javelots...). */
	@Override
	protected int marquesAuHasard() {
		return this.rand.nextInt(2);
	}

	public int getConfig() {
		return getMarques() & 1;
	}

	@Override
	protected boolean agressif() {
		return true;
	}

	/** Le clan et ses betes sauvages font camp commun ; les autres peuples (rats, fennecs, felins) non. */
	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (e instanceof RatTribuEntity && sauvage() && ((RatTribuEntity) e).sauvage())
			return e instanceof PorcinEntity || PorcinBetes.estDuClan(e);
		return super.memeCamp(e);
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		List<RatTribuEntity> autour = this.world.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(20, 8, 20),
				f -> f != this && f.sauvage() && (f instanceof PorcinEntity || PorcinBetes.estDuClan(f)) && f.getAttackTarget() == null);
		for (RatTribuEntity f : autour)
			f.setAttackTarget(agresseur);
	}

	// ------------------------------------------------------------------ sons de sanglier
	@Override
	protected SoundEvent getAmbientSound() {
		return this.getAttackTarget() != null ? SoundEvents.ENTITY_HOGLIN_ANGRY : SoundEvents.ENTITY_HOGLIN_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_HOGLIN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_HOGLIN_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.7F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.08F;
	}

	/** Cri de guerre quand il prend une cible. */
	@Override
	public void setAttackTarget(@Nullable LivingEntity cible) {
		boolean nouveau = cible != null && cible != this.getAttackTarget();
		super.setAttackTarget(cible);
		if (nouveau && !this.world.isRemote && sauvage() && this.rand.nextInt(2) == 0) {
			this.world.setEntityState(this, ANIM_CRI);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_HOGLIN_ANGRY, SoundCategory.HOSTILE, 1.5F, 0.6F);
		}
	}

	// ================================================================== outils de combat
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

	/** Onde de choc autour d'un point : degats et projection (masse du general, tranchoir du chef). */
	static void onde(LivingEntity source, double rayon, float degats, double force) {
		if (source.world instanceof ServerWorld)
			((ServerWorld) source.world).spawnParticle(ParticleTypes.CLOUD, source.getPosX(), source.getPosY() + 0.2, source.getPosZ(), 30, rayon * 0.5, 0.1,
					rayon * 0.5, 0.05);
		source.world.playSound(null, source.getPosition(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE, 0.8F, 0.6F);
		for (LivingEntity l : source.world.getEntitiesWithinAABB(LivingEntity.class, source.getBoundingBox().grow(rayon, 1.5, rayon),
				l -> l != source && !(source instanceof RatTribuEntity && ((RatTribuEntity) source).memeCamp(l))
						&& !(l instanceof PlayerEntity && ((PlayerEntity) l).isCreative()))) {
			l.attackEntityFrom(DamageSource.causeMobDamage(source), degats);
			Vector3d d = l.getPositionVec().subtract(source.getPositionVec());
			double n = Math.max(0.3, Math.sqrt(d.x * d.x + d.z * d.z));
			l.addVelocity(d.x / n * force, 0.35 + force * 0.2, d.z / n * force);
			l.velocityChanged = true;
		}
	}

	/** Corps a corps : fendeur, general, chef (et le sonneur entre deux sonneries). */
	public static class Guerrier extends PorcinEntity {
		final double portee;
		private final String anim;
		/** Coup de zone tous les N coups (0 = jamais). */
		private final int zone;
		private int coups;

		Guerrier(EntityType<? extends MonsterEntity> type, World world, double portee, String anim, int zone) {
			super(type, world);
			this.portee = portee;
			this.anim = anim;
			this.zone = zone;
		}

		@Override
		protected String animAttaque() {
			return this.anim;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.15));
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok && this.zone > 0 && ++this.coups % this.zone == 0)
				onde(this, 3.5, (float) this.getAttributeValue(net.minecraft.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * 0.6F, 0.9);
			return ok;
		}
	}

	/** Harponneur : harpons barbeles (config 1) ou volees de javelots (config 2) qui ralentissent. */
	public static class Lanceur extends PorcinEntity implements IRangedAttackMob {
		Lanceur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 40, 20F));
		}

		/** Le projectile part quand le bras se detend dans l'animation « tir » (0,5 s apres le debut). */
		private static final int DETENTE = 10;
		private LivingEntity viseeLancer;
		private int lancerDans;

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			this.world.setEntityState(this, ANIM_TIR);
			this.viseeLancer = cible;
			this.lancerDans = DETENTE;
		}

		@Override
		protected int dureeSpeciale(byte id) {
			return id == ANIM_TIR ? 28 : super.dureeSpeciale(id);
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || this.lancerDans <= 0 || --this.lancerDans > 0)
				return;
			LivingEntity cible = this.viseeLancer;
			this.viseeLancer = null;
			if (cible != null && cible.isAlive() && this.isAlive())
				lancer(cible);
		}

		private void lancer(LivingEntity cible) {
			int n = getConfig() == 0 ? 1 : 3;
			for (int i = 0; i < n; i++) {
				ArrowEntity a = new ArrowEntity(this.world, this);
				a.addEffect(new EffectInstance(Effects.SLOWNESS, 80, getConfig() == 0 ? 2 : 0));
				a.setDamage(getConfig() == 0 ? 7.0 : 3.5);
				a.setKnockbackStrength(getConfig() == 0 ? 1 : 0);
				a.pickupStatus = AbstractArrowEntity.PickupStatus.DISALLOWED;
				double dx = cible.getPosX() - this.getPosX(), dz = cible.getPosZ() - this.getPosZ();
				double dy = cible.getPosYHeight(0.33) - a.getPosY();
				double d = MathHelper.sqrt(dx * dx + dz * dz);
				a.shoot(dx, dy + d * 0.2, dz, 1.6F, n == 1 ? 3.0F : 9.0F);
				this.world.addEntity(a);
			}
			this.world.playSound(null, this.getPosition(), SoundEvents.ITEM_TRIDENT_THROW, SoundCategory.HOSTILE, 1F, 0.8F);
		}
	}

	/** Groin-Sorcier du givre : eclats de glace (degats + lenteur), et il soigne les siens. */
	public static class Chaman extends PorcinEntity implements IRangedAttackMob {
		Chaman(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 0.9, 50, 18F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			this.world.setEntityState(this, ANIM_SORT);
			cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 2));
			cible.addPotionEffect(new EffectInstance(Effects.MINING_FATIGUE, 100, 0));
			cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 5.0F);
			if (this.world instanceof ServerWorld)
				((ServerWorld) this.world).spawnParticle(ParticleTypes.ITEM_SNOWBALL, cible.getPosX(), cible.getPosYHeight(0.5), cible.getPosZ(), 24, 0.4, 0.6, 0.4,
						0.1);
			for (PorcinEntity f : this.world.getEntitiesWithinAABB(PorcinEntity.class, this.getBoundingBox().grow(10, 4, 10), f -> f.memeCamp(this)))
				f.heal(3.0F);
			this.world.playSound(null, this.getPosition(), SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.HOSTILE, 1F, 0.7F);
		}
	}

	/** Sonneur de cor : au combat, il sonne le grand cor (ou bat le tambour) : force et vitesse pour tout le clan autour. */
	public static class Sonneur extends Guerrier {
		private int prochain;

		Sonneur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 2.6, "attack", 0);
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || !sauvage() || this.getAttackTarget() == null || --this.prochain > 0)
				return;
			this.prochain = 240;
			this.world.setEntityState(this, ANIM_CRI);
			this.world.playSound(null, this.getPosition(), getConfig() == 0 ? SoundEvents.EVENT_RAID_HORN : SoundEvents.ENTITY_RAVAGER_ROAR,
					SoundCategory.HOSTILE, getConfig() == 0 ? 2.5F : 1.6F, getConfig() == 0 ? 0.8F : 0.5F);
			for (RatTribuEntity f : this.world.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(16, 6, 16), f -> f.memeCamp(this))) {
				f.addPotionEffect(new EffectInstance(Effects.STRENGTH, 200, 0));
				f.addPotionEffect(new EffectInstance(Effects.SPEED, 200, 0));
			}
		}
	}
}
