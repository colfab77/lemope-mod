package net.mcreator.lemopemod.grenouille;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.lezard.MontureLezard;
import net.mcreator.lemopemod.lezard.HommeLezard;
import net.mcreator.lemopemod.dragon.DragonTouches;

/**
 * La Libellule des Brumes, monture volante du peuple des grenouilles. Elle vole d'elle-meme (pas de recherche de chemin :
 * un point a rejoindre et des virages doux), se pose de temps en temps, et en combat plonge sur sa proie puis s'eloigne.
 * Montee par le joueur : Espace pour monter, Ctrl pour descendre, elle va ou il regarde et accelere en ligne droite ; sans touche,
 * elle s'arrete net et fait du surplace.
 */
public class MontureLibellule extends MontureLezard implements PeupleGrenouille {
	private static final DataParameter<Boolean> VOL = EntityDataManager.createKey(MontureLibellule.class, DataSerializers.BOOLEAN);
	private static final int APPROCHE = 0, PLONGE = 1, ELOIGNE = 2;
	private int enLAir, phase, dureePhase, dureeBut, pause = 60;
	private Vector3d but;
	/** Montee par le joueur : 0 au depart, 1 lancee a pleine vitesse. */
	private double elan;

	public MontureLibellule(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 14;
		// son vol ne passe pas par la marche : un cavalier qui « marche » vers sa cible ne doit pas la tirailler
		this.moveController = new MovementController(this) {
			@Override
			public void tick() {
				MontureLibellule.this.setMoveForward(0);
			}
		};
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(VOL, false);
	}

