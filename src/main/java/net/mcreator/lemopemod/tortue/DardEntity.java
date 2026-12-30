package net.mcreator.lemopemod.tortue;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.network.IPacket;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

/** Le dard tire par la lance de Beezdardar : il blesse, puis reste plante comme ceux de l'Aiguillon. */
public class DardEntity extends AbstractArrowEntity {
	private static final float COUP = 7;
	/** La lance qui a tire, pour ses enchantements (cote serveur, jamais sauvegardee). */
	private ItemStack lance = ItemStack.EMPTY;

	public DardEntity(EntityType<? extends DardEntity> type, World w) {
		super(type, w);
		this.pickupStatus = PickupStatus.DISALLOWED;
	}

	DardEntity(World w, PlayerEntity j, ItemStack lance) {
		super(ButinsSanctuaire.DARD, j, w);
		this.pickupStatus = PickupStatus.DISALLOWED;
		this.lance = lance.copy();
	}

	/** L'ennemi qu'il poursuit (cote serveur). */
	private LivingEntity cible;

	void guider(LivingEntity cible) {
		this.cible = cible;
	}

	/** Il tourne vers sa cible, sans perdre de vitesse : une esquive au dernier moment reste possible. */
	private void suivre() {
		if (this.inGround || this.cible == null || !this.cible.isAlive() || this.ticksExisted > 60)
			return;
		Vector3d v = this.getMotion(), vers = this.cible.getPositionVec().add(0, this.cible.getHeight() * 0.55, 0).subtract(this.getPositionVec());
		double vitesse = v.length();
		if (vitesse < 0.3 || vers.lengthSquared() < 0.5)
			return;
		this.setMotion(v.normalize().scale(0.65).add(vers.normalize().scale(0.35)).normalize().scale(Math.max(vitesse, 1.6)));
		this.isAirBorne = true;
	}

	/** Il passe a cote des tortues et des betes amies. */
	@Override
	protected boolean func_230298_a_(Entity x) {
		Entity tireur = this.func_234616_v_();
		if (tireur instanceof PlayerEntity && x instanceof LivingEntity && ArmesSanctuaire.epargne((PlayerEntity) tireur, (LivingEntity) x))
			return false;
		return super.func_230298_a_(x);
	}

	@Override
	protected void onEntityHit(EntityRayTraceResult r) {
		if (this.world.isRemote)
			return;
		Entity x = r.getEntity(), tireur = this.func_234616_v_();
		float coup = COUP;
		if (x instanceof LivingEntity)
			coup += EnchantmentHelper.getModifierForCreature(this.lance, ((LivingEntity) x).getCreatureAttribute());
		boolean touche = x.attackEntityFrom(DamageSource.causeArrowDamage(this, tireur == null ? this : tireur), coup);
		if (touche && x instanceof LivingEntity && tireur instanceof PlayerEntity)
			ArmesSanctuaire.planter((PlayerEntity) tireur, (LivingEntity) x);
		this.remove();
	}

	@Override
	public void tick() {
		if (!this.world.isRemote)
			suivre();
		super.tick();
		if (!this.world.isRemote && this.inGround && this.timeInGround > 60)
			this.remove();
	}

	@Override
	protected SoundEvent getHitEntitySound() {
		return SoundEvents.ENTITY_BEE_STING;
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
