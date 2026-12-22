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
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.CreatureAttribute;

import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.dragon.DragonBossIA;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Le Dragon Squelette (boss). Nouveau modele (Dragon Squelette Royal) et nouveau combat :
 * il vole, pique, se cache dans le ciel, atterrit en ecrasant le sol, attrape le joueur,
 * mord, fouette de la queue et crache son souffle d'ames. Voir dragon/DragonBossIA.
 * Easter egg : nomme-le « Ancien » avec une etiquette pour revoir l'ancien modele.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class DragonsqueletteEntity extends Lemopemodv2ModElements.ModElement {
	public static EntityType entity = (EntityType.Builder.<CustomEntity>create(CustomEntity::new, EntityClassification.MONSTER)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).setCustomClientFactory(CustomEntity::new).immuneToFire()
			.size(8.5f, 6f)).build("dragonsquelette").setRegistryName("dragonsquelette");

	public DragonsqueletteEntity(Lemopemodv2ModElements instance) {
		super(instance, 350);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EntityAttributesRegisterHandler());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
		elements.items.add(() -> new OeufBoss(entity, 0x2a1418, 0xb0281e, new Item.Properties().group(SquelettetabsItemGroup.tab))
				.setRegistryName("dragonsquelette_spawn_egg"));
	}

	/**
	 * Oeuf d'apparition du boss. Le dragon est tres grand (8,5 x 6 blocs) : on le pose toujours au-dessus du sol
	 * et on le fait apparaitre nous-memes, pour que l'oeuf fonctionne meme dans un espace etroit.
	 */
	public static class OeufBoss extends SpawnEggItem {
		public OeufBoss(EntityType<?> type, int c1, int c2, Item.Properties p) {
			super(type, c1, c2, p);
		}

		@Override
		public net.minecraft.util.ActionResultType onItemUse(net.minecraft.item.ItemUseContext ctx) {
			World world = ctx.getWorld();
			if (world.isRemote)
				return net.minecraft.util.ActionResultType.SUCCESS;
			PlayerEntity joueur = ctx.getPlayer();
			net.minecraft.util.math.BlockPos pos = ctx.getPos().offset(ctx.getFace());
			CustomEntity boss = new CustomEntity(entity, world);
			boss.setLocationAndAngles(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, joueur != null ? joueur.rotationYaw + 180 : 0, 0);
			boss.onInitialSpawn((net.minecraft.world.server.ServerWorld) world, world.getDifficultyForLocation(pos),
					net.minecraft.entity.SpawnReason.SPAWN_EGG, null, null);
			if (!world.addEntity(boss)) {
				if (joueur != null)
					joueur.sendStatusMessage(new net.minecraft.util.text.StringTextComponent("§cLe dragon n'a pas pu apparaître ici."), true);
				return net.minecraft.util.ActionResultType.FAIL;
			}
			if (joueur != null && !joueur.abilities.isCreativeMode)
				ctx.getItem().shrink(1);
			return net.minecraft.util.ActionResultType.CONSUME;
		}
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		EntitySpawnPlacementRegistry.register(entity, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				MonsterEntity::canMonsterSpawn);
	}

	private static class EntityAttributesRegisterHandler {
		@SubscribeEvent
		public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
			event.put(entity, attributs().create());
		}
	}

	public static AttributeModifierMap.MutableAttribute attributs() {
		AttributeModifierMap.MutableAttribute a = MobEntity.func_233666_p_();
		a = a.createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.28);
		a = a.createMutableAttribute(Attributes.MAX_HEALTH, 900);
		a = a.createMutableAttribute(Attributes.ARMOR, 10);
		a = a.createMutableAttribute(Attributes.ATTACK_DAMAGE, 20);
		a = a.createMutableAttribute(Attributes.FOLLOW_RANGE, 64);
		a = a.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0);
		return a;
	}

	public static class CustomEntity extends CreatureEntity implements IAnimatable {
		private static final DataParameter<Boolean> VOL = EntityDataManager.createKey(CustomEntity.class, DataSerializers.BOOLEAN);
		private static final DataParameter<Byte> ACTION = EntityDataManager.createKey(CustomEntity.class, DataSerializers.BYTE);
		public static final byte RIEN = 0, MORSURE = 1, QUEUE = 2, SOUFFLE = 3, PIQUE = 4, RUGIT = 5, SAISIT = 6, CORNES = 7, ECRASE = 8;
		private static final String[] ANIMS = {"", "attack", "tail", "breath", "dive", "roar", "grab", "horns", "stomp"};

		private final AnimationFactory factory = new AnimationFactory(this);
		/** Cree dans registerGoals (appele par le constructeur de MobEntity, avant les champs de cette classe). */
		public DragonBossIA ia;
		private byte actionJouee = RIEN;

		public CustomEntity(FMLPlayMessages.SpawnEntity packet, World world) {
			this(entity, world);
		}

		@SuppressWarnings({"unchecked", "rawtypes"})
		public CustomEntity(EntityType type, World world) {
			super(type, world);
			this.experienceValue = 400;
			this.stepHeight = 2.0F;
			setNoAI(false);
			enablePersistence();
		}

		@Override
		public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
			return net.mcreator.lemopemod.outils.Cadrage.large(this);
		}

		@Override
		protected void registerData() {
			super.registerData();
			this.dataManager.register(VOL, false);
			this.dataManager.register(ACTION, RIEN);
		}

		public boolean enVol() {
			return this.dataManager.get(VOL);
		}

		public void setVol(boolean v) {
			this.dataManager.set(VOL, v);
			this.setNoGravity(v);
		}

		public byte getAction() {
			return this.dataManager.get(ACTION);
		}

		public void setAction(byte a) {
			this.dataManager.set(ACTION, a);
		}

		@Override
		public IPacket<?> createSpawnPacket() {
			return NetworkHooks.getEntitySpawningPacket(this);
		}

		@Override
		protected void registerGoals() {
			if (ia == null)
				ia = new DragonBossIA(this);
			this.goalSelector.addGoal(1, ia.but());
			this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
			this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, false, false));
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (!this.world.isRemote)
				ia.tick();
		}

		@Override
		public CreatureAttribute getCreatureAttribute() {
			return CreatureAttribute.UNDEAD;
		}

		@Override
		public boolean canDespawn(double distanceToClosestPlayer) {
			return false;
		}

		@Override
		public boolean onLivingFall(float distance, float damageMultiplier) {
			return false;
		}

		@Override
		public net.minecraft.util.SoundEvent getAmbientSound() {
			return SoundEvents.ENTITY_ENDER_DRAGON_GROWL;
		}

		@Override
		public int getTalkInterval() {
			return 300;
		}

		@Override
		protected float getSoundPitch() {
			return (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 0.8F;
		}

		@Override
		protected float getSoundVolume() {
			return 3.0F;
		}

		@Override
		public boolean isNonBoss() {
			return false;
		}

		private final net.minecraft.world.server.ServerBossInfo bossInfo = new net.minecraft.world.server.ServerBossInfo(this.getDisplayName(),
				net.minecraft.world.BossInfo.Color.PURPLE, net.minecraft.world.BossInfo.Overlay.NOTCHED_10);

		@Override
		public void addTrackingPlayer(net.minecraft.entity.player.ServerPlayerEntity player) {
			super.addTrackingPlayer(player);
			this.bossInfo.addPlayer(player);
		}

		@Override
		public void removeTrackingPlayer(net.minecraft.entity.player.ServerPlayerEntity player) {
			super.removeTrackingPlayer(player);
			this.bossInfo.removePlayer(player);
		}

		@Override
		public void updateAITasks() {
			super.updateAITasks();
			this.bossInfo.setPercent(this.getHealth() / this.getMaxHealth());
		}

		@Override
		public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_ENDER_DRAGON_HURT;
		}

		@Override
		public net.minecraft.util.SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_ENDER_DRAGON_DEATH;
		}

		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			if (source == DamageSource.FALL || source == DamageSource.DROWN || source == DamageSource.LIGHTNING_BOLT || source.isExplosion()
					|| source == DamageSource.ANVIL || source == DamageSource.DRAGON_BREATH || source == DamageSource.WITHER
					|| source == DamageSource.IN_WALL || source == DamageSource.CRAMMING || source.getDamageType().equals("witherSkull"))
				return false;
			if (!this.world.isRemote && ia != null)
				amount *= ia.multiplicateurDegats(); // assomme contre un mur : il prend plus cher
			boolean r = super.attackEntityFrom(source, amount);
			if (r && !this.world.isRemote)
				ia.blesse(amount);
			return r;
		}

		/** La mort dure 3 secondes pour laisser jouer l'animation d'effondrement. */
		@Override
		protected void onDeathUpdate() {
			if (this.deathTime == 0 && !this.world.isRemote) {
				ia.lacher();
				setVol(false);
			}
			++this.deathTime;
			if (this.deathTime == 60) {
				this.remove();
				for (int i = 0; i < 40; ++i)
					this.world.addParticle(ParticleTypes.SOUL, this.getPosXRandom(2.0D), this.getPosYRandom(), this.getPosZRandom(2.0D), 0, 0.05, 0);
			}
		}

		// ------------------------------------------------------------ animations
		private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
			if (this.dead || this.getHealth() <= 0) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
				return PlayState.CONTINUE;
			}
			if (enVol()) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation("fly", EDefaultLoopTypes.LOOP));
				return PlayState.CONTINUE;
			}
			if (event.isMoving()) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation("walk", EDefaultLoopTypes.LOOP));
				return PlayState.CONTINUE;
			}
			event.getController().setAnimation(new AnimationBuilder().addAnimation("idle", EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}

		private <E extends IAnimatable> PlayState actionAnim(AnimationEvent<E> event) {
			byte a = getAction();
			if (this.dead || a == RIEN || a >= ANIMS.length) {
				this.actionJouee = RIEN;
				event.getController().markNeedsReload();
				return PlayState.STOP;
			}
			if (a != this.actionJouee) {
				this.actionJouee = a;
				event.getController().markNeedsReload();
			}
			boolean boucle = a == PIQUE || a == SAISIT || a == CORNES;
			event.getController().setAnimation(new AnimationBuilder().addAnimation(ANIMS[a], boucle ? EDefaultLoopTypes.LOOP : EDefaultLoopTypes.PLAY_ONCE));
			return PlayState.CONTINUE;
		}

		@Override
		public void registerControllers(AnimationData data) {
			data.addAnimationController(new AnimationController<>(this, "movement", 6, this::mouvement));
			data.addAnimationController(new AnimationController<>(this, "action", 3, this::actionAnim));
		}

		@Override
		public AnimationFactory getFactory() {
			return this.factory;
		}
	}
}
