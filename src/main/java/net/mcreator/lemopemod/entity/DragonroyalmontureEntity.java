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
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.OwnerHurtTargetGoal;
import net.minecraft.entity.ai.goal.OwnerHurtByTargetGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.Pose;

import net.mcreator.lemopemod.dragon.DragonTouches;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Dragon Squelette Royal apprivoise : ton propre dragon, a la maniere d'Ice and Fire.
 * Il nait d'un oeuf, grandit, se nourrit d'os, se selle, se chevauche et vole.
 * Il ne disparait jamais. Ce n'est PAS le boss (autre entite).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class DragonroyalmontureEntity extends Lemopemodv2ModElements.ModElement {
	public static EntityType entity = (EntityType.Builder.<Monture>create(Monture::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).setCustomClientFactory(Monture::new).immuneToFire()
			.size(3.4f, 2.4f)).build("dragonroyalmonture").setRegistryName("dragonroyalmonture");

	/** Ages en ticks (20 ticks = 1 seconde). */
	public static final int ADULTE = 288000; // 4 heures de jeu (ou moins en le nourrissant)
	public static final int MONTABLE = ADULTE * 2 / 5;

	public DragonroyalmontureEntity(Lemopemodv2ModElements instance) {
		super(instance, 1141);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EntityAttributesRegisterHandler());
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
	}

	private static class EntityAttributesRegisterHandler {
		@SubscribeEvent
		public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
			AttributeModifierMap.MutableAttribute a = MobEntity.func_233666_p_();
			a = a.createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3);
			a = a.createMutableAttribute(Attributes.MAX_HEALTH, 250);
			a = a.createMutableAttribute(Attributes.ARMOR, 8);
			a = a.createMutableAttribute(Attributes.ATTACK_DAMAGE, 10);
			a = a.createMutableAttribute(Attributes.FOLLOW_RANGE, 32);
			a = a.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.8);
			event.put(entity, a.create());
		}
	}

	public static class Monture extends TameableEntity implements IAnimatable {
		private static final DataParameter<Integer> AGE = EntityDataManager.createKey(Monture.class, DataSerializers.VARINT);
		private static final DataParameter<Boolean> SELLE = EntityDataManager.createKey(Monture.class, DataSerializers.BOOLEAN);
		private static final DataParameter<Byte> MODE = EntityDataManager.createKey(Monture.class, DataSerializers.BYTE);
		private static final DataParameter<Byte> COMBAT = EntityDataManager.createKey(Monture.class, DataSerializers.BYTE);
		/** En vol (synchronise pour l'animation) : sinon il marche, meme monte. */
		private static final DataParameter<Boolean> VOLE = EntityDataManager.createKey(Monture.class, DataSerializers.BOOLEAN);
		/** Deplacement. */
		public static final byte SUIVRE = 0, SUIVRE_VOL = 1, RESTER = 2, LIBRE = 3;
		private static final String[] NOMS_MODE = {"te suit au sol", "te suit en volant", "reste immobile ici", "se promène librement"};
		/** Combat. */
		public static final byte PASSIF = 0, DEFENSE = 1, MONSTRES = 2, AGRESSIF = 3;
		private static final String[] NOMS_COMBAT = {"reste passif", "attaque ta cible et te défend", "attaque les monstres agressifs",
				"attaque tout ce qui bouge (sauf toi)"};
		private static final byte SOUFFLE = 70;

		private final AnimationFactory factory = new AnimationFactory(this);
		private int souffleAnim;
		private int souffleReste;
		private int recharge;
		private boolean frappe;
		private long debutFrappe;

		public Monture(FMLPlayMessages.SpawnEntity packet, World world) {
			this(entity, world);
		}

		@SuppressWarnings({"unchecked", "rawtypes"})
		public Monture(EntityType type, World world) {
			super(type, world);
			this.stepHeight = 1.6F;
			this.experienceValue = 0;
			enablePersistence();
		}

		@Override
		public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
			return net.mcreator.lemopemod.outils.Cadrage.large(this);
		}

		@Override
		protected void registerData() {
			super.registerData();
			this.dataManager.register(AGE, 0);
			this.dataManager.register(SELLE, false);
			this.dataManager.register(MODE, SUIVRE);
			this.dataManager.register(COMBAT, DEFENSE);
			this.dataManager.register(VOLE, false);
		}

		// ------------------------------------------------------------ age et taille
		public int getAge() {
			return this.dataManager.get(AGE);
		}

		public void setAge(int age) {
			this.dataManager.set(AGE, Math.max(0, Math.min(ADULTE, age)));
		}

		/** 0 = bebe qui sort de l'oeuf, 1 = adulte. */
		public float croissance() {
			return getAge() / (float) ADULTE;
		}

		/** Taille du modele (le boss est a 1.0). */
		public float echelle() {
			return 0.12F + 0.88F * croissance();
		}

		public boolean estMontable() {
			return getAge() >= MONTABLE;
		}

		public boolean estSelle() {
			return this.dataManager.get(SELLE);
		}

		public byte getMode() {
			return this.dataManager.get(MODE);
		}

		public byte getCombat() {
			return this.dataManager.get(COMBAT);
		}

		public boolean vole() {
			return this.dataManager.get(VOLE);
		}

		public void setVole(boolean v) {
			if (v != vole())
				this.dataManager.set(VOLE, v);
			this.setNoGravity(v);
			if (v)
				this.fallDistance = 0;
		}

		/** Ordres du menu du Baton du Dompteur (cote serveur). */
		public void ordre(PlayerEntity joueur, int action) {
			if (action >= 0 && action < 4) {
				this.dataManager.set(MODE, (byte) action);
				this.getNavigator().clearPath();
				this.setAttackTarget(null);
				dire(joueur, TextFormatting.AQUA + "Déplacement : " + TextFormatting.WHITE + "ton dragon " + NOMS_MODE[action] + ".");
			} else if (action >= 10 && action < 14) {
				this.dataManager.set(COMBAT, (byte) (action - 10));
				this.setAttackTarget(null);
				dire(joueur, TextFormatting.GOLD + "Combat : " + TextFormatting.WHITE + "ton dragon " + NOMS_COMBAT[action - 10] + ".");
			} else if (action == net.mcreator.lemopemod.dragon.DragonOrdres.RAPPEL) {
				this.dataManager.set(MODE, SUIVRE);
				this.setAttackTarget(null);
				if (!this.isBeingRidden() && !teleporterPres(joueur, 4, 8)) {
					this.setVole(false);
					this.setPositionAndUpdate(joueur.getPosX(), joueur.getPosY() + 1, joueur.getPosZ());
				}
				this.setVole(false);
				dire(joueur, TextFormatting.AQUA + "Ton dragon revient se poser près de toi.");
			}
		}

		/** Se pose a distance (entre min et max blocs) du maitre, sur un sol libre. */
		private boolean teleporterPres(LivingEntity maitre, int min, int max) {
			for (int i = 0; i < 30; i++) {
				double a = this.rand.nextDouble() * Math.PI * 2;
				double r = min + this.rand.nextDouble() * (max - min);
				int x = MathHelper.floor(maitre.getPosX() + Math.cos(a) * r);
				int z = MathHelper.floor(maitre.getPosZ() + Math.sin(a) * r);
				for (int dy = 3; dy >= -4; dy--) {
					net.minecraft.util.math.BlockPos p = new net.minecraft.util.math.BlockPos(x, MathHelper.floor(maitre.getPosY()) + dy, z);
					if (!this.world.getBlockState(p.down()).getMaterial().isSolid() || this.world.getBlockState(p.down()).getMaterial().isLiquid())
						continue;
					AxisAlignedBB box = this.getBoundingBox().offset(x + 0.5 - this.getPosX(), p.getY() - this.getPosY(), z + 0.5 - this.getPosZ());
					if (!this.world.hasNoCollisions(this, box) || this.world.containsAnyLiquid(box))
						continue;
					this.setVole(false);
					this.setLocationAndAngles(x + 0.5, p.getY(), z + 0.5, this.rotationYaw, this.rotationPitch);
					this.getNavigator().clearPath();
					return true;
				}
			}
			return false;
		}

		/** Distance a laquelle il s'arrete pres de toi (plus grand = plus loin). */
		private double distanceArret() {
			return 5 + 7 * echelle();
		}

		/** Suit son maitre au sol ; ne se teleporte que s'il est vraiment loin (48 blocs). */
		private class SuivreMaitre extends net.minecraft.entity.ai.goal.Goal {
			private int recalcul;

			SuivreMaitre() {
				this.setMutexFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK));
			}

			private boolean actif() {
				LivingEntity m = getOwner();
				return getMode() == SUIVRE && !isBeingRidden() && m != null && m.isAlive() && !m.isSpectator() && m.world == world;
			}

			@Override
			public boolean shouldExecute() {
				return actif() && getDistance(getOwner()) > distanceArret() + 3;
			}

			@Override
			public boolean shouldContinueExecuting() {
				return actif() && getDistance(getOwner()) > distanceArret();
			}

			@Override
			public void startExecuting() {
				this.recalcul = 0;
			}

			@Override
			public void resetTask() {
				getNavigator().clearPath();
			}

			@Override
			public void tick() {
				LivingEntity m = getOwner();
				getLookController().setLookPositionWithEntity(m, 10.0F, getVerticalFaceSpeed());
				if (--this.recalcul > 0)
					return;
				this.recalcul = 10;
				if (getDistance(m) > 48) {
					teleporterPres(m, (int) distanceArret(), (int) distanceArret() + 6);
					return;
				}
				getNavigator().tryMoveToEntityLiving(m, 1.2);
			}
		}

		/** Le maitre est reconnu par son identifiant, meme apres sa mort ou un changement de monde. */
		@Override
		public boolean isOwner(LivingEntity e) {
			java.util.UUID id = this.getOwnerId();
			return e != null && id != null && id.equals(e.getUniqueID());
		}

		@Override
		public void notifyDataManagerChange(DataParameter<?> key) {
			super.notifyDataManagerChange(key);
			if (AGE.equals(key))
				this.recalculateSize();
		}

		@Override
		public EntitySize getSize(Pose pose) {
			float s = echelle();
			return EntitySize.flexible(Math.max(0.9F, 5.0F * s), Math.max(0.8F, 3.6F * s));
		}

		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			nbt.putInt("DragonAge", getAge());
			nbt.putBoolean("DragonSelle", estSelle());
			nbt.putByte("DragonMode", getMode());
			nbt.putByte("DragonCombat", getCombat());
			nbt.putBoolean("DragonVole", vole());
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			setAge(nbt.getInt("DragonAge"));
			this.dataManager.set(SELLE, nbt.getBoolean("DragonSelle"));
			this.dataManager.set(MODE, nbt.getByte("DragonMode"));
			if (nbt.contains("DragonCombat"))
				this.dataManager.set(COMBAT, nbt.getByte("DragonCombat"));
			setVole(nbt.getBoolean("DragonVole"));
		}

		// ------------------------------------------------------------ IA
		@Override
		protected void registerGoals() {
			this.goalSelector.addGoal(1, new SwimGoal(this));
			this.goalSelector.addGoal(3, new net.mcreator.lemopemod.outils.MeleeSur(this, 1.3, true) {
				@Override
				public boolean shouldExecute() {
					return !isBeingRidden() && getMode() != RESTER && getMode() != SUIVRE_VOL && super.shouldExecute();
				}

				@Override
				public boolean shouldContinueExecuting() {
					return !isBeingRidden() && getMode() != RESTER && getMode() != SUIVRE_VOL && super.shouldContinueExecuting();
				}
			});
			this.goalSelector.addGoal(5, new SuivreMaitre());
			this.goalSelector.addGoal(7, new WaterAvoidingRandomWalkingGoal(this, 0.8) {
				@Override
				public boolean shouldExecute() {
					return getMode() == LIBRE && super.shouldExecute();
				}
			});
			this.goalSelector.addGoal(8, new LookAtGoal(this, PlayerEntity.class, 12.0F) {
				@Override
				public boolean shouldExecute() {
					return getMode() != RESTER && super.shouldExecute();
				}
			});
			this.goalSelector.addGoal(9, new LookRandomlyGoal(this) {
				@Override
				public boolean shouldExecute() {
					return getMode() != RESTER && super.shouldExecute();
				}
			});
			this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this) {
				@Override
				public boolean shouldExecute() {
					return getCombat() != PASSIF && super.shouldExecute();
				}
			});
			this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this) {
				@Override
				public boolean shouldExecute() {
					return getCombat() != PASSIF && super.shouldExecute();
				}
			});
			this.targetSelector.addGoal(3, new HurtByTargetGoal(this) {
				@Override
				public boolean shouldExecute() {
					return getCombat() != PASSIF && super.shouldExecute();
				}
			});
			this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<MonsterEntity>(this, MonsterEntity.class, 10, true, false, null) {
				@Override
				public boolean shouldExecute() {
					return (getCombat() == MONSTRES || getCombat() == AGRESSIF) && super.shouldExecute();
				}
			});
			this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<LivingEntity>(this, LivingEntity.class, 10, true, false,
					e -> !estAmi(e)) {
				@Override
				public boolean shouldExecute() {
					return getCombat() == AGRESSIF && super.shouldExecute();
				}
			});
		}

		/** Le maitre, ses animaux et ses autres dragons. */
		public boolean estAmi(LivingEntity e) {
			if (e == null || e == this)
				return true;
			if (isOwner(e) || this.isPassenger(e))
				return true;
			if (e instanceof TameableEntity && ((TameableEntity) e).isTamed() && this.getOwnerId() != null
					&& this.getOwnerId().equals(((TameableEntity) e).getOwnerId()))
				return true;
			// tous les autres familiers et invocations du maitre (squelettes, rats, chevaux...)
			LivingEntity maitre = this.getOwner();
			if (maitre instanceof PlayerEntity && net.mcreator.lemopemod.invocation.Invocations.estMaitre(e, (PlayerEntity) maitre))
				return true;
			if (e instanceof net.mcreator.lemopemod.dragon.FamilierGerable && maitre != null
					&& ((net.mcreator.lemopemod.dragon.FamilierGerable) e).estMaitre(maitre))
				return true;
			if (e instanceof net.minecraft.entity.passive.horse.AbstractHorseEntity && this.getOwnerId() != null
					&& this.getOwnerId().equals(((net.minecraft.entity.passive.horse.AbstractHorseEntity) e).getOwnerUniqueId()))
				return true;
			return false;
		}

		@Override
		public boolean canDespawn(double distanceToClosestPlayer) {
			return false;
		}

		@Override
		public CreatureAttribute getCreatureAttribute() {
			return CreatureAttribute.UNDEAD;
		}

		@Override
		public boolean isBreedingItem(ItemStack stack) {
			return false;
		}

		@Override
		@Nullable
		public AgeableEntity func_241840_a(ServerWorld world, AgeableEntity other) {
			return null;
		}

		@Override
		public boolean shouldAttackEntity(LivingEntity target, LivingEntity owner) {
			return !estAmi(target);
		}

		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			if (source == DamageSource.FALL || source == DamageSource.IN_WALL || source == DamageSource.CRAMMING)
				return false;
			Entity src = source.getTrueSource();
			// ni le maitre ni son cavalier ne peuvent le blesser par erreur
			if (src instanceof LivingEntity && estAmi((LivingEntity) src))
				return false;
			return super.attackEntityFrom(source, amount);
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
		protected float getSoundVolume() {
			return 0.4F + croissance();
		}

		@Override
		protected float getSoundPitch() {
			return 1.6F - 0.7F * croissance() + (this.rand.nextFloat() - 0.5F) * 0.1F;
		}

		@Override
		public int getTalkInterval() {
			return 400;
		}

		@Override
		public net.minecraft.util.SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_ENDER_DRAGON_HURT;
		}

		@Override
		public net.minecraft.util.SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_WITHER_DEATH;
		}

		@Override
		public IPacket<?> createSpawnPacket() {
			return NetworkHooks.getEntitySpawningPacket(this);
		}

		@Override
		protected void dropInventory() {
			super.dropInventory();
			// son ame reste a toi : un oeuf qui le fait renaitre, a la meme taille
			if (this.getOwnerId() != null) {
				ItemStack ame = new ItemStack(net.mcreator.lemopemod.item.OeufdragonroyalItem.block);
				CompoundNBT t = new CompoundNBT();
				t.putInt("Age", getAge());
				t.putBoolean("Selle", estSelle());
				t.putUniqueId("Maitre", this.getOwnerId());
				if (this.hasCustomName())
					t.putString("Nom", net.minecraft.util.text.ITextComponent.Serializer.toJson(this.getCustomName()));
				ame.getOrCreateTag().put("Ame", t);
				this.entityDropItem(ame);
				LivingEntity m = this.getOwner();
				if (m instanceof PlayerEntity)
					dire((PlayerEntity) m, TextFormatting.DARK_AQUA + "Ton dragon est tombé... son âme t'attend dans un œuf.");
			} else if (estSelle()) {
				this.entityDropItem(Items.SADDLE);
			}
		}

		/** Restaure un dragon depuis l'ame gardee dans l'oeuf. */
		public void restaurer(CompoundNBT t) {
			setAge(t.getInt("Age"));
			this.dataManager.set(SELLE, t.getBoolean("Selle"));
			if (t.contains("Nom"))
				this.setCustomName(net.minecraft.util.text.ITextComponent.Serializer.getComponentFromJson(t.getString("Nom")));
		}

		// ------------------------------------------------------------ interactions
		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			ItemStack stack = joueur.getHeldItem(main);
			if (!this.isTamed() || !this.isOwner(joueur))
				return super.func_230254_b_(joueur, main);
			if (stack.getItem() == net.mcreator.lemopemod.item.BatondragonItem.block) {
				if (this.world.isRemote)
					net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
							() -> () -> net.mcreator.lemopemod.dragon.DragonMenuClient.ouvrir(this));
				return ActionResultType.SUCCESS;
			}
			if (this.world.isRemote)
				return ActionResultType.SUCCESS;
			// nourrir : os, chair putride, poudre d'os
			int gain = stack.getItem() == Items.BONE ? 1800 : stack.getItem() == Items.ROTTEN_FLESH ? 900 : stack.getItem() == Items.BONE_BLOCK ? 15000 : 0;
			int friandise = net.mcreator.lemopemod.item.FriandisedragonItem.croissance(stack);
			if (friandise > 0)
				gain = friandise;
			if (gain > 0) {
				if (getAge() >= ADULTE && this.getHealth() >= this.getMaxHealth()) {
					dire(joueur, "Ton dragon n'a plus faim.");
					return ActionResultType.CONSUME;
				}
				boolean montableAvant = estMontable();
				if (!joueur.abilities.isCreativeMode)
					stack.shrink(1);
				this.heal(gain / 300F);
				setAge(getAge() + gain);
				this.world.setEntityState(this, (byte) 7);
				this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1.0F, 0.6F);
				if (!montableAvant && estMontable())
					dire(joueur, TextFormatting.GOLD + "Ton dragon est assez grand pour porter une selle !");
				else
					dire(joueur, "Croissance : " + (int) (croissance() * 100) + " %");
				return ActionResultType.CONSUME;
			}
			if (stack.getItem() == Items.SADDLE && !estSelle()) {
				if (!estMontable()) {
					dire(joueur, "Trop petit pour une selle (croissance " + (int) (croissance() * 100) + " %, il faut 40 %).");
					return ActionResultType.CONSUME;
				}
				if (!joueur.abilities.isCreativeMode)
					stack.shrink(1);
				this.dataManager.set(SELLE, true);
				this.playSound(SoundEvents.ENTITY_HORSE_SADDLE, 1.0F, 0.8F);
				return ActionResultType.CONSUME;
			}
			if (joueur.isSneaking() && stack.isEmpty()) {
				byte m = (byte) ((getMode() + 1) % 4);
				this.dataManager.set(MODE, m);
				this.getNavigator().clearPath();
				this.setAttackTarget(null);
				dire(joueur, TextFormatting.AQUA + "Déplacement : " + TextFormatting.WHITE + "ton dragon " + NOMS_MODE[m] + ".");
				return ActionResultType.CONSUME;
			}
			if (stack.isEmpty() && estSelle() && estMontable() && !this.isBeingRidden()) {
				joueur.rotationYaw = this.rotationYaw;
				joueur.startRiding(this);
				return ActionResultType.CONSUME;
			}
			if (stack.isEmpty() && !estSelle())
				dire(joueur, estMontable() ? "Il lui faut une selle pour le monter." : "Croissance : " + (int) (croissance() * 100) + " %");
			return ActionResultType.PASS;
		}

		static void dire(PlayerEntity p, String texte) {
			p.sendStatusMessage(new StringTextComponent(texte), true);
		}

		// ------------------------------------------------------------ chevaucher et voler
		@Override
		@Nullable
		public Entity getControllingPassenger() {
			List<Entity> l = this.getPassengers();
			return l.isEmpty() ? null : l.get(0);
		}

		@Override
		public boolean canBeSteered() {
			Entity e = getControllingPassenger();
			return e instanceof PlayerEntity && this.isOwner((LivingEntity) e);
		}

		@Override
		public double getMountedYOffset() {
			return 70 / 16.0 * echelle() - 0.35;
		}

		@Override
		public void updatePassenger(Entity passager) {
			if (!this.isPassenger(passager))
				return;
			double avant = 18 / 16.0 * echelle();
			float a = this.renderYawOffset * ((float) Math.PI / 180F);
			passager.setPosition(this.getPosX() - MathHelper.sin(a) * avant, this.getPosY() + getMountedYOffset() + passager.getYOffset(),
					this.getPosZ() + MathHelper.cos(a) * avant);
		}

		@Override
		public void travel(Vector3d mouvement) {
			if (this.isAlive() && this.isBeingRidden() && this.canBeSteered()) {
				LivingEntity cavalier = (LivingEntity) this.getControllingPassenger();
				this.rotationYaw = cavalier.rotationYaw;
				this.prevRotationYaw = this.rotationYaw;
				this.rotationPitch = cavalier.rotationPitch * 0.5F;
				this.setRotation(this.rotationYaw, this.rotationPitch);
				this.renderYawOffset = this.rotationYaw;
				this.rotationYawHead = this.renderYawOffset;
				float avant = cavalier.moveForward;
				float cote = cavalier.moveStrafing * 0.5F;
				if (avant < 0)
					avant *= 0.4F;
				if (this.canPassengerSteer()) {
					boolean monter = this.world.isRemote && DragonTouches.monter();
					boolean descendre = this.world.isRemote && DragonTouches.descendre();
					if (!vole()) {
						// MODE SOL : il marche comme sur l'eau. Espace = saut ; garde Espace appuye en l'air = il s'envole.
						this.setNoGravity(false);
						if (monter && this.onGround && !this.isInWater()) {
							Vector3d m0 = this.getMotion();
							this.setMotion(m0.x, 0.75 + 0.2 * croissance(), m0.z);
							this.isAirBorne = true;
						} else if (monter && this.isInWater()) {
							// il decolle aussi de l'eau
							this.setMotion(this.getMotion().x, 0.6, this.getMotion().z);
							changerVol(true);
						} else if (monter && !this.onGround && this.getMotion().y < 0.15) {
							changerVol(true);
						}
						if (!vole()) {
							this.setAIMoveSpeed((float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 1.4F);
							super.travel(new Vector3d(cote, mouvement.y, avant));
							return;
						}
					}
					// MODE VOL : on avance la ou le cavalier regarde, Espace monte, Ctrl descend et se pose au sol
					this.setNoGravity(true);
					this.fallDistance = 0;
					double vitesse = 0.6 + 0.5 * croissance();
					Vector3d regard = cavalier.getLookVec();
					double vy = monter ? 0.55 : descendre ? -0.6 : 0;
					if (avant > 0 && !monter && !descendre)
						vy = regard.y * vitesse * avant;
					float yaw = this.rotationYaw * ((float) Math.PI / 180F);
					double fx = -MathHelper.sin(yaw), fz = MathHelper.cos(yaw);
					double vx = fx * vitesse * avant + fz * vitesse * cote;
					double vz = fz * vitesse * avant - fx * vitesse * cote;
					Vector3d m = this.getMotion();
					this.setMotion(m.x * 0.6 + vx * 0.4, m.y * 0.5 + vy * 0.5, m.z * 0.6 + vz * 0.4);
					this.move(net.minecraft.entity.MoverType.SELF, this.getMotion());
					if ((this.onGround && vy <= 0) || this.isInWater() && !monter)
						changerVol(false);
				} else if (cavalier instanceof PlayerEntity) {
					this.setMotion(Vector3d.ZERO);
				}
				return;
			}
			if (!vole())
				this.setNoGravity(false);
			super.travel(mouvement);
		}

		/** Cote client du cavalier : change de mode et previent le serveur (pour les autres joueurs). */
		private void changerVol(boolean v) {
			setVole(v);
			if (this.world.isRemote)
				net.mcreator.lemopemod.Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new net.mcreator.lemopemod.dragon.DragonSouffleTouche.Souffle(v ? 2 : 3));
		}

		/** Morsure (clic gauche quand on le monte). */
		public void mordre() {
			if (this.world.isRemote || this.recharge > 30 || !estMontable())
				return;
			this.swingArm(net.minecraft.util.Hand.MAIN_HAND);
			float s = echelle();
			Vector3d avant = new Vector3d(-MathHelper.sin(this.renderYawOffset * ((float) Math.PI / 180F)), 0,
					MathHelper.cos(this.renderYawOffset * ((float) Math.PI / 180F)));
			Vector3d tete = this.getPositionVec().add(avant.scale(110 / 16.0 * s)).add(0, 50 / 16.0 * s, 0);
			this.world.playSound(null, tete.x, tete.y, tete.z, SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, SoundCategory.NEUTRAL, 1.5F, 0.6F);
			float degats = 6 + 16 * croissance();
			for (LivingEntity cible : this.world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(tete, tete).grow(1.5 + 3 * s))) {
				if (estAmi(cible))
					continue;
				if (cible.attackEntityFrom(DamageSource.causeMobDamage(this), degats))
					cible.applyKnockback(1.0F + s, -avant.x, -avant.z);
			}
			this.recharge = Math.max(this.recharge, 12);
		}

		/** Lance-flammes d'ames : un long jet de flammes, tenu environ 2,5 secondes, qui suit le regard du cavalier. */
		public void souffler() {
			if (this.world.isRemote || this.recharge > 0 || !estMontable())
				return;
			this.recharge = 100;
			lancerFlammes(50);
		}

		private void lancerFlammes(int ticks) {
			this.souffleReste = ticks;
			this.world.setEntityState(this, SOUFFLE);
		}

		/** Portee du jet : de 24 blocs (jeune) a 48 blocs (adulte). */
		private double porteeFlammes() {
			return 20 + 28 * croissance();
		}

		private Vector3d boucheFlammes(Vector3d dir) {
			return this.getPositionVec().add(0, 90 / 16.0 * echelle(), 0).add(new Vector3d(dir.x, 0, dir.z).normalize().scale(130 / 16.0 * echelle()));
		}

		/**
		 * Verrouillage automatique : quand le dragon est seul, il cherche l'ennemi le plus proche dans une demi-sphere devant lui
		 * (cote et dessous compris, pas derriere) et crache dessus. Sa cible d'attaque passe en premier.
		 */
		private LivingEntity cibleVerrouillee() {
			LivingEntity cible = this.getAttackTarget();
			if (cible != null && cible.isAlive() && !estAmi(cible))
				return cible;
			if (getCombat() == PASSIF)
				return null;
			Vector3d bouche = this.getPositionVec().add(0, 90 / 16.0 * echelle(), 0);
			double ry = this.renderYawOffset * ((float) Math.PI / 180F);
			Vector3d avant = new Vector3d(-MathHelper.sin((float) ry), 0, MathHelper.cos((float) ry));
			LivingEntity meilleur = null;
			double dmin = Double.MAX_VALUE;
			LivingEntity maitre = this.getOwner();
			double portee = porteeFlammes();
			for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(portee))) {
				if (!c.isAlive() || estAmi(c))
					continue;
				boolean voulu = getCombat() == AGRESSIF || (c instanceof MonsterEntity && getCombat() >= MONSTRES)
						|| (c instanceof MobEntity && maitre != null && ((MobEntity) c).getAttackTarget() == maitre);
				if (!voulu)
					continue;
				Vector3d vers = c.getPositionVec().add(0, c.getHeight() / 2, 0).subtract(bouche);
				double d = vers.lengthSquared();
				if (d > portee * portee || d >= dmin)
					continue;
				if (vers.x * avant.x + vers.z * avant.z < 0 || vers.y > 3) // devant (180 degres), a son niveau ou en dessous
					continue;
				dmin = d;
				meilleur = c;
			}
			return meilleur;
		}

		/** Ou il crache : la ou regarde le cavalier ; seul, sur la cible verrouillee ; sinon droit devant. */
		private Vector3d directionFlammes() {
			Entity cavalier = this.getControllingPassenger();
			if (cavalier != null)
				return cavalier.getLookVec().normalize();
			LivingEntity cible = cibleVerrouillee();
			if (cible != null && cible.isAlive())
				return cible.getPositionVec().add(0, cible.getHeight() / 2, 0).subtract(this.getPositionVec().add(0, 90 / 16.0 * echelle(), 0))
						.normalize();
			return this.getLookVec().normalize();
		}

		/** Un tick de jet : traînée de flammes visible sur toute la portée, et brûlure de ce qui est dedans. */
		private void jetDeFlammes() {
			ServerWorld sw = (ServerWorld) this.world;
			Vector3d dir = directionFlammes();
			Vector3d bouche = boucheFlammes(dir);
			LivingEntity visee = this.getControllingPassenger() == null ? cibleVerrouillee() : null;
			if (visee != null && visee.isAlive()) {
				// seul, il vise depuis sa gueule (et pas depuis son corps) : de pres, la gueule ne depasse plus la cible
				Vector3d centre = this.getPositionVec().add(0, 90 / 16.0 * echelle(), 0);
				Vector3d t = visee.getPositionVec().add(0, visee.getHeight() / 2, 0);
				Vector3d h = new Vector3d(t.x - centre.x, 0, t.z - centre.z);
				double hd = h.length();
				bouche = hd < 0.01 ? centre : centre.add(h.scale(Math.min(130 / 16.0 * echelle(), hd * 0.5) / hd));
				Vector3d vers = t.subtract(bouche);
				if (vers.lengthSquared() > 1.0E-4)
					dir = vers.normalize();
			}
			double portee = porteeFlammes() + 15; // le jet porte 15 blocs plus loin que la distance ou il decide de cracher
			for (double t = 0; t < portee; t += 1.1) {
				Vector3d p = bouche.add(dir.scale(t));
				double r = 0.15 + t * 0.04;
				sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 2, r, r, r, 0.01);
				if (((int) t) % 3 == 0)
					sw.spawnParticle(ParticleTypes.FLAME, p.x, p.y, p.z, 1, r, r, r, 0.01);
			}
			if (this.souffleReste % 10 == 0)
				this.world.playSound(null, this.getPosX(), this.getPosY(), this.getPosZ(), SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.NEUTRAL, 2.0F, 0.6F);
			if (this.souffleReste % 5 != 0)
				return;
			float degats = 3 + 5 * croissance();
			AxisAlignedBB zone = new AxisAlignedBB(bouche, bouche.add(dir.scale(portee))).grow(5);
			for (LivingEntity cible : this.world.getEntitiesWithinAABB(LivingEntity.class, zone)) {
				if (estAmi(cible))
					continue;
				Vector3d vers = cible.getPositionVec().add(0, cible.getHeight() / 2, 0).subtract(bouche);
				double t = vers.dotProduct(dir);
				boolean contre = vers.length() < 2.5 + cible.getWidth() / 2; // collee a la gueule : touchee aussi
				if (!contre && (t < 0 || t > portee))
					continue;
				double ecart = vers.subtract(dir.scale(t)).length();
				if (!contre && ecart > 1.8 + t * 0.09 + cible.getWidth() / 2)
					continue;
				if (cible.attackEntityFrom(DamageSource.causeMobDamage(this).setFireDamage(), degats))
					cible.setFire(5);
			}
		}

		// ------------------------------------------------------------ attaque aerienne : recul, piqué en crachant, remontee
		/** 0 rien, 1 prend du recul en montant, 2 pique en crachant, 3 remonte. */
		private int phaseAir, phaseTick;

		private void attaqueAerienne(LivingEntity cible) {
			setVole(true);
			this.setNoGravity(true);
			this.fallDistance = 0;
			this.getNavigator().clearPath();
			Vector3d pos = this.getPositionVec();
			Vector3d tpos = cible.getPositionVec().add(0, cible.getHeight() / 2, 0);
			Vector3d vers = tpos.subtract(pos);
			double d = vers.length();
			phaseTick++;
			Vector3d voulu;
			if (this.phaseAir == 0) {
				this.phaseAir = 1;
				this.phaseTick = 0;
			}
			if (this.phaseAir == 1) {
				Vector3d h = new Vector3d(-vers.x, 0, -vers.z);
				h = h.lengthSquared() < 1.0E-4 ? new Vector3d(1, 0, 0) : h.normalize();
				Vector3d but = tpos.add(h.scale(24 + 8 * echelle())).add(0, 12 + 4 * echelle(), 0);
				Vector3d dir = but.subtract(pos);
				double l = Math.max(0.01, dir.length());
				voulu = dir.scale(Math.min(0.9, l * 0.2) / l);
				if (l < 6 || this.phaseTick > 100) {
					this.phaseAir = 2;
					this.phaseTick = 0;
					if (this.souffleReste <= 0)
						lancerFlammes(70);
				}
			} else if (this.phaseAir == 2) {
				voulu = vers.scale(1.0 / Math.max(0.01, d)).scale(1.0 + 0.3 * echelle());
				if (this.souffleReste < 20)
					this.souffleReste = 20; // il crache tout le long du piqué
				if (d < 5 || this.phaseTick > 70) {
					this.phaseAir = 3;
					this.phaseTick = 0;
					this.souffleReste = 0;
				}
			} else {
				Vector3d h = new Vector3d(vers.x, 0, vers.z);
				h = h.lengthSquared() < 1.0E-4 ? new Vector3d(0, 0, 0) : h.normalize().scale(0.4);
				voulu = new Vector3d(h.x, 0.7, h.z);
				if (this.phaseTick > 25) {
					this.phaseAir = 1;
					this.phaseTick = 0;
				}
			}
			this.setMotion(this.getMotion().scale(0.7).add(voulu.scale(0.3)));
			this.move(net.minecraft.entity.MoverType.SELF, this.getMotion());
			Vector3d regard = this.phaseAir == 3 ? this.getMotion() : vers;
			if (regard.x * regard.x + regard.z * regard.z > 0.04) {
				float yaw = (float) (MathHelper.atan2(regard.z, regard.x) * (180F / Math.PI)) - 90F;
				this.rotationYaw = this.rotationYaw + MathHelper.clamp(MathHelper.wrapDegrees(yaw - this.rotationYaw), -15F, 15F);
				this.renderYawOffset = this.rotationYaw;
				this.rotationYawHead = this.rotationYaw;
			}
		}

		@Override
		public void livingTick() {
			super.livingTick();
			this.updateArmSwingProgress();
			if (this.souffleAnim > 0)
				this.souffleAnim--;
			if (this.world.isRemote)
				return;
			if (this.recharge > 0)
				this.recharge--;
			// grandit tout seul avec le temps
			if (getAge() < ADULTE && this.ticksExisted % 20 == 0)
				setAge(getAge() + 20);
			if (getCombat() == PASSIF && this.getAttackTarget() != null)
				this.setAttackTarget(null);
			if (this.souffleReste > 0) {
				this.souffleReste--;
				jetDeFlammes();
			}
			// plus de vie en grandissant, et il se soigne doucement quand on ne le frappe plus
			if (this.ticksExisted % 20 == 0) {
				double pvMax = 150 + 650 * croissance();
				if (Math.abs(this.getAttribute(Attributes.MAX_HEALTH).getBaseValue() - pvMax) > 0.5) {
					float rapport = this.getHealth() / this.getMaxHealth();
					this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(pvMax);
					this.setHealth((float) (pvMax * rapport));
				} else if (this.getHealth() < this.getMaxHealth() && this.hurtTime == 0 && this.getAttackTarget() == null) {
					this.heal(2 + 4 * croissance());
				}
			}
			LivingEntity cibleAir = this.getAttackTarget();
			boolean raid = !this.isBeingRidden() && cibleAir != null && cibleAir.isAlive() && estMontable() && getCombat() != PASSIF
					&& getMode() == SUIVRE_VOL && croissance() >= 0.4F && this.getDistanceSq(cibleAir) < 70 * 70;
			if (raid) {
				attaqueAerienne(cibleAir);
			} else if (!this.isBeingRidden()) {
				this.phaseAir = 0;
				// crache sur les ennemis verrouilles : en vol (devant, sur les cotes, en dessous) ou au sol quand ils sont loin
				if (this.recharge == 0 && this.souffleReste <= 0 && getCombat() != PASSIF && estMontable() && croissance() >= 0.3F
						&& getMode() != RESTER && (vole() || this.getAttackTarget() != null)) {
					LivingEntity v = cibleVerrouillee();
					if (v != null && this.getDistanceSq(v) < porteeFlammes() * porteeFlammes() && (vole() || this.getDistanceSq(v) > 8 * 8)) {
						this.recharge = 100;
						lancerFlammes(40);
					}
				}
				if (getMode() == RESTER) {
					this.getNavigator().clearPath();
					this.setMotion(0, this.getMotion().y, 0);
					this.rotationYawHead = this.renderYawOffset;
				}
				if (getMode() == SUIVRE_VOL && estMontable())
					suivreEnVol();
				else if (vole() || this.hasNoGravity())
					atterrir();
			}
		}

		/** Redescend doucement jusqu'au sol, puis marche. */
		private void atterrir() {
			if (this.onGround || this.isInWater()) {
				setVole(false);
				return;
			}
			this.fallDistance = 0;
			this.setNoGravity(true);
			Vector3d m = this.getMotion();
			this.setMotion(m.x * 0.9, Math.max(-0.5, m.y - 0.05), m.z * 0.9);
		}

		/** Vole a cote de son maitre (ou autour de sa cible). */
		private void suivreEnVol() {
			LivingEntity maitre = this.getOwner();
			if (maitre == null || maitre.world != this.world)
				return;
			this.getNavigator().clearPath();
			LivingEntity cible = this.getAttackTarget();
			Vector3d but;
			if (cible != null && cible.isAlive()) {
				double a = this.ticksExisted * 0.03;
				double r = 12 + 6 * echelle();
				but = cible.getPositionVec().add(Math.cos(a) * r, 8 + 2 * echelle(), Math.sin(a) * r);
			} else {
				double a = this.ticksExisted * 0.02;
				double r = 8 + 6 * echelle();
				but = maitre.getPositionVec().add(Math.cos(a) * r, 6 + 4 * croissance(), Math.sin(a) * r);
			}
			if (!vole())
				setVole(true);
			if (this.getDistanceSq(maitre) > 64 * 64) {
				this.setPositionAndUpdate(maitre.getPosX(), maitre.getPosY() + 6, maitre.getPosZ());
				return;
			}
			this.setNoGravity(true);
			this.fallDistance = 0;
			Vector3d dir = but.subtract(this.getPositionVec());
			double l = dir.length();
			Vector3d voulu = l < 0.5 ? Vector3d.ZERO : dir.scale(Math.min(0.8, l * 0.25) / l);
			this.setMotion(this.getMotion().scale(0.8).add(voulu.scale(0.2)));
			Vector3d regard = cible != null ? cible.getPositionVec().subtract(this.getPositionVec()) : dir;
			if (regard.x * regard.x + regard.z * regard.z > 0.04) {
				float yaw = (float) (MathHelper.atan2(regard.z, regard.x) * (180F / Math.PI)) - 90F;
				this.rotationYaw = this.rotationYaw + MathHelper.clamp(MathHelper.wrapDegrees(yaw - this.rotationYaw), -10F, 10F);
				this.renderYawOffset = this.rotationYaw;
				this.rotationYawHead = this.rotationYaw;
			}
		}

		@Override
		public void handleStatusUpdate(byte id) {
			if (id == SOUFFLE)
				this.souffleAnim = 40;
			else
				super.handleStatusUpdate(id);
		}

		// ------------------------------------------------------------ animations
		private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
			if (this.dead || this.getHealth() <= 0) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
				return PlayState.CONTINUE;
			}
			if (vole() || (!this.onGround && !this.isInWater() && this.getMotion().y < -0.6)) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation("fly", EDefaultLoopTypes.LOOP));
				return PlayState.CONTINUE;
			}
			if (event.isMoving()) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation("walk", EDefaultLoopTypes.LOOP));
				return PlayState.CONTINUE;
			}
			if (getMode() == RESTER && !this.isBeingRidden()) {
				event.getController().setAnimation(new AnimationBuilder().addAnimation("sit", EDefaultLoopTypes.LOOP));
				return PlayState.CONTINUE;
			}
			event.getController().setAnimation(new AnimationBuilder().addAnimation("idle", EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}

		private <E extends IAnimatable> PlayState attaque(AnimationEvent<E> event) {
			if (this.dead)
				return PlayState.STOP;
			if (getSwingProgress(event.getPartialTick()) > 0f && !this.frappe) {
				this.frappe = true;
				this.debutFrappe = world.getGameTime();
				event.getController().markNeedsReload();
				event.getController().setAnimation(new AnimationBuilder().addAnimation("attack", EDefaultLoopTypes.PLAY_ONCE));
			}
			if (this.frappe && this.debutFrappe + 24L <= world.getGameTime())
				this.frappe = false;
			return this.frappe ? PlayState.CONTINUE : PlayState.STOP;
		}

		private <E extends IAnimatable> PlayState souffle(AnimationEvent<E> event) {
			if (this.dead || this.souffleAnim <= 0) {
				event.getController().markNeedsReload();
				return PlayState.STOP;
			}
			event.getController().setAnimation(new AnimationBuilder().addAnimation("breath", EDefaultLoopTypes.PLAY_ONCE));
			return PlayState.CONTINUE;
		}

		@Override
		public void registerControllers(AnimationData data) {
			data.addAnimationController(new AnimationController<>(this, "movement", 6, this::mouvement));
			data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 3, this::attaque));
			data.addAnimationController(new AnimationController<>(this, "souffle", 3, this::souffle));
		}

		@Override
		public AnimationFactory getFactory() {
			return this.factory;
		}
	}
}
