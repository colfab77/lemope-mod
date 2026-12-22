package net.mcreator.lemopemod.plante;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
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
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.RangedAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.LivingEntity;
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
		COLOSSE("colosse_saguaro", 2.4F, 5.4F, 180, 14, 0.18, 8), GUERRIER("piquant_guerrier", 1.0F, 1.4F, 34, 6, 0.3, 4), CHAMANE("piquant_chamane", 1.0F, 2.3F,
				40, 6, 0.27, 2);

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

	private static final byte COUP = 70, SOIN = 71;
	private static final Item[] CADEAUX = {Items.CACTUS, Items.PINK_DYE, Items.SWEET_BERRIES, Items.GOLD_NUGGET, Items.HONEY_BOTTLE};

	private final AnimationFactory factory = new AnimationFactory(this);
	private final ActionAnimee action = new ActionAnimee();
	public final Rang rang;
	/** Ticks avant que le coup porte, puis avant le prochain ; ticks avant le prochain cadeau. */
	private int elan, recharge, merci;
	@Nullable
	private LivingEntity vise;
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
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.merci = nbt.getInt("Merci");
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

	private void porter() {
		DamageSource source = DamageSource.causeMobDamage(this);
		float degats = (float) this.rang.degats;
		if (this.rang == Rang.GUERRIER) {
			this.recharge = 12;
			if (this.vise != null && this.vise.isAlive() && this.getDistanceSq(this.vise) < 9 && this.vise.attackEntityFrom(source, degats))
				this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 1F, 1.2F);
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
		return e == this.vise || e == this.getAttackTarget() || e instanceof ZombieEntity || e instanceof AbstractSkeletonEntity
				|| e instanceof net.minecraft.entity.MobEntity && ((net.minecraft.entity.MobEntity) e).getAttackTarget() instanceof CactusEntity;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive())
			return;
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
		if (this.ticksExisted % 60 == 0) {
			if (this.getAttackTarget() == null)
				this.heal(1);
			if (this.rang == Rang.CHAMANE && this.elan == 0)
				soigner();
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
		Entity qui = source.getImmediateSource();
		// qui s'y frotte s'y pique (mais une arme d'hast ou une fleche ne craint rien)
		if (touche && !this.world.isRemote && qui instanceof LivingEntity && !(qui instanceof CactusEntity) && qui.getDistanceSq(this) < 9 + this.getWidth() * this.getWidth()
				&& ((LivingEntity) qui).getHeldItemMainhand().isEmpty())
			qui.attackEntityFrom(DamageSource.CACTUS, 2);
		return touche;
	}

	// ------------------------------------------------------------------ un peu d'eau
	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack s = joueur.getHeldItem(main);
		boolean seau = s.getItem() == Items.WATER_BUCKET;
		if (!seau && !(s.getItem() == Items.POTION && PotionUtils.getPotionFromItem(s) == Potions.WATER) || this.getAttackTarget() == joueur)
			return super.func_230254_b_(joueur, main);
		if (!this.world.isRemote) {
			if (!joueur.abilities.isCreativeMode)
				joueur.setHeldItem(main, new ItemStack(seau ? Items.BUCKET : Items.GLASS_BOTTLE));
			this.playSound(SoundEvents.ENTITY_GENERIC_DRINK, 1F, 0.7F);
			this.heal(10);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, this.getPosX(), this.getPosY() + this.getHeight() * 0.8, this.getPosZ(), 10,
					this.getWidth() * 0.5, 0.4, this.getWidth() * 0.5, 0);
			if (this.merci == 0) {
				this.merci = 6000;
				this.entityDropItem(new ItemStack(CADEAUX[this.rand.nextInt(CADEAUX.length)], this.rang == Rang.COLOSSE ? 3 : 1));
			}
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
