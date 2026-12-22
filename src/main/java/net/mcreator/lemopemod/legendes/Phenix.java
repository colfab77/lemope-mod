package net.mcreator.lemopemod.legendes;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;

/**
 * Le Phenix : grand rapace de braise, toujours en vol. Quand on le tue, il renait de ses cendres (une fois ; puis il lui faut
 * un jour de jeu). Cavalier, touche V : Larmes du phenix (soigne les amis et les protege du feu). Son feu ne brule pas la foret.
 */
public class Phenix extends DragonVolant {
	/** Un jour de jeu entre deux renaissances. */
	private static final int REPOS = 24000;
	private int cendres;

	public Phenix(EntityType<? extends Phenix> type, World world) {
		super(type, world);
	}

	@Override
	public String nomFamilier() {
		return "Phénix";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.BLAZE_ROD || s.getItem() == Items.GOLDEN_APPLE)
			return 4;
		if (s.getItem() == Items.BLAZE_POWDER || s.getItem() == Items.MAGMA_CREAM || s.getItem() == Items.FIRE_CHARGE)
			return 2;
		if (s.getItem() == Items.GLOWSTONE_DUST || s.getItem() == Items.PUMPKIN_SEEDS || s.getItem() == Items.GOLD_NUGGET)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 16;
	}

	@Override
	protected double hauteurSelle() {
		return 2.9;
	}

	@Override
	protected double avantSelle() {
		return -0.2;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return new Vector3d(2.9, 3.8, 0);
	}

	@Override
	public boolean isImmuneToFire() {
		return true;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(8, 5, 8);
	}

	@Override
	protected double vitesseVol() {
		return 1.6;
	}

	@Override
	protected double porteePouvoir() {
		return 20;
	}

	// ------------------------------------------------------------ renaissance
	@Override
	public void onDeath(DamageSource source) {
		if (this.world.isRemote || this.cendres > 0 || source.canHarmInCreative()) {
			super.onDeath(source);
			return;
		}
		this.cendres = REPOS;
		this.setHealth(this.getMaxHealth());
		this.clearActivePotions();
		ServerWorld sw = (ServerWorld) this.world;
		Vector3d c = this.getPositionVec().add(0, 1.5, 0);
		sw.spawnParticle(ParticleTypes.FLAME, c.x, c.y, c.z, 260, 1.2, 1.2, 1.2, 0.35);
		sw.spawnParticle(ParticleTypes.LAVA, c.x, c.y, c.z, 40, 1.5, 1, 1.5, 0.0);
		sw.spawnParticle(ParticleTypes.ASH, c.x, c.y, c.z, 200, 3, 2, 3, 0.0);
		this.world.playSound(null, c.x, c.y, c.z, SoundEvents.ITEM_TOTEM_USE, this.getSoundCategory(), 2.5F, 0.8F);
		for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(6))) {
			if (e == this || estAmi(e) || this.isPassenger(e))
				continue;
			if (e.attackEntityFrom(DamageSource.causeMobDamage(this).setFireDamage(), 8))
				e.setFire(6);
			e.applyKnockback(2.0F, this.getPosX() - e.getPosX(), this.getPosZ() - e.getPosZ());
		}
		action(3);
		LivingEntity maitre = this.getOwner();
		if (maitre instanceof PlayerEntity)
			dire((PlayerEntity) maitre, TextFormatting.GOLD + "Ton phénix renaît de ses cendres !");
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Cendres", this.cendres);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.cendres = nbt.getInt("Cendres");
	}

	@Override
	protected void tickPouvoirs() {
		super.tickPouvoirs();
		if (this.cendres > 0)
			this.cendres--;
		// son cavalier ne craint pas le feu
		if (this.ticksExisted % 40 == 0 && this.getControllingPassenger() instanceof PlayerEntity)
			((PlayerEntity) this.getControllingPassenger()).addPotionEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 100, 0, false, false));
	}

	// ------------------------------------------------------------ feu : celui du Dragon de Feu, sans incendie
	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this).setFireDamage(), 6))
			c.setFire(5);
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		// il ne met pas le feu au paysage
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
		sw.spawnParticle(ParticleTypes.FLAME, this.getPosX(), this.getPosYHeight(0.6), this.getPosZ(), 3, 1.4, 0.6, 1.4, 0.005);
	}

	// ------------------------------------------------------------ larmes du phenix
	@Override
	protected int reposCapacite() {
		return 900;
	}

	@Override
	protected boolean lancerCapacite(PlayerEntity cavalier) {
		ServerWorld sw = (ServerWorld) this.world;
		for (LivingEntity e : amis(12)) {
			e.heal(14);
			e.addPotionEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 1200, 0));
			e.addPotionEffect(new EffectInstance(Effects.REGENERATION, 200, 1));
			sw.spawnParticle(ParticleTypes.HEART, e.getPosX(), e.getPosYHeight(1.1), e.getPosZ(), 4, 0.5, 0.3, 0.5, 0);
		}
		sw.spawnParticle(ParticleTypes.FLAME, this.getPosX(), this.getPosYHeight(0.6), this.getPosZ(), 140, 4, 1.5, 4, 0.03);
		this.playSound(SoundEvents.BLOCK_BEACON_POWER_SELECT, 2.5F, 1.5F);
		dire(cavalier, TextFormatting.GOLD + "Larmes du phénix : tes amis sont soignés et ne craignent plus le feu.");
		return true;
	}

	// ------------------------------------------------------------ sons
	@Override
	public SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_PARROT_IMITATE_PHANTOM;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_PARROT_HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PARROT_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.6F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return 2.0F;
	}
}
