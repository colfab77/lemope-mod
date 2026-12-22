package net.mcreator.lemopemod.kobold;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.outils.MeleeSur;
import net.mcreator.lemopemod.item.CoeurYetiItem;
import net.mcreator.lemopemod.entity.LouplicornEntity;
import net.mcreator.lemopemod.entity.GrandyetiEntity;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Le clan des kobolds : petits canins des terres gelees, cavaliers de smilodons.
 * Ils servent l'etre le plus fort de la region : tant que le Grand Yeti regne, ils combattent a ses cotes
 * (ils ne l'attaquent jamais et se jettent sur ce qu'il attaque). Celui qui rapporte son coeur
 * (Coeur du Grand Yeti en main, clic droit sur un kobold) devient leur maitre : tout le clan autour lui jure fidelite.
 * Un voyageur qui porte le coeur n'est jamais attaque le premier.
 * 4 pelages (loup, neige, roux, suie). Modeles : outils/kobolds/fabriquer.py.
 */
public abstract class KoboldEntity extends RatTribuEntity {
	public static final int NB_PELAGES = 4;
	/** Rayon du serment : tout le clan autour suit le nouveau maitre. */
	public static final double RAYON_SERMENT = 32;

	protected KoboldEntity(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 7;
	}

	@Override
	protected int nbVariantes() {
		return NB_PELAGES;
	}

	@Override
	public String nomFamilier() {
		return "Ton kobold";
	}

	/** Assis sur la selle d'un smilodon. */
	@Override
	public double getYOffset() {
		return this.getRidingEntity() instanceof MontureTribu || this.getRidingEntity() instanceof LouplicornEntity.CustomEntity ? -0.30D : super.getYOffset();
	}

	// ------------------------------------------------------------------ camps
	static boolean duClan(@Nullable Entity e) {
		return e instanceof KoboldEntity || e instanceof Smilodon;
	}

	static boolean leYeti(@Nullable Entity e) {
		return e instanceof GrandyetiEntity.CustomEntity;
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (sauvage() && leYeti(e))
			return true;
		if (duClan(e))
			return clanCommun(this, (RatTribuEntity) e);
		if (e instanceof LouplicornEntity.CustomEntity && sauvage() && !((LouplicornEntity.CustomEntity) e).isTamed())
			return true; // leurs montures, et la meute dont elles viennent
		if (e instanceof RatTribuEntity && sauvage())
			return false; // les rats, fennecs et felins ne sont pas des leurs
		return super.memeCamp(e);
	}

	/** Deux membres du clan sauvages, ou deux serviteurs du meme maitre. */
	static boolean clanCommun(RatTribuEntity a, RatTribuEntity b) {
		if (a.sauvage() || b.sauvage())
			return a.sauvage() && b.sauvage();
		PlayerEntity m = a.getMaitre();
		return m != null && b.isOwner(m);
	}

	/** Celui qui porte le Coeur du Grand Yeti (main ou inventaire). */
	public static boolean porteLeCoeur(@Nullable Entity e) {
		if (!(e instanceof PlayerEntity) || CoeurYetiItem.block == null)
			return false;
		PlayerEntity p = (PlayerEntity) e;
		for (ItemStack s : p.inventory.mainInventory)
			if (s.getItem() == CoeurYetiItem.block)
				return true;
		return p.getHeldItemOffhand().getItem() == CoeurYetiItem.block;
	}

	/** Le dernier joueur qui a frappe le clan, et jusqu'a quand on lui en veut (meme s'il porte le coeur du yeti). */
	@Nullable
	private java.util.UUID offenseur;
	private long rancuneJusqua;

	/**
	 * Minecraft oublie l'agresseur au bout de 5 secondes : avant, un joueur qui portait le coeur du yeti n'etait
	 * attaque que 5 secondes apres chaque coup, puis les kobolds le suivaient sans frapper. Maintenant ils lui en
	 * veulent une minute entiere.
	 */
	@Override
	public void setRevengeTarget(@Nullable LivingEntity e) {
		super.setRevengeTarget(e);
		if (e instanceof PlayerEntity) {
			this.offenseur = e.getUniqueID();
			this.rancuneJusqua = this.world.getGameTime() + 1200;
		}
	}

