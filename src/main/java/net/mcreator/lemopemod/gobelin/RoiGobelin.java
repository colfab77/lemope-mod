package net.mcreator.lemopemod.gobelin;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.BossInfo;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;

/**
 * Le Roi des gobelins, boss des camps royaux.
 * <ul>
 * <li>Coup de hachoir ; balayage tout autour quand on le serre ; bond et seisme quand on garde ses distances.</li>
 * <li>Il siffle ses larbins aux deux tiers et au tiers de sa vie. L'entree en scene, la musique et la fureur a mi-vie sont dans
 * LemopeBoss.</li>
 * </ul>
 */
public class RoiGobelin extends Gobelin {
	private static final byte BALAYAGE = ANIM_TIR, SEISME = ANIM_SORT;
	private final ServerBossInfo barre = new net.mcreator.lemopemod.equilibre.BarreBoss(this, BossInfo.Color.RED, BossInfo.Overlay.NOTCHED_10);
	private int reposBalayage = 60, reposSeisme = 120;
	/** Nombre de fois ou il a deja appele du renfort (0 a 2). */
	private int appels;

	public RoiGobelin(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world, 120);
	}

	@Override
	protected int nbVariantes() {
		return 1;
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(2, new Frapper(this, 1.15));
	}

	@Override
	protected int dureeAttaque() {
		return 20;
	}

	@Override
	protected int delaiCoup() {
		return 9;
	}

	@Override
	protected int cadence() {
		return 30;
	}

	@Override
	protected double allonge() {
		return 3.6;
	}

	@Override
	protected int dureeSpeciale(byte id) {
		return id == BALAYAGE ? 30 : id == SEISME ? 36 : super.dureeSpeciale(id);
	}

	private float force() {
		return (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		appelerLeClan(agresseur, 48);
	}

	// ------------------------------------------------------------------ combat
	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive())
			return;
		this.reposBalayage--;
		this.reposSeisme--;
		if (enGeste()) {
			this.getNavigator().clearPath();
			return;
		}
		LivingEntity c = this.getAttackTarget();
		if (c == null || !c.isAlive())
			return;
		float vie = this.getHealth() / this.getMaxHealth();
		if (this.appels < 2 && vie < (this.appels == 0 ? 0.66F : 0.33F)) {
			this.appels++;
			siffler(c);
			return;
		}
		double d = this.getDistance(c) - (this.getWidth() + c.getWidth()) / 2;
		if (this.reposBalayage <= 0 && d < 3 && this.rand.nextInt(8) == 0) {
			this.reposBalayage = 110;
			preparer(c, BALAYAGE, 14);
			this.playSound(SoundEvents.ENTITY_RAVAGER_ATTACK, 2F, 0.6F);
		} else if (this.reposSeisme <= 0 && d > 2.5 && d < 11 && this.isOnGround() && this.canEntityBeSeen(c)) {
			this.reposSeisme = vie < 0.33F ? 120 : 190;
			preparer(c, SEISME, 18);
			this.playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 2F, 0.6F);
		}
	}

	@Override
	protected void lacher(byte anim, LivingEntity cible) {
		if (anim == BALAYAGE)
			balayer();
		else if (anim == SEISME)
			seisme();
	}

	private boolean epargne(LivingEntity l) {
		return !l.isAlive() || memeCamp(l) || l instanceof PlayerEntity && (((PlayerEntity) l).isCreative() || l.isSpectator());
	}

	private void balayer() {
		for (LivingEntity l : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(3.4, 0.5, 3.4), l -> !epargne(l)))
			if (l.attackEntityFrom(DamageSource.causeMobDamage(this), force() * 0.8F))
				repousser(l, 1.3, 0.45);
		if (this.world instanceof ServerWorld)
			for (int i = 0; i < 16; i++) {
				double a = i * Math.PI / 8;
				((ServerWorld) this.world).spawnParticle(ParticleTypes.SWEEP_ATTACK, this.getPosX() + Math.cos(a) * 3.2, this.getPosY() + 1.2,
						this.getPosZ() + Math.sin(a) * 3.2, 1, 0, 0, 0, 0);
			}
		this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 2F, 0.5F);
	}

	/** L'onde court au sol sur six blocs : qui saute au bon moment passe au-dessus. */
	private void seisme() {
		for (LivingEntity l : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(6, 1, 6), l -> !epargne(l) && l.isOnGround())) {
			double d = this.getDistance(l);
			if (d < 7 && l.attackEntityFrom(DamageSource.causeMobDamage(this), force() * (d < 4 ? 1.0F : 0.6F)))
				repousser(l, 0.6, 0.75);
		}
		if (this.world instanceof ServerWorld)
			for (int r = 2; r <= 6; r += 2)
				for (int i = 0; i < r * 6; i++) {
					double a = i * Math.PI * 2 / (r * 6);
					((ServerWorld) this.world).spawnParticle(ParticleTypes.POOF, this.getPosX() + Math.cos(a) * r, this.getPosY() + 0.2, this.getPosZ() + Math.sin(a) * r, 1,
							0.1, 0.05, 0.1, 0.03);
				}
		this.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE, 1.6F, 0.6F);
	}

	private void repousser(LivingEntity l, double loin, double haut) {
		Vector3d d = new Vector3d(l.getPosX() - this.getPosX(), 0, l.getPosZ() - this.getPosZ()).normalize();
		l.setMotion(d.x * loin, haut, d.z * loin);
		l.velocityChanged = true;
	}

	/** Quatre larbins sortent de terre autour de lui. */
	private void siffler(LivingEntity cible) {
		preparer(cible, ANIM_CRI, 0);
		this.playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 2.5F, 0.8F);
		if (!(this.world instanceof ServerWorld))
			return;
		ServerWorld sw = (ServerWorld) this.world;
		for (int i = 0; i < 4; i++) {
			Gobelin g = Gobelins.larbin.create(sw);
			if (g == null)
				return;
			double a = i * Math.PI / 2 + 0.6;
			g.setLocationAndAngles(this.getPosX() + MathHelper.cos((float) a) * 2.6, this.getPosY() + 0.2, this.getPosZ() + MathHelper.sin((float) a) * 2.6, this.rotationYaw, 0F);
			if (!sw.hasNoCollisions(g))
				g.setLocationAndAngles(this.getPosX(), this.getPosY() + 0.2, this.getPosZ(), this.rotationYaw, 0F);
			g.onInitialSpawn((IServerWorld) sw, sw.getDifficultyForLocation(g.getPosition()), SpawnReason.MOB_SUMMONED, null, null);
			sw.addEntity(g);
			aider(g, cible);
			sw.spawnParticle(ParticleTypes.POOF, g.getPosX(), g.getPosY() + 0.4, g.getPosZ(), 10, 0.3, 0.4, 0.3, 0.02);
		}
	}

	// ------------------------------------------------------------------ boss
	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Appels", this.appels);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.appels = nbt.getInt("Appels");
		if (this.hasCustomName())
			this.barre.setName(this.getDisplayName());
	}

	@Override
	protected void updateAITasks() {
		super.updateAITasks();
		this.barre.setPercent(this.getHealth() / this.getMaxHealth());
	}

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

	@Override
	public boolean isNonBoss() {
		return false;
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	protected float getSoundVolume() {
		return 1.6F;
	}

	@Override
	protected float getSoundPitch() {
		return 0.6F + this.rand.nextFloat() * 0.1F;
	}

	@Override
	protected boolean hobgobelin() {
		return true;
	}
}
