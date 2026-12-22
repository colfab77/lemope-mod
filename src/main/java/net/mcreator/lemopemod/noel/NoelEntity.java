package net.mcreator.lemopemod.noel;

import javax.annotation.Nullable;
import net.mcreator.lemopemod.outils.MeleeSur;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.BossInfo;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkHooks;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

/**
 * Le clan de Noel : Pere Noel, Mere Noel, Pere Fouettard et trois sortes de lutins (garde, artificier, archer).
 *
 * Toute l'annee, ils n'attaquent jamais les premiers (choix de colfab77 : neutres hors decembre, et en decembre ils font la fete).
 * Celui qui frappe l'un d'eux a tout le clan (28 blocs) contre lui :
 * - Pere Noel : coup de carillon (onde de choc autour de lui) et pluie de cadeaux pieges ;
 * - Mere Noel : etoile de givre (degats, lenteur) qui soigne aussi les siens ;
 * - Pere Fouettard : coup de fouet de loin, qui ramene la cible vers lui ;
 * - garde : hallebarde en sucre d'orge, pare souvent de face ; artificier : lance des cadeaux allumes ; archer : fleches de glace.
 * Clic droit : ils parlent ; en decembre le Pere Noel donne un cadeau par jour.
 * Modeles, textures et animations : outils/noel/fabriquer.py.
 */
public class NoelEntity extends MonsterEntity implements IAnimatable, IRangedAttackMob {
	public static final int PERE = 0, MERE = 1, FOUETTARD = 2, GARDE = 3, ARTIFICIER = 4, ARCHER = 5;
	public static final String[] NOMS = {"pere", "mere", "fouettard", "garde", "artificier", "archer"};
	static final int TEINTES = 3;
	private static final byte ANIM_1 = 70, ANIM_2 = 71, ANIM_SALUT = 72;
	private static final DataParameter<Integer> TEINTE = EntityDataManager.createKey(NoelEntity.class, DataSerializers.VARINT);

	/** Animation d'attaque normale, special 1, special 2 (par role) et leurs durees en ticks. */
	private static final String[] FRAPPE = {"attack_marteau", "attack", "fouet", "attack_naginata", "attack", "attack"};
	private static final String[] SPECIAL_1 = {"carillon", "sort", "fouet", "bloque", "lance", "tir_arc"};
	private static final int[] DUREE_1 = {32, 30, 22, 12, 18, 26};

	private final AnimationFactory factory = new AnimationFactory(this);
	private final ServerBossInfo barre = new net.mcreator.lemopemod.equilibre.BarreBoss(this, BossInfo.Color.RED, BossInfo.Overlay.NOTCHED_10);
	private int recharge = 40, parleDans, actionDans = -1, action;

	public NoelEntity(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = chef() ? (qui() == PERE ? 150 : 60) : 8;
		this.barre.setVisible(false);
	}

	/** Le role vient du type (il faut le connaitre des la construction, pour les buts d'IA). */
	public final int qui() {
		EntityType<?> t = this.getType();
		return t == ClanNoel.pere ? PERE : t == ClanNoel.mere ? MERE : t == ClanNoel.fouettard ? FOUETTARD : t == ClanNoel.garde ? GARDE : t == ClanNoel.artificier ? ARTIFICIER : ARCHER;
	}

	public boolean chef() {
		return qui() <= FOUETTARD;
	}

