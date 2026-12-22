package net.mcreator.lemopemod.corbeau;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.GroundPathNavigator;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.AreaEffectCloudEntity;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.outils.MeleeSur;

import javax.annotation.Nullable;

import java.util.List;
import java.util.EnumSet;
import java.util.Comparator;
import java.util.ArrayList;

/**
 * Les corbeaux pillards : ils arrivent en bande sur leurs Fumecorbeaux, volent ce qu'ils peuvent et repartent en fumee.
 * Le Harponneur reste en selle ; les autres sautent pres de leur proie. Un voleur charge de butin fuit vers un corbeau libre.
 * Rien n'est jamais perdu : le sac tombe quand le voleur meurt ou s'evapore.
 * Les coups portent au bon moment de l'animation (voir {@link #coups}) ; modeles et animations : outils/corbeaux.
 */
public abstract class PillardEntity extends RatTribuEntity {
	/** Un voleur a pied s'evapore apres ce temps de fuite (ticks). */
	private static final int FUITE_MAX = 400;
	/** Les neuf premieres cases de l'inventaire : la barre rapide. */
	private static final int BARRE_RAPIDE = 9;
	/** Hauteur du bassin (blocs) : elle pose le cavalier juste sur la selle. */
	private final double hanche;
	private ItemStack butin = ItemStack.EMPTY;
	/** Fin du raid (temps du monde) ; 0 = il n'est pas en raid. */
	private long finRaid;
	private int fuite;

	protected PillardEntity(EntityType<? extends MonsterEntity> type, World world, double hanche) {
		super(type, world);
		this.hanche = hanche;
		this.experienceValue = 9;
		this.stepHeight = 1.0F;
	}

	@Override
	protected int nbVariantes() {
		return 1;
	}

	@Override
	public String nomFamilier() {
		return "Ton pillard";
	}

	@Override
	public double getYOffset() {
		return this.getRidingEntity() instanceof Fumecorbeau ? Fumecorbeau.ASSISE - this.hanche : super.getYOffset();
	}

	// ------------------------------------------------------------------ camps
	static boolean duPeuple(@Nullable Entity e) {
		return e instanceof PillardEntity || e instanceof Fumecorbeau;
	}

