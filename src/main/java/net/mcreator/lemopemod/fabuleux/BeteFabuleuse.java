package net.mcreator.lemopemod.fabuleux;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;

import net.mcreator.lemopemod.nord.ActionAnimee;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Base commune du loup-garou, du minotaure et de la mimique : une robe (texture) et un etat envoyes aux joueurs, une animation de
 * mouvement, et des animations d'action lancees par un message (de MESSAGE a MESSAGE + nombre d'actions).
 */
public abstract class BeteFabuleuse extends MonsterEntity implements IAnimatable {
	private static final DataParameter<Byte> ROBE = EntityDataManager.createKey(BeteFabuleuse.class, DataSerializers.BYTE);
	private static final DataParameter<Byte> ETAT = EntityDataManager.createKey(BeteFabuleuse.class, DataSerializers.BYTE);
	private static final byte MESSAGE = 70;

	private final AnimationFactory factory = new AnimationFactory(this);
	private final ActionAnimee action = new ActionAnimee();

	protected BeteFabuleuse(EntityType<? extends BeteFabuleuse> type, World world) {
		super(type, world);
	}

	@Override
	public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
		return net.mcreator.lemopemod.outils.Cadrage.large(this);
	}

	// ------------------------------------------------------------------ ce que chaque bete definit
	/** Animation de mouvement en cours. */
	protected abstract String mouvement(boolean avance);

	/** Animations d'action, et leur duree en ticks. */
	protected abstract String[] actions();

	protected abstract int[] durees();

	/** Duree de l'animation de mort (ticks). */
	protected int dureeMort() {
		return 34;
	}

	// ------------------------------------------------------------------ robe et etat
	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(ROBE, (byte) 0);
		this.dataManager.register(ETAT, (byte) 0);
	}

	public int getRobe() {
		return this.dataManager.get(ROBE);
	}

	public void setRobe(int robe) {
		this.dataManager.set(ROBE, (byte) MathHelper.clamp(robe, 0, 3));
	}

	public int getEtat() {
		return this.dataManager.get(ETAT);
	}

	protected void setEtat(int etat) {
		if (getEtat() != etat)
			this.dataManager.set(ETAT, (byte) etat);
	}

	@Override
	public void notifyDataManagerChange(DataParameter<?> key) {
		super.notifyDataManagerChange(key);
		if (ETAT.equals(key))
			this.recalculateSize();
	}

	@Override
	@Nullable
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		setRobe(Fabuleux.tirerRobe(this.rand));
		return super.onInitialSpawn(world, difficulty, reason, data, tag);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putByte("Robe", (byte) getRobe());
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		setRobe(nbt.getByte("Robe"));
	}

	// ------------------------------------------------------------------ combat
	static boolean proie(@Nullable LivingEntity e) {
		return e != null && e.isAlive() && !(e instanceof PlayerEntity && (((PlayerEntity) e).isCreative() || e.isSpectator()));
	}

	/** Les betes de ce groupe ne craignent pas la lumiere. */
	@Override
	public float getBlockPathWeight(BlockPos pos, IWorldReader monde) {
		return 0.0F;
	}

	/** Devant elle, a l'horizontale. */
	protected Vector3d devant() {
		float a = this.renderYawOffset * ((float) Math.PI / 180F);
		return new Vector3d(-MathHelper.sin(a), 0, MathHelper.cos(a));
	}

	/** Etres vivants dans une boule placee devant elle (sans elle, ni les joueurs en creatif). */
	protected List<LivingEntity> devant(double distance, double rayon) {
		Vector3d c = this.getPositionVec().add(devant().scale(distance)).add(0, 1, 0);
		return this.world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(c, c).grow(rayon, 2, rayon),
				e -> e != this && proie(e) && !this.isOnSameTeam(e));
	}

	protected void lancer(int n) {
		this.world.setEntityState(this, (byte) (MESSAGE + n));
	}

	@Override
	public void handleStatusUpdate(byte id) {
		if (id >= MESSAGE && id < MESSAGE + actions().length)
			this.action.lancer(actions()[id - MESSAGE], durees()[id - MESSAGE], this.ticksExisted);
		else
			super.handleStatusUpdate(id);
	}

	/** Le corps reste le temps de l'animation de mort. */
	@Override
	protected void onDeathUpdate() {
		if (++this.deathTime < dureeMort())
			return;
		this.remove();
		for (int i = 0; i < 20; i++)
			this.world.addParticle(ParticleTypes.POOF, this.getPosXRandom(1.0), this.getPosYRandom(), this.getPosZRandom(1.0), this.rand.nextGaussian() * 0.02,
					this.rand.nextGaussian() * 0.02, this.rand.nextGaussian() * 0.02);
	}

	// ------------------------------------------------------------------ animations
	private <E extends IAnimatable> PlayState mouvementCtl(AnimationEvent<E> event) {
		boolean mort = this.getHealth() <= 0;
		event.getController().setAnimation(new AnimationBuilder().addAnimation(mort ? "death" : mouvement(event.isMoving()),
				mort ? EDefaultLoopTypes.HOLD_ON_LAST_FRAME : EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState actionCtl(AnimationEvent<E> event) {
		return this.getHealth() <= 0 ? PlayState.STOP : this.action.jouer(event, this.ticksExisted);
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 5, this::mouvementCtl));
		data.addAnimationController(new AnimationController<>(this, "action", 2, this::actionCtl));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
