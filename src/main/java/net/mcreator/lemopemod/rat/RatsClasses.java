package net.mcreator.lemopemod.rat;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.IndirectEntityDamageSource;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Potions;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import javax.annotation.Nullable;

import java.util.EnumSet;
import java.util.List;

/** Les classes de la tribu des rats (et la monture du chef). */
public class RatsClasses {

	/** Corps a corps avec une portee reglable (la naginata du chef porte loin). */
	static class Frapper extends net.mcreator.lemopemod.outils.MeleeSur {
		private final double portee;

		Frapper(RatTribuEntity rat, double vitesse, double portee) {
			super(rat, vitesse, true);
			this.portee = portee;
		}

		@Override
		protected double getAttackReachSqr(LivingEntity cible) {
			return this.portee * this.portee + cible.getWidth();
		}
	}

	// ================================================================== soldat : epee et bouclier
	public static class Soldat extends RatTribuEntity {
		private int pareJusqua;

		public Soldat(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.25, 1.9));
		}

		/** Il pare au bouclier les coups qui viennent de face (pas le dos !). */
		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			Entity src = source.getImmediateSource();
			if (!this.world.isRemote && src instanceof LivingEntity && !source.isUnblockable() && !source.isMagicDamage() && !source.isFireDamage()
					&& this.ticksExisted > this.pareJusqua && !estDansLeDos((LivingEntity) src) && this.rand.nextFloat() < 0.4F) {
				this.pareJusqua = this.ticksExisted + 25;
				this.world.setEntityState(this, ANIM_BLOQUE);
				this.world.playSound(null, this.getPosition(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.HOSTILE, 1F, 0.8F + this.rand.nextFloat() * 0.3F);
				((LivingEntity) src).applyKnockback(0.4F, this.getPosX() - src.getPosX(), this.getPosZ() - src.getPosZ());
				if (src instanceof LivingEntity && this.getAttackTarget() == null)
					this.setAttackTarget((LivingEntity) src);
				return false;
			}
			return super.attackEntityFrom(source, amount);
		}
	}

	// ================================================================== assassin : furtif, frappe dans le dos
	public static class Assassin extends RatTribuEntity {
		public Assassin(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected String animAttaque() {
			return "attack_dague";
		}

		@Override
		protected String animRepos() {
			return "affut";
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(1, new Contourner(this));
			this.goalSelector.addGoal(2, new Frapper(this, 1.35, 1.6));
		}

		/** Dans le dos, la dague fait deux fois et demie plus mal. */
		@Override
		public boolean attackEntityAsMob(Entity cible) {
			float degats = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
			boolean dos = cible instanceof LivingEntity && estDansLeDos((LivingEntity) cible);
			if (dos)
				degats *= 2.5F;
			boolean ok = cible.attackEntityFrom(DamageSource.causeMobDamage(this), degats);
			if (ok) {
				this.applyEnchantments(this, cible);
				if (dos && this.world instanceof ServerWorld)
					((ServerWorld) this.world).spawnParticle(ParticleTypes.CRIT, cible.getPosX(), cible.getPosYHeight(0.6), cible.getPosZ(), 14, 0.3, 0.3, 0.3,
							0.2);
				this.removePotionEffect(Effects.INVISIBILITY);
			}
			return ok;
		}

		/** Il se cache (invisible) tant qu'il est loin de sa proie ; on peut le reperer a sa petite fumee. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote)
				return;
			LivingEntity c = this.getAttackTarget();
			boolean cache = c != null && c.isAlive() && this.getDistanceSq(c) > 25 && this.hurtTime == 0;
			if (cache)
				this.addPotionEffect(new EffectInstance(Effects.INVISIBILITY, 30, 0, false, false));
			else if (this.isPotionActive(Effects.INVISIBILITY) && c != null && this.getDistanceSq(c) < 16)
				this.removePotionEffect(Effects.INVISIBILITY);
			this.setSilent(cache);
			if (cache && this.ticksExisted % 15 == 0)
				((ServerWorld) this.world).spawnParticle(ParticleTypes.SMOKE, this.getPosX(), this.getPosY() + 0.1, this.getPosZ(), 2, 0.2, 0.05, 0.2,
						0.0);
		}
	}

	/** L'assassin fait le tour de sa proie pour l'attaquer dans le dos. */
	static class Contourner extends Goal {
		private final RatTribuEntity rat;
		private int duree;

		Contourner(RatTribuEntity rat) {
			this.rat = rat;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			LivingEntity c = this.rat.getAttackTarget();
			return c != null && c.isAlive() && !this.rat.estDansLeDos(c) && this.rat.getDistanceSq(c) < 256 && this.rat.getRNG().nextInt(3) == 0;
		}

		@Override
		public void startExecuting() {
			this.duree = 70;
		}

		@Override
		public boolean shouldContinueExecuting() {
			LivingEntity c = this.rat.getAttackTarget();
			return c != null && c.isAlive() && --this.duree > 0 && !(this.rat.estDansLeDos(c) && this.rat.getDistanceSq(c) < 9);
		}

		@Override
		public void tick() {
			LivingEntity c = this.rat.getAttackTarget();
			if (c == null)
				return;
			Vector3d regard = c.getLook(1F);
			Vector3d h = new Vector3d(regard.x, 0, regard.z).normalize();
			// un point derriere la cible, en arc pour ne pas passer devant elle
			Vector3d cote = new Vector3d(-h.z, 0, h.x).scale(this.rat.getEntityId() % 2 == 0 ? 2.5 : -2.5);
			Vector3d but = c.getPositionVec().subtract(h.scale(2.2));
			if (!this.rat.estDansLeDos(c) && this.rat.getDistanceSq(c) < 25)
				but = but.add(cote);
			this.rat.getNavigator().tryMoveToXYZ(but.x, but.y, but.z, 1.45);
			this.rat.getLookController().setLookPositionWithEntity(c, 30F, 30F);
		}
	}

	// ================================================================== chaman : potions de peste et soins
	public static class Chaman extends RatTribuEntity implements IRangedAttackMob {
		public Chaman(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 50, 12F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			this.world.setEntityState(this, ANIM_SORT);
			Vector3d v = cible.getMotion();
			double dx = cible.getPosX() + v.x - this.getPosX();
			double dy = cible.getPosYEye() - 1.1 - this.getPosY();
			double dz = cible.getPosZ() + v.z - this.getPosZ();
			float d = MathHelper.sqrt(dx * dx + dz * dz);
			PotionEntity p = new PotionEntity(this.world, this);
			p.setItem(PotionUtils.addPotionToItemStack(new ItemStack(Items.SPLASH_POTION),
					this.rand.nextInt(3) == 0 ? Potions.SLOWNESS : this.rand.nextInt(2) == 0 ? Potions.WEAKNESS : Potions.POISON));
			p.rotationPitch -= -20.0F;
			p.shoot(dx, dy + d * 0.2F, dz, 0.75F, 8.0F);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_EVOKER_CAST_SPELL, SoundCategory.HOSTILE, 1F, 1.4F);
			this.world.addEntity(p);
		}

		/** Toutes les 5 secondes, il soigne un rat blesse de sa tribu. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote)
				return;
			ServerWorld sw = (ServerWorld) this.world;
			if (this.ticksExisted % 10 == 0)
				sw.spawnParticle(ParticleTypes.HAPPY_VILLAGER, this.getPosX(), this.getPosY() + 1.6, this.getPosZ(), 1, 0.3, 0.3, 0.3, 0);
			if (this.ticksExisted % 100 != 0)
				return;
			List<RatTribuEntity> autour = this.world.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(10, 4, 10));
			for (RatTribuEntity r : autour) {
				if (r.getHealth() < r.getMaxHealth() * 0.7F) {
					this.world.setEntityState(this, ANIM_SORT);
					r.addPotionEffect(new EffectInstance(Effects.REGENERATION, 80, 1));
					sw.spawnParticle(ParticleTypes.HAPPY_VILLAGER, r.getPosX(), r.getPosY() + 1, r.getPosZ(), 12, 0.4, 0.5, 0.4, 0);
					this.world.playSound(null, r.getPosition(), SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL, SoundCategory.HOSTILE, 0.8F, 1.5F);
					break;
				}
			}
		}
	}

	// ================================================================== mousquetaire (test) : un coup de feu puis une longue recharge
	public static class Mousquetaire extends RatTribuEntity implements IRangedAttackMob {
		private int tirDans = -1;
		private LivingEntity vise;

		public Mousquetaire(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 90, 18F));
		}

		/** Il epaule et vise longuement (1,6 s, meche qui fume) : on a le temps de se mettre a couvert. */
		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			if (this.tirDans >= 0)
				return;
			this.vise = cible;
			this.tirDans = 32;
			this.world.setEntityState(this, ANIM_TIR);
			this.world.playSound(null, this.getPosition(), SoundEvents.ITEM_CROSSBOW_LOADING_START, SoundCategory.HOSTILE, 1.2F, 0.6F);
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || this.tirDans < 0)
				return;
			if (this.vise != null)
				this.getLookController().setLookPositionWithEntity(this.vise, 30F, 30F);
			if (--this.tirDans > 0) {
				// la meche fume sur la platine pendant qu'il vise, puis crepite juste avant le coup
				ServerWorld sw = (ServerWorld) this.world;
				float yaw = this.renderYawOffset * ((float) Math.PI / 180F);
				double px = this.getPosX() - MathHelper.sin(yaw) * 0.35 - MathHelper.cos(yaw) * 0.3;
				double pz = this.getPosZ() + MathHelper.cos(yaw) * 0.35 - MathHelper.sin(yaw) * 0.3;
				if (this.tirDans % 3 == 0)
					sw.spawnParticle(ParticleTypes.SMOKE, px, this.getPosY() + 1.3, pz, 1, 0.02, 0.02, 0.02, 0.01);
				if (this.tirDans < 8) {
					sw.spawnParticle(ParticleTypes.FLAME, px, this.getPosY() + 1.3, pz, 1, 0.03, 0.03, 0.03, 0.0);
					if (this.tirDans == 7)
						this.world.playSound(null, this.getPosition(), SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.HOSTILE, 0.5F, 1.8F);
				}
				return;
			}
			this.tirDans = -1;
			tirer();
			this.world.setEntityState(this, ANIM_RECHARGE);
		}

		private void tirer() {
			ServerWorld sw = (ServerWorld) this.world;
			float yaw = this.renderYawOffset * ((float) Math.PI / 180F);
			Vector3d bouche = this.getPositionVec().add(-MathHelper.sin(yaw) * 1.1 - MathHelper.cos(yaw) * 0.3, 1.25, MathHelper.cos(yaw) * 1.1 - MathHelper.sin(yaw) * 0.3);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE, 1.3F, 1.9F);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, SoundCategory.HOSTILE, 1.5F, 0.5F);
			sw.spawnParticle(ParticleTypes.FLAME, bouche.x, bouche.y, bouche.z, 6, 0.05, 0.05, 0.05, 0.03);
			sw.spawnParticle(ParticleTypes.LARGE_SMOKE, bouche.x, bouche.y, bouche.z, 10, 0.15, 0.1, 0.15, 0.02);
			LivingEntity c = this.vise;
			if (c == null || !c.isAlive() || !this.canEntityBeSeen(c))
				return;
			Vector3d but = c.getPositionVec().add(0, c.getHeight() * 0.6, 0);
			Vector3d d = but.subtract(bouche);
			double L = d.length();
			for (double k = 0.8; k < L; k += 0.6) {
				Vector3d p = bouche.add(d.scale(k / L));
				sw.spawnParticle(ParticleTypes.SMOKE, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0);
			}
			// la poudre noire n'est pas precise : plus la cible est loin, plus il rate
			float precision = 0.85F - (float) L * 0.025F;
			if (this.rand.nextFloat() < precision) {
				DamageSource balle = new IndirectEntityDamageSource("lemope_balle", this, this).setProjectile();
				c.attackEntityFrom(balle, 9F);
				sw.spawnParticle(ParticleTypes.CRIT, but.x, but.y, but.z, 10, 0.2, 0.2, 0.2, 0.2);
			}
		}
	}

	// ================================================================== chef de guerre : naginata, monture, cri de guerre
	public static class Chef extends RatTribuEntity {
		public Chef(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 25;
		}

		@Override
		protected String animAttaque() {
			return "attack_naginata";
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.2, 3.2));
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			ServerWorld sw = world.getWorld();
			// il arrive sur son rat geant...
			Monture m = RatsTribu.monture.create(sw);
			if (m != null) {
				m.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0F);
				m.onInitialSpawn(world, difficulty, SpawnReason.JOCKEY, null, null);
				m.setVariante(this.getVariante());
				world.addEntity(m);
				this.startRiding(m);
			}
			// ...et entoure de sa garde quand il apparait dans la nature
			if (reason == SpawnReason.NATURAL || reason == SpawnReason.STRUCTURE) {
				for (int i = 0; i < 2; i++) {
					RatTribuEntity g = (i == 0 ? RatsTribu.soldat : RatsTribu.chaman).create(sw);
					if (g == null)
						continue;
					BlockPos p = this.getPosition().add(this.rand.nextInt(5) - 2, 0, this.rand.nextInt(5) - 2);
					g.setLocationAndAngles(p.getX() + 0.5, this.getPosY(), p.getZ() + 0.5, this.rand.nextFloat() * 360F, 0F);
					g.onInitialSpawn(world, difficulty, SpawnReason.MOB_SUMMONED, null, null);
					world.addEntity(g);
				}
			}
			return r;
		}

		/** Cri de guerre : la tribu autour devient plus forte et plus rapide. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || this.getAttackTarget() == null || this.ticksExisted % 240 != 0)
				return;
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 1.4F, 1.7F);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.ANGRY_VILLAGER, this.getPosX(), this.getPosY() + 2.2, this.getPosZ(), 6, 0.4, 0.2, 0.4, 0);
			for (RatTribuEntity r : this.world.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(14, 5, 14))) {
				r.addPotionEffect(new EffectInstance(Effects.STRENGTH, 120, 0));
				r.addPotionEffect(new EffectInstance(Effects.SPEED, 120, 0));
				if (r.getAttackTarget() == null)
					r.setAttackTarget(this.getAttackTarget());
			}
		}

		@Override
		public double getYOffset() {
			return 0.0D;
		}

		@Override
		protected float getSoundPitch() {
			return 0.55F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
		}
	}

	// ================================================================== general : armure lourde, marteau de guerre, commande la tribu
	public static class General extends RatTribuEntity {
		public General(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 40;
		}

		@Override
		protected String animAttaque() {
			return "attack_marteau";
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.1, 2.9));
		}

		/** Balafre, borgne, les deux... ou intact. */
		@Override
		protected int marquesAuHasard() {
			return (this.rand.nextInt(2) == 0 ? 1 : 0) | (this.rand.nextInt(3) == 0 ? 2 : 0);
		}

		/** Le coup de marteau sonne : la cible est projetee en l'air et etourdie. */
		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok && cible instanceof LivingEntity) {
				LivingEntity c = (LivingEntity) cible;
				c.setMotion(c.getMotion().add(0, 0.45, 0));
				c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 50, 2));
				this.world.playSound(null, c.getPosition(), SoundEvents.ENTITY_IRON_GOLEM_ATTACK, SoundCategory.HOSTILE, 1.2F, 0.6F);
				if (this.world instanceof ServerWorld)
					((ServerWorld) this.world).spawnParticle(ParticleTypes.CRIT, c.getPosX(), c.getPosY() + 0.4, c.getPosZ(), 16, 0.5, 0.2, 0.5, 0.2);
			}
			return ok;
		}

		/** Au sol, il commande : cri de guerre (force et resistance) et la tribu autour prend sa cible. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || this.getAttackTarget() == null || this.isPassenger() || this.ticksExisted % 200 != 0)
				return;
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 1.5F, 1.4F);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.ANGRY_VILLAGER, this.getPosX(), this.getPosY() + 2.3, this.getPosZ(), 6, 0.4, 0.2, 0.4, 0);
			for (RatTribuEntity r : this.world.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(16, 6, 16), r -> memeCamp(r))) {
				r.addPotionEffect(new EffectInstance(Effects.STRENGTH, 160, 0));
				r.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 160, 0));
				if (r.getAttackTarget() == null)
					r.setAttackTarget(this.getAttackTarget());
			}
		}

		@Override
		protected float getSoundPitch() {
			return 0.5F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.08F;
		}
	}

	// ================================================================== monture du chef : rat geant (le joueur peut l'avoir : raton de monte)
	public static class Monture extends RatTribuEntity {
		public Monture(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.stepHeight = 1.1F;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.3, 1.8));
		}

		@Override
		public String nomFamilier() {
			return "Ton rat géant";
		}

		@Override
		public String[] nomsModes() {
			return new String[]{"Me suivre", "Me suivre (de près)", "Rester ici", "Se promener"};
		}

		@Override
		protected boolean peutEtreMonte() {
			return true;
		}

		/** Le siege : le bassin du chef (ou du joueur) pose sur la selle. */
		@Override
		public double getMountedYOffset() {
			return 0.7D;
		}

		@Override
		public void updatePassenger(Entity passager) {
			if (!this.isPassenger(passager))
				return;
			double y = passager instanceof PlayerEntity ? 1.22 : getMountedYOffset();
			passager.setPosition(this.getPosX(), this.getPosY() + y + passager.getYOffset(), this.getPosZ());
		}

		@Nullable
		@Override
		public Entity getControllingPassenger() {
			return this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
		}

		@Override
		public boolean canBeSteered() {
			Entity e = getControllingPassenger();
			return e instanceof PlayerEntity && this.isOwner((LivingEntity) e);
		}

		/** Monte par son maitre : il court la ou le joueur regarde, Espace pour sauter (tres haut). */
		@Override
		public void travel(Vector3d mouvement) {
			if (this.isAlive() && this.isBeingRidden() && this.canBeSteered()) {
				LivingEntity c = (LivingEntity) this.getControllingPassenger();
				this.rotationYaw = c.rotationYaw;
				this.prevRotationYaw = this.rotationYaw;
				this.rotationPitch = c.rotationPitch * 0.5F;
				this.setRotation(this.rotationYaw, this.rotationPitch);
				this.renderYawOffset = this.rotationYaw;
				this.rotationYawHead = this.rotationYaw;
				float avant = c.moveForward, cote = c.moveStrafing * 0.5F;
				if (avant < 0)
					avant *= 0.4F;
				if (this.canPassengerSteer()) {
					if (this.world.isRemote && net.mcreator.lemopemod.dragon.DragonTouches.monter() && this.onGround) {
						Vector3d m = this.getMotion();
						this.setMotion(m.x, 0.72, m.z);
						this.isAirBorne = true;
					}
					this.setAIMoveSpeed((float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * (c.isSprinting() ? 1.6F : 1.25F));
					super.travel(new Vector3d(cote, mouvement.y, avant));
				} else
					this.setMotion(Vector3d.ZERO);
				return;
			}
			super.travel(mouvement);
		}

		@Override
		public boolean onLivingFall(float distance, float multiplier) {
			return super.onLivingFall(Math.max(0, distance - 4), multiplier);
		}

		/** Elle suit la cible de son cavalier. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote)
				return;
			Entity cavalier = this.getControllingPassenger();
			if (cavalier instanceof RatTribuEntity) {
				LivingEntity c = ((RatTribuEntity) cavalier).getAttackTarget();
				if (c != null && c.isAlive() && this.getAttackTarget() != c)
					this.setAttackTarget(c);
			}
		}

		@Override
		protected float getSoundPitch() {
			return 0.42F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.08F;
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return SoundEvents.ENTITY_HOGLIN_AMBIENT;
		}
	}

	// ================================================================== vautour de guerre : monture volante de la tribu
	public static class Vautour extends RatTribuEntity {
		private static final net.minecraft.network.datasync.DataParameter<Boolean> VOL = net.minecraft.network.datasync.EntityDataManager
				.createKey(Vautour.class, net.minecraft.network.datasync.DataSerializers.BOOLEAN);
		private int enLAir;

		public Vautour(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.moveController = new net.minecraft.entity.ai.controller.FlyingMovementController(this, 12, false);
			this.experienceValue = 20;
		}

		@Override
		protected net.minecraft.pathfinding.PathNavigator createNavigator(World world) {
			net.minecraft.pathfinding.FlyingPathNavigator n = new net.minecraft.pathfinding.FlyingPathNavigator(this, world);
			n.setCanOpenDoors(false);
			n.setCanSwim(false);
			n.setCanEnterDoors(true);
			return n;
		}

		@Override
		protected void registerData() {
			super.registerData();
			this.dataManager.register(VOL, false);
		}

		public boolean enVol() {
			return this.dataManager.get(VOL);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			butsDeVol();
		}

		/**
		 * Minecraft coupe les buts de deplacement d'une monture dirigee par un mob : le vautour se laissait alors piloter
		 * par le rat (qui marche au sol) et restait par terre. Avec un rat sur le dos, c'est le vautour qui vole et combat.
		 */
		@Override
		protected void updateMovementGoalFlags() {
			super.updateMovementGoalFlags();
			if (!(this.getControllingPassenger() instanceof PlayerEntity)) {
				this.goalSelector.setFlag(Goal.Flag.MOVE, true);
				this.goalSelector.setFlag(Goal.Flag.JUMP, true);
				this.goalSelector.setFlag(Goal.Flag.LOOK, true);
			}
		}

		protected void butsDeVol() {
			this.goalSelector.addGoal(2, new Piquer(this));
			this.goalSelector.addGoal(5, new net.minecraft.entity.ai.goal.WaterAvoidingRandomFlyingGoal(this, 1.0) {
				@Override
				public boolean shouldExecute() {
					return (sauvage() || getMode() == 3) && !isBeingRidden() && super.shouldExecute();
				}
			});
		}

		@Override
		public String nomFamilier() {
			return "Ton vautour messager";
		}

		// ------------------------------------------------------------------ coffre (le vautour messager porte un petit coffre)
		protected final net.minecraft.inventory.Inventory coffre = new net.minecraft.inventory.Inventory(27);

		/** Rangees de coffre ouvertes (1 rangee = 9 cases). */
		protected int rangeesCoffre() {
			return 1;
		}

		protected String nomCoffre() {
			return "Coffre du vautour messager";
		}

		/** Accroupi + clic droit (le maitre) : ouvre le coffre. */
		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			if (!sauvage() && isOwner(joueur) && joueur.isSecondaryUseActive() && rangeesCoffre() > 0) {
				if (!this.world.isRemote) {
					final int r = rangeesCoffre();
					net.minecraft.inventory.container.ContainerType<?> t = r >= 3 ? net.minecraft.inventory.container.ContainerType.GENERIC_9X3
							: net.minecraft.inventory.container.ContainerType.GENERIC_9X1;
					joueur.openContainer(new net.minecraft.inventory.container.SimpleNamedContainerProvider(
							(id, inv, p) -> new net.minecraft.inventory.container.ChestContainer(t, id, inv, this.coffre, r >= 3 ? 3 : 1),
							new net.minecraft.util.text.StringTextComponent(nomCoffre())));
					this.world.playSound(null, this.getPosition(), SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.NEUTRAL, 0.8F, 1.0F);
				}
				return ActionResultType.func_233537_a_(this.world.isRemote);
			}
			return super.func_230254_b_(joueur, main);
		}

		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			net.minecraft.nbt.ListNBT l = new net.minecraft.nbt.ListNBT();
			for (int i = 0; i < this.coffre.getSizeInventory(); i++) {
				ItemStack st = this.coffre.getStackInSlot(i);
				if (!st.isEmpty()) {
					CompoundNBT t = new CompoundNBT();
					t.putByte("Slot", (byte) i);
					st.write(t);
					l.add(t);
				}
			}
			nbt.put("Coffre", l);
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			net.minecraft.nbt.ListNBT l = nbt.getList("Coffre", 10);
			for (int i = 0; i < l.size(); i++) {
				CompoundNBT t = l.getCompound(i);
				int k = t.getByte("Slot") & 255;
				if (k < this.coffre.getSizeInventory())
					this.coffre.setInventorySlotContents(k, ItemStack.read(t));
			}
		}

		@Override
		protected void dropInventory() {
			super.dropInventory();
			net.minecraft.inventory.InventoryHelper.dropInventoryItems(this.world, this, this.coffre);
		}

		@Override
		protected boolean peutEtreMonte() {
			return true;
		}

		@Override
		protected String animAttaque() {
			return enVol() ? "pique" : "attack";
		}

		@Override
		public boolean onLivingFall(float distance, float multiplier) {
			return false;
		}

		@Override
		protected void updateFallState(double y, boolean onGround, net.minecraft.block.BlockState state, BlockPos pos) {
		}

		@Override
		public double getMountedYOffset() {
			return 1.42D;
		}

		@Override
		public void updatePassenger(Entity passager) {
			if (!this.isPassenger(passager))
				return;
			double y = passager instanceof PlayerEntity ? 1.78 : getMountedYOffset();
			float a = this.renderYawOffset * ((float) Math.PI / 180F);
			passager.setPosition(this.getPosX() + MathHelper.sin(a) * 0.15, this.getPosY() + y + passager.getYOffset(), this.getPosZ() - MathHelper.cos(a) * 0.15);
		}

		@Nullable
		@Override
		public Entity getControllingPassenger() {
			return this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
		}

		@Override
		public boolean canBeSteered() {
			Entity e = getControllingPassenger();
			return e instanceof PlayerEntity && this.isOwner((LivingEntity) e);
		}

		/** Monte par le joueur : au sol il marche, Espace pour s'envoler ; en vol il va ou tu regardes, Espace monte, Ctrl descend. */
		@Override
		public void travel(Vector3d mouvement) {
			if (this.isAlive() && this.isBeingRidden() && this.canBeSteered()) {
				LivingEntity c = (LivingEntity) this.getControllingPassenger();
				this.rotationYaw = c.rotationYaw;
				this.prevRotationYaw = this.rotationYaw;
				this.rotationPitch = c.rotationPitch * 0.5F;
				this.setRotation(this.rotationYaw, this.rotationPitch);
				this.renderYawOffset = this.rotationYaw;
				this.rotationYawHead = this.rotationYaw;
				float avant = c.moveForward, cote = c.moveStrafing * 0.5F;
				if (avant < 0)
					avant *= 0.4F;
				if (!this.canPassengerSteer()) {
					this.setMotion(Vector3d.ZERO);
					return;
				}
				boolean monter = this.world.isRemote && net.mcreator.lemopemod.dragon.DragonTouches.monter();
				boolean descendre = this.world.isRemote && net.mcreator.lemopemod.dragon.DragonTouches.descendre();
				if (this.onGround && !monter) {
					this.setNoGravity(false);
					this.setAIMoveSpeed((float) this.getAttributeValue(Attributes.MOVEMENT_SPEED));
					super.travel(new Vector3d(cote, mouvement.y, avant));
					return;
				}
				this.setNoGravity(true);
				this.fallDistance = 0;
				double vitesse = c.isSprinting() ? 1.15 : 0.8;
				Vector3d regard = c.getLookVec();
				double vy = monter ? 0.5 : descendre ? -0.55 : avant > 0 ? regard.y * vitesse * avant : -0.03;
				float yaw = this.rotationYaw * ((float) Math.PI / 180F);
				double fx = -MathHelper.sin(yaw), fz = MathHelper.cos(yaw);
				double vx = fx * vitesse * avant + fz * vitesse * cote;
				double vz = fz * vitesse * avant - fx * vitesse * cote;
				Vector3d m = this.getMotion();
				this.setMotion(m.x * 0.65 + vx * 0.35, m.y * 0.5 + vy * 0.5, m.z * 0.65 + vz * 0.35);
				this.move(net.minecraft.entity.MoverType.SELF, this.getMotion());
				return;
			}
			if (!(this.moveController instanceof net.minecraft.entity.ai.controller.FlyingMovementController) || this.onGround && !this.isBeingRidden())
				this.setNoGravity(false);
			super.travel(mouvement);
		}

		@Override
		public void livingTick() {
			super.livingTick();
			// planer doucement quand il tombe
			Vector3d m = this.getMotion();
			if (!this.onGround && m.y < -0.08 && !this.hasNoGravity())
				this.setMotion(m.x, m.y * 0.6, m.z);
			if (this.world.isRemote)
				return;
			this.enLAir = this.onGround || this.isInWater() ? 0 : this.enLAir + 1;
			this.dataManager.set(VOL, this.enLAir > 4);
			Entity cavalier = this.getControllingPassenger();
			if (cavalier instanceof RatTribuEntity) {
				LivingEntity c = ((RatTribuEntity) cavalier).getAttackTarget();
				if (c != null && c.isAlive() && this.getAttackTarget() != c)
					this.setAttackTarget(c);
			}
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if (reason != SpawnReason.MOB_SUMMONED && reason != SpawnReason.BREEDING)
				equipage(world, difficulty);
			return r;
		}

		/** Un rat tireur le chevauche (mousquetaire ou chaman). */
		protected void equipage(IServerWorld world, DifficultyInstance difficulty) {
			{
				RatTribuEntity cav = (this.rand.nextBoolean() ? RatsTribu.mousquetaire : RatsTribu.chaman).create(world.getWorld());
				if (cav != null) {
					cav.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0F);
					cav.onInitialSpawn(world, difficulty, SpawnReason.JOCKEY, null, null);
					cav.setVariante(this.getVariante());
					// le monde ajoute le vautour avec son cavalier
					cav.startRiding(this);
				}
			}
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
			return 0.55F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.08F;
		}

		@Override
		protected boolean estEnVol() {
			return enVol();
		}

		@Override
		protected String animVol() {
			return this.getMotion().y < -0.06 ? "plane" : "vol";
		}
	}

	/** Le vautour monte au-dessus de sa proie puis pique sur elle, serres en avant. */
	static class Piquer extends Goal {
		private final Vautour v;
		private boolean plonge;
		private int attente;

		Piquer(Vautour v) {
			this.v = v;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			LivingEntity c = this.v.getAttackTarget();
			return c != null && c.isAlive() && !(this.v.getControllingPassenger() instanceof PlayerEntity);
		}

		@Override
		public void startExecuting() {
			this.plonge = false;
			this.attente = 0;
		}

		@Override
		public void tick() {
			LivingEntity c = this.v.getAttackTarget();
			if (c == null)
				return;
			// le rat sur son dos demande un chemin au sol (son navigateur est celui du vautour) : on l'ignore
			this.v.getNavigator().clearPath();
			this.v.getLookController().setLookPositionWithEntity(c, 30F, 30F);
			if (this.attente > 0) {
				this.attente--;
				this.v.getMoveHelper().setMoveTo(c.getPosX() + 6, c.getPosY() + 9, c.getPosZ() + 6, 1.0);
				return;
			}
			double dh = Math.sqrt(Math.pow(this.v.getPosX() - c.getPosX(), 2) + Math.pow(this.v.getPosZ() - c.getPosZ(), 2));
			if (!this.plonge) {
				this.v.getMoveHelper().setMoveTo(c.getPosX(), c.getPosY() + 8, c.getPosZ(), 1.2);
				if (dh < 4 && this.v.getPosY() > c.getPosY() + 5)
					this.plonge = true;
				return;
			}
			this.v.getMoveHelper().setMoveTo(c.getPosX(), c.getPosYHeight(0.5), c.getPosZ(), 2.0);
			if (this.v.getDistanceSq(c) < 6.5) {
				this.v.swingArm(Hand.MAIN_HAND);
				this.v.attackEntityAsMob(c);
				this.plonge = false;
				this.attente = 50;
			} else if (this.v.getPosY() < c.getPosY() - 1)
				this.plonge = false;
		}
	}
}
