package net.mcreator.lemopemod.elfe;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.IGrowable;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.block.CocoaBlock;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.outils.MeleeSur;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Les elfes de la Sylve : grands, minces, oreilles pointues, maitres de l'arc et de la magie de la plante.
 * Neutres : ils n'attaquent jamais le joueur les premiers, mais chassent les monstres de leurs bois.
 * Frapper l'un d'eux met contre soi tous les elfes (et leurs biches) autour.
 * Leurs 4 pelages sont les 4 saisons (printemps, ete, automne, hiver) : tout un bois partage la meme saison.
 * Modeles : outils/elfes/fabriquer.py.
 */
public abstract class ElfeEntity extends RatTribuEntity {
	public static final int NB_PELAGES = 4;
	public static final String[] SAISONS = {"printemps", "été", "automne", "hiver"};

	protected ElfeEntity(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 9;
	}

	@Override
	protected int nbVariantes() {
		return NB_PELAGES;
	}

	/** Neutres : ils ne lancent jamais le combat contre le joueur. */
	@Override
	protected boolean agressif() {
		return false;
	}

	/** La saison d'un bois : la meme pour tous les elfes d'une region de 128 blocs. */
	static int saisonDuBois(BlockPos p) {
		int x = p.getX() >> 7, z = p.getZ() >> 7;
		int h = x * 73856093 ^ z * 19349663;
		return Math.floorMod(h ^ (h >>> 13), NB_PELAGES);
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
		setVariante(reason == SpawnReason.SPAWN_EGG || reason == SpawnReason.COMMAND ? this.rand.nextInt(NB_PELAGES) : saisonDuBois(this.getPosition()));
		return r;
	}

	@Override
	public boolean canDespawn(double distance) {
		return sauvage() && !this.isPassenger() && distance > 96 * 96;
	}

	/** En selle sur une biche. */
	@Override
	public double getYOffset() {
		return this.getRidingEntity() instanceof MontureTribu ? -0.55D : super.getYOffset();
	}

	// ------------------------------------------------------------------ camps
	static boolean duPeuple(@Nullable Entity e) {
		return e instanceof ElfeEntity || e instanceof BicheSylve;
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (duPeuple(e) && sauvage() && ((RatTribuEntity) e).sauvage())
			return true;
		if (e instanceof RatTribuEntity && sauvage())
			return false;
		return super.memeCamp(e);
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		appelerLePeuple(this, agresseur, 24);
	}

