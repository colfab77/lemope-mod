package net.mcreator.lemopemod.legendes;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import javax.annotation.Nullable;

/**
 * Le Dragon d'Acier : rapace de guerre en fer noirci, ailes faites de lames. Tout pour la vitesse et le carnage :
 * il tranche ce qui passe pres de ses ailes quand il vole vite, charge en ligne droite en fauchant tout sur son passage
 * et plonge en pique depuis le ciel pour s'ecraser sur ses proies. Il aime la viande crue et le fer.
 */
public class DragonAcier extends DragonLegendaire {
	/** Elan en cours (synchronise : le client du cavalier doit aussi le jouer) : 0 rien, 1 charge, 2 pique. */
	private static final DataParameter<Byte> ELAN = EntityDataManager.createKey(DragonAcier.class, DataSerializers.BYTE);
	private int elanReste;
	private Vector3d elanDir = Vector3d.ZERO;

	public DragonAcier(EntityType<? extends DragonAcier> type, World world) {
		super(type, world);
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(ELAN, (byte) 0);
	}

	private byte elan() {
		return this.dataManager.get(ELAN);
	}

	private void setElan(int e, int duree) {
		this.dataManager.set(ELAN, (byte) e);
		this.elanReste = duree;
	}

	@Override
	public String nomFamilier() {
		return "Dragon d'Acier";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.IRON_BLOCK)
			return 4;
		if (s.getItem() == Items.IRON_INGOT)
			return 2;
		if (s.getItem() == Items.BEEF || s.getItem() == Items.PORKCHOP || s.getItem() == Items.MUTTON || s.getItem() == Items.CHICKEN
				|| s.getItem() == Items.RABBIT)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 14;
	}

	@Override
	protected double hauteurSelle() {
		return 2.75;
	}

	@Override
	protected double avantSelle() {
		return 0.79;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return enVol ? new Vector3d(4.25, 2.7, 0) : new Vector3d(4.1, 3.3, 0);
	}

	@Override
	protected double vitesseSol() {
		return 1.95;
	}

	@Override
	protected double vitesseVol() {
		return 2.6; // le plus rapide des dragons en vol (52 blocs/s), bien plus vite qu'a pied
	}

	@Override
	protected double porteePouvoir() {
		return 22;
	}

	// ------------------------------------------------------------ charge tranchante
	@Override
	protected void grandPouvoir(@Nullable LivingEntity cible) {
		if (elan() != 0)
			return;
		this.recharge[1] = 90;
		action(2);
		Vector3d d = viser(cible);
		this.elanDir = vole() ? d : new Vector3d(d.x, 0, d.z).normalize();
		setElan(1, 16);
		this.playSound(SoundEvents.ITEM_TRIDENT_RIPTIDE_3, 3.0F, 0.6F);
		this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 2.5F, 1.3F);
	}

	// ------------------------------------------------------------ pique (en vol)
	@Override
	protected void pouvoirVol(@Nullable LivingEntity cible) {
		if (elan() != 0)
			return;
		this.recharge[2] = 70;
		action(4);
		Vector3d d = viser(cible);
		this.elanDir = new Vector3d(d.x * 0.7, Math.min(-0.8, d.y), d.z * 0.7).normalize();
		setElan(2, 40);
		this.playSound(SoundEvents.ENTITY_PHANTOM_SWOOP, 4.0F, 0.5F);
	}

	/** Direction de l'elan : le regard du cavalier (cote client du cavalier aussi), sinon celle choisie au depart. */
	private Vector3d dirElan() {
		Entity cavalier = this.getControllingPassenger();
		if (cavalier != null) {
			Vector3d r = cavalier.getLookVec();
			if (elan() == 2)
				return new Vector3d(r.x * 0.7, Math.min(-0.8, r.y), r.z * 0.7).normalize();
			return vole() ? r.normalize() : new Vector3d(r.x, 0, r.z).normalize();
		}
		return this.elanDir;
	}

	@Override
	public void travel(Vector3d mouvement) {
		byte e = elan();
		if (e == 0 || !this.isAlive()) {
			super.travel(mouvement);
			return;
		}
		Vector3d d = dirElan();
		if (d.lengthSquared() < 1.0E-4) {
			super.travel(mouvement);
			return;
		}
		Entity cavalier = this.getControllingPassenger();
		if (cavalier != null) {
			this.rotationYaw = cavalier.rotationYaw;
			this.prevRotationYaw = this.rotationYaw;
			this.renderYawOffset = this.rotationYaw;
			this.rotationYawHead = this.rotationYaw;
		}
		this.fallDistance = 0;
		double v = e == 2 ? 3.4 : vole() ? 3.1 : 1.5;
		Vector3d m = d.scale(v);
		if (e == 1 && !vole())
			m = new Vector3d(m.x, this.getMotion().y - 0.08, m.z);
		this.setMotion(m);
		this.move(MoverType.SELF, this.getMotion());
	}

	private void trancher(AxisAlignedBB zone, float degats, double recul) {
		ServerWorld sw = (ServerWorld) this.world;
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, zone)) {
			if (c == this || estAmi(c) || this.isPassenger(c))
				continue;
			if (c.attackEntityFrom(DamageSource.causeMobDamage(this), degats)) {
				Vector3d vers = c.getPositionVec().subtract(this.getPositionVec());
				c.applyKnockback((float) recul, -vers.x, -vers.z);
				sw.spawnParticle(ParticleTypes.SWEEP_ATTACK, c.getPosX(), c.getPosYHeight(0.6), c.getPosZ(), 2, 0.4, 0.3, 0.4, 0);
				sw.spawnParticle(ParticleTypes.CRIT, c.getPosX(), c.getPosYHeight(0.5), c.getPosZ(), 14, 0.4, 0.5, 0.4, 0.3);
				this.world.playSound(null, c.getPosX(), c.getPosY(), c.getPosZ(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, this.getSoundCategory(), 2.0F, 0.6F);
			}
		}
	}

	private void impactPique() {
		ServerWorld sw = (ServerWorld) this.world;
		Vector3d p = this.getPositionVec();
		sw.spawnParticle(ParticleTypes.EXPLOSION, p.x, p.y + 0.5, p.z, 6, 3, 0.4, 3, 0);
		sw.spawnParticle(ParticleTypes.CRIT, p.x, p.y + 0.5, p.z, 120, 5, 0.6, 5, 0.6);
		sw.spawnParticle(ParticleTypes.LARGE_SMOKE, p.x, p.y + 0.5, p.z, 40, 4, 0.4, 4, 0.05);
		this.world.playSound(null, p.x, p.y, p.z, SoundEvents.BLOCK_ANVIL_LAND, this.getSoundCategory(), 4.0F, 0.5F);
		this.world.playSound(null, p.x, p.y, p.z, SoundEvents.ENTITY_GENERIC_EXPLODE, this.getSoundCategory(), 3.0F, 0.7F);
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(7, 3, 7))) {
			if (c == this || estAmi(c) || this.isPassenger(c))
				continue;
			if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 22)) {
				Vector3d vers = c.getPositionVec().subtract(p);
				c.applyKnockback(2.0F, -vers.x, -vers.z);
				c.setMotion(c.getMotion().add(0, 0.7, 0));
			}
		}
		action(0);
	}

	/** Vitesse reelle (blocs par tick), mesuree d'un tick a l'autre : marche aussi quand c'est le cavalier qui pilote. */
	private double vitesseReelle;
	@Nullable
	private Vector3d dernierePos;

	private void mesurerVitesse() {
		Vector3d p = this.getPositionVec();
		double d = this.dernierePos == null ? 0 : p.distanceTo(this.dernierePos);
		if (d > 8)
			d = 0; // teleportation
		this.vitesseReelle = this.vitesseReelle * 0.6 + d * 0.4;
		this.dernierePos = p;
	}

	/**
	 * Ailes-rasoirs : en vol, le bord des ailes deployees (jusqu'a 6 blocs de chaque cote) tranche tout ce qu'il touche.
	 * Les degats suivent la vitesse : une caresse au ralenti, une decapitation en pleine vitesse (jusqu'a 32).
	 */
	private void ailesRasoir(ServerWorld sw) {
		if (!vole() || this.ticksExisted % 2 != 0)
			return;
		double v = this.vitesseReelle;
		if (v < 0.35)
			return;
		float degats = (float) Math.min(32, 3 + (v - 0.35) * 13);
		float yaw = this.renderYawOffset * ((float) Math.PI / 180F);
		double fx = -MathHelper.sin(yaw), fz = MathHelper.cos(yaw);
		double cx = this.getPosX(), cy = this.getPosY() + 2.4, cz = this.getPosZ();
		// les bouts des ailes sifflent et laissent une trainee d'etincelles
		if (v > 0.8) {
			for (int cote = -1; cote <= 1; cote += 2) {
				double bx = cx + fz * 6 * cote, bz = cz - fx * 6 * cote;
				sw.spawnParticle(ParticleTypes.CRIT, bx, cy, bz, 2, 0.3, 0.1, 0.3, 0.05);
				if (v > 1.6)
					sw.spawnParticle(ParticleTypes.SWEEP_ATTACK, bx, cy, bz, 1, 0.2, 0.1, 0.2, 0);
			}
		}
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(7, 4, 7))) {
			if (c == this || estAmi(c) || this.isPassenger(c) || c.isRidingSameEntity(this))
				continue;
			double dx = c.getPosX() - cx, dz = c.getPosZ() - cz;
			double avant = dx * fx + dz * fz; // le long du corps
			double cote = Math.abs(dx * fz - dz * fx); // en travers : distance a l'axe du corps
			double haut = c.getPosY() + c.getHeight() / 2 - cy;
			double demi = c.getWidth() / 2;
			if (cote < 0.9 || cote > 6.6 + demi || Math.abs(avant) > 2.6 + demi || Math.abs(haut) > 1.6 + c.getHeight() / 2)
				continue;
			if (c.attackEntityFrom(DamageSource.causeMobDamage(this), degats)) {
				// projete vers l'exterieur de l'aile et dans le sens du vol
				double sx = dx * fz - dz * fx >= 0 ? 1 : -1;
				double force = Math.min(1.6, 0.3 + v * 0.4);
				c.setMotion(c.getMotion().add((fz * sx + fx * 0.6) * force, 0.25, (-fx * sx + fz * 0.6) * force));
				c.velocityChanged = true;
				sw.spawnParticle(ParticleTypes.SWEEP_ATTACK, c.getPosX(), c.getPosYHeight(0.6), c.getPosZ(), 2, 0.3, 0.3, 0.3, 0);
				sw.spawnParticle(ParticleTypes.CRIT, c.getPosX(), c.getPosYHeight(0.5), c.getPosZ(), 18, 0.4, 0.5, 0.4, 0.4);
				this.world.playSound(null, c.getPosX(), c.getPosY(), c.getPosZ(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, this.getSoundCategory(), 2.0F,
						0.5F + (float) Math.min(0.6, v * 0.2));
				if (v > 1.6)
					this.world.playSound(null, c.getPosX(), c.getPosY(), c.getPosZ(), SoundEvents.ITEM_TRIDENT_HIT, this.getSoundCategory(), 1.6F, 0.7F);
			}
		}
	}

	@Override
	protected void tickPouvoirs() {
		ServerWorld sw = (ServerWorld) this.world;
		mesurerVitesse();
		byte e = elan();
		if (e != 0) {
			this.elanReste--;
			Vector3d p = this.getPositionVec();
			sw.spawnParticle(ParticleTypes.CRIT, p.x, p.y + 3, p.z, 10, 3, 1.5, 3, 0.2);
			sw.spawnParticle(ParticleTypes.CLOUD, p.x, p.y + 2, p.z, 4, 2, 1, 2, 0.05);
			if (e == 1) {
				trancher(this.getBoundingBox().grow(4.5, 1.5, 4.5), 18, 1.6);
				if (this.elanReste <= 0)
					setElan(0, 0);
			} else {
				trancher(this.getBoundingBox().grow(3, 2, 3), 12, 1.0);
				if (this.onGround || this.isInWater() || this.collidedHorizontally) {
					setElan(0, 0);
					impactPique();
					if (this.onGround && !this.isBeingRidden())
						setVole(false);
				} else if (this.elanReste <= 0) {
					setElan(0, 0);
				}
			}
			return;
		}
		ailesRasoir(sw);
		// seul et au sol : un ennemi colle a lui recoit un coup d'ailes tranchant
		LivingEntity cible = cibleSeul();
		if (!this.isBeingRidden() && !vole() && cible != null && this.recharge[2] <= 0 && this.getDistance(cible) < 7) {
			this.recharge[2] = 80;
			action(2);
			trancher(this.getBoundingBox().grow(6, 2, 6), 14, 2.0);
		}
		if (this.ticksExisted % 14 == 0) {
			Vector3d b = positionBouche(vole());
			sw.spawnParticle(ParticleTypes.SMOKE, b.x, b.y + 0.3, b.z, 1, 0.15, 0.1, 0.15, 0.01);
		}
	}

	@Override
	public boolean onLivingFall(float distance, float damageMultiplier) {
		return false;
	}

	@Override
	public net.minecraft.util.SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_PHANTOM_AMBIENT;
	}

	@Override
	protected float getSoundPitch() {
		return 0.45F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	public int getTalkInterval() {
		return 500;
	}

	@Override
	public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_IRON_GOLEM_HURT;
	}

	@Override
	public net.minecraft.util.SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_IRON_GOLEM_DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 2.5F;
	}
}
