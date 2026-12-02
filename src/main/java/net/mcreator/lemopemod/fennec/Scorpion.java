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

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.entity.player.PlayerEntity;
import javax.annotation.Nullable;

/**
 * Le scorpion geant, monture du clan des fennecs (modele : outils/fennecs/scorpion.py).
 * Deux souches : 0 = os (carapace blanchie, dard venimeux), 1 = braise (chitine calcinee, dard brulant, ne craint pas le feu).
 * Sauvage, il est nu et neutre ; viande = apprivoisement (comme le Belbe), selle = monture, coffre = sacoches et cage.
 */
public class Scorpion extends MontureTribu {
	/** 0 = os, 1 = braise, 2 = sable dore, 3 = nuit (carapace bleu-noir, yeux turquoise). */
	public static final int OS = 0, BRAISE = 1, SABLE = 2, NUIT = 3, NB_SOUCHES = 4;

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
		setVariante(this.rand.nextInt(NB_SOUCHES));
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
		switch (getVariante()) {
		case BRAISE:
			return "Ton scorpion de braise";
		case SABLE:
			return "Ton scorpion des sables";
		case NUIT:
			return "Ton scorpion de nuit";
		default:
			return "Ton scorpion d'os";
		}
	}

	@Override
	protected String conseilApprivoise() {
		return "Selle en main pour le seller, un coffre pour les sacoches. Bâton du Dompteur pour lui donner des ordres.";
	}

	@Override
	protected double siege() {
		return 0.42D;
	}

	// ------------------------------------------------------------------ deux places : le conducteur, et un passager en croupe (sans sacoches)
	@Override
	protected boolean canFitPassenger(Entity passager) {
		return this.getPassengers().size() < (aCoffre() ? 1 : 2);
	}

	@Override
	public void updatePassenger(Entity passager) {
		if (!this.isPassenger(passager))
			return;
		int i = this.getPassengers().indexOf(passager);
		float r = this.renderYawOffset * ((float) Math.PI / 180F);
		double avance = i == 0 ? 0.22D : -0.42D;
		passager.setPosition(this.getPosX() - MathHelper.sin(r) * avance, this.getPosY() + this.getMountedYOffset() + passager.getYOffset() + (i == 0 ? 0 : 0.04D),
				this.getPosZ() + MathHelper.cos(r) * avance);
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (FennecEntity.recupererMonture(this, joueur, main))
			return ActionResultType.func_233537_a_(this.world.isRemote);
		if (!sauvage() && aSelle() && this.isBeingRidden() && joueur.getHeldItem(main).isEmpty() && !joueur.isSecondaryUseActive()
				&& !this.isPassenger(joueur)) {
			if (!this.world.isRemote) {
				if (canFitPassenger(joueur)) {
					joueur.rotationYaw = this.rotationYaw;
					joueur.startRiding(this);
				} else
					joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY
							+ (aCoffre() ? "La cage et les sacoches prennent la place du passager." : "Il n'y a plus de place.")), true);
			}
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}
		return super.func_230254_b_(joueur, main);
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
