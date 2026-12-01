package net.mcreator.lemopemod.legendes;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
import net.minecraft.block.AbstractFireBlock;

import net.mcreator.lemopemod.dragon.DragonTouches;

import javax.annotation.Nullable;

/**
 * Le Dragon d'Eau : leviathan des abysses, entre la baleine et le mosasaure. Lent a terre, il nage tres vite
 * (le cavalier respire sous l'eau) et vole au ras des vagues avec ses immenses nageoires. Trombe d'eau qui repousse
 * et eteint les flammes, coup de queue en raz-de-maree, deluge en vol. Il aime le poisson et les coquilles de nautile.
 */
public class DragonEau extends DragonFeu {
	public DragonEau(EntityType<? extends DragonEau> type, World world) {
		super(type, world);
	}

	/** Vol limite : jamais plus de 4 blocs au-dessus de l'eau, et par bonds courts (comme un dauphin ou une orque). */
	private static final double HAUT_MAX = 4;
	private static final int BOND_MAX = 50;
	/** Cote client du cavalier : ticks passes en l'air depuis la sortie de l'eau. */
	private int bond;

	/** Hauteur au-dessus de la surface de l'eau juste en dessous (99 s'il y a d'abord du sol, ou rien). */
	private double hauteurEau() {
		BlockPos.Mutable p = new BlockPos.Mutable();
		int y0 = MathHelper.floor(this.getPosY());
		for (int y = y0; y >= y0 - 8; y--) {
			p.setPos(MathHelper.floor(this.getPosX()), y, MathHelper.floor(this.getPosZ()));
			if (this.world.getFluidState(p).isTagged(FluidTags.WATER))
				return this.getPosY() - (y + 1);
			if (!this.world.getBlockState(p).getCollisionShape(this.world, p).isEmpty())
				return 99;
		}
		return 99;
	}

	@Override
	protected boolean peutVoler() {
		return this.bond <= BOND_MAX && hauteurEau() <= HAUT_MAX;
	}

