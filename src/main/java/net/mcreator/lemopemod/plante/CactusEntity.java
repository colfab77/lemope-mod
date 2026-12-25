package net.mcreator.lemopemod.plante;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.potion.Potions;
import net.minecraft.potion.PotionUtils;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.outils.MeleeSur;
import net.mcreator.lemopemod.nord.ActionAnimee;

import javax.annotation.Nullable;

/**
 * Les cactus vivants du desert : le colosse saguaro, le guerrier et le chamane. Paisibles, ils repoussent les morts-vivants ;
 * frapper l'un d'eux les reveille tous. Un peu d'eau, et ils font un cadeau.
 */
public class CactusEntity extends CreatureEntity implements IAnimatable, IRangedAttackMob {
	public enum Rang {
		COLOSSE("colosse_saguaro", 2.4F, 5.4F, 400, 18, 0.18, 10), GUERRIER("piquant_guerrier", 1.0F, 1.4F, 80, 9, 0.3, 8), CHAMANE("piquant_chamane", 1.0F, 2.3F,
				90, 9, 0.27, 6), GARDIEN("gardien_piquant", 1.0F, 1.4F, 120, 12, 0.3, 10);

		public final String nom;
		public final float largeur, hauteur;
		public final double vie, degats, vitesse, armure;

		Rang(String nom, float largeur, float hauteur, double vie, double degats, double vitesse, double armure) {
			this.nom = nom;
			this.largeur = largeur;
			this.hauteur = hauteur;
			this.vie = vie;
			this.degats = degats;
			this.vitesse = vitesse;
			this.armure = armure;
		}
	}

	/** Ticks entre deux cadeaux contre de l'eau (3 minutes). */
	private static final int MERCI = 3600;
	private static final byte COUP = 70, SOIN = 71;
	/** Le gardien sautille quand on s'occupe de lui. */
	protected static final byte JOIE = 72;
	private static final Item[] CADEAUX = {Items.CACTUS, Items.PINK_DYE, Items.SWEET_BERRIES, Items.GOLD_NUGGET, Items.HONEY_BOTTLE};

	private final AnimationFactory factory = new AnimationFactory(this);
	private final ActionAnimee action = new ActionAnimee();
	public final Rang rang;
	/** Ticks avant que le coup porte, puis avant le prochain ; ticks avant le prochain cadeau. */
	private int elan, recharge, merci;
	@Nullable
	private LivingEntity vise;
	/** Le coin ou il vit, s'il en a un (null : il erre dans le desert). */
	@Nullable
	private BlockPos foyer;
	private Vector3d epines = Vector3d.ZERO;

	public CactusEntity(EntityType<? extends CactusEntity> type, World world, Rang rang) {
		super(type, world);
		this.rang = rang;
		this.stepHeight = rang == Rang.COLOSSE ? 1.6F : 1F;
		this.ignoreFrustumCheck = rang == Rang.COLOSSE;
		this.experienceValue = rang == Rang.COLOSSE ? 30 : 6;
		if (world != null && !world.isRemote)
			buts();
	}

