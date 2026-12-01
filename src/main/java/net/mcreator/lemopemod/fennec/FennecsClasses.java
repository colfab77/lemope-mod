package net.mcreator.lemopemod.fennec;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.rat.RatTribuEntity;

import javax.annotation.Nullable;

/** Les metiers du clan des fennecs : eclaireur, pisteur, trappeur, marchand, chef de caravane. */
public class FennecsClasses {

	/** Corps a corps avec une portee reglable. */
	static class Frapper extends net.mcreator.lemopemod.outils.MeleeSur {
		private final double portee;

		Frapper(RatTribuEntity f, double vitesse, double portee) {
			super(f, vitesse, true);
			this.portee = portee;
		}

		@Override
		protected double getAttackReachSqr(LivingEntity cible) {
			return this.portee * this.portee + cible.getWidth();
		}
	}

	/** Tire un projectile (fleche, javelot, bolas) vers la cible. */
	static AbstractArrowEntity tirer(LivingEntity tireur, LivingEntity cible, double degats, float vitesse, float imprecision, @Nullable EffectInstance effet) {
		ArrowEntity a = new ArrowEntity(tireur.world, tireur);
		if (effet != null)
			a.addEffect(effet);
		a.setDamage(degats);
		a.pickupStatus = AbstractArrowEntity.PickupStatus.DISALLOWED;
		double dx = cible.getPosX() - tireur.getPosX();
		double dy = cible.getPosYHeight(0.33) - a.getPosY();
		double dz = cible.getPosZ() - tireur.getPosZ();
		double d = MathHelper.sqrt(dx * dx + dz * dz);
		a.shoot(dx, dy + d * 0.2, dz, vitesse, imprecision);
		tireur.world.addEntity(a);
		return a;
	}

	// ================================================================== eclaireur : arc en corne, voit tres loin, donne l'alerte
	public static class Eclaireur extends FennecEntity implements IRangedAttackMob {
		public Eclaireur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if ((reason == SpawnReason.NATURAL || reason == SpawnReason.STRUCTURE) && this.rand.nextFloat() < 0.3F)
				monter(world, difficulty, FennecsClan.gerboise, false);
			return r;
		}

