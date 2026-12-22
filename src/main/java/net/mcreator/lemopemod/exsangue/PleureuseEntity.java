package net.mcreator.lemopemod.exsangue;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.EntityType;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.LemopeBossMMO;
import net.mcreator.lemopemod.LemopeBossExsangues;

/**
 * La Pleureuse, pretresse des Exsangues : elle flotte, prie, et son masque cousu s'ouvre sur une gueule.
 * Son rituel de sang soigne les siens et appelle des Rampants : assez de degats pendant ce temps le brisent et la sonnent.
 */
public class PleureuseEntity extends ExsangueEntity {
	public static final int RITE = 1;
	private static final int DUREE_RITE = 100;
	private static final float POUR_BRISER = 18F;
	private int rite;
	private float subis;

	public PleureuseEntity(EntityType<? extends PleureuseEntity> type, World world) {
		super(type, world, 50);
		this.stepHeight = 2.1F; // elle flotte par-dessus les marches
	}

	@Override
	protected double portee() {
		return 3.4;
	}

	/** Appele par LemopeBossExsangues. */
	public void commencerRite() {
		this.rite = DUREE_RITE;
		this.subis = 0;
		setEtat(RITE);
		this.getNavigator().clearPath();
		this.playSound(SoundEvents.ENTITY_EVOKER_PREPARE_SUMMON, 3F, 0.5F);
	}

	@Override
	protected boolean isMovementBlocked() {
		return super.isMovementBlocked() || getEtat() == RITE;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote) {
			if (this.ticksExisted % 6 == 0 && this.isAlive()) // le sang qui goutte de ses doigts
				this.world.addParticle(SANG, this.getPosXRandom(1.2), this.getPosY() + 0.8 + this.rand.nextDouble(), this.getPosZRandom(1.2), 0, -0.05, 0);
			return;
		}
		if (!this.onGround && this.getMotion().y < -0.35)
			this.setMotion(this.getMotion().mul(1, 0.85, 1));
		if (getEtat() != RITE || !this.isAlive())
			return;
		ServerWorld sw = (ServerWorld) this.world;
		double r = 1 + 5 * this.rite / (double) DUREE_RITE; // le cercle se referme : le temps qu'il reste
		for (int i = 0; i < 10; i++) {
			double a = i * Math.PI / 5 + this.rite * 0.06;
			sw.spawnParticle(SANG, this.getPosX() + Math.cos(a) * r, this.getPosY() + 0.15, this.getPosZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
		}
		if (--this.rite <= 0) {
			setEtat(0);
			LemopeBossExsangues.finDuRite(this, sw);
		}
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float degats) {
		float avant = this.getHealth();
		boolean touche = super.attackEntityFrom(source, degats);
		if (touche && getEtat() == RITE && !this.world.isRemote && this.isAlive() && (this.subis += avant - this.getHealth()) >= POUR_BRISER) {
			setEtat(0);
			this.leve = 70;
			LemopeBossMMO.notifAutour(this, 32, "§4La Pleureuse", "§aRituel brisé : frappe !");
			this.playSound(SoundEvents.BLOCK_GLASS_BREAK, 3F, 0.5F);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.CRIT, this.getPosX(), this.getPosYHeight(0.9), this.getPosZ(), 40, 0.8, 0.6, 0.8, 0.2);
		}
		return touche;
	}

	@Override
	protected String fond() {
		return getEtat() == RITE ? "rite" : null;
	}

	@Override
	protected int dureeMort() {
		return 54;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState bloc) { // elle ne touche pas le sol
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_GHAST_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_VEX_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_GHAST_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.6F + this.rand.nextFloat() * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return 1.2F;
	}
}
