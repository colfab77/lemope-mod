package net.mcreator.lemopemod.ocean;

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
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.tags.ItemTags;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.pathfinding.SwimmerPathNavigator;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.monster.DrownedEntity;
import net.minecraft.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.Block;

import javax.annotation.Nullable;

/**
 * Les sirenes du lagon, paisibles : la chanteuse et la gardienne. En blesser une, c'est les facher toutes.
 * Une fleur offerte a une chanteuse (il n'en pousse pas sous la mer) vaut une chanson : on respire et on voit sous l'eau.
 */
public class SireneEntity extends WaterMobEntity implements IAnimatable {
	private static final DataParameter<Integer> ROBE = EntityDataManager.createKey(SireneEntity.class, DataSerializers.VARINT);
	private static final byte CHANT = 71;
	private static final int DUREE_CHANSON = 20 * 60 * 8, REPOS_CHANSON = 20 * 30;

	private final AnimationFactory factory = new AnimationFactory(this);
	/** Ticks avant la prochaine chanson offerte, et avant la prochaine note de combat. */
	private int reposChanson, reposNote;

	public SireneEntity(EntityType<? extends SireneEntity> type, World world) {
		super(type, world);
		this.moveController = new NageLibre(this);
		this.setPathPriority(PathNodeType.WATER, 0F);
		this.experienceValue = 8;
	}

	public boolean gardienne() {
		return this.getType() == Ocean.sirene_gardienne;
	}

