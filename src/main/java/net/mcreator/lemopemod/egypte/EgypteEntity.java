package net.mcreator.lemopemod.egypte;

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

import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.IParticleData;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureAttribute;

import net.mcreator.lemopemod.serpent.GrandSerpentEntity;
import net.mcreator.lemopemod.serpent.Espece;

import javax.annotation.Nullable;

import java.util.List;
import java.util.Iterator;
import java.util.EnumSet;
import java.util.ArrayList;

/**
 * Base du peuple d'Egypte. Deux camps en guerre dans les sables : les vivants (hommes-serpents, feu du soleil), qui
 * gardent leur territoire et previennent avant d'attaquer, et les morts (momies, hierophante, sphinx-scorpion, flamme des
 * ames), qui attaquent a vue. Le grand serpent a sonnette est du cote des vivants.
 * Chaque attaque est un geste : une animation, une duree, et un effet au bon moment ({@link #agir}).
 */
public abstract class EgypteEntity extends MonsterEntity implements IAnimatable {
	/** Un geste : le nom de son animation et sa duree en ticks (outils/egypte/anim_egypte.py). */
	protected static final class Geste {
		final String anim;
		final int duree;

		Geste(String anim, int duree) {
			this.anim = anim;
			this.duree = duree;
		}
	}

	private static final DataParameter<Integer> GESTE = EntityDataManager.createKey(EgypteEntity.class, DataSerializers.VARINT);
	/** Posture de menace des vivants. */
	private static final DataParameter<Boolean> ALERTE = EntityDataManager.createKey(EgypteEntity.class, DataSerializers.BOOLEAN);

	private final AnimationFactory factory = new AnimationFactory(this);
	/** Projectiles de lumiere (soleil ou ame) : de simples particules suivies par celui qui les lance. */
	private final List<Trait> traits = new ArrayList<>();
	private int temps;
	protected int repos = 15;
	private int patience;

	protected EgypteEntity(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.0F;
	}

	// ------------------------------------------------------------------ ce que chaque rang decide
	/** Hommes-serpents : vrai ; morts : faux. Appele des la construction : la reponse ne doit dependre d'aucun champ. */
	public abstract boolean vivant();

	/** Le numero du geste commence a 1. */
	protected abstract Geste geste(int n);

	/** Le geste a lancer contre cette cible, a cette distance (bord a bord), ou 0. Appele quand la creature est prete. */
	protected abstract int choisir(LivingEntity cible, double distance);

	/** Effet du geste en cours, a chaque tick (t commence a 1). */
	protected abstract void agir(ServerWorld sw, int geste, int t);

	/** Distance que la creature cherche a garder (0 : elle va au contact). */
	protected double garde() {
		return 0;
	}

	/** Ticks de repos apres un geste. */
	protected int reposApres(int geste) {
		return 14;
	}

	/** Duree de la mort, en ticks : un peu moins que son animation, sinon le corps se releve. */
	protected int dureeMort() {
		return 27;
	}

	/** Vitesse de course vers la cible. */
	protected double elan() {
		return 1.15;
	}

	// ------------------------------------------------------------------ camps
	/** 1 : du meme camp, -1 : du camp ennemi, 0 : etranger a cette guerre. */
	public int camp(@Nullable Entity e) {
		if (e instanceof EgypteEntity)
			return ((EgypteEntity) e).vivant() == vivant() ? 1 : -1;
		if (e instanceof GrandSerpentEntity && ((GrandSerpentEntity) e).espece == Espece.SONNETTE)
			return vivant() ? 1 : 0;
		return 0;
	}

	protected static boolean intouchable(Entity e) {
		return !e.isAlive() || e.isSpectator() || e instanceof PlayerEntity && ((PlayerEntity) e).isCreative();
	}

	/** Victime legitime d'une attaque de zone : la cible, les joueurs, le camp ennemi, et ceux qui attaquent cette creature. */
	protected boolean vise(LivingEntity c) {
		if (c == this || intouchable(c) || camp(c) == 1)
			return false;
		return c == this.getAttackTarget() || c == this.getRevengeTarget() || camp(c) == -1 || c instanceof PlayerEntity && (!vivant() || this.getAttackTarget() instanceof PlayerEntity)
				|| c instanceof MobEntity && ((MobEntity) c).getAttackTarget() == this;
	}

	@Override
	public boolean isOnSameTeam(Entity e) {
		return camp(e) == 1 || super.isOnSameTeam(e);
	}

