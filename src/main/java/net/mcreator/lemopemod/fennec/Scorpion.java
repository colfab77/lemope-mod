package net.mcreator.lemopemod.fennec;

import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.rat.MontureTribu;

import javax.annotation.Nullable;

/**
 * Le scorpion geant, monture du clan des fennecs (modele : outils/fennecs/scorpion.py).
 * Deux souches : 0 = os (carapace blanchie, dard venimeux), 1 = braise (chitine calcinee, dard brulant, ne craint pas le feu).
 * Sauvage, il est nu et neutre ; viande = apprivoisement (comme le Belbe), selle = monture, coffre = sacoches et cage.
 */
public class Scorpion extends MontureTribu {
	public static final int OS = 0, BRAISE = 1;

	public Scorpion(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.1F;
		this.experienceValue = 10;
	}

	public boolean braise() {
		return getVariante() == BRAISE;
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
		setVariante(this.rand.nextInt(2));
		return r;
	}

	/** Un scorpion sauvage (meme selle par la caravane) peut disparaitre ; un scorpion apprivoise, jamais. */
	@Override
	public boolean canDespawn(double distance) {
		return sauvage() && !this.isBeingRidden();
	}

	@Override
	protected String nomEspece() {
		return "scorpion";
	}

	@Override
	public String nomFamilier() {
		return braise() ? "Ton scorpion de braise" : "Ton scorpion d'os";
	}

	@Override
	protected String conseilApprivoise() {
		return "Selle en main pour le seller, un coffre pour les sacoches. Bâton du Dompteur pour lui donner des ordres.";
	}

	@Override
	protected double siege() {
		return 0.82D;
	}

	/** Pinces puis dard : venin (os) ou brulure (braise). */
	@Override
	public boolean attackEntityAsMob(Entity cible) {
		boolean ok = super.attackEntityAsMob(cible);
		if (ok && cible instanceof LivingEntity) {
			if (braise())
				cible.setFire(5);
			else
				((LivingEntity) cible).addPotionEffect(new EffectInstance(Effects.POISON, 100, 1));
		}
		return ok;
	}

	@Override
	public boolean isImmuneToFire() {
		return braise() || super.isImmuneToFire();
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (braise() && source.isFireDamage())
			return false;
		return super.attackEntityFrom(source, amount);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_SPIDER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_SPIDER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_SPIDER_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.5F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.08F;
	}
}
