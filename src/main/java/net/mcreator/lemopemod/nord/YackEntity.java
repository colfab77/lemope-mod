package net.mcreator.lemopemod.nord;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.PanicGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.EatGrassGoal;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.AgeableEntity;

import net.mcreator.lemopemod.block.LaineabominotouffeBlock;
import net.mcreator.lemopemod.block.FleuredegivreBlock;

import javax.annotation.Nullable;

import java.util.EnumSet;

/**
 * Yack de givre : une proie qui se fait passer pour un predateur.  Si on l'approche sans precaution, il se dresse, montre les crocs
 * et rugit ; si l'intrus reste, il s'enfuit : tout etait du bluff.  Il ne mord jamais.  A la cisaille il perd sa toison (2 a 4 blocs de laine) ;
 * elle repousse quand il broute, ou d'elle-meme au bout d'un moment. Se reproduit avec la fleur de givre.
 * La fleur de givre l'apprivoise (le ble aussi, plus lentement) : il suit alors son maitre, se laisse chevaucher, et tient dans l'orbe des liens.
 */
public class YackEntity extends TameableEntity implements IAnimatable {
	private static final DataParameter<Boolean> TONDU = EntityDataManager.createKey(YackEntity.class, DataSerializers.BOOLEAN);
	/** Vrai pendant le grand bluff (pour l'animation « menace »). */
	private static final DataParameter<Boolean> MENACE = EntityDataManager.createKey(YackEntity.class, DataSerializers.BOOLEAN);
	private int reposBluff;
	/** Apprivoise : il suit son maitre, ou l'attend. */
	private boolean attend;
	private final AnimationFactory factory = new AnimationFactory(this);

	public YackEntity(EntityType<? extends TameableEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.1F;
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(TONDU, false);
		this.dataManager.register(MENACE, false);
	}

	public boolean estTondu() {
		return this.dataManager.get(TONDU);
	}