	@Override
	public String nomFamilier() {
		return "Dragon d'Eau";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.NAUTILUS_SHELL || s.getItem() == Items.HEART_OF_THE_SEA)
			return 4;
		if (s.getItem() == Items.TROPICAL_FISH || s.getItem() == Items.PUFFERFISH || s.getItem() == Items.PRISMARINE_CRYSTALS)
			return 2;
		if (s.getItem() == Items.COD || s.getItem() == Items.SALMON || s.getItem() == Items.KELP)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 14;
	}

	@Override
	protected double hauteurSelle() {
		return 3.55;
	}

	@Override
	protected double avantSelle() {
		return 1.25;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return enVol ? new Vector3d(11.0, 1.5, 0) : new Vector3d(10.7, 1.9, 0);
	}

	@Override
	protected double vitesseSol() {
		return 0.9;
	}

	@Override
	protected double vitesseVol() {
		return 1.2;
	}

	@Override
	protected double porteePouvoir() {
		return 22;
	}

	@Override
	public boolean isImmuneToFire() {
		return false;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	// sous l'eau, le cavalier reste en selle (par defaut Minecraft fait descendre le cavalier d'une monture qui plonge)
	@Override
	public boolean canBeRiddenInWater() {
		return true;
	}

	@Override
	public boolean isPushedByWater() {
		return false;
	}

	@Override
	@Nullable
	protected String animSpeciale() {
		if (this.isInWater())
			return "swim";
		// hors de l'eau, en l'air : bond de dauphin (dos en arc, caudale qui bat)
		return !this.onGround && (vole() || hauteurEau() < 99) ? "bond" : null;
	}

	// pendant un bond, le corps suit sa trajectoire : nez en l'air en sortant de l'eau, vers l'eau en replongeant
	@Override
	protected boolean suitPente() {
		return true;
	}

	@Override
	protected float penteCible() {
		if (this.onGround || this.isInWater() && !this.isBeingRidden())
			return 0F;
		double dx = this.getPosX() - this.prevPosX, dy = this.getPosY() - this.prevPosY, dz = this.getPosZ() - this.prevPosZ;
		double h = Math.sqrt(dx * dx + dz * dz);
		if (h < 0.05 && Math.abs(dy) < 0.05)
			return 0F;
		return (float) MathHelper.clamp(Math.toDegrees(Math.atan2(dy, Math.max(h, 0.15))), -55, 55);
	}

	// ------------------------------------------------------------ nage : dans l'eau il se pilote comme en vol
	@Override
	public void travel(Vector3d mouvement) {
		if (!this.isAlive() || !this.isInWater()) {
			super.travel(mouvement);
			if (this.isAlive() && this.world.isRemote && this.isBeingRidden() && this.canPassengerSteer() && vole()) {
				// en l'air : pas plus haut que 4 blocs au-dessus de l'eau, et retour a l'eau au bout d'un court bond
				this.bond++;
				double h = hauteurEau();
				Vector3d m = this.getMotion();
				if (h > HAUT_MAX && m.y > -0.15)
					this.setMotion(m.x, -0.15, m.z);
				if (this.bond > BOND_MAX || h >= 99)
					changerVol(false);
			}
			return;
		}
		this.bond = 0;
		this.fallDistance = 0;
		if (vole())
			setVole(false);
		Entity e = this.getControllingPassenger();
		if (!(e instanceof LivingEntity) || !this.canBeSteered()) {
			// seul : il nage a sa guise (flotte un peu pour ne pas couler)
			this.setNoGravity(true);
			super.travel(mouvement);
			if (this.getAttackTarget() == null && this.getMotion().y < -0.05)
				this.setMotion(this.getMotion().mul(1, 0.5, 1));
			return;
		}
		LivingEntity cavalier = (LivingEntity) e;
		this.rotationYaw = cavalier.rotationYaw;
		this.prevRotationYaw = this.rotationYaw;
		this.rotationPitch = cavalier.rotationPitch * 0.5F;
		this.setRotation(this.rotationYaw, this.rotationPitch);
		this.renderYawOffset = this.rotationYaw;
		this.rotationYawHead = this.renderYawOffset;
		this.setNoGravity(true);
		if (this.canPassengerSteer()) {
			boolean monter = this.world.isRemote && DragonTouches.monter();
			boolean descendre = this.world.isRemote && DragonTouches.descendre();
			float avant = cavalier.moveForward;
			float cote = cavalier.moveStrafing * 0.5F;
			if (avant < 0)
				avant *= 0.4F;
			double v = 1.4;
			Vector3d regard = cavalier.getLookVec();
			double vy = monter ? 0.45 : descendre ? -0.45 : avant > 0 ? regard.y * v * avant : 0;
			// pres de la surface, la touche de montee le fait jaillir hors de l'eau (puis la garder enfoncee : il vole un instant)
			if (monter && !this.world.getFluidState(new BlockPos(this.getPosX(), this.getPosY() + this.getHeight() + 0.5, this.getPosZ())).isTagged(FluidTags.WATER))
				vy = 0.95;
			float yaw = this.rotationYaw * ((float) Math.PI / 180F);
			double fx = -MathHelper.sin(yaw), fz = MathHelper.cos(yaw);
			double vx = fx * v * avant + fz * v * cote;
			double vz = fz * v * avant - fx * v * cote;
			Vector3d m = this.getMotion();
			this.setMotion(m.x * 0.75 + vx * 0.25, m.y * 0.7 + vy * 0.3, m.z * 0.75 + vz * 0.25);
			this.move(MoverType.SELF, this.getMotion());
		} else if (cavalier instanceof PlayerEntity) {
			this.setMotion(Vector3d.ZERO);
		}
	}

	@Override
	protected void tickPouvoirs() {
		super.tickPouvoirs();
		if (this.isInWater()) {
			for (Entity p : this.getPassengers()) {
				if (p instanceof LivingEntity) {
					((LivingEntity) p).addPotionEffect(new EffectInstance(Effects.WATER_BREATHING, 220, 0, false, false));
					((LivingEntity) p).addPotionEffect(new EffectInstance(Effects.NIGHT_VISION, 260, 0, false, false));
				}
			}
			if (this.ticksExisted % 20 == 0 && this.getHealth() < this.getMaxHealth())
				this.heal(2);
		} else if (!vole() && !this.isBeingRidden()) {
			this.setNoGravity(false);
		} else if (vole() && !this.isBeingRidden() && hauteurEau() > HAUT_MAX + 2) {
			// seul, il ne vole pas non plus loin de l'eau
			setVole(false);
		}
	}

	// ------------------------------------------------------------ trombe d'eau
	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		sw.spawnParticle(ParticleTypes.SPLASH, p.x, p.y, p.z, 6, r, r, r, 0.2);
		sw.spawnParticle(ParticleTypes.FALLING_WATER, p.x, p.y, p.z, 2, r, r, r, 0.0);
		if (((int) (t * 10)) % 18 == 0)
			sw.spawnParticle(ParticleTypes.BUBBLE_POP, p.x, p.y, p.z, 2, r, r, r, 0.05);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 7)) {
			Vector3d d = c.getPositionVec().subtract(this.getPositionVec()).normalize();
			c.setMotion(c.getMotion().add(d.x * 0.8, 0.25, d.z * 0.8));
			c.velocityChanged = true;
			c.extinguish();
		}
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		// la trombe eteint les feux qu'elle touche
		for (double t = 2; t < portee; t += 1.5) {
			BlockPos p = new BlockPos(b.add(dir.scale(t)));
			for (int dy = 1; dy > -3; dy--) {
				BlockPos q = p.add(0, dy, 0);
				if (this.world.getBlockState(q).getBlock() instanceof AbstractFireBlock)
					this.world.setBlockState(q, Blocks.AIR.getDefaultState());
			}
		}
	}

	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		sw.spawnParticle(ParticleTypes.SPLASH, centre.x, centre.y, centre.z, 300, 5, 1, 5, 0.4);
		sw.spawnParticle(ParticleTypes.CLOUD, centre.x, centre.y, centre.z, 40, 5, 0.5, 5, 0.1);
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		if (!c.attackEntityFrom(DamageSource.causeMobDamage(this), 11))
			return false;
		c.extinguish();
		c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 1));
		return true;
	}

	@Override
	protected void particulesPluie(ServerWorld sw, Vector3d c) {
		for (int k = 0; k < 30; k++)
			sw.spawnParticle(ParticleTypes.FALLING_WATER, c.x, c.y - k * 0.8, c.z, 14, 4 + k * 0.1, 0.3, 4 + k * 0.1, 0.0);
		sw.spawnParticle(ParticleTypes.SPLASH, c.x, c.y - 20, c.z, 120, 6, 1, 6, 0.3);
	}

	@Override
	protected void touchePluie(LivingEntity e) {
		if (e.attackEntityFrom(DamageSource.causeMobDamage(this), 8)) {
			e.extinguish();
			e.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 2));
			e.setMotion(e.getMotion().x, -0.8, e.getMotion().z);
			e.velocityChanged = true;
		}
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
		if (!this.isInWater())
			sw.spawnParticle(ParticleTypes.DRIPPING_WATER, b.x, b.y, b.z, 1, 0.4, 0.1, 0.4, 0.0);
	}

	@Override
	public net.minecraft.util.SoundEvent getAmbientSound() {
		return this.isInWater() ? SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT : SoundEvents.ENTITY_ENDER_DRAGON_GROWL;
	}

	@Override
	protected float getSoundPitch() {
		return 0.55F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_ELDER_GUARDIAN_HURT;
	}

	@Override
	public net.minecraft.util.SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_ELDER_GUARDIAN_DEATH;
	}
}