	/** Appele depuis le constructeur (et non registerGoals) : le rang doit etre connu. */
	private void buts() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		if (this.rang == Rang.CHAMANE)
			this.goalSelector.addGoal(1, new RangedAttackGoal(this, 1.0, 50, 12F));
		else {
			double portee = this.rang == Rang.COLOSSE ? 3.8 : 2.4;
			this.goalSelector.addGoal(1, new MeleeSur(this, this.rang == Rang.COLOSSE ? 1.3 : 1.2, true) {
				@Override
				protected double getAttackReachSqr(LivingEntity cible) {
					return portee * portee + cible.getWidth();
				}
			});
		}
		this.goalSelector.addGoal(4, new WaterAvoidingRandomWalkingGoal(this, 0.7));
		this.goalSelector.addGoal(5, new LookAtGoal(this, PlayerEntity.class, 8F));
		this.goalSelector.addGoal(6, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, CactusEntity.class).setCallsForHelp());
		if (this.rang == Rang.GARDIEN) { // il ne garde que sa maison, et ne prend pas part aux disputes du clan
			this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, MobEntity.class, 10, true, false, GardienPiquant::menace));
			return;
		}
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, 10, true, false,
				j -> j instanceof PlayerEntity && ClanPiquants.ennemi((PlayerEntity) j)));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, ZombieEntity.class, true));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractSkeletonEntity.class, true));
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Merci", this.merci);
		if (this.foyer != null)
			nbt.putLong("Foyer", this.foyer.toLong());
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.merci = Math.min(MERCI, nbt.getInt("Merci"));
		// les cactus nes avant l'augmentation de leur vie la recoivent aussi
		ModifiableAttributeInstance max = this.getAttribute(Attributes.MAX_HEALTH);
		if (max.getBaseValue() < this.rang.vie) {
			float part = this.getHealth() / this.getMaxHealth();
			max.setBaseValue(this.rang.vie);
			this.setHealth(part * this.getMaxHealth());
			this.getAttribute(Attributes.ARMOR).setBaseValue(this.rang.armure);
		}
		if (nbt.contains("Foyer"))
			habiter(BlockPos.fromLong(nbt.getLong("Foyer")));
	}

	/** Un cactus pose par un joueur (oeuf, distributeur) ou par une structure reste pres de chez lui : pratique pour peupler un village. */
	protected void habiter(BlockPos p) {
		this.foyer = p;
		this.setHomePosAndDistance(p, this.rang == Rang.GARDIEN ? 12 : 20);
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld monde, DifficultyInstance difficulte, SpawnReason raison, @Nullable ILivingEntityData donnees,
			@Nullable CompoundNBT nbt) {
		if (raison == SpawnReason.SPAWN_EGG || raison == SpawnReason.DISPENSER || raison == SpawnReason.STRUCTURE)
			habiter(this.getPosition());
		return super.onInitialSpawn(monde, difficulte, raison, donnees, nbt);
	}

	// ------------------------------------------------------------------ combat
	/** Le coup part tout de suite, mais ne porte que quand l'arme (ou le bras) arrive. */
	@Override
	public boolean attackEntityAsMob(Entity cible) {
		if (this.elan > 0 || this.recharge > 0 || !(cible instanceof LivingEntity))
			return false;
		this.vise = (LivingEntity) cible;
		this.elan = this.rang == Rang.COLOSSE ? 11 : 5;
		this.world.setEntityState(this, COUP);
		return true;
	}

	/** Chamane : des epines sortent de terre la ou se tenait la cible ; un pas de cote suffit. */
	@Override
	public void attackEntityWithRangedAttack(LivingEntity cible, float force) {
		if (this.elan > 0)
			return;
		this.vise = cible;
		this.epines = cible.getPositionVec();
		this.elan = 14;
		this.world.setEntityState(this, COUP);
		this.playSound(SoundEvents.ENTITY_EVOKER_PREPARE_ATTACK, 0.8F, 1.6F);
	}

	private void sable(double x, double y, double z, int n, double large) {
		((ServerWorld) this.world).spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.CACTUS.getDefaultState()), x, y, z, n, large, 0.3, large, 0.1);
	}

	/** Les degats d'un coup. */
	protected float coup() {
		return (float) this.rang.degats;
	}

	/** Un coup d'arme vient de porter. */
	protected void touche(LivingEntity cible) {
	}

	private void porter() {
		DamageSource source = DamageSource.causeMobDamage(this);
		float degats = coup();
		if (this.rang == Rang.GUERRIER || this.rang == Rang.GARDIEN) {
			this.recharge = 12;
			if (this.vise != null && this.vise.isAlive() && this.getDistanceSq(this.vise) < 9 && this.vise.attackEntityFrom(source, degats)) {
				this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 1F, 1.2F);
				touche(this.vise);
			}
			return;
		}
		boolean colosse = this.rang == Rang.COLOSSE;
		Vector3d ou = colosse ? this.getPositionVec().add(Vector3d.fromPitchYaw(0, this.renderYawOffset).scale(2.8)) : this.epines;
		double rayon = colosse ? 2.8 : 1.5;
		this.recharge = colosse ? 30 : 10;
		this.world.playSound(null, ou.x, ou.y, ou.z, colosse ? SoundEvents.ENTITY_IRON_GOLEM_ATTACK : SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, this.getSoundCategory(),
				1.5F, colosse ? 0.6F : 1.3F);
		sable(ou.x, ou.y + 0.4, ou.z, colosse ? 60 : 40, rayon * 0.5);
		for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class,
				new net.minecraft.util.math.AxisAlignedBB(ou.x - rayon, ou.y - 1.5, ou.z - rayon, ou.x + rayon, ou.y + 2.5, ou.z + rayon),
				x -> ennemi(x) && x.getDistanceSq(ou.x, x.getPosY(), ou.z) <= (rayon + 0.5) * (rayon + 0.5))) {
			if (e.attackEntityFrom(source, degats)) {
				e.setMotion(e.getMotion().add(0, colosse ? 0.45 : 0.3, 0));
				e.velocityChanged = true;
			}
		}
	}

	/** Un coup de zone ne blesse que l'adversaire et ceux qui s'en prennent aux cactus. */
	private boolean ennemi(LivingEntity e) {
		if (e instanceof CactusEntity || !e.isAlive())
			return false;
		if (e instanceof PlayerEntity && ClanPiquants.ennemi((PlayerEntity) e))
			return true;
		return e == this.vise || e == this.getAttackTarget() || e instanceof ZombieEntity || e instanceof AbstractSkeletonEntity
				|| e instanceof net.minecraft.entity.MobEntity && ((net.minecraft.entity.MobEntity) e).getAttackTarget() instanceof CactusEntity;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive())
			return;
		// pose avec une structure (ou emmene ailleurs) : son foyer est la ou il se trouve ; au premier tick, sa position est sure
		if (this.ticksExisted == 1 && this.foyer != null && !this.foyer.withinDistance(this.getPositionVec(), 48))
			habiter(this.getPosition());
		if (this.recharge > 0)
			this.recharge--;
		if (this.merci > 0)
			this.merci--;
		if (this.elan > 0) {
			if (this.rang == Rang.CHAMANE)
				sable(this.epines.x, this.epines.y + 0.1, this.epines.z, 3, 0.5); // le sol tremble : il faut bouger
			if (--this.elan == 0)
				porter();
		}
		if (this.ticksExisted % 20 == 0 && this.getAttackTarget() == null)
			defendre();
		if (this.ticksExisted % 60 == 0) {
			if (this.getAttackTarget() == null)
				this.heal(1);
			if (this.rang == Rang.CHAMANE && this.elan == 0)
				soigner();
		}
	}

	/** Un ami du clan se fait attaquer par un monstre : les cactus s'en melent. */
	private void defendre() {
		for (PlayerEntity j : this.world.getEntitiesWithinAABB(PlayerEntity.class, this.getBoundingBox().grow(16, 6, 16))) {
			LivingEntity m = j.getRevengeTarget();
			if (m instanceof IMob && m.isAlive() && m.getDistanceSq(this) < 400 && ClanPiquants.amitie(j) >= ClanPiquants.AMI) {
				this.setAttackTarget(m);
				return;
			}
		}
	}

	private void soigner() {
		boolean fait = false;
		for (CactusEntity c : this.world.getEntitiesWithinAABB(CactusEntity.class, this.getBoundingBox().grow(12, 5, 12),
				c -> c.isAlive() && c.getHealth() < c.getMaxHealth() * 0.9F)) {
			c.heal(6);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.HEART, c.getPosX(), c.getPosY() + c.getHeight(), c.getPosZ(), 4, 0.4, 0.3, 0.4, 0);
			fait = true;
		}
		if (fait) {
			this.world.setEntityState(this, SOIN);
			this.playSound(SoundEvents.ENTITY_EVOKER_CAST_SPELL, 0.8F, 1.7F);
		}
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float degats) {
		if (source == DamageSource.CACTUS || source == DamageSource.SWEET_BERRY_BUSH || source == DamageSource.FALL && this.rang == Rang.COLOSSE)
			return false;
		boolean touche = super.attackEntityFrom(source, degats);
		Entity qui = source.getImmediateSource(), auteur = source.getTrueSource();
		if (touche && !this.world.isRemote && this.rang != Rang.GARDIEN && auteur instanceof PlayerEntity && !((PlayerEntity) auteur).abilities.isCreativeMode)
			ClanPiquants.amitie((PlayerEntity) auteur, this.getHealth() <= 0 ? -6 : -1);
		// qui s'y frotte s'y pique : 40 % du coup revient a l'attaquant, a travers son armure (pas pour une fleche, ni pour un renvoi d'epines)
		if (touche && !this.world.isRemote && qui instanceof LivingEntity && !(qui instanceof CactusEntity)
				&& !(source instanceof EntityDamageSource && ((EntityDamageSource) source).getIsThornsDamage())) {
			DamageSource piquants = new EntityDamageSource("thorns", this).setIsThornsDamage().setDamageBypassesArmor();
			if (qui.attackEntityFrom(piquants, Math.max(2, Math.min(12, degats * 0.4F))))
				this.playSound(SoundEvents.ENCHANT_THORNS_HIT, 0.6F, 1.2F);
		}
		return touche;
	}

	// ------------------------------------------------------------------ un peu d'eau
	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack s = joueur.getHeldItem(main);
		boolean seau = s.getItem() == Items.WATER_BUCKET;
		if (!seau && !(s.getItem() == Items.POTION && PotionUtils.getPotionFromItem(s) == Potions.WATER))
			return main == Hand.MAIN_HAND && !joueur.isSneaking() ? accueillir(joueur) : super.func_230254_b_(joueur, main);
		if (!this.world.isRemote) {
			boolean fache = ClanPiquants.ennemi(joueur) || this.getAttackTarget() == joueur || ClanPiquants.amitie(joueur) < 0;
			if (!fache && this.merci > 0 && this.getHealth() >= this.getMaxHealth()) {
				// il n'a plus soif : on ne gaspille pas l'eau, et on dit quand revenir
				int s2 = this.merci / 20 + 1;
				joueur.sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "Il n'a plus soif. Prochain cadeau dans "
						+ (s2 >= 60 ? (s2 + 59) / 60 + " min." : s2 + " s.")), true);
				return ActionResultType.CONSUME;
			}
			if (!joueur.abilities.isCreativeMode) {
				s.shrink(1);
				ItemHandlerHelper.giveItemToPlayer(joueur, new ItemStack(seau ? Items.BUCKET : Items.GLASS_BOTTLE));
			}
			this.playSound(SoundEvents.ENTITY_GENERIC_DRINK, 1F, 0.7F);
			this.heal(10);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, this.getPosX(), this.getPosY() + this.getHeight() * 0.8, this.getPosZ(), 10,
					this.getWidth() * 0.5, 0.4, this.getWidth() * 0.5, 0);
			if (fache) {
				pardonner(joueur, seau ? 5 : 2);
			} else if (this.merci == 0) {
				this.merci = MERCI;
				ClanPiquants.amitie(joueur, 1);
				this.entityDropItem(new ItemStack(CADEAUX[this.rand.nextInt(CADEAUX.length)], this.rang == Rang.COLOSSE ? 3 : 1));
			}
		}
		return ActionResultType.func_233537_a_(this.world.isRemote);
	}

	/** L'eau offerte apres une dispute : chaque gorgee compte, sans attente, jusqu'a la paix ; alors tous les cactus autour se calment. */
	private void pardonner(PlayerEntity joueur, int gain) {
		int a = ClanPiquants.amitie(joueur);
		if (a < 0)
			ClanPiquants.amitie(joueur, Math.min(gain, -a));
		a = ClanPiquants.amitie(joueur);
		if (ClanPiquants.ennemi(joueur)) {
			joueur.sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "Il boit, encore méfiant. Amitié : " + a + " (paix à " + (ClanPiquants.ENNEMI + 1) + ")"), true);
			return;
		}
		for (CactusEntity c : this.world.getEntitiesWithinAABB(CactusEntity.class, this.getBoundingBox().grow(32, 12, 32)))
			if (c.getAttackTarget() == joueur || c.getRevengeTarget() == joueur) {
				c.targetSelector.getRunningGoals().forEach(PrioritizedGoal::resetTask); // sinon le but en cours reprend sa cible
				c.setAttackTarget(null);
				c.setRevengeTarget(null);
				c.elan = 0;
			}
		joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "Le clan te pardonne." + (a < 0 ? " Amitié : " + a : "")), true);
	}

	/** Clic droit sans eau : le chamane ouvre son troc, les autres expliquent comment leur parler. */
	private ActionResultType accueillir(PlayerEntity joueur) {
		if (joueur instanceof ServerPlayerEntity) {
			if (ClanPiquants.ennemi(joueur))
				joueur.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Le clan des Piquants se méfie de toi. Offre-leur de l'eau."), true);
			else if ((this.rang == Rang.CHAMANE || this.rang == Rang.COLOSSE) && ClanPiquants.attendEnfant(joueur))
				ChoixEnfant.ouvrir((ServerPlayerEntity) joueur, this);
			else if (this.rang == Rang.CHAMANE)
				ClanPiquants.ouvrir((ServerPlayerEntity) joueur, this);
			else
				joueur.sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "Accroupi + clic droit pour lui parler. Le chamane fait du troc."), true);
		}
		return ActionResultType.func_233537_a_(this.world.isRemote);
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource s) {
		return SoundEvents.BLOCK_WOOL_BREAK;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.BLOCK_WOOD_BREAK;
	}

	@Override
	protected float getSoundPitch() {
		return this.rang == Rang.COLOSSE ? 0.5F : 1.1F;
	}

	// ------------------------------------------------------------------ animations
	@Override
	protected void onDeathUpdate() {
		if (++this.deathTime < (this.rang == Rang.COLOSSE ? 42 : 26))
			return;
		this.remove();
		for (int i = 0; i < 20; i++)
			this.world.addParticle(ParticleTypes.POOF, this.getPosXRandom(1), this.getPosYRandom(), this.getPosZRandom(1), 0, 0.02, 0);
	}

	@Override
	public void handleStatusUpdate(byte id) {
		if (id == COUP)
			this.action.lancer("attack", this.rang == Rang.COLOSSE ? 26 : this.rang == Rang.CHAMANE ? 24 : 16, this.ticksExisted);
		else if (id == SOIN)
			this.action.lancer("soin", 28, this.ticksExisted);
		else if (id == JOIE)
			this.action.lancer("joie", 24, this.ticksExisted);
		else
			super.handleStatusUpdate(id);
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		boolean mort = this.getHealth() <= 0;
		event.getController().setAnimation(new AnimationBuilder().addAnimation(mort ? "death" : event.isMoving() ? "walk" : "idle",
				mort ? EDefaultLoopTypes.HOLD_ON_LAST_FRAME : EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState action(AnimationEvent<E> event) {
		return this.getHealth() <= 0 ? PlayState.STOP : this.action.jouer(event, this.ticksExisted);
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 5, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, "action", 2, this::action));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
