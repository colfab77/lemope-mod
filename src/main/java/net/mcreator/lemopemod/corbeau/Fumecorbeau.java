package net.mcreator.lemopemod.corbeau;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.FlyingPathNavigator;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.controller.FlyingMovementController;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.dragon.DragonTouches;

import javax.annotation.Nullable;

import java.util.EnumSet;

/**
 * Le Fumecorbeau, corbeau geant des pillards : ses plumes brulent au bout et sa queue se defait en fumee.
 * Avec un pillard, il depose son cavalier pres de la proie ou tourne au-dessus d'elle et pique. Sans cavalier il se pose, calme :
 * il reste une minute, le temps de l'apprivoiser a la viande, puis s'evapore. Selle, il vole avec le joueur.
 */
public class Fumecorbeau extends MontureTribu {
	/** Un joueur assis a le bassin a cette hauteur au-dessus de son point d'attache. */
	static final double ASSISE = 0.30D;
	/** Dessus de la selle du modele (outils/corbeaux/corbeau_geant.py), en blocs. */
	private static final double SELLE = 3.12D, RECUL = 0.07D;
	/** Une chance sur six par morceau de viande. */
	private static final int DIFFICULTE = 6;
	/** Temps d'attente d'un corbeau dont le cavalier est tombe (ticks). */
	private static final int ATTENTE = 1200;
	private static final DataParameter<Boolean> VOL = EntityDataManager.createKey(Fumecorbeau.class, DataSerializers.BOOLEAN);
	private int enLAir, depart, montee;
	/** Point vise en vol et vitesse (blocs par tick) ; null = pas de vol dirige. */
	@Nullable
	private Vector3d cap;
	private double allure;

	public Fumecorbeau(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.moveController = new FlyingMovementController(this, 12, false);
		this.experienceValue = 18;
	}

	/** Recherche de chemin de vol bornee : la bete est grande, chaque noeud coute cher. */
	@Override
	protected PathNavigator createNavigator(World world) {
		FlyingPathNavigator n = new FlyingPathNavigator(this, world) {
			@Override
			protected PathFinder getPathFinder(int noeuds) {
				return super.getPathFinder(Math.min(noeuds, 240));
			}
		};
		n.setCanOpenDoors(false);
		n.setCanSwim(false);
		n.setCanEnterDoors(true);
		return n;
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(VOL, false);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(0, new Emporter());
		this.goalSelector.addGoal(1, new Assaut());
	}

	// ------------------------------------------------------------------ plumages : noir (braise), gris (corneille), blanc (tres rare)
	@Override
	protected int nbVariantes() {
		return 3;
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
		int x = this.rand.nextInt(100);
		setVariante(x < 64 ? 0 : x < 95 ? 1 : 2);
		return r;
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Depart", this.depart);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.depart = nbt.getInt("Depart");
	}

