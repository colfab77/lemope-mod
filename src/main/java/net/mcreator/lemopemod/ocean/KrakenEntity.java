package net.mcreator.lemopemod.ocean;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.BossInfo;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.IParticleData;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.LemopeBossMMO;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Le Kraken, boss de la fosse du lagon. Il derive sans chemin (il est trop grand pour en chercher un) et ne quitte jamais sa fosse.
 * Attaques annoncees : fouet, etreinte, encre, et le tourbillon a mi-vie. Il coule les barques qui passent au-dessus de lui.
 * L'entree en scene, la musique et la fureur sont dans LemopeBoss ; les temps d'impact suivent outils/ocean/anim_ocean.py.
 */
public class KrakenEntity extends MonsterEntity implements IAnimatable {
	private static final DataParameter<Integer> ROBE = EntityDataManager.createKey(KrakenEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Boolean> NAGE = EntityDataManager.createKey(KrakenEntity.class, DataSerializers.BOOLEAN);
	private static final int FOUET = 0, ETREINTE = 1, ENCRE = 2, TOURBILLON = 3;
	private static final String[] GESTES = {"fouet", "etreinte", "encre", "tourbillon"};
	private static final int[] DUREES = {34, 60, 36, 100};
	private static final byte PREMIER_ETAT = 80;
	private static final int DUREE_MORT = 60;
	/** Rayon de sa fosse, hauteur de sa gueule et de son corps, en blocs. */
	private static final double TERRITOIRE = 56, GUEULE = 5.8, CORPS = 19;
	private static final RedstoneParticleData DANGER = new RedstoneParticleData(1.0F, 0.2F, 0.2F, 2.5F);

	private final AnimationFactory factory = new AnimationFactory(this);
	private final ServerBossInfo barre = new net.mcreator.lemopemod.equilibre.BarreBoss(this, BossInfo.Color.BLUE, BossInfo.Overlay.PROGRESS);
	private BlockPos maison;
	private int attaque = -1, temps, pause = 60, nombre, auSec;
	private LivingEntity prise;
	private float vieAvantPrise;

	public KrakenEntity(EntityType<? extends KrakenEntity> type, World world) {
		super(type, world);
		this.experienceValue = 400;
		this.enablePersistence();
		this.barre.setVisible(false);
	}

	/** Une proie : dans l'eau ou sur une barque. Qui reste a terre ne risque rien. */
	private static boolean proie(LivingEntity e) {
		return e.isInWater() || e.getRidingEntity() != null && (e.getRidingEntity() instanceof BoatEntity || e.getRidingEntity().isInWater());
	}

	@Override
	protected void registerGoals() {
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, 10, false, false, KrakenEntity::proie));
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(ROBE, 0);
		this.dataManager.register(NAGE, false);
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	/** 0 des abysses, 1 de corail, 2 spectral (rare). */
	public int getRobe() {
		return this.dataManager.get(ROBE);
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld monde, DifficultyInstance difficulte, SpawnReason raison, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		int x = this.rand.nextInt(100);
		this.dataManager.set(ROBE, x < 60 ? 0 : x < 93 ? 1 : 2);
		return super.onInitialSpawn(monde, difficulte, raison, data, tag);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Robe", getRobe());
		if (this.maison != null)
			nbt.putIntArray("Maison", new int[]{this.maison.getX(), this.maison.getY(), this.maison.getZ()});
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.dataManager.set(ROBE, nbt.getInt("Robe"));
		int[] m = nbt.getIntArray("Maison");
		if (m.length == 3)
			this.maison = new BlockPos(m[0], m[1], m[2]);
	}

	// ------------------------------------------------------------------ vie dans l'eau
	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean isPushedByWater() {
		return false;
	}

