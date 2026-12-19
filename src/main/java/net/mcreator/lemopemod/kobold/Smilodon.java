package net.mcreator.lemopemod.kobold;

import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.item.CoeurYetiItem;

import javax.annotation.Nullable;

/**
 * Smilodon des glaciers : le tigre a dents de sabre des kobolds (modele : outils/kobolds/smilodon.py).
 * Sauvage, c'est un predateur qui attaque. Selle (sans cavalier), il appartient au clan des kobolds.
 * Trois modeles : sauvage, selle, harnais de guerre (+ sacoches : le coffre du joueur). 4 robes.
 * Monte : sprint = galop qui accelere, Espace = grand bond. Apprivoisement : viande (difficile),
 * ou le serment du clan (Coeur du Grand Yeti).
 */
public class Smilodon extends MontureTribu {
	public Smilodon(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.1F;
		this.experienceValue = 12;
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
		setVariante(this.rand.nextInt(KoboldEntity.NB_PELAGES));
		return r;
	}

	@Override
	public boolean canDespawn(double distance) {
		return sauvage() && !aSelle() && !this.isBeingRidden() && distance > 96 * 96;
	}

	/** Sauvage et sans selle : un predateur. */
	@Override
	protected boolean agressif() {
		return sauvage() && !aSelle();
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (sauvage() && KoboldEntity.leYeti(e))
			return true;
		if (KoboldEntity.duClan(e))
			return KoboldEntity.clanCommun(this, (RatTribuEntity) e);
		if (e instanceof RatTribuEntity && sauvage())
			return false;
		return super.memeCamp(e);
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		KoboldEntity.appelerLeClan(this, agresseur, 32);
	}

	@Override
	protected boolean coureur() {
		return true;
	}

	@Override
	protected boolean accepteCoffre() {
		return true;
	}

	@Override
	protected String nomEspece() {
		return "smilodon";
	}

	@Override
	public String nomFamilier() {
		return "Ton smilodon";
	}

	@Override
	protected String conseilApprivoise() {
		return "Selle pour le monter, puis un coffre : harnais de guerre et sacoches. Sprint = galop, Espace = grand bond.";
	}

	@Override
	protected double siege() {
		return this.getType() == KoboldsClan.smilodonFeroce ? 1.80D : 1.70D;
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack s = joueur.getHeldItem(main);
		boolean serveur = !this.world.isRemote;
		// le Coeur du Grand Yeti : serment de tout le clan
		if (sauvage() && CoeurYetiItem.block != null && s.getItem() == CoeurYetiItem.block) {
			if (serveur)
				KoboldEntity.serment(this, joueur);
			return ActionResultType.func_233537_a_(!serveur);
		}
		// bete sellee du clan : la viande ne suffit pas
		if (sauvage() && aSelle()) {
			if (serveur && estViande(s))
				joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Ce smilodon appartient au clan des kobolds. Seul le plus fort de la région peut le commander."), true);
			return ActionResultType.func_233537_a_(!serveur);
		}
		// mon smilodon monte par un de mes kobolds : il lui cede la place
		if (!sauvage() && isOwner(joueur) && this.isBeingRidden() && this.getControllingPassenger() instanceof KoboldEntity && aSelle()
				&& s.isEmpty() && !joueur.isSecondaryUseActive()) {
			if (serveur)
				this.getControllingPassenger().stopRiding();
		}
		// viande : une chance sur trois seulement d'etre acceptee (le parent fait le reste)
		if (sauvage() && estViande(s) && this.rand.nextInt(3) != 0) {
			if (serveur) {
				if (!joueur.abilities.isCreativeMode)
					s.shrink(1);
				this.playSound(SoundEvents.ENTITY_CAT_HISS, 1F, 0.5F);
				joueur.sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "Il arrache la viande et gronde… encore."), true);
			}
			return ActionResultType.func_233537_a_(!serveur);
		}
		return super.func_230254_b_(joueur, main);
	}

	@Override
	public void setAttackTarget(@Nullable LivingEntity cible) {
		if (cible != null && sauvage() && aSelle() && KoboldEntity.porteLeCoeur(cible) && cible != this.getRevengeTarget())
			return;
		boolean nouveau = cible != null && cible != this.getAttackTarget();
		super.setAttackTarget(cible);
		if (nouveau && !this.world.isRemote && this.rand.nextInt(2) == 0) {
			this.world.setEntityState(this, ANIM_CRI);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_POLAR_BEAR_WARNING, SoundCategory.HOSTILE, 1.4F, 0.55F);
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return this.rand.nextInt(3) == 0 ? SoundEvents.ENTITY_CAT_PURR : null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_CAT_HISS;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_POLAR_BEAR_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.5F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.06F;
	}
}