	/** Le nom des fichiers de texture : les lutins ont trois teintes. */
	public String texture() {
		return chef() ? NOMS[qui()] : NOMS[qui()] + "_" + MathHelper.clamp(this.dataManager.get(TEINTE), 0, TEINTES - 1);
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(TEINTE, 0);
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected void registerGoals() {
		int q = qui();
		this.goalSelector.addGoal(0, new SwimGoal(this));
		if (q == MERE)
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 60, 14.0F));
		else if (q == ARTIFICIER)
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.1, 70, 11.0F));
		else if (q == ARCHER)
			this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.1, 45, 16.0F));
		else
			this.goalSelector.addGoal(2, new MeleeSur(this, q == PERE ? 1.1 : 1.25, true));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.7));
		this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 8.0F));
		this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, NoelEntity.class, CadeauPiege.class));
	}

	@Override
	@Nullable
	public ILivingEntityData onInitialSpawn(IServerWorld world, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT nbt) {
		this.dataManager.set(TEINTE, this.rand.nextInt(TEINTES));
		// poses expres (oeuf, commande), ils restent ; apparus tout seuls, ils repartent comme les autres creatures
		if (reason == SpawnReason.SPAWN_EGG || reason == SpawnReason.COMMAND)
			this.enablePersistence();
		return super.onInitialSpawn(world, difficulty, reason, data, nbt);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Teinte", this.dataManager.get(TEINTE));
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.dataManager.set(TEINTE, nbt.getInt("Teinte"));
		if (this.hasCustomName())
			this.barre.setName(this.getDisplayName());
	}

	@Override
	public boolean isOnSameTeam(Entity autre) {
		return autre instanceof NoelEntity || autre instanceof CadeauPiege || super.isOnSameTeam(autre);
	}

	// ================================================================== parler
	private static final String[][] FETE = {
			{"Ho, ho, ho ! Même la guerre se tait pour le solstice.", "J'ai une liste. Ton nom y est. Du bon côté... pour l'instant."},
			{"Approche du feu, voyageur. Ici, l'hiver t'épargne.", "Les étoiles de givre ne mentent pas : l'année sera rude, et belle."},
			{"Tu as été sage ? Dommage.", "En décembre, je range le fouet. En décembre seulement."},
			{"Halte ! Ah, un invité. Passe.", "Cette hallebarde se mange, mais ne le dis à personne."},
			{"Ce paquet-là ? Non, non, surtout ne l'ouvre pas !", "J'ai encore tous mes doigts. Presque."},
			{"Mes flèches sont en glace. Elles fondent, il n'y a jamais de preuve.", "Chut. J'écoute la neige."}};
	private static final String[][] RESTE = {
			{"Noël est loin. Reviens en décembre, petit.", "Le marteau se repose. Ne le réveille pas."},
			{"Le clan prépare l'hiver. Laisse-le travailler.", "Reviens quand la neige chantera."},
			{"Je compte les fautes. Toute l'année.", "Passe ton chemin tant que ma chaîne dort."},
			{"Pas de cadeau avant décembre. C'est le règlement.", "Circule, il n'y a rien à déballer."},
			{"Pas touche aux paquets !", "Je suis en train d'essayer une nouvelle mèche. Recule un peu."},
			{"Je te vois depuis longtemps, tu sais.", "Décembre viendra bien assez vite."}};

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (main != Hand.MAIN_HAND || this.getAttackTarget() != null)
			return super.func_230254_b_(joueur, main);
		if (!this.world.isRemote && this.parleDans <= 0) {
			this.parleDans = 40;
			this.getNavigator().clearPath();
			this.getLookController().setLookPositionWithEntity(joueur, 30.0F, 30.0F);
			this.world.setEntityState(this, ANIM_SALUT);
			String phrase;
			if (qui() == PERE && Fetes.cadeauDuPereNoel(joueur))
				phrase = "Tiens, celui-ci est pour toi. Reviens demain, ma hotte est profonde.";
			else {
				String[] r = (Fetes.decembre() ? FETE : RESTE)[qui()];
				phrase = r[this.rand.nextInt(r.length)];
			}
			joueur.sendStatusMessage(this.getDisplayName().deepCopy().mergeStyle(TextFormatting.RED)
					.append(new StringTextComponent(TextFormatting.GRAY + " : « " + TextFormatting.WHITE + phrase + TextFormatting.GRAY + " »")), false);
			this.playSound(SoundEvents.BLOCK_NOTE_BLOCK_BELL, 0.8F, chef() ? 0.7F : 1.4F);
		}
		return ActionResultType.func_233537_a_(this.world.isRemote);
	}

	// ================================================================== combat
	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		Entity src = source.getTrueSource();
		if (src instanceof NoelEntity || src instanceof CadeauPiege)
			return false;
		// la rondache du garde arrete un coup de face sur trois
		if (qui() == GARDE && src != null && !this.world.isRemote && !source.isUnblockable() && this.rand.nextInt(3) == 0
				&& src.getPositionVec().subtract(this.getPositionVec()).dotProduct(this.getLookVec()) > 0) {
			this.world.setEntityState(this, ANIM_1);
			this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1F, 1.2F);
			amount *= 0.25F;
		}
		boolean ok = super.attackEntityFrom(source, amount);
		if (ok && src instanceof LivingEntity && !this.world.isRemote)
			appelerLeClan((LivingEntity) src);
		return ok;
	}

	private void appelerLeClan(LivingEntity agresseur) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		for (NoelEntity n : this.world.getEntitiesWithinAABB(NoelEntity.class, this.getBoundingBox().grow(28, 12, 28), n -> n != this)) {
			LivingEntity c = n.getAttackTarget();
			if (c == null || !c.isAlive()) {
				n.setRevengeTarget(agresseur);
				n.setAttackTarget(agresseur);
			}
		}
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote)
			return;
		if (this.parleDans > 0)
			this.parleDans--;
		if (this.recharge > 0)
			this.recharge--;
		LivingEntity cible = this.getAttackTarget();
		if (this.actionDans > 0 && --this.actionDans == 0 && cible != null && cible.isAlive())
			agir(cible);
		if (cible == null || !cible.isAlive() || this.recharge > 0)
			return;
		double d = this.getDistance(cible);
		if (qui() == PERE && d < 18) {
			boolean pres = d < 5.5;
			preparer(pres ? 1 : 2, pres ? 14 : 18);
			this.recharge = 130 + this.rand.nextInt(50);
		} else if (qui() == FOUETTARD && d > 2.5 && d < 10 && this.canEntityBeSeen(cible)) {
			preparer(1, 11);
			this.recharge = 60 + this.rand.nextInt(30);
		}
	}

	@Override
	protected void updateAITasks() {
		super.updateAITasks();
		if (qui() == PERE) {
			this.barre.setPercent(this.getHealth() / this.getMaxHealth());
			this.barre.setVisible(this.getAttackTarget() != null);
		}
	}

	@Override
	public void addTrackingPlayer(ServerPlayerEntity joueur) {
		super.addTrackingPlayer(joueur);
		if (qui() == PERE)
			this.barre.addPlayer(joueur);
	}

	@Override
	public void removeTrackingPlayer(ServerPlayerEntity joueur) {
		super.removeTrackingPlayer(joueur);
		this.barre.removePlayer(joueur);
	}

	private void preparer(int numero, int delai) {
		this.action = numero;
		this.actionDans = delai;
		this.world.setEntityState(this, numero == 1 ? ANIM_1 : ANIM_2);
	}

	/** Mere Noel, artificier et archer : l'attaque a distance commence par l'animation. */
	@Override
	public void attackEntityWithRangedAttack(LivingEntity cible, float puissance) {
		preparer(1, qui() == ARCHER ? 19 : qui() == MERE ? 14 : 10);
	}

	private void agir(LivingEntity cible) {
		ServerWorld sw = (ServerWorld) this.world;
		switch (qui()) {
			case PERE :
				if (this.action == 1)
					carillon(sw);
				else
					pluie(cible);
				break;
			case MERE :
				givre(sw, cible);
				break;
			case FOUETTARD :
				fouetter(sw, cible);
				break;
			case ARTIFICIER : {
				if (this.world.getEntitiesWithinAABB(CadeauPiege.class, this.getBoundingBox().grow(16), c -> c.getEtat() == CadeauPiege.ALLUME).size() >= 6)
					break;
				Vector3d de = this.getPositionVec().add(0, this.getHeight() + 0.2, 0);
				Vector3d v = cible.getPositionVec().subtract(de);
				double h = Math.sqrt(v.x * v.x + v.z * v.z);
				double k = Math.min(0.9, 0.075 * h) / Math.max(0.1, h);
				CadeauPiege.lancer(this.world, de, new Vector3d(v.x * k, 0.42, v.z * k), cible, 40);
				this.playSound(SoundEvents.ENTITY_SNOWBALL_THROW, 1F, 0.7F);
				break;
			}
			case ARCHER : {
				ArrowEntity f = new ArrowEntity(this.world, this);
				f.setDamage(2.5);
				f.addEffect(new EffectInstance(Effects.SLOWNESS, 60, 1));
				f.pickupStatus = AbstractArrowEntity.PickupStatus.DISALLOWED;
				double dx = cible.getPosX() - this.getPosX(), dy = cible.getPosYHeight(0.33) - f.getPosY(), dz = cible.getPosZ() - this.getPosZ();
				f.shoot(dx, dy + MathHelper.sqrt(dx * dx + dz * dz) * 0.17, dz, 1.7F, 5F);
				this.playSound(SoundEvents.ENTITY_ARROW_SHOOT, 1F, 1.3F);
				this.world.addEntity(f);
				break;
			}
			default :
				break;
		}
	}

	/** Qui recoit les attaques de zone : la cible, et ceux qui s'en prennent au clan. */
	private boolean ennemi(LivingEntity e) {
		if (e == this || e instanceof NoelEntity || e instanceof CadeauPiege || !e.isAlive())
			return false;
		if (e instanceof PlayerEntity && (((PlayerEntity) e).isCreative() || e.isSpectator()))
			return false;
		return e == this.getAttackTarget() || e instanceof MobEntity && ((MobEntity) e).getAttackTarget() instanceof NoelEntity;
	}

	/** Le marteau-cloche frappe le sol : onde de choc qui projette tout ennemi a 6 blocs. */
	private void carillon(ServerWorld sw) {
		sw.playSound(null, this.getPosition(), SoundEvents.BLOCK_BELL_USE, SoundCategory.HOSTILE, 3F, 0.5F);
		sw.playSound(null, this.getPosition(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE, 1F, 0.7F);
		for (int i = 0; i < 48; i++) {
			double a = i * Math.PI / 24;
			for (int r = 2; r <= 6; r += 2)
				sw.spawnParticle(ParticleTypes.CLOUD, this.getPosX() + Math.cos(a) * r, this.getPosY() + 0.2, this.getPosZ() + Math.sin(a) * r, 1, 0, 0.05, 0, 0.02);
		}
		for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(6, 2, 6), this::ennemi)) {
			if (e.attackEntityFrom(DamageSource.causeMobDamage(this), 9F)) {
				Vector3d v = e.getPositionVec().subtract(this.getPositionVec()).normalize();
				e.addVelocity(v.x * 0.9, 0.55, v.z * 0.9);
				e.velocityChanged = true;
				e.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 1));
			}
		}
	}

	/** Une brassee de cadeaux pieges tombe autour de la cible. */
	private void pluie(LivingEntity cible) {
		this.playSound(SoundEvents.ENTITY_EVOKER_CAST_SPELL, 1.5F, 0.6F);
		for (int i = 0; i < 4; i++) {
			double a = this.rand.nextDouble() * Math.PI * 2, r = 1 + this.rand.nextDouble() * 3;
			Vector3d p = new Vector3d(cible.getPosX() + Math.cos(a) * r, cible.getPosY() + 5 + i, cible.getPosZ() + Math.sin(a) * r);
			// sous un plafond, ils partent de la hotte
			if (!this.world.getBlockState(new BlockPos(p)).isAir())
				p = this.getPositionVec().add(0, this.getHeight() + 0.2, 0);
			CadeauPiege.lancer(this.world, p, new Vector3d(0, -0.1, 0), cible, 34 + i * 6);
		}
	}

	private void givre(ServerWorld sw, LivingEntity cible) {
		Vector3d a = this.getPositionVec().add(0, this.getHeight(), 0), b = cible.getPositionVec().add(0, cible.getHeight() * 0.6, 0);
		for (int i = 0; i <= 20; i++) {
			Vector3d p = a.add(b.subtract(a).scale(i / 20.0));
			sw.spawnParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.04, 0.04, 0.04, 0.0);
		}
		sw.spawnParticle(ParticleTypes.ITEM_SNOWBALL, b.x, b.y, b.z, 30, 0.4, 0.6, 0.4, 0.1);
		sw.playSound(null, cible.getPosition(), SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.HOSTILE, 1.2F, 0.8F);
		if (this.canEntityBeSeen(cible) && cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 5F)) {
			cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 70, 2));
			cible.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 70, 0));
		}
		for (NoelEntity n : this.world.getEntitiesWithinAABB(NoelEntity.class, this.getBoundingBox().grow(10, 5, 10)))
			if (n.getHealth() < n.getMaxHealth()) {
				n.heal(4F);
				sw.spawnParticle(ParticleTypes.HAPPY_VILLAGER, n.getPosX(), n.getPosYHeight(0.8), n.getPosZ(), 6, 0.3, 0.4, 0.3, 0);
			}
	}

	private void fouetter(ServerWorld sw, LivingEntity cible) {
		sw.playSound(null, this.getPosition(), SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, SoundCategory.HOSTILE, 1.5F, 1.6F);
		if (this.getDistance(cible) > 11 || !this.canEntityBeSeen(cible))
			return;
		Vector3d a = this.getPositionVec().add(0, 1.4, 0), b = cible.getPositionVec().add(0, cible.getHeight() * 0.5, 0);
		for (int i = 0; i <= 14; i++) {
			Vector3d p = a.add(b.subtract(a).scale(i / 14.0));
			sw.spawnParticle(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
		}
		if (cible.attackEntityFrom(DamageSource.causeMobDamage(this), 6F)) {
			Vector3d v = a.subtract(b).normalize();
			cible.setMotion(v.x * 0.95, 0.35, v.z * 0.95);
			cible.velocityChanged = true;
			cible.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 60, 0));
		}
	}

	// ================================================================== sons et mort
	@Override
	@Nullable
	protected SoundEvent getAmbientSound() {
		return chef() ? null : SoundEvents.ENTITY_VINDICATOR_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return qui() == MERE ? SoundEvents.ENTITY_WITCH_HURT : qui() == FOUETTARD ? SoundEvents.ENTITY_RAVAGER_HURT : SoundEvents.ENTITY_VINDICATOR_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return qui() == MERE ? SoundEvents.ENTITY_WITCH_DEATH : qui() == FOUETTARD ? SoundEvents.ENTITY_RAVAGER_DEATH : SoundEvents.ENTITY_VINDICATOR_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return (qui() == PERE ? 0.6F : qui() == FOUETTARD ? 0.8F : qui() == MERE ? 1.1F : 1.7F) + this.rand.nextFloat() * 0.1F;
	}

	@Override
	protected void onDeathUpdate() {
		++this.deathTime;
		if (this.deathTime >= 30) {
			this.remove();
			for (int i = 0; i < 20; ++i)
				this.world.addParticle(ParticleTypes.ITEM_SNOWBALL, this.getPosXRandom(1.0D), this.getPosYRandom(), this.getPosZRandom(1.0D), 0, 0.05, 0);
		}
	}

	// ================================================================== animations
	private String speciale = "", joue = "";
	private int specialeFin;
	private boolean frappe;
	private long debutFrappe;

	@Override
	public void handleStatusUpdate(byte id) {
		if (id == ANIM_1 || id == ANIM_2 || id == ANIM_SALUT) {
			this.speciale = id == ANIM_1 ? SPECIAL_1[qui()] : id == ANIM_2 ? "pluie" : "salut";
			this.specialeFin = this.ticksExisted + (id == ANIM_1 ? DUREE_1[qui()] : id == ANIM_2 ? 32 : 40);
			this.joue = "";
		} else
			super.handleStatusUpdate(id);
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		AnimationController<?> c = event.getController();
		if (this.dead || this.getHealth() <= 0)
			c.setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
		else
			c.setAnimation(new AnimationBuilder().addAnimation(!event.isMoving() ? "idle" : this.isAggressive() ? "run" : "walk", EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState attaque(AnimationEvent<E> event) {
		if (this.dead || this.getHealth() <= 0 || this.ticksExisted < this.specialeFin)
			return PlayState.STOP;
		if (getSwingProgress(event.getPartialTick()) > 0f && !this.frappe) {
			this.frappe = true;
			this.debutFrappe = this.world.getGameTime();
			event.getController().markNeedsReload();
			event.getController().setAnimation(new AnimationBuilder().addAnimation(FRAPPE[qui()], EDefaultLoopTypes.PLAY_ONCE));
		}
		if (this.frappe && this.debutFrappe + (qui() == PERE ? 22L : 18L) <= this.world.getGameTime())
			this.frappe = false;
		return this.frappe ? PlayState.CONTINUE : PlayState.STOP;
	}

	private <E extends IAnimatable> PlayState special(AnimationEvent<E> event) {
		if (this.dead || this.getHealth() <= 0 || this.ticksExisted >= this.specialeFin) {
			this.joue = "";
			event.getController().markNeedsReload();
			return PlayState.STOP;
		}
		if (!this.speciale.equals(this.joue)) {
			this.joue = this.speciale;
			event.getController().markNeedsReload();
		}
		event.getController().setAnimation(new AnimationBuilder().addAnimation(this.speciale, EDefaultLoopTypes.PLAY_ONCE));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 4, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 2, this::attaque));
		data.addAnimationController(new AnimationController<>(this, "special", 2, this::special));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
