package net.mcreator.lemopemod.grenouille;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.AreaEffectCloudEntity;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.lezard.HommeLezard;

import javax.annotation.Nullable;

import java.util.List;
import java.util.Iterator;
import java.util.EnumSet;
import java.util.ArrayList;

/**
 * Un membre du peuple des grenouilles, freres des lezards : pecheurs, sorciers et chevaliers des eaux noires.
 * Memes moeurs que les lezards (territoire, cri, entraide), mais ils bondissent, nagent, et leurs coups partent apres
 * un elan que l'on peut esquiver. Trois robes par rang. Modeles et animations : outils/grenouilles/fabriquer.py.
 */
public abstract class HommeGrenouille extends HommeLezard implements PeupleGrenouille {
	/** Vrai entre l'elan et l'impact d'un coup de pres. */
	private boolean coup;
	/** Alterne les deux attaques (client). */
	private int alterne;

	protected HommeGrenouille(EntityType<? extends MonsterEntity> type, World world, double hanche) {
		super(type, world, hanche);
		this.setPathPriority(PathNodeType.WATER, 0.0F);
	}

	@Override
	public String nomFamilier() {
		return "Ton homme-grenouille";
	}

	@Override
	protected String nomPeuple() {
		return "des grenouilles";
	}

	static boolean duPeupleGrenouille(@Nullable Entity e) {
		return e instanceof PeupleGrenouille;
	}

	@Override
	protected void appeler(LivingEntity agresseur, double rayon) {
		appelerLesGrenouilles(this, agresseur, rayon);
	}