	@Override
	public boolean canBePushed() {
		return false;
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	protected boolean isDespawnPeaceful() {
		return false;
	}

	@Override
	public boolean isNonBoss() {
		return false;
	}

	@Override
	public boolean onLivingFall(float distance, float multiplicateur) {
		return false;
	}

	@Override
	public void travel(Vector3d mouvement) {
		if (!this.isInWater()) {
			super.travel(mouvement);
			return;
		}
		if (this.isServerWorld()) {
			this.move(MoverType.SELF, this.getMotion());
			this.setMotion(this.getMotion().scale(0.92));
		}
	}

	private boolean eau(double x, double y, double z) {
		return this.world.getFluidState(new BlockPos(x, y, z)).isTagged(FluidTags.WATER);
	}

	/** Derive vers un point, sans jamais sortir le haut du corps de l'eau. */
	private void deriver(double x, double y, double z, double vitesse) {
		Vector3d d = new Vector3d(x - this.getPosX(), y - this.getPosY(), z - this.getPosZ());
		double n = d.length();
		if (n > 1) {
			double vy = d.y / n;
			if (vy > 0 && !eau(this.getPosX(), this.getPosY() + CORPS * 0.8, this.getPosZ()))
				vy = 0;
			this.setMotion(this.getMotion().add(d.x / n * vitesse, vy * vitesse, d.z / n * vitesse));
		}
	}

	private void regarder(double x, double z, float vitesse) {
		float cap = (float) (MathHelper.atan2(z - this.getPosZ(), x - this.getPosX()) * (180D / Math.PI)) - 90F;
		this.rotationYaw += MathHelper.clamp(MathHelper.wrapDegrees(cap - this.rotationYaw), -vitesse, vitesse);
		this.renderYawOffset = this.rotationYaw;
		this.rotationYawHead = this.rotationYaw;
	}

	private Vector3d devant(double distance, double hauteur) {
		float a = this.rotationYaw * ((float) Math.PI / 180F);
		return new Vector3d(this.getPosX() - MathHelper.sin(a) * distance, this.getPosY() + hauteur, this.getPosZ() + MathHelper.cos(a) * distance);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive() || this.isAIDisabled())
			return;
		if (this.maison == null)
			this.maison = this.getPosition();
		boolean loin = loinDeChezLui(this.getPosX(), this.getPosZ(), TERRITOIRE + 12);
		this.auSec = this.isInWater() ? 0 : this.auSec + 1;
		if (this.auSec > 100 && eau(this.maison.getX(), this.maison.getY() + 1, this.maison.getZ())) {
			this.auSec = 0;
			this.setPositionAndUpdate(this.maison.getX() + 0.5, this.maison.getY(), this.maison.getZ() + 0.5);
		}
		LivingEntity cible = this.getAttackTarget();
		if (cible != null && (!cible.isAlive() || loin || loinDeChezLui(cible.getPosX(), cible.getPosZ(), TERRITOIRE + 24) || !proie(cible) && this.getDistance(cible) > 14)) {
			this.setAttackTarget(null);
			cible = null;
		}
		this.barre.setVisible(cible != null);
		boolean nage = false;
		if (this.attaque < 0) {
			if (cible != null) {
				double h = horizontale(cible);
				regarder(cible.getPosX(), cible.getPosZ(), 5F);
				double y = Math.max(this.maison.getY(), cible.getPosY() - GUEULE);
				if (h > 9 || Math.abs(y - this.getPosY()) > 3)
					deriver(h > 9 ? cible.getPosX() : this.getPosX(), y, h > 9 ? cible.getPosZ() : this.getPosZ(), h > 20 ? 0.035 : 0.02);
				nage = h > 22;
			} else {
				double d = this.getDistanceSq(this.maison.getX() + 0.5, this.maison.getY(), this.maison.getZ() + 0.5);
				if (d > 9) {
					regarder(this.maison.getX(), this.maison.getZ(), 3F);
					deriver(this.maison.getX() + 0.5, this.maison.getY(), this.maison.getZ() + 0.5, 0.02);
				} else if (this.ticksExisted % 100 == 0 && this.getHealth() < this.getMaxHealth())
					this.heal(10F);                                       // personne : il se soigne dans son nid
				nage = d > 200;
			}
		}
		this.dataManager.set(NAGE, nage);
		if (this.attaque >= 0)
			attaquer(cible);
		else if (cible != null && --this.pause <= 0)
			choisir(cible);
	}

