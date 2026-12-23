package net.mcreator.lemopemod.feuille;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.AreaEffectCloudEntity;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.gobelin.Gobelin;

import javax.annotation.Nullable;

/**
 * Le clan des champignons : sales, brutaux et disciplines comme une armee en campagne. Ils attaquent a vue les voyageurs, le peuple
 * des feuilles et les gobelins, avec qui ils se disputent la Foret des Spores. Modeles : outils/feuilles/fabriquer.py.
 */
public abstract class Champignon extends Combattant {
	static final RedstoneParticleData SPORE = new RedstoneParticleData(0.75F, 0.85F, 0.2F, 1.4F);
	static final RedstoneParticleData BLEU = new RedstoneParticleData(0.25F, 0.85F, 1.0F, 1.5F);

	protected Champignon(EntityType<? extends MonsterEntity> type, World world, int experience) {
		super(type, world, 0, experience);
	}

	@Override
	public String nomFamilier() {
		return "Ton champignon";
	}

	@Override
	protected boolean duPeuple(@Nullable Entity e) {
		return e instanceof Champignon;
	}

	private boolean rival(LivingEntity e) {
		return sauvage() && (e instanceof Gobelin && !((Gobelin) e).garnison() || Feuillu.feuillage(e) && ((RatTribuEntity) e).sauvage());
	}

