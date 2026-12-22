package net.mcreator.lemopemod.entity;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.fml.network.FMLPlayMessages;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.World;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.NonNullList;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.container.SimpleNamedContainerProvider;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.Inventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.RandomWalkingGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.Entity;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.nord.BaveEscargot;
import net.mcreator.lemopemod.itemgroup.ClanKoboldsItemGroup;
import net.mcreator.lemopemod.item.GivrelitheitemItem;
import net.mcreator.lemopemod.block.FleuredegivreBlock;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

@Lemopemodv2ModElements.ModElement.Tag
public class EscargotpolaireEntity extends Lemopemodv2ModElements.ModElement {
	public static EntityType entity = (EntityType.Builder.<CustomEntity>create(CustomEntity::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(CustomEntity::new).size(2.4f, 2.6f))
			.build("escargotpolaire").setRegistryName("escargotpolaire");

	public EscargotpolaireEntity(Lemopemodv2ModElements instance) {
		super(instance, 1053);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EntityAttributesRegisterHandler());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
		elements.items.add(() -> new SpawnEggItem(entity, -13369345, -6684724, new Item.Properties().group(ClanKoboldsItemGroup.tab))
				.setRegistryName("escargotpolaire_spawn_egg"));
	}

	@SubscribeEvent
	public void addFeatureToBiomes(BiomeLoadingEvent event) {
		boolean biomeCriteria = false;
		if (new ResourceLocation("lemopemodv2:froidhiver").equals(event.getName()))
			biomeCriteria = true;
		if (new ResourceLocation("lemopemodv2:givrelame").equals(event.getName()))
			biomeCriteria = true;
		if (new ResourceLocation("lemopemodv2:lacde_cristalfige").equals(event.getName()))
			biomeCriteria = true;
		if (new ResourceLocation("lemopemodv2:valleedu_blizzard").equals(event.getName()))
			biomeCriteria = true;
		if (!biomeCriteria)
			return;
		event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(entity, 6, 1, 2));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		EntitySpawnPlacementRegistry.register(entity, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(entityType, world, reason, pos, random) -> {
					Material m = world.getBlockState(pos.down()).getMaterial();
					return (m == Material.ORGANIC || m == Material.SNOW_BLOCK || m == Material.EARTH) && world.getLightSubtracted(pos, 0) > 8;
				});
	}

	private static class EntityAttributesRegisterHandler {
		@SubscribeEvent
		public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
			AttributeModifierMap.MutableAttribute ammma = MobEntity.func_233666_p_();
			ammma = ammma.createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.2);
			ammma = ammma.createMutableAttribute(Attributes.MAX_HEALTH, 60);
			ammma = ammma.createMutableAttribute(Attributes.ARMOR, 10);
			ammma = ammma.createMutableAttribute(Attributes.ATTACK_DAMAGE, 3);
			ammma = ammma.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1);
			ammma = ammma.createMutableAttribute(Attributes.FOLLOW_RANGE, 16);
			event.put(entity, ammma.create());
		}
	}

	/**
	 * Grosse bete de bat des glaces. Paisible ; s'apprivoise avec la fleur de givre.
	 * Clic droit avec une selle puis un coffre pour l'equiper ; clic droit pour monter, accroupi + clic droit pour ouvrir le coffre.
	 * Sa bave empeche de glisser sur la glace (BaveEscargot). Blesse, il rentre dans sa coquille.
	 */
	public static class CustomEntity extends TameableEntity implements IAnimatable {
		private static final DataParameter<Boolean> SELLE = EntityDataManager.createKey(CustomEntity.class, DataSerializers.BOOLEAN);
		private static final DataParameter<Boolean> COFFRE = EntityDataManager.createKey(CustomEntity.class, DataSerializers.BOOLEAN);
		private static final DataParameter<Boolean> CHAUD = EntityDataManager.createKey(CustomEntity.class, DataSerializers.BOOLEAN);
		private final AnimationFactory factory = new AnimationFactory(this);
		private final Inventory coffre = new Inventory(27);
		private BlockPos dernier = BlockPos.ZERO;

		public CustomEntity(FMLPlayMessages.SpawnEntity packet, World world) {
			this(entity, world);
		}

		public CustomEntity(EntityType<CustomEntity> type, World world) {
			super(type, world);
			this.stepHeight = 1.1F;
			this.experienceValue = 5;
		}

		@Override
		public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
			return net.mcreator.lemopemod.outils.Cadrage.large(this);
		}

		@Override
		protected void registerData() {
			super.registerData();
			this.dataManager.register(SELLE, false);
			this.dataManager.register(COFFRE, false);
			this.dataManager.register(CHAUD, false);
		}

		public boolean aSelle() {
			return this.dataManager.get(SELLE);
		}

		public boolean aCoffre() {
			return this.dataManager.get(COFFRE);
		}

		@Override
		public IPacket<?> createSpawnPacket() {
			return NetworkHooks.getEntitySpawningPacket(this);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(0, new SwimGoal(this));
			this.goalSelector.addGoal(1, new TemptGoal(this, 1.0, Ingredient.fromItems(FleuredegivreBlock.block.asItem()), false));
			this.goalSelector.addGoal(2, new RandomWalkingGoal(this, 0.7) {
				@Override
				public boolean shouldExecute() {
					// equipe, il attend son maitre sur place
					return !aSelle() && !CustomEntity.this.isSneaking() && super.shouldExecute();
				}
			});
			this.goalSelector.addGoal(3, new LookAtGoal(this, PlayerEntity.class, 8.0F));
			this.goalSelector.addGoal(4, new LookRandomlyGoal(this));
		}

		// ------------------------------------------------------------------ apprivoiser, equiper, monter
		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			ItemStack objet = joueur.getHeldItem(main);
			if (objet.getItem() instanceof SpawnEggItem)
				return super.func_230254_b_(joueur, main);
			ActionResultType ok = ActionResultType.func_233537_a_(this.world.isRemote);
			boolean fleur = objet.getItem() == FleuredegivreBlock.block.asItem();
			if (!this.isTamed()) {
				if (!fleur)
					return super.func_230254_b_(joueur, main);
				if (!this.world.isRemote) {
					this.consumeItemFromStack(joueur, objet);
					if (this.rand.nextInt(3) == 0 && !net.minecraftforge.event.ForgeEventFactory.onAnimalTame(this, joueur)) {
						this.setTamedBy(joueur);
						this.world.setEntityState(this, (byte) 7);
					} else
						this.world.setEntityState(this, (byte) 6);
					this.enablePersistence();
				}
				return ok;
			}
			if (!this.isOwner(joueur))
				return ActionResultType.PASS;
			if (fleur && this.getHealth() < this.getMaxHealth()) {
				if (!this.world.isRemote) {
					this.consumeItemFromStack(joueur, objet);
					this.heal(10);
				}
				return ok;
			}
			if (objet.getItem() == Items.SADDLE && !aSelle()) {
				if (!this.world.isRemote) {
					this.consumeItemFromStack(joueur, objet);
					this.dataManager.set(SELLE, true);
					this.playSound(SoundEvents.ENTITY_HORSE_SADDLE, 0.8F, 0.8F);
				}
				return ok;
			}
			if (objet.getItem() == Items.CHEST && !aCoffre()) {
				if (!this.world.isRemote) {
					if (aSelle()) {
						this.consumeItemFromStack(joueur, objet);
						this.dataManager.set(COFFRE, true);
						this.playSound(SoundEvents.ENTITY_DONKEY_CHEST, 0.8F, 0.8F);
					} else
						joueur.sendStatusMessage(new StringTextComponent("Il lui faut d'abord une selle."), true);
				}
				return ok;
			}
			if (joueur.isSecondaryUseActive()) {
				if (!aCoffre())
					return ActionResultType.PASS;
				if (!this.world.isRemote) {
					joueur.openContainer(new SimpleNamedContainerProvider((id, inv, p) -> ChestContainer.createGeneric9X3(id, inv, this.coffre),
							new StringTextComponent("Coffre de l'escargot polaire")));
					this.playSound(SoundEvents.BLOCK_CHEST_OPEN, 0.8F, 1.0F);
				}
				return ok;
			}
			if (aSelle() && !this.isBeingRidden()) {
				if (!this.world.isRemote)
					joueur.startRiding(this);
				return ok;
			}
			return super.func_230254_b_(joueur, main);
		}

		@Nullable
		@Override
		public Entity getControllingPassenger() {
			return this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
		}

		@Override
		public boolean canBeSteered() {
			Entity e = getControllingPassenger();
			return aSelle() && e instanceof PlayerEntity && this.isOwner((LivingEntity) e);
		}

		@Override
		public double getMountedYOffset() {
			return 2.75D;
		}

		@Override
		public void updatePassenger(Entity passager) {
			if (!this.isPassenger(passager))
				return;
			float a = this.renderYawOffset * ((float) Math.PI / 180F);
			passager.setPosition(this.getPosX() - MathHelper.sin(a) * 0.45, this.getPosY() + getMountedYOffset() + passager.getYOffset(),
					this.getPosZ() + MathHelper.cos(a) * 0.45);
		}

		/** Monture lente mais sure : un peu plus lente que la marche, monte les blocs, ne glisse pas. */
		@Override
		public void travel(Vector3d mouvement) {
			if (!this.isAlive() || !this.isBeingRidden() || !this.canBeSteered()) {
				super.travel(mouvement);
				return;
			}
			LivingEntity c = (LivingEntity) this.getControllingPassenger();
			this.rotationYaw = c.rotationYaw;
			this.prevRotationYaw = this.rotationYaw;
			this.rotationPitch = c.rotationPitch * 0.4F;
			this.setRotation(this.rotationYaw, this.rotationPitch);
			this.renderYawOffset = this.rotationYaw;
			this.rotationYawHead = this.rotationYaw;
			if (!this.canPassengerSteer()) {
				this.setMotion(Vector3d.ZERO);
				return;
			}
			float avant = c.moveForward < 0 ? c.moveForward * 0.4F : c.moveForward;
			this.setAIMoveSpeed((float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.5F);
			super.travel(new Vector3d(c.moveStrafing * 0.3F, mouvement.y, avant));
		}

		@Override
		public boolean onLivingFall(float distance, float multiplicateur) {
			return false;
		}

		// ------------------------------------------------------------------ vie
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote)
				return;
			// la bave : seulement quand il change de bloc
			BlockPos sous = new BlockPos(this.getPosX(), this.getPosY() - 0.5, this.getPosZ());
			if (this.isOnGround() && !sous.equals(this.dernier)) {
				this.dernier = sous;
				BaveEscargot.tracer(this.world, sous);
			}
			if (this.ticksExisted % 10 != 0)
				return;
			// pres d'un feu il se rechauffe, et laisse parfois tomber de la givrelithe
			boolean feu = false;
			for (BlockPos p : BlockPos.getAllInBoxMutable(this.getPosition().add(-3, -2, -3), this.getPosition().add(3, 2, 3)))
				if (this.world.getBlockState(p).getBlock() == Blocks.FIRE) {
					feu = true;
					break;
				}
			this.dataManager.set(CHAUD, feu);
			if (feu && this.rand.nextInt(70) == 0)
				this.entityDropItem(new ItemStack(GivrelitheitemItem.block));
			// blesse : il rentre dans sa coquille
			boolean rentre = this.getHealth() < this.getMaxHealth() * 0.3F && !this.isBeingRidden();
			this.setSneaking(rentre);
			if (rentre) {
				this.getNavigator().clearPath();
				this.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 30, 2, false, false));
				this.addPotionEffect(new EffectInstance(Effects.REGENERATION, 60, 0, false, false));
			}
		}

		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			nbt.putBoolean("Selle", aSelle());
			nbt.putBoolean("PorteCoffre", aCoffre());
			NonNullList<ItemStack> l = NonNullList.withSize(27, ItemStack.EMPTY);
			for (int i = 0; i < 27; i++)
				l.set(i, this.coffre.getStackInSlot(i));
			nbt.put("Coffre", ItemStackHelper.saveAllItems(new CompoundNBT(), l));
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			this.dataManager.set(SELLE, nbt.getBoolean("Selle"));
			this.dataManager.set(COFFRE, nbt.getBoolean("PorteCoffre"));
			NonNullList<ItemStack> l = NonNullList.withSize(27, ItemStack.EMPTY);
			ItemStackHelper.loadAllItems(nbt.getCompound("Coffre"), l);
			for (int i = 0; i < 27; i++)
				this.coffre.setInventorySlotContents(i, l.get(i));
		}

		@Override
		protected void dropInventory() {
			super.dropInventory();
			if (aSelle())
				this.entityDropItem(new ItemStack(Items.SADDLE));
			if (aCoffre())
				this.entityDropItem(new ItemStack(Items.CHEST));
			InventoryHelper.dropInventoryItems(this.world, this, this.coffre);
		}

		@Override
		public boolean isBreedingItem(ItemStack stack) {
			return false;
		}

		@Override
		public AgeableEntity func_241840_a(ServerWorld world, AgeableEntity autre) {
			return null;
		}

		@Override
		protected float getSoundPitch() {
			return 0.6F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
		}

		@Override
		public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_SLIME_HURT;
		}

		@Override
		public net.minecraft.util.SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_SLIME_DEATH;
		}

		// ------------------------------------------------------------------ animations
		private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
			String nom;
			if (this.getHealth() <= 0)
				nom = "death";
			else if (this.isSneaking())
				nom = "sneak";
			else if (event.isMoving())
				nom = "walk";
			else
				nom = this.dataManager.get(CHAUD) ? "chaud" : "idle";
			event.getController().setAnimation(new AnimationBuilder().addAnimation(nom,
					nom.equals("death") ? EDefaultLoopTypes.HOLD_ON_LAST_FRAME : EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}

		@Override
		public void registerControllers(AnimationData data) {
			data.addAnimationController(new AnimationController<>(this, "mouvement", 8, this::mouvement));
		}

		@Override
		public AnimationFactory getFactory() {
			return this.factory;
		}
	}
}