	private boolean rancune(LivingEntity e) {
		return e == this.getRevengeTarget() || e.getUniqueID().equals(this.offenseur) && this.world.getGameTime() < this.rancuneJusqua;
	}

	/** Ils n'attaquent jamais le premier celui qui porte le coeur du yeti (mais se defendent). */
	@Override
	public void setAttackTarget(@Nullable LivingEntity cible) {
		if (cible != null && sauvage() && porteLeCoeur(cible) && !rancune(cible))
			return;
		boolean nouveau = cible != null && cible != this.getAttackTarget();
		super.setAttackTarget(cible);
		// le hurlement ne sonne qu'a l'engagement (pas a chaque fois qu'il reprend sa cible : il ne s'arrete plus pour hurler)
		if (nouveau && !this.world.isRemote && sauvage() && this.world.getGameTime() - this.dernierCri > 400 && this.rand.nextInt(3) == 0) {
			this.dernierCri = this.world.getGameTime();
			this.world.setEntityState(this, ANIM_CRI);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_WOLF_HOWL, SoundCategory.HOSTILE, 0.9F, 1.3F);
		}
	}

	/** Les kobolds et les smilodons du clan autour accourent. */
	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		appelerLeClan(this, agresseur, 32);
	}

	static void appelerLeClan(RatTribuEntity source, LivingEntity agresseur, double rayon) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		if (duClan(agresseur) || leYeti(agresseur))
			return;
		List<RatTribuEntity> autour = source.world.getEntitiesWithinAABB(RatTribuEntity.class, source.getBoundingBox().grow(rayon, 10, rayon),
				r -> r != source && duClan(r) && peutAider(r, agresseur));
		for (RatTribuEntity r : autour)
			aider(r, agresseur); // meme s'il porte le coeur : on a frappe l'un des leurs
	}

	private long dernierCri = -1000;

	// ------------------------------------------------------------------ tirs differes (on voit l'elan, puis le projectile part)
	@Nullable
	private LivingEntity cibleTir;
	private int delaiTir;

	/** Lance l'animation, puis le tir part au bon moment de celle-ci (apres « delai » ticks). */
	protected void preparerTir(LivingEntity cible, byte anim, int delai) {
		this.world.setEntityState(this, anim);
		this.cibleTir = cible;
		this.delaiTir = delai;
	}

	/** Le tir lui-meme (projectile, sort), a l'instant du geste. */
	protected void tirer(LivingEntity cible) {
	}

	/** Distance a laquelle un tireur en selle arrete sa monture (0 = corps a corps : il fonce). */
	protected double distanceDeTir() {
		return 0;
	}

	@Override
	protected int dureeSpeciale(byte id) {
		if (id == ANIM_TIR)
			return 24;
		if (id == ANIM_SORT)
			return 30;
		return super.dureeSpeciale(id);
	}

	/** En selle, c'est lui qui mene le smilodon vers sa cible (ou le tient a distance de tir). */
	private void piloter() {
		Entity v = this.getRidingEntity();
		LivingEntity c = this.getAttackTarget();
		if (v instanceof LouplicornEntity.CustomEntity && c != null && c.isAlive() && ((MobEntity) v).getAttackTarget() == null)
			((MobEntity) v).setAttackTarget(c); // le loup a corne se dirige seul : ils ont la meme proie
		if (!(v instanceof MontureTribu) || ((MontureTribu) v).getControllingPassenger() != this || c == null || !c.isAlive())
			return;
		MontureTribu b = (MontureTribu) v;
		b.getLookController().setLookPositionWithEntity(c, 30F, 30F);
		if (this.ticksExisted % 8 != 0)
			return;
		double garde = distanceDeTir();
		if (garde > 0 && b.getDistanceSq(c) < garde * garde && this.canEntityBeSeen(c))
			b.getNavigator().clearPath();
		else
			b.getNavigator().tryMoveToEntityLiving(c, 1.35);
	}

	// ------------------------------------------------------------------ au service du plus fort
	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote)
			return;
		if (this.delaiTir > 0 && --this.delaiTir == 0) {
			LivingEntity c = this.cibleTir;
			this.cibleTir = null;
			if (c != null && c.isAlive() && this.isAlive() && c.getDistanceSq(this) < 32 * 32)
				tirer(c);
		}
		piloter();
		if (!sauvage() || this.ticksExisted % 20 != 3 || this.getAttackTarget() != null)
			return;
		// le Grand Yeti se bat tout pres : ils se jettent sur sa cible
		List<GrandyetiEntity.CustomEntity> yetis = this.world.getEntitiesWithinAABB(GrandyetiEntity.CustomEntity.class,
				this.getBoundingBox().grow(32, 12, 32), y -> y.isAlive() && y.getAttackTarget() != null);
		for (GrandyetiEntity.CustomEntity y : yetis) {
			LivingEntity c = y.getAttackTarget();
			if (c != null && c.isAlive() && !memeCamp(c)) {
				this.setRevengeTarget(c); // meme s'il porte le coeur : il se bat contre leur maitre
				this.setAttackTarget(c);
				return;
			}
		}
	}

	/** Clic droit avec le Coeur du Grand Yeti : tout le clan autour jure fidelite. */
	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack s = joueur.getHeldItem(main);
		if (sauvage() && CoeurYetiItem.block != null && s.getItem() == CoeurYetiItem.block) {
			if (!this.world.isRemote)
				serment(this, joueur);
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}
		return super.func_230254_b_(joueur, main);
	}

	/** Le clan reconnait le plus fort : kobolds et smilodons sauvages autour deviennent les serviteurs du joueur. */
	public static void serment(Entity centre, PlayerEntity joueur) {
		List<RatTribuEntity> clan = centre.world.getEntitiesWithinAABB(RatTribuEntity.class, centre.getBoundingBox().grow(RAYON_SERMENT, 12, RAYON_SERMENT),
				r -> duClan(r) && r.sauvage() && r.isAlive());
		if (clan.isEmpty())
			return;
		int k = 0;
		for (RatTribuEntity r : clan) {
			r.setAttackTarget(null);
			r.setRevengeTarget(null);
			r.apprivoiser(joueur);
			if (r instanceof KoboldEntity)
				k++;
			if (centre.world instanceof ServerWorld)
				((ServerWorld) centre.world).spawnParticle(ParticleTypes.ITEM_SNOWBALL, r.getPosX(), r.getPosY() + r.getHeight(), r.getPosZ(), 8, 0.3, 0.3, 0.3,
						0.02);
		}
		centre.world.playSound(null, centre.getPosition(), SoundEvents.ENTITY_WOLF_HOWL, SoundCategory.NEUTRAL, 1.6F, 0.8F);
		joueur.sendStatusMessage(new StringTextComponent(TextFormatting.AQUA + "Le clan s'incline devant le tueur du Grand Yéti : " + TextFormatting.WHITE + k
				+ " kobold" + (k > 1 ? "s" : "") + " te jurent fidélité" + (clan.size() > k ? " (avec leurs smilodons)" : "") + ". "
				+ TextFormatting.GRAY + "Bâton du Dompteur pour leurs ordres."), false);
	}

	/** Fait apparaitre un smilodon selle sous ce kobold (dresseurs, chefs, quelques chasseurs). */
	protected void monterSmilodon(IServerWorld world, DifficultyInstance difficulty, boolean guerre) {
		if (!guerre && this.rand.nextInt(3) == 0 && monterLoup(world, difficulty))
			return;
		// le smilodon feroce est LA monture du clan ; l'ancien smilodon des glaciers, un oeuf de Paques (1 sur 25)
		MontureTribu b = (this.rand.nextInt(25) != 0 ? KoboldsClan.smilodonFeroce : KoboldsClan.smilodon).create(world.getWorld());
		if (b == null)
			return;
		b.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0F);
		b.onInitialSpawn(world, difficulty, SpawnReason.JOCKEY, null, null);
		b.poserSelle(guerre);
		world.addEntity(b);
		this.startRiding(b);
	}

	/** Un sur trois, parmi ceux qui n'ont pas de harnais de guerre, monte un loup a corne. */
	private boolean monterLoup(IServerWorld world, DifficultyInstance difficulty) {
		LouplicornEntity.CustomEntity l = (LouplicornEntity.CustomEntity) LouplicornEntity.entity.create(world.getWorld());
		if (l == null)
			return false;
		l.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0F);
		l.onInitialSpawn(world, difficulty, SpawnReason.JOCKEY, null, null);
		world.addEntity(l);
		return this.startRiding(l);
	}

	/** Sa monture le suit dans son serment. */
	@Override
	public void apprivoiser(PlayerEntity joueur) {
		super.apprivoiser(joueur);
		if (this.getRidingEntity() instanceof LouplicornEntity.CustomEntity) {
			LouplicornEntity.CustomEntity l = (LouplicornEntity.CustomEntity) this.getRidingEntity();
			l.setTamedBy(joueur);
			l.setAttackTarget(null);
			l.enablePersistence();
		}
	}

	static boolean apparitionVivante(SpawnReason r) {
		return r == SpawnReason.NATURAL || r == SpawnReason.STRUCTURE || r == SpawnReason.SPAWN_EGG || r == SpawnReason.COMMAND
				|| r == SpawnReason.MOB_SUMMONED || r == SpawnReason.CHUNK_GENERATION || r == SpawnReason.EVENT;
	}

	// ------------------------------------------------------------------ sons de chien
	@Override
	protected SoundEvent getAmbientSound() {
		return this.rand.nextInt(3) == 0 ? (getAttackTarget() != null ? SoundEvents.ENTITY_WOLF_GROWL : SoundEvents.ENTITY_WOLF_AMBIENT) : null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_WOLF_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_WOLF_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 1.25F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
	}

	// ================================================================== combat
	/** Corps a corps ; plus d'allonge en selle. */
	static class Frapper extends MeleeSur {
		private final KoboldEntity k;
		private final double portee;

		Frapper(KoboldEntity k, double vitesse, double portee) {
			super(k, vitesse, true);
			this.k = k;
			this.portee = portee;
		}

		@Override
		protected double getAttackReachSqr(LivingEntity cible) {
			double p = this.portee + (this.k.isPassenger() ? 1.6 : 0);
			return p * p + cible.getWidth();
		}
	}

	/** Combattants au corps a corps. */
	public static class Guerrier extends KoboldEntity {
		private final double portee;
		private final String anim;
		/** 0 = jamais en selle ; sinon la chance d'arriver sur un smilodon. */
		private final float monture;
		private final boolean guerre;

		Guerrier(EntityType<? extends MonsterEntity> type, World world, double portee, String anim, float monture, boolean guerre) {
			super(type, world);
			this.portee = portee;
			this.anim = anim;
			this.monture = monture;
			this.guerre = guerre;
		}

		@Override
		protected String animAttaque() {
			return this.anim;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.25, this.portee));
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if (this.monture > 0 && apparitionVivante(reason) && !this.isPassenger() && this.rand.nextFloat() < this.monture)
				monterSmilodon(world, difficulty, this.guerre || this.rand.nextInt(3) == 0);
			return r;
		}
	}

	/** Croc-de-Givre : il pare souvent avec son bouclier de peau. */
	public static class Bouclier extends Guerrier {
		Bouclier(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 2.2, "attack", 0F, false);
		}

		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			if (!this.world.isRemote && source.getTrueSource() instanceof LivingEntity && this.rand.nextInt(3) == 0 && !source.isMagicDamage()) {
				this.world.setEntityState(this, ANIM_BLOQUE);
				this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1F, 0.8F);
				amount *= 0.3F;
			}
			return super.attackEntityFrom(source, amount);
		}
	}

	/** Ecraseur : sa massue en defense de mammouth envoie voler. */
	public static class Ecraseur extends Guerrier {
		Ecraseur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 2.8, "attack_marteau", 0F, false);
			this.experienceValue = 14;
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok && cible instanceof LivingEntity) {
				float a = this.rotationYaw * ((float) Math.PI / 180F);
				((LivingEntity) cible).applyKnockback(1.4F, MathHelper.sin(a), -MathHelper.cos(a));
				cible.setMotion(cible.getMotion().add(0, 0.35, 0));
				this.playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 1F, 0.7F);
			}
			return ok;
		}
	}

	/** Chef de Meute : arrive sur son smilodon de guerre ; son hurlement rameute tout le clan de loin. */
	public static class Chef extends Guerrier {
		Chef(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 2.8, "attack_marteau", 1F, true);
			this.experienceValue = 30;
		}

		@Override
		protected void appelerLaTribu(LivingEntity agresseur) {
			appelerLeClan(this, agresseur, 40);
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok && cible instanceof LivingEntity)
				((LivingEntity) cible).addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 1)); // lames de glace
			return ok;
		}
	}

	/** Chasseur des neiges : lance ses javelots d'os (ralentissent). Parfois en selle. */
	public static class Chasseur extends KoboldEntity implements IRangedAttackMob {
		Chasseur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.1, 30, 20F));
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if (apparitionVivante(reason) && !this.isPassenger() && this.rand.nextFloat() < 0.2F)
				monterSmilodon(world, difficulty, false);
			return r;
		}

		@Override
		protected double distanceDeTir() {
			return 13;
		}

		/** Il arme le bras ; le javelot part a 0,45 s de l'animation. */
		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			preparerTir(cible, ANIM_TIR, 9);
		}

		@Override
		protected void tirer(LivingEntity cible) {
			ArrowEntity a = new ArrowEntity(this.world, this);
			a.addEffect(new EffectInstance(Effects.SLOWNESS, 60, 0));
			a.setDamage(4.0);
			a.pickupStatus = AbstractArrowEntity.PickupStatus.DISALLOWED;
			double dx = cible.getPosX() - this.getPosX();
			double dy = cible.getPosYHeight(0.33) - a.getPosY();
			double dz = cible.getPosZ() - this.getPosZ();
			double d = MathHelper.sqrt(dx * dx + dz * dz);
			a.shoot(dx, dy + d * 0.2, dz, 1.7F, 5.0F);
			this.world.addEntity(a);
			this.playSound(SoundEvents.ENTITY_SNOWBALL_THROW, 1F, 0.6F);
		}
	}

	/** Chaman du Givre : eclats de glace (degats et lenteur), soigne les siens. */
	public static class Chaman extends KoboldEntity implements IRangedAttackMob {
		Chaman(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 12;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 0.9, 50, 16F));
		}

		@Override
		protected double distanceDeTir() {
			return 11;
		}

		/** Il leve son baton ; l'eclat de glace frappe quand il l'abat vers la cible (0,65 s). */
		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			preparerTir(cible, ANIM_SORT, 13);
			this.playSound(SoundEvents.BLOCK_GLASS_HIT, 1F, 1.6F);
		}

		@Override
		protected void tirer(LivingEntity cible) {
			if (!this.canEntityBeSeen(cible))
				return;
			cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 80, 2));
			cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 4.0F);
			if (this.world instanceof ServerWorld)
				((ServerWorld) this.world).spawnParticle(ParticleTypes.ITEM_SNOWBALL, cible.getPosX(), cible.getPosYHeight(0.6), cible.getPosZ(), 20, 0.4,
						0.5, 0.4, 0.1);
			for (RatTribuEntity r : this.world.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(10, 4, 10),
					r -> r != this && duClan(r) && clanCommun(this, r)))
				r.heal(3.0F);
			this.playSound(SoundEvents.BLOCK_GLASS_BREAK, 1F, 1.5F);
		}
	}
}
