package net.mcreator.lemopemod.feuille;

import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.World;
import net.minecraft.world.BossInfo;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;

import net.mcreator.lemopemod.rat.RatTribuEntity;

/**
 * Le Marechal des Moisissures, chef du clan et boss des bastions. Hache de fer rouille, balayage quand on le serre, bond qui laisse un
 * nuage de moisissure (il faut sortir du nuage), et la troupe qui accourt aux deux tiers et au tiers de sa vie.
 */
public class Marechal extends Champignon {
	private static final byte BALAYAGE = ANIM_TIR, SEISME = ANIM_SORT;
	private final ServerBossInfo barre = new net.mcreator.lemopemod.equilibre.BarreBoss(this, BossInfo.Color.RED, BossInfo.Overlay.NOTCHED_10);
	private int reposBalayage = 60, reposSeisme = 110, appels;

	public Marechal(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world, 130);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(2, new Frapper(this, 1.15));
	}

	@Override
	protected int dureeAttaque() {
		return 20;
	}

	@Override
	protected int delaiCoup() {
		return 9;
	}

	@Override
	protected int cadence() {
		return 32;
	}

	@Override
	protected double allonge() {
		return 3.8;
	}

	@Override
	protected int dureeSpeciale(byte id) {
		return id == BALAYAGE ? 30 : id == SEISME ? 36 : super.dureeSpeciale(id);
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		appeler(agresseur, 48);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive())
			return;
		this.reposBalayage--;
		this.reposSeisme--;
		if (enGeste()) {
			this.getNavigator().clearPath();
			return;
		}
		LivingEntity c = this.getAttackTarget();
		if (c == null || !c.isAlive())
			return;
		float vie = this.getHealth() / this.getMaxHealth();
		if (this.appels < 2 && vie < (this.appels == 0 ? 0.66F : 0.33F)) {
			this.appels++;
			rassembler(c);
			return;
		}
		double d = this.getDistance(c) - (this.getWidth() + c.getWidth()) / 2;
		if (this.reposBalayage <= 0 && d < 3.2 && this.rand.nextInt(8) == 0) {
			this.reposBalayage = 110;
			preparer(c, BALAYAGE, 14);
			this.playSound(SoundEvents.ENTITY_RAVAGER_ATTACK, 2F, 0.7F);
		} else if (this.reposSeisme <= 0 && d > 2.5 && d < 10 && this.isOnGround() && this.canEntityBeSeen(c)) {
			this.reposSeisme = vie < 0.33F ? 110 : 180;
			preparer(c, SEISME, 18);
			this.playSound(SoundEvents.ENTITY_HOGLIN_ANGRY, 2F, 0.5F);
		}
	}

	@Override
	protected void lacher(byte anim, LivingEntity cible) {
		if (anim == BALAYAGE) {
			for (LivingEntity l : ennemis(this.getBoundingBox().grow(3.6, 0.6, 3.6)))
				if (l.attackEntityFrom(DamageSource.causeMobDamage(this), force() * 0.8F))
					repousser(l, 1.3, 0.45);
			anneau(ParticleTypes.SWEEP_ATTACK, this.getPositionVec().add(0, 1.3, 0), 3.3, 14);
			this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 2F, 0.5F);
		} else if (anim == SEISME)
			ecraser(cible);
	}

	/** Le choc touche ceux qui ont les pieds au sol, puis la moisissure gagne le terrain. */
	private void ecraser(LivingEntity cible) {
		for (LivingEntity l : ennemis(this.getBoundingBox().grow(5, 1, 5)))
			if (l.isOnGround() && this.getDistance(l) < 6.5 && l.attackEntityFrom(DamageSource.causeMobDamage(this), force() * (this.getDistance(l) < 4 ? 1F : 0.6F)))
				repousser(l, 0.6, 0.7);
		Vector3d ici = this.getPositionVec();
		for (int r = 2; r <= 6; r += 2)
			anneau(r % 4 == 0 ? SPORE : ParticleTypes.POOF, ici.add(0, 0.2, 0), r, r * 6);
		nuage(ici.add(cible.getPositionVec().subtract(ici).mul(0.6, 0, 0.6)), 3.2F, 120);
		this.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE, 1.6F, 0.6F);
	}

	/** Le cor sonne : la troupe accourt et redouble d'ardeur. */
	private void rassembler(LivingEntity cible) {
		preparer(cible, ANIM_CRI, 0);
		this.playSound(SoundEvents.EVENT_RAID_HORN, 12F, 0.9F);
		renfort(PeupleFeuilles.trouffion, cible);
		renfort(PeupleFeuilles.trouffion, cible);
		renfort(this.appels == 1 ? PeupleFeuilles.piquier : PeupleFeuilles.grenadier, cible);
		for (RatTribuEntity r : siens(20))
			if (r != this)
				r.addPotionEffect(new EffectInstance(Effects.STRENGTH, 200, 0));
	}

	// ------------------------------------------------------------------ boss
	@Override
	protected void updateAITasks() {
		super.updateAITasks();
		this.barre.setPercent(this.getHealth() / this.getMaxHealth());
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
		return 0.5F + this.rand.nextFloat() * 0.1F;
	}
}