	public void setTondu(boolean t) {
		this.dataManager.set(TONDU, t);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.8) {
			@Override
			public boolean shouldExecute() {
				return !isBeingRidden() && super.shouldExecute();
			}
		});
		this.goalSelector.addGoal(1, new Goal() {
			{
				setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
			}

			@Override
			public boolean shouldExecute() {
				return isTamed() && attend || isBeingRidden();
			}

			@Override
			public void startExecuting() {
				getNavigator().clearPath();
			}
		});
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, Ingredient.fromItems(FleuredegivreBlock.block.asItem(), Items.WHEAT), false));
		this.goalSelector.addGoal(3, new Bluff());
		this.goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.5, 9F, 4F, false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(5, new EatGrassGoal(this));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 1.0));
		this.goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 8.0F));
		this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return stack.getItem() == FleuredegivreBlock.block.asItem() || stack.getItem() == Items.WHEAT
				|| net.mcreator.lemopemod.agriculture.Nourriture.aime("yack", stack);
	}

	@Override
	public AgeableEntity func_241840_a(ServerWorld world, AgeableEntity autre) {
		YackEntity petit = Yacks.yack.create(world);
		if (petit != null && this.isTamed() && this.getOwnerId() != null) {
			petit.setTamed(true);
			petit.setOwnerId(this.getOwnerId());
			petit.enablePersistence();
		}
		return petit;
	}

	private static void dire(PlayerEntity p, String texte) {
		p.sendStatusMessage(new StringTextComponent(TextFormatting.AQUA + texte), true);
	}

	/** Apprivoise, il est mieux nourri. */
	@Override
	public void setTamed(boolean apprivoise) {
		super.setTamed(apprivoise);
		this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(apprivoise ? 80 : 50);
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack objet = joueur.getHeldItem(main);
		if (objet.getItem() == Items.SHEARS && !this.estTondu() && !this.isChild()) {
			if (!this.world.isRemote()) {
				this.setTondu(true);
				this.world.playSound(null, this.getPosX(), this.getPosY(), this.getPosZ(), SoundEvents.ENTITY_SHEEP_SHEAR, SoundCategory.PLAYERS, 1.0F, 0.8F);
				int n = 2 + this.rand.nextInt(3);
				for (int i = 0; i < n; i++) {
					ItemEntity e = this.entityDropItem(new ItemStack(LaineabominotouffeBlock.block), 1.0F);
					if (e != null)
						e.setMotion(e.getMotion().add((this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F, this.rand.nextFloat() * 0.05F,
								(this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F));
				}
				objet.damageItem(1, joueur, p -> p.sendBreakAnimation(main));
			}
			return ActionResultType.func_233537_a_(this.world.isRemote());
		}
		boolean client = this.world.isRemote();
		if (isBreedingItem(objet) && !this.isTamed() && !this.isChild()) {
			if (!client) {
				this.consumeItemFromStack(joueur, objet);
				this.enablePersistence();
				boolean fleur = objet.getItem() == FleuredegivreBlock.block.asItem();
				if (this.rand.nextInt(fleur ? 2 : 5) == 0 && !net.minecraftforge.event.ForgeEventFactory.onAnimalTame(this, joueur)) {
					this.setTamedBy(joueur);
					this.setHealth(this.getMaxHealth());
					this.dataManager.set(MENACE, false);
					this.world.setEntityState(this, (byte) 7);
					dire(joueur, "Il est à toi, il te suit ! Main vide : monter. Accroupi + clic droit : il t'attend ou te suit.");
				} else {
					this.world.setEntityState(this, (byte) 6);
					dire(joueur, fleur ? "Il mâche, encore méfiant…" : "Il mâche, encore méfiant… La fleur de givre lui plairait davantage.");
				}
			}
			return ActionResultType.func_233537_a_(client);
		}
		if (this.isTamed() && this.isOwner(joueur) && isBreedingItem(objet) && this.getHealth() < this.getMaxHealth()) {
			if (!client) {
				this.consumeItemFromStack(joueur, objet);
				this.heal(10);
			}
			return ActionResultType.func_233537_a_(client);
		}
		if (this.isTamed() && this.isOwner(joueur) && objet.isEmpty() && main == Hand.MAIN_HAND && !this.isChild()) {
			if (!client) {
				if (joueur.isSecondaryUseActive()) {
					this.attend = !this.attend;
					dire(joueur, this.attend ? "Il t'attend ici." : "Il te suit.");
				} else if (!this.isBeingRidden()) {
					this.attend = false;
					joueur.rotationYaw = this.rotationYaw;
					joueur.startRiding(this);
				}
			}
			return ActionResultType.func_233537_a_(client);
		}
		return super.func_230254_b_(joueur, main);
	}

	// ------------------------------------------------------------------ monture
	@Override
	@Nullable
	public Entity getControllingPassenger() {
		return Conduite.cavalier(this);
	}

	@Override
	public boolean canBeSteered() {
		return Conduite.cavalier(this) != null;
	}

	/** Derriere la bosse, dans la toison (outils/epique/yack2.py). */
	@Override
	public double getMountedYOffset() {
		return (this.estTondu() ? 2.8 : 3.15) - Conduite.ASSISE;
	}

	@Override
	public void updatePassenger(Entity passager) {
		if (this.isPassenger(passager))
			Conduite.asseoir(this, this.renderYawOffset, passager, 0.55);
	}

	@Override
	public void travel(Vector3d mouvement) {
		PlayerEntity c = Conduite.cavalier(this);
		if (this.isAlive() && c != null) {
			mouvement = Conduite.pas(this, c, mouvement, 1.25, 0.62);
			if (mouvement == null)
				return;
		}
		super.travel(mouvement);
	}

	/** Le pied sur : il descend une pente de quatre blocs sans se blesser. */
	@Override
	public boolean onLivingFall(float distance, float multiplicateur) {
		return super.onLivingFall(Math.max(0, distance - 2), multiplicateur);
	}

	@Override
	public void eatGrassBonus() {
		super.eatGrassBonus();
		this.setTondu(false);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.reposBluff > 0)
			this.reposBluff--;
		// la toison repousse aussi d'elle-meme (environ 10 minutes en moyenne), meme sans herbe a brouter (neige)
		if (!this.world.isRemote() && this.estTondu() && this.rand.nextInt(12000) == 0)
			this.setTondu(false);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putBoolean("Tondu", this.estTondu());
		nbt.putBoolean("Attend", this.attend);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.setTondu(nbt.getBoolean("Tondu"));
		this.attend = nbt.getBoolean("Attend");
	}

	@Override
	protected net.minecraft.util.SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_RAVAGER_AMBIENT;
	}

	@Override
	protected net.minecraft.util.SoundEvent getHurtSound(net.minecraft.util.DamageSource source) {
		return SoundEvents.ENTITY_POLAR_BEAR_HURT;
	}

	@Override
	protected net.minecraft.util.SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_POLAR_BEAR_DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 0.9F;
	}

	/** Ce qui l'inquiete : un joueur qui approche debout et sans fleur ni ble, ou une bete qui le chasse. */
	@Nullable
	private LivingEntity intrus() {
		LivingEntity proche = null;
		for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(9, 4, 9), this::inquiete))
			if (proche == null || this.getDistanceSq(e) < this.getDistanceSq(proche))
				proche = e;
		return proche;
	}

	private boolean inquiete(LivingEntity e) {
		if (e == this || !e.isAlive() || !this.canEntityBeSeen(e))
			return false;
		if (e instanceof PlayerEntity)
			return !((PlayerEntity) e).isCreative() && !e.isSpectator() && !e.isSneaking() && !this.isBreedingItem(e.getHeldItemMainhand())
					&& !this.isBreedingItem(e.getHeldItemOffhand()) && e.getHeldItemMainhand().getItem() != Items.SHEARS;
		return e instanceof MobEntity && ((MobEntity) e).getAttackTarget() == this;
	}

	/** Le grand bluff : il fait face, se dresse et rugit (les betes qui le chassent renoncent), puis detale si on ne recule pas. */
	private class Bluff extends Goal {
		private LivingEntity cible;
		private int temps;

		Bluff() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
		}

		@Override
		public boolean shouldExecute() {
			if (isTamed() || isChild() || isInLove() || reposBluff > 0 || ticksExisted % 10 != 0)
				return false;
			this.cible = intrus();
			return this.cible != null;
		}

		@Override
		public boolean shouldContinueExecuting() {
			return this.temps < 50 && this.cible.isAlive();
		}

		@Override
		public void startExecuting() {
			this.temps = 0;
			getNavigator().clearPath();
			dataManager.set(MENACE, true);
		}

		@Override
		public void tick() {
			this.temps++;
			getLookController().setLookPositionWithEntity(this.cible, 30.0F, 30.0F);
			faceEntity(this.cible, 20.0F, 20.0F);
			renderYawOffset = rotationYaw;
			if (this.temps != 12)
				return;
			playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 1.6F, 0.75F);
			((ServerWorld) world).spawnParticle(ParticleTypes.ITEM_SNOWBALL, getPosX(), getPosYHeight(0.7), getPosZ(), 40, 1.4, 0.8, 1.4, 0.05);
			for (MobEntity m : world.getEntitiesWithinAABB(MobEntity.class, getBoundingBox().grow(10, 5, 10), x -> x.getAttackTarget() == YackEntity.this)) {
				m.setAttackTarget(null);
				m.applyKnockback(0.8F, getPosX() - m.getPosX(), getPosZ() - m.getPosZ());
			}
		}

		@Override
		public void resetTask() {
			dataManager.set(MENACE, false);
			reposBluff = 400;
			if (!this.cible.isAlive() || getDistanceSq(this.cible) > 49)
				return;
			Vector3d loin = RandomPositionGenerator.findRandomTargetBlockAwayFrom(YackEntity.this, 18, 7, this.cible.getPositionVec());
			if (loin != null)
				getNavigator().tryMoveToXYZ(loin.x, loin.y, loin.z, 1.8);
		}
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		String nom = "idle";
		if (this.getHealth() <= 0)
			nom = "death";
		else if (this.dataManager.get(MENACE))
			nom = "menace";
		else if (this.isInWater())
			nom = "swim";
		else if (event.isMoving())
			nom = this.getMotion().mul(1, 0, 1).lengthSquared() > 0.02 ? "run" : "walk";
		event.getController().setAnimation(new AnimationBuilder().addAnimation(nom, nom.equals("death") || nom.equals("menace") ? EDefaultLoopTypes.HOLD_ON_LAST_FRAME : EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 6, this::mouvement));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
