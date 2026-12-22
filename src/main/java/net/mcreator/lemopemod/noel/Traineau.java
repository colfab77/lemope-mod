package net.mcreator.lemopemod.noel;

import javax.annotation.Nullable;
import net.mcreator.lemopemod.dragon.DragonTouches;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.NetworkHooks;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

/**
 * Le traineau de guerre et ses deux rennes : 2 places cote a cote, glisse vite sur la neige et vole.
 * Memes commandes que le vautour messager : Espace pour s'envoler et monter, Ctrl pour descendre, sinon il suit le regard.
 * Rien ne le blesse ; un coup donne a pied le range (il redevient un grelot).
 */
public class Traineau extends MobEntity implements IAnimatable {
	private static final DataParameter<Boolean> VOL = EntityDataManager.createKey(Traineau.class, DataSerializers.BOOLEAN);
	private static final double SIEGE_ARRIERE = 0.58, SIEGE_COTE = 0.34;

	private final AnimationFactory factory = new AnimationFactory(this);
	private int enLAir;

	public Traineau(EntityType<? extends MobEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.1F;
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
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(3.5, 1.5, 3.5);
	}

	// ================================================================== monter
	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (joueur.isSecondaryUseActive() || !canFitPassenger(joueur))
			return ActionResultType.PASS;
		if (!this.world.isRemote) {
			if (this.getPassengers().isEmpty())
				joueur.rotationYaw = this.rotationYaw;
			joueur.startRiding(this);
		}
		return ActionResultType.func_233537_a_(this.world.isRemote);
	}

	@Override
	protected boolean canFitPassenger(Entity passager) {
		return this.getPassengers().size() < 2;
	}

	@Nullable
	@Override
	public Entity getControllingPassenger() {
		return this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
	}

	@Override
	public boolean canBeSteered() {
		return this.getControllingPassenger() instanceof PlayerEntity;
	}

	@Override
	public double getMountedYOffset() {
		return 0.39D;
	}

	@Override
	public void updatePassenger(Entity passager) {
		if (!this.isPassenger(passager))
			return;
		float r = this.renderYawOffset * ((float) Math.PI / 180F);
		double cote = this.getPassengers().size() < 2 ? 0 : this.getPassengers().indexOf(passager) == 0 ? SIEGE_COTE : -SIEGE_COTE;
		passager.setPosition(this.getPosX() + MathHelper.sin(r) * SIEGE_ARRIERE + MathHelper.cos(r) * cote,
				this.getPosY() + this.getMountedYOffset() + passager.getYOffset(), this.getPosZ() - MathHelper.cos(r) * SIEGE_ARRIERE + MathHelper.sin(r) * cote);
	}

	@Override
	public void travel(Vector3d mouvement) {
		if (!this.isAlive() || !this.canBeSteered()) {
			this.setNoGravity(false);
			super.travel(Vector3d.ZERO);
			return;
		}
		LivingEntity c = (LivingEntity) this.getControllingPassenger();
		// un attelage tourne moins vite qu'une tete
		this.rotationYaw = this.rotationYaw + MathHelper.clamp(MathHelper.wrapDegrees(c.rotationYaw - this.rotationYaw), -7F, 7F);
		this.prevRotationYaw = this.rotationYaw;
		this.setRotation(this.rotationYaw, 0F);
		this.renderYawOffset = this.rotationYaw;
		this.rotationYawHead = this.rotationYaw;
		float avant = c.moveForward < 0 ? c.moveForward * 0.35F : c.moveForward;
		if (!this.canPassengerSteer()) {
			this.setMotion(Vector3d.ZERO);
			return;
		}
		boolean monter = this.world.isRemote && DragonTouches.monter();
		boolean descendre = this.world.isRemote && DragonTouches.descendre();
		if (this.onGround && !monter) {
			this.setNoGravity(false);
			BlockState sol = this.world.getBlockState(new BlockPos(this.getPosX(), this.getPosY() - 0.2, this.getPosZ()));
			Material m = sol.getMaterial();
			boolean neige = m == Material.SNOW || m == Material.SNOW_BLOCK || m == Material.ICE || m == Material.PACKED_ICE
					|| this.world.getBlockState(this.getPosition()).getMaterial() == Material.SNOW;
			this.setAIMoveSpeed((float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * (neige ? 1.5F : 1.0F));
			super.travel(new Vector3d(0, mouvement.y, avant));
			return;
		}
		this.setNoGravity(true);
		this.fallDistance = 0;
		double vitesse = c.isSprinting() ? 1.2 : 0.85;
		double vy = monter ? 0.5 : descendre ? -0.55 : avant > 0 ? c.getLookVec().y * vitesse * avant : -0.03;
		float yaw = this.rotationYaw * ((float) Math.PI / 180F);
		Vector3d m = this.getMotion();
		this.setMotion(m.x * 0.75 - MathHelper.sin(yaw) * vitesse * avant * 0.25, m.y * 0.5 + vy * 0.5, m.z * 0.75 + MathHelper.cos(yaw) * vitesse * avant * 0.25);
		this.move(MoverType.SELF, this.getMotion());
	}

	@Override
	public void livingTick() {
		super.livingTick();
		Vector3d m = this.getMotion();
		if (!this.onGround && m.y < -0.1 && !this.hasNoGravity())
			this.setMotion(m.x, m.y * 0.7, m.z);
		double dx = this.getPosX() - this.prevPosX, dz = this.getPosZ() - this.prevPosZ;
		boolean avance = dx * dx + dz * dz > 0.01;
		if (this.world.isRemote) {
			if (avance) {
				float r = this.renderYawOffset * ((float) Math.PI / 180F);
				for (int s = -1; s <= 1; s += 2)
					this.world.addParticle(enVol() ? ParticleTypes.FIREWORK : ParticleTypes.ITEM_SNOWBALL, this.getPosX() + MathHelper.sin(r) * 2.0 + MathHelper.cos(r) * 0.5 * s,
							this.getPosY() + 0.1, this.getPosZ() - MathHelper.cos(r) * 2.0 + MathHelper.sin(r) * 0.5 * s, 0, 0.02, 0);
			}
			return;
		}
		this.enLAir = this.onGround || this.isInWater() ? 0 : this.enLAir + 1;
		this.dataManager.set(VOL, this.enLAir > 4);
		if (avance && this.ticksExisted % 12 == 0)
			this.world.playSound(null, this.getPosition(), SoundEvents.BLOCK_NOTE_BLOCK_BELL, SoundCategory.NEUTRAL, 0.5F, 1.4F + this.rand.nextFloat() * 0.5F);
	}

	// ================================================================== solide, et rangeable
	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (this.world.isRemote || this.removed)
			return false;
		if (source == DamageSource.OUT_OF_WORLD)
			return super.attackEntityFrom(source, amount);
		Entity e = source.getTrueSource();
		if (e instanceof PlayerEntity && source.getImmediateSource() == e && !this.isPassenger(e) && !this.isBeingRidden()) {
			if (!((PlayerEntity) e).isCreative())
				this.entityDropItem(new ItemStack(ClanNoel.grelot));
			this.playSound(SoundEvents.BLOCK_BELL_USE, 1F, 1.6F);
			this.remove();
			return true;
		}
		return false;
	}

	@Override
	public boolean canBePushed() {
		return false;
	}

	@Override
	protected void collideWithEntity(Entity autre) {
		if (this.isBeingRidden())
			super.collideWithEntity(autre);
	}

	@Override
	public boolean isPushedByWater() {
		return false;
	}

	@Override
	public boolean onLivingFall(float distance, float multiplier) {
		return false;
	}

	@Override
	protected void updateFallState(double y, boolean onGround, BlockState state, BlockPos pos) {
	}

	// ================================================================== animations
	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		String a = enVol() ? "vol" : event.isMoving() ? (this.isBeingRidden() ? "run" : "walk") : "idle";
		event.getController().setAnimation(new AnimationBuilder().addAnimation(a, EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 5, this::mouvement));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
