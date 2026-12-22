package net.mcreator.lemopemod.serpent;

import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.IParticleData;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.CreatureEntity;

import net.mcreator.lemopemod.legendes.DragonPattes;

import java.util.EnumSet;

/**
 * Les grands serpents : a sonnette (Egypte), a plumes (volant), basilic, des glaces (bleu ou rouge) et a collerette.
 * Morsure au contact, et un pouvoir par espece (voir {@link #pouvoir}). Seul le basilic attaque a vue ;
 * les autres previennent (posture de menace) puis attaquent si on reste trop pres ou si on les frappe.
 */
public class GrandSerpentEntity extends CreatureEntity implements IAnimatable {
	private static final DataParameter<Integer> VARIANTE = EntityDataManager.createKey(GrandSerpentEntity.class, DataSerializers.VARINT);
	/** 0 rien, 1 morsure, 2 pouvoir. */
	private static final DataParameter<Integer> ATTAQUE = EntityDataManager.createKey(GrandSerpentEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Boolean> MENACE = EntityDataManager.createKey(GrandSerpentEntity.class, DataSerializers.BOOLEAN);

	private static final int DUREE_MORSURE = 18, DUREE_POUVOIR = 40;
	private static final RedstoneParticleData VENIN = new RedstoneParticleData(0.6F, 1.0F, 0.2F, 1.4F);
	private static final RedstoneParticleData SABLE = new RedstoneParticleData(0.95F, 0.75F, 0.3F, 1.6F);
	private static final RedstoneParticleData JADE = new RedstoneParticleData(0.2F, 0.95F, 0.7F, 1.4F);
	private static final RedstoneParticleData GIVRE = new RedstoneParticleData(0.7F, 0.92F, 1.0F, 1.5F);
	private static final RedstoneParticleData ROUGE = new RedstoneParticleData(0.9F, 0.12F, 0.15F, 1.6F);

	public final Espece espece;
	private final AnimationFactory factory = new AnimationFactory(this);
	private int tempsAttaque;
	private int reposMorsure;
	private int reposPouvoir = 60;
	/** Temps passe par un joueur trop pres d'un serpent en posture de menace. */
	private int patience;

	public GrandSerpentEntity(EntityType<? extends GrandSerpentEntity> type, World world, Espece espece) {
		super(type, world);
		this.espece = espece;
		this.stepHeight = 1.6F;
		this.experienceValue = 40;
		if (espece.vole)
			this.setNoGravity(true);
		// registerGoals() est appele par le constructeur parent, avant que l'espece soit connue : les buts sont donc poses ici
		if (world != null && !world.isRemote())
			this.buts();
	}

	private void buts() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new Combat(this));
		if (this.espece.vole)
			this.goalSelector.addGoal(5, new Planer(this));
		else
			this.goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.7));
		this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 14.0F));
		this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		if (this.espece.agressif)
			this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(VARIANTE, 0);
		this.dataManager.register(ATTAQUE, 0);
		this.dataManager.register(MENACE, false);
	}

	public int getVariante() {
		return MathHelper.clamp(this.dataManager.get(VARIANTE), 0, this.espece.variantes - 1);
	}

	public int getAttaque() {
		return this.dataManager.get(ATTAQUE);
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulte, SpawnReason raison, ILivingEntityData data,
			CompoundNBT nbt) {
		this.dataManager.set(VARIANTE, this.rand.nextInt(this.espece.variantes));
		if (raison != SpawnReason.NATURAL && raison != SpawnReason.CHUNK_GENERATION)
			this.getPersistentData().putBoolean(DragonPattes.POSE, true);
		return super.onInitialSpawn(world, difficulte, raison, data, nbt);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Variante", this.getVariante());
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.dataManager.set(VARIANTE, nbt.getInt("Variante"));
	}

	// ------------------------------------------------------------------ vie de tous les jours

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote() || this.getHealth() <= 0)
			return;
		if (this.reposMorsure > 0)
			this.reposMorsure--;
		if (this.reposPouvoir > 0)
			this.reposPouvoir--;
		if (this.getAttaque() != 0)
			this.suivreAttaque();
		if (this.ticksExisted % 10 == 0)
			this.surveiller();
		if (this.ticksExisted % 200 == 100 && this.enSurnombre())
			this.remove();
	}

	/** Trop de serpents dans le coin (mondes deja peuples) : celui-ci s'en va, loin des regards. */
	private boolean enSurnombre() {
		if (this.hasCustomName() || this.getLeashed() || this.isPassenger() || this.getAttackTarget() != null
				|| this.getPersistentData().getBoolean(DragonPattes.POSE))
			return false;
		PlayerEntity proche = this.world.getClosestPlayer(this, -1);
		return proche != null && this.getDistanceSq(proche) > 48 * 48 && !this.world
				.getEntitiesWithinAABB(GrandSerpentEntity.class, this.getBoundingBox().grow(DragonPattes.ECART), s -> s != this && s.isAlive()).isEmpty();
	}

	/** Posture de menace quand un joueur approche ; s'il reste trop pres plus de quatre secondes, le serpent attaque. */
	private void surveiller() {
		LivingEntity proie = this.getAttackTarget();
		if (proie != null && (!proie.isAlive() || this.getDistance(proie) > 36))
			this.setAttackTarget(null);
		boolean menace = this.getAttackTarget() != null;
		if (!menace && !this.espece.vole) {
			PlayerEntity j = this.world.getClosestPlayer(this.getPosX(), this.getPosY(), this.getPosZ(), 11, true);
			menace = j != null && this.canEntityBeSeen(j);
			if (menace) {
				if (this.ticksExisted % 40 == 0 && this.espece == Espece.SONNETTE)
					this.playSound(Lemopemodv2ModElements.sounds.get(new ResourceLocation("lemopemodv2", "sonnette_serpent")), 1.4F, 0.9F);
				this.patience = this.getDistance(j) < 5 + this.getWidth() / 2 ? this.patience + 10 : Math.max(0, this.patience - 5);
				if (this.patience > 80) {
					this.patience = 0;
					this.setAttackTarget(j);
				}
			} else
				this.patience = 0;
		}
		if (menace != this.dataManager.get(MENACE)) {
			this.dataManager.set(MENACE, menace);
			if (menace)
				this.playSound(SoundEvents.ENTITY_CAT_HISS, 1.8F, 0.5F);
		}
	}

	// ------------------------------------------------------------------ attaques

	private void lancer(int attaque) {
		this.dataManager.set(ATTAQUE, attaque);
		this.tempsAttaque = 0;
		if (attaque == 1) {
			this.reposMorsure = 30;
			this.playSound(SoundEvents.ENTITY_CAT_HISS, 1.4F, 0.6F);
		} else {
			this.reposPouvoir = 160 + this.rand.nextInt(80);
			this.playSound(this.espece == Espece.PLUMES ? SoundEvents.ENTITY_PHANTOM_AMBIENT : SoundEvents.ENTITY_RAVAGER_ROAR, 1.6F, 0.8F);
		}
	}

	private void suivreAttaque() {
		this.tempsAttaque++;
		LivingEntity cible = this.getAttackTarget();
		if (cible != null)
			this.faceEntity(cible, 20, 30);
		if (this.getAttaque() == 1) {
			if (this.tempsAttaque == 8 && cible != null && this.aPortee(cible, 1.5))
				this.mordre(cible);
			if (this.tempsAttaque >= DUREE_MORSURE)
				this.dataManager.set(ATTAQUE, 0);
		} else {
			if (this.tempsAttaque >= 12 && this.tempsAttaque <= 34)
				this.pouvoir((ServerWorld) this.world, this.tempsAttaque);
			if (this.tempsAttaque >= DUREE_POUVOIR)
				this.dataManager.set(ATTAQUE, 0);
		}
	}

	private boolean aPortee(LivingEntity c, double marge) {
		return this.getDistance(c) - this.getWidth() / 2 - c.getWidth() / 2 < 3.2 + marge;
	}

	private void mordre(LivingEntity c) {
		if (!this.attackEntityAsMob(c))
			return;
		this.playSound(SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, 1.2F, 0.8F);
		switch (this.espece) {
			case SONNETTE :
				c.addPotionEffect(new EffectInstance(Effects.POISON, 100, 0));
				break;
			case BASILIC :
				c.addPotionEffect(new EffectInstance(Effects.POISON, 140, 1));
				break;
			case GLACE :
			case COLLERETTE :
				c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 80, 1));
				break;
			default :
				break;
		}
	}

	/** Position de la gueule. */
	private Vector3d bouche() {
		Vector3d avant = Vector3d.fromPitchYaw(0, this.renderYawOffset);
		return this.getPositionVec().add(avant.scale(this.espece.boucheDevant)).add(0, this.espece.boucheHaut, 0);
	}

	/**
	 * Pouvoirs : a sonnette, souffle de sable brulant qui aveugle ; a plumes, bourrasque qui repousse et souleve ;
	 * basilic, regard qui petrifie ceux qui le regardent ; des glaces, souffle de givre ; a collerette, vague de froid tout autour.
	 */
	private void pouvoir(ServerWorld sw, int t) {
		switch (this.espece) {
			case SONNETTE :
				this.souffle(sw, t, 13, SABLE, ParticleTypes.FLAME, c -> {
					if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 5)) {
						c.setFire(3);
						c.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 60, 0));
					}
				});
				break;
			case PLUMES :
				this.souffle(sw, t, 15, JADE, ParticleTypes.CLOUD, c -> {
					if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 5)) {
						Vector3d d = c.getPositionVec().subtract(this.getPositionVec()).normalize();
						c.setMotion(d.x * 1.1, 0.75, d.z * 1.1);
						c.velocityChanged = true;
					}
				});
				break;
			case BASILIC :
				this.regard(sw, t);
				break;
			case GLACE :
				this.souffle(sw, t, 13, GIVRE, ParticleTypes.ITEM_SNOWBALL, c -> {
					if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 5))
						c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 2));
				});
				break;
			default :
				this.vague(sw, t);
				break;
		}
	}

	private interface Touche {
		void sur(LivingEntity c);
	}

	/** Cible legitime d'une attaque de zone : la cible du moment, ou un joueur non creatif. */
	private boolean vise(LivingEntity c) {
		if (c == this || !c.isAlive() || c instanceof GrandSerpentEntity)
			return false;
		if (c instanceof PlayerEntity && (((PlayerEntity) c).isCreative() || c.isSpectator()))
			return false;
		return c == this.getAttackTarget() || c instanceof PlayerEntity;
	}

	/** Souffle en cone depuis la gueule, vers la cible ; touche toutes les demi-secondes. */
	private void souffle(ServerWorld sw, int t, double portee, IParticleData a, IParticleData b, Touche touche) {
		Vector3d o = this.bouche();
		LivingEntity cible = this.getAttackTarget();
		Vector3d dir = cible != null ? cible.getPositionVec().add(0, cible.getHeight() * 0.5, 0).subtract(o).normalize()
				: Vector3d.fromPitchYaw(15, this.renderYawOffset);
		for (double d = 0.5; d < portee; d += 0.9) {
			Vector3d p = o.add(dir.scale(d));
			double r = 0.1 + d * 0.11;
			sw.spawnParticle(a, p.x, p.y, p.z, 2, r, r, r, 0);
			if (this.rand.nextInt(2) == 0)
				sw.spawnParticle(b, p.x, p.y, p.z, 1, r, r, r, 0.02);
		}
		if (t % 10 != 4)
			return;
		this.playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 1.0F, 0.6F);
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(portee + 4))) {
			if (!this.vise(c) || !this.canEntityBeSeen(c))
				continue;
			Vector3d v = c.getPositionVec().add(0, c.getHeight() * 0.5, 0).subtract(o);
			double l = v.length();
			if (l < portee && (l < 2.5 || v.scale(1 / l).dotProduct(dir) > 0.86))
				touche.sur(c);
		}
	}

	/** Regard du basilic : il ne touche que ceux qui le regardent. Tourner la tete suffit a s'en proteger. */
	private void regard(ServerWorld sw, int t) {
		Vector3d o = this.bouche();
		sw.spawnParticle(VENIN, o.x, o.y + 0.6, o.z, 8, 0.6, 0.3, 0.6, 0);
		if (t % 10 != 4)
			return;
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(18))) {
			if (!this.vise(c) || !this.canEntityBeSeen(c))
				continue;
			Vector3d yeux = c.getEyePosition(1.0F);
			if (c.getLook(1.0F).dotProduct(o.subtract(yeux).normalize()) < 0.6)
				continue;
			for (double k = 0; k <= 1; k += 0.08) {
				Vector3d p = o.add(yeux.subtract(o).scale(k));
				sw.spawnParticle(VENIN, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0);
			}
			if (c.attackEntityFrom(DamageSource.causeMobDamage(this).setDamageBypassesArmor(), 4)) {
				c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 70, 4));
				c.addPotionEffect(new EffectInstance(Effects.MINING_FATIGUE, 100, 2));
				this.world.playSound(null, c.getPosition(), SoundEvents.BLOCK_STONE_PLACE, this.getSoundCategory(), 1.5F, 0.6F);
			}
		}
	}

	/** La collerette s'ouvre d'un coup : un anneau de froid s'elargit autour du serpent. */
	private void vague(ServerWorld sw, int t) {
		double r = 2 + (t - 12) * 0.45;
		for (int i = 0; i < 40; i++) {
			double a = Math.PI * 2 * i / 40;
			sw.spawnParticle(i % 2 == 0 ? GIVRE : ROUGE, this.getPosX() + Math.cos(a) * r, this.getPosY() + 0.5, this.getPosZ() + Math.sin(a) * r, 1, 0.1, 0.3,
					0.1, 0);
		}
		if (t % 4 != 0)
			return;
		AxisAlignedBB zone = this.getBoundingBox().grow(r + 1, 2, r + 1);
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, zone)) {
			double d = this.getDistance(c);
			if (!this.vise(c) || d > r + 1 || d < r - 2.5)
				continue;
			if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 9)) {
				Vector3d v = c.getPositionVec().subtract(this.getPositionVec()).normalize();
				c.setMotion(v.x * 0.9, 0.45, v.z * 0.9);
				c.velocityChanged = true;
				c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 1));
				c.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 160, 0));
			}
		}
	}

	/** Poursuite, morsure au contact, pouvoir a moyenne distance. Le serpent a plumes fond sur sa cible puis reprend de la hauteur. */
	private static class Combat extends Goal {
		private final GrandSerpentEntity s;

		Combat(GrandSerpentEntity s) {
			this.s = s;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			LivingEntity c = s.getAttackTarget();
			return c != null && c.isAlive() && s.canAttack(c);
		}

		@Override
		public void resetTask() {
			LivingEntity c = s.getAttackTarget();
			if (c != null && (!c.isAlive() || !s.canAttack(c)))
				s.setAttackTarget(null);
			s.getNavigator().clearPath();
		}

		@Override
		public void tick() {
			LivingEntity c = s.getAttackTarget();
			if (c == null)
				return;
			s.getLookController().setLookPositionWithEntity(c, 30, 30);
			double d = s.getDistance(c);
			boolean libre = s.getAttaque() == 0;
			if (libre && s.reposPouvoir <= 0 && d < 12 && s.canEntityBeSeen(c))
				s.lancer(2);
			else if (libre && s.reposMorsure <= 0 && s.aPortee(c, 0.4))
				s.lancer(1);
			if (s.espece.vole) {
				// entre deux morsures il tourne au-dessus de sa proie
				if (s.reposMorsure > 0 || !libre) {
					double a = s.ticksExisted * 0.04;
					s.volerVers(c.getPositionVec().add(Math.cos(a) * 7, 4, Math.sin(a) * 7), 0.36);
				} else
					s.volerVers(c.getPositionVec().add(0, -0.4, 0), 0.62);
			} else if (s.getAttaque() == 2 || s.aPortee(c, -1))
				s.getNavigator().clearPath();
			else if (s.ticksExisted % 8 == 0 || s.getNavigator().noPath())
				s.getNavigator().tryMoveToEntityLiving(c, 1.25);
		}
	}

	// ------------------------------------------------------------------ vol du serpent a plumes

	/** Accelere doucement vers un point et tourne le corps dans le sens du vol. */
	private void volerVers(Vector3d but, double vitesse) {
		Vector3d v = but.subtract(this.getPositionVec());
		if (v.length() > 0.5)
			this.setMotion(this.getMotion().scale(0.88).add(v.normalize().scale(vitesse * 0.12)));
		Vector3d m = this.getMotion();
		if (m.x * m.x + m.z * m.z > 0.002) {
			float cap = (float) (MathHelper.atan2(m.z, m.x) * (180 / Math.PI)) - 90F;
			this.rotationYaw = MathHelper.approachDegrees(this.rotationYaw, cap, 6);
			this.renderYawOffset = this.rotationYaw;
		}
	}

	@Override
	public void travel(Vector3d mouvement) {
		if (!this.espece.vole || this.getHealth() <= 0) {
			super.travel(mouvement);
			return;
		}
		if (this.isServerWorld() || this.canPassengerSteer()) {
			this.move(MoverType.SELF, this.getMotion());
			this.setMotion(this.getMotion().scale(0.98));
		}
		this.func_233629_a_(this, false);
	}

	@Override
	public boolean onLivingFall(float distance, float multiplicateur) {
		return !this.espece.vole && super.onLivingFall(distance, multiplicateur);
	}

	/** Vol tranquille : de point en point, 9 a 20 blocs au-dessus du sol. */
	private static class Planer extends Goal {
		private final GrandSerpentEntity s;
		private Vector3d but;
		private int temps;

		Planer(GrandSerpentEntity s) {
			this.s = s;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean shouldExecute() {
			return s.getAttackTarget() == null;
		}

		@Override
		public void tick() {
			if (but == null || --temps <= 0 || s.collidedHorizontally || s.getPositionVec().squareDistanceTo(but) < 16) {
				double x = s.getPosX() + (s.getRNG().nextDouble() - 0.5) * 60, z = s.getPosZ() + (s.getRNG().nextDouble() - 0.5) * 60;
				BlockPos p = new BlockPos(x, s.getPosY(), z);
				if (!s.world.isBlockLoaded(p))
					return;
				but = new Vector3d(x, s.world.getHeight(Heightmap.Type.MOTION_BLOCKING, p.getX(), p.getZ()) + 9 + s.getRNG().nextInt(12), z);
				temps = 300;
			}
			s.volerVers(but, 0.34);
		}
	}

	// ------------------------------------------------------------------ divers

	@Override
	public boolean isPotionApplicable(EffectInstance e) {
		if (e.getPotion() == Effects.POISON && (this.espece == Espece.BASILIC || this.espece == Espece.SONNETTE))
			return false;
		if (e.getPotion() == Effects.SLOWNESS && (this.espece == Espece.GLACE || this.espece == Espece.COLLERETTE))
			return false;
		return super.isPotionApplicable(e);
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return this.espece == Espece.PLUMES ? SoundEvents.ENTITY_PARROT_IMITATE_PHANTOM : SoundEvents.ENTITY_CAT_HISS;
	}

	@Override
	public int getTalkInterval() {
		return 260;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_RAVAGER_HURT;
	}

	/** Il reste le temps de son animation de mort (1,6 s) ; le jeu retire les creatures au bout d'une seconde. */
	@Override
	protected void onDeathUpdate() {
		if (++this.deathTime < 34)
			return;
		this.remove();
		for (int i = 0; i < 20; i++)
			this.world.addParticle(ParticleTypes.POOF, this.getPosXRandom(1.2), this.getPosYRandom(), this.getPosZRandom(1.2), 0, 0.03, 0);
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_RAVAGER_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.6F + this.rand.nextFloat() * 0.1F;
	}

	/** Le corps depasse largement la boite de collision : il ne doit pas disparaitre quand elle sort de l'ecran. */
	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(12, 5, 12);
	}

	// ------------------------------------------------------------------ animations

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		if (this.getHealth() <= 0) {
			event.getController().setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
			return PlayState.CONTINUE;
		}
		boolean bouge = event.isMoving() || this.getMotion().lengthSquared() > 0.01;
		String nom = this.espece.vole ? (bouge ? "fly" : "idle") : event.isMoving() ? "walk" : this.dataManager.get(MENACE) ? "alert" : "idle";
		event.getController().setAnimation(new AnimationBuilder().addAnimation(nom, EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState attaque(AnimationEvent<E> event) {
		int a = this.getAttaque();
		if (a == 0 || this.getHealth() <= 0) {
			event.getController().markNeedsReload();
			return PlayState.STOP;
		}
		event.getController().setAnimation(new AnimationBuilder().addAnimation(a == 1 ? "bite" : "special", EDefaultLoopTypes.PLAY_ONCE));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 8, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 3, this::attaque));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