	private boolean loinDeChezLui(double x, double z, double rayon) {
		double dx = x - this.maison.getX(), dz = z - this.maison.getZ();
		return dx * dx + dz * dz > rayon * rayon;
	}

	private double horizontale(Entity e) {
		double dx = e.getPosX() - this.getPosX(), dz = e.getPosZ() - this.getPosZ();
		return Math.sqrt(dx * dx + dz * dz);
	}

	// ------------------------------------------------------------------ attaques
	private boolean fureur() {
		return this.getHealth() < this.getMaxHealth() / 2;
	}

	/** Les joueurs a portee, et sa cible quoi qu'elle soit. */
	private List<LivingEntity> proies(double rayon) {
		return this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(rayon), e -> e != this && e.isAlive() && horizontale(e) <= rayon
				&& (e == this.getAttackTarget() || e instanceof PlayerEntity && !((PlayerEntity) e).isCreative() && !e.isSpectator()));
	}

	private void choisir(LivingEntity cible) {
		double d = horizontale(cible);
		if (d > 24) {
			this.pause = 10;
			return;
		}
		if (cible.getRidingEntity() instanceof BoatEntity && d < 16) {
			couler((BoatEntity) cible.getRidingEntity());
			this.pause = 50;
			return;
		}
		this.nombre++;
		int r = this.rand.nextInt(100);
		if (fureur() && this.nombre % 4 == 0)
			commencer(TOURBILLON, "§fTourbillon : nage loin de lui !");
		else if (r < 25)
			commencer(ENCRE, "§fIl crache son encre : recule !");
		else if (r < 60 && d < 20)
			commencer(ETREINTE, "§fIl attrape : frappe fort pour te libérer !");
		else if (d < 18)
			commencer(FOUET, "§fFouet : passe derrière lui !");
		else
			this.pause = 10;
	}

	private void commencer(int quoi, String conseil) {
		this.attaque = quoi;
		this.temps = 0;
		this.prise = null;
		this.world.setEntityState(this, (byte) (PREMIER_ETAT + quoi));
		LemopeBossMMO.notifAutour(this, 32, "§3Le Kraken", conseil);
		this.playSound(SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT, 4F, 0.5F);
	}

	private void couler(BoatEntity barque) {
		LemopeBossMMO.notifAutour(this, 32, "§3Le Kraken", "§fIl broie ta barque !");
		particules(ParticleTypes.SPLASH, barque.getPositionVec(), 80, 1.5);
		this.playSound(SoundEvents.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, 3F, 0.6F);
		for (Entity p : barque.getPassengers())
			if (p instanceof LivingEntity)
				p.attackEntityFrom(DamageSource.causeMobDamage(this), 5F);
		barque.removePassengers();
		barque.attackEntityFrom(DamageSource.causeMobDamage(this), 100F);
	}

	private void particules(IParticleData p, Vector3d ou, int nb, double etendue) {
		((ServerWorld) this.world).spawnParticle(p, ou.x, ou.y, ou.z, nb, etendue, etendue, etendue, 0.05);
	}

	private static void pousser(LivingEntity e, Vector3d v) {
		e.setMotion(v);
		e.velocityChanged = true;
	}

	private void attaquer(@Nullable LivingEntity cible) {
		int t = ++this.temps;
		boolean f = fureur();
		switch (this.attaque) {
			case FOUET :
				if (t < 16 && t % 4 == 0)                               // l'eventail de danger, devant lui
					for (int k = -2; k <= 2; k++) {
						double a = Math.toRadians(this.rotationYaw + k * 14);
						for (int d = 5; d <= 15; d += 2)
							particules(DANGER, new Vector3d(this.getPosX() - Math.sin(a) * d, this.getPosY() + GUEULE, this.getPosZ() + Math.cos(a) * d), 1, 0.1);
					}
				if (t == 18) {
					this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 4F, 0.4F);
					Vector3d face = devant(1, 0).subtract(this.getPositionVec());
					for (LivingEntity e : proies(16)) {
						Vector3d v = new Vector3d(e.getPosX() - this.getPosX(), 0, e.getPosZ() - this.getPosZ()).normalize();
						if (v.dotProduct(face) < 0.8 || Math.abs(e.getPosY() - this.getPosY() - GUEULE) > 9)
							continue;
						e.attackEntityFrom(DamageSource.causeMobDamage(this), f ? 18F : 14F);
						pousser(e, new Vector3d(v.x * 1.2, -0.5, v.z * 1.2));
						particules(ParticleTypes.BUBBLE, e.getPositionVec(), 30, 0.8);
					}
				}
				break;
			case ETREINTE :
				etreindre(t, cible);
				break;
			case ENCRE :
				if (t == 16) {
					this.playSound(SoundEvents.ENTITY_SQUID_SQUIRT, 4F, 0.5F);
					particules(ParticleTypes.SQUID_INK, devant(4, GUEULE), 260, 5);
					for (LivingEntity e : proies(13)) {
						e.addPotionEffect(new EffectInstance(Effects.BLINDNESS, f ? 120 : 80, 0));
						e.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 1));
						e.attackEntityFrom(DamageSource.causeMobDamage(this), 5F);
					}
				}
				break;
			default :
				if (t >= 16 && t < 88)
					tourbillon(t);
				break;
		}
		if (t >= DUREES[this.attaque]) {
			this.attaque = -1;
			this.prise = null;
			this.pause = f ? 35 : 60;
		}
	}

	private void etreindre(int t, @Nullable LivingEntity cible) {
		if (t < 14) {
			if (cible != null)
				regarder(cible.getPosX(), cible.getPosZ(), 6F);
			return;
		}
		if (t == 14) {
			for (LivingEntity e : proies(18))
				if ((this.prise == null || horizontale(e) < horizontale(this.prise)) && Math.abs(e.getPosY() - this.getPosY() - GUEULE) < 12)
					this.prise = e;
			this.vieAvantPrise = this.getHealth();
			if (this.prise != null)
				this.prise.stopRiding();
		}
		if (this.prise == null || t > 52)
			return;
		if (!this.prise.isAlive() || this.vieAvantPrise - this.getHealth() >= 20F) {
			if (this.prise.isAlive()) {                                   // assez blesse : il lache
				Vector3d v = this.prise.getPositionVec().subtract(this.getPositionVec()).normalize();
				pousser(this.prise, new Vector3d(v.x, 0.3, v.z));
				this.playSound(SoundEvents.ENTITY_ELDER_GUARDIAN_HURT, 3F, 0.6F);
			}
			this.prise = null;
			return;
		}
		Vector3d tire = devant(6, GUEULE).subtract(this.prise.getPositionVec());
		pousser(this.prise, tire.length() > 1 ? tire.normalize().scale(Math.min(0.7, tire.length() * 0.2)) : Vector3d.ZERO);
		if (t % 5 == 0)
			particules(ParticleTypes.BUBBLE, this.prise.getPositionVec(), 8, 0.5);
		if (t % 10 == 0 && tire.length() < 4)
			this.prise.attackEntityFrom(DamageSource.causeMobDamage(this), fureur() ? 6F : 4F);
	}

	private void tourbillon(int t) {
		if (t % 4 == 0)
			for (int k = 0; k < 10; k++) {
				double a = t * 0.25 + k * Math.PI / 5, r = 4 + (k % 5) * 3.5;
				particules(ParticleTypes.BUBBLE, new Vector3d(this.getPosX() + Math.cos(a) * r, this.getPosY() + 3 + k, this.getPosZ() + Math.sin(a) * r), 6, 0.4);
			}
		if (t % 20 == 0)
			this.playSound(SoundEvents.BLOCK_BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, 4F, 0.6F);
		if (t % 2 != 0)
			return;
		for (LivingEntity e : proies(22)) {
			if (!e.isInWater())
				continue;
			Vector3d v = new Vector3d(this.getPosX() - e.getPosX(), 0, this.getPosZ() - e.getPosZ());
			double d = v.length();
			v = v.normalize();
			// on peut s'en sortir en nageant : il tire moins fort de loin
			double force = 0.13 * (1 - d / 26);
			pousser(e, e.getMotion().scale(0.8).add(v.x * force - v.z * force * 0.9, 0, v.z * force + v.x * force * 0.9));
			if (t % 20 == 0 && d < 8)
				e.attackEntityFrom(DamageSource.causeMobDamage(this), 5F);
		}
	}

	// ------------------------------------------------------------------ coups recus
	@Override
	public boolean attackEntityFrom(DamageSource source, float degats) {
		if (source == DamageSource.FALL || source == DamageSource.IN_WALL || source == DamageSource.DROWN || source == DamageSource.CACTUS)
			return false;
		Entity qui = source.getTrueSource();
		if (source.isProjectile() && qui != null && this.getDistance(qui) > 26)
			degats *= 0.3F;                                               // ses plaques arretent les fleches tirees de trop loin
		return super.attackEntityFrom(source, degats);
	}

	@Override
	public boolean isPotionApplicable(EffectInstance effet) {
		return effet.getPotion() != Effects.POISON && effet.getPotion() != Effects.LEVITATION && super.isPotionApplicable(effet);
	}

	// ------------------------------------------------------------------ barre de vie
	@Override
	public void addTrackingPlayer(ServerPlayerEntity joueur) {
		super.addTrackingPlayer(joueur);
		this.barre.addPlayer(joueur);
	}

	@Override
	public void removeTrackingPlayer(ServerPlayerEntity joueur) {
		super.removeTrackingPlayer(joueur);
		this.barre.removePlayer(joueur);
	}

	@Override
	public void baseTick() {
		super.baseTick();
		if (!this.world.isRemote)
			this.barre.setPercent(this.getHealth() / this.getMaxHealth());
	}

	// ------------------------------------------------------------------ sons
	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_ELDER_GUARDIAN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_ELDER_GUARDIAN_DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 3F;
	}

	@Override
	protected float getSoundPitch() {
		return 0.45F + this.rand.nextFloat() * 0.1F;
	}

	@Override
	public int getTalkInterval() {
		return 300;
	}

	// ------------------------------------------------------------------ animations
	private int geste = -1, gesteFin;
	private boolean relancer;

	@Override
	@OnlyIn(Dist.CLIENT)
	public void handleStatusUpdate(byte id) {
		int k = id - PREMIER_ETAT;
		if (k < 0 || k >= GESTES.length) {
			super.handleStatusUpdate(id);
			return;
		}
		this.geste = k;
		this.gesteFin = this.ticksExisted + DUREES[k];
		this.relancer = true;
	}

	/** Les bras et les ailerons depassent largement la boite de collision. */
	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(13, 9, 13);
	}

	@Override
	protected void onDeathUpdate() {
		if (++this.deathTime < DUREE_MORT)
			return;
		this.remove();
		for (int i = 0; i < 60; i++)
			this.world.addParticle(ParticleTypes.SQUID_INK, this.getPosXRandom(1), this.getPosYRandom(), this.getPosZRandom(1), 0, 0.05, 0);
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		boolean mort = this.getHealth() <= 0;
		event.getController().setAnimation(new AnimationBuilder().addAnimation(mort ? "death" : this.dataManager.get(NAGE) ? "nage" : "idle",
				mort ? EDefaultLoopTypes.HOLD_ON_LAST_FRAME : EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState gestes(AnimationEvent<E> event) {
		AnimationController<?> c = event.getController();
		if (this.getHealth() <= 0 || this.geste < 0 || this.ticksExisted >= this.gesteFin) {
			c.markNeedsReload();
			return PlayState.STOP;
		}
		if (this.relancer) {
			this.relancer = false;
			c.markNeedsReload();
		}
		c.setAnimation(new AnimationBuilder().addAnimation(GESTES[this.geste], EDefaultLoopTypes.PLAY_ONCE));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 14, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 4, this::gestes));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
