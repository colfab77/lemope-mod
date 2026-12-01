package net.mcreator.lemopemod.porcin;

import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.material.Material;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.outils.MeleeSur;
import net.mcreator.lemopemod.invocation.CoffreCarrosse;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Les betes du clan porcin (modeles : outils/porcins/sanglier.py, mastodonte.py, traineau.py).
 * Chacune a 4 pelages et 3 configurations (sauvage, sellee, sellee avec coffres) ; l'oeuf en tire une au hasard.
 */
public class PorcinBetes {

	/** Une bete du clan (sanglier de guerre, mastodonte, traineau) ? */
	public static boolean estDuClan(@Nullable Entity e) {
		return e instanceof Bete || e instanceof Traineau;
	}

	/** Les betes et le clan font camp commun tant qu'ils sont sauvages. */
	static boolean campDuClan(RatTribuEntity moi, @Nullable Entity e) {
		return e instanceof RatTribuEntity && moi.sauvage() && ((RatTribuEntity) e).sauvage() && (e instanceof PorcinEntity || estDuClan(e));
	}

	/** Configuration au hasard a l'apparition : nue, sellee, ou sellee avec coffres. */
	static void equipementAuHasard(MontureTribu b) {
		int c = b.getRNG().nextInt(3);
		if (c > 0)
			b.poserSelle(c == 2);
	}

	/** Coup au corps a corps a longue portee (les grosses betes). */
	static class Frapper extends MeleeSur {
		private final double portee;

		Frapper(MontureTribu b, double vitesse, double portee) {
			super(b, vitesse, true);
			this.portee = portee;
		}

		@Override
		protected double getAttackReachSqr(LivingEntity cible) {
			return this.portee * this.portee + cible.getWidth();
		}
	}

	/** Base commune du sanglier et du mastodonte. */
	abstract static class Bete extends MontureTribu {
		Bete(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			setVariante(this.rand.nextInt(4));
			if (reason == SpawnReason.SPAWN_EGG || reason == SpawnReason.COMMAND || reason == SpawnReason.SPAWNER)
				equipementAuHasard(this);
			return r;
		}

		@Override
		public boolean memeCamp(@Nullable Entity e) {
			if (e instanceof RatTribuEntity && sauvage() && ((RatTribuEntity) e).sauvage())
				return campDuClan(this, e);
			return super.memeCamp(e);
		}

		@Override
		protected void appelerLaTribu(LivingEntity agresseur) {
			if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
				return;
			List<RatTribuEntity> autour = this.world.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(18, 8, 18),
					f -> f != this && campDuClan(this, f) && f.getAttackTarget() == null);
			for (RatTribuEntity f : autour)
				f.setAttackTarget(agresseur);
		}

