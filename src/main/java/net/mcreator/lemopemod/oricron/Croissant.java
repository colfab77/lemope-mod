package net.mcreator.lemopemod.oricron;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.IndirectEntityDamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.enchantment.EnchantmentHelper;

import net.mcreator.lemopemod.magie.Ctx;

import javax.annotation.Nullable;

import java.util.Set;
import java.util.HashSet;

/** Le croissant que lache la lame d'oricron : il file droit, traverse les ennemis et s'eteint sur un mur. Jamais sauvegarde. */
public class Croissant extends Entity {
	private static final DataParameter<Integer> ECLATS = EntityDataManager.createKey(Croissant.class, DataSerializers.VARINT);
	public static final int VIE = 16;
	private static final double VITESSE = 1.3;
	private final Set<Entity> touches = new HashSet<>();
	@Nullable
	private PlayerEntity porteur;
	private ItemStack lame = ItemStack.EMPTY;

	public Croissant(EntityType<? extends Croissant> type, World w) {
		super(type, w);
		this.noClip = true;
		this.setNoGravity(true);
	}

	void lancer(PlayerEntity j, int eclats, ItemStack lame) {
		this.porteur = j;
		this.lame = lame.copy();
		this.dataManager.set(ECLATS, eclats);
		Vector3d v = j.getLookVec();
		this.setPosition(j.getPosX() + v.x, j.getPosYEye() - 0.5 + v.y, j.getPosZ() + v.z);
		this.setMotion(v.scale(VITESSE));
		PouvoirsOricron.orienter(this, v);
	}

	@Override
	protected void registerData() {
		this.dataManager.register(ECLATS, 1);
	}

	/** Sa largeur, en blocs. */
	public float largeur() {
		return 2.2F + 0.5F * this.dataManager.get(ECLATS);
	}

	@Override
	public void tick() {
		super.tick();
		Vector3d de = this.getPositionVec(), vers = de.add(this.getMotion());
		if (!this.world.isRemote) {
			if (this.porteur == null || !this.porteur.isAlive() || this.ticksExisted > VIE) {
				this.remove();
				return;
			}
			RayTraceResult mur = this.world.rayTraceBlocks(new RayTraceContext(de, vers, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, this));
			boolean bloque = mur.getType() != RayTraceResult.Type.MISS;
			couper(de, bloque ? mur.getHitVec() : vers);
			if (bloque) {
				((ServerWorld) this.world).spawnParticle(ParticleTypes.LAVA, mur.getHitVec().x, mur.getHitVec().y, mur.getHitVec().z, 6, 0.4, 0.2, 0.4, 0);
				this.world.playSound(null, this.getPosX(), this.getPosY(), this.getPosZ(), SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, 0.7F, 0.6F);
				this.remove();
				return;
			}
		} else {
			float a = this.rotationYaw * ((float) Math.PI / 180F);
			double r = (this.rand.nextDouble() - 0.5) * largeur();
			this.world.addParticle(ParticleTypes.FLAME, de.x + Math.cos(a) * r, de.y, de.z - Math.sin(a) * r, 0, 0, 0);
		}
		this.setPosition(vers.x, vers.y, vers.z);
	}

	private void couper(Vector3d de, Vector3d a) {
		int n = this.dataManager.get(ECLATS);
		double large = largeur() / 2;
		for (LivingEntity x : this.world.getEntitiesWithinAABB(LivingEntity.class, new net.minecraft.util.math.AxisAlignedBB(de, a).grow(large, 0.8, large),
				x -> Ctx.ennemi(this.porteur, x) && !this.touches.contains(x))) {
			// la boite est carree, le croissant est rond : on mesure depuis le trajet
			Vector3d c = x.getPositionVec().add(0, x.getHeight() / 2, 0).subtract(de), t = a.subtract(de);
			double k = t.lengthSquared() < 1.0E-4 ? 0 : Math.max(0, Math.min(1, c.dotProduct(t) / t.lengthSquared()));
			Vector3d ecart = c.subtract(t.scale(k));
			if (Math.sqrt(ecart.x * ecart.x + ecart.z * ecart.z) > large + x.getWidth() / 2)
				continue;
			this.touches.add(x);
			x.hurtResistantTime = 0;
			float coup = 8 + 6 * n + EnchantmentHelper.getModifierForCreature(this.lame, x.getCreatureAttribute());
			if (x.attackEntityFrom(new IndirectEntityDamageSource("player", this, this.porteur), coup)) {
				Vector3d v = this.getMotion();
				x.applyKnockback(0.3F + 0.1F * n, -v.x, -v.z);
				((ServerWorld) this.world).spawnParticle(ParticleTypes.SWEEP_ATTACK, x.getPosX(), x.getPosYHeight(0.5), x.getPosZ(), 1, 0, 0, 0, 0);
				((ServerWorld) this.world).spawnParticle(ParticleTypes.CRIT, x.getPosX(), x.getPosYHeight(0.5), x.getPosZ(), 10, 0.3, 0.4, 0.3, 0.3);
			}
		}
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
