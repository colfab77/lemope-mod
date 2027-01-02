package net.mcreator.lemopemod.feuille;

import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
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
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.dragon.DragonTouches;

import javax.annotation.Nullable;

/**
 * Les montures du peuple des feuilles : moineau geant (il vole), scolopendre (rapide, franchit deux blocs) et araignee-loup (grimpe
 * aux murs). Sauvages, elles se defendent seulement ; sellees, elles appartiennent au peuple tant qu'un des siens est pres d'elles.
 */
public abstract class MontureFeuille extends MontureTribu {
	/** Un joueur assis a le bassin a cette hauteur au-dessus de son point d'attache. */
	static final double ASSISE = 0.30D;

	protected MontureFeuille(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 10;
	}

	/** Elle vit aussi le jour (par defaut, un monstre refuse les endroits eclaires). */
	@Override
	public float getBlockPathWeight(BlockPos pos, IWorldReader world) {
		return 0;
	}

	@Override
	protected int nbVariantes() {
		return 1;
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
		setVariante(0);
		if (reason == SpawnReason.STRUCTURE)
			this.enablePersistence();
		return r;
	}

	@Override
	public boolean canDespawn(double distance) {
		return sauvage() && !this.isNoDespawnRequired() && !this.isBeingRidden() && distance > 96 * 96;
	}