		/** Monte et lance a pleine vitesse, il embroche ce qui se trouve devant lui. */
		protected void charge(double avant, double rayon, float degats, double force) {
			if (this.world.isRemote || this.ticksExisted % 5 != 0 || !this.isBeingRidden())
				return;
			double dx = this.getPosX() - this.prevPosX, dz = this.getPosZ() - this.prevPosZ;
			if (dx * dx + dz * dz < 0.06)
				return;
			float r = this.renderYawOffset * ((float) Math.PI / 180F);
			double cx = this.getPosX() - MathHelper.sin(r) * avant, cz = this.getPosZ() + MathHelper.cos(r) * avant;
			AxisAlignedBB zone = new AxisAlignedBB(cx - rayon, this.getPosY(), cz - rayon, cx + rayon, this.getPosY() + 2.5, cz + rayon);
			for (LivingEntity l : this.world.getEntitiesWithinAABB(LivingEntity.class, zone,
					l -> l != this && !this.isPassenger(l) && !memeCamp(l) && !(l instanceof PlayerEntity && ((PlayerEntity) l).isCreative()))) {
				if (l.attackEntityFrom(DamageSource.causeMobDamage(this), degats)) {
					l.addVelocity(-MathHelper.sin(r) * force, 0.4, MathHelper.cos(r) * force);
					l.velocityChanged = true;
				}
			}
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok) {
				// coup de defenses : la cible est projetee
				float r = this.renderYawOffset * ((float) Math.PI / 180F);
				cible.addVelocity(-MathHelper.sin(r) * 0.8, 0.45, MathHelper.cos(r) * 0.8);
				cible.velocityChanged = true;
			}
			return ok;
		}
	}

	// ================================================================== sanglier de guerre : grand comme un rhinoceros
	public static class SanglierGuerre extends Bete {
		public SanglierGuerre(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.stepHeight = 1.2F;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(1, new Frapper(this, 1.35, 2.6));
		}

		@Override
		protected String nomEspece() {
			return "sanglier de guerre";
		}

		@Override
		public String nomFamilier() {
			return "Ton sanglier de guerre";
		}

		@Override
		protected double siege() {
			return 2.05D;
		}

		@Override
		public void livingTick() {
			super.livingTick();
			charge(2.4, 1.3, 7F, 1.1);
		}

		@Override
		protected void dropSpecialItems(DamageSource source, int looting, boolean recentlyHit) {
			super.dropSpecialItems(source, looting, recentlyHit);
			this.entityDropItem(new ItemStack(this.isBurning() ? Items.COOKED_PORKCHOP : Items.PORKCHOP, 3 + this.rand.nextInt(3 + looting)));
			this.entityDropItem(new ItemStack(Items.LEATHER, 1 + this.rand.nextInt(2 + looting)));
		}
	}

	// ================================================================== mastodonte : mammouth de guerre, tour sur le dos
	public static class Mastodonte extends Bete {
		public Mastodonte(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.stepHeight = 1.6F;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(1, new Frapper(this, 1.2, 4.2));
		}

		@Override
		protected String nomEspece() {
			return "mastodonte";
		}

		@Override
		public String nomFamilier() {
			return "Ton mastodonte";
		}

		@Override
		protected String conseilApprivoise() {
			return "Selle en main pour lui poser sa tour de guerre (3 places), puis clic droit pour y monter. Coffre en main pour la cargaison.";
		}

		/** Il mange du ble et du foin, pas de viande. */
		private static boolean fourrage(ItemStack s) {
			return s.getItem() == Items.WHEAT || s.getItem() == Items.HAY_BLOCK;
		}

		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			ItemStack s = joueur.getHeldItem(main);
			boolean serveur = !this.world.isRemote;
			if (estViande(s))
				return ActionResultType.PASS;
			if (fourrage(s)) {
				if (sauvage()) {
					if (serveur) {
						if (!joueur.abilities.isCreativeMode)
							s.shrink(1);
						if (this.rand.nextInt(s.getItem() == Items.HAY_BLOCK ? 2 : 6) == 0) {
							apprivoiser(joueur);
							particules(ParticleTypes.HEART, 16);
							joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "Mastodonte apprivoisé ! " + TextFormatting.WHITE + conseilApprivoise()),
									true);
						} else {
							particules(ParticleTypes.SMOKE, 10);
							joueur.sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "Il mâche, méfiant… encore du foin ?"), true);
						}
					}
					return ActionResultType.func_233537_a_(!serveur);
				}
				if (isOwner(joueur) && this.getHealth() < this.getMaxHealth()) {
					if (serveur) {
						this.heal(s.getItem() == Items.HAY_BLOCK ? 20 : 4);
						if (!joueur.abilities.isCreativeMode)
							s.shrink(1);
						particules(ParticleTypes.HAPPY_VILLAGER, 8);
					}
					return ActionResultType.func_233537_a_(!serveur);
				}
			}
			// la tour accueille aussi les amis du maitre
			if (!sauvage() && aSelle() && s.isEmpty() && !joueur.isSecondaryUseActive() && this.isBeingRidden() && canFitPassenger(joueur)) {
				if (serveur)
					joueur.startRiding(this);
				return ActionResultType.func_233537_a_(!serveur);
			}
			return super.func_230254_b_(joueur, main);
		}

		@Override
		protected boolean canFitPassenger(Entity passager) {
			return this.getPassengers().size() < (aSelle() ? 3 : 1);
		}

		@Override
		protected double siege() {
			return 5.15D;
		}

		@Override
		public void updatePassenger(Entity passager) {
			if (!this.isPassenger(passager))
				return;
			int i = this.getPassengers().indexOf(passager);
			double avance = i == 0 ? -0.25 : i == 1 ? -1.0 : 0.5;
			double cote = i == 0 ? 0 : i == 1 ? 0.55 : -0.55;
			float r = this.renderYawOffset * ((float) Math.PI / 180F);
			double fx = -MathHelper.sin(r), fz = MathHelper.cos(r);
			passager.setPosition(this.getPosX() + fx * avance - fz * cote, this.getPosY() + this.getMountedYOffset() + passager.getYOffset(),
					this.getPosZ() + fz * avance + fx * cote);
		}

		@Override
		public void livingTick() {
			super.livingTick();
			charge(3.6, 2.2, 10F, 1.6);
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return SoundEvents.ENTITY_RAVAGER_AMBIENT;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_RAVAGER_HURT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_RAVAGER_DEATH;
		}

		@Override
		protected float getSoundPitch() {
			return 0.45F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F;
		}

		@Override
		protected void dropSpecialItems(DamageSource source, int looting, boolean recentlyHit) {
			super.dropSpecialItems(source, looting, recentlyHit);
			this.entityDropItem(new ItemStack(this.isBurning() ? Items.COOKED_BEEF : Items.BEEF, 5 + this.rand.nextInt(4 + looting)));
			this.entityDropItem(new ItemStack(Items.LEATHER, 3 + this.rand.nextInt(3 + looting)));
			this.entityDropItem(new ItemStack(Items.BONE, 2 + this.rand.nextInt(3)));
		}
	}

	// ================================================================== traineau de guerre : os, cuir et chair, tire par deux sangliers
	public static class Traineau extends MontureTribu {
		public Traineau(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.stepHeight = 1.1F;
		}

		/** Pas d'intelligence : il ne bouge que si on le pilote. */
		@Override
		protected void registerGoals() {
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			setVariante(this.rand.nextInt(4));
			equipementAuHasard(this);
			return r;
		}

		@Override
		public boolean memeCamp(@Nullable Entity e) {
			if (e instanceof RatTribuEntity && sauvage() && ((RatTribuEntity) e).sauvage())
				return campDuClan(this, e);
			return super.memeCamp(e);
		}

		@Override
		protected boolean monteParTous() {
			return true;
		}

		@Override
		protected boolean peutEtreMonte() {
			return true;
		}

		@Override
		protected String nomEspece() {
			return "traîneau";
		}

		@Override
		public String nomFamilier() {
			return "Ton traîneau de guerre";
		}

		@Override
		protected double siege() {
			return 0.85D;
		}

		/** Un pilote ; deux places en traineau de raid, trois en traineau de butin. */
		@Override
		protected boolean canFitPassenger(Entity passager) {
			return this.getPassengers().size() < (aCoffre() ? 3 : aSelle() ? 2 : 1);
		}

		@Override
		public void updatePassenger(Entity passager) {
			if (!this.isPassenger(passager))
				return;
			int i = this.getPassengers().indexOf(passager);
			double avance = i == 0 ? -1.9 : i == 1 ? -1.2 : -0.4;
			double cote = i == 0 ? 0 : i == 1 ? -0.5 : 0.4;
			float r = this.renderYawOffset * ((float) Math.PI / 180F);
			double fx = -MathHelper.sin(r), fz = MathHelper.cos(r);
			passager.setPosition(this.getPosX() + fx * avance - fz * cote, this.getPosY() + this.getMountedYOffset() + passager.getYOffset(),
					this.getPosZ() + fz * avance + fx * cote);
		}

		/** Glisse vite sur la neige et la glace, peine ailleurs ; lance, les sangliers embrochent ce qui est devant. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote)
				return;
			if (this.ticksExisted % 5 == 0) {
				BlockState ici = this.world.getBlockState(this.getPosition());
				BlockState sol = this.world.getBlockState(this.getPosition().down());
				boolean glisse = neige(ici) || neige(sol);
				this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(glisse ? 0.36D : 0.2D);
				double dx = this.getPosX() - this.prevPosX, dz = this.getPosZ() - this.prevPosZ;
				if (this.isBeingRidden() && dx * dx + dz * dz > 0.05) {
					float r = this.renderYawOffset * ((float) Math.PI / 180F);
					double cx = this.getPosX() - MathHelper.sin(r) * 4.6, cz = this.getPosZ() + MathHelper.cos(r) * 4.6;
					AxisAlignedBB zone = new AxisAlignedBB(cx - 2.0, this.getPosY(), cz - 2.0, cx + 2.0, this.getPosY() + 2.4, cz + 2.0);
					for (LivingEntity l : this.world.getEntitiesWithinAABB(LivingEntity.class, zone,
							l -> l != this && !this.isPassenger(l) && !(l instanceof PlayerEntity && ((PlayerEntity) l).isCreative()))) {
						if (l.attackEntityFrom(DamageSource.causeMobDamage(this), 6F)) {
							l.addVelocity(-MathHelper.sin(r) * 1.0, 0.45, MathHelper.cos(r) * 1.0);
							l.velocityChanged = true;
						}
					}
				}
			}
		}

		private static boolean neige(BlockState s) {
			Material m = s.getMaterial();
			return m == Material.SNOW || m == Material.SNOW_BLOCK || m == Material.ICE || m == Material.PACKED_ICE;
		}

		/** Clic droit : un coffre ajoute la cargaison ; Maj + clic droit l'ouvre ; sinon on monte (tout le monde). */
		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			ItemStack s = joueur.getHeldItem(main);
			boolean serveur = !this.world.isRemote;
			if (s.getItem() == Items.CHEST && !aCoffre()) {
				if (serveur) {
					poserSelle(true);
					if (!joueur.abilities.isCreativeMode)
						s.shrink(1);
					this.playSound(SoundEvents.BLOCK_WOOD_PLACE, 1F, 0.9F);
					joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "Butin arrimé : 3 places et un coffre (Maj + clic droit)."), true);
				}
				return ActionResultType.func_233537_a_(!serveur);
			}
			if (joueur.isSecondaryUseActive() && s.isEmpty() && aCoffre()) {
				if (serveur)
					CoffreCarrosse.ouvrir(joueur, this, "Butin du traîneau");
				return ActionResultType.func_233537_a_(!serveur);
			}
			if (s.isEmpty() && !joueur.isSecondaryUseActive() && canFitPassenger(joueur)) {
				if (serveur) {
					if (this.getPassengers().isEmpty())
						joueur.rotationYaw = this.rotationYaw;
					joueur.startRiding(this);
				}
				return ActionResultType.func_233537_a_(!serveur);
			}
			return ActionResultType.PASS;
		}

		@Override
		public boolean canBePushed() {
			return false;
		}

		@Override
		public boolean canDespawn(double distance) {
			return false;
		}

		@Override
		public void playAmbientSound() {
			if (!this.world.isRemote && this.rand.nextInt(2) == 0)
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_HOGLIN_AMBIENT, SoundCategory.NEUTRAL, 1F, 0.6F);
		}

		@Override
		protected void dropSpecialItems(DamageSource source, int looting, boolean recentlyHit) {
			super.dropSpecialItems(source, looting, recentlyHit);
			this.entityDropItem(new ItemStack(Items.PORKCHOP, 4 + this.rand.nextInt(4)));
			this.entityDropItem(new ItemStack(Items.BONE, 4 + this.rand.nextInt(4)));
			this.entityDropItem(new ItemStack(Items.LEATHER, 2 + this.rand.nextInt(3)));
		}
	}
}
