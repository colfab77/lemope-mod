package net.mcreator.lemopemod.entity;

import net.minecraftforge.fml.network.FMLPlayMessages;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.network.IPacket;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.RandomWalkingGoal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.DamageSource;

import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;

import java.util.EnumSet;
import java.util.List;

/**
 * Velociraptor squelette : petit chasseur rapide qui accompagne le T-Rex. Chacun a un role (facon fantomes de Pac-Man) :
 * coupe-route (vise devant toi), flanqueur (arrive par le cote) et harceleur (mord puis recule).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class RaptorsquelettiqueEntity extends Lemopemodv2ModElements.ModElement {
	public static EntityType entity = (EntityType.Builder.<CustomEntity>create(CustomEntity::new, EntityClassification.MONSTER)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(CustomEntity::new).immuneToFire()
			.size(1.1f, 1.6f)).build("raptorsquelettique").setRegistryName("raptorsquelettique");

	public RaptorsquelettiqueEntity(Lemopemodv2ModElements instance) {
		super(instance, 9302);
		FMLJavaModLoadingContext.get().getModEventBus().register(new RaptorsquelettiqueGeckolibEntity());
		FMLJavaModLoadingContext.get().getModEventBus().register(new EntityAttributesRegisterHandler());
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
		elements.items.add(() -> new SpawnEggItem(entity, 0x8c8c80, 0x7a1010, new Item.Properties().group(SquelettetabsItemGroup.tab))
				.setRegistryName("raptorsquelettique_spawn_egg"));
	}

	private static class EntityAttributesRegisterHandler {
		@SubscribeEvent
		public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
			AttributeModifierMap.MutableAttribute a = MobEntity.func_233666_p_();
			a = a.createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.5);
			a = a.createMutableAttribute(Attributes.MAX_HEALTH, 70);
			a = a.createMutableAttribute(Attributes.ARMOR, 4);
			a = a.createMutableAttribute(Attributes.ATTACK_DAMAGE, 1.5);
			a = a.createMutableAttribute(Attributes.FOLLOW_RANGE, 40);
			event.put(entity, a.create());
		}
	}

	/** Appelee par le T-Rex : fait venir quelques raptors autour de lui, deja tournes vers sa proie. */
	public static void appeler(MobEntity trex, LivingEntity proie, int nombre) {
		if (!(trex.world instanceof net.minecraft.world.server.ServerWorld))
			return;
		net.minecraft.world.server.ServerWorld sw = (net.minecraft.world.server.ServerWorld) trex.world;
		for (int i = 0; i < nombre; i++) {
			CustomEntity r = new CustomEntity(entity, sw);
			double a = Math.PI * 2 * i / nombre + sw.rand.nextDouble();
			r.setLocationAndAngles(trex.getPosX() + Math.cos(a) * 4, trex.getPosY(), trex.getPosZ() + Math.sin(a) * 4, sw.rand.nextFloat() * 360, 0);
			r.setRole(i % 3);
			r.setAttackTarget(proie);
			sw.addEntity(r);
		}
	}

	public static class CustomEntity extends CreatureEntity implements IAnimatable {
		private final AnimationFactory factory = new AnimationFactory(this);
		private int role;

		public CustomEntity(FMLPlayMessages.SpawnEntity packet, World world) {
			this(entity, world);
		}

		public CustomEntity(EntityType<CustomEntity> type, World world) {
			super(type, world);
			this.experienceValue = 20;
			this.stepHeight = 1.1F;
			enablePersistence();
		}

		@Override
		public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
			return net.mcreator.lemopemod.outils.Cadrage.large(this);
		}

		public void setRole(int r) {
			this.role = r % 3;
		}

		@Override
		public IPacket<?> createSpawnPacket() {
			return NetworkHooks.getEntitySpawningPacket(this);
		}

		@Override
		protected void registerGoals() {
			this.goalSelector.addGoal(1, new SwimGoal(this));
			this.goalSelector.addGoal(2, new RoleGoal(this));
			this.goalSelector.addGoal(3, new RandomWalkingGoal(this, 1.0));
			this.goalSelector.addGoal(4, new LookRandomlyGoal(this));
			this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, false, false));
		}

		@Override
		public void livingTick() {
			super.livingTick();
			this.updateArmSwingProgress();
			LivingEntity c = getAttackTarget();
			// jamais contre un T-Rex ni un autre raptor
			if (c != null && (c instanceof CustomEntity || c instanceof TrexsquelettiqueEntity.CustomEntity))
				setAttackTarget(null);
		}

		@Override
		public CreatureAttribute getCreatureAttribute() {
			return CreatureAttribute.UNDEAD;
		}

		@Override
		public boolean canDespawn(double d) {
			return false;
		}

		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			if (source == DamageSource.FALL || source.isExplosion() || source == DamageSource.DROWN)
				return false;
			return super.attackEntityFrom(source, amount);
		}

		@Override
		public SoundEvent getAmbientSound() {
			return net.minecraft.util.SoundEvents.ENTITY_SKELETON_AMBIENT;
		}

		@Override
		public SoundEvent getHurtSound(DamageSource ds) {
			return net.minecraft.util.SoundEvents.ENTITY_SKELETON_HURT;
		}

		@Override
		public SoundEvent getDeathSound() {
			return net.minecraft.util.SoundEvents.ENTITY_SKELETON_DEATH;
		}

		@Override
		protected void onDeathUpdate() {
			++this.deathTime;
			if (this.deathTime >= 40)
				this.remove();
		}

		private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
			if (this.dead || this.getHealth() <= 0) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
				return PlayState.CONTINUE;
			}
			if (event.isMoving()) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation("walk", EDefaultLoopTypes.LOOP));
				return PlayState.CONTINUE;
			}
			event.getController().setAnimation(new AnimationBuilder().addAnimation("idle", EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}

		private boolean frappe;
		private long debutFrappe;

		private <E extends IAnimatable> PlayState attaque(AnimationEvent<E> event) {
			if (this.dead)
				return PlayState.STOP;
			if (getSwingProgress(event.getPartialTick()) > 0f && !this.frappe) {
				this.frappe = true;
				this.debutFrappe = world.getGameTime();
				event.getController().markNeedsReload();
				event.getController().setAnimation(new AnimationBuilder().addAnimation("attack", EDefaultLoopTypes.PLAY_ONCE));
			}
			if (this.frappe && this.debutFrappe + 20L <= world.getGameTime())
				this.frappe = false;
			return this.frappe ? PlayState.CONTINUE : PlayState.STOP;
		}

		@Override
		public void registerControllers(AnimationData data) {
			data.addAnimationController(new AnimationController<>(this, "movement", 4, this::mouvement));
			data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 2, this::attaque));
		}

		@Override
		public AnimationFactory getFactory() {
			return this.factory;
		}

		@Override
		public void writeAdditional(net.minecraft.nbt.CompoundNBT n) {
			super.writeAdditional(n);
			n.putInt("RoleRaptor", role);
		}

		@Override
		public void readAdditional(net.minecraft.nbt.CompoundNBT n) {
			super.readAdditional(n);
			role = n.getInt("RoleRaptor");
		}
	}

	/** Comportement par role : 0 coupe-route, 1 flanqueur, 2 harceleur. */
	static class RoleGoal extends Goal {
		private final CustomEntity r;
		private int cycle, repos;

		RoleGoal(CustomEntity r) {
			this.r = r;
			setMutexFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			LivingEntity c = r.getAttackTarget();
			return c != null && c.isAlive();
		}

		private void aller(double x, double y, double z, double vitesse) {
			r.getNavigator().tryMoveToXYZ(x, y, z, vitesse);
		}

		@Override
		public void tick() {
			LivingEntity c = r.getAttackTarget();
			if (c == null)
				return;
			cycle++;
			if (repos > 0)
				repos--;
			double dist = r.getDistance(c);
			r.getLookController().setLookPositionWithEntity(c, 30, 30);
			// un cycle de 200 ticks : il juge a distance (0-110), previent les autres (110), puis s'engage (110-160), puis se retire
			int phase = (cycle + r.getEntityId() * 37) % 200;
			if (phase == 110) {
				r.playSound(net.minecraft.util.SoundEvents.ENTITY_SKELETON_AMBIENT, 1.2F, 1.4F);
				for (CustomEntity autre : r.world.getEntitiesWithinAABB(CustomEntity.class, r.getBoundingBox().grow(20)))
					if (autre != r && autre.getAttackTarget() == null)
						autre.setAttackTarget(c);
			}
			boolean engage = phase >= 110 && phase < 150;
			if (engage && dist < 2.3 && repos == 0) {
				r.swingArm(net.minecraft.util.Hand.MAIN_HAND);
				if (r.attackEntityAsMob(c))
					c.addPotionEffect(new net.minecraft.potion.EffectInstance(net.minecraft.potion.Effects.SLOWNESS, 50, 1));
				repos = 25;
			}
			if (!engage) {
				// avant-garde : il se poste devant le joueur, entre lui et le T-Rex, a 10-13 blocs, et recule s'il approche
				double dx = r.getPosX() - c.getPosX(), dz = r.getPosZ() - c.getPosZ();
				double n = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
				double ideal = 11 + r.role * 1.5;
				double ax = dx / n, az = dz / n;
				double cote = r.role == 1 ? 1 : r.role == 2 ? -1 : 0;
				double tx = c.getPosX() + ax * ideal - az * cote * 4;
				double tz = c.getPosZ() + az * ideal + ax * cote * 4;
				Vector3d v = c.getMotion();
				if (r.role == 0) { // le coupe-route anticipe : il se place loin devant ta course
					tx = c.getPosX() + v.x * 40 + ax * 3;
					tz = c.getPosZ() + v.z * 40 + az * 3;
				}
				if (n < ideal - 3 || n > ideal + 2 || r.role == 0)
					aller(tx, c.getPosY(), tz, 1.5);
				return;
			}
			aller(c.getPosX(), c.getPosY(), c.getPosZ(), 1.6);
		}
	}
}