	static void appelerLePeuple(RatTribuEntity source, LivingEntity agresseur, double rayon) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		if (duPeuple(agresseur))
			return;
		List<RatTribuEntity> autour = source.world.getEntitiesWithinAABB(RatTribuEntity.class, source.getBoundingBox().grow(rayon, 8, rayon),
				r -> r != source && duPeuple(r) && r.sauvage() && r.getAttackTarget() == null);
		for (RatTribuEntity r : autour)
			r.setAttackTarget(agresseur);
	}

	/** Gardiens de la foret : ils chassent les monstres (pas les creepers, pas les autres peuples). */
	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, MonsterEntity.class, 10, true, false,
				e -> sauvage() && !(e instanceof RatTribuEntity) && !(e instanceof CreeperEntity)));
	}

	// ------------------------------------------------------------------ tirs differes (on voit le geste, puis l'effet part)
	@Nullable
	private LivingEntity cibleTir;
	private int delaiTir;

	protected void preparerTir(LivingEntity cible, byte anim, int delai) {
		this.world.setEntityState(this, anim);
		this.cibleTir = cible;
		this.delaiTir = delai;
	}

	protected void tirer(LivingEntity cible) {
	}

	/** Distance a laquelle un tireur en selle arrete sa biche (0 = corps a corps : il charge). */
	protected double distanceDeTir() {
		return 0;
	}

	/** En selle, c'est lui qui mene la biche vers sa cible. */
	private void piloter() {
		Entity v = this.getRidingEntity();
		LivingEntity c = this.getAttackTarget();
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
			b.getNavigator().tryMoveToEntityLiving(c, 1.4);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote)
			return;
		if (this.delaiTir > 0 && --this.delaiTir == 0) {
			LivingEntity c = this.cibleTir;
			this.cibleTir = null;
			if (c != null && c.isAlive() && this.isAlive() && c.getDistanceSq(this) < 34 * 34)
				tirer(c);
		}
		piloter();
	}

	/** Fait apparaitre une biche sellee sous cet elfe. */
	protected void monterBiche(IServerWorld world, DifficultyInstance difficulty, boolean caparacon) {
		BicheSylve b = ElfesSylve.biche.create(world.getWorld());
		if (b == null)
			return;
		b.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0F);
		b.onInitialSpawn(world, difficulty, SpawnReason.JOCKEY, null, null);
		b.poserSelle(caparacon);
		world.addEntity(b);
		this.startRiding(b);
	}

	static boolean apparitionVivante(SpawnReason r) {
		return r == SpawnReason.NATURAL || r == SpawnReason.STRUCTURE || r == SpawnReason.SPAWN_EGG || r == SpawnReason.COMMAND
				|| r == SpawnReason.MOB_SUMMONED || r == SpawnReason.CHUNK_GENERATION || r == SpawnReason.EVENT;
	}

	// ------------------------------------------------------------------ sons
	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_PLAYER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PLAYER_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 1.25F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.08F;
	}

	// ================================================================== effets de la magie de la plante
	/** Des racines jaillissent sous la cible : elle est clouee au sol. */
	static void racines(LivingEntity lanceur, LivingEntity cible, float degats, int duree) {
		cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, duree, 6));
		cible.addPotionEffect(new EffectInstance(Effects.JUMP_BOOST, duree, 200)); // saut annule
		cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(lanceur, lanceur), degats);
		if (lanceur.world instanceof ServerWorld) {
			ServerWorld sw = (ServerWorld) lanceur.world;
			sw.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.OAK_LOG.getDefaultState()), cible.getPosX(), cible.getPosY() + 0.3,
					cible.getPosZ(), 30, 0.4, 0.4, 0.4, 0.1);
			sw.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.OAK_LEAVES.getDefaultState()), cible.getPosX(), cible.getPosY() + 0.8,
					cible.getPosZ(), 20, 0.4, 0.6, 0.4, 0.1);
		}
		lanceur.world.playSound(null, cible.getPosition(), SoundEvents.BLOCK_ROOTS_BREAK, SoundCategory.HOSTILE, 1.2F, 0.7F);
	}

	/** Soigne les elfes et biches de la Sylve autour. */
	static void soignerLesSiens(RatTribuEntity lanceur, double rayon, float soin) {
		for (RatTribuEntity r : lanceur.world.getEntitiesWithinAABB(RatTribuEntity.class, lanceur.getBoundingBox().grow(rayon, 4, rayon),
				r -> duPeuple(r) && r.sauvage() && r.getHealth() < r.getMaxHealth())) {
			r.heal(soin);
			if (lanceur.world instanceof ServerWorld)
				((ServerWorld) lanceur.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, r.getPosX(), r.getPosYHeight(0.7), r.getPosZ(), 5, 0.3, 0.4, 0.3, 0);
		}
	}

	/** Les cultures, pousses, baies et plantes du mod autour poussent d'un cran (l'herbe et les fleurs ne bougent pas). */
	static int fairePousser(ServerWorld w, BlockPos centre, int rayon, int max, java.util.Random rnd) {
		int n = 0;
		for (int essai = 0; essai < 40 && n < max; essai++) {
			BlockPos p = centre.add(rnd.nextInt(2 * rayon + 1) - rayon, rnd.nextInt(5) - 2, rnd.nextInt(2 * rayon + 1) - rayon);
			BlockState s = w.getBlockState(p);
			if (!(s.getBlock() instanceof IGrowable))
				continue;
			ResourceLocation id = s.getBlock().getRegistryName();
			boolean culture = s.getBlock() instanceof CropsBlock || s.getBlock() instanceof StemBlock || s.getBlock() instanceof SaplingBlock
					|| s.getBlock() instanceof SweetBerryBushBlock || s.getBlock() instanceof CocoaBlock
					|| (id != null && "lemopemodv2".equals(id.getNamespace()));
			IGrowable g = (IGrowable) s.getBlock();
			if (culture && g.canGrow(w, p, s, false) && g.canUseBonemeal(w, rnd, p, s)) {
				g.grow(w, rnd, p, s);
				w.spawnParticle(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 0.6, p.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0);
				n++;
			}
		}
		return n;
	}

	static void lacherGlyphe(ElfeEntity e) {
		ArcsSylve.Glyphe[] g = ArcsSylve.Glyphe.values();
		ArcsSylve.Glyphe x = g[e.rand.nextInt(g.length)];
		if (x.item != null)
			e.entityDropItem(new ItemStack(x.item));
	}

	// ================================================================== combat
	static class Frapper extends MeleeSur {
		private final ElfeEntity e;
		private final double portee;

		Frapper(ElfeEntity e, double vitesse, double portee) {
			super(e, vitesse, true);
			this.e = e;
			this.portee = portee;
		}

		@Override
		protected double getAttackReachSqr(LivingEntity cible) {
			double p = this.portee + (this.e.isPassenger() ? 1.6 : 0);
			return p * p + cible.getWidth();
		}
	}

	/** Combattants au corps a corps. */
	public static class Guerrier extends ElfeEntity {
		private final double portee;
		private final String anim;

		Guerrier(EntityType<? extends MonsterEntity> type, World world, double portee, String anim) {
			super(type, world);
			this.portee = portee;
			this.anim = anim;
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
	}

	/** Gardien des Ronces : il pare souvent avec son grand ecu d'ecorce ; ses coups font saigner les ronces. */
	public static class Gardien extends Guerrier {
		Gardien(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 2.6, "attack");
			this.experienceValue = 12;
		}

		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			if (!this.world.isRemote && source.getTrueSource() instanceof LivingEntity && this.rand.nextInt(3) == 0 && !source.isMagicDamage()) {
				this.world.setEntityState(this, ANIM_BLOQUE);
				this.playSound(SoundEvents.BLOCK_WOOD_HIT, 1.2F, 0.7F);
				amount *= 0.3F;
			}
			return super.attackEntityFrom(source, amount);
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok && cible instanceof LivingEntity && this.rand.nextInt(3) == 0)
				((LivingEntity) cible).addPotionEffect(new EffectInstance(Effects.POISON, 60, 0)); // epines de ronce
			return ok;
		}
	}

	/** Chevalier-Cerf : toujours sur sa biche caparaconnee, il charge a la lance. */
	public static class Chevalier extends Guerrier {
		Chevalier(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 3.2, "attack_naginata");
			this.experienceValue = 20;
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if (apparitionVivante(reason) && !this.isPassenger())
				monterBiche(world, difficulty, true);
			return r;
		}

		@Override
		public boolean attackEntityAsMob(Entity cible) {
			boolean ok = super.attackEntityAsMob(cible);
			if (ok && cible instanceof LivingEntity && this.isPassenger()) {
				// charge : la lance renverse
				float a = this.rotationYaw * ((float) Math.PI / 180F);
				((LivingEntity) cible).applyKnockback(1.2F, MathHelper.sin(a), -MathHelper.cos(a));
			}
			return ok;
		}
	}

	/** Sentinelle des Sylves : fleches de ronce (ralentissent, empoisonnent un peu) ; parfois une fleche-graine qui cloue au sol. */
	public static class Sentinelle extends ElfeEntity implements IRangedAttackMob {
		Sentinelle(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 28, 24F));
		}

		@Override
		protected double distanceDeTir() {
			return 16;
		}

		/** Une chance sur 6 de laisser un glyphe de la Sylve. */
		@Override
		protected void dropSpecialItems(DamageSource source, int looting, boolean recentlyHit) {
			super.dropSpecialItems(source, looting, recentlyHit);
			if (recentlyHit && this.rand.nextInt(6) <= looting)
				lacherGlyphe(this);
		}

		/** La corde est lachee a 0,7 s de l'animation « tir_arc ». */
		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			preparerTir(cible, ANIM_TIR_ARC, 14);
		}

		@Override
		protected void tirer(LivingEntity cible) {
			ArrowEntity a = new ArrowEntity(this.world, this);
			boolean graine = this.rand.nextInt(4) == 0;
			if (graine)
				a.addEffect(new EffectInstance(Effects.SLOWNESS, 50, 6));
			else {
				a.addEffect(new EffectInstance(Effects.SLOWNESS, 60, 0));
				a.addEffect(new EffectInstance(Effects.POISON, 40, 0));
			}
			a.setDamage(4.0);
			a.pickupStatus = AbstractArrowEntity.PickupStatus.DISALLOWED;
			double dx = cible.getPosX() - this.getPosX();
			double dy = cible.getPosYHeight(0.33) - a.getPosY();
			double dz = cible.getPosZ() - this.getPosZ();
			double d = MathHelper.sqrt(dx * dx + dz * dz);
			a.shoot(dx, dy + d * 0.16, dz, 2.2F, 2.5F);
			this.world.addEntity(a);
			this.playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1F, 1.2F);
		}
	}

	/**
	 * Semeuse : druidesse de la magie de la plante. En combat, des racines clouent sa cible et elle soigne les siens.
	 * Hors combat, elle fait pousser les cultures et les pousses autour d'elle (un champ pres d'un bois elfe pousse plus vite).
	 * Elle laisse des graines en mourant.
	 */
	public static class Semeuse extends ElfeEntity implements IRangedAttackMob {
		Semeuse(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 14;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 0.9, 50, 16F));
		}

		@Override
		protected double distanceDeTir() {
			return 12;
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			preparerTir(cible, ANIM_SORT, 12);
			this.playSound(SoundEvents.BLOCK_GRASS_BREAK, 1F, 0.6F);
		}

		@Override
		protected void tirer(LivingEntity cible) {
			if (!this.canEntityBeSeen(cible))
				return;
			racines(this, cible, 3.0F, 50);
			soignerLesSiens(this, 10, 3.0F);
		}

		@Override
		public void livingTick() {
			super.livingTick();
			if (!this.world.isRemote && this.getAttackTarget() == null && this.ticksExisted % 200 == 37 && this.world instanceof ServerWorld)
				fairePousser((ServerWorld) this.world, this.getPosition(), 5, 3, this.rand);
		}

		@Override
		protected void dropSpecialItems(DamageSource source, int looting, boolean recentlyHit) {
			super.dropSpecialItems(source, looting, recentlyHit);
			net.minecraft.item.Item[] graines = {Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.PUMPKIN_SEEDS, Items.MELON_SEEDS, Items.SWEET_BERRIES};
			int n = 1 + this.rand.nextInt(2 + looting);
			for (int i = 0; i < n; i++)
				this.entityDropItem(new ItemStack(graines[this.rand.nextInt(graines.length)], 1 + this.rand.nextInt(2)));
		}
	}

	/**
	 * La Dame de la Sylve : souveraine. Racines puissantes, soigne tout son peuple ; a mi-vie, la foret repond a son appel
	 * (deux Gardiens des Ronces sortent du sol, une seule fois).
	 */
	public static class Dame extends ElfeEntity implements IRangedAttackMob {
		private boolean appel;

		Dame(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.experienceValue = 60;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 0.9, 40, 18F));
		}

		@Override
		public boolean canDespawn(double distance) {
			return false;
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			preparerTir(cible, ANIM_SORT, 12);
			this.playSound(SoundEvents.BLOCK_GRASS_BREAK, 1.4F, 0.5F);
		}

		@Override
		protected void tirer(LivingEntity cible) {
			if (!this.canEntityBeSeen(cible))
				return;
			racines(this, cible, 6.0F, 70);
			soignerLesSiens(this, 16, 5.0F);
		}

		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			boolean r = super.attackEntityFrom(source, amount);
			if (r && !this.world.isRemote && !this.appel && this.getHealth() < this.getMaxHealth() / 2 && this.world instanceof ServerWorld) {
				this.appel = true;
				ServerWorld w = (ServerWorld) this.world;
				for (int i = 0; i < 2; i++) {
					ElfeEntity g = ElfesSylve.gardien.create(w);
					if (g == null)
						continue;
					double a = this.rand.nextDouble() * Math.PI * 2;
					g.setLocationAndAngles(this.getPosX() + Math.cos(a) * 2.5, this.getPosY(), this.getPosZ() + Math.sin(a) * 2.5, this.rotationYaw, 0);
					g.onInitialSpawn(w, w.getDifficultyForLocation(g.getPosition()), SpawnReason.MOB_SUMMONED, null, null);
					g.setVariante(this.getVariante());
					if (this.getAttackTarget() != null)
						g.setAttackTarget(this.getAttackTarget());
					w.addEntity(g);
					w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.OAK_LOG.getDefaultState()), g.getPosX(), g.getPosY() + 0.5,
							g.getPosZ(), 40, 0.4, 0.8, 0.4, 0.1);
				}
				this.world.playSound(null, this.getPosition(), SoundEvents.BLOCK_ROOTS_PLACE, SoundCategory.HOSTILE, 2F, 0.5F);
				if (source.getTrueSource() instanceof PlayerEntity)
					((PlayerEntity) source.getTrueSource())
							.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "La Dame de la Sylve appelle la forêt à son secours !"), true);
			}
			return r;
		}

		/** La Dame laisse son arc de la Sylve et deux glyphes. */
		@Override
		protected void dropSpecialItems(DamageSource source, int looting, boolean recentlyHit) {
			super.dropSpecialItems(source, looting, recentlyHit);
			if (ArcsSylve.arc != null)
				this.entityDropItem(new ItemStack(ArcsSylve.arc));
			lacherGlyphe(this);
			lacherGlyphe(this);
		}

		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			nbt.putBoolean("AppelSylve", this.appel);
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			this.appel = nbt.getBoolean("AppelSylve");
		}
	}
}
