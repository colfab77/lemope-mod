package net.mcreator.lemopemod.nord;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.RandomWalkingGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.AgeableEntity;

import net.mcreator.lemopemod.outils.MeleeSur;
import net.mcreator.lemopemod.entity.AbominotouffepetEntity;
import net.mcreator.lemopemod.entity.AbominotouffebEntity;
import net.mcreator.lemopemod.entity.AbominotouffeaEntity;
import net.mcreator.lemopemod.dragon.DragonTouches;
import net.mcreator.lemopemod.block.LaineabominotouffeBlock;
import net.mcreator.lemopemod.block.FleuredegivreBlock;

import javax.annotation.Nullable;

/**
 * L'Abominotouffe adulte, avec ou sans toison (deux creatures, une par modele). La Fleur de givre l'apprivoise, le soigne, puis fait
 * naitre un petit entre deux adultes apprivoises. Main vide : son maitre monte dessus. Cisailles : sa laine, qui repousse.
 */
public abstract class AbominoAdulte extends TameableEntity {
	/** Marque d'une bete qui vit dans un enclos de la cite : son petit y reste, sans suivre le joueur. */
	public static final String ENCLOS = "lemope_enclos";
	private boolean suit;

	protected AbominoAdulte(EntityType<? extends TameableEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.2F;
	}