	/** Frapper l'un d'eux retourne tous ceux de son camp autour. */
	protected void appeler(LivingEntity ennemi, double rayon) {
		if (intouchable(ennemi) || camp(ennemi) == 1)
			return;
		for (EgypteEntity a : this.world.getEntitiesWithinAABB(EgypteEntity.class, this.getBoundingBox().grow(rayon, 8, rayon)))
			if (a != this && camp(a) == 1 && a.isAlive() && a.getAttackTarget() == null)
				a.setAttackTarget(ennemi);
	}

	// ------------------------------------------------------------------ intelligence
	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(GESTE, 0);
		this.dataManager.register(ALERTE, false);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new Combat());
		this.goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.75));
		this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 14F));
		this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		if (!vivant())
			this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, 10, true, false, null));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, EgypteEntity.class, 10, true, false, e -> camp(e) == -1));
	}

	/** Distance entre les deux bords. */
	protected double ecart(LivingEntity c) {
		double dx = c.getPosX() - this.getPosX(), dz = c.getPosZ() - this.getPosZ();
		return Math.sqrt(dx * dx + dz * dz) - (this.getWidth() + c.getWidth()) / 2;
	}

	/** Cosinus de l'angle entre le corps et cette creature (1 = droit devant). */
	protected double devant(Entity c) {
		double dx = c.getPosX() - this.getPosX(), dz = c.getPosZ() - this.getPosZ();
		double n = Math.max(0.001, Math.sqrt(dx * dx + dz * dz));
		float r = this.renderYawOffset * ((float) Math.PI / 180F);
		return (-MathHelper.sin(r) * dx + MathHelper.cos(r) * dz) / n;
	}

	class Combat extends Goal {
		Combat() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			LivingEntity c = getAttackTarget();
			return c != null && c.isAlive() && canAttack(c);
		}

		@Override
		public void startExecuting() {
			setAggroed(true);
		}

		@Override
		public void resetTask() {
			setAggroed(false);
			getNavigator().clearPath();
			LivingEntity c = getAttackTarget();
			if (c != null && (!c.isAlive() || !canAttack(c)))
				setAttackTarget(null);
		}

		@Override
		public void tick() {
			LivingEntity c = getAttackTarget();
			if (c == null)
				return;
			getLookController().setLookPositionWithEntity(c, 25F, 30F);
			if (enGeste()) {
				getNavigator().clearPath();
				return;
			}
			double d = ecart(c);
			if (repos <= 0) {
				int g = choisir(c, d);
				if (g > 0) {
					lancer(g);
					return;
				}
			}
			double g = garde();
			boolean vu = canEntityBeSeen(c);
			if (g > 0 && d < g * 0.45 && ticksExisted % 10 == 0) {
				// un lanceur de sorts recule quand on l'approche
				Vector3d v = getPositionVec().subtract(c.getPositionVec()).mul(1, 0, 1).normalize().scale(7).add(getPositionVec());
				getNavigator().tryMoveToXYZ(v.x, v.y, v.z, elan());
			} else if (g > 0 && d >= g * 0.45 && d < g && vu)
				getNavigator().clearPath();
			else if (g == 0 && d < 0.6)
				getNavigator().clearPath();
			else if ((g == 0 || d >= g || !vu) && (ticksExisted % 8 == 0 || getNavigator().noPath()))
				getNavigator().tryMoveToEntityLiving(c, elan());
			if (d < 5)
				faceEntity(c, 12, 30);
		}
	}

	/** Les vivants previennent (posture dressee, sonnette), puis attaquent celui qui reste sur leur territoire. */
	private void surveiller() {
		PlayerEntity p = this.getAttackTarget() != null ? null
				: this.world.getClosestPlayer(this.getPosX(), this.getPosY(), this.getPosZ(), 9, e -> !intouchable(e));
		boolean menace = p != null && this.canEntityBeSeen(p);
		if (menace) {
			this.getNavigator().clearPath();
			this.getLookController().setLookPositionWithEntity(p, 30F, 30F);
			if (this.patience % 2 == 0) // le son dure deux secondes
				this.playSound(Lemopemodv2ModElements.sounds.get(new ResourceLocation("lemopemodv2", "sonnette_serpent")), 0.9F, 0.95F + this.rand.nextFloat() * 0.1F);
			if (++this.patience == 1)
				this.playSound(SoundEvents.ENTITY_CAT_HISS, 1.4F, 0.6F);
			else if (this.patience > 6) {
				this.patience = 0;
				this.setAttackTarget(p);
				appeler(p, 16);
			}
		} else
			this.patience = Math.max(0, this.patience - 1);
		this.dataManager.set(ALERTE, menace);
	}

	// ------------------------------------------------------------------ gestes
	public boolean enGeste() {
		return this.dataManager.get(GESTE) != 0;
	}

	public void lancer(int g) {
		this.dataManager.set(GESTE, g);
		this.temps = 0;
		this.getNavigator().clearPath();
		debut(g);
	}

	/** Son ou reglage au debut d'un geste. */
	protected void debut(int g) {
	}

	/** Vitesse a laquelle la creature se tourne vers sa cible pendant un geste. */
	protected float suivi(int geste, int t) {
		return 10;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive())
			return;
		if (this.repos > 0)
			this.repos--;
		int g = this.dataManager.get(GESTE);
		if (g != 0) {
			int t = ++this.temps;
			LivingEntity c = this.getAttackTarget();
			if (c != null)
				this.faceEntity(c, suivi(g, t), 30);
			agir((ServerWorld) this.world, g, t);
			if (t >= geste(g).duree) {
				this.dataManager.set(GESTE, 0);
				this.repos = reposApres(g);
			}
		}
		for (Iterator<Trait> i = this.traits.iterator(); i.hasNext();)
			if (!i.next().avancer((ServerWorld) this.world))
				i.remove();
		if (vivant() && this.ticksExisted % 20 == this.getEntityId() % 20)
			surveiller();
	}

	protected float force() {
		return (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
	}

	/** Coup d'arme devant soi : touche la cible et ceux qui sont colles a elle. Renvoie ceux qui ont ete blesses. */
	protected List<LivingEntity> faucher(double portee, double angle, float degats) {
		List<LivingEntity> touches = new ArrayList<>();
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(portee, 1.5, portee)))
			if (vise(c) && ecart(c) < portee && devant(c) > angle && this.canEntityBeSeen(c) && c.attackEntityFrom(DamageSource.causeMobDamage(this), degats))
				touches.add(c);
		this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.2F, 0.7F);
		return touches;
	}

	protected void repousser(LivingEntity c, double loin, double haut) {
		Vector3d d = new Vector3d(c.getPosX() - this.getPosX(), 0, c.getPosZ() - this.getPosZ()).normalize();
		c.setMotion(d.x * loin, haut, d.z * loin);
		c.velocityChanged = true;
	}

	/** Un point du modele : devant, a gauche et en haut (blocs), selon l'orientation du corps. */
	protected Vector3d point(double devant, double gauche, double haut) {
		float r = this.renderYawOffset * ((float) Math.PI / 180F);
		double s = MathHelper.sin(r), c = MathHelper.cos(r);
		return new Vector3d(this.getPosX() - s * devant + c * gauche, this.getPosY() + haut, this.getPosZ() + c * devant + s * gauche);
	}

	/** Anneau de particules au sol, de rayon r. */
	protected void anneau(ServerWorld sw, IParticleData p, double r, int n, double haut) {
		for (int i = 0; i < n; i++) {
			double a = Math.PI * 2 * i / n;
			sw.spawnParticle(p, this.getPosX() + Math.cos(a) * r, this.getPosY() + haut, this.getPosZ() + Math.sin(a) * r, 1, 0.1, 0.1, 0.1, 0.02);
		}
	}

	/** Lance un trait de lumiere vers la cible. On l'evite en faisant un pas de cote. */
	protected void tirer(Vector3d depart, LivingEntity cible, double vitesse, float degats, double ecart) {
		// cible collee a lui : le trait part du corps, sinon il naitrait derriere elle
		if (ecart(cible) < 1.5)
			depart = this.getPositionVec().add(0, this.getHeight() * 0.6, 0);
		Vector3d d = cible.getPositionVec().add(0, cible.getHeight() * 0.55, 0).subtract(depart).normalize();
		d = d.add((this.rand.nextDouble() - 0.5) * ecart, (this.rand.nextDouble() - 0.5) * ecart * 0.5, (this.rand.nextDouble() - 0.5) * ecart).normalize();
		this.traits.add(new Trait(depart, d.scale(vitesse), degats));
	}

	private final class Trait {
		private Vector3d p;
		private final Vector3d v;
		private final float degats;
		private int vie = 45;

		Trait(Vector3d p, Vector3d v, float degats) {
			this.p = p;
			this.v = v;
			this.degats = degats;
		}

		boolean avancer(ServerWorld sw) {
			Vector3d q = p.add(v);
			boolean mur = sw.rayTraceBlocks(new RayTraceContext(p, q, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, EgypteEntity.this)).getType() != RayTraceResult.Type.MISS;
			IParticleData feu = vivant() ? ParticleTypes.FLAME : ParticleTypes.SOUL_FIRE_FLAME;
			for (double k = 0; k < 1; k += 0.25) {
				Vector3d x = p.add(v.scale(k));
				sw.spawnParticle(feu, x.x, x.y, x.z, 3, 0.12, 0.12, 0.12, 0.005);
			}
			if (mur) {
				sw.spawnParticle(feu, p.x, p.y, p.z, 14, 0.2, 0.2, 0.2, 0.06);
				return false;
			}
			for (LivingEntity c : sw.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(p, q).grow(0.45))) {
				if (!vise(c))
					continue;
				if (c.attackEntityFrom(DamageSource.causeMobDamage(EgypteEntity.this).setProjectile().setMagicDamage(), degats)) {
					if (vivant())
						c.setFire(4);
					else
						c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 0));
				}
				sw.spawnParticle(feu, q.x, q.y, q.z, 20, 0.3, 0.3, 0.3, 0.08);
				sw.playSound(null, q.x, q.y, q.z, SoundEvents.ENTITY_BLAZE_HURT, getSoundCategory(), 1F, vivant() ? 1.2F : 0.6F);
				return false;
			}
			p = q;
			return --vie > 0;
		}
	}

	// ------------------------------------------------------------------ blessures
	/** Part des degats arretee par le bouclier quand le coup vient de face et que le bras est libre. */
	protected float bouclier() {
		return 0;
	}

	/** Les bandelettes brulent : les morts craignent le feu. */
	protected boolean craintLeFeu() {
		return !vivant();
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		Entity src = source.getTrueSource();
		if (src != null && src != this && camp(src) == 1)
			return false;
		if (!this.world.isRemote) {
			if (craintLeFeu() && (source.isFireDamage() || source.getImmediateSource() != null && source.getImmediateSource().isBurning()))
				amount *= 1.6F;
			Entity coup = source.getImmediateSource();
			if (bouclier() > 0 && coup != null && !enGeste() && !source.isUnblockable() && devant(coup) > 0.3) {
				amount *= 1 - bouclier();
				this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1F, 0.8F);
			}
		}
		boolean ok = super.attackEntityFrom(source, amount);
		if (ok && !this.world.isRemote && src instanceof LivingEntity)
			appeler((LivingEntity) src, 20);
		return ok;
	}

	@Override
	public CreatureAttribute getCreatureAttribute() {
		return vivant() ? CreatureAttribute.UNDEFINED : CreatureAttribute.UNDEAD;
	}

	@Override
	public boolean isPotionApplicable(EffectInstance e) {
		// les cobras sont immunises contre leur venin (les morts le sont deja)
		return !(vivant() && e.getPotion() == Effects.POISON) && super.isPotionApplicable(e);
	}

	/** La creature reste le temps de son animation de mort. */
	@Override
	protected void onDeathUpdate() {
		if (++this.deathTime < dureeMort())
			return;
		this.remove();
		for (int i = 0; i < 20; i++)
			this.world.addParticle(vivant() ? ParticleTypes.POOF : ParticleTypes.SOUL, this.getPosXRandom(1.2), this.getPosYRandom(), this.getPosZRandom(1.2), 0, 0.04, 0);
	}

	// ------------------------------------------------------------------ divers
	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return vivant() ? SoundEvents.ENTITY_CAT_HISS : SoundEvents.ENTITY_HUSK_AMBIENT;
	}

	@Override
	public int getTalkInterval() {
		return 220;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return vivant() ? SoundEvents.ENTITY_RAVAGER_HURT : SoundEvents.ENTITY_HUSK_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return vivant() ? SoundEvents.ENTITY_RAVAGER_DEATH : SoundEvents.ENTITY_HUSK_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return (vivant() ? 1.4F : 0.7F) + this.rand.nextFloat() * 0.1F;
	}

	/** Les armes, la queue et les ailes depassent la boite de collision. */
	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(3, 2.5, 3);
	}

	// ------------------------------------------------------------------ animations
	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		if (this.getHealth() <= 0) {
			event.getController().setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
			return PlayState.CONTINUE;
		}
		event.getController().setAnimation(new AnimationBuilder().addAnimation(event.isMoving() ? marche() : this.dataManager.get(ALERTE) ? "alert" : "idle", EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	protected String marche() {
		return "walk";
	}

	private <E extends IAnimatable> PlayState geste(AnimationEvent<E> event) {
		int g = this.dataManager.get(GESTE);
		if (g == 0 || this.getHealth() <= 0) {
			event.getController().markNeedsReload();
			return PlayState.STOP;
		}
		event.getController().setAnimation(new AnimationBuilder().addAnimation(geste(g).anim, EDefaultLoopTypes.PLAY_ONCE));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 6, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 2, this::geste));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