	/** Meme camp entre membres du peuple : deux sauvages, ou deux serviteurs du meme maitre. */
	static boolean allies(RatTribuEntity a, RatTribuEntity b) {
		if (a.sauvage() || b.sauvage())
			return a.sauvage() && b.sauvage();
		PlayerEntity m = a.getMaitre();
		return m != null && b.isOwner(m);
	}

	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (duPeuple(e))
			return allies(this, (RatTribuEntity) e);
		if (e instanceof RatTribuEntity && sauvage())
			return false;
		return super.memeCamp(e);
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		appelerLePeuple(this, agresseur, 32);
	}

	static void appelerLePeuple(RatTribuEntity source, LivingEntity agresseur, double rayon) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		if (duPeuple(agresseur) && ((RatTribuEntity) agresseur).sauvage())
			return;
		for (PillardEntity r : source.world.getEntitiesWithinAABB(PillardEntity.class, source.getBoundingBox().grow(rayon, 24, rayon),
				r -> r != source && peutAider(r, agresseur)))
			aider(r, agresseur);
	}

	/** Frappe de pres, il se retourne contre son agresseur plutot que de viser une proie lointaine. */
	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		boolean ok = super.attackEntityFrom(source, amount);
		Entity e = source.getImmediateSource();
		LivingEntity c = this.getAttackTarget();
		if (ok && !this.world.isRemote && e instanceof LivingEntity && c != e && !memeCamp(e) && !(e instanceof PlayerEntity && ((PlayerEntity) e).isCreative())
				&& (c == null || c.getDistanceSq(this) > 8 * 8))
			this.setAttackTarget((LivingEntity) e);
		return ok;
	}

	/** La fumee est leur element. */
	@Override
	public boolean isPotionApplicable(EffectInstance effet) {
		return effet.getPotion() != Effects.BLINDNESS && effet.getPotion() != Effects.SLOWNESS && super.isPotionApplicable(effet);
	}

	/** Ils sautent de leur monture en plein vol. */
	@Override
	public boolean onLivingFall(float distance, float multiplier) {
		return false;
	}

	// ------------------------------------------------------------------ en selle
	/** Vrai s'il combat depuis le dos du corbeau ; les autres sautent pres de leur proie. */
	protected boolean resteEnSelle() {
		return false;
	}

	/** Navigateur vide : par defaut un cavalier ferait calculer a sa monture volante des chemins vers sa propre cible. */
	private PathNavigator navEnSelle;

	@Override
	public PathNavigator getNavigator() {
		if (!(this.getRidingEntity() instanceof Fumecorbeau))
			return super.getNavigator();
		if (this.navEnSelle == null)
			this.navEnSelle = new GroundPathNavigator(this, this.world) {
				@Nullable
				@Override
				public Path getPathToPos(BlockPos pos, int precision) {
					return null;
				}

				@Nullable
				@Override
				public Path getPathToEntity(Entity cible, int precision) {
					return null;
				}
			};
		return this.navEnSelle;
	}

	/** Il apparait sur un corbeau equipe, ajoute au monde a l'endroit du pillard. */
	@Nullable
	Fumecorbeau mettreEnSelle(IServerWorld world, DifficultyInstance difficulty) {
		Fumecorbeau b = CorbeauxPeuple.fumecorbeau.create(world.getWorld());
		if (b == null)
			return null;
		b.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, 0F);
		b.onInitialSpawn(world, difficulty, SpawnReason.JOCKEY, null, null);
		b.poserSelle(this.rand.nextBoolean());
		world.addEntity(b);
		this.startRiding(b, true);
		return b;
	}

	// ------------------------------------------------------------------ butin, raid et fuite
	boolean aDuButin() {
		return !this.butin.isEmpty();
	}

	void entrerEnRaid(LivingEntity cible, int duree) {
		this.finRaid = this.world.getGameTime() + duree;
		this.setAttackTarget(cible);
	}

	/** Le sac est plein, ou le raid est termine : il s'en va. */
	boolean veutFuir() {
		return aDuButin() || this.finRaid > 0 && this.world.getGameTime() > this.finRaid;
	}

	/** Prend jusqu'a 16 objets d'une case du sac (ni la barre rapide, ni les objets enchantes ou remplis). */
	protected void chaparder(PlayerEntity victime) {
		if (aDuButin() || victime.isCreative() || !sauvage())
			return;
		List<ItemStack> choix = new ArrayList<>();
		for (int i = BARRE_RAPIDE; i < victime.inventory.mainInventory.size(); i++) {
			ItemStack st = victime.inventory.mainInventory.get(i);
			if (!st.isEmpty() && !st.hasTag())
				choix.add(st);
		}
		if (choix.isEmpty())
			return;
		this.butin = choix.get(this.rand.nextInt(choix.size())).split(16);
		this.enablePersistence();
		this.world.setEntityState(this, ANIM_RECHARGE);
		this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.HOSTILE, 1F, 0.6F);
		victime.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Il t'a volé " + this.butin.getCount() + " x " + this.butin.getDisplayName().getString()
				+ " ! " + TextFormatting.WHITE + "Rattrape-le !"), true);
	}

	private void lacherButin() {
		if (!aDuButin() || this.world.isRemote)
			return;
		ItemEntity e = this.entityDropItem(this.butin);
		if (e != null)
			e.setNoDespawn();
		this.butin = ItemStack.EMPTY;
	}

	@Override
	protected void dropInventory() {
		super.dropInventory();
		lacherButin();
	}

	/** Il disparait dans un nuage de fumee ; son sac reste sur place. */
	void partirEnFumee() {
		if (aDuButin())
			for (PlayerEntity p : this.world.getPlayers())
				if (p.getDistanceSq(this) < 96 * 96)
					p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Le pillard s'est évaporé. " + TextFormatting.WHITE + "Son sac est tombé !"), true);
		lacherButin();
		Fumecorbeau.fumee(this, 40);
		this.stopRiding();
		this.remove();
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		if (aDuButin())
			nbt.put("Butin", this.butin.write(new CompoundNBT()));
		nbt.putLong("FinRaid", this.finRaid);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.butin = nbt.contains("Butin") ? ItemStack.read(nbt.getCompound("Butin")) : ItemStack.EMPTY;
		this.finRaid = nbt.getLong("FinRaid");
	}

	/** Le mode paisible n'efface pas un voleur charge : il garderait les affaires du joueur. */
	@Override
	protected boolean isDespawnPeaceful() {
		return !aDuButin();
	}

	@Override
	public boolean canDespawn(double distance) {
		return sauvage() && !aDuButin();
	}

	/** Un cavalier peut disparaitre au loin comme les autres. */
	@Override
	public boolean preventDespawn() {
		return false;
	}

	/** A pied : il court vers un corbeau libre, sinon loin du joueur, puis s'evapore. */
	private class Fuir extends Goal {
		Fuir() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean shouldExecute() {
			return veutFuir() && !isPassenger();
		}

		@Override
		public void resetTask() {
			getNavigator().clearPath();
		}

		@Override
		public void tick() {
			if (++fuite > FUITE_MAX) {
				partirEnFumee();
				return;
			}
			if (fuite % 10 != 1)
				return;
			Fumecorbeau b = world.getEntitiesWithinAABB(Fumecorbeau.class, getBoundingBox().grow(40, 12, 40), Fumecorbeau::attendCavalier).stream()
					.min(Comparator.comparingDouble(x -> x.getDistanceSq(PillardEntity.this))).orElse(null);
			if (b != null) {
				if (b.getDistanceSq(PillardEntity.this) < 4.5 * 4.5)
					startRiding(b, true);
				else
					getNavigator().tryMoveToEntityLiving(b, 1.35);
				return;
			}
			PlayerEntity p = world.getClosestPlayer(PillardEntity.this, 40);
			if (p != null && getNavigator().noPath()) {
				Vector3d v = RandomPositionGenerator.findRandomTargetBlockAwayFrom(PillardEntity.this, 16, 7, p.getPositionVec());
				if (v != null)
					getNavigator().tryMoveToXYZ(v.x, v.y, v.z, 1.35);
			}
		}
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(1, new Fuir());
	}

	// ------------------------------------------------------------------ corps a corps : les coups portent au bon moment du geste
	@Nullable
	private LivingEntity cibleCoup;
	private int ticCoup, prochainCoup;

	/** Instants (ticks) ou le geste touche. */
	protected int[] coups() {
		return new int[]{8};
	}

	/** Temps entre deux gestes (ticks) : au moins la duree de l'animation. */
	protected int cadence() {
		return 26;
	}

	/** Allonge (blocs). */
	protected double allonge() {
		return 2.4;
	}

	private boolean aPortee(LivingEntity cible, double marge) {
		double p = allonge() + marge;
		return this.getDistanceSq(cible) <= p * p + cible.getWidth();
	}

	protected void debuterCoup(LivingEntity cible) {
		if (this.ticksExisted < this.prochainCoup)
			return;
		this.prochainCoup = this.ticksExisted + cadence();
		this.cibleCoup = cible;
		this.ticCoup = 0;
		this.swingArm(Hand.MAIN_HAND);
	}

	private void suivreCoup() {
		if (this.cibleCoup == null)
			return;
		int[] instants = coups();
		this.ticCoup++;
		for (int i = 0; i < instants.length; i++)
			if (instants[i] == this.ticCoup && this.cibleCoup.isAlive() && aPortee(this.cibleCoup, 1.0))
				porter(this.cibleCoup, i);
		if (this.ticCoup >= instants[instants.length - 1])
			this.cibleCoup = null;
	}

	/** Le coup numero « rang » du geste touche. */
	protected void porter(LivingEntity cible, int rang) {
		this.attackEntityAsMob(cible);
	}

	protected float degats() {
		return (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
	}

	// ------------------------------------------------------------------ gestes a distance
	@Nullable
	private LivingEntity cibleGeste;
	private int delaiGeste;

	protected void preparer(LivingEntity cible, byte anim, int delai) {
		this.world.setEntityState(this, anim);
		this.cibleGeste = cible;
		this.delaiGeste = delai;
	}

	protected void lacher(LivingEntity cible) {
	}

	@Override
	protected int dureeSpeciale(byte id) {
		return id == ANIM_SORT ? 26 : id == ANIM_CRI ? 30 : id == ANIM_RECHARGE ? 18 : id == ANIM_TIR ? 24 : super.dureeSpeciale(id);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive())
			return;
		suivreCoup();
		if (this.delaiGeste > 0 && --this.delaiGeste == 0) {
			LivingEntity c = this.cibleGeste;
			this.cibleGeste = null;
			if (c != null && c.isAlive() && c.getDistanceSq(this) < 40 * 40)
				lacher(c);
		}
	}

	/** Le corps finit en fumee, comme sa monture (l'animation l'amincit au meme moment). */
	@Override
	protected void onDeathUpdate() {
		if (this.world.isRemote && this.deathTime > 12)
			for (int i = 0; i < 4; i++)
				this.world.addParticle(i == 0 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE, this.getPosXRandom(0.7), this.getPosYRandom(), this.getPosZRandom(0.7), 0, 0.05, 0);
		super.onDeathUpdate();
	}

	// ------------------------------------------------------------------ sons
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

	/** Une voix rauque de corbeau. */
	@Override
	protected float getSoundPitch() {
		return 0.55F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.08F;
	}

	/** Corps a corps : il approche, puis lance le geste de son rang. */
	static class Frapper extends MeleeSur {
		private final PillardEntity p;

		Frapper(PillardEntity p, double vitesse) {
			super(p, vitesse, true);
			this.p = p;
		}

		@Override
		protected void checkAndPerformAttack(LivingEntity cible, double distance) {
			if (this.p.aPortee(cible, 0))
				this.p.debuterCoup(cible);
		}
	}

	// ================================================================== Rodeur : deux dagues, il vole dans le sac puis file
	public static class Rodeur extends PillardEntity {
		public Rodeur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.81);
		}

		@Override
		protected int[] coups() {
			return new int[]{5, 9};
		}

		@Override
		protected int cadence() {
			return 24;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.25));
		}

		@Override
		protected void porter(LivingEntity cible, int rang) {
			cible.hurtResistantTime = 0;
			boolean touche = cible.attackEntityFrom(DamageSource.causeMobDamage(this), degats() * 0.6F);
			this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 0.6F, 1.6F);
			if (touche && rang == 1 && cible instanceof PlayerEntity && this.rand.nextInt(5) < 2)
				chaparder((PlayerEntity) cible);
		}
	}

	// ================================================================== Harponneur : cavalier, son harpon attire la proie
	public static class Harponneur extends PillardEntity implements IRangedAttackMob {
		public Harponneur(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.89);
			this.experienceValue = 14;
		}

		@Override
		protected boolean resteEnSelle() {
			return true;
		}

		@Override
		protected int dureeAttaque() {
			return 16;
		}

		@Override
		protected double allonge() {
			return 3.4;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.05, 60, 22F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			if (cible.getDistanceSq(this) < 3.4 * 3.4)
				debuterCoup(cible);
			else
				preparer(cible, ANIM_TIR, 12);
		}

		@Override
		protected void lacher(LivingEntity cible) {
			Harpon h = new Harpon(this.world, this);
			double dx = cible.getPosX() - this.getPosX(), dy = cible.getPosYHeight(0.4) - h.getPosY(), dz = cible.getPosZ() - this.getPosZ();
			double d = MathHelper.sqrt(dx * dx + dz * dz);
			h.shoot(dx, dy + d * 0.12, dz, 1.9F, 5.0F);
			this.world.addEntity(h);
			this.playSound(SoundEvents.ITEM_TRIDENT_THROW, 1F, 0.8F);
		}

		@Override
		public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
				@Nullable CompoundNBT tag) {
			ILivingEntityData r = super.onInitialSpawn(world, difficulty, reason, data, tag);
			if (!this.isPassenger() && (reason == SpawnReason.NATURAL || reason == SpawnReason.STRUCTURE || reason == SpawnReason.SPAWN_EGG || reason == SpawnReason.COMMAND
					|| reason == SpawnReason.CHUNK_GENERATION))
				mettreEnSelle(world, difficulty);
			return r;
		}
	}

	/** Le harpon : il tire sa victime vers le lanceur. Le client l'affiche comme un trident. */
	private static class Harpon extends TridentEntity {
		Harpon(World world, LivingEntity lanceur) {
			super(world, lanceur, new ItemStack(Items.TRIDENT));
			this.pickupStatus = PickupStatus.DISALLOWED;
		}

		@Override
		protected void onEntityHit(EntityRayTraceResult touche) {
			Entity e = touche.getEntity(), l = this.func_234616_v_();
			if (l instanceof PillardEntity && ((PillardEntity) l).memeCamp(e))
				return;
			super.onEntityHit(touche);
			if (e instanceof LivingEntity && e.isAlive() && l != null) {
				Vector3d v = l.getPositionVec().subtract(e.getPositionVec());
				v = new Vector3d(v.x, 0, v.z).normalize().scale(0.9 * (1 - ((LivingEntity) e).getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)));
				e.setMotion(v.x, 0.35, v.z);
				e.velocityChanged = true;
			}
			this.remove();
		}
	}

	// ================================================================== Enfumeuse : nuages aveuglants, esquive en fumee, soins
	public static class Enfumeuse extends PillardEntity implements IRangedAttackMob {
		private int prochaineEsquive;

		public Enfumeuse(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 0.84);
			this.experienceValue = 14;
		}

		@Override
		protected int dureeAttaque() {
			return 16;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 70, 15F));
		}

		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			if (cible.getDistanceSq(this) < 2.6 * 2.6)
				debuterCoup(cible);
			else
				preparer(cible, ANIM_SORT, 12);
		}

		/** Un nuage de fumee brulante sur l'ennemi ; la meme fumee referme les plaies des siens. */
		@Override
		protected void lacher(LivingEntity cible) {
			if (!(this.world instanceof ServerWorld))
				return;
			ServerWorld sw = (ServerWorld) this.world;
			this.playSound(SoundEvents.BLOCK_FIRE_EXTINGUISH, 0.8F, 0.6F);
			if (this.canEntityBeSeen(cible)) {
				Vector3d a = this.getPositionVec().add(0, 2.2, 0), v = cible.getPositionVec().add(0, cible.getHeight() * 0.5, 0).subtract(a);
				for (double k = 0; k <= 1; k += 0.05)
					sw.spawnParticle(ParticleTypes.LARGE_SMOKE, a.x + v.x * k, a.y + v.y * k + Math.sin(k * Math.PI), a.z + v.z * k, 1, 0.1, 0.1, 0.1, 0);
				cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 4.0F);
				AreaEffectCloudEntity n = new AreaEffectCloudEntity(sw, cible.getPosX(), cible.getPosY(), cible.getPosZ());
				n.setOwner(this);
				n.setRadius(2.6F);
				n.setDuration(80);
				n.setWaitTime(4);
				n.setParticleData(ParticleTypes.LARGE_SMOKE);
				n.addEffect(new EffectInstance(Effects.BLINDNESS, 50, 0));
				n.addEffect(new EffectInstance(Effects.SLOWNESS, 60, 1));
				sw.addEntity(n);
			}
			for (RatTribuEntity r : sw.getEntitiesWithinAABB(RatTribuEntity.class, this.getBoundingBox().grow(14, 10, 14),
					r -> duPeuple(r) && r.isAlive() && allies(this, r) && r.getHealth() < r.getMaxHealth()))
				r.heal(4.0F);
		}

		/** Frappee de pres, elle s'evapore et reapparait plus loin. */
		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			boolean ok = super.attackEntityFrom(source, amount);
			if (ok && !this.world.isRemote && this.isAlive() && !this.isPassenger() && this.ticksExisted >= this.prochaineEsquive
					&& source.getImmediateSource() instanceof LivingEntity) {
				this.prochaineEsquive = this.ticksExisted + 120;
				Fumecorbeau.fumee(this, 30);
				for (int i = 0; i < 10; i++) {
					double a = this.rand.nextDouble() * Math.PI * 2, d = 6 + this.rand.nextDouble() * 4;
					if (this.attemptTeleport(this.getPosX() + Math.cos(a) * d, this.getPosY() + this.rand.nextInt(4) - 1, this.getPosZ() + Math.sin(a) * d, false)) {
						Fumecorbeau.fumee(this, 30);
						this.playSound(SoundEvents.ENTITY_PHANTOM_FLAP, 1F, 0.8F);
						break;
					}
				}
			}
			return ok;
		}
	}

	// ================================================================== Roi Charognard : grande faux, il se nourrit des coups et appelle du renfort
	public static class Roi extends PillardEntity {
		private int prochainOrdre;
		private boolean renfort;

		public Roi(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world, 1.13);
			this.experienceValue = 60;
		}

		@Override
		protected int dureeAttaque() {
			return 24;
		}

		@Override
		protected int[] coups() {
			return new int[]{12};
		}

		@Override
		protected int cadence() {
			return 34;
		}

		@Override
		protected double allonge() {
			return 3.6;
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			this.goalSelector.addGoal(2, new Frapper(this, 1.15));
		}

		private boolean ennemi(LivingEntity l, LivingEntity cible) {
			return l != this && l.isAlive() && !memeCamp(l) && (l == cible || l instanceof PlayerEntity && !((PlayerEntity) l).isCreative() && !l.isSpectator());
		}

		/** La faux moissonne tout l'arc de cercle devant lui ; chaque vie prise le soigne. */
		@Override
		protected void porter(LivingEntity cible, int rang) {
			double p = allonge() + 1;
			Vector3d devant = cible.getPositionVec().subtract(this.getPositionVec());
			for (LivingEntity l : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(p, 2, p), l -> ennemi(l, cible))) {
				Vector3d v = l.getPositionVec().subtract(this.getPositionVec());
				if (l != cible && (l.getDistanceSq(this) > p * p || v.x * devant.x + v.z * devant.z < 0))
					continue;
				if (l.attackEntityFrom(DamageSource.causeMobDamage(this), degats())) {
					this.heal(l.isAlive() ? 4 : 15);
					l.addPotionEffect(new EffectInstance(Effects.WITHER, 60, 0));
				}
			}
			this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.2F, 0.6F);
			if (this.world instanceof ServerWorld) {
				Vector3d v = devant.normalize().scale(2.2);
				((ServerWorld) this.world).spawnParticle(ParticleTypes.SWEEP_ATTACK, this.getPosX() + v.x, cible.getPosYHeight(0.6), this.getPosZ() + v.z, 3, 0.8, 0.1, 0.8, 0);
			}
		}

		@Override
		public void livingTick() {
			super.livingTick();
			LivingEntity c = this.getAttackTarget();
			if (this.world.isRemote || !this.isAlive() || c == null)
				return;
			if (this.ticksExisted >= this.prochainOrdre) {
				this.prochainOrdre = this.ticksExisted + 300;
				crier();
				for (PillardEntity r : this.world.getEntitiesWithinAABB(PillardEntity.class, this.getBoundingBox().grow(24, 24, 24), r -> allies(this, r))) {
					r.addPotionEffect(new EffectInstance(Effects.STRENGTH, 160, 0));
					r.addPotionEffect(new EffectInstance(Effects.SPEED, 160, 0));
				}
			}
			if (!this.renfort && this.getHealth() < this.getMaxHealth() / 2) {
				this.renfort = true;
				crier();
				RaidCorbeaux.renfort((ServerWorld) this.world, this, c);
			}
		}

		private void crier() {
			this.world.setEntityState(this, ANIM_CRI);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_PHANTOM_DEATH, SoundCategory.HOSTILE, 2F, 0.5F);
		}

		@Override
		public void writeAdditional(CompoundNBT nbt) {
			super.writeAdditional(nbt);
			nbt.putBoolean("Renfort", this.renfort);
		}

		@Override
		public void readAdditional(CompoundNBT nbt) {
			super.readAdditional(nbt);
			this.renfort = nbt.getBoolean("Renfort");
		}

		@Override
		protected float getSoundPitch() {
			return super.getSoundPitch() * 0.75F;
		}
	}
}
