package net.mcreator.lemopemod.fennec;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.BossInfo;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.Pose;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import javax.annotation.Nullable;

import java.util.EnumSet;

/**
 * Le ver des sables geant (modele : outils/fennecs/ver.py).
 * <ul>
 * <li>Enfoui, il glisse sous la dune (seule la dune bouge, le sable crepite) : on ne peut pas le blesser.</li>
 * <li>Quand une proie arrive pres de lui, il jaillit (gueule ouverte), mord fort et rugit ; puis il replonge et va ailleurs.</li>
 * <li>Trois tailles (jeune, adulte, ancien) et quatre peaux (dune, os, braise, rouille). Barre de vie de boss.</li>
 * </ul>
 * Se chasse en groupe : c'est quand il est dehors qu'il faut frapper.
 */
public class VerDesSables extends MonsterEntity implements IAnimatable {
	public static final int ENFOUI = 0, SURGIT = 1, DEHORS = 2, PLONGE = 3, BOND = 4;
	public static final byte ANIM_CRI = 74;
	private static final DataParameter<Integer> ETAT = EntityDataManager.createKey(VerDesSables.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> PEAU = EntityDataManager.createKey(VerDesSables.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> TAILLE = EntityDataManager.createKey(VerDesSables.class, DataSerializers.VARINT);
	/** Trois tailles : le plus petit est deja enorme (l'ancien « ancien »), le plus grand fait ~30 blocs de long. */
	private static final float[] ECHELLES = {1.35F, 1.9F, 2.6F};
	/** Le bond (outils/fennecs/anim_desert.py) : 3,5 s ; portee du point de sortie / plongee = 59 px x echelle. */
	public static final int BOND_TICKS = 70;
	private static final double BOND_PORTEE = 59.0 / 16.0;
	private int prochainBond = 100;
	private final AnimationFactory factory = new AnimationFactory(this);
	private final ServerBossInfo barre = new net.mcreator.lemopemod.equilibre.BarreBoss(this, BossInfo.Color.YELLOW, BossInfo.Overlay.NOTCHED_10);
	private int chrono;
	private int criFin;

	public VerDesSables(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 60;
		this.stepHeight = 1.5F;
	}

	public static AttributeModifierMap.MutableAttribute attributs() {
		return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3).createMutableAttribute(Attributes.MAX_HEALTH, 180)
				.createMutableAttribute(Attributes.ARMOR, 8).createMutableAttribute(Attributes.ATTACK_DAMAGE, 12)
				.createMutableAttribute(Attributes.ATTACK_KNOCKBACK, 1.5).createMutableAttribute(Attributes.FOLLOW_RANGE, 32)
				.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0);
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(ETAT, ENFOUI);
		this.dataManager.register(PEAU, 0);
		this.dataManager.register(TAILLE, 1);
	}

	public int getEtat() {
		return this.dataManager.get(ETAT);
	}

	private void setEtat(int e) {
		this.dataManager.set(ETAT, e);
		this.chrono = 0;
		this.recalculateSize();
	}

	public int getPeau() {
		return MathHelper.clamp(this.dataManager.get(PEAU), 0, 3);
	}

	public float echelle() {
		return ECHELLES[MathHelper.clamp(this.dataManager.get(TAILLE), 0, 2)];
	}

	@Override
	public void notifyDataManagerChange(DataParameter<?> key) {
		super.notifyDataManagerChange(key);
		if (ETAT.equals(key) || TAILLE.equals(key))
			this.recalculateSize();
	}

