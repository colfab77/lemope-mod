package net.mcreator.lemopemod.oricron;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.IndirectEntityDamageSource;
import net.minecraft.particles.ParticleTypes;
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

/** La lance d'oricron en vol : elle transperce, se plante un instant dans un mur, puis revient a la main qui l'a jetee. Jamais sauvegardee. */
public class LanceJetee extends Entity {
	private static final int ALLER = 22, PLANTEE = 12, VIE_MAX = 200;
	private static final float COUP = 20, RETOUR = 12;
	private final Set<Entity> touches = new HashSet<>();
	@Nullable
	private PlayerEntity porteur;
	private ItemStack lance = ItemStack.EMPTY;
	private boolean revient;
	private int plantee;

	public LanceJetee(EntityType<? extends LanceJetee> type, World w) {
		super(type, w);
		this.noClip = true;
		this.setNoGravity(true);
	}

	void lancer(PlayerEntity j, ItemStack s) {
		this.porteur = j;
		this.lance = s.copy();
		Vector3d v = j.getLookVec();
		this.setPosition(j.getPosX() + v.x, j.getPosYEye() - 0.2 + v.y, j.getPosZ() + v.z);
		this.setMotion(v.scale(1.9));
		PouvoirsOricron.orienter(this, v);
	}

	@Override
	protected void registerData() {
	}

	@Override
	public void tick() {
		super.tick();
		if (this.world.isRemote) {
			Vector3d v = this.getMotion();
			if (v.lengthSquared() > 0.01) {
				this.world.addParticle(ParticleTypes.CRIT, this.getPosX(), this.getPosY() + 0.2, this.getPosZ(), 0, 0, 0);
				this.setPosition(this.getPosX() + v.x, this.getPosY() + v.y, this.getPosZ() + v.z);
			}
			return;
		}
		if (this.porteur == null || !this.porteur.isAlive() || this.porteur.world != this.world || this.ticksExisted > VIE_MAX) {
			this.remove();
			return;
		}
		if (this.plantee > 0) {
			if (--this.plantee == 0)
				rappeler();
			return;
		}
		Vector3d de = this.getPositionVec();
		if (this.revient) {
			Vector3d main = this.porteur.getPositionVec().add(0, this.porteur.getHeight() * 0.65, 0), v = main.subtract(de);
			if (v.length() < 1.8) {
				attraper();
				return;
			}
			v = v.normalize().scale(Math.min(2.4, 1.2 + this.ticksExisted * 0.02));
			this.setMotion(v);
			PouvoirsOricron.orienter(this, v.scale(-1)); // elle revient par la hampe
			this.velocityChanged = true;
			percer(de, de.add(v), RETOUR);
			this.setPosition(de.x + v.x, de.y + v.y, de.z + v.z);
			return;
		}
		Vector3d v = this.getMotion(), vers = de.add(v);
		RayTraceResult mur = this.world.rayTraceBlocks(new RayTraceContext(de, vers, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, this));
		boolean bloque = mur.getType() != RayTraceResult.Type.MISS;
		if (bloque)
			vers = mur.getHitVec().subtract(v.normalize().scale(0.6));
		percer(de, vers, COUP);
		this.setPosition(vers.x, vers.y, vers.z);
		if (bloque) {
			this.setMotion(Vector3d.ZERO);
			this.velocityChanged = true;
			this.plantee = PLANTEE;
			son(SoundEvents.ITEM_TRIDENT_HIT_GROUND, 1F, 0.8F);
		} else if (this.ticksExisted >= ALLER)
			rappeler();
	}

	private void rappeler() {
		this.revient = true;
		this.touches.clear();
		son(SoundEvents.ITEM_TRIDENT_RETURN, 1.5F, 0.9F);
	}

	private void attraper() {
		if (this.porteur.getCooldownTracker().hasCooldown(this.lance.getItem()))
			this.porteur.getCooldownTracker().removeCooldown(this.lance.getItem());
		this.world.playSound(null, this.porteur.getPosX(), this.porteur.getPosY(), this.porteur.getPosZ(), SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE,
				SoundCategory.PLAYERS, 1F, 1.4F);
		this.remove();
	}

	private void son(net.minecraft.util.SoundEvent s, float volume, float ton) {
		this.world.playSound(null, this.getPosX(), this.getPosY(), this.getPosZ(), s, SoundCategory.PLAYERS, volume, ton);
	}

	private void percer(Vector3d de, Vector3d a, float degats) {
		for (LivingEntity x : this.world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(de, a).grow(1),
				x -> Ctx.ennemi(this.porteur, x) && !this.touches.contains(x))) {
			AxisAlignedBB b = x.getBoundingBox().grow(0.4);
			if (!b.contains(de) && !b.contains(a) && !b.rayTrace(de, a).isPresent())
				continue;
			this.touches.add(x);
			x.hurtResistantTime = 0;
			float coup = degats + EnchantmentHelper.getModifierForCreature(this.lance, x.getCreatureAttribute());
			if (x.attackEntityFrom(new IndirectEntityDamageSource("player", this, this.porteur).setProjectile(), coup)) {
				son(SoundEvents.ITEM_TRIDENT_HIT, 1F, 0.9F);
				((ServerWorld) this.world).spawnParticle(ParticleTypes.CRIT, x.getPosX(), x.getPosYHeight(0.5), x.getPosZ(), 12, 0.3, 0.4, 0.3, 0.3);
			}
		}
	}

	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(2);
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
