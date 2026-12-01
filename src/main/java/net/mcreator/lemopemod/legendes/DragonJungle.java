package net.mcreator.lemopemod.legendes;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.pathfinding.ClimberPathNavigator;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.dragon.DragonTouches;

import javax.annotation.Nullable;

/**
 * Le Dragon de la Jungle : predateur des canopees, sans ailes. Il grimpe aux parois, bondit tres haut et tres loin,
 * ne craint pas les chutes et chasse comme un cameleon : immobile, il se fond dans le decor (invisible) ;
 * sa langue fouette une proie jusqu'a 16 blocs et la ramene dans sa gueule. Frapper depuis le camouflage fait tres mal.
 * Apprivoise, il ne se camoufle plus tout seul : c'est le cavalier qui l'active (touche V). En l'air, si le cavalier
 * garde la touche de saut enfoncee, il ecarte les pattes et deploie ses membranes de flanc pour planer.
 */
public class DragonJungle extends DragonLegendaire {
	private static final DataParameter<Boolean> GRIMPE = EntityDataManager.createKey(DragonJungle.class, DataSerializers.BOOLEAN);
	private static final RedstoneParticleData LANGUE = new RedstoneParticleData(0.85F, 0.28F, 0.42F, 1.4F);
	private int immobile;
	private int langueAttente;
	/** Camouflage demande par le cavalier (dragon apprivoise). */
	private boolean camoVoulu;
	@Nullable
	private LivingEntity langueCible;

	public DragonJungle(EntityType<? extends DragonJungle> type, World world) {
		super(type, world);
		this.stepHeight = 1.5F;
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(GRIMPE, false);
	}

	@Override
	protected PathNavigator createNavigator(World world) {
		return new ClimberPathNavigator(this, world);
	}

	@Override
	public boolean isOnLadder() {
		return this.collidedHorizontally || this.dataManager.get(GRIMPE);
	}

