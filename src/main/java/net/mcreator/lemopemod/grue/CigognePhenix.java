package net.mcreator.lemopemod.grue;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Items;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.itemgroup.GruesLumiereItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * La cigogne-phenix d'or : geante paisible (environ 80 blocs d'envergure) qui portera un jour le palais des grues.
 * Pour l'instant : la creature seule, par son oeuf. Elle tourne haut dans le ciel, descend vers un joueur qui tient
 * de la poudre lumineuse, et le prend sur son dos.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class CigognePhenix extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<Cigogne> cigogne = construire();

	private static EntityType<Cigogne> construire() {
		EntityType<Cigogne> t = EntityType.Builder.<Cigogne>create(Cigogne::new, EntityClassification.CREATURE).setShouldReceiveVelocityUpdates(true)
				.setTrackingRange(64).setUpdateInterval(1).immuneToFire().size(7.0F, 5.6F).build("cigogne_phenix");
		t.setRegistryName("cigogne_phenix");
		return t;
	}

	public CigognePhenix(Lemopemodv2ModElements instance) {
		super(instance, 9391);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> cigogne);
		elements.items.add(() -> new SpawnEggItem(cigogne, 0xF8F0DE, 0xE0702A, new Item.Properties().group(GruesLumiereItemGroup.tab))
				.setRegistryName("cigogne_phenix_spawn_egg"));
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(cigogne, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3)
					.createMutableAttribute(Attributes.MAX_HEALTH, 800).createMutableAttribute(Attributes.ARMOR, 15)
					.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1).create());
		}
	}

	public static class Cigogne extends CreatureEntity implements IAnimatable {
		private static final double ALTITUDE = 45, RAYON = 70, VITESSE = 0.45;
		private final AnimationFactory factory = new AnimationFactory(this);
		private BlockPos centre;
		private PlayerEntity appel;

		public Cigogne(EntityType<? extends CreatureEntity> type, World world) {
			super(type, world);
			this.noClip = true;
			this.setNoGravity(true);
			this.enablePersistence();
		}

		@Override
		public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
			return net.mcreator.lemopemod.outils.Cadrage.large(this);
		}

		@Override
		public IPacket<?> createSpawnPacket() {
			return NetworkHooks.getEntitySpawningPacket(this);
		}

		@Override
		public void livingTick() {
			this.noClip = true;
			this.setNoGravity(true);
			if (!this.world.isRemote && this.isAlive())
				voler();
			super.livingTick();
		}

		/** Choisit un cap et une altitude, puis tourne doucement : une bete de cette taille ne vire pas d'un coup. */
		private void voler() {
			if (this.centre == null)
				this.centre = this.getPosition();
			if (this.ticksExisted % 20 == 0)
				this.appel = this.isBeingRidden() ? null
						: this.world.getClosestPlayer(this.getPosX(), this.getPosY(), this.getPosZ(), 120,
								e -> e instanceof PlayerEntity && !e.isSpectator() && (((PlayerEntity) e).getHeldItemMainhand().getItem() == Items.GLOWSTONE_DUST
										|| ((PlayerEntity) e).getHeldItemOffhand().getItem() == Items.GLOWSTONE_DUST));
			Entity pilote = this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
			double cap, vy, vitesse = VITESSE;
			int sol = this.world.getHeight(Heightmap.Type.MOTION_BLOCKING, MathHelper.floor(this.getPosX()), MathHelper.floor(this.getPosZ()));
			if (pilote instanceof PlayerEntity && ((LivingEntity) pilote).moveForward > 0) {
				// le passager la guide du regard en avancant
				cap = pilote.rotationYaw;
				vy = -Math.sin(Math.toRadians(pilote.rotationPitch)) * 0.5;
				if (this.getPosY() < sol + 6)
					vy = Math.max(vy, 0.1);
				if (this.getPosY() > 230)
					vy = Math.min(vy, 0);
				vitesse = 0.8;
				this.centre = this.getPosition();
			} else if (this.appel != null && this.appel.isAlive()) {
				double dx = this.appel.getPosX() - this.getPosX(), dz = this.appel.getPosZ() - this.getPosZ();
				double d = Math.sqrt(dx * dx + dz * dz);
				cap = d > 6 ? Math.toDegrees(Math.atan2(-dx, dz)) : this.rotationYaw;
				vitesse = MathHelper.clamp((d - 6) * 0.03, 0, 0.7);
				vy = MathHelper.clamp((this.appel.getPosY() + 0.5 - this.getPosY()) * 0.03, -0.5, 0.4);
			} else {
				double dx = this.getPosX() - (this.centre.getX() + 0.5), dz = this.getPosZ() - (this.centre.getZ() + 0.5);
				double d = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
				double ecart = MathHelper.clamp((d - RAYON) / RAYON, -1, 1);
				// tangente au cercle, corrigee vers le bon rayon
				double tx = -dz / d - dx / d * ecart, tz = dx / d - dz / d * ecart;
				cap = Math.toDegrees(Math.atan2(-tx, tz));
				vy = MathHelper.clamp((Math.min(sol + ALTITUDE, 220) - this.getPosY()) * 0.01, -0.25, 0.25);
			}
			this.rotationYaw = this.rotationYaw + MathHelper.clamp(MathHelper.wrapDegrees((float) cap - this.rotationYaw), -1.6F, 1.6F);
			this.renderYawOffset = this.rotationYaw;
			this.rotationYawHead = this.rotationYaw;
			double a = Math.toRadians(this.rotationYaw);
			Vector3d m = this.getMotion();
			this.setMotion(m.x * 0.9 - Math.sin(a) * vitesse * 0.1, m.y * 0.9 + vy * 0.1, m.z * 0.9 + Math.cos(a) * vitesse * 0.1);
		}

		@Override
		public void travel(Vector3d mouvement) {
			if (!this.world.isRemote)
				this.move(MoverType.SELF, this.getMotion());
		}

		// ------------------------------------------------------------------ passagers (jusqu'a 4 sur le dos)
		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			if (joueur.isSecondaryUseActive() || this.getPassengers().size() >= 4 || joueur.getHeldItem(main).getItem() instanceof SpawnEggItem)
				return super.func_230254_b_(joueur, main);
			if (!this.world.isRemote)
				joueur.startRiding(this);
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}

		@Override
		protected boolean canFitPassenger(Entity p) {
			return this.getPassengers().size() < 4;
		}

		@Override
		public void updatePassenger(Entity p) {
			int i = this.getPassengers().indexOf(p);
			if (i < 0)
				return;
			double cote = i == 0 ? 0 : i == 1 ? -1.4 : i == 2 ? 1.4 : 0, avant = i == 0 ? 1.6 : i == 3 ? -2.2 : -0.4;
			double a = Math.toRadians(this.renderYawOffset);
			p.setPosition(this.getPosX() - Math.sin(a) * avant + Math.cos(a) * cote, this.getPosY() + 5.7 + p.getYOffset(),
					this.getPosZ() + Math.cos(a) * avant + Math.sin(a) * cote);
		}

		/** Qui saute de son dos descend en plume. */
		@Override
		protected void removePassenger(Entity p) {
			super.removePassenger(p);
			if (!this.world.isRemote && p instanceof LivingEntity)
				((LivingEntity) p).addPotionEffect(new EffectInstance(Effects.SLOW_FALLING, 900, 0, false, false));
		}

		// ------------------------------------------------------------------ divers
		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			if (this.centre != null)
				nbt.putLong("Centre", this.centre.toLong());
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			if (nbt.contains("Centre"))
				this.centre = BlockPos.fromLong(nbt.getLong("Centre"));
		}

		@Override
		public boolean canDespawn(double distance) {
			return false;
		}

		@Override
		public boolean canBePushed() {
			return false;
		}

		@Override
		protected void collideWithNearbyEntities() {
		}

		@Override
		public boolean onLivingFall(float distance, float multiplicateur) {
			return false;
		}

		@Override
		protected void updateFallState(double y, boolean sol, BlockState state, BlockPos pos) {
		}

		/** Le vol traverse parfois une colline : elle n'y etouffe pas. */
		@Override
		public boolean isInvulnerableTo(DamageSource source) {
			return source == DamageSource.IN_WALL || source == DamageSource.DROWN || super.isInvulnerableTo(source);
		}

		@Override
		public boolean isInRangeToRenderDist(double d) {
			return d < 400 * 400;
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return SoundEvents.ENTITY_PHANTOM_AMBIENT;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_PARROT_HURT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_PHANTOM_DEATH;
		}

		@Override
		protected float getSoundPitch() {
			return 0.5F;
		}

		@Override
		protected float getSoundVolume() {
			return 4.0F;
		}

		@Override
		public int getTalkInterval() {
			return 400;
		}

		private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
			double dx = this.getPosX() - this.prevPosX, dz = this.getPosZ() - this.prevPosZ;
			String nom = this.getHealth() <= 0 ? "death" : dx * dx + dz * dz < 0.02 ? "surplace" : "vol";
			event.getController().setAnimation(new AnimationBuilder().addAnimation(nom,
					nom.equals("death") ? EDefaultLoopTypes.HOLD_ON_LAST_FRAME : EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}

		@Override
		public void registerControllers(AnimationData data) {
			data.addAnimationController(new AnimationController<>(this, "mouvement", 20, this::mouvement));
		}

		@Override
		public AnimationFactory getFactory() {
			return this.factory;
		}
	}
}