	@Override
	protected void registerGoals() {
		if (gardienne()) {
			this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.5, true));
			this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, DrownedEntity.class, true));
		}
		this.goalSelector.addGoal(4, new RandomSwimmingGoal(this, 1.0, 40));
		this.goalSelector.addGoal(5, new LookAtGoal(this, PlayerEntity.class, 10F));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setCallsForHelp());
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(ROBE, 0);
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected PathNavigator createNavigator(World monde) {
		return new SwimmerPathNavigator(this, monde);
	}

	// ------------------------------------------------------------------ robe
	/** 0 du lagon, 1 des abysses, 2 nacree (rare). */
	public int getRobe() {
		return this.dataManager.get(ROBE);
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld monde, DifficultyInstance difficulte, SpawnReason raison, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		int x = this.rand.nextInt(100), abysses = Ocean.dansFosse(this.world, this.getPosition()) ? 80 : 25;
		this.dataManager.set(ROBE, x < 6 ? 2 : x < 6 + abysses ? 1 : 0);
		return super.onInitialSpawn(monde, difficulte, raison, data, tag);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Robe", getRobe());
		nbt.putInt("ReposChanson", this.reposChanson);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.dataManager.set(ROBE, nbt.getInt("Robe"));
		this.reposChanson = nbt.getInt("ReposChanson");
	}

	// ------------------------------------------------------------------ vie dans l'eau
	@Override
	public boolean isPushedByWater() {
		return false;
	}

	@Override
	public void travel(Vector3d mouvement) {
		if (this.isServerWorld() && this.isInWater()) {
			this.moveRelative(this.getAIMoveSpeed(), mouvement);
			this.move(MoverType.SELF, this.getMotion());
			this.setMotion(this.getMotion().scale(0.9));
		} else
			super.travel(mouvement);
	}

	@Override
	public void livingTick() {
		this.updateArmSwingProgress();
		super.livingTick();
		if (this.world.isRemote)
			return;
		if (this.reposChanson > 0)
			this.reposChanson--;
		if (this.reposNote > 0)
			this.reposNote--;
		LivingEntity cible = this.getAttackTarget();
		if (cible == null || gardienne())
			return;
		// fachee, la chanteuse se bat avec sa voix : une note qui blesse, etourdit et repousse
		this.getLookController().setLookPositionWithEntity(cible, 30F, 30F);
		if (!cible.isAlive() || this.getDistance(cible) > 24) {
			this.setAttackTarget(null);
			return;
		}
		if (this.reposNote > 0 || this.getDistance(cible) > 14 || !this.canEntityBeSeen(cible))
			return;
		this.reposNote = 50;
		chanter(6);
		cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 4F);
		cible.addPotionEffect(new EffectInstance(Effects.NAUSEA, 100, 0));
		cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 1));
	}

	private void chanter(int notes) {
		this.world.setEntityState(this, CHANT);
		this.world.playSound(null, this.getPosition(), SoundEvents.BLOCK_NOTE_BLOCK_HARP, SoundCategory.NEUTRAL, 2F, 1.2F);
		this.world.playSound(null, this.getPosition(), SoundEvents.BLOCK_NOTE_BLOCK_CHIME, SoundCategory.NEUTRAL, 2F, 0.8F + this.rand.nextFloat() * 0.5F);
		((ServerWorld) this.world).spawnParticle(ParticleTypes.NOTE, this.getPosX(), this.getPosYHeight(0.9), this.getPosZ(), notes, 1, 0.6, 1, 1);
	}

	// ------------------------------------------------------------------ une fleur contre une chanson
	private static boolean fleur(ItemStack s) {
		return s.getItem().isIn(ItemTags.FLOWERS) || Block.getBlockFromItem(s.getItem()) instanceof FlowerBlock;
	}

	private static void dire(PlayerEntity p, String texte) {
		p.sendStatusMessage(new StringTextComponent(texte), true);
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack s = joueur.getHeldItem(main);
		if (main != Hand.MAIN_HAND || !s.isEmpty() && !fleur(s))
			return super.func_230254_b_(joueur, main);
		if (this.world.isRemote)
			return ActionResultType.SUCCESS;
		if (this.getAttackTarget() != null) {
			dire(joueur, TextFormatting.RED + "Les sirènes sont en colère…");
			return ActionResultType.CONSUME;
		}
		if (gardienne()) {
			dire(joueur, TextFormatting.AQUA + "La gardienne te surveille. Offre plutôt ta fleur à une chanteuse.");
			return ActionResultType.CONSUME;
		}
		if (s.isEmpty()) {
			dire(joueur, TextFormatting.AQUA + "La sirène te sourit. Elle rêve de fleurs de la surface.");
			return ActionResultType.CONSUME;
		}
		if (this.reposChanson > 0) {
			dire(joueur, TextFormatting.YELLOW + "Elle reprend son souffle… reviens dans " + (this.reposChanson / 20 + 1) + " secondes.");
			return ActionResultType.CONSUME;
		}
		if (!joueur.abilities.isCreativeMode)
			s.shrink(1);
		this.reposChanson = REPOS_CHANSON;
		chanter(14);
		joueur.addPotionEffect(new EffectInstance(Effects.WATER_BREATHING, DUREE_CHANSON, 0));
		joueur.addPotionEffect(new EffectInstance(Effects.NIGHT_VISION, DUREE_CHANSON, 0));
		joueur.addPotionEffect(new EffectInstance(Effects.DOLPHINS_GRACE, DUREE_CHANSON / 4, 0));
		dire(joueur, TextFormatting.GREEN + "Sa chanson t'enveloppe : tu respires et tu vois sous l'eau (8 minutes).");
		return ActionResultType.CONSUME;
	}

	// ------------------------------------------------------------------ sons
	@Override
	protected SoundEvent getAmbientSound() {
		return gardienne() ? null : SoundEvents.BLOCK_NOTE_BLOCK_HARP;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_DOLPHIN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_DOLPHIN_DEATH;
	}

	@Override
	protected SoundEvent getSwimSound() {
		return SoundEvents.ENTITY_DOLPHIN_SWIM;
	}

	@Override
	public int getTalkInterval() {
		return 240;
	}

	// ------------------------------------------------------------------ animations
	private String geste = "";
	private int gesteFin, elan;
	private boolean relancer;

	private void lancer(String nom, int duree) {
		this.geste = nom;
		this.gesteFin = this.ticksExisted + duree;
		this.relancer = true;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void handleStatusUpdate(byte id) {
		if (id == CHANT)
			lancer("chant", 40);
		else
			super.handleStatusUpdate(id);
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.world.isRemote)
			return;
		// elle ne se couche dans l'eau que si elle avance vraiment (et pas a chaque petit a-coup)
		double dx = this.getPosX() - this.prevPosX, dy = this.getPosY() - this.prevPosY, dz = this.getPosZ() - this.prevPosZ;
		this.elan = Math.max(0, Math.min(10, this.elan + (dx * dx + dy * dy + dz * dz > 0.0016 ? 1 : -1)));
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		boolean morte = this.getHealth() <= 0;
		event.getController().setAnimation(new AnimationBuilder().addAnimation(morte ? "death" : this.elan > 4 ? "swim" : "idle",
				morte ? EDefaultLoopTypes.HOLD_ON_LAST_FRAME : EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState gestes(AnimationEvent<E> event) {
		AnimationController<?> c = event.getController();
		if (this.getHealth() > 0 && this.isSwingInProgress && this.ticksExisted >= this.gesteFin)
			lancer("attack", 16);
		if (this.getHealth() <= 0 || this.ticksExisted >= this.gesteFin) {
			c.markNeedsReload();
			return PlayState.STOP;
		}
		if (this.relancer) {
			this.relancer = false;
			c.markNeedsReload();
		}
		c.setAnimation(new AnimationBuilder().addAnimation(this.geste, EDefaultLoopTypes.PLAY_ONCE));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 8, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 3, this::gestes));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