	/** Enfoui, il n'est qu'une bosse de sable ; dehors, une colonne de plusieurs blocs. */
	@Override
	public EntitySize getSize(Pose pose) {
		float k = echelle();
		int e = getEtat();
		if (e == ENFOUI)
			return EntitySize.flexible(2.2F * k, 0.5F);
		if (e == BOND)
			return EntitySize.flexible(2.4F * k, 3.2F * k);
		return EntitySize.flexible(1.9F * k, 5.4F * k);
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
		this.dataManager.set(PEAU, this.rand.nextInt(4));
		int x = this.rand.nextInt(10);
		int t = x < 5 ? 0 : x < 9 ? 1 : 2;
		this.dataManager.set(TAILLE, t);
		this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(150 * ECHELLES[t] * ECHELLES[t]);
		this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(10 * ECHELLES[t]);
		this.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(48);
		this.setHealth(this.getMaxHealth());
		this.recalculateSize();
		return r;
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Peau", this.dataManager.get(PEAU));
		nbt.putInt("Taille", this.dataManager.get(TAILLE));
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.dataManager.set(PEAU, nbt.getInt("Peau"));
		this.dataManager.set(TAILLE, MathHelper.clamp(nbt.contains("Taille") ? nbt.getInt("Taille") : 0, 0, 2));
		this.dataManager.set(ETAT, ENFOUI);
		if (this.hasCustomName())
			this.barre.setName(this.getDisplayName());
	}

