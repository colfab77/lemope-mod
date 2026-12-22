package net.mcreator.lemopemod.feuille;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.World;
import net.minecraft.world.BossInfo;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.EntityType;

import net.mcreator.lemopemod.rat.RatTribuEntity;

import java.util.List;
import java.util.ArrayList;

/**
 * La Reine-Fleur, chef du peuple des feuilles. Elle recoit les voyageurs et echange des chapeaux moisis contre un petale royal.
 * Attaquee, elle devient un boss : epines qui jaillissent du sol (le cercle rose previent), tempete de petales, gardes en renfort.
 */
public class ReineFleur extends Feuillu implements IRangedAttackMob {
	private static final RedstoneParticleData ROSE = new RedstoneParticleData(1.0F, 0.45F, 0.75F, 1.8F);
	private static final byte TEMPETE = ANIM_TIR, EPINES = ANIM_SORT;
	/** Chapeaux moisis demandes pour un petale royal. */
	private static final int PRIX = 8;
	private final ServerBossInfo barre = new net.mcreator.lemopemod.equilibre.BarreBoss(this, BossInfo.Color.PINK, BossInfo.Overlay.NOTCHED_10);
	private final List<Epine> epines = new ArrayList<>();
	private int reposTempete = 80, appels;

	/** Un cercle qui se dessine au sol, puis des epines. */
	private static class Epine {
		private final Vector3d ou;
		private int delai = 18;

		Epine(Vector3d ou) {
			this.ou = ou;
		}
	}

