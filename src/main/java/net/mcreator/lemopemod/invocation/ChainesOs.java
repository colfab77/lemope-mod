package net.mcreator.lemopemod.invocation;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.entity.DragonsqueletteEntity;

import javax.annotation.Nullable;

/**
 * Les chaines de l'arc d'os : elles sortent de terre sous une creature en vol, la tirent au sol, puis l'y retiennent.
 * L'entite est posee au sol ; elle bouge sa proie apres que celle-ci a joue son tour. Jamais sauvegardee.
 */
public class ChainesOs extends Entity {
	private static final DataParameter<Integer> PROIE = EntityDataManager.createKey(ChainesOs.class, DataSerializers.VARINT);
	/** Descente en blocs par tic, et duree la plus longue de la chute. */
	private static final double DESCENTE = 1.1;
	private static final int CHUTE_MAX = 100, PORTEE = 96;

	@Nullable
	private MobEntity proie;
	@Nullable
	private PlayerEntity archer;
	private int duree, tenue;
	private double hauteur;
	private boolean auSol;

	public ChainesOs(EntityType<? extends ChainesOs> type, World w) {
		super(type, w);
		this.noClip = true;
		this.setNoGravity(true);
	}

	/** Le sol (ou l'eau) sous une creature, ou null s'il n'y en a pas. */
	@Nullable
	static Vector3d sol(LivingEntity x) {
		Vector3d de = x.getPositionVec().add(0, 0.5, 0);
		RayTraceResult r = x.world.rayTraceBlocks(
				new RayTraceContext(de, de.add(0, -PORTEE, 0), RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.ANY, x));
		return r.getType() == RayTraceResult.Type.MISS ? null : r.getHitVec();
	}

	static void enchainer(PlayerEntity archer, MobEntity proie, Vector3d sol, int duree) {
		ChainesOs c = new ChainesOs(ArmesDesMorts.CHAINES, proie.world);
		c.archer = archer;
		c.proie = proie;
		c.duree = duree;
		c.hauteur = proie.getPosY() - sol.y;
		c.dataManager.set(PROIE, proie.getEntityId());
		c.setPosition(sol.x, sol.y, sol.z);
		proie.stopRiding();
		proie.world.addEntity(c);
		c.son(SoundEvents.BLOCK_CHAIN_PLACE, 2F, 0.6F);
		c.son(SoundEvents.ENTITY_SKELETON_HURT, 1.5F, 0.5F);
		c.terre(40);
	}

	@Override
	protected void registerData() {
		this.dataManager.register(PROIE, -1);
	}

	@Nullable
	public Entity proie() {
		return this.world.getEntityByID(this.dataManager.get(PROIE));
	}

	@Override
	public void tick() {
		super.tick();
		if (this.world.isRemote)
			return;
		if (proie == null || !proie.isAlive() || proie.world != this.world || this.ticksExisted > CHUTE_MAX + duree) {
			this.remove();
			return;
		}
		// ni l'elan ni l'IA de la creature ne comptent : elle reste a la verticale des chaines
		double y = Math.max(this.getPosY(), Math.min(proie.getPosY(), this.getPosY() + hauteur) - (auSol ? 0 : DESCENTE));
		hauteur = y - this.getPosY();
		proie.setPosition(this.getPosX(), y, this.getPosZ());
		proie.setMotion(Vector3d.ZERO);
		proie.velocityChanged = true;
		proie.fallDistance = 0;
		if (!auSol && hauteur < 0.05) {
			auSol = true;
			ecraser();
		}
		if (auSol && ++tenue > duree) {
			son(SoundEvents.BLOCK_CHAIN_BREAK, 2F, 0.7F);
			son(SoundEvents.ENTITY_SKELETON_DEATH, 1F, 0.6F);
			particules(30);
			this.remove();
		}
	}

	private void ecraser() {
		son(SoundEvents.ENTITY_GENERIC_EXPLODE, 1.5F, 0.6F);
		son(SoundEvents.BLOCK_CHAIN_FALL, 2F, 0.6F);
		terre(80);
		proie.hurtResistantTime = 0;
		proie.attackEntityFrom(archer == null ? DamageSource.FALL : DamageSource.causeIndirectMagicDamage(this, archer), 10);
		if (proie instanceof DragonsqueletteEntity.CustomEntity && proie.isAlive())
			((DragonsqueletteEntity.CustomEntity) proie).ia.clouer();
	}

	private void son(net.minecraft.util.SoundEvent s, float volume, float ton) {
		this.world.playSound(null, this.getPosX(), this.getPosY(), this.getPosZ(), s, SoundCategory.PLAYERS, volume, ton);
	}

	private void terre(int n) {
		double l = proie.getWidth() / 2 + 0.6;
		((ServerWorld) this.world).spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.getDefaultState()), this.getPosX(),
				this.getPosY() + 0.3, this.getPosZ(), n, l, 0.2, l, 0.15);
	}

	private void particules(int n) {
		double l = proie.getWidth() / 2 + 0.3;
		((ServerWorld) this.world).spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.getDefaultState()), this.getPosX(),
				this.getPosY() + proie.getHeight() / 2, this.getPosZ(), n, l, proie.getHeight() / 4, l, 0.1);
	}

	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(12, PORTEE, 12);
	}

	@Override
	protected void readAdditional(CompoundNBT nbt) {
	}

	@Override
	protected void writeAdditional(CompoundNBT nbt) {
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}
}
