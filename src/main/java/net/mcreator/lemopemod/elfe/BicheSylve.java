package net.mcreator.lemopemod.elfe;

import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.rat.MontureTribu;

import javax.annotation.Nullable;

/**
 * Biche des Sylves : la monture des elfes (modele : outils/elfes/biche.py). 4 robes : fauve, rousse, cendree, blanche (rare).
 * Sauvage, elle ne fait que se defendre. Sellee, elle appartient aux elfes : on ne peut pas la prendre.
 * Apprivoisement : des fruits (pomme, baies, carotte doree, fruits du mod), jamais de viande.
 * Montee : sprint = galop, Espace = bond.
 */
public class BicheSylve extends MontureTribu {
	public BicheSylve(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.1F;
		this.experienceValue = 5;
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
		int x = this.rand.nextInt(100);
		setVariante(x < 45 ? 0 : x < 75 ? 1 : x < 95 ? 2 : 3);
		return r;
	}

	@Override
	protected int nbVariantes() {
		return ElfeEntity.NB_PELAGES;
	}

	@Override
	public boolean canDespawn(double distance) {
		return sauvage() && !aSelle() && !this.isBeingRidden() && distance > 96 * 96;
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (ElfeEntity.duPeuple(e) && sauvage() && ((RatTribuEntity) e).sauvage())
			return true;
		if (e instanceof RatTribuEntity && sauvage())
			return false;
		return super.memeCamp(e);
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		ElfeEntity.appelerLePeuple(this, agresseur, 32);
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
		return "biche";
	}

	@Override
	public String nomFamilier() {
		return "Ta biche";
	}

	@Override
	protected String conseilApprivoise() {
		return "Selle pour la monter, puis un coffre : caparaçon et sacoches. Sprint = galop, Espace = bond.";
	}

	@Override
	protected double siege() {
		return 1.45D;
	}

	/** Fruits et douceurs : ce qu'une biche accepte. */
	static boolean estFruit(ItemStack s) {
		Item i = s.getItem();
		if (i == Items.APPLE || i == Items.GOLDEN_APPLE || i == Items.SWEET_BERRIES || i == Items.GOLDEN_CARROT || i == Items.CARROT)
			return true;
		ResourceLocation id = i.getRegistryName();
		return id != null && "lemopemodv2".equals(id.getNamespace()) && i.isFood() && !i.getFood().isMeat();
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack s = joueur.getHeldItem(main);
		boolean serveur = !this.world.isRemote;
		if (sauvage()) {
			if (estViande(s)) {
				if (serveur)
					joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "La biche détourne la tête : elle ne mange pas de viande."), true);
				return ActionResultType.func_233537_a_(!serveur);
			}
			if (!estFruit(s))
				return super.func_230254_b_(joueur, main);
			if (aSelle()) {
				if (serveur)
					joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Cette biche appartient aux elfes de la Sylve."), true);
				return ActionResultType.func_233537_a_(!serveur);
			}
			if (serveur) {
				if (!joueur.abilities.isCreativeMode)
					s.shrink(1);
				if (this.rand.nextInt(s.getItem() == Items.GOLDEN_APPLE || s.getItem() == Items.GOLDEN_CARROT ? 1 : 3) == 0) {
					apprivoiser(joueur);
					particules(ParticleTypes.HEART, 12);
					joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "Biche apprivoisée ! " + TextFormatting.WHITE + conseilApprivoise()), false);
				} else {
					particules(ParticleTypes.SMOKE, 6);
					joueur.sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "Elle croque le fruit… et hésite encore."), true);
				}
			}
			return ActionResultType.func_233537_a_(!serveur);
		}
		// ma biche blessee : un fruit la soigne
		if (isOwner(joueur) && estFruit(s) && this.getHealth() < this.getMaxHealth()) {
			if (serveur) {
				this.heal(4F);
				if (!joueur.abilities.isCreativeMode)
					s.shrink(1);
				particules(ParticleTypes.HAPPY_VILLAGER, 5);
			}
			return ActionResultType.func_233537_a_(!serveur);
		}
		// ma biche montee par un elfe : il lui cede la place
		if (isOwner(joueur) && this.isBeingRidden() && this.getControllingPassenger() instanceof ElfeEntity && s.isEmpty() && !joueur.isSecondaryUseActive()) {
			if (serveur)
				this.getControllingPassenger().stopRiding();
		}
		return super.func_230254_b_(joueur, main);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_HORSE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_HORSE_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 1.4F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.08F;
	}
}
