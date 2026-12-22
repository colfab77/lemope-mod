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

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.pathfinding.FlyingPathNavigator;
import net.minecraft.network.IPacket;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.fish.TropicalFishEntity;
import net.minecraft.entity.passive.fish.SalmonEntity;
import net.minecraft.entity.passive.fish.CodEntity;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.RandomWalkingGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.controller.FlyingMovementController;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.nord.ActionAnimee;
import net.mcreator.lemopemod.itemgroup.ClanKoboldsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.Random;

@Lemopemodv2ModElements.ModElement.Tag
public class PolarpuffleEntity extends Lemopemodv2ModElements.ModElement {
	public static EntityType entity = (EntityType.Builder.<CustomEntity>create(CustomEntity::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(CustomEntity::new).size(1.6f, 3.4f))
			.build("polarpuffle").setRegistryName("polarpuffle");

	public PolarpuffleEntity(Lemopemodv2ModElements instance) {
		super(instance, 172);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EntityAttributesRegisterHandler());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
		elements.items.add(() -> new SpawnEggItem(entity, -10027009, -1, new Item.Properties().group(ClanKoboldsItemGroup.tab))
				.setRegistryName("polarpuffle_spawn_egg"));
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
		if (new ResourceLocation("lemopemodv2:montblizard").equals(event.getName()))
			biomeCriteria = true;
		if (new ResourceLocation("lemopemodv2:valleedu_blizzard").equals(event.getName()))
			biomeCriteria = true;
		if (!biomeCriteria)
			return;
		event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(entity, 5, 1, 3));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		EntitySpawnPlacementRegistry.register(entity, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				(entityType, world, reason, pos,
						random) -> ((world.getBlockState(pos.down()).getMaterial() == Material.ORGANIC
								|| world.getBlockState(pos.down()).getMaterial() == Material.SNOW_BLOCK) && world.getLightSubtracted(pos, 0) > 8));
	}

	private static class EntityAttributesRegisterHandler {
		@SubscribeEvent
		public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
			AttributeModifierMap.MutableAttribute ammma = MobEntity.func_233666_p_();
			ammma = ammma.createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.25);
			ammma = ammma.createMutableAttribute(Attributes.MAX_HEALTH, 40);
			ammma = ammma.createMutableAttribute(Attributes.ARMOR, 3);
			ammma = ammma.createMutableAttribute(Attributes.ATTACK_DAMAGE, 6);
			ammma = ammma.createMutableAttribute(Attributes.FOLLOW_RANGE, 16);
			ammma = ammma.createMutableAttribute(Attributes.FLYING_SPEED, 0.6);
			event.put(entity, ammma.create());
		}
	}

	/**
	 * Le grand pelican des glaces : il alterne vol et repos au sol, dort la nuit, chasse les poissons.
	 * On peut lui donner du poisson : il rend parfois ce qu'il gardait dans sa poche.
	 */
	public static class CustomEntity extends CreatureEntity implements IAnimatable {
		private static final byte COUP = 70, MANGE_SOL = 71, MANGE_AIR = 72;
		private final AnimationFactory factory = new AnimationFactory(this);
		private final ActionAnimee action = new ActionAnimee();

		public CustomEntity(FMLPlayMessages.SpawnEntity packet, World world) {
			this(entity, world);
		}

		public CustomEntity(EntityType<CustomEntity> type, World world) {
			super(type, world);
			this.experienceValue = 5;
			this.jumpMovementFactor = 0.035F;
			this.moveController = new FlyingMovementController(this, 10, true);
			this.navigator = new FlyingPathNavigator(this, this.world);
		}

		@Override
		public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
			return net.mcreator.lemopemod.outils.Cadrage.large(this);
		}

		@Override
		public IPacket<?> createSpawnPacket() {
			return NetworkHooks.getEntitySpawningPacket(this);
		}

		private boolean nuit() {
			long t = this.world.getDayTime() % 24000L;
			return t > 13000 && t < 23000;
		}

		/** Environ 45 secondes en l'air, puis 45 secondes au sol ; toute la nuit au sol. */
		private boolean repos() {
			return nuit() || (this.ticksExisted + this.getEntityId() * 97) / 900 % 2 == 0;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(1, new net.mcreator.lemopemod.outils.MeleeSur(this, 1.2, false) {
				@Override
				protected double getAttackReachSqr(LivingEntity cible) {
					return 9.0 + cible.getWidth() * cible.getWidth();
				}
			});
			this.goalSelector.addGoal(2, new TemptGoal(this, 1, Ingredient.fromItems(Items.COD, Items.SALMON, Items.TROPICAL_FISH), false));
			// au sol : petites marches
			this.goalSelector.addGoal(3, new RandomWalkingGoal(this, 0.7) {
				@Override
				public boolean shouldExecute() {
					return repos() && !nuit() && CustomEntity.this.isOnGround() && super.shouldExecute();
				}
			});
			// en vol : grands trajets
			this.goalSelector.addGoal(4, new RandomWalkingGoal(this, 1.0, 10) {
				@Override
				public boolean shouldExecute() {
					return !repos() && super.shouldExecute();
				}

				@Override
				protected Vector3d getPosition() {
					Random r = CustomEntity.this.getRNG();
					double x = CustomEntity.this.getPosX() + (r.nextFloat() * 2 - 1) * 20;
					double z = CustomEntity.this.getPosZ() + (r.nextFloat() * 2 - 1) * 20;
					int sol = CustomEntity.this.world.getHeight(Heightmap.Type.MOTION_BLOCKING, (int) x, (int) z);
					return new Vector3d(x, sol + 4 + r.nextFloat() * 9, z);
				}
			});
			this.goalSelector.addGoal(5, new LookRandomlyGoal(this) {
				@Override
				public boolean shouldExecute() {
					return !nuit() && super.shouldExecute();
				}
			});
			this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
			this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, SalmonEntity.class, false, false));
			this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, CodEntity.class, false, false));
			this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, TropicalFishEntity.class, false, false));
		}

		@Override
		public void livingTick() {
			super.livingTick();
			this.setNoGravity(true);
			if (this.world.isRemote)
				return;
			this.setSneaking(nuit() && this.isOnGround() && this.getAttackTarget() == null);
			if (this.getAttackTarget() == null && repos()) {
				Vector3d m = this.getMotion();
				if (nuit())
					this.getNavigator().clearPath();
				if (this.isInWater())
					this.setMotion(m.x * 0.8, 0.04, m.z * 0.8); // il flotte
				else if (this.isOnGround())
					this.setMotion(m.x, -0.08, m.z);
				else if (this.getNavigator().noPath())
					this.setMotion(m.x * 0.9, -0.14, m.z * 0.9); // il se pose en planant
			}
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			this.world.setEntityState(this, COUP);
			return super.attackEntityAsMob(cible);
		}

		/** Une proie avalee : il remonte d'un coup d'aile. */
		@Override
		public void awardKillScore(Entity tue, int score, DamageSource source) {
			super.awardKillScore(tue, score, source);
			this.setMotion(0, 0.5, 0);
		}

		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			ItemStack objet = joueur.getHeldItem(main);
			if (objet.getItem() != Items.SALMON && objet.getItem() != Items.COD && objet.getItem() != Items.TROPICAL_FISH)
				return super.func_230254_b_(joueur, main);
			if (!this.world.isRemote) {
				if (!joueur.abilities.isCreativeMode)
					objet.shrink(1);
				this.heal(6);
				this.world.setEntityState(this, this.isOnGround() ? MANGE_SOL : MANGE_AIR);
				this.playSound(net.minecraft.util.SoundEvents.ENTITY_GENERIC_EAT, 1F, 0.8F);
				int r = this.rand.nextInt(100);
				if (r < 10)
					this.entityDropItem(new ItemStack(Items.IRON_INGOT, 1 + this.rand.nextInt(3)));
				else if (r < 17)
					this.entityDropItem(new ItemStack(net.mcreator.lemopemod.item.ElexirederesurectionItem.block));
			}
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}

		@Override
		public net.minecraft.util.SoundEvent getAmbientSound() {
			return this.isSneaking() ? null : net.minecraft.util.SoundEvents.ENTITY_PARROT_AMBIENT;
		}

		@Override
		protected float getSoundPitch() {
			return 0.45F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.08F;
		}

		@Override
		public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
			return net.minecraft.util.SoundEvents.ENTITY_PARROT_HURT;
		}

		@Override
		public net.minecraft.util.SoundEvent getDeathSound() {
			return net.minecraft.util.SoundEvents.ENTITY_PARROT_DEATH;
		}

		@Override
		public boolean onLivingFall(float l, float d) {
			return false;
		}

		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			return source != DamageSource.FALL && source != DamageSource.DROWN && super.attackEntityFrom(source, amount);
		}

		@Override
		protected void updateFallState(double y, boolean onGroundIn, BlockState state, BlockPos pos) {
		}

		@Override
		public void handleStatusUpdate(byte id) {
			if (id == COUP)
				this.action.lancer("attack", 14, this.ticksExisted);
			else if (id == MANGE_SOL || id == MANGE_AIR)
				this.action.lancer(id == MANGE_SOL ? "mange_sol" : "mange_air", 32, this.ticksExisted);
			else
				super.handleStatusUpdate(id);
		}

		private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
			String nom;
			if (this.getHealth() <= 0)
				nom = "death";
			else if (this.isInWater())
				nom = "swim";
			else if (!this.isOnGround())
				nom = "vol";
			else if (this.isSneaking())
				nom = "sneak";
			else
				nom = event.isMoving() ? "walk" : "idle";
			event.getController().setAnimation(new AnimationBuilder().addAnimation(nom,
					nom.equals("death") ? EDefaultLoopTypes.HOLD_ON_LAST_FRAME : EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}

		private <E extends IAnimatable> PlayState action(AnimationEvent<E> event) {
			return this.action.jouer(event, this.ticksExisted);
		}

		@Override
		public void registerControllers(AnimationData data) {
			data.addAnimationController(new AnimationController<>(this, "mouvement", 6, this::mouvement));
			data.addAnimationController(new AnimationController<>(this, "action", 2, this::action));
		}

		@Override
		public AnimationFactory getFactory() {
			return this.factory;
		}
	}
}