	static void appelerLesGrenouilles(RatTribuEntity source, LivingEntity agresseur, double rayon) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()) || source.memeCamp(agresseur))
			return;
		for (RatTribuEntity r : source.world.getEntitiesWithinAABB(RatTribuEntity.class, source.getBoundingBox().grow(rayon, 14, rayon),
				r -> r != source && duPeupleGrenouille(r) && peutAider(r, agresseur)))
			aider(r, agresseur);
	}

	/** Les siens (et leurs libellules) autour de lui. */
	protected List<RatTribuEntity> siens(double rayon) {
		return this.world.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(rayon, 8, rayon),
				r -> duPeupleGrenouille(r) && r.isAlive() && allies(this, r));
	}

	/** Victimes d'un effet de zone : la cible, les joueurs et ceux qui s'en prennent aux siens ; jamais une bete de passage. */
	protected boolean vise(LivingEntity c) {
		if (c == this || !c.isAlive() || memeCamp(c))
			return false;
		if (c instanceof PlayerEntity)
			return !((PlayerEntity) c).isCreative() && !c.isSpectator() && (sauvage() || c == this.getAttackTarget());
		return c == this.getAttackTarget() || c instanceof MobEntity && duPeupleGrenouille(((MobEntity) c).getAttackTarget());
	}

	// ------------------------------------------------------------------ eau et sauts
	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean isPushedByWater() {
		return false;
	}

	@Override
	protected float getJumpUpwardsMotion() {
		return 0.56F;
	}

	@Override
	public boolean onLivingFall(float distance, float multiplier) {
		return super.onLivingFall(Math.max(0, distance - 9), multiplier);
	}

	/** Il mene sa monture au sol comme les lezards ; la libellule, elle, se pilote toute seule. */
	@Override
	protected void piloter() {
		if (!(this.getRidingEntity() instanceof MontureLibellule))
			super.piloter();
	}

	/**
	 * Grand bond de grenouille vers la cible. Avec depasse, il passe par-dessus elle et retombe dans son dos.
	 */
	static class Bond extends Goal {
		private final HommeGrenouille g;
		private final double min, max, depasse;
		private final float haut;
		private final int repos;
		private int prochain;

		Bond(HommeGrenouille g, double min, double max, float haut, double depasse, int repos) {
			this.g = g;
			this.min = min;
			this.max = max;
			this.haut = haut;
			this.depasse = depasse;
			this.repos = repos;
			this.setMutexFlags(EnumSet.of(Goal.Flag.JUMP));
		}

		@Override
		public boolean shouldExecute() {
			LivingEntity c = this.g.getAttackTarget();
			if (c == null || !c.isAlive() || this.g.ticksExisted < this.prochain || !this.g.isOnGround() || this.g.isPassenger() || this.g.isInWater())
				return false;
			double d = this.g.getDistanceSq(c);
			return d > this.min * this.min && d < this.max * this.max && this.g.canEntityBeSeen(c);
		}

		@Override
		public boolean shouldContinueExecuting() {
			return false;
		}

		@Override
		public void startExecuting() {
			LivingEntity c = this.g.getAttackTarget();
			this.prochain = this.g.ticksExisted + this.repos + this.g.rand.nextInt(40);
			double dx = c.getPosX() - this.g.getPosX(), dz = c.getPosZ() - this.g.getPosZ();
			double d = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
			// duree du vol, puis vitesse de depart qui couvre la distance malgre le frein de l'air (0,91 par tick)
			double t = 2 * this.haut / 0.08 * 0.9;
			double v = Math.min(1.5, (d + this.depasse) * 0.09 / (1 - Math.pow(0.91, t)));
			this.g.setMotion(dx / d * v, this.haut, dz / d * v);
			this.g.isAirBorne = true;
			this.g.rotationYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
			this.g.playSound(SoundEvents.ENTITY_SLIME_JUMP, 0.9F, 1.3F);
		}
	}

	// ------------------------------------------------------------------ coups : l'elan d'abord, l'impact ensuite
	/** Ticks entre le depart de l'animation et l'impact. */
	protected int elan() {
		return 6;
	}

	/** Distance a laquelle le coup porte encore quand il arrive. */
	protected double allonge() {
		return 3.4;
	}

	@Override
	public boolean attackEntityAsMob(Entity cible) {
		if (this.isPassenger() || !(cible instanceof LivingEntity))
			return frapper(cible);
		this.coup = true;
		differer((LivingEntity) cible, elan());
		return true;
	}

	@Override
	protected final void lacher(LivingEntity cible) {
		if (!this.coup) {
			lancer(cible);
			return;
		}
		this.coup = false;
		double p = allonge() + cible.getWidth() * 0.5;
		if (this.getDistanceSq(cible) < p * p)
			frapper(cible);
	}

	/** L'impact d'un coup de pres. */
	protected boolean frapper(Entity cible) {
		return super.attackEntityAsMob(cible);
	}

	/** L'effet d'un tir ou d'un sort. */
	protected void lancer(LivingEntity cible) {
	}

	@Override
	protected void preparer(LivingEntity cible, byte anim, int delai) {
		this.coup = false;
		super.preparer(cible, anim, delai);
	}

	// ------------------------------------------------------------------ animations
	/** Nombre d'attaques de pres du modele : « attack », « attack2 ». */
	protected int nbCoups() {
		return 1;
	}

	private boolean bouge() {
		double dx = this.getPosX() - this.prevPosX, dz = this.getPosZ() - this.prevPosZ;
		return dx * dx + dz * dz > 0.002;
	}

	/** En marchant ou en selle, seul le haut du corps fait le geste. */
	@Override
	protected String animSpeciale(String nom) {
		return this.isPassenger() || bouge() ? nom + "_haut" : nom;
	}

	@Override
	protected String animAttaque() {
		return animSpeciale(this.alterne++ % nbCoups() == 1 ? "attack2" : "attack");
	}

	@Override
	protected boolean estEnVol() {
		if (this.isInWater())
			return bouge();
		return !this.isOnGround() && Math.abs(this.getPosY() - this.prevPosY) > 0.09;
	}

	@Override
	protected String animVol() {
		return this.isInWater() ? "nage" : "saut";
	}

	@Override
	protected int dureeSpeciale(byte id) {
		return id == ANIM_TIR ? 26 : id == ANIM_SORT ? 28 : id == ANIM_CRI ? 32 : super.dureeSpeciale(id);
	}

	// ------------------------------------------------------------------ sons
	@Override
	protected void sonCri() {
		this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_STRIDER_AMBIENT, SoundCategory.HOSTILE, 1.6F, 0.6F * getSoundPitch());
		this.world.playSound(null, this.getPosition(), SoundEvents.BLOCK_NOTE_BLOCK_DIDGERIDOO, SoundCategory.HOSTILE, 1.2F, 0.6F);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return this.rand.nextInt(2) == 0 ? SoundEvents.ENTITY_STRIDER_AMBIENT : null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_STRIDER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_STRIDER_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 1.25F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.12F;
	}

	// ================================================================== Saute-Joncs : harpon a corde et grands bonds
	/** De loin, son harpon accroche sa proie et la tire vers lui ; de pres, il pique. */
	public static class Sauteur extends HommeGrenouille implements IRangedAttackMob {
		private static final double DE_PRES = 4.5;

		public Sauteur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.52);
		}

		private boolean loin() {
			LivingEntity c = this.getAttackTarget();
			return c != null && c.getDistanceSq(this) > DE_PRES * DE_PRES;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(1, new Bond(this, 9, 18, 0.62F, -5, 90));
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.15, 60, 15F) {
				@Override
				public boolean shouldExecute() {
					return loin() && super.shouldExecute();
				}

				@Override
				public boolean shouldContinueExecuting() {
					return loin() && super.shouldContinueExecuting();
				}
			});
			this.goalSelector.addGoal(3, new Frapper(this, 1.2, 2.6));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			preparer(cible, ANIM_TIR, 10);
		}

		@Override
		protected void lancer(LivingEntity cible) {
			Harpon h = new Harpon(this.world, this);
			h.setDamage(2.4);
			double dx = cible.getPosX() - this.getPosX();
			double dy = cible.getPosYHeight(0.4) - h.getPosY();
			double dz = cible.getPosZ() - this.getPosZ();
			double d = MathHelper.sqrt(dx * dx + dz * dz);
			h.shoot(dx, dy + d * 0.13, dz, 1.8F, 3.0F);
			this.world.addEntity(h);
			this.playSound(SoundEvents.ITEM_TRIDENT_THROW, 1F, 1.3F);
		}
	}

	// ================================================================== Lame-Venin : deux serpes, bond par-dessus la cible, coup dans le dos
	public static class Lame extends HommeGrenouille {
		public Lame(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.59);
			this.experienceValue = 10;
		}

		@Override
		protected int nbCoups() {
			return 2;
		}

		@Override
		protected int elan() {
			return 5;
		}

		@Override
		protected double allonge() {
			return 2.9;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(1, new Bond(this, 2.2, 9, 0.68F, 2.6, 80));
			this.goalSelector.addGoal(2, new Frapper(this, 1.35, 2.1));
		}

		@Override
		protected boolean frapper(Entity cible) {
			boolean ok = super.frapper(cible);
			if (ok && cible instanceof LivingEntity) {
				LivingEntity l = (LivingEntity) cible;
				l.addPotionEffect(new EffectInstance(Effects.POISON, 80, 0));
				if (estDansLeDos(l)) {
					l.hurtResistantTime = 0;
					l.attackEntityFrom(DamageSource.causeMobDamage(this), 4.0F);
					this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, 1F, 0.8F);
				}
			}
			return ok;
		}

		@Override
		protected float getSoundPitch() {
			return super.getSoundPitch() * 1.15F;
		}
	}

	// ================================================================== Chevalier-Libellule : lance, ecu de nacre, monture volante
	public static class Chevalier extends HommeGrenouille {
		public Chevalier(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.74);
			this.experienceValue = 14;
		}

		@Override
		protected String animAttaque() {
			return this.isPassenger() ? "attack_selle" : super.animAttaque();
		}

		@Override
		protected int elan() {
			return 7;
		}

		@Override
		protected double allonge() {
			return 4.4;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(1, new Bond(this, 5, 12, 0.55F, -1.5, 110));
			this.goalSelector.addGoal(2, new Frapper(this, 1.2, 3.2));
		}

		/** Un coup sur quatre glisse sur l'ecu. */
		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			if (!this.world.isRemote && source.getTrueSource() instanceof LivingEntity && !source.isMagicDamage() && this.rand.nextInt(4) == 0) {
				this.world.setEntityState(this, ANIM_BLOQUE);
				this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1F, 1.2F);
				amount *= 0.35F;
			}
			return super.attackEntityFrom(source, amount);
		}

		/** Ses ailes de libellule amortissent toutes les chutes. */
		@Override
		public boolean onLivingFall(float distance, float multiplier) {
			return false;
		}

		@Override
		public void livingTick() {
			super.livingTick();
			Vector3d m = this.getMotion();
			if (!this.isOnGround() && !this.isPassenger() && !this.isInWater() && m.y < -0.12)
				this.setMotion(m.x, m.y * 0.75, m.z);
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if (apparitionVivante(reason) && !this.isPassenger() && this.rand.nextInt(3) != 0)
				enSelle(world, difficulty, GrenouillesPeuple.libellule, this.rand.nextInt(3) == 0);
			return r;
		}
	}

	// ================================================================== Rempart : crapaud colossal, ancre, bouclier devant et coquille derriere
	/** Presque invulnerable de face et de dos : il faut le prendre de cote, ou juste apres qu'il a abattu son ancre. */
	public static class Rempart extends HommeGrenouille {
		private int gardeBaissee;

		public Rempart(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.76);
			this.experienceValue = 20;
		}

		@Override
		protected int nbCoups() {
			return 2;
		}

		@Override
		protected int dureeAttaque() {
			return 21;
		}

		@Override
		protected int elan() {
			return 10;
		}

		@Override
		protected double allonge() {
			return 4.2;
		}

		@Override
		protected float getJumpUpwardsMotion() {
			return 0.44F;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.15, 3.0));
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			this.gardeBaissee = this.ticksExisted + 32;
			return super.attackEntityAsMob(cible);
		}

		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			Entity src = source.getImmediateSource() != null ? source.getImmediateSource() : source.getTrueSource();
			if (!this.world.isRemote && src != null && !source.isMagicDamage() && !source.isUnblockable()) {
				Vector3d v = src.getPositionVec().subtract(this.getPositionVec());
				double a = Math.toRadians(this.renderYawOffset), d = Math.sqrt(v.x * v.x + v.z * v.z);
				double face = d < 0.01 ? 0 : (-Math.sin(a) * v.x + Math.cos(a) * v.z) / d;
				if (face < -0.5) {
					amount *= 0.3F;
					this.playSound(SoundEvents.ENTITY_TURTLE_EGG_CRACK, 1.2F, 0.5F);
				} else if (face > 0.6 && this.ticksExisted > this.gardeBaissee) {
					amount *= 0.35F;
					this.world.setEntityState(this, ANIM_BLOQUE);
					this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1.2F, 0.7F);
				}
			}
			return super.attackEntityFrom(source, amount);
		}

		/** L'ancre fend le sol : tous ceux qui sont devant lui sont projetes. */
		@Override
		protected boolean frapper(Entity cible) {
			boolean ok = super.frapper(cible);
			double a = Math.toRadians(this.renderYawOffset);
			Vector3d p = this.getPositionVec().add(-Math.sin(a) * 2.4, 0.2, Math.cos(a) * 2.4);
			for (LivingEntity l : this.world.getEntitiesWithinAABB(LivingEntity.class, cible.getBoundingBox().grow(2.6, 1, 2.6), this::vise)) {
				if (l != cible)
					l.attackEntityFrom(DamageSource.causeMobDamage(this), 5.0F);
				Vector3d v = l.getPositionVec().subtract(this.getPositionVec()).normalize();
				l.setMotion(v.x * 0.9, 0.42, v.z * 0.9);
				l.velocityChanged = true;
			}
			if (this.world instanceof ServerWorld) {
				((ServerWorld) this.world).spawnParticle(ParticleTypes.POOF, p.x, p.y, p.z, 16, 1.1, 0.1, 1.1, 0.06);
				((ServerWorld) this.world).spawnParticle(ParticleTypes.SPLASH, p.x, p.y, p.z, 30, 1.3, 0.2, 1.3, 0.1);
			}
			this.playSound(SoundEvents.BLOCK_ANVIL_LAND, 0.7F, 0.5F);
			return ok;
		}

		@Override
		protected float getSoundPitch() {
			return super.getSoundPitch() * 0.55F;
		}
	}

	// ================================================================== Chamane des Brumes : brume empoisonnee et soins
	public static class Chamane extends HommeGrenouille implements IRangedAttackMob {
		public Chamane(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.59);
			this.experienceValue = 14;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 0.95, 70, 14F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			preparer(cible, ANIM_SORT, 16);
			this.playSound(SoundEvents.BLOCK_BREWING_STAND_BREW, 1.2F, 0.7F);
		}

		/** Une brume verte s'ouvre sous la cible ; ses lucioles soignent les siens. */
		@Override
		protected void lancer(LivingEntity cible) {
			if (!(this.world instanceof ServerWorld))
				return;
			ServerWorld sw = (ServerWorld) this.world;
			this.playSound(SoundEvents.ENTITY_LLAMA_SPIT, 1F, 0.6F);
			EffectInstance venin = new EffectInstance(Effects.POISON, 70, 1), boue = new EffectInstance(Effects.SLOWNESS, 60, 1);
			if (sauvage()) {
				AreaEffectCloudEntity b = new AreaEffectCloudEntity(sw, cible.getPosX(), cible.getPosY(), cible.getPosZ());
				b.setOwner(this);
				b.setRadius(2.8F);
				b.setWaitTime(10);
				b.setDuration(110);
				b.setRadiusPerTick(-0.012F);
				b.setColor(0x8CE070);
				b.addEffect(venin);
				b.addEffect(boue);
				sw.addEntity(b);
			} else { // au service d'un joueur, sa brume ne touche que la cible
				cible.addPotionEffect(venin);
				cible.addPotionEffect(boue);
				sw.spawnParticle(ParticleTypes.SNEEZE, cible.getPosX(), cible.getPosYHeight(0.4), cible.getPosZ(), 40, 0.8, 0.5, 0.8, 0.02);
			}
			for (RatTribuEntity r : siens(12))
				if (r != this && r.getHealth() < r.getMaxHealth()) {
					r.heal(5.0F);
					sw.spawnParticle(ParticleTypes.HAPPY_VILLAGER, r.getPosX(), r.getPosYHeight(0.7), r.getPosZ(), 7, 0.5, 0.5, 0.5, 0);
				}
		}

		@Override
		protected float getSoundPitch() {
			return super.getSoundPitch() * 0.75F;
		}
	}

	// ================================================================== Reine-Lune : le chef
	/** Trident, pluie de lune, cri qui protege les siens ; blessee, elle appelle sa garde (une seule fois). */
	public static class Reine extends HommeGrenouille {
		private static final int PREVIENT = 24;
		private final List<Rayon> rayons = new ArrayList<>();
		private int prochaineLune = 60, prochainCri;
		private boolean gardeAppelee;

		/** Un rayon de lune : son cercle brille au sol avant qu'il tombe. */
		private static class Rayon {
			private final Vector3d ou;
			private int reste;

			Rayon(Vector3d ou, int reste) {
				this.ou = ou;
				this.reste = reste;
			}
		}

		public Reine(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 1.01);
			this.experienceValue = 50;
		}

		@Override
		public String nomFamilier() {
			return "Ta Reine-Lune";
		}

		@Override
		protected int nbCoups() {
			return 2;
		}

		@Override
		protected int dureeAttaque() {
			return 17;
		}

		@Override
		protected int elan() {
			return 8;
		}

		@Override
		protected double allonge() {
			return 4.8;
		}

		@Override
		protected int dureeSpeciale(byte id) {
			return id == ANIM_SORT ? 32 : super.dureeSpeciale(id);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.2, 3.4));
		}

		@Override
		protected void appelerLaTribu(LivingEntity agresseur) {
			appeler(agresseur, 44);
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (!(this.world instanceof ServerWorld) || !this.isAlive())
				return;
			luire((ServerWorld) this.world);
			LivingEntity c = this.getAttackTarget();
			if (c == null || !c.isAlive())
				return;
			if (!this.gardeAppelee && sauvage() && this.getHealth() < this.getMaxHealth() * 0.5F) {
				this.gardeAppelee = true;
				garde((ServerWorld) this.world, c);
			} else if (this.ticksExisted > this.prochainCri) {
				this.prochainCri = this.ticksExisted + 340;
				crier();
				for (RatTribuEntity r : siens(20)) {
					r.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 160, 0));
					r.addPotionEffect(new EffectInstance(Effects.REGENERATION, 100, 1));
				}
				this.prochaineLune = Math.max(this.prochaineLune, this.ticksExisted + 50);
			} else if (this.ticksExisted > this.prochaineLune && this.getDistanceSq(c) < 20 * 20 && this.canEntityBeSeen(c)) {
				this.prochaineLune = this.ticksExisted + 130 + this.rand.nextInt(60);
				preparer(c, ANIM_SORT, 20);
				this.playSound(SoundEvents.BLOCK_BEACON_POWER_SELECT, 1.2F, 1.5F);
			}
		}

		/** Six rayons : un sur la cible, les autres autour d'elle, l'un apres l'autre. */
		@Override
		protected void lancer(LivingEntity cible) {
			this.rayons.add(new Rayon(cible.getPositionVec(), PREVIENT));
			for (int i = 1; i < 6; i++) {
				double a = this.rand.nextDouble() * Math.PI * 2, d = 2 + this.rand.nextDouble() * 3.5;
				this.rayons.add(new Rayon(cible.getPositionVec().add(Math.cos(a) * d, 0, Math.sin(a) * d), PREVIENT + i * 4));
			}
		}

		private void luire(ServerWorld sw) {
			for (Iterator<Rayon> it = this.rayons.iterator(); it.hasNext();) {
				Rayon r = it.next();
				if (--r.reste > 0) {
					if (r.reste % 3 == 0)
						for (int i = 0; i < 8; i++) {
							double a = Math.PI * 2 * i / 8 + r.reste * 0.1;
							sw.spawnParticle(ParticleTypes.END_ROD, r.ou.x + Math.cos(a) * 1.5, r.ou.y + 0.15, r.ou.z + Math.sin(a) * 1.5, 1, 0, 0, 0, 0);
						}
					continue;
				}
				it.remove();
				for (double y = 0; y < 9; y += 0.45)
					sw.spawnParticle(ParticleTypes.END_ROD, r.ou.x, r.ou.y + y, r.ou.z, 2, 0.25, 0.1, 0.25, 0.01);
				sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, r.ou.x, r.ou.y + 0.3, r.ou.z, 18, 0.7, 0.2, 0.7, 0.05);
				sw.playSound(null, r.ou.x, r.ou.y, r.ou.z, SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.HOSTILE, 1.2F, 0.8F + this.rand.nextFloat() * 0.4F);
				net.minecraft.util.math.AxisAlignedBB zone = new net.minecraft.util.math.AxisAlignedBB(r.ou.x - 1.5, r.ou.y - 1, r.ou.z - 1.5, r.ou.x + 1.5, r.ou.y + 4,
						r.ou.z + 1.5);
				for (LivingEntity l : sw.getEntitiesWithinAABB(LivingEntity.class, zone, this::vise))
					l.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 8.0F);
			}
		}

		/** Deux Lames-Venin et un chevalier sur sa libellule sortent des roseaux. */
		private void garde(ServerWorld sw, LivingEntity cible) {
			crier();
			EntityType<?>[] garde = {GrenouillesPeuple.lame, GrenouillesPeuple.lame, GrenouillesPeuple.chevalier};
			for (int i = 0; i < garde.length; i++) {
				HommeGrenouille g = (HommeGrenouille) garde[i].create(sw);
				if (g == null)
					continue;
				double a = Math.toRadians(this.renderYawOffset + 90 + i * 90);
				g.setLocationAndAngles(this.getPosX() + Math.cos(a) * 2.2, this.getPosY() + 0.3, this.getPosZ() + Math.sin(a) * 2.2, this.rotationYaw, 0F);
				if (!sw.hasNoCollisions(g))
					g.setPosition(this.getPosX(), this.getPosY(), this.getPosZ());
				g.onInitialSpawn(sw, sw.getDifficultyForLocation(this.getPosition()), SpawnReason.EVENT, null, null);
				sw.addEntity(g);
				g.setAttackTarget(cible);
				sw.spawnParticle(ParticleTypes.CLOUD, g.getPosX(), g.getPosY() + 0.6, g.getPosZ(), 16, 0.5, 0.6, 0.5, 0.03);
			}
		}

		@Override
		protected boolean frapper(Entity cible) {
			boolean ok = super.frapper(cible);
			if (ok && cible instanceof LivingEntity)
				((LivingEntity) cible).addPotionEffect(new EffectInstance(Effects.WEAKNESS, 80, 0));
			return ok;
		}

		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			nbt.putBoolean("GardeAppelee", this.gardeAppelee);
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			this.gardeAppelee = nbt.getBoolean("GardeAppelee");
		}

		@Override
		protected float getSoundPitch() {
			return super.getSoundPitch() * 0.85F;
		}
	}
}
