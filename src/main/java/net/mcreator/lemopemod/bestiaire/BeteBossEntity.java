package net.mcreator.lemopemod.bestiaire;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.GameRules;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.BossInfo;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.outils.MeleeSur;
import net.mcreator.lemopemod.LemopeBossMMO;

import javax.annotation.Nullable;

/**
 * Fenrir, le Decharne, le Taureau celeste, le Golem ancien et la Matriarche.
 * Ici : le corps (deplacement, robes, animations). Les attaques annoncees sont dans LemopeBossBestiaire, l'entree en scene et la
 * deuxieme phase dans LemopeBoss, la menace et le territoire dans LemopeBossIA.
 * Le golem dort sous la forme d'un rocher : il ne se reveille que si on l'approche ou si on le frappe.
 */
public class BeteBossEntity extends MonsterEntity implements IAnimatable {
	private static final DataParameter<Integer> VARIANTE = EntityDataManager.createKey(BeteBossEntity.class, DataSerializers.VARINT);
	private static final DataParameter<Boolean> ENDORMI = EntityDataManager.createKey(BeteBossEntity.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Boolean> COMBAT = EntityDataManager.createKey(BeteBossEntity.class, DataSerializers.BOOLEAN);
	private static final byte REVEIL = 70;
	private static final int DUREE_REVEIL = 36, DUREE_MORT = 60;

	private final AnimationFactory factory = new AnimationFactory(this);
	private final ServerBossInfo barre = new net.mcreator.lemopemod.equilibre.BarreBoss(this, BossInfo.Color.PURPLE, BossInfo.Overlay.PROGRESS);
	public final Bete bete;
	/** Ticks avant de pouvoir bouger (le rocher se deplie). */
	private int leve;
	private int calme;

	public BeteBossEntity(EntityType<? extends BeteBossEntity> type, World world, Bete bete) {
		super(type, world);
		this.bete = bete;
		this.stepHeight = 1.6F;
		this.experienceValue = bete.boss ? 200 : 25;
		if (bete.boss)
			this.enablePersistence();
		this.barre.setVisible(bete.boss);
		if (world != null && !world.isRemote)
			this.buts();
	}

	/** Appele depuis le constructeur (et non registerGoals) : la bete doit etre connue. */
	private void buts() {
		double portee = this.bete.largeur + (this.bete == Bete.GOLEM || this.bete == Bete.DECHARNE ? 1.6 : 1.0);
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new MeleeSur(this, 1.25, true) {
			@Override
			protected double getAttackReachSqr(LivingEntity cible) {
				return portee * portee + cible.getWidth();
			}
		});
		this.goalSelector.addGoal(4, new WaterAvoidingRandomWalkingGoal(this, 0.7));
		this.goalSelector.addGoal(5, new LookAtGoal(this, PlayerEntity.class, 16F));
		this.goalSelector.addGoal(6, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(VARIANTE, 0);
		this.dataManager.register(ENDORMI, false);
		this.dataManager.register(COMBAT, false);
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	// ------------------------------------------------------------------ robe et sommeil
	/** Golem : 0 pierre, 1 sable. Matriarche : 0 noire, 1 des forets, 2 blanche. */
	public int getVariante() {
		return this.dataManager.get(VARIANTE);
	}

	public boolean endormi() {
		return this.dataManager.get(ENDORMI);
	}

	private void setEndormi(boolean dort) {
		this.dataManager.set(ENDORMI, dort);
		this.barre.setVisible(this.bete.boss && !dort);
		if (dort) {
			this.setAttackTarget(null);
			this.getNavigator().clearPath();
		}
	}

	private void seReveiller() {
		if (!endormi())
			return;
		setEndormi(false);
		this.leve = DUREE_REVEIL;
		this.calme = 0;
		this.world.setEntityState(this, REVEIL);
		this.playSound(SoundEvents.BLOCK_ANCIENT_DEBRIS_BREAK, 3F, 0.4F);
		this.playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 2.5F, 0.4F);
		if (this.world instanceof ServerWorld)
			((ServerWorld) this.world).spawnParticle(poussiere(), this.getPosX(), this.getPosY() + 1.5, this.getPosZ(), 90, 1.8, 1.5, 1.8, 0.15);
	}

	private BlockParticleData poussiere() {
		return new BlockParticleData(ParticleTypes.BLOCK, (getVariante() == 1 ? Blocks.SANDSTONE : Blocks.STONE).getDefaultState());
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld monde, DifficultyInstance difficulte, SpawnReason raison, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(monde, difficulte, raison, data, tag);
		BlockState sol = monde.getBlockState(this.getPosition().down());
		int v = 0;
		if (this.bete == Bete.GOLEM)
			v = sol.isIn(BlockTags.SAND) || net.mcreator.lemopemod.deco.SolsBiomes.desert(sol) ? 1 : 0;
		else if (this.bete == Bete.MATRIARCHE)
			v = net.mcreator.lemopemod.deco.SolsBiomes.neige(sol) || sol.isIn(BlockTags.ICE) ? 2 : sol.isIn(Blocks.GRASS_BLOCK) ? 1 : 0;
		this.dataManager.set(VARIANTE, v);
		if (this.bete == Bete.GOLEM)
			setEndormi(true);
		return r;
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Variante", getVariante());
		nbt.putBoolean("Endormi", endormi());
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.dataManager.set(VARIANTE, nbt.getInt("Variante"));
		setEndormi(nbt.getBoolean("Endormi"));
	}

	/** Endormi ou en train de se lever : aucune intelligence. */
	@Override
	protected boolean isMovementBlocked() {
		return super.isMovementBlocked() || endormi() || this.leve > 0;
	}

	/** Peut-il lancer ses attaques speciales ? */
	public boolean pretAuCombat() {
		return !endormi() && this.leve <= 0;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote)
			return;
		if (this.leve > 0)
			this.leve--;
		LivingEntity cible = this.getAttackTarget();
		this.dataManager.set(COMBAT, cible != null && cible.isAlive());
		if (this.bete == Bete.GOLEM && this.ticksExisted % 10 == 0)
			sommeil(cible);
		// trop large pour les sous-bois : en combat, il arrache les feuilles qui le bloquent
		if (cible != null && this.collidedHorizontally && this.ticksExisted % 10 == 0 && this.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)) {
			AxisAlignedBB b = this.getBoundingBox().grow(0.6, 0, 0.6);
			for (BlockPos p : BlockPos.getAllInBoxMutable(new BlockPos(b.minX, b.minY, b.minZ), new BlockPos(b.maxX, b.maxY, b.maxZ)))
				if (this.world.getBlockState(p).isIn(BlockTags.LEAVES))
					this.world.destroyBlock(p, true, this);
		}
	}

	private void sommeil(@Nullable LivingEntity cible) {
		if (endormi()) {
			PlayerEntity p = this.world.getClosestPlayer(this, 7);
			if (p != null && !p.isCreative() && !p.isSpectator()) {
				seReveiller();
				this.setAttackTarget(p);
			}
			return;
		}
		// une minute sans ennemi, et il redevient rocher
		this.calme = cible == null && this.onGround && this.getHealth() >= this.getMaxHealth() ? this.calme + 1 : 0;
		if (this.calme > 120) {
			this.calme = 0;
			setEndormi(true);
			this.playSound(SoundEvents.BLOCK_ANCIENT_DEBRIS_PLACE, 2F, 0.4F);
		}
	}

	// ------------------------------------------------------------------ coups recus et donnes
	@Override
	public boolean attackEntityFrom(DamageSource source, float degats) {
		if (source == DamageSource.FALL || source == DamageSource.IN_WALL || source == DamageSource.CACTUS)
			return false;
		if (this.bete == Bete.GOLEM && !this.world.isRemote) {
			if (source.isProjectile())
				degats *= 0.4F;
			Entity qui = source.getImmediateSource();
			if (qui instanceof PlayerEntity && ((PlayerEntity) qui).getHeldItemMainhand().getItem() instanceof PickaxeItem)
				degats *= 1.8F; // c'est de la roche : la pioche mord mieux que l'epee
			seReveiller();
		}
		if (this.bete == Bete.DECHARNE && source.isFireDamage())
			degats *= 2F; // il craint le feu
		return super.attackEntityFrom(source, degats);
	}

	@Override
	public boolean attackEntityAsMob(Entity cible) {
		boolean touche = super.attackEntityAsMob(cible);
		if (touche && cible instanceof LivingEntity) {
			LivingEntity l = (LivingEntity) cible;
			if (this.bete == Bete.MATRIARCHE)
				l.addPotionEffect(new EffectInstance(Effects.POISON, 60, 0));
			else if (this.bete == Bete.DECHARNE)
				l.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 1));
		}
		return touche;
	}

	@Override
	public boolean isPotionApplicable(EffectInstance effet) {
		if (effet.getPotion() == Effects.POISON && (this.bete == Bete.MATRIARCHE || this.bete == Bete.GOLEM))
			return false;
		return super.isPotionApplicable(effet);
	}

	@Override
	public boolean onLivingFall(float distance, float multiplicateur) {
		return false;
	}

	/** La Matriarche laisse son oeuf, le golem son coeur : on en fait eclore ou pousser un a soi. Le reste du butin est en tables. */
	@Override
	protected void dropSpecialItems(DamageSource source, int pillage, boolean parJoueur) {
		super.dropSpecialItems(source, pillage, parJoueur);
		ItemStack s = this.bete == Bete.MATRIARCHE ? Bestiaire.oeuf(getVariante())
				: this.bete == Bete.GOLEM ? new ItemStack(getVariante() == 1 ? Bestiaire.coeur_golem_sable : Bestiaire.coeur_golem) : ItemStack.EMPTY;
		if (!s.isEmpty())
			this.entityDropItem(s);
	}

	// ------------------------------------------------------------------ apparition
	@Override
	public float getBlockPathWeight(BlockPos pos, IWorldReader monde) {
		return this.bete == Bete.DECHARNE ? super.getBlockPathWeight(pos, monde) : 0F;
	}

	@Override
	public boolean canDespawn(double distance) {
		return !this.bete.boss && super.canDespawn(distance);
	}

	@Override
	public boolean isNonBoss() {
		return !this.bete.boss;
	}

	// ------------------------------------------------------------------ barre de vie
	@Override
	public void addTrackingPlayer(ServerPlayerEntity joueur) {
		super.addTrackingPlayer(joueur);
		if (this.bete.boss)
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
		if (!this.world.isRemote && this.bete.boss)
			this.barre.setPercent(this.getHealth() / this.getMaxHealth());
	}

	// ------------------------------------------------------------------ sons
	@Override
	@Nullable
	protected SoundEvent getAmbientSound() {
		switch (this.bete) {
			case FENRIR :
				return SoundEvents.ENTITY_WOLF_GROWL;
			case DECHARNE :
				return SoundEvents.ENTITY_STRAY_AMBIENT;
			case TAUREAU :
				return SoundEvents.ENTITY_RAVAGER_AMBIENT;
			case MATRIARCHE :
				return SoundEvents.ENTITY_SPIDER_AMBIENT;
			default :
				return null; // un rocher ne fait pas de bruit
		}
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		switch (this.bete) {
			case FENRIR :
				return SoundEvents.ENTITY_WOLF_HURT;
			case DECHARNE :
				return SoundEvents.ENTITY_STRAY_HURT;
			case MATRIARCHE :
				return SoundEvents.ENTITY_SPIDER_HURT;
			case GOLEM :
				return SoundEvents.BLOCK_STONE_BREAK;
			default :
				return SoundEvents.ENTITY_RAVAGER_HURT;
		}
	}

	@Override
	protected SoundEvent getDeathSound() {
		return this.bete == Bete.GOLEM ? SoundEvents.ENTITY_IRON_GOLEM_DEATH : this.bete == Bete.MATRIARCHE ? SoundEvents.ENTITY_SPIDER_DEATH
				: SoundEvents.ENTITY_RAVAGER_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState bloc) {
		if (this.bete == Bete.GOLEM)
			this.playSound(SoundEvents.ENTITY_IRON_GOLEM_STEP, 1.5F, 0.5F);
		else if (this.bete == Bete.MATRIARCHE)
			this.playSound(SoundEvents.ENTITY_SPIDER_STEP, 0.6F, 0.6F);
		else
			super.playStepSound(pos, bloc);
	}

	@Override
	protected float getSoundPitch() {
		return (this.bete == Bete.DECHARNE ? 0.6F : 0.5F) + this.rand.nextFloat() * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return this.bete.boss ? 2F : 1.4F;
	}

	@Override
	public int getTalkInterval() {
		return 200;
	}

	// ------------------------------------------------------------------ animations
	private String speciale = "";
	private int specialeFin;
	private boolean relancer;

	@Override
	@OnlyIn(Dist.CLIENT)
	public void handleStatusUpdate(byte id) {
		String nom = id == REVEIL ? "reveil" : LemopeBossMMO.nomAnimation(id);
		if (nom == null) {
			super.handleStatusUpdate(id);
			return;
		}
		this.speciale = nom;
		this.specialeFin = this.ticksExisted + (id == REVEIL ? DUREE_REVEIL : LemopeBossMMO.dureeAnimation(id));
		this.relancer = true;
	}

	/** Les corps depassent largement la boite de collision (ailes, pattes, queue). */
	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(5, 3, 5);
	}

	/** La mort dure 3 secondes pour laisser jouer l'animation. */
	@Override
	protected void onDeathUpdate() {
		if (++this.deathTime < DUREE_MORT)
			return;
		this.remove();
		for (int i = 0; i < 40; i++)
			this.world.addParticle(this.bete == Bete.GOLEM ? poussiere() : ParticleTypes.POOF, this.getPosXRandom(1), this.getPosYRandom(),
					this.getPosZRandom(1), 0, 0.05, 0);
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		if (this.getHealth() <= 0) {
			event.getController().setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
			return PlayState.CONTINUE;
		}
		String nom = endormi() ? "sleep" : event.isMoving() ? this.dataManager.get(COMBAT) ? "run" : "walk" : "idle";
		event.getController().setAnimation(new AnimationBuilder().addAnimation(nom, EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState geste(AnimationEvent<E> event) {
		AnimationController<?> c = event.getController();
		if (this.getHealth() <= 0 || endormi()) {
			c.markNeedsReload();
			return PlayState.STOP;
		}
		if (this.ticksExisted < this.specialeFin) {
			if (this.relancer) {
				this.relancer = false;
				c.markNeedsReload();
			}
			c.setAnimation(new AnimationBuilder().addAnimation(this.speciale, EDefaultLoopTypes.PLAY_ONCE));
			return PlayState.CONTINUE;
		}
		if (this.isSwingInProgress) {
			// un coup ordinaire : on le rejoue en entier a chaque nouvelle frappe
			this.speciale = "attack";
			this.specialeFin = this.ticksExisted + 16;
			this.relancer = true;
			return PlayState.CONTINUE;
		}
		c.markNeedsReload();
		return PlayState.STOP;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 6, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 3, this::geste));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
