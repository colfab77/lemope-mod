package net.mcreator.lemopemod.exsangue;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;

import javax.annotation.Nullable;

/**
 * Le Veilleur pendu : il dort au plafond, drape dans ses ailes. Accroupi, on peut passer dessous sans le reveiller.
 * Reveille, il tourne au-dessus de sa proie, pique sur elle toutes serres dehors, se bat au sol, puis s'envole a nouveau.
 * Sans ennemi, il remonte dormir au plafond le plus proche.
 */
public class VeilleurEntity extends ExsangueEntity {
	public static final int SOL = 0, DORT = 1, VOL = 2, PIQUE = 3, RETOUR = 4;
	/** Du bas de sa boite jusqu'au plafond ou il s'accroche (pose « sleep » : pieds a 80 pixels). */
	private static final double PENDU = 5.0;
	private int minuteur, ennui;
	private double plafond, viseX, viseY, viseZ;

	public VeilleurEntity(EntityType<? extends VeilleurEntity> type, World world) {
		super(type, world, 30);
	}

	@Override
	protected double portee() {
		return 2.9;
	}

	// ------------------------------------------------------------------ le plafond
	/** Hauteur du plafond ou il peut se pendre au-dessus de cet endroit, ou -1. */
	static double plafond(IWorldReader monde, BlockPos p, int max) {
		BlockPos.Mutable q = new BlockPos.Mutable(p.getX(), p.getY(), p.getZ());
		for (int h = 0; h <= max; h++) {
			q.setPos(p.getX(), p.getY() + h, p.getZ());
			if (!monde.getBlockState(q).getCollisionShape(monde, q).isEmpty())
				return h >= 7 ? q.getY() : -1;
		}
		return -1;
	}

	private void sEndormir(double y) {
		this.plafond = y;
		setEtat(DORT);
		this.setNoGravity(true);
		this.setMotion(Vector3d.ZERO);
		this.setPosition(Math.floor(this.getPosX()) + 0.5, y - PENDU, Math.floor(this.getPosZ()) + 0.5);
		this.setAttackTarget(null);
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld monde, DifficultyInstance difficulte, SpawnReason raison, @Nullable ILivingEntityData data, @Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(monde, difficulte, raison, data, tag);
		double y = plafond(monde, this.getPosition(), 20);
		if (y > 0)
			sEndormir(y);
		return r;
	}

	private void seReveiller() {
		if (getEtat() != DORT)
			return;
		this.leve = DUREE_REVEIL;
		decoller();
		this.world.setEntityState(this, REVEIL);
		this.playSound(SoundEvents.ENTITY_PHANTOM_DEATH, 3F, 0.5F);
	}