	// ------------------------------------------------------------------ camps
	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (PillardEntity.duPeuple(e))
			return PillardEntity.allies(this, (RatTribuEntity) e);
		if (e instanceof RatTribuEntity && sauvage())
			return false;
		return super.memeCamp(e);
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		PillardEntity.appelerLePeuple(this, agresseur, 24);
	}

	@Override
	public boolean isPotionApplicable(EffectInstance effet) {
		return effet.getPotion() != Effects.BLINDNESS && effet.getPotion() != Effects.SLOWNESS && super.isPotionApplicable(effet);
	}

	@Override
	public boolean canDespawn(double distance) {
		return sauvage() && !(this.getControllingPassenger() instanceof PlayerEntity) && distance > 96 * 96;
	}

	@Nullable
	private PillardEntity pilote() {
		Entity e = getControllingPassenger();
		return e instanceof PillardEntity ? (PillardEntity) e : null;
	}

	/** Un voleur en fuite peut sauter dessus. */
	boolean attendCavalier() {
		return this.isAlive() && sauvage() && !this.isBeingRidden();
	}

	// ------------------------------------------------------------------ fumee
	static void fumee(Entity e, int n) {
		if (!(e.world instanceof ServerWorld))
			return;
		ServerWorld sw = (ServerWorld) e.world;
		double l = e.getWidth() * 0.5, h = e.getHeight() * 0.4;
		sw.spawnParticle(ParticleTypes.LARGE_SMOKE, e.getPosX(), e.getPosYHeight(0.5), e.getPosZ(), n, l, h, l, 0.03);
		sw.spawnParticle(ParticleTypes.FLAME, e.getPosX(), e.getPosYHeight(0.5), e.getPosZ(), n / 5, l, h, l, 0.02);
	}

	/** Toute l'equipe s'evapore. */
	private void partirEnFumee() {
		this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_PHANTOM_FLAP, SoundCategory.HOSTILE, 2F, 0.5F);
		PillardEntity p = pilote();
		if (p != null)
			p.partirEnFumee();
		fumee(this, 120);
		this.remove();
	}

	@Override
	protected void onDeathUpdate() {
		if (this.world.isRemote && this.deathTime > 12)
			for (int i = 0; i < 9; i++)
				this.world.addParticle(i < 2 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE, this.getPosXRandom(1.0), this.getPosYRandom(), this.getPosZRandom(1.0), 0, 0.06, 0);
		super.onDeathUpdate();
	}

	// ------------------------------------------------------------------ vol dirige (pillard ou combat)
	private void viser(double x, double y, double z, double vitesse) {
		this.cap = new Vector3d(x, y, z);
		this.allure = vitesse;
	}

	private void voler() {
		Vector3d v = this.cap.subtract(this.getPositionVec());
		double d = v.length();
		Vector3d m = this.getMotion();
		if (d > 0.2)
			m = m.scale(0.86).add(v.scale(Math.min(this.allure, d * 0.2) / d * 0.14));
		if (this.collidedHorizontally && this.getPosY() < this.cap.y + 6)  // il passe par-dessus l'obstacle, sans grimper sans fin
			m = new Vector3d(m.x, Math.max(m.y, 0.35), m.z);
		this.setNoGravity(true);
		this.fallDistance = 0;
		this.setMotion(m);
		this.move(MoverType.SELF, m);
		if (m.x * m.x + m.z * m.z > 0.004) {
			float lacet = (float) (MathHelper.atan2(m.z, m.x) * (180 / Math.PI)) - 90F;
			this.rotationYaw += MathHelper.clamp(MathHelper.wrapDegrees(lacet - this.rotationYaw), -9F, 9F);
			this.renderYawOffset = this.rotationYaw;
		}
	}

	@Override
	public void travel(Vector3d mouvement) {
		if (this.isAlive() && this.isBeingRidden() && this.canBeSteered()) {
			LivingEntity c = (LivingEntity) this.getControllingPassenger();
			boolean monter = this.world.isRemote && DragonTouches.monter(), descendre = this.world.isRemote && DragonTouches.descendre();
			if (this.onGround && !monter || !this.canPassengerSteer()) {
				if (this.canPassengerSteer())
					this.setNoGravity(false);
				super.travel(mouvement);                                   // au sol il marche, comme les autres montures
				return;
			}
			piloteParJoueur(c, monter, descendre);
			return;
		}
		if (this.cap != null && this.isAlive() && !this.world.isRemote)
			voler();
		else
			super.travel(mouvement);
	}

	/** En vol il va ou le joueur regarde ; Espace monte, Ctrl descend, le sprint accelere. */
	private void piloteParJoueur(LivingEntity c, boolean monter, boolean descendre) {
		this.rotationYaw = c.rotationYaw;
		this.prevRotationYaw = this.rotationYaw;
		this.rotationPitch = c.rotationPitch * 0.5F;
		this.setRotation(this.rotationYaw, this.rotationPitch);
		this.renderYawOffset = this.rotationYaw;
		this.rotationYawHead = this.rotationYaw;
		float avant = c.moveForward < 0 ? c.moveForward * 0.4F : c.moveForward, cote = c.moveStrafing * 0.5F;
		this.setNoGravity(true);
		this.fallDistance = 0;
		double vitesse = c.isSprinting() ? 1.2 : 0.8;
		double vy = monter ? 0.5 : descendre ? -0.55 : avant > 0 ? c.getLookVec().y * vitesse * avant : -0.03;
		float lacet = this.rotationYaw * ((float) Math.PI / 180F);
		double fx = -MathHelper.sin(lacet), fz = MathHelper.cos(lacet);
		double vx = (fx * avant + fz * cote) * vitesse, vz = (fz * avant - fx * cote) * vitesse;
		Vector3d m = this.getMotion();
		this.setMotion(m.x * 0.65 + vx * 0.35, m.y * 0.5 + vy * 0.5, m.z * 0.65 + vz * 0.35);
		this.move(MoverType.SELF, this.getMotion());
	}

	/** Minecraft coupe les buts de deplacement d'une monture dirigee par un mob ; ici c'est le corbeau qui vole. */
	@Override
	protected void updateMovementGoalFlags() {
		super.updateMovementGoalFlags();
		if (!(this.getControllingPassenger() instanceof PlayerEntity)) {
			this.goalSelector.setFlag(Goal.Flag.MOVE, true);
			this.goalSelector.setFlag(Goal.Flag.JUMP, true);
			this.goalSelector.setFlag(Goal.Flag.LOOK, true);
		}
	}

	@Override
	public boolean onLivingFall(float distance, float multiplier) {
		return false;
	}

	@Override
	protected void updateFallState(double y, boolean auSol, BlockState state, BlockPos pos) {
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote) {
			if (enVol() && this.isAlive()) {                              // la queue laisse une trainee de fumee et de braises
				float a = this.renderYawOffset * ((float) Math.PI / 180F);
				double x = this.getPosX() + MathHelper.sin(a) * 4.5, z = this.getPosZ() - MathHelper.cos(a) * 4.5;
				this.world.addParticle(this.rand.nextInt(6) == 0 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE, x + this.rand.nextGaussian() * 0.4,
						this.getPosY() + 1.6 + this.rand.nextGaussian() * 0.3, z + this.rand.nextGaussian() * 0.4, 0, 0.01, 0);
			}
			return;
		}
		Vector3d m = this.getMotion();
		if (!this.onGround && m.y < -0.08 && !this.hasNoGravity())       // il plane au lieu de tomber
			this.setMotion(m.x, m.y * 0.6, m.z);
		this.enLAir = this.onGround || this.isInWater() ? 0 : this.enLAir + 1;
		this.dataManager.set(VOL, this.enLAir > 4);
		PillardEntity p = pilote();
		if (p != null) {
			this.depart = ATTENTE;
			LivingEntity c = p.getAttackTarget();
			if (c != this.getAttackTarget())
				this.setAttackTarget(c);
		} else if (!sauvage())
			this.depart = 0;
		else if (this.depart > 0 && this.isAlive() && !this.isBeingRidden() && --this.depart == 0)
			partirEnFumee();
		else if (this.depart > 0 && this.depart < 200 && this.ticksExisted % 10 == 0)
			fumee(this, 6);                                                // il commence a s'effacer
	}

	/** Un pillard en fuite sur son dos : il monte vers le ciel, puis tout s'evapore. */
	private class Emporter extends Goal {
		Emporter() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			PillardEntity p = pilote();
			return p != null && p.veutFuir();
		}

		@Override
		public void startExecuting() {
			montee = 0;
			getNavigator().clearPath();
		}

		@Override
		public void resetTask() {
			cap = null;
		}

		@Override
		public void tick() {
			Vector3d devant = Vector3d.fromPitchYaw(0, rotationYaw).scale(10);
			viser(getPosX() + devant.x, getPosY() + 6, getPosZ() + devant.z, 0.7);
			if (++montee > 140)
				partirEnFumee();
		}
	}

	/**
	 * Combat en vol. Un cavalier qui se bat a pied est depose pres de la proie ; sinon le corbeau tourne au-dessus d'elle
	 * (le harponneur tire) et pique de temps en temps, serres en avant.
	 */
	private class Assaut extends Goal {
		private float angle;
		private int plonge, attente, sens = 1;

		Assaut() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			LivingEntity c = getAttackTarget();
			return c != null && c.isAlive() && !(getControllingPassenger() instanceof PlayerEntity);
		}

		@Override
		public void startExecuting() {
			this.plonge = 0;
			this.attente = 60;
			this.angle = (float) MathHelper.atan2(getPosZ() - getAttackTarget().getPosZ(), getPosX() - getAttackTarget().getPosX());
			getNavigator().clearPath();
		}

		@Override
		public void resetTask() {
			cap = null;
		}

		@Override
		public void tick() {
			LivingEntity c = getAttackTarget();
			if (c == null)
				return;
			getLookController().setLookPositionWithEntity(c, 30F, 30F);
			PillardEntity p = pilote();
			if (p != null && !p.resteEnSelle()) {
				viser(c.getPosX(), c.getPosY() + 3, c.getPosZ(), 0.8);
				double dx = getPosX() - c.getPosX(), dz = getPosZ() - c.getPosZ();
				if (dx * dx + dz * dz < 7 * 7 && getPosY() < c.getPosY() + 7) {
					p.stopRiding();
					p.setAttackTarget(c);
					setAttackTarget(null);                                  // son travail est fait : il se pose plus loin et attend
				}
				return;
			}
			if (this.plonge > 0) {
				viser(c.getPosX(), c.getPosY() + 0.4, c.getPosZ(), 1.0);
				if (getBoundingBox().grow(0.8).intersects(c.getBoundingBox())) {
					swingArm(Hand.MAIN_HAND);
					attackEntityAsMob(c);
					this.plonge = 0;
				} else
					this.plonge--;
				if (this.plonge == 0)
					this.attente = (sauvage() ? 110 : 50) + rand.nextInt(50);
				return;
			}
			if (--this.attente <= 0) {
				this.plonge = 60;
				playSound(SoundEvents.ENTITY_PHANTOM_SWOOP, 1.6F, 0.7F);
				return;
			}
			if (collidedHorizontally && ticksExisted % 10 == 0)              // un mur : il tourne dans l'autre sens
				this.sens = -this.sens;
			this.angle += 0.045F * this.sens;
			viser(c.getPosX() + MathHelper.cos(this.angle) * 11, c.getPosY() + 7, c.getPosZ() + MathHelper.sin(this.angle) * 11, 0.65);
		}
	}

	// ------------------------------------------------------------------ monture
	@Override
	protected double siege() {
		return SELLE - ASSISE;
	}

	@Override
	public void updatePassenger(Entity passager) {
		if (!this.isPassenger(passager))
			return;
		float r = this.renderYawOffset * ((float) Math.PI / 180F);
		passager.setPosition(this.getPosX() + MathHelper.sin(r) * RECUL, this.getPosY() + this.getMountedYOffset() + passager.getYOffset(),
				this.getPosZ() - MathHelper.cos(r) * RECUL);
	}

	@Override
	protected String nomEspece() {
		return "Fumecorbeau";
	}

	@Override
	public String nomFamilier() {
		return "Ton Fumecorbeau";
	}

	@Override
	protected String conseilApprivoise() {
		return "Selle pour le monter, puis un coffre. Espace : il s'envole et monte, Ctrl : il descend.";
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack objet = joueur.getHeldItem(main);
		if (sauvage() && estViande(objet)) {
			if (!this.world.isRemote)
				nourrir(joueur, objet);
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}
		return super.func_230254_b_(joueur, main);
	}

	private void nourrir(PlayerEntity joueur, ItemStack viande) {
		String texte;
		if (this.isBeingRidden() || !this.world.getEntitiesWithinAABB(PillardEntity.class, this.getBoundingBox().grow(24, 12, 24), p -> p.isAlive() && p.sauvage()).isEmpty())
			texte = TextFormatting.GOLD + "Ce corbeau obéit aux pillards. " + TextFormatting.WHITE + "Tant qu'il en reste un près de lui, il ne te suivra pas.";
		else if (this.getAttackTarget() != null)
			texte = TextFormatting.GOLD + "Il est en colère. " + TextFormatting.WHITE + "Laisse-le se calmer.";
		else {
			if (!joueur.abilities.isCreativeMode)
				viande.shrink(1);
			if (this.depart > 0)                                           // tant qu'on le nourrit, il ne s'efface pas
				this.depart = ATTENTE;
			if (this.rand.nextInt(DIFFICULTE) == 0) {
				apprivoiser(joueur);
				particules(ParticleTypes.HEART, 14);
				texte = TextFormatting.GREEN + "Le Fumecorbeau est à toi ! " + TextFormatting.WHITE + conseilApprivoise();
			} else {
				particules(ParticleTypes.SMOKE, 8);
				texte = TextFormatting.YELLOW + "Il avale la viande et te regarde de travers… Encore un morceau !";
			}
		}
		joueur.sendStatusMessage(new StringTextComponent(texte), true);
	}

	// ------------------------------------------------------------------ animations et sons
	public boolean enVol() {
		return this.dataManager.get(VOL);
	}

	@Override
	protected boolean estEnVol() {
		return enVol();
	}

	@Override
	protected String animVol() {
		return this.getPosY() - this.prevPosY < -0.08 ? "plane" : "vol";
	}

	@Override
	protected String animAttaque() {
		return enVol() ? "pique" : "attack";
	}

	@Override
	protected int dureeAttaque() {
		return enVol() ? 16 : 14;
	}

	@Override
	protected int dureeSpeciale(byte id) {
		return id == ANIM_CRI ? 30 : super.dureeSpeciale(id);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_PARROT_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_PARROT_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PHANTOM_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.42F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F;
	}
}