		@Override
		protected boolean embusqueur() {
			return true;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 34, 20F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			this.world.setEntityState(this, ANIM_SORT);
			tirer(this, cible, 3.0, 1.7F, 6.0F, null);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_SKELETON_SHOOT, SoundCategory.HOSTILE, 1F, 1.2F);
		}

		/** Quand il repere une cible, il glapit et tout le clan autour accourt. */
		@Override
		public void setAttackTarget(@Nullable LivingEntity cible) {
			boolean nouveau = cible != null && cible != this.getAttackTarget();
			super.setAttackTarget(cible);
			if (nouveau && !this.world.isRemote && sauvage()) {
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_FOX_SCREECH, SoundCategory.HOSTILE, 1.6F, 1.0F);
				appelerLaTribu(cible);
			}
		}
	}

	// ================================================================== pisteur : masque d'os, javelots, bolas, voleur
	public static class Pisteur extends FennecEntity {
		private int bolas;

		public Pisteur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected boolean embusqueur() {
			return true;
		}

		@Override
		protected boolean voleur() {
			return true;
		}

		@Override
		protected String animAttaque() {
			return "attack_dague";
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.35, 1.8));
		}

		/** A mi-distance, il lance ses bolas : la cible est ralentie, puis il fond sur elle. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote)
				return;
			LivingEntity c = this.getAttackTarget();
			if (this.bolas > 0)
				this.bolas--;
			if (c == null || this.bolas > 0 || !this.canEntityBeSeen(c))
				return;
			double d = this.getDistanceSq(c);
			if (d > 25 && d < 196) {
				this.bolas = 100;
				this.world.setEntityState(this, ANIM_SORT);
				tirer(this, c, 2.0, 1.4F, 4.0F, new EffectInstance(Effects.SLOWNESS, 70, 2));
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_SNOWBALL_THROW, SoundCategory.HOSTILE, 1F, 0.6F);
			}
		}
	}

	// ================================================================== trappeur : filet leste, couteau a depecer
	public static class Trappeur extends FennecEntity {
		private int filet = 40;

		public Trappeur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected String animAttaque() {
			return "attack_dague";
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.25, 1.7));
		}

		/** Il jette son filet : la proie est immobilisee quelques secondes. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote)
				return;
			if (this.filet > 0)
				this.filet--;
			LivingEntity c = this.getAttackTarget();
			if (c == null || this.filet > 0 || !this.canEntityBeSeen(c) || this.getDistanceSq(c) > 100 || this.getDistanceSq(c) < 4)
				return;
			this.filet = 160;
			this.world.setEntityState(this, ANIM_SORT);
			ServerWorld sw = (ServerWorld) this.world;
			Vector3d a = this.getPositionVec().add(0, 1.2, 0), b = c.getPositionVec().add(0, c.getHeight() * 0.6, 0);
			for (double k = 0; k <= 1.0; k += 0.1) {
				Vector3d p = a.add(b.subtract(a).scale(k));
				sw.spawnParticle(ParticleTypes.CRIT, p.x, p.y + Math.sin(k * Math.PI) * 0.8, p.z, 1, 0, 0, 0, 0);
			}
			c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 6));
			c.addPotionEffect(new EffectInstance(Effects.MINING_FATIGUE, 60, 1));
			sw.spawnParticle(ParticleTypes.ITEM_SNOWBALL, c.getPosX(), c.getPosY() + 1, c.getPosZ(), 20, 0.5, 0.6, 0.5, 0.05);
			this.world.playSound(null, c.getPosition(), SoundEvents.BLOCK_WOOL_PLACE, SoundCategory.HOSTILE, 1.3F, 0.7F);
			if (c instanceof PlayerEntity)
				((PlayerEntity) c).sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "Tu es pris dans un filet !"), true);
		}

		/** Une chance de laisser sa cage de capture. */
		@Override
		protected void dropSpecialItems(net.minecraft.util.DamageSource source, int looting, boolean recentlyHit) {
			super.dropSpecialItems(source, looting, recentlyHit);
			if (recentlyHit && this.rand.nextInt(4) <= looting)
				this.entityDropItem(new ItemStack(FennecsClan.cage));
		}
	}

	// ================================================================== marchand : achete les monstres captures, vend cages et oeufs
	public static class Marchand extends FennecEntity {
		public static final int PRIX_CAGE = 3, PRIX_OEUF = 24;

		public Marchand(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if ((reason == SpawnReason.NATURAL || reason == SpawnReason.STRUCTURE) && this.rand.nextFloat() < 0.5F)
				monter(world, difficulty, FennecsClan.scarabee, true);
			return r;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.1, 1.6));
		}

		@Override
		public boolean canDespawn(double distance) {
			return false;
		}

		private void dire(PlayerEntity p, String s) {
			p.sendStatusMessage(new StringTextComponent(s), false);
		}

		@Override
		public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
			if (!sauvage() || this.getAttackTarget() == joueur)
				return super.func_230254_b_(joueur, main);
			ItemStack s = joueur.getHeldItem(main);
			if (this.world.isRemote)
				return ActionResultType.SUCCESS;
			// 1. il achete une bete capturee
			if (s.getItem() == FennecsClan.cagePleine) {
				int prix = CageDeCapture.valeur(s);
				s.shrink(1);
				joueur.inventory.placeItemBackInInventory(this.world, new ItemStack(Items.EMERALD, prix));
				joueur.inventory.placeItemBackInInventory(this.world, new ItemStack(FennecsClan.cage));
				dire(joueur, TextFormatting.GOLD + "Le marchand : " + TextFormatting.WHITE + "« Belle prise ! " + prix + " émeraudes, et je te rends la cage. »");
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 1F, 1.5F);
				return ActionResultType.CONSUME;
			}
			// 2. il vend : cage (clic droit), oeuf de scorpion (accroupi)
			if (s.getItem() == Items.EMERALD) {
				int prix = joueur.isSecondaryUseActive() ? PRIX_OEUF : PRIX_CAGE;
				if (s.getCount() < prix) {
					dire(joueur, TextFormatting.GOLD + "Le marchand : " + TextFormatting.WHITE + "« Il m'en faut " + prix + ". »");
					return ActionResultType.CONSUME;
				}
				s.shrink(prix);
				ItemStack vendu = joueur.isSecondaryUseActive() ? new ItemStack(this.rand.nextBoolean() ? FennecsClan.oeufOs : FennecsClan.oeufBraise)
						: new ItemStack(FennecsClan.cage);
				joueur.inventory.placeItemBackInInventory(this.world, vendu);
				dire(joueur, TextFormatting.GOLD + "Le marchand : " + TextFormatting.WHITE + "« Marché conclu. »");
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 1F, 1.5F);
				return ActionResultType.CONSUME;
			}
			dire(joueur, TextFormatting.GOLD + "Le marchand fennec : " + TextFormatting.WHITE + "« J'achète les bêtes vivantes en cage. Je vends des cages ("
					+ PRIX_CAGE + " émeraudes) et, accroupi, des œufs de scorpion (" + PRIX_OEUF + " émeraudes). »");
			return ActionResultType.CONSUME;
		}
	}

	// ================================================================== chef de caravane : glaive a braise, sur son scorpion, cri de ralliement
	public static class Chef extends FennecEntity {
		public Chef(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 30;
		}

		@Override
		protected boolean embusqueur() {
			return true;
		}

		@Override
		protected String animAttaque() {
			return "attack_naginata";
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.2, 3.0));
		}

		@Override
		protected int marquesAuHasard() {
			return 0;
		}

		/** Le glaive a braise met le feu. */
		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok)
				cible.setFire(4);
			return ok;
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			ServerWorld sw = world.getWorld();
			Scorpion s = FennecsClan.scorpion.create(sw);
			if (s != null) {
				s.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0F);
				s.onInitialSpawn(world, difficulty, SpawnReason.JOCKEY, null, null);
				s.poserSelle(false);
				world.addEntity(s);
				this.startRiding(s);
			}
			if (reason == SpawnReason.NATURAL || reason == SpawnReason.STRUCTURE) {
				EntityType<?>[] garde = {FennecsClan.eclaireur, FennecsClan.trappeur, FennecsClan.marchand};
				for (EntityType<?> t : garde) {
					Entity g = t.create(sw);
					if (!(g instanceof FennecEntity))
						continue;
					BlockPos p = this.getPosition().add(this.rand.nextInt(7) - 3, 0, this.rand.nextInt(7) - 3);
					g.setLocationAndAngles(p.getX() + 0.5, this.getPosY(), p.getZ() + 0.5, this.rand.nextFloat() * 360F, 0F);
					((FennecEntity) g).onInitialSpawn(world, difficulty, SpawnReason.MOB_SUMMONED, null, null);
					world.addEntity(g);
				}
			}
			return r;
		}

		/** Cri de ralliement : le clan autour devient plus fort et plus rapide. */
		@Override
		public void livingTick() {
			super.livingTick();
			if (this.world.isRemote || this.getAttackTarget() == null || this.ticksExisted % 240 != 0)
				return;
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_FOX_SCREECH, SoundCategory.HOSTILE, 2F, 0.6F);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.FLAME, this.getPosX(), this.getPosY() + 2.2, this.getPosZ(), 12, 0.4, 0.2, 0.4, 0.02);
			for (FennecEntity f : this.world.getEntitiesWithinAABB(FennecEntity.class, this.getBoundingBox().grow(16, 6, 16), f -> memeCamp(f))) {
				f.addPotionEffect(new EffectInstance(Effects.STRENGTH, 160, 0));
				f.addPotionEffect(new EffectInstance(Effects.SPEED, 160, 0));
				if (f.getAttackTarget() == null)
					f.setAttackTarget(this.getAttackTarget());
			}
		}

		@Override
		protected float getSoundPitch() {
			return 0.8F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
		}
	}
}
