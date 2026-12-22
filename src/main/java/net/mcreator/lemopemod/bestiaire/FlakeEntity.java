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

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.GameRules;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.IParticleData;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.IGrowable;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import javax.annotation.Nullable;

import java.util.List;
import java.util.EnumSet;
import java.util.Comparator;

/**
 * Un Flake (villageois) ou leur chef : fragiles, pacifistes et tres craintifs.
 *  - Quelqu'un approche : ils s'enfuient, puis se tassent sous leur chapeau de paille et passent pour une meule de foin.
 *  - Une pomme en main (ou par terre) : ils n'ont plus peur, ils mendient ; on la leur donne, ils offrent parfois quelque chose.
 *  - Ils suivent leur chef aveuglement : s'il se cache, tout le monde se cache.
 *  - Les semeurs cultivent : ils font pousser ce qui pousse et sement un petit champ.
 */
public class FlakeEntity extends CreatureEntity implements IAnimatable {
	private static final DataParameter<Integer> ROBE = EntityDataManager.createKey(FlakeEntity.class, DataSerializers.VARINT);
	/** 0 rien, 1 cache, 2 mendie, 3 jardine. */
	private static final DataParameter<Byte> GESTE = EntityDataManager.createKey(FlakeEntity.class, DataSerializers.BYTE);
	private static final byte RIEN = 0, CACHE = 1, MENDIE = 2, JARDINE = 3;
	private static final int CHAMP_MAX = 9;

	private final AnimationFactory factory = new AnimationFactory(this);
	@Nullable
	private FlakeEntity chef;
	private boolean escorte;
	private int cacheEncore;

	public FlakeEntity(EntityType<? extends FlakeEntity> type, World world) {
		super(type, world);
		this.experienceValue = 0;
		this.enablePersistence();
	}

	public boolean estChef() {
		return this.getType() == Flakes.roiflake;
	}

	/** Semeur (il cultive) ou cueilleur (il porte la hotte). */
	public boolean semeur() {
		return (this.dataManager.get(ROBE) & 1) == 1;
	}

	public boolean roux() {
		return (this.dataManager.get(ROBE) & 2) == 2;
	}

	public boolean cache() {
		return this.dataManager.get(GESTE) == CACHE;
	}