	public boolean enVol() {
		return this.dataManager.get(VOL);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 10F));
		this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, RatTribuEntity.class) {
			@Override
			public boolean shouldExecute() {
				return !memeCamp(getRevengeTarget()) && (sauvage() || getCombat() > 0) && super.shouldExecute();
			}
		});
	}

	// ------------------------------------------------------------------ noms
	@Override
	protected String nomPeuple() {
		return "des grenouilles";
	}

	@Override
	protected String nomEspece() {
		return "libellule des brumes";
	}

	@Override
	protected boolean feminin() {
		return true;
	}

	@Override
	public String nomFamilier() {
		return "Ta libellule des brumes";
	}

	@Override
	protected String conseilApprivoise() {
		return "Selle pour la monter, puis un coffre : harnais de guerre. Espace = monter, Ctrl = descendre.";
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		HommeLezard.appelerLePeuple(this, agresseur, 24);
	}

	// ------------------------------------------------------------------ assise
	@Override
	protected double assise() {
		return 2.16D;
	}

	@Override
	protected double recul() {
		return 0.12D;
	}

	// ------------------------------------------------------------------ vol libre
	private boolean parJoueur() {
		return this.getControllingPassenger() instanceof PlayerEntity;
	}

	@Override
	public void livingTick() {
		if (!this.world.isRemote && this.isAlive() && !parJoueur())
			voler();
		super.livingTick();
		if (this.world.isRemote)
			return;
		this.enLAir = this.isOnGround() || this.isInWater() ? 0 : this.enLAir + 1;
		this.dataManager.set(VOL, this.enLAir > 3);
	}

	private void voler() {
		Entity cavalier = this.getControllingPassenger();
		if (cavalier instanceof MobEntity) {
			LivingEntity c = ((MobEntity) cavalier).getAttackTarget();
			if (c != null && c.isAlive() && this.getAttackTarget() != c)
				this.setAttackTarget(c);
		}
		LivingEntity c = this.getAttackTarget();
		if (c != null && c.isAlive() && !memeCamp(c)) {
			combattre(c);
			return;
		}
		this.phase = APPROCHE;
		this.dureePhase = 0;
		PlayerEntity maitre = getMaitre();
		if (!sauvage() && getMode() <= 1 && maitre != null && !maitre.isSpectator() && maitre.world == this.world) {
			double d = this.getDistance(maitre);
			if (d > 44) {
				this.setPositionAndUpdate(maitre.getPosX() + 1.5, maitre.getPosY() + 2, maitre.getPosZ() + 1.5);
				return;
			}
			if (d > 7)
				aller(maitre.getPositionVec().add(0, 2.6, 0), MathHelper.clamp(d * 0.06, 0.25, 1.2), null);
			else
				sePoser();
			return;
		}
		if (!sauvage() && getMode() != 3) {
			sePoser();
			return;
		}
		// a l'aventure : quelques points proches, puis une pause au sol
		if (this.pause > 0) {
			this.pause--;
			sePoser();
			return;
		}
		if (this.but == null || --this.dureeBut <= 0 || this.getPositionVec().squareDistanceTo(this.but) < 4) {
			if (this.but != null && this.rand.nextInt(6) == 0) {
				this.but = null;
				this.pause = 100 + this.rand.nextInt(200);
				return;
			}
			double x = this.getPosX() + this.rand.nextInt(25) - 12, z = this.getPosZ() + this.rand.nextInt(25) - 12;
			this.but = new Vector3d(x, sol(x, z) + 2 + this.rand.nextInt(6), z);
			this.dureeBut = 60 + this.rand.nextInt(60);
		}
		aller(this.but, 0.26, null);
	}

	/** Hauteur du sol (ou de l'eau) ; sous un plafond, on garde sa propre hauteur. */
	private double sol(double x, double z) {
		int h = this.world.getHeight(Heightmap.Type.MOTION_BLOCKING, MathHelper.floor(x), MathHelper.floor(z));
		return h > this.getPosY() + 14 ? this.getPosY() - 1 : h;
	}

	private void sePoser() {
		if (this.isInWater() || !this.world.getFluidState(new BlockPos(this.getPosX(), this.getPosY() - 1.2, this.getPosZ())).isEmpty()) {
			// au-dessus de l'eau : surplace
			this.setNoGravity(true);
			Vector3d m = this.getMotion();
			this.setMotion(m.x * 0.9, m.y * 0.8 + (this.isInWater() ? 0.06 : 0), m.z * 0.9);
			return;
		}
		this.setNoGravity(false);
		Vector3d m = this.getMotion();
		if (!this.isOnGround())
			this.setMotion(m.x * 0.92, Math.max(m.y, -0.16), m.z * 0.92);
	}

	/** Un pas de vol vers un point : l'elan est garde, les virages sont doux ; bloquee par un mur, elle monte. */
	private void aller(Vector3d ou, double vitesse, LivingEntity regarde) {
		this.setNoGravity(true);
		Vector3d v = ou.subtract(this.getPositionVec());
		double d = v.length();
		if (d > 0.01)
			v = v.scale(Math.min(vitesse, d * 0.25) / d);
		Vector3d m = this.getMotion().scale(0.86).add(v.scale(0.14));
		if (this.collidedHorizontally && (regarde == null || this.phase != PLONGE)) // en plongee, monter annulerait la descente
			m = m.add(0, 0.12, 0);
		this.setMotion(m);
		double lx = regarde != null ? regarde.getPosX() - this.getPosX() : m.x, lz = regarde != null ? regarde.getPosZ() - this.getPosZ() : m.z;
		if (lx * lx + lz * lz > 0.0025) {
			float cap = (float) Math.toDegrees(Math.atan2(-lx, lz));
			this.rotationYaw += MathHelper.clamp(MathHelper.wrapDegrees(cap - this.rotationYaw), -9F, 9F);
			this.renderYawOffset = this.rotationYaw;
		}
	}

	/** Elle prend de la hauteur, plonge, mord (et son cavalier frappe au passage), puis s'eloigne avant de revenir. */
	private void combattre(LivingEntity c) {
		this.getLookController().setLookPositionWithEntity(c, 30F, 30F);
		this.dureePhase++;
		double dx = this.getPosX() - c.getPosX(), dz = this.getPosZ() - c.getPosZ();
		double dh = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
		if (this.phase == APPROCHE) {
			double e = Math.min(7, dh) / dh;
			aller(new Vector3d(c.getPosX() + dx * e, c.getPosY() + 4.5, c.getPosZ() + dz * e), 0.5, c);
			if (dh < 11 && (this.getPosY() > c.getPosY() + 2.5 || this.dureePhase > 60) && this.dureePhase > 15)
				changer(PLONGE);
		} else if (this.phase == PLONGE) {
			aller(new Vector3d(c.getPosX(), c.getPosYHeight(0.5) - 0.8, c.getPosZ()), 0.85, c);
			double portee = 1.9 + c.getWidth() * 0.5;
			if (this.getBoundingBox().grow(0.5).intersects(c.getBoundingBox()) || this.getDistanceSq(c.getPosX(), c.getPosYHeight(0.5) - 0.8, c.getPosZ()) < portee * portee) {
				this.swingArm(Hand.MAIN_HAND);
				this.attackEntityAsMob(c);
				changer(ELOIGNE);
			} else if (this.dureePhase > 45)
				changer(ELOIGNE);
		} else {
			if (this.dureePhase == 1) {
				// elle file tout droit au-dela de sa proie
				Vector3d m = this.getMotion();
				double n = Math.max(0.05, Math.sqrt(m.x * m.x + m.z * m.z));
				this.but = new Vector3d(c.getPosX() + m.x / n * 10, c.getPosY() + 5, c.getPosZ() + m.z / n * 10);
			}
			aller(this.but == null ? c.getPositionVec().add(0, 6, 0) : this.but, 0.6, null);
			if (this.dureePhase > 32)
				changer(APPROCHE);
		}
	}

	private void changer(int p) {
		this.phase = p;
		this.dureePhase = 0;
	}

	// ------------------------------------------------------------------ deplacement
	@Override
	public void travel(Vector3d mouvement) {
		if (this.isAlive() && this.isBeingRidden() && this.canBeSteered()) {
			piloteeParLeJoueur((LivingEntity) this.getControllingPassenger());
			return;
		}
		if (this.hasNoGravity() && this.isAlive()) {
			if (this.isServerWorld())
				this.move(MoverType.SELF, this.getMotion());
			return;
		}
		super.travel(mouvement);
	}

	private void piloteeParLeJoueur(LivingEntity c) {
		this.rotationYaw = c.rotationYaw;
		this.prevRotationYaw = this.rotationYaw;
		this.rotationPitch = c.rotationPitch * 0.5F;
		this.setRotation(this.rotationYaw, this.rotationPitch);
		this.renderYawOffset = this.rotationYaw;
		this.rotationYawHead = this.rotationYaw;
		if (!this.canPassengerSteer()) {
			this.setMotion(Vector3d.ZERO);
			return;
		}
		float avant = c.moveForward * (c.moveForward < 0 ? 0.7F : 1F), cote = c.moveStrafing * 0.9F;
		boolean monter = this.world.isRemote && DragonTouches.monter(), descendre = this.world.isRemote && DragonTouches.descendre();
		if (this.isOnGround() && !monter) {
			this.setNoGravity(false);
			this.elan = 0;
			marcher(avant, cote);
			return;
		}
		this.setNoGravity(true);
		this.fallDistance = 0;
		this.elan = avant > 0 && !this.collidedHorizontally ? Math.min(1, this.elan + 0.04) : Math.max(0, this.elan - 0.15);
		double vitesse = 1.2 + 0.5 * this.elan;
		double vy = monter ? 0.85 : descendre ? -0.9 : avant > 0 ? c.getLookVec().y * vitesse * avant : 0;
		float yaw = this.rotationYaw * ((float) Math.PI / 180F);
		double fx = -MathHelper.sin(yaw), fz = MathHelper.cos(yaw);
		double vx = (fx * avant + fz * cote) * vitesse, vz = (fz * avant - fx * cote) * vitesse;
		Vector3d m = this.getMotion();
		double garde = 0.52; // part de l'elan gardee : plus c'est bas, plus elle repond vite
		this.setMotion(m.x * garde + vx * (1 - garde), m.y * garde + vy * (1 - garde), m.z * garde + vz * (1 - garde));
		this.move(MoverType.SELF, this.getMotion());
	}

	/** Au sol, a petits pas : la marche des autres montures la ferait galoper et sauter. */
	private void marcher(float avant, float cote) {
		Vector3d m = this.getMotion();
		float yaw = this.rotationYaw * ((float) Math.PI / 180F);
		double s = this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.32;
		double vx = (-MathHelper.sin(yaw) * avant + MathHelper.cos(yaw) * cote) * s, vz = (MathHelper.cos(yaw) * avant + MathHelper.sin(yaw) * cote) * s;
		this.setMotion(m.x * 0.6 + vx, m.y - 0.08, m.z * 0.6 + vz);
		this.move(MoverType.SELF, this.getMotion());
		if (this.isOnGround())
			this.setMotion(this.getMotion().x, 0, this.getMotion().z);
	}

	@Override
	public boolean onLivingFall(float distance, float multiplier) {
		return false;
	}

	@Override
	protected void updateFallState(double y, boolean auSol, BlockState bloc, BlockPos pos) {
	}

	@Override
	public boolean isPushedByWater() {
		return false;
	}

	// ------------------------------------------------------------------ animations et sons
	@Override
	protected boolean estEnVol() {
		return enVol();
	}

	@Override
	protected String animVol() {
		double dx = this.getPosX() - this.prevPosX, dz = this.getPosZ() - this.prevPosZ;
		return dx * dx + dz * dz > 0.16 ? "sprint" : "vol";
	}

	@Override
	protected String animCourse() {
		return "run";
	}

	@Override
	protected String animAttaque() {
		return enVol() ? "pique" : "attack";
	}

	@Override
	protected int dureeAttaque() {
		return 16;
	}

	@Override
	protected int dureeSpeciale(byte id) {
		return id == ANIM_CRI ? 20 : super.dureeSpeciale(id);
	}

	@Override
	public int getTalkInterval() {
		return 70;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return enVol() ? SoundEvents.ENTITY_BEE_LOOP : null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_BEE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_BEE_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.55F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.08F;
	}
}
