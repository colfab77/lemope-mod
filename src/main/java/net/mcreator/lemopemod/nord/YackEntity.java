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
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.PanicGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.EatGrassGoal;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.AgeableEntity;

import net.mcreator.lemopemod.block.LaineabominotouffeBlock;
import net.mcreator.lemopemod.block.FleuredegivreBlock;

/**
 * Yack : grosse bete laineuse des terres gelees. A la cisaille il perd sa toison (2 a 4 blocs de laine) ;
 * elle repousse quand il broute, ou d'elle-meme au bout d'un moment. Se reproduit avec la fleur de givre.
 */
public class YackEntity extends AnimalEntity implements IAnimatable {
	private static final DataParameter<Boolean> TONDU = EntityDataManager.createKey(YackEntity.class, DataSerializers.BOOLEAN);
	private final AnimationFactory factory = new AnimationFactory(this);

	public YackEntity(EntityType<? extends AnimalEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.1F;
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(TONDU, false);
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
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.4));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, Ingredient.fromItems(FleuredegivreBlock.block.asItem(), Items.WHEAT), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(5, new EatGrassGoal(this));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 1.0));
		this.goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 8.0F));
		this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return stack.getItem() == FleuredegivreBlock.block.asItem() || stack.getItem() == Items.WHEAT;
	}

	@Override
	public AgeableEntity func_241840_a(ServerWorld world, AgeableEntity autre) {
		return Yacks.yack.create(world);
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
		return super.func_230254_b_(joueur, main);
	}

	@Override
	public void eatGrassBonus() {
		super.eatGrassBonus();
		this.setTondu(false);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		// la toison repousse aussi d'elle-meme (environ 10 minutes en moyenne), meme sans herbe a brouter (neige)
		if (!this.world.isRemote() && this.estTondu() && this.rand.nextInt(12000) == 0)
			this.setTondu(false);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putBoolean("Tondu", this.estTondu());
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.setTondu(nbt.getBoolean("Tondu"));
	}

	@Override
	protected net.minecraft.util.SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_COW_AMBIENT;
	}

	@Override
	protected net.minecraft.util.SoundEvent getHurtSound(net.minecraft.util.DamageSource source) {
		return SoundEvents.ENTITY_COW_HURT;
	}

	@Override
	protected net.minecraft.util.SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_COW_DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 1.4F;
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		String nom = "idle";
		if (this.getHealth() <= 0)
			nom = "death";
		else if (this.isInWater())
			nom = "swim";
		else if (event.isMoving())
			nom = this.getMotion().lengthSquared() > 0.02 ? "run" : "walk";
		event.getController().setAnimation(new AnimationBuilder().addAnimation(nom, nom.equals("death") ? EDefaultLoopTypes.HOLD_ON_LAST_FRAME : EDefaultLoopTypes.LOOP));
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
