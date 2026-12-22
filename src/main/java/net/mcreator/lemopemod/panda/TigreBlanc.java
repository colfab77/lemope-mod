package net.mcreator.lemopemod.panda;

import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.rat.MontureTribu;

import javax.annotation.Nullable;

/**
 * Le grand tigre blanc, monture legendaire du general des pandas. Rare et paisible a l'etat sauvage ; tres difficile a apprivoiser.
 * Trois modeles : nu, selle, harnais de guerre (le coffre du joueur). Son rugissement affaiblit les ennemis.
 */
public class TigreBlanc extends MontureTribu {
	/** Un joueur assis a le bassin a cette hauteur au-dessus de son point d'attache. */
	static final double ASSISE = 0.30D;
	/** Dessus de la selle du modele (outils/pandas/tigre.py), en blocs ; elle est un peu en arriere du centre. */
	private static final double SELLE = 2.94D, RECUL = 0.29D;
	protected int prochainRugissement;

	public TigreBlanc(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 25;
	}

	@Override
	protected int nbVariantes() {
		return 1;
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
		setVariante(0);
		return r;
	}

	@Override
	public boolean canDespawn(double distance) {
		return sauvage() && !this.isBeingRidden() && distance > 96 * 96;
	}

	@Override
	public boolean func_230292_f_(PlayerEntity joueur) {
		return this.getAttackTarget() == joueur;
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (PandaEntity.duPeuple(e))
			return PandaEntity.allies(this, (RatTribuEntity) e);
		if (e instanceof RatTribuEntity && sauvage())
			return false;
		return super.memeCamp(e);
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		PandaEntity.appelerLePeuple(this, agresseur, 24);
	}

	// ------------------------------------------------------------------ monture
	@Override
	protected boolean coureur() {
		return true;
	}

	@Override
	protected double siege() {
		return SELLE - ASSISE;
	}

	@Override
	public void updatePassenger(Entity passager) {
		if (!this.isPassenger(passager))
			return;
		float r = this.renderYawOffset * ((float) Math.PI / 180F);
		passager.setPosition(this.getPosX() + MathHelper.sin(r) * RECUL, this.getPosY() + this.getMountedYOffset() + passager.getYOffset(),
				this.getPosZ() - MathHelper.cos(r) * RECUL);
	}

	@Override
	protected String nomEspece() {
		return "tigre blanc";
	}

	@Override
	public String nomFamilier() {
		return "Ton tigre blanc";
	}

	@Override
	protected String conseilApprivoise() {
		return "Selle pour le monter, puis un coffre : harnais de guerre. Sprint = course, Espace = grand bond.";
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack objet = joueur.getHeldItem(main);
		if (sauvage() && estViande(objet)) {
			if (!this.world.isRemote)
				nourrir(joueur, objet);
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}
		return super.func_230254_b_(joueur, main);
	}

	/** Une chance sur tant, par morceau de viande. */
	protected int difficulte() {
		return 9;
	}

	private void nourrir(PlayerEntity joueur, ItemStack viande) {
		String texte;
		if (aSelle() && !this.world.getEntitiesWithinAABB(PandaEntity.class, this.getBoundingBox().grow(24, 8, 24), p -> p.isAlive() && p.sauvage()).isEmpty())
			texte = TextFormatting.GOLD + "Ce tigre appartient au général des pandas. " + TextFormatting.WHITE + "Tant qu'un panda est près de lui, il ne te suivra pas.";
		else if (this.getAttackTarget() != null)
			texte = TextFormatting.GOLD + "Il est en colère. " + TextFormatting.WHITE + "Laisse-le se calmer.";
		else {
			if (!joueur.abilities.isCreativeMode)
				viande.shrink(1);
			if (this.rand.nextInt(difficulte()) == 0) {
				apprivoiser(joueur);
				particules(ParticleTypes.HEART, 14);
				texte = TextFormatting.GREEN + "Le " + nomEspece() + " s'incline devant toi ! " + TextFormatting.WHITE + conseilApprivoise();
			} else {
				particules(ParticleTypes.SMOKE, 8);
				texte = TextFormatting.YELLOW + "Il mange, mais reste fier… Il faut beaucoup de viande pour gagner sa confiance.";
			}
		}
		joueur.sendStatusMessage(new StringTextComponent(texte), true);
	}

	// ------------------------------------------------------------------ rugissement
	@Override
	protected int dureeSpeciale(byte id) {
		return id == ANIM_CRI ? 30 : super.dureeSpeciale(id);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		LivingEntity c = this.getAttackTarget();
		if (this.world.isRemote || !this.isAlive() || c == null || this.ticksExisted < this.prochainRugissement || c.getDistanceSq(this) > 8 * 8)
			return;
		this.prochainRugissement = this.ticksExisted + 260;
		this.world.setEntityState(this, ANIM_CRI);
		this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.NEUTRAL, 1.2F, 0.9F);
		for (LivingEntity l : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(8, 3, 8),
				l -> !memeCamp(l) && !this.isPassenger(l) && (l == c || l instanceof IMob && !(l instanceof RatTribuEntity)))) {
			l.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 120, 0));
			l.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 0));
		}
	}

	// ------------------------------------------------------------------ sons
	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_POLAR_BEAR_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_POLAR_BEAR_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_POLAR_BEAR_DEATH;
	}
}