	private void geste(byte g) {
		this.dataManager.set(GESTE, g);
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(ROBE, 0);
		this.dataManager.register(GESTE, RIEN);
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new VersLaPomme());
		this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, PlayerEntity.class, 11F, 1.1, 1.5, p -> !tientPomme(p) && !p.isSneaking()));
		this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, MobEntity.class, 9F, 1.1, 1.5, m -> m instanceof IMob));
		this.goalSelector.addGoal(3, new SuivreChef());
		this.goalSelector.addGoal(4, new Jardiner());
		this.goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.7));
		this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 14F));
		this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
	}

	// ------------------------------------------------------------------ naissance
	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld monde, DifficultyInstance difficulte, SpawnReason raison, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(monde, difficulte, raison, data, tag);
		this.dataManager.set(ROBE, this.rand.nextInt(4));
		// la bande n'apparait qu'au premier souffle du chef : pendant la creation du terrain, les morceaux voisins n'existent pas encore
		this.escorte = estChef();
		return r;
	}

	private void appelerLaBande(ServerWorld sw) {
		this.escorte = false;
		int n = 4 + this.rand.nextInt(4);
		for (int i = 0; i < n; i++) {
			FlakeEntity f = Flakes.villageoisflake.create(sw);
			if (f == null)
				return;
			BlockPos p = this.getPosition().add(this.rand.nextInt(9) - 4, 0, this.rand.nextInt(9) - 4);
			for (int k = 0; k < 4 && sw.getBlockState(p).getMaterial().blocksMovement(); k++)
				p = p.up();
			for (int k = 0; k < 6 && !sw.getBlockState(p.down()).getMaterial().blocksMovement(); k++)
				p = p.down();
			f.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, this.rand.nextFloat() * 360F, 0);
			f.onInitialSpawn(sw, sw.getDifficultyForLocation(p), SpawnReason.EVENT, null, null);
			f.chef = this;
			sw.addEntity(f);
		}
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Robe", this.dataManager.get(ROBE));
		nbt.putBoolean("Escorte", this.escorte);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		// les anciens Flakes n'avaient pas de robe : on la tire de leur identifiant, elle ne changera plus
		this.dataManager.set(ROBE, nbt.contains("Robe") ? nbt.getInt("Robe") : this.getUniqueID().hashCode() & 3);
		this.escorte = nbt.getBoolean("Escorte");
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	// ------------------------------------------------------------------ peur
	static boolean estPomme(ItemStack s) {
		return s.getItem() == Items.APPLE || s.getItem() == Items.GOLDEN_APPLE || s.getItem() == Items.ENCHANTED_GOLDEN_APPLE;
	}

	static boolean tientPomme(LivingEntity e) {
		return estPomme(e.getHeldItemMainhand()) || estPomme(e.getHeldItemOffhand());
	}

	private boolean danger() {
		if (estChef() || this.chef == null || !this.chef.isAlive() || this.getDistance(this.chef) > 20) {
			// il juge par lui-meme
		} else if (this.chef.cache())
			return true;
		for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(6, 4, 6))) {
			double d = this.getDistance(e);
			if (e instanceof PlayerEntity) {
				if (!e.isSpectator() && !tientPomme(e) && d < (e.isSneaking() ? 2.5 : 5.5))
					return true;
			} else if (e instanceof IMob && e.isAlive() && d < 5)
				return true;
		}
		return false;
	}

	/** Cache, il ne bouge plus du tout. */
	@Override
	protected boolean isMovementBlocked() {
		return super.isMovementBlocked() || cache();
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (!(this.world instanceof ServerWorld))
			return;
		if (this.escorte)
			appelerLaBande((ServerWorld) this.world);
		if (this.ticksExisted % 40 == 0 && !estChef() && (this.chef == null || !this.chef.isAlive() || this.getDistance(this.chef) > 32))
			this.chef = this.world.getEntitiesWithinAABB(FlakeEntity.class, this.getBoundingBox().grow(24, 10, 24), f -> f.estChef() && f.isAlive()).stream()
					.min(Comparator.comparingDouble(f -> f.getDistanceSq(this))).orElse(null);
		if (this.ticksExisted % 5 == 0) {
			if (danger())
				seCacher(50 + this.rand.nextInt(30));
			else if (cache() && (this.cacheEncore -= 5) <= 0)
				geste(RIEN);
		}
	}

	private void seCacher(int ticks) {
		this.cacheEncore = ticks;
		if (cache())
			return;
		geste(CACHE);
		this.getNavigator().clearPath();
		this.playSound(SoundEvents.BLOCK_CROP_BREAK, 0.8F, 0.8F);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float degats) {
		if (cache() && !source.isUnblockable())
			degats *= 0.25F; // le grand chapeau protege bien
		boolean ok = super.attackEntityFrom(source, degats);
		if (ok && !this.world.isRemote && source.getTrueSource() != null)
			for (FlakeEntity f : this.world.getEntitiesWithinAABB(FlakeEntity.class, this.getBoundingBox().grow(16, 6, 16)))
				if (f != this)
					f.seCacher(120);
		return ok;
	}

	// ------------------------------------------------------------------ pommes
	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack s = joueur.getHeldItem(main);
		if (!estPomme(s))
			return super.func_230254_b_(joueur, main);
		if (!this.world.isRemote) {
			boolean or = s.getItem() != Items.APPLE;
			if (!joueur.abilities.isCreativeMode)
				s.shrink(1);
			croquer(or);
			if (estChef() && or) {
				// une pomme d'or pour le chef : toute la bande apporte quelque chose
				List<FlakeEntity> bande = this.world.getEntitiesWithinAABB(FlakeEntity.class, this.getBoundingBox().grow(20, 8, 20), f -> !f.estChef());
				for (FlakeEntity f : bande)
					f.offrir(false);
				offrir(true);
				joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Le chef est ravi ! Toute la bande t'offre quelque chose."), true);
			} else if (or || this.rand.nextInt(3) == 0)
				offrir(or);
		}
		return ActionResultType.func_233537_a_(this.world.isRemote);
	}

	private void croquer(boolean or) {
		if (cache())
			geste(RIEN);
		this.cacheEncore = 0;
		this.heal(or ? 20F : 4F);
		this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1F, 1.4F);
		particules(ParticleTypes.HEART, 3);
	}

	private void offrir(boolean precieux) {
		Item[] simples = {Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.CARROT, Items.POTATO, Items.WHEAT, Items.BONE_MEAL, Items.OAK_SAPLING, Items.SWEET_BERRIES};
		Item[] rares = {Items.EMERALD, Items.GOLDEN_CARROT, Items.DIAMOND, Items.EXPERIENCE_BOTTLE};
		Item[] choix = precieux ? rares : simples;
		this.entityDropItem(new ItemStack(choix[this.rand.nextInt(choix.length)], precieux ? 1 : 1 + this.rand.nextInt(3)));
		this.playSound(SoundEvents.ENTITY_VILLAGER_YES, 0.8F, 1.6F);
	}

	private void particules(IParticleData p, int n) {
		((ServerWorld) this.world).spawnParticle(p, this.getPosX(), this.getPosY() + this.getHeight(), this.getPosZ(), n, 0.3, 0.2, 0.3, 0.02);
	}

	/** Une pomme par terre ou dans une main : il s'approche a petits pas et tend les bras. */
	private class VersLaPomme extends Goal {
		private ItemEntity objet;
		private PlayerEntity joueur;

		VersLaPomme() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			if (cache() || ticksExisted % 10 != 0)
				return false;
			List<ItemEntity> l = world.getEntitiesWithinAABB(ItemEntity.class, getBoundingBox().grow(12, 4, 12), i -> i.isAlive() && estPomme(i.getItem()));
			this.objet = l.isEmpty() ? null : l.get(0);
			this.joueur = null;
			if (this.objet == null)
				for (PlayerEntity p : world.getPlayers())
					if (!p.isSpectator() && tientPomme(p) && getDistance(p) < 14)
						this.joueur = p;
			return this.objet != null || this.joueur != null;
		}

		@Override
		public boolean shouldContinueExecuting() {
			return !cache() && (this.objet != null ? this.objet.isAlive() && getDistance(this.objet) < 16
					: this.joueur != null && this.joueur.isAlive() && tientPomme(this.joueur) && getDistance(this.joueur) < 16);
		}

		@Override
		public void tick() {
			LivingEntity p = this.joueur;
			if (this.objet != null) {
				getLookController().setLookPositionWithEntity(this.objet, 30F, 30F);
				if (getDistance(this.objet) > 1.6) {
					if (ticksExisted % 5 == 0)
						getNavigator().tryMoveToXYZ(this.objet.getPosX(), this.objet.getPosY(), this.objet.getPosZ(), 1.1);
					return;
				}
				boolean or = this.objet.getItem().getItem() != Items.APPLE;
				this.objet.getItem().shrink(1);
				if (this.objet.getItem().isEmpty())
					this.objet.remove();
				croquer(or);
				if (or || rand.nextInt(4) == 0)
					offrir(or);
				this.objet = null;
				this.joueur = null;
				return;
			}
			if (p == null)
				return;
			getLookController().setLookPositionWithEntity(p, 30F, 30F);
			if (getDistance(p) > 2.6) {
				geste(RIEN);
				if (ticksExisted % 5 == 0)
					getNavigator().tryMoveToEntityLiving(p, 0.8);
			} else {
				getNavigator().clearPath();
				geste(MENDIE);
			}
		}

		@Override
		public void resetTask() {
			if (dataManager.get(GESTE) == MENDIE)
				geste(RIEN);
			getNavigator().clearPath();
		}
	}

	// ------------------------------------------------------------------ le chef
	private class SuivreChef extends Goal {
		SuivreChef() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean shouldExecute() {
			return !cache() && chef != null && chef.isAlive() && getDistance(chef) > 6;
		}

		@Override
		public boolean shouldContinueExecuting() {
			return !cache() && chef != null && chef.isAlive() && getDistance(chef) > 3;
		}

		@Override
		public void tick() {
			if (ticksExisted % 10 == 0)
				getNavigator().tryMoveToEntityLiving(chef, 1.2);
		}

		@Override
		public void resetTask() {
			getNavigator().clearPath();
		}
	}

	// ------------------------------------------------------------------ les cultures
	private class Jardiner extends Goal {
		private BlockPos but;
		private boolean semer;
		private int temps;

		Jardiner() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		private boolean pousse(BlockPos p) {
			BlockState b = world.getBlockState(p);
			return (b.getBlock() instanceof CropsBlock || b.getBlock() instanceof SaplingBlock) && ((IGrowable) b.getBlock()).canGrow(world, p, b, false);
		}

		private boolean labourable(BlockPos p) {
			return world.getBlockState(p).isIn(Blocks.GRASS_BLOCK) && (world.isAirBlock(p.up()) || world.getBlockState(p.up()).isIn(Blocks.GRASS));
		}

		@Override
		public boolean shouldExecute() {
			if (estChef() || !semeur() || cache() || rand.nextInt(200) != 0 || !world.getGameRules().getBoolean(GameRules.MOB_GRIEFING))
				return false;
			int cultures = 0;
			this.but = null;
			for (BlockPos p : BlockPos.getAllInBoxMutable(getPosition().add(-8, -2, -8), getPosition().add(8, 2, 8))) {
				if (world.getBlockState(p).getBlock() instanceof CropsBlock)
					cultures++;
				if (pousse(p) && (this.but == null || rand.nextInt(3) == 0))
					this.but = p.toImmutable();
			}
			this.semer = this.but == null || cultures < CHAMP_MAX && rand.nextInt(3) == 0;
			if (this.semer) {
				if (cultures >= CHAMP_MAX)
					return false;
				BlockPos p = getPosition().add(rand.nextInt(7) - 3, -1, rand.nextInt(7) - 3);
				if (!labourable(p))
					return false;
				this.but = p;
			}
			this.temps = 0;
			return true;
		}

		@Override
		public boolean shouldContinueExecuting() {
			return !cache() && this.but != null && this.temps < 300 && (this.semer ? labourable(this.but) : pousse(this.but));
		}

		@Override
		public void tick() {
			this.temps++;
			getLookController().setLookPosition(this.but.getX() + 0.5, this.but.getY() + 0.5, this.but.getZ() + 0.5, 30F, 30F);
			if (this.but.distanceSq(getPosition()) > 5) {
				geste(RIEN);
				if (this.temps % 10 == 1)
					getNavigator().tryMoveToXYZ(this.but.getX() + 0.5, this.but.getY() + 1, this.but.getZ() + 0.5, 0.8);
				return;
			}
			getNavigator().clearPath();
			if (dataManager.get(GESTE) != JARDINE) {
				geste(JARDINE);
				this.temps = 200; // cinq secondes de travail
			}
			if (this.temps % 20 == 0)
				playSound(SoundEvents.ITEM_HOE_TILL, 0.6F, 1.2F);
			if (this.temps < 298)
				return;
			if (this.semer) {
				world.setBlockState(this.but, Blocks.FARMLAND.getDefaultState());
				world.setBlockState(this.but.up(), Blocks.WHEAT.getDefaultState());
			} else {
				BlockState b = world.getBlockState(this.but);
				if (!(b.getBlock() instanceof SaplingBlock) || rand.nextInt(4) == 0)
					((IGrowable) b.getBlock()).grow((ServerWorld) world, rand, this.but, b);
				((ServerWorld) world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, this.but.getX() + 0.5, this.but.getY() + 0.5, this.but.getZ() + 0.5, 8, 0.4, 0.3, 0.4, 0);
			}
			this.but = null;
		}

		@Override
		public void resetTask() {
			if (dataManager.get(GESTE) == JARDINE)
				geste(RIEN);
			getNavigator().clearPath();
		}
	}

	// ------------------------------------------------------------------ sons
	@Override
	@Nullable
	protected SoundEvent getAmbientSound() {
		return cache() ? null : SoundEvents.ENTITY_VILLAGER_AMBIENT; // une meule de foin ne parle pas
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_VILLAGER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_VILLAGER_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return (estChef() ? 1.3F : 1.7F) + this.rand.nextFloat() * 0.15F;
	}

	@Override
	protected float getSoundVolume() {
		return 0.6F;
	}

	@Override
	public int getTalkInterval() {
		return 300;
	}

	// ------------------------------------------------------------------ animations
	@Override
	protected void onDeathUpdate() {
		if (++this.deathTime < 24)
			return;
		this.remove();
		for (int i = 0; i < 12; i++)
			this.world.addParticle(ParticleTypes.POOF, this.getPosXRandom(1), this.getPosYRandom(), this.getPosZRandom(1), 0, 0.02, 0);
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		AnimationBuilder b = new AnimationBuilder();
		if (this.getHealth() <= 0) {
			event.getController().setAnimation(b.addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
			return PlayState.CONTINUE;
		}
		double dx = this.getPosX() - this.prevPosX, dz = this.getPosZ() - this.prevPosZ;
		byte g = this.dataManager.get(GESTE);
		String nom = g == CACHE ? "sneak" : event.isMoving() ? dx * dx + dz * dz > 0.025 ? "run" : "walk" : g == MENDIE ? "mendie" : g == JARDINE ? "jardine" : "idle";
		event.getController().setAnimation(b.addAnimation(nom, EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 4, this::mouvement));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