	private void decoller() {
		setEtat(VOL);
		this.setNoGravity(true);
		this.minuteur = 70 + this.rand.nextInt(50);
		this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_FLAP, 1.5F, 1.2F);
	}

	private void seAuSol() {
		setEtat(SOL);
		this.setNoGravity(false);
		this.minuteur = 130 + this.rand.nextInt(80);
		this.ennui = 0;
	}

	// ------------------------------------------------------------------ vol
	@Override
	protected boolean isMovementBlocked() {
		return super.isMovementBlocked() || getEtat() != SOL;
	}

	@Override
	public void livingTick() {
		if (!this.world.isRemote && this.isAlive())
			agir((ServerWorld) this.world);
		else if (!this.isAlive())
			this.setNoGravity(false);
		super.livingTick();
	}

	private void agir(ServerWorld sw) {
		LivingEntity cible = this.getAttackTarget();
		if (cible != null && (!proie(cible) || this.getDistanceSq(cible) > 48 * 48)) {
			this.setAttackTarget(null);
			cible = null;
		}
		switch (getEtat()) {
			case DORT :
				dormir();
				break;
			case VOL :
				tournoyer(sw, cible);
				break;
			case PIQUE :
				piquer(sw, cible);
				break;
			case RETOUR :
				if (cible != null)
					decoller();
				else if (this.getPosY() >= this.plafond - PENDU - 0.3)
					sEndormir(this.plafond);
				else if (this.minuteur-- <= 0)
					seAuSol();
				else
					this.setMotion(0, 0.3, 0);
				break;
			default :
				auSol(sw, cible);
		}
	}

	private void dormir() {
		this.setMotion(Vector3d.ZERO);
		this.rotationPitch = 0;
		this.rotationYawHead = this.renderYawOffset = this.rotationYaw;
		if (this.ticksExisted % 10 != 0)
			return;
		BlockPos p = new BlockPos(this.getPosX(), this.plafond, this.getPosZ());
		if (this.world.getBlockState(p).getCollisionShape(this.world, p).isEmpty()) { // on a casse son plafond
			seReveiller();
			return;
		}
		for (PlayerEntity j : this.world.getPlayers()) {
			double dx = j.getPosX() - this.getPosX(), dz = j.getPosZ() - this.getPosZ(), dy = this.getPosY() - j.getPosY(), r = j.isSneaking() ? 2.5 : 9;
			if (proie(j) && dx * dx + dz * dz < r * r && dy < 18 && dy > -6 && this.canEntityBeSeen(j)) {
				this.setAttackTarget(j);
				seReveiller();
				return;
			}
		}
	}

	/** Il se dirige vers un point, sans a-coups, le corps tourne vers sa course. */
	private void aller(double x, double y, double z, double vitesse, double souplesse) {
		Vector3d v = new Vector3d(x - this.getPosX(), y - this.getPosY(), z - this.getPosZ());
		double d = v.length();
		if (d > 0.01)
			v = v.scale(Math.min(vitesse, d * 0.25) / d);
		Vector3d m = this.getMotion().scale(1 - souplesse).add(v.scale(souplesse));
		this.setMotion(m);
		if (m.x * m.x + m.z * m.z > 0.002) {
			float lacet = (float) (MathHelper.atan2(m.z, m.x) * 180 / Math.PI) - 90;
			this.rotationYaw = this.rotationYaw + MathHelper.clamp(MathHelper.wrapDegrees(lacet - this.rotationYaw), -14, 14);
			this.renderYawOffset = this.rotationYawHead = this.rotationYaw;
		}
	}

	private void tournoyer(ServerWorld sw, @Nullable LivingEntity cible) {
		if (this.leve > 0) { // il se decroche
			this.setMotion(0, this.leve > 12 ? -0.02 : -0.16, 0);
			return;
		}
		if (this.ticksExisted % 18 == 0)
			this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_FLAP, 0.7F, 1.3F);
		if (cible == null) {
			if (--this.minuteur < 0) {
				double y = plafond(this.world, this.getPosition(), 20);
				if (y > 0) {
					this.plafond = y;
					this.minuteur = 100;
					setEtat(RETOUR);
				} else {
					aller(this.getPosX(), this.getPosY() - 6, this.getPosZ(), 0.3, 0.2);
					if (this.onGround)
						seAuSol();
				}
			}
			return;
		}
		double a = this.ticksExisted * 0.055, haut = Math.min(6, hauteurLibre(cible));
		aller(cible.getPosX() + Math.cos(a) * 7, cible.getPosY() + haut, cible.getPosZ() + Math.sin(a) * 7, 0.55, 0.14);
		if (--this.minuteur <= 0 && this.canEntityBeSeen(cible) && this.getDistanceSq(cible) < 22 * 22) {
			setEtat(PIQUE);
			this.minuteur = 60;
			this.playSound(SoundEvents.ENTITY_PHANTOM_SWOOP, 3F, 0.6F);
		} else if (this.minuteur < -160) // il ne trouve pas de passage : il continue a pied
			seAuSol();
	}

	private double hauteurLibre(LivingEntity cible) {
		BlockPos p = cible.getPosition();
		for (int h = 2; h < 12; h++)
			if (this.world.getBlockState(p.up(h)).getMaterial().blocksMovement())
				return Math.max(1, h - 5);
		return 6;
	}

	/** Une demi-seconde d'annonce au sol, puis la descente en ligne droite : il suffit de quitter le cercle. */
	private void piquer(ServerWorld sw, @Nullable LivingEntity cible) {
		this.minuteur--;
		if (this.minuteur > 44) {
			if (cible != null && this.minuteur > 50) {
				this.viseX = cible.getPosX();
				this.viseY = cible.getPosY();
				this.viseZ = cible.getPosZ();
			}
			aller(this.getPosX(), this.getPosY() + 0.6, this.getPosZ(), 0.1, 0.3);
			for (int i = 0; i < 12; i++)
				sw.spawnParticle(SANG, this.viseX + Math.cos(i * Math.PI / 6) * 2.2, this.viseY + 0.1, this.viseZ + Math.sin(i * Math.PI / 6) * 2.2, 1, 0, 0, 0, 0);
			return;
		}
		aller(this.viseX, this.viseY, this.viseZ, 1.15, 0.5);
		for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(0.5), e -> e == this.getAttackTarget() || e instanceof PlayerEntity && proie(e)))
			if (this.attackEntityAsMob(e)) {
				e.applyKnockback(1.2F, this.getPosX() - e.getPosX(), this.getPosZ() - e.getPosZ());
				e.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 40, 1));
				seAuSol();
				return;
			}
		if (this.onGround || this.minuteur <= 0 || this.getDistanceSq(this.viseX, this.viseY, this.viseZ) < 1.5) {
			this.playSound(SoundEvents.ENTITY_RAVAGER_STEP, 2F, 0.6F);
			this.leve = 25; // rate : il reste sonne un instant
			seAuSol();
		}
	}

	private void auSol(ServerWorld sw, @Nullable LivingEntity cible) {
		if (this.isInWater() && this.leve <= 0) {
			decoller();
			return;
		}
		if (cible != null) {
			this.ennui = 0;
			if (--this.minuteur <= 0 && this.onGround && !this.world.getBlockState(this.getPosition().up(6)).getMaterial().blocksMovement())
				decoller();
			else if (this.ticksExisted % 40 == 0 && auSoleil())
				this.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 60, 0, false, false));
			return;
		}
		if (++this.ennui > 160 && this.ennui % 40 == 0) {
			double y = plafond(this.world, this.getPosition(), 20);
			if (y > 0) {
				this.plafond = y;
				this.minuteur = 100;
				this.setNoGravity(true);
				setEtat(RETOUR);
			}
		}
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float degats) {
		boolean dormait = getEtat() == DORT;
		boolean touche = super.attackEntityFrom(source, dormait ? degats * 2 : degats); // surpris dans son sommeil
		if (touche && dormait && !this.world.isRemote && this.isAlive()) {
			if (source.getTrueSource() instanceof LivingEntity && proie((LivingEntity) source.getTrueSource()))
				this.setAttackTarget((LivingEntity) source.getTrueSource());
			seReveiller();
		}
		return touche;
	}

	@Override
	public boolean canBePushed() {
		return getEtat() == SOL && super.canBePushed();
	}

	@Override
	protected String fond() {
		switch (getEtat()) {
			case DORT :
				return "sleep";
			case VOL :
			case RETOUR :
				return "vol";
			case PIQUE :
				return "pique";
			default :
				return null;
		}
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Etat", getEtat() == DORT ? DORT : SOL);
		nbt.putDouble("Plafond", this.plafond);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.plafond = nbt.getDouble("Plafond");
		setEtat(nbt.getInt("Etat") == DORT ? DORT : SOL);
		this.setNoGravity(getEtat() == DORT);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return getEtat() == DORT ? null : SoundEvents.ENTITY_PHANTOM_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_PHANTOM_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PHANTOM_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.45F + this.rand.nextFloat() * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return 1.6F;
	}
}
