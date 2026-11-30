package net.mcreator.lemopemod.rat;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.merchant.villager.AbstractVillagerEntity;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Base commune de la tribu des rats : variante de pelage et de vetements (12 combinaisons),
 * solidarite de la tribu, immunite au poison, animations (debout au repos, a quatre pattes en courant).
 */
public abstract class RatTribuEntity extends MonsterEntity implements IAnimatable {
	/** 4 pelages (noir, gris, brun, blanc) x 3 vetements (vert, rouge, sable). */
	public static final int NB_VARIANTES = 12;
	private static final DataParameter<Integer> VARIANTE = EntityDataManager.createKey(RatTribuEntity.class, DataSerializers.VARINT);
	/** En combat (synchronise) : il court alors a quatre pattes. */
	private static final DataParameter<Boolean> COMBAT = EntityDataManager.createKey(RatTribuEntity.class, DataSerializers.BOOLEAN);

	public static final byte ANIM_TIR = 70, ANIM_RECHARGE = 71, ANIM_SORT = 72, ANIM_BLOQUE = 73;

	private final AnimationFactory factory = new AnimationFactory(this);

	protected RatTribuEntity(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 6;
	}

	/** Nom de l'animation de corps a corps. */
	protected String animAttaque() {
		return "attack";
	}

	/** Animation quand il ne bouge pas. */
	protected String animRepos() {
		return "idle";
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(VARIANTE, 0);
		this.dataManager.register(COMBAT, false);
	}

	public int getVariante() {
		return Math.floorMod(this.dataManager.get(VARIANTE), NB_VARIANTES);
	}

	public void setVariante(int v) {
		this.dataManager.set(VARIANTE, Math.floorMod(v, NB_VARIANTES));
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Variante", getVariante());
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		setVariante(nbt.getInt("Variante"));
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
		setVariante(this.rand.nextInt(NB_VARIANTES));
		return r;
	}

	/** Les buts de base ; chaque classe ajoute son attaque en priorite 1-3. */
	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 0.8));
		this.goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 10F));
		this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, RatTribuEntity.class));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillagerEntity.class, false));
	}

	public static boolean estRat(Entity e) {
		return e instanceof RatTribuEntity;
	}

	@Override
	public boolean isOnSameTeam(Entity other) {
		return estRat(other) || super.isOnSameTeam(other);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		Entity src = source.getTrueSource();
		if (estRat(src))
			return false; // pas de tirs amis dans la tribu
		boolean ok = super.attackEntityFrom(source, amount);
		if (ok && src instanceof LivingEntity && !this.world.isRemote)
			appelerLaTribu((LivingEntity) src);
		return ok;
	}

	/** Toute la tribu autour se retourne contre celui qui frappe un des siens. */
	protected void appelerLaTribu(LivingEntity agresseur) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		List<RatTribuEntity> autour = this.world.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(16, 6, 16));
		for (RatTribuEntity r : autour)
			if (r != this && r.getAttackTarget() == null)
				r.setAttackTarget(agresseur);
	}

	/** Les rats de la peste ne craignent pas le poison (les potions du chaman eclaboussent sans danger). */
	@Override
	public boolean isPotionApplicable(EffectInstance effect) {
		return effect.getPotion() != Effects.POISON && super.isPotionApplicable(effect);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (!this.world.isRemote)
			this.dataManager.set(COMBAT, this.getAttackTarget() != null && this.getAttackTarget().isAlive());
	}

	public boolean enCombat() {
		return this.dataManager.get(COMBAT);
	}

	/** Le rat est-il dans le dos de sa cible ? */
	public boolean estDansLeDos(LivingEntity cible) {
		Vector3d regard = cible.getLook(1.0F);
		Vector3d versMoi = this.getPositionVec().subtract(cible.getPositionVec());
		versMoi = new Vector3d(versMoi.x, 0, versMoi.z).normalize();
		return new Vector3d(regard.x, 0, regard.z).normalize().dotProduct(versMoi) < -0.35;
	}

	// ------------------------------------------------------------------ sons de rat
	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_SILVERFISH_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_SILVERFISH_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_SILVERFISH_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.72F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.12F;
	}

	@Override
	public int getTalkInterval() {
		return 160;
	}

	// ------------------------------------------------------------------ animations
	private String speciale = "";
	private int specialeFin;
	private boolean frappe;
	private long debutFrappe;

	@Override
	public void handleStatusUpdate(byte id) {
		String nom = id == ANIM_TIR ? "tir" : id == ANIM_RECHARGE ? "recharge" : id == ANIM_SORT ? "sort" : id == ANIM_BLOQUE ? "bloque" : null;
		if (nom != null) {
			this.speciale = nom;
			this.specialeFin = this.ticksExisted + (id == ANIM_RECHARGE ? 40 : id == ANIM_TIR ? 28 : id == ANIM_SORT ? 24 : 14);
		} else
			super.handleStatusUpdate(id);
	}

	/** La mort dure un peu plus pour laisser tomber le rat. */
	@Override
	protected void onDeathUpdate() {
		++this.deathTime;
		if (this.deathTime >= 28) {
			this.remove();
			for (int i = 0; i < 12; ++i)
				this.world.addParticle(net.minecraft.particles.ParticleTypes.POOF, this.getPosXRandom(1.0D), this.getPosYRandom(), this.getPosZRandom(1.0D),
						0, 0.02, 0);
		}
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		AnimationController<?> c = event.getController();
		if (this.dead || this.getHealth() <= 0) {
			c.setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
			return PlayState.CONTINUE;
		}
		if (this.getRidingEntity() != null) {
			c.setAnimation(new AnimationBuilder().addAnimation("monte", EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}
		if (event.isMoving()) {
			c.setAnimation(new AnimationBuilder().addAnimation(this.enCombat() ? "run" : "walk", EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}
		c.setAnimation(new AnimationBuilder().addAnimation(animRepos(), EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState attaque(AnimationEvent<E> event) {
		if (this.dead || this.ticksExisted < this.specialeFin)
			return PlayState.STOP;
		if (getSwingProgress(event.getPartialTick()) > 0f && !this.frappe) {
			this.frappe = true;
			this.debutFrappe = this.world.getGameTime();
			event.getController().markNeedsReload();
			event.getController().setAnimation(new AnimationBuilder().addAnimation(animAttaque(), EDefaultLoopTypes.PLAY_ONCE));
		}
		if (this.frappe && this.debutFrappe + 14L <= this.world.getGameTime())
			this.frappe = false;
		return this.frappe ? PlayState.CONTINUE : PlayState.STOP;
	}

	private String joue = "";

	private <E extends IAnimatable> PlayState special(AnimationEvent<E> event) {
		if (this.dead || this.ticksExisted >= this.specialeFin) {
			this.joue = "";
			event.getController().markNeedsReload();
			return PlayState.STOP;
		}
		if (!this.speciale.equals(this.joue)) {
			this.joue = this.speciale;
			event.getController().markNeedsReload();
		}
		event.getController().setAnimation(new AnimationBuilder().addAnimation(this.speciale, EDefaultLoopTypes.PLAY_ONCE));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 4, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, "attaque", 2, this::attaque));
		data.addAnimationController(new AnimationController<>(this, "special", 2, this::special));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
