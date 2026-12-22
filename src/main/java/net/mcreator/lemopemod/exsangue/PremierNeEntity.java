package net.mcreator.lemopemod.exsangue;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.GameRules;
import net.minecraft.world.BossInfo;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.block.BlockState;

/**
 * Le Premier-Ne, ancetre des Exsangues : un pieu dans le coeur, des epees dans le dos et son cercueil enchaine.
 * A mi-vie (LemopeBoss), il s'arrache le pieu : ses ailes s'ouvrent, et ses coups lui rendent plus de vie.
 */
public class PremierNeEntity extends ExsangueEntity {
	/** Le pieu est arrache, les ailes sont ouvertes. */
	public static final int DECHAINE = 1;
	private final ServerBossInfo barre = new net.mcreator.lemopemod.equilibre.BarreBoss(this, BossInfo.Color.RED, BossInfo.Overlay.NOTCHED_10);

	public PremierNeEntity(EntityType<? extends PremierNeEntity> type, World world) {
		super(type, world, 300);
		this.stepHeight = 1.6F;
		this.enablePersistence();
	}

	@Override
	protected double portee() {
		return 5.4;
	}

	@Override
	protected float soif() {
		return getEtat() == DECHAINE ? 0.5F : 0.25F;
	}

	@Override
	public boolean pretAuCombat() {
		return this.leve <= 0;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive())
			return;
		if (getEtat() != DECHAINE && this.getPersistentData().getBoolean("lemope_boss_phase2")) {
			setEtat(DECHAINE);
			this.leve = DUREE_PHASE;
			this.getNavigator().clearPath();
			this.world.setEntityState(this, PHASE);
			this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 4F, 0.5F);
		}
		if (getEtat() == DECHAINE && this.leve == DUREE_PHASE - 30) { // le pieu sort
			ServerWorld sw = (ServerWorld) this.world;
			sw.spawnParticle(SANG, this.getPosX(), this.getPosYHeight(0.7), this.getPosZ(), 120, 1.4, 1.2, 1.4, 0);
			sw.spawnParticle(ParticleTypes.EXPLOSION, this.getPosX(), this.getPosYHeight(0.7), this.getPosZ(), 4, 1, 1, 1, 0);
			this.playSound(SoundEvents.ENTITY_WITHER_BREAK_BLOCK, 3F, 0.5F);
		}
		// trop large pour les sous-bois : en combat, il arrache les feuilles qui le bloquent
		if (this.getAttackTarget() != null && this.collidedHorizontally && this.ticksExisted % 10 == 0 && this.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)) {
			AxisAlignedBB b = this.getBoundingBox().grow(0.6, 0, 0.6);
			for (BlockPos p : BlockPos.getAllInBoxMutable(new BlockPos(b.minX, b.minY, b.minZ), new BlockPos(b.maxX, b.maxY, b.maxZ)))
				if (this.world.getBlockState(p).isIn(BlockTags.LEAVES))
					this.world.destroyBlock(p, true, this);
		}
	}

	/** Le pieu qu'il avait dans le coeur ; le reste du butin est en tables. */
	@Override
	protected void dropSpecialItems(DamageSource source, int pillage, boolean parJoueur) {
		super.dropSpecialItems(source, pillage, parJoueur);
		this.entityDropItem(new ItemStack(Exsangues.pieu_premier_ne));
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		if (this.getPersistentData().getBoolean("lemope_boss_phase2"))
			setEtat(DECHAINE);
	}

	@Override
	public float getBlockPathWeight(BlockPos pos, IWorldReader monde) {
		return 0F;
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	public boolean isNonBoss() {
		return false;
	}

	@Override
	public void addTrackingPlayer(ServerPlayerEntity joueur) {
		super.addTrackingPlayer(joueur);
		this.barre.addPlayer(joueur);
	}

	@Override
	public void removeTrackingPlayer(ServerPlayerEntity joueur) {
		super.removeTrackingPlayer(joueur);
		this.barre.removePlayer(joueur);
	}

	@Override
	public void baseTick() {
		super.baseTick();
		if (!this.world.isRemote)
			this.barre.setPercent(this.getHealth() / this.getMaxHealth());
	}

	@Override
	protected int dureeMort() {
		return 64;
	}

	@Override
	protected int dureeCoup() {
		return 18;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState bloc) {
		this.playSound(SoundEvents.ENTITY_RAVAGER_STEP, 1.2F, 0.5F);
		this.playSound(SoundEvents.BLOCK_CHAIN_STEP, 0.8F, 0.6F);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_ZOGLIN_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_ZOGLIN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_RAVAGER_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.4F + this.rand.nextFloat() * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return 2F;
	}
}
