package net.mcreator.lemopemod.grenouille;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.network.IPacket;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

/** Le harpon a corde du Saute-Joncs : il tire sa prise vers le lanceur. */
public class Harpon extends AbstractArrowEntity {
	public Harpon(EntityType<? extends Harpon> type, World world) {
		super(type, world);
		this.pickupStatus = PickupStatus.DISALLOWED;
	}

	public Harpon(World world, LivingEntity lanceur) {
		super(GrenouillesPeuple.harpon, lanceur, world);
		this.pickupStatus = PickupStatus.DISALLOWED;
	}

	@Override
	protected void arrowHit(LivingEntity prise) {
		super.arrowHit(prise);
		Entity lanceur = this.func_234616_v_();
		if (this.world.isRemote || lanceur == null)
			return;
		Vector3d v = lanceur.getPositionVec().subtract(prise.getPositionVec());
		double d = Math.min(1.3, 0.35 + v.length() * 0.07);
		v = v.normalize();
		prise.setMotion(v.x * d, 0.36, v.z * d);
		prise.velocityChanged = true;
		this.playSound(SoundEvents.ENTITY_FISHING_BOBBER_RETRIEVE, 1.2F, 0.7F);
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.world.isRemote && this.inGround && this.timeInGround > 14)
			this.remove(); // la corde le ramene
	}

	@Override
	protected SoundEvent getHitEntitySound() {
		return SoundEvents.ITEM_TRIDENT_HIT;
	}

	@Override
	protected ItemStack getArrowStack() {
		return ItemStack.EMPTY;
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}
}