	@Override
	public String nomFamilier() {
		return "Dragon de la Jungle";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.GLISTERING_MELON_SLICE)
			return 4;
		if (s.getItem() == Items.MELON || s.getItem() == Items.COCOA_BEANS)
			return 2;
		if (s.getItem() == Items.MELON_SLICE || s.getItem() == Items.CHICKEN || s.getItem() == Items.RABBIT || s.getItem() == Items.SWEET_BERRIES)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 10;
	}

	@Override
	protected double hauteurSelle() {
		return 2.3;
	}

	@Override
	protected double avantSelle() {
		return 0.6;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return new Vector3d(4.4, 1.9, 0);
	}

	@Override
	protected double vitesseSol() {
		return 1.9;
	}

	@Override
	protected double saut() {
		return 1.35;
	}

	@Override
	protected double sautAvant() {
		return 0.9;
	}

	@Override
	protected boolean peutVoler() {
		return false;
	}

	@Override
	protected double porteePouvoir() {
		return 16;
	}

	@Override
	@Nullable
	protected String animSpeciale() {
		if (this.onGround || this.isInWater())
			return null;
		if (isOnLadder())
			return "climb";
		if (plane())
			return "glide";
		return Math.abs(this.getMotion().y) > 0.1 ? "jump" : null;
	}

	/** En vol plane : il descend doucement en avancant vite. */
	private boolean plane() {
		Vector3d m = this.getMotion();
		double vh = m.x * m.x + m.z * m.z;
		return this.isBeingRidden() && !this.onGround && !this.isInWater() && m.y < -0.02 && m.y > -0.22 && vh > 0.09;
	}

	@Override
	public void travel(Vector3d mouvement) {
		super.travel(mouvement);
		// le cavalier garde la touche de saut en l'air : membranes deployees, il plane
		if (this.isAlive() && this.world.isRemote && this.isBeingRidden() && this.canPassengerSteer() && !this.onGround && !this.isInWater()
				&& !isOnLadder() && DragonTouches.monter()) {
			Vector3d m = this.getMotion();
			if (m.y < 0) {
				float yaw = this.rotationYaw * ((float) Math.PI / 180F);
				double fx = -MathHelper.sin(yaw), fz = MathHelper.cos(yaw);
				double v = 0.85;
				this.setMotion(m.x * 0.92 + fx * v * 0.08, Math.max(m.y, -0.12), m.z * 0.92 + fz * v * 0.08);
				this.fallDistance = 0;
			}
		}
	}

	@Override
	public void capacite(PlayerEntity cavalier) {
		if (!this.isBeingRidden())
			return;
		this.camoVoulu = !this.camoVoulu;
		cavalier.sendStatusMessage(new StringTextComponent(this.camoVoulu ? "Camouflage activé" : "Camouflage désactivé"), true);
		if (!this.camoVoulu)
			finCamouflage();
	}

	private void finCamouflage() {
		this.removePotionEffect(Effects.INVISIBILITY);
		for (Entity p : this.getPassengers())
			if (p instanceof LivingEntity)
				((LivingEntity) p).removePotionEffect(Effects.INVISIBILITY);
	}

	private void camoufler() {
		this.addPotionEffect(new EffectInstance(Effects.INVISIBILITY, 40, 0, false, false));
		for (Entity p : this.getPassengers())
			if (p instanceof LivingEntity)
				((LivingEntity) p).addPotionEffect(new EffectInstance(Effects.INVISIBILITY, 40, 0, false, false));
	}

	private boolean camoufle() {
		return this.isPotionActive(Effects.INVISIBILITY);
	}

	/** Sortie du camouflage : coup d'embuscade (degats + poison) sur la cible. */
	private void embuscade(LivingEntity c) {
		finCamouflage();
		this.camoVoulu = false;
		this.immobile = 0;
		c.attackEntityFrom(DamageSource.causeMobDamage(this).setDamageBypassesArmor(), 12);
		c.addPotionEffect(new EffectInstance(Effects.POISON, 100, 1));
		c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 2));
		ServerWorld sw = (ServerWorld) this.world;
		sw.spawnParticle(ParticleTypes.CRIT, c.getPosX(), c.getPosYHeight(0.5), c.getPosZ(), 20, 0.4, 0.5, 0.4, 0.3);
		this.playSound(SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, 2.0F, 1.4F);
	}

	@Override
	public boolean attackEntityAsMob(Entity cible) {
		boolean cam = camoufle();
		boolean ok = super.attackEntityAsMob(cible);
		if (ok && cam && cible instanceof LivingEntity)
			embuscade((LivingEntity) cible);
		this.immobile = 0;
		return ok;
	}

	@Override
	public void mordre() {
		if (this.world.isRemote)
			return;
		boolean cam = camoufle() && this.recharge[0] <= 0;
		super.mordre();
		if (cam) {
			Vector3d b = positionBouche(false);
			for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(b, b).grow(3.0))) {
				if (c != this && !estAmi(c) && !this.isPassenger(c)) {
					embuscade(c);
					break;
				}
			}
		}
		this.immobile = 0;
	}

	// ------------------------------------------------------------ coup de langue
	@Override
	protected void grandPouvoir(@Nullable LivingEntity cible) {
		if (this.langueAttente > 0)
			return;
		Vector3d b = positionBouche(false);
		Vector3d dir = viser(cible);
		LivingEntity proie = null;
		double meilleur = 17;
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(b, b.add(dir.scale(16))).grow(2.5))) {
			if (c == this || estAmi(c) || this.isPassenger(c))
				continue;
			Vector3d vers = c.getPositionVec().add(0, c.getHeight() / 2, 0).subtract(b);
			double t = vers.dotProduct(dir);
			if (t < 0 || t > 16 || vers.subtract(dir.scale(t)).length() > 1.6 + c.getWidth() / 2)
				continue;
			if (t < meilleur) {
				meilleur = t;
				proie = c;
			}
		}
		this.recharge[1] = 60;
		action(1);
		this.langueAttente = 6;
		this.langueCible = proie;
		this.playSound(SoundEvents.ENTITY_SLIME_JUMP, 2.0F, 0.6F);
	}

	private void langue() {
		ServerWorld sw = (ServerWorld) this.world;
		Vector3d b = positionBouche(false);
		LivingEntity c = this.langueCible;
		this.langueCible = null;
		Vector3d bout = c != null && c.isAlive() ? c.getPositionVec().add(0, c.getHeight() / 2, 0) : b.add(viser(null).scale(14));
		Vector3d d = bout.subtract(b);
		double L = d.length();
		for (double t = 0; t < L; t += 0.35) {
			Vector3d p = b.add(d.scale(t / L));
			sw.spawnParticle(LANGUE, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0);
		}
		this.world.playSound(null, b.x, b.y, b.z, SoundEvents.ENTITY_SLIME_ATTACK, this.getSoundCategory(), 2.0F, 0.5F);
		if (c == null || !c.isAlive())
			return;
		boolean cam = camoufle();
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 10)) {
			Vector3d tire = b.subtract(c.getPositionVec()).normalize().scale(Math.min(2.2, 0.35 + L * 0.12));
			c.setMotion(tire.x, Math.max(0.35, tire.y + 0.3), tire.z);
			c.velocityChanged = true;
			c.addPotionEffect(new EffectInstance(Effects.POISON, 80, 0));
		}
		if (cam)
			embuscade(c);
	}

	// ------------------------------------------------------------ bond (pas de vol)
	@Override
	protected void pouvoirVol(@Nullable LivingEntity cible) {
	}

	@Override
	protected void tickPouvoirs() {
		ServerWorld sw = (ServerWorld) this.world;
		this.dataManager.set(GRIMPE, this.collidedHorizontally);
		if (this.langueAttente > 0 && --this.langueAttente == 0)
			langue();
		// camouflage
		Vector3d m = this.getMotion();
		if (!this.isBeingRidden())
			this.camoVoulu = false;
		if (this.isTamed()) {
			// apprivoise : seulement quand le cavalier le demande (touche V), jamais tout seul
			this.immobile = 0;
			if (this.camoVoulu) {
				if (!camoufle())
					sw.spawnParticle(ParticleTypes.HAPPY_VILLAGER, this.getPosX(), this.getPosYHeight(0.5), this.getPosZ(), 20, 1.2, 0.8, 1.2, 0);
				if (this.ticksExisted % 20 == 0 || !camoufle())
					camoufler();
			} else if (camoufle()) {
				finCamouflage();
			}
		} else {
			// sauvage : immobile quelques secondes, il disparait
			if (m.x * m.x + m.z * m.z < 0.0004 && this.hurtTime == 0 && this.onGround)
				this.immobile++;
			else
				this.immobile = 0;
			if (this.immobile >= 60 && this.ticksExisted % 20 == 0) {
				if (!camoufle())
					sw.spawnParticle(ParticleTypes.HAPPY_VILLAGER, this.getPosX(), this.getPosYHeight(0.5), this.getPosZ(), 20, 1.2, 0.8, 1.2, 0);
				camoufler();
			}
			if (this.immobile == 0 && camoufle() && m.x * m.x + m.z * m.z > 0.02)
				this.removePotionEffect(Effects.INVISIBILITY);
		}
		// seul : coup de queue sur un ennemi colle a lui
		LivingEntity cible = cibleSeul();
		if (!this.isBeingRidden() && cible != null && this.recharge[2] <= 0 && this.getDistance(cible) < 4.5) {
			this.recharge[2] = 70;
			action(2);
			for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(4, 1.5, 4))) {
				if (c == this || estAmi(c) || this.isPassenger(c))
					continue;
				if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 9))
					c.applyKnockback(1.8F, this.getPosX() - c.getPosX(), this.getPosZ() - c.getPosZ());
			}
			this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 2.0F, 0.7F);
		}
		// seul, sa cible loin et plus haut : il bondit vers elle
		if (!this.isBeingRidden() && cible != null && this.onGround && this.recharge[0] <= 0 && this.ticksExisted % 20 == 0) {
			double d = this.getDistance(cible);
			if (d > 6 && d < 14) {
				Vector3d v = cible.getPositionVec().subtract(this.getPositionVec());
				Vector3d h = new Vector3d(v.x, 0, v.z).normalize().scale(1.1);
				this.setMotion(h.x, 0.9 + Math.max(0, Math.min(0.5, v.y * 0.08)), h.z);
				this.recharge[0] = 30;
			}
		}
	}

	@Override
	public net.minecraft.util.SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_RAVAGER_AMBIENT;
	}

	@Override
	protected float getSoundPitch() {
		return 1.35F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	public int getTalkInterval() {
		return 400;
	}

	@Override
	public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_RAVAGER_HURT;
	}

	@Override
	public net.minecraft.util.SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_RAVAGER_DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 1.6F;
	}
}
