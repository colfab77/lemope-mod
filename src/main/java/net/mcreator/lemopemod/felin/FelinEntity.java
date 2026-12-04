package net.mcreator.lemopemod.felin;

import net.minecraft.world.World;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.MathHelper;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.entity.projectile.SmallFireballEntity;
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
 * Base des deux cours felines rivales : la Cour d'Onyx (felins noirs) et la Cour d'Albatre (felins blancs).
 * Ni gentils ni mechants : ils ne s'en prennent a personne de leur propre chef (guerre froide).
 * Celui qui frappe l'un des leurs a toute la cour autour contre lui (mais pas la cour rivale, ni les autres peuples).
 * 4 pelages par rang. Modeles faits par outils/felins/fabriquer.py.
 */
public abstract class FelinEntity extends RatTribuEntity {
	public static final int NB_PELAGES = 4;
	public static final String ONYX = "onyx", ALBATRE = "albatre";

	private final String cour;

	protected FelinEntity(EntityType<? extends MonsterEntity> type, World world, String cour) {
		super(type, world);
		this.cour = cour;
		this.experienceValue = 10;
	}

	public String getCour() {
		return this.cour;
	}

	@Override
	protected int nbVariantes() {
		return NB_PELAGES;
	}

	/** Guerre froide : ils ne lancent jamais le combat. */
	@Override
	protected boolean agressif() {
		return false;
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (e instanceof FelinEntity && sauvage() && ((FelinEntity) e).sauvage())
			return this.cour.equals(((FelinEntity) e).cour);
		if (e instanceof RatTribuEntity && !(e instanceof FelinEntity) && sauvage())
			return false;
		return super.memeCamp(e);
	}

	/** Seuls ceux de la meme cour accourent. */
	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		List<FelinEntity> autour = this.world.getEntitiesWithinAABB(FelinEntity.class, this.getBoundingBox().grow(20, 8, 20),
				f -> f != this && f.sauvage() && f.cour.equals(this.cour) && f.getAttackTarget() == null);
		for (FelinEntity f : autour)
			f.setAttackTarget(agresseur);
	}

	@Override
	protected String animAttaque() {
		return "attack";
	}

	// ------------------------------------------------------------------ sons de grand felin
	@Override
	protected SoundEvent getAmbientSound() {
		return this.rand.nextInt(4) == 0 ? SoundEvents.ENTITY_CAT_PURR : null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_CAT_HISS;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_POLAR_BEAR_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.55F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.08F;
	}

	@Override
	public void setAttackTarget(@Nullable LivingEntity cible) {
		boolean nouveau = cible != null && cible != this.getAttackTarget();
		super.setAttackTarget(cible);
		if (nouveau && !this.world.isRemote && sauvage()) {
			this.world.setEntityState(this, ANIM_CRI);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_POLAR_BEAR_WARNING, SoundCategory.HOSTILE, 1.4F, 0.6F);
		}
	}

	// ================================================================== outils de combat
	/** Corps a corps ; la portee est lue a chaque coup (les buts sont crees avant les champs de la classe). */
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

	static void fleche(LivingEntity tireur, LivingEntity cible, double degats, float vitesse, @Nullable EffectInstance effet) {
		ArrowEntity a = new ArrowEntity(tireur.world, tireur);
		if (effet != null)
			a.addEffect(effet);
		a.setDamage(degats);
		a.pickupStatus = AbstractArrowEntity.PickupStatus.DISALLOWED;
		double dx = cible.getPosX() - tireur.getPosX();
		double dy = cible.getPosYHeight(0.33) - a.getPosY();
		double dz = cible.getPosZ() - tireur.getPosZ();
		double d = MathHelper.sqrt(dx * dx + dz * dz);
		a.shoot(dx, dy + d * 0.18, dz, vitesse, 4.0F);
		tireur.world.addEntity(a);
	}

	/** Corps a corps (gardes, chevaliers, souverains). */
	public static class Guerrier extends FelinEntity {
		private final double portee;
		private final String anim;

		Guerrier(EntityType<? extends MonsterEntity> type, World world, String cour, double portee, String anim) {
			super(type, world, cour);
			this.portee = portee;
			this.anim = anim;
		}

		@Override
		protected String animAttaque() {
			return this.anim;
		}

		/** Ceux qui rengainent (sabre de la Lame du Serment) gardent l'arme en main tant qu'ils se battent. */
		@Override
		protected String animRepos() {
			return "attack_sabre".equals(this.anim) && enCombat() ? "garde" : super.animRepos();
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.2));
		}
	}

	/** Tireurs : Rodeuse d'Onyx (arbalete lourde, carreaux qui affaiblissent), Archere de l'Aube (grand arc, fleches de givre). */
	public static class Tireur extends FelinEntity implements IRangedAttackMob {
		Tireur(EntityType<? extends MonsterEntity> type, World world, String cour) {
			super(type, world, cour);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 32, 22F));
		}

		/** Archere : la fleche part quand la corde est lachee dans l'animation « tir_arc » (0,7 s). */
		private LivingEntity viseeArc;
		private int lacherDans;

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			if (ONYX.equals(getCour())) {
				this.world.setEntityState(this, ANIM_TIR);
				fleche(this, cible, 6.0, 2.2F, new EffectInstance(Effects.WEAKNESS, 100, 0));
				this.world.playSound(null, this.getPosition(), SoundEvents.ITEM_CROSSBOW_SHOOT, SoundCategory.HOSTILE, 1F, 0.9F);
			} else {
				this.world.setEntityState(this, ANIM_TIR_ARC);
				this.viseeArc = cible;
				this.lacherDans = 14;
			}
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || this.lacherDans <= 0 || --this.lacherDans > 0)
				return;
			LivingEntity cible = this.viseeArc;
			this.viseeArc = null;
			if (cible != null && cible.isAlive() && this.isAlive()) {
				fleche(this, cible, 3.5, 2.0F, new EffectInstance(Effects.SLOWNESS, 60, 1));
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_SKELETON_SHOOT, SoundCategory.HOSTILE, 1F, 0.9F);
			}
		}
	}

	/**
	 * Mystiques : l'Augure des Cendres lance des braises de son encensoir ; l'Oracle de Givre gele et soigne les siens.
	 */
	public static class Mystique extends FelinEntity implements IRangedAttackMob {
		Mystique(EntityType<? extends MonsterEntity> type, World world, String cour) {
			super(type, world, cour);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 0.9, 50, 18F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			this.world.setEntityState(this, ANIM_SORT);
			if (ONYX.equals(getCour())) {
				double dx = cible.getPosX() - this.getPosX(), dy = cible.getPosYHeight(0.5) - this.getPosYHeight(0.7), dz = cible.getPosZ() - this.getPosZ();
				for (int i = 0; i < 3; i++) {
					SmallFireballEntity b = new SmallFireballEntity(this.world, this, dx + this.rand.nextGaussian() * 0.6, dy, dz + this.rand.nextGaussian() * 0.6);
					b.setPosition(b.getPosX(), this.getPosYHeight(0.7), b.getPosZ());
					this.world.addEntity(b);
				}
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.HOSTILE, 1F, 0.8F);
			} else {
				cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 80, 2));
				cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 4.0F);
				// soigne les siens autour
				for (FelinEntity f : this.world.getEntitiesWithinAABB(FelinEntity.class, this.getBoundingBox().grow(10, 4, 10), f -> f.memeCamp(this)))
					f.heal(3.0F);
				this.world.playSound(null, this.getPosition(), SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.HOSTILE, 1F, 1.4F);
			}
		}
	}
}