	/** Un duel avec un gobelin reste un duel : tout le clan n'accourt pas. */
	@Override
	protected void appeler(LivingEntity agresseur, double rayon) {
		super.appeler(agresseur, agresseur instanceof Gobelin && ((Gobelin) agresseur).sauvage() ? 0 : rayon);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, RatTribuEntity.class, 10, true, false, this::rival));
	}

	/** Nuage de spores empoisonnees : il ne gene ni les champignons ni les rats, qui ne craignent pas le poison. */
	protected void nuage(Vector3d ou, float rayon, int duree) {
		AreaEffectCloudEntity n = new AreaEffectCloudEntity(this.world, ou.x, ou.y, ou.z);
		n.setOwner(this);
		n.setRadius(rayon);
		n.setDuration(duree);
		n.setWaitTime(8);
		n.setRadiusPerTick(-rayon / duree * 0.5F);
		n.setColor(0xA8B840);
		n.addEffect(new EffectInstance(Effects.POISON, 70, 0));
		this.world.addEntity(n);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_PIGLIN_ANGRY;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.BLOCK_FUNGUS_BREAK;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PIGLIN_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 1.25F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.15F;
	}

	// ================================================================== Trouffion amanite : gourdin cloute et couvercle de tonneau
	public static class Trouffion extends Champignon {
		public Trouffion(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 6);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.2));
		}

		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			return super.attackEntityFrom(source, pare(source, 0.3F) ? amount * 0.4F : amount);
		}
	}

	// ================================================================== Piquier coprin : pique a deux mains, tient l'ennemi a distance
	public static class Piquier extends Champignon {
		public Piquier(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 7);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.15));
		}

		@Override
		protected int dureeAttaque() {
			return 17;
		}

		@Override
		protected int delaiCoup() {
			return 8;
		}

		@Override
		protected int cadence() {
			return 28;
		}

		@Override
		protected double allonge() {
			return 3.2;
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok && cible instanceof LivingEntity) {
				if (cible.isPassenger()) { // la pique desarconne les cavaliers
					cible.stopRiding();
					this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK, 1F, 0.8F);
				}
				repousser((LivingEntity) cible, 0.7, 0.25);
			}
			return ok;
		}
	}

	// ================================================================== Grenadier : vesse-de-loup qui eclate en nuage empoisonne
	public static class Grenadier extends Champignon implements IRangedAttackMob {
		public Grenadier(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 9);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 60, 15F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			if (enGeste())
				return;
			if (aPortee(cible, 0))
				frapper(cible);
			else
				preparer(cible, ANIM_TIR, 12);
		}

		@Override
		protected void lacher(byte anim, LivingEntity cible) {
			lober(cible);
			this.playSound(SoundEvents.ENTITY_WITCH_THROW, 1F, 0.7F);
		}

		@Override
		protected void trace(ServerWorld sw, Vector3d p) {
			sw.spawnParticle(SPORE, p.x, p.y, p.z, 4, 0.14, 0.14, 0.14, 0);
			sw.spawnParticle(ParticleTypes.ITEM_SLIME, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0);
		}

		@Override
		protected void eclater(ServerWorld sw, Vector3d p) {
			sw.spawnParticle(SPORE, p.x, p.y + 0.3, p.z, 40, 1.0, 0.6, 1.0, 0);
			sw.playSound(null, p.x, p.y, p.z, SoundEvents.ENTITY_PUFFER_FISH_BLOW_OUT, SoundCategory.HOSTILE, 1.4F, 0.7F);
			for (LivingEntity l : ennemis(new AxisAlignedBB(p, p).grow(2)))
				l.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 4.0F);
			nuage(p, 2.2F, 80);
		}

		/** Sa hotte creve quand il tombe. */
		@Override
		public void onDeath(DamageSource cause) {
			super.onDeath(cause);
			if (!this.world.isRemote)
				nuage(this.getPositionVec(), 2.5F, 100);
		}
	}

	// ================================================================== Brute cepe : tronc cloute, casse la garde
	public static class Brute extends Champignon {
		public Brute(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 20);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.05));
		}

		@Override
		protected int dureeAttaque() {
			return 22;
		}

		@Override
		protected int delaiCoup() {
			return 10;
		}

		@Override
		protected int cadence() {
			return 40;
		}

		@Override
		protected double allonge() {
			return 3.2;
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			if (cible instanceof PlayerEntity && ((PlayerEntity) cible).isActiveItemStackBlocking()) {
				PlayerEntity p = (PlayerEntity) cible;
				p.getCooldownTracker().setCooldown(Items.SHIELD, 100);
				p.resetActiveHand();
				this.world.setEntityState(p, (byte) 30);
			}
			boolean ok = super.attackEntityAsMob(cible);
			Vector3d c = cible.getPositionVec();
			for (LivingEntity l : ennemis(new AxisAlignedBB(c, c).grow(2.2, 1.2, 2.2)))
				if (l == cible || l.attackEntityFrom(DamageSource.causeMobDamage(this), force() * 0.5F))
					repousser(l, 0.8, 0.45);
			particules(ParticleTypes.POOF, c.x, c.y + 0.2, c.z, 18, 1.1, 0.1, 0.04);
			this.playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 1.2F, 0.5F);
			return ok;
		}

		@Override
		protected float getSoundPitch() {
			return 0.65F;
		}
	}

	// ================================================================== Chamane mycene : spores lumineuses, exalte et regenere le clan
	public static class Chamane extends Champignon implements IRangedAttackMob {
		private int prochaineTranse = 60;

		public Chamane(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 14);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 0.95, 55, 15F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			if (enGeste())
				return;
			preparer(cible, ANIM_SORT, 14);
			this.playSound(SoundEvents.ENTITY_EVOKER_PREPARE_ATTACK, 0.7F, 1.8F);
		}

		@Override
		protected void lacher(byte anim, LivingEntity cible) {
			tirer(cible, 0.75);
			this.playSound(SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL, 1F, 1.4F);
		}

		@Override
		protected void trace(ServerWorld sw, Vector3d p) {
			sw.spawnParticle(BLEU, p.x, p.y, p.z, 4, 0.12, 0.12, 0.12, 0);
			sw.spawnParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.04, 0.04, 0.04, 0.01);
		}

		@Override
		protected void eclater(ServerWorld sw, Vector3d p) {
			sw.spawnParticle(BLEU, p.x, p.y, p.z, 30, 0.6, 0.6, 0.6, 0);
			sw.playSound(null, p.x, p.y, p.z, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.HOSTILE, 0.8F, 1.5F);
			for (LivingEntity l : ennemis(new AxisAlignedBB(p, p).grow(1.3)))
				if (l.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 6.0F)) {
					l.addPotionEffect(new EffectInstance(Effects.NAUSEA, 120, 0));
					l.addPotionEffect(new EffectInstance(Effects.MINING_FATIGUE, 120, 0));
				}
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || !this.isAlive() || this.getAttackTarget() == null || --this.prochaineTranse > 0)
				return;
			this.prochaineTranse = 160;
			for (RatTribuEntity r : siens(12)) {
				r.addPotionEffect(new EffectInstance(Effects.REGENERATION, 60, 1));
				r.addPotionEffect(new EffectInstance(Effects.SPEED, 100, 0));
				particules(BLEU, r.getPosX(), r.getPosYHeight(0.7), r.getPosZ(), 8, 0.4, 0.4, 0);
			}
		}
	}
}