	public ReineFleur(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world, 0, 120);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 55, 16F));
	}

	@Override
	protected int dureeSpeciale(byte id) {
		return id == TEMPETE ? 34 : super.dureeSpeciale(id);
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		appeler(agresseur, 48);
	}

	/** Elle se bat contre un joueur : c'est seulement alors qu'elle est un boss. */
	public boolean enColere() {
		return this.getAttackTarget() instanceof PlayerEntity;
	}

	@Override
	public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
		if (!enGeste())
			preparer(cible, EPINES, 14);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (!(this.world instanceof ServerWorld) || !this.isAlive())
			return;
		for (int i = this.epines.size() - 1; i >= 0; i--)
			if (pousser(this.epines.get(i)))
				this.epines.remove(i);
		this.reposTempete--;
		LivingEntity c = this.getAttackTarget();
		if (c == null || !c.isAlive()) {
			if (this.ticksExisted % 20 == 0)
				this.heal(4F);
			return;
		}
		if (enGeste())
			return;
		float vie = this.getHealth() / this.getMaxHealth();
		if (this.appels < 2 && vie < (this.appels == 0 ? 0.66F : 0.33F)) {
			this.appels++;
			floraison(c);
		} else if (this.reposTempete <= 0 && this.getDistance(c) < 5) {
			this.reposTempete = 130;
			preparer(c, TEMPETE, 12);
			this.playSound(SoundEvents.ITEM_ELYTRA_FLYING, 0.7F, 1.6F);
		}
	}

	@Override
	protected void lacher(byte anim, LivingEntity cible) {
		if (anim == TEMPETE)
			tempete();
		else if (anim == EPINES) {
			// sous la cible, puis la ou elle court
			Vector3d p = cible.getPositionVec(), v = p.subtract(cible.prevPosX, cible.prevPosY, cible.prevPosZ).mul(1, 0, 1);
			this.epines.add(new Epine(p));
			if (v.lengthSquared() > 0.002)
				this.epines.add(new Epine(p.add(v.normalize().scale(3))));
			if (this.getHealth() < this.getMaxHealth() / 2)
				for (int i = 0; i < 3; i++)
					this.epines.add(new Epine(p.add(this.rand.nextGaussian() * 3, 0, this.rand.nextGaussian() * 3)));
		}
	}

	private boolean pousser(Epine e) {
		if (--e.delai > 0) {
			if (e.delai % 3 == 0)
				anneau(ROSE, e.ou.add(0, 0.15, 0), 1.6, 14);
			return false;
		}
		for (int i = 0; i < 12; i++)
			particules(i % 2 == 0 ? VIE : ROSE, e.ou.x + this.rand.nextGaussian() * 0.7, e.ou.y + this.rand.nextDouble() * 1.8, e.ou.z + this.rand.nextGaussian() * 0.7, 2, 0.05, 0.2, 0);
		this.world.playSound(null, e.ou.x, e.ou.y, e.ou.z, SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, SoundCategory.HOSTILE, 1F, 1.3F);
		for (LivingEntity l : ennemis(new net.minecraft.util.math.AxisAlignedBB(e.ou, e.ou).grow(1.6, 1.4, 1.6)))
			if (l.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), force())) {
				l.setMotion(l.getMotion().x, 0.55, l.getMotion().z);
				l.velocityChanged = true;
			}
		return true;
	}

	private void tempete() {
		for (LivingEntity l : ennemis(this.getBoundingBox().grow(5, 2, 5)))
			if (this.getDistance(l) < 5.5 && l.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), force() * 0.7F))
				repousser(l, 1.5, 0.45);
		for (int r = 1; r <= 5; r++)
			anneau(ROSE, this.getPositionVec().add(0, 0.4 + r * 0.35, 0), r, r * 7);
		this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.6F, 0.7F);
	}

	/** Tout refleurit : elle soigne les siens et deux gardes sortent des fleurs. */
	private void floraison(LivingEntity cible) {
		preparer(cible, ANIM_CRI, 0);
		this.playSound(SoundEvents.BLOCK_BEACON_ACTIVATE, 2F, 1.6F);
		for (RatTribuEntity r : siens(20))
			r.heal(r == this ? 20F : 12F);
		anneau(ParticleTypes.HAPPY_VILLAGER, this.getPositionVec().add(0, 0.3, 0), 4, 40);
		renfort(PeupleFeuilles.lancier, cible);
		renfort(PeupleFeuilles.duelliste, cible);
	}

	// ------------------------------------------------------------------ audience
	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (!sauvage() || main != Hand.MAIN_HAND || !this.isAlive())
			return super.func_230254_b_(joueur, main);
		if (!this.world.isRemote)
			audience(joueur, joueur.getHeldItem(main));
		return ActionResultType.func_233537_a_(this.world.isRemote);
	}

	private void audience(PlayerEntity joueur, ItemStack objet) {
		String texte;
		if (this.getAttackTarget() != null)
			texte = TextFormatting.LIGHT_PURPLE + "La Reine-Fleur se bat, ce n'est pas l'heure de l'audience.";
		else if (objet.getItem() == PeupleFeuilles.chapeauMoisi && objet.getCount() >= PRIX) {
			objet.shrink(PRIX);
			for (ItemStack don : new ItemStack[]{new ItemStack(PeupleFeuilles.petale), new ItemStack(Items.EMERALD, 4)})
				if (!joueur.inventory.addItemStackToInventory(don))
					joueur.dropItem(don, false);
			this.world.setEntityState(this, ANIM_SORT);
			this.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, 0.8F, 1.5F);
			anneau(ROSE, joueur.getPositionVec().add(0, 1, 0), 1, 16);
			texte = TextFormatting.LIGHT_PURPLE + "« Le Jardin te remercie. » " + TextFormatting.WHITE + "Tu reçois un pétale royal et 4 émeraudes.";
		} else
			texte = TextFormatting.LIGHT_PURPLE + "« Sois le bienvenu. » " + TextFormatting.WHITE + "Apporte " + PRIX + " chapeaux moisis : la reine t'offrira un pétale royal.";
		joueur.sendStatusMessage(new StringTextComponent(texte), true);
	}

	// ------------------------------------------------------------------ boss
	@Override
	protected void updateAITasks() {
		super.updateAITasks();
		this.barre.setPercent(this.getHealth() / this.getMaxHealth());
		this.barre.setVisible(enColere());
	}

	@Override
	public void addTrackingPlayer(ServerPlayerEntity p) {
		super.addTrackingPlayer(p);
		this.barre.addPlayer(p);
	}

	@Override
	public void removeTrackingPlayer(ServerPlayerEntity p) {
		super.removeTrackingPlayer(p);
		this.barre.removePlayer(p);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.appels = nbt.getInt("Appels");
		if (this.hasCustomName())
			this.barre.setName(this.getDisplayName());
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Appels", this.appels);
	}

	@Override
	public boolean isNonBoss() {
		return false;
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	protected float getSoundPitch() {
		return 1.5F;
	}
}