	// ------------------------------------------------------------------ intelligence
	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new Chasser());
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, 10, false, false, null));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, FennecEntity.class, 20, false, false, null));
	}

	/** Enfoui : il file vers sa proie sous le sable ; dehors : il mord a portee. */
	class Chasser extends Goal {
		private int cooldown;

		Chasser() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			return getAttackTarget() != null && getAttackTarget().isAlive();
		}

		@Override
		public void tick() {
			LivingEntity t = getAttackTarget();
			if (t == null)
				return;
			double d = getDistanceSq(t);
			int e = getEtat();
			if (e == ENFOUI) {
				double saut = 2 * BOND_PORTEE * echelle();
				if (ticksExisted > prochainBond && d > saut * saut * 0.8 && d < 48 * 48 && rand.nextInt(3) == 0) {
					bondir(t.getPosX(), t.getPosZ());
					return;
				}
				getNavigator().tryMoveToEntityLiving(t, 1.2);
				if (d < 4.5 * 4.5 * echelle() * echelle())
					surgir();
			} else if (e == DEHORS) {
				getNavigator().clearPath();
				getLookController().setLookPositionWithEntity(t, 30F, 30F);
				double portee = 4.8 * echelle();
				if (--this.cooldown <= 0 && d < portee * portee + t.getWidth()) {
					this.cooldown = 24;
					swingArm(Hand.MAIN_HAND);
					attackEntityAsMob(t);
				}
			}
		}
	}

	private void surgir() {
		setEtat(SURGIT);
		this.world.playSound(null, this.getPosX(), this.getPosY(), this.getPosZ(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 3F, 0.5F);
		poussiere(60);
		// ceux qui sont juste au-dessus sont projetes en l'air
		for (LivingEntity l : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(1.5 * echelle(), 2, 1.5 * echelle()), l -> l != this)) {
			l.attackEntityFrom(DamageSource.causeMobDamage(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.6F);
			l.setMotion(l.getMotion().add(0, 0.9, 0));
			l.velocityChanged = true;
		}
	}

	private float bondYaw;

	/**
	 * Le bond : il se place au milieu de l'arc, jaillit derriere (la ou il etait), passe tout entier au-dessus du sable
	 * en un arc immense et replonge devant, la queue en dernier. A la fin, il est enfoui au point de plongee.
	 */
	private void bondir(double vx, double vz) {
		double dx = vx - this.getPosX(), dz = vz - this.getPosZ();
		float yaw = (float) (MathHelper.atan2(dz, dx) * (180D / Math.PI)) - 90F;
		Vector3d centre = devant(yaw, BOND_PORTEE * echelle());
		this.bondYaw = yaw;
		this.rotationYaw = this.prevRotationYaw = this.renderYawOffset = this.rotationYawHead = yaw;
		this.getNavigator().clearPath();
		this.setPositionAndUpdate(centre.x, centre.y, centre.z);
		setEtat(BOND);
		this.prochainBond = this.ticksExisted + 200 + this.rand.nextInt(200);
		this.world.playSound(null, this.getPosX(), this.getPosY(), this.getPosZ(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 4F, 0.4F);
	}

	/** Le point au sol a une distance donnee devant (selon un angle). */
	private Vector3d devant(float yaw, double dist) {
		double r = yaw * Math.PI / 180D;
		double x = this.getPosX() - Math.sin(r) * dist, z = this.getPosZ() + Math.cos(r) * dist;
		int y = this.world.getHeight(net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MathHelper.floor(x), MathHelper.floor(z));
		if (Math.abs(y - this.getPosY()) > 8)
			y = MathHelper.floor(this.getPosY());
		return new Vector3d(x, y, z);
	}

	/** Gerbe de sable et coup de boutoir la ou il creve le sable. */
	private void impact(Vector3d p, float force) {
		float k = echelle();
		if (this.world instanceof ServerWorld) {
			BlockState sable = this.world.getBlockState(new net.minecraft.util.math.BlockPos(p).down());
			if (sable.isAir())
				sable = Blocks.SAND.getDefaultState();
			((ServerWorld) this.world).spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, sable), p.x, p.y + 0.5, p.z, 90, 1.4 * k, 1.2 * k, 1.4 * k, 0.3);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.CLOUD, p.x, p.y + 0.5, p.z, 12, 1.0 * k, 0.5, 1.0 * k, 0.05);
		}
		this.world.playSound(null, p.x, p.y, p.z, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE, 1.6F, 0.5F);
		net.minecraft.util.math.AxisAlignedBB zone = new net.minecraft.util.math.AxisAlignedBB(p.x - 2 * k, p.y - 1, p.z - 2 * k, p.x + 2 * k, p.y + 3 * k, p.z + 2 * k);
		for (LivingEntity l : this.world.getEntitiesWithinAABB(LivingEntity.class, zone, l -> l != this && !(l instanceof VerDesSables))) {
			l.attackEntityFrom(DamageSource.causeMobDamage(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * force);
			l.setMotion(l.getMotion().add((l.getPosX() - p.x) * 0.15, 0.8 + 0.2 * k, (l.getPosZ() - p.z) * 0.15));
			l.velocityChanged = true;
		}
	}

	private void poussiere(int n) {
		if (!(this.world instanceof ServerWorld))
			return;
		BlockState sable = this.world.getBlockState(this.getPosition().down());
		if (sable.isAir())
			sable = Blocks.SAND.getDefaultState();
		float k = echelle();
		((ServerWorld) this.world).spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, sable), this.getPosX(), this.getPosY() + 0.3, this.getPosZ(), n,
				1.2 * k, 0.4, 1.2 * k, 0.15);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (getEtat() == BOND) {
			this.renderYawOffset = this.prevRenderYawOffset = this.rotationYawHead = this.prevRotationYawHead = this.rotationYaw;
		}
		if (this.world.isRemote)
			return;
		this.chrono++;
		int e = getEtat();
		LivingEntity t = this.getAttackTarget();
		if (e != ENFOUI && e != PLONGE && this.ticksExisted % 20 == 0)
			FennecEntity.susAuVer(this, 48);
		if (e == ENFOUI) {
			if (this.ticksExisted % 4 == 0 && this.getMotion().lengthSquared() > 0.002)
				poussiere(6);
			// sans proie, il fait parfois un bond pour se montrer a qui passe (et changer de terrain de chasse)
			if (t == null && this.ticksExisted > this.prochainBond && this.ticksExisted % 20 == 0 && this.rand.nextInt(12) == 0) {
				PlayerEntity p = this.world.getClosestPlayer(this, 56);
				if (p != null && !p.isSpectator()) {
					float yaw = this.rand.nextFloat() * 360F;
					Vector3d v = devant(yaw, 10);
					bondir(v.x, v.z);
				}
			}
		} else if (e == BOND) {
			this.setMotion(0, 0, 0);
			int c = this.chrono;
			float k = echelle();
			if (c == 5)
				impact(devant(this.bondYaw + 180F, BOND_PORTEE * k), 0.7F);
			if (c == 34)
				impact(devant(this.bondYaw, BOND_PORTEE * k), 0.9F);
			if (c > 5 && c < 50 && c % 4 == 0)
				poussiere(4);
			if (c == 18)
				this.world.setEntityState(this, ANIM_CRI);
			if (c >= BOND_TICKS) {
				Vector3d fin = devant(this.bondYaw, BOND_PORTEE * k);
				this.setPositionAndUpdate(fin.x, fin.y, fin.z);
				setEtat(ENFOUI);
			}
		} else if (e == SURGIT) {
			if (this.chrono % 3 == 0)
				poussiere(10);
			if (this.chrono >= 32) {
				setEtat(DEHORS);
				this.world.setEntityState(this, ANIM_CRI);
			}
		} else if (e == DEHORS) {
			this.setMotion(0, Math.min(0, this.getMotion().y), 0);
			boolean loin = t == null || !t.isAlive() || this.getDistanceSq(t) > 9 * 9 * echelle() * echelle();
			if (this.chrono > 260 || (loin && this.chrono > 60)) {
				if (this.rand.nextInt(3) == 0 && t != null) {
					bondir(t.getPosX(), t.getPosZ());
					return;
				}
				setEtat(PLONGE);
				this.world.playSound(null, this.getPosX(), this.getPosY(), this.getPosZ(), SoundEvents.BLOCK_SAND_BREAK, SoundCategory.HOSTILE, 3F, 0.5F);
			} else if (this.chrono % 120 == 60)
				this.world.setEntityState(this, ANIM_CRI);
		} else if (e == PLONGE) {
			this.setMotion(0, Math.min(0, this.getMotion().y), 0);
			if (this.chrono % 3 == 0)
				poussiere(10);
			if (this.chrono >= 24)
				setEtat(ENFOUI);
		}
		this.barre.setPercent(this.getHealth() / this.getMaxHealth());
	}

	@Override
	public void handleStatusUpdate(byte id) {
		if (id == ANIM_CRI) {
			this.criFin = this.ticksExisted + 52;
			this.world.playSound(this.getPosX(), this.getPosY(), this.getPosZ(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 3F, 0.4F, false);
		} else
			super.handleStatusUpdate(id);
	}

	/** Enfoui (ou en train de plonger), il est hors d'atteinte. */
	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		int e = getEtat();
		if ((e == ENFOUI || e == PLONGE) && source != DamageSource.OUT_OF_WORLD) {
			if (e == ENFOUI && source.getTrueSource() instanceof LivingEntity && !this.world.isRemote && this.getAttackTarget() == null)
				this.setAttackTarget((LivingEntity) source.getTrueSource());
			return false;
		}
		if (source == DamageSource.IN_WALL || source == DamageSource.DROWN || source == DamageSource.FALL)
			return false;
		return super.attackEntityFrom(source, amount);
	}

	@Override
	public boolean attackEntityAsMob(Entity cible) {
		boolean ok = super.attackEntityAsMob(cible);
		if (ok && getPeau() == 2)
			cible.setFire(5);
		return ok;
	}

	@Override
	public boolean isImmuneToFire() {
		return getPeau() == 2 || super.isImmuneToFire();
	}

	/** Le corps deborde largement de la boite (bond de ~30 blocs) : on le dessine de loin et meme hors du cadre. */
	@Override
	public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
		double k = echelle();
		return this.getBoundingBox().grow(5 * k, 4 * k, 5 * k);
	}

	@Override
	public boolean isInRangeToRenderDist(double d) {
		return d < 256 * 256;
	}

	@Override
	public boolean canBePushed() {
		return getEtat() == ENFOUI;
	}

	@Override
	public boolean isInvisible() {
		return false;
	}

	@Override
	public boolean canDespawn(double distance) {
		return !this.hasCustomName() && distance > 128 * 128;
	}

	@Override
	protected void dropSpecialItems(DamageSource source, int looting, boolean recentlyHit) {
		super.dropSpecialItems(source, looting, recentlyHit);
		this.entityDropItem(new ItemStack(Items.BONE_BLOCK, 2 + this.rand.nextInt(3 + looting)));
		this.entityDropItem(new ItemStack(Items.PRISMARINE_SHARD, 3 + this.rand.nextInt(4 + looting)));
		if (this.rand.nextInt(3) == 0)
			this.entityDropItem(new ItemStack(Items.NAUTILUS_SHELL));
	}

	// ------------------------------------------------------------------ barre de boss
	@Override
	public void addTrackingPlayer(ServerPlayerEntity p) {
		super.addTrackingPlayer(p);
		this.barre.addPlayer(p);
	}

	@Override
	public void removeTrackingPlayer(ServerPlayerEntity p) {
		super.removeTrackingPlayer(p);
		this.barre.removePlayer(p);
	}

	// ------------------------------------------------------------------ sons
	@Override
	protected SoundEvent getAmbientSound() {
		return getEtat() == ENFOUI ? SoundEvents.BLOCK_SAND_STEP : SoundEvents.ENTITY_RAVAGER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_RAVAGER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_RAVAGER_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.5F / echelle() + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F;
	}

	@Override
	protected float getSoundVolume() {
		return 2.0F;
	}

	// ------------------------------------------------------------------ animations
	@Override
	protected void onDeathUpdate() {
		++this.deathTime;
		if (this.deathTime == 32)
			poussiere(80);
		if (this.deathTime >= 60) {
			this.remove();
			poussiere(80);
		}
	}

	private <E extends IAnimatable> PlayState corps(AnimationEvent<E> event) {
		AnimationController<?> c = event.getController();
		String a;
		if (this.dead || this.getHealth() <= 0)
			a = "death";
		else {
			int e = getEtat();
			a = e == ENFOUI ? "enfoui" : e == SURGIT ? "surgir" : e == PLONGE ? "plonger" : e == BOND ? "bond" : this.ticksExisted < this.criFin ? "cri" : "idle";
		}
		c.setAnimation(new AnimationBuilder().addAnimation(a, a.equals("surgir") || a.equals("plonger") || a.equals("death") || a.equals("bond") ? EDefaultLoopTypes.HOLD_ON_LAST_FRAME
				: a.equals("cri") ? EDefaultLoopTypes.PLAY_ONCE : EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private boolean frappe;
	private long debutFrappe;

	private <E extends IAnimatable> PlayState attaque(AnimationEvent<E> event) {
		if (this.dead || getEtat() != DEHORS)
			return PlayState.STOP;
		if (this.swingProgress > 0f && !this.frappe) {
			this.frappe = true;
			this.debutFrappe = this.world.getGameTime();
			event.getController().markNeedsReload();
			event.getController().setAnimation(new AnimationBuilder().addAnimation("attack", EDefaultLoopTypes.PLAY_ONCE));
		}
		if (this.frappe && this.debutFrappe + 18L <= this.world.getGameTime())
			this.frappe = false;
		return this.frappe ? PlayState.CONTINUE : PlayState.STOP;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "corps", 5, this::corps));
		data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 2, this::attaque));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	/** Un ver ne vient que sur le sable. */
	public static boolean peutApparaitre(EntityType<VerDesSables> t, IServerWorld w, SpawnReason r, net.minecraft.util.math.BlockPos p, java.util.Random rnd) {
		BlockState sol = w.getBlockState(p.down());
		return (sol.getBlock() == Blocks.SAND || sol.getBlock() == Blocks.RED_SANDSTONE || sol.getBlock() == Blocks.SANDSTONE || sol.getBlock() == Blocks.RED_SAND)
				&& rnd.nextInt(4) == 0 && w.getEntitiesWithinAABB(VerDesSables.class, new net.minecraft.util.math.AxisAlignedBB(p).grow(96)).isEmpty();
	}
}