	protected abstract boolean tondu();

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(1, new MeleeSur(this, 1.2, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity cible) {
				return 4.0 + cible.getWidth() * cible.getWidth();
			}
		});
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0, AbominoAdulte.class));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, Ingredient.fromItems(FleuredegivreBlock.block.asItem()), false));
		this.goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.2, 10F, 4F, false) {
			@Override
			public boolean shouldExecute() {
				return AbominoAdulte.this.suit && super.shouldExecute();
			}
		});
		this.goalSelector.addGoal(5, new RandomWalkingGoal(this, 1));
		this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 8F));
		this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
	}

	@Override
	public void livingTick() {
		super.livingTick();
		this.updateArmSwingProgress();
		if (this.world.isRemote())
			return;
		if (this.isBeingRidden())
			this.setAttackTarget(null);
		else if (tondu() && this.rand.nextInt(9000) == 0) // environ 7 minutes
			changer(AbominotouffebEntity.entity);
	}

	/** Il change de toison : une autre creature prend sa place, avec son maitre, son nom et sa vie. */
	private void changer(EntityType<?> vers) {
		AbominoAdulte n = (AbominoAdulte) vers.create(this.world);
		if (n == null)
			return;
		reprendre(this, n);
		n.suit = this.suit;
		n.setHealth(Math.min(n.getMaxHealth(), this.getHealth()));
		n.setGrowingAge(this.getGrowingAge());
		this.world.addEntity(n);
		this.remove();
	}

	/** Place, maitre et nom de l'un a l'autre. */
	private static void reprendre(TameableEntity de, TameableEntity a) {
		a.setLocationAndAngles(de.getPosX(), de.getPosY(), de.getPosZ(), de.rotationYaw, de.rotationPitch);
		a.setRenderYawOffset(de.renderYawOffset);
		a.setRotationYawHead(de.rotationYawHead);
		if (de.hasCustomName()) {
			a.setCustomName(de.getCustomName());
			a.setCustomNameVisible(de.isCustomNameVisible());
		}
		if (de.isTamed() && de.getOwnerId() != null) {
			a.setTamed(true);
			a.setOwnerId(de.getOwnerId());
		}
		a.enablePersistence();
	}

	/** Le petit, assez nourri, devient un adulte. */
	public static void grandir(TameableEntity petit) {
		AbominoAdulte n = (AbominoAdulte) AbominotouffebEntity.entity.create(petit.world);
		if (n == null)
			return;
		reprendre(petit, n);
		n.setHealth(n.getMaxHealth());
		petit.world.addEntity(n);
		petit.world.setEntityState(n, (byte) 7);
		petit.remove();
	}

	// ------------------------------------------------------------------ elevage
	@Override
	public boolean isBreedingItem(ItemStack s) {
		return s.getItem() == FleuredegivreBlock.block.asItem() || net.mcreator.lemopemod.agriculture.Nourriture.aime("abominotouffe", s);
	}

	@Override
	public boolean canMateWith(AnimalEntity autre) {
		return autre != this && autre instanceof AbominoAdulte && this.isTamed() && ((AbominoAdulte) autre).isTamed() && this.isInLove() && autre.isInLove();
	}

	@Override
	public AgeableEntity func_241840_a(ServerWorld w, AgeableEntity autre) {
		AbominotouffepetEntity.CustomEntity p = (AbominotouffepetEntity.CustomEntity) AbominotouffepetEntity.entity.create(w);
		if (p != null && this.getOwnerId() != null) {
			p.setTamed(true);
			p.setOwnerId(this.getOwnerId());
			p.enablePersistence();
		}
		if (p != null && (this.getPersistentData().getBoolean(ENCLOS) || autre != null && autre.getPersistentData().getBoolean(ENCLOS)))
			p.getPersistentData().putBoolean(ENCLOS, true);
		return p;
	}

	private void dire(PlayerEntity p, String texte) {
		p.sendStatusMessage(new StringTextComponent(TextFormatting.AQUA + texte), true);
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity p, Hand main) {
		ItemStack s = p.getHeldItem(main);
		boolean client = this.world.isRemote();
		if (s.getItem() == Items.SHEARS && !tondu()) {
			if (!client) {
				this.playSound(SoundEvents.ENTITY_SHEEP_SHEAR, 1F, 0.8F);
				this.entityDropItem(new ItemStack(LaineabominotouffeBlock.block, 1 + this.rand.nextInt(3)), 1F);
				s.damageItem(1, p, j -> j.sendBreakAnimation(main));
				this.removePassengers();
				changer(AbominotouffeaEntity.entity);
			}
			return ActionResultType.func_233537_a_(client);
		}
		if (isBreedingItem(s)) {
			if (!this.isTamed()) {
				if (!client) {
					this.consumeItemFromStack(p, s);
					this.enablePersistence();
					if (this.rand.nextInt(3) == 0 && !net.minecraftforge.event.ForgeEventFactory.onAnimalTame(this, p)) {
						this.setTamedBy(p);
						this.setAttackTarget(null);
						this.world.setEntityState(this, (byte) 7);
						dire(p, "Il est à toi ! Main vide : monter. Accroupi + clic droit : il te suit. Fleur de givre à deux adultes : un petit.");
					} else
						this.world.setEntityState(this, (byte) 6);
				}
				return ActionResultType.func_233537_a_(client);
			}
			if (this.getHealth() < this.getMaxHealth()) {
				if (!client) {
					this.consumeItemFromStack(p, s);
					this.heal(8);
				}
				return ActionResultType.func_233537_a_(client);
			}
			return super.func_230254_b_(p, main);
		}
		if (this.isTamed() && this.isOwner(p) && s.isEmpty() && main == Hand.MAIN_HAND) {
			if (!client) {
				if (p.isSecondaryUseActive()) {
					this.suit = !this.suit;
					dire(p, this.suit ? "Il te suit." : "Il reste dans le coin.");
				} else if (!this.isBeingRidden()) {
					this.navigator.clearPath();
					p.rotationYaw = this.rotationYaw;
					p.startRiding(this);
				}
			}
			return ActionResultType.func_233537_a_(client);
		}
		return super.func_230254_b_(p, main);
	}

	// ------------------------------------------------------------------ monture
	@Override
	@Nullable
	public Entity getControllingPassenger() {
		return this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
	}

	@Override
	public boolean canBeSteered() {
		Entity e = getControllingPassenger();
		return e instanceof PlayerEntity && this.isOwner((LivingEntity) e);
	}

	/** On s'enfonce un peu dans la laine. */
	@Override
	public double getMountedYOffset() {
		return tondu() ? 2.1 : 2.25;
	}

	@Override
	public void travel(Vector3d mouvement) {
		if (!this.isAlive() || !this.isBeingRidden() || !this.canBeSteered()) {
			super.travel(mouvement);
			return;
		}
		LivingEntity c = (LivingEntity) this.getControllingPassenger();
		this.rotationYaw = c.rotationYaw;
		this.prevRotationYaw = this.rotationYaw;
		this.rotationPitch = c.rotationPitch * 0.5F;
		this.setRotation(this.rotationYaw, this.rotationPitch);
		this.renderYawOffset = this.rotationYaw;
		this.rotationYawHead = this.rotationYaw;
		if (!this.canPassengerSteer()) {
			this.setMotion(Vector3d.ZERO);
			return;
		}
		if (this.world.isRemote && DragonTouches.monter() && this.onGround) {
			this.setMotion(this.getMotion().x, 0.7, this.getMotion().z); // il rebondit comme une pelote
			this.isAirBorne = true;
		}
		this.setAIMoveSpeed((float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * (c.isSprinting() ? 1.6F : 1.2F));
		super.travel(new Vector3d(c.moveStrafing * 0.5F, mouvement.y, c.moveForward < 0 ? c.moveForward * 0.4F : c.moveForward));
	}

	/** Sa laine amortit les chutes. */
	@Override
	public boolean onLivingFall(float distance, float multiplicateur) {
		return super.onLivingFall(Math.max(0, distance - 6), multiplicateur);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putBoolean("Suit", this.suit);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.suit = nbt.getBoolean("Suit");
	}
}