	/** On peut dormir pres d'elles, sauf si elles sont en colere contre le dormeur. */
	@Override
	public boolean func_230292_f_(PlayerEntity joueur) {
		return this.getAttackTarget() == joueur;
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (Feuillu.feuillage(e))
			return Combattant.allies(this, (RatTribuEntity) e);
		if (e instanceof RatTribuEntity && sauvage())
			return false;
		return super.memeCamp(e);
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		if (Combattant.epargne(agresseur) || memeCamp(agresseur))
			return;
		for (RatTribuEntity r : this.world.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(24, 8, 24), Feuillu::feuillage))
			// une bete sauvage sans selle n'interesse pas la cite
			if ((aSelle() || r.getClass() == this.getClass()) && peutAider(r, agresseur))
				aider(r, agresseur);
	}

	@Override
	protected boolean accepteCoffre() {
		return false;
	}

	/** Hauteur de l'assise du modele, en blocs, et son decalage vers l'arriere (outils/feuilles/montures.py). */
	protected abstract double assise();

	protected abstract double recul();

	/** Ce qui l'apprivoise et la soigne. */
	protected abstract boolean aliment(ItemStack s);

	protected abstract String gourmandise();

	@Override
	protected double siege() {
		return assise() - ASSISE;
	}

	@Override
	public void updatePassenger(Entity passager) {
		if (!this.isPassenger(passager))
			return;
		float r = this.renderYawOffset * ((float) Math.PI / 180F);
		passager.setPosition(this.getPosX() + MathHelper.sin(r) * recul(), this.getPosY() + this.getMountedYOffset() + passager.getYOffset(),
				this.getPosZ() - MathHelper.cos(r) * recul());
	}

	private static void dire(PlayerEntity joueur, String texte) {
		joueur.sendStatusMessage(new StringTextComponent(texte), true);
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack objet = joueur.getHeldItem(main);
		boolean client = this.world.isRemote;
		if (sauvage()) {
			if (main != Hand.MAIN_HAND)
				return ActionResultType.PASS;
			if (!client)
				approcher(joueur, objet);
			return ActionResultType.func_233537_a_(client);
		}
		if (isOwner(joueur) && aliment(objet) && this.getHealth() < this.getMaxHealth()) {
			if (!client) {
				this.heal(6F);
				if (!joueur.abilities.isCreativeMode)
					objet.shrink(1);
				particules(ParticleTypes.HAPPY_VILLAGER, 5);
			}
			return ActionResultType.func_233537_a_(client);
		}
		return super.func_230254_b_(joueur, main);
	}

	private void approcher(PlayerEntity joueur, ItemStack objet) {
		if (aSelle() && !this.world.getEntitiesWithinAABB(Feuillu.class, this.getBoundingBox().grow(24, 8, 24), f -> f.isAlive() && f.sauvage()).isEmpty())
			dire(joueur, TextFormatting.GOLD + "Cette monture appartient au peuple des feuilles. " + TextFormatting.WHITE + "Tant que l'un d'eux est près d'elle, elle ne te suivra pas.");
		else if (this.getAttackTarget() != null)
			dire(joueur, TextFormatting.GOLD + "Trop en colère pour manger. " + TextFormatting.WHITE + "Laisse passer l'orage.");
		else if (!aliment(objet))
			dire(joueur, TextFormatting.AQUA + "Pour l'apprivoiser : " + gourmandise() + ".");
		else {
			if (!joueur.abilities.isCreativeMode)
				objet.shrink(1);
			if (this.rand.nextInt(4) == 0) {
				apprivoiser(joueur);
				particules(ParticleTypes.HEART, 12);
				dire(joueur, TextFormatting.GREEN + "Apprivoisé : " + nomEspece() + " ! " + TextFormatting.WHITE + conseilApprivoise());
			} else {
				particules(ParticleTypes.SMOKE, 8);
				dire(joueur, TextFormatting.YELLOW + "Ça lui plaît… mais il en faut encore.");
			}
		}
	}

	protected static boolean insecte(ItemStack s) {
		return estViande(s) || s.getItem() == Items.SPIDER_EYE || s.getItem() == Items.ROTTEN_FLESH;
	}

	// ================================================================== moineau geant
	/** Il sautille au sol et vole pour de bon. */
	public static class Moineau extends MontureFeuille {
		private int enLAir;

		public Moineau(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected String nomEspece() {
			return "moineau géant";
		}

		@Override
		public String nomFamilier() {
			return "Ton moineau géant";
		}

		@Override
		protected String conseilApprivoise() {
			return "Pose-lui une selle. Espace : décoller et monter ; en vol, il va où tu regardes.";
		}

		@Override
		protected String gourmandise() {
			return "donne-lui des graines";
		}

		@Override
		protected boolean aliment(ItemStack s) {
			Item i = s.getItem();
			return i == Items.WHEAT_SEEDS || i == Items.MELON_SEEDS || i == Items.PUMPKIN_SEEDS || i == Items.BEETROOT_SEEDS;
		}

		@Override
		protected double assise() {
			return 2.45D;
		}

		@Override
		protected double recul() {
			return 0.2D;
		}

		@Override
		public void travel(Vector3d mouvement) {
			if (!this.isAlive() || !this.isBeingRidden() || !this.canBeSteered()) {
				this.setNoGravity(false);
				super.travel(mouvement);
				return;
			}
			LivingEntity c = (LivingEntity) this.getControllingPassenger();
			boolean monter = this.world.isRemote && DragonTouches.monter();
			if ((this.onGround || this.isInWater()) && !monter) {
				this.setNoGravity(false);
				super.travel(mouvement);
				return;
			}
			this.rotationYaw = c.rotationYaw;
			this.prevRotationYaw = this.rotationYaw;
			this.rotationPitch = c.rotationPitch * 0.5F;
			this.setRotation(this.rotationYaw, this.rotationPitch);
			this.renderYawOffset = this.rotationYaw;
			this.rotationYawHead = this.rotationYaw;
			this.fallDistance = 0;
			if (!this.canPassengerSteer()) {
				this.setMotion(Vector3d.ZERO);
				return;
			}
			this.setNoGravity(true);
			float avant = c.moveForward < 0 ? c.moveForward * 0.4F : c.moveForward, cote = c.moveStrafing * 0.5F;
			boolean descendre = this.world.isRemote && DragonTouches.descendre();
			double v = c.isSprinting() ? 0.95 : 0.65;
			double vy = monter ? 0.42 : descendre ? -0.5 : avant > 0 ? c.getLookVec().y * v * avant : -0.06;
			float yaw = this.rotationYaw * ((float) Math.PI / 180F);
			double fx = -MathHelper.sin(yaw), fz = MathHelper.cos(yaw);
			Vector3d m = this.getMotion();
			this.setMotion(m.x * 0.7 + (fx * avant + fz * cote) * v * 0.3, m.y * 0.55 + vy * 0.45, m.z * 0.7 + (fz * avant - fx * cote) * v * 0.3);
			this.move(MoverType.SELF, this.getMotion());
		}

		@Override
		public void livingTick() {
			super.livingTick();
			this.enLAir = this.onGround || this.isInWater() ? 0 : this.enLAir + 1;
			// seul, il descend en battant des ailes
			Vector3d m = this.getMotion();
			if (!this.onGround && !this.hasNoGravity() && m.y < -0.12)
				this.setMotion(m.x, m.y * 0.6, m.z);
			if (this.enLAir > 0 && this.enLAir % 12 == 0)
				this.playSound(SoundEvents.ENTITY_PARROT_FLY, 0.8F, 0.5F);
		}

		@Override
		protected boolean estEnVol() {
			return this.enLAir > 4;
		}

		@Override
		protected String animVol() {
			return "vol";
		}

		@Override
		public boolean onLivingFall(float distance, float multiplier) {
			return false;
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return SoundEvents.ENTITY_PARROT_AMBIENT;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_PARROT_HURT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_PARROT_DEATH;
		}
	}

	/** Betes a venin : leur morsure empoisonne. */
	private abstract static class Venimeuse extends MontureFeuille {
		Venimeuse(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected boolean coureur() {
			return true;
		}

		@Override
		protected boolean aliment(ItemStack s) {
			return insecte(s);
		}

		@Override
		protected String gourmandise() {
			return "donne-lui de la viande, même pourrie, ou un œil d'araignée";
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok && cible instanceof LivingEntity)
				((LivingEntity) cible).addPotionEffect(new EffectInstance(Effects.POISON, 80, 0));
			return ok;
		}

		@Override
		protected SoundEvent getAmbientSound() {
			return SoundEvents.ENTITY_SPIDER_AMBIENT;
		}

		@Override
		protected SoundEvent getHurtSound(DamageSource ds) {
			return SoundEvents.ENTITY_SPIDER_HURT;
		}

		@Override
		protected SoundEvent getDeathSound() {
			return SoundEvents.ENTITY_SPIDER_DEATH;
		}

		@Override
		protected void playStepSound(BlockPos pos, BlockState bloc) {
			this.playSound(SoundEvents.ENTITY_SPIDER_STEP, 0.2F, 0.8F);
		}
	}

	// ================================================================== scolopendre
	/** La monture de course de la cite : tres rapide, il passe par-dessus deux blocs sans sauter. */
	public static class Scolopendre extends Venimeuse {
		public Scolopendre(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.stepHeight = 2.1F;
		}

		@Override
		protected String nomEspece() {
			return "scolopendre";
		}

		@Override
		public String nomFamilier() {
			return "Ta scolopendre";
		}

		@Override
		protected String conseilApprivoise() {
			return "Pose-lui une selle. Sprint : elle file de plus en plus vite et franchit deux blocs sans sauter.";
		}

		@Override
		protected double assise() {
			return 0.85D;
		}

		@Override
		protected double recul() {
			return -0.1D;
		}
	}

	// ================================================================== araignee-loup
	/** Elle grimpe aux murs, avec ou sans cavalier. */
	public static class Araignee extends Venimeuse {
		public Araignee(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 14;
		}

		@Override
		protected String nomEspece() {
			return "araignée-loup";
		}

		@Override
		public String nomFamilier() {
			return "Ton araignée-loup";
		}

		@Override
		protected String conseilApprivoise() {
			return "Pose-lui une selle. Avance contre un mur : elle grimpe.";
		}

		@Override
		protected double assise() {
			return 1.55D;
		}

		@Override
		protected double recul() {
			return -0.28D;
		}

		@Override
		public boolean isOnLadder() {
			return this.isAlive() && this.collidedHorizontally;
		}

		@Override
		protected boolean estEnVol() {
			return !this.collidedHorizontally && super.estEnVol(); // sur un mur elle marche, elle ne saute pas
		}

		@Override
		public void setMotionMultiplier(BlockState bloc, Vector3d frein) {
			if (!bloc.isIn(net.minecraft.block.Blocks.COBWEB))
				super.setMotionMultiplier(bloc, frein);
		}

		@Override
		public boolean onLivingFall(float distance, float multiplier) {
			return false; // aucun degat de chute, ni pour elle ni pour son cavalier
		}
	}
}
