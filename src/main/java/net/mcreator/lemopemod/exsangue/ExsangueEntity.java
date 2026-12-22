package net.mcreator.lemopemod.exsangue;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureAttribute;

import net.mcreator.lemopemod.outils.OrdreAnimations;
import net.mcreator.lemopemod.outils.MeleeSur;
import net.mcreator.lemopemod.LemopeBossMMO;

import javax.annotation.Nullable;

/**
 * Les Exsangues, la seconde espece de vampires : des betes affamees, a l'oppose de la cour d'Arkhangrad (vampire/).
 * Ce qu'ils ont tous : ce sont des morts-vivants, ils boivent le sang qu'ils font couler, et le feu les blesse davantage.
 * Attaques annoncees : LemopeBossExsangues. Modeles et animations : outils/exsangues/fabriquer.py.
 */
public abstract class ExsangueEntity extends MonsterEntity implements IAnimatable {
	static final RedstoneParticleData SANG = new RedstoneParticleData(0.8F, 0.02F, 0.06F, 1.6F);
	private static final DataParameter<Byte> ETAT = EntityDataManager.createKey(ExsangueEntity.class, DataSerializers.BYTE);
	private static final DataParameter<Boolean> COMBAT = EntityDataManager.createKey(ExsangueEntity.class, DataSerializers.BOOLEAN);
	/** Codes envoyes au client, juste avant ceux de LemopeBossMMO (71 a 86). */
	static final byte SALUT = 68, PHASE = 69, REVEIL = 70;
	static final int DUREE_REVEIL = 24, DUREE_PHASE = 60, DUREE_SALUT = 40;

	private final AnimationFactory factory = new AnimationFactory(this);
	/** Ticks pendant lesquels il ne peut rien faire (il se reveille, il est sonne...). */
	protected int leve;
	/** Tant qu'un seigneur en paix le retient (SeigneurEntity), il ne chasse pas les joueurs. */
	private int retenu;

	protected ExsangueEntity(EntityType<? extends ExsangueEntity> type, World world, int experience) {
		super(type, world);
		this.stepHeight = 1.1F;
		this.experienceValue = experience;
	}

	/** Distance de frappe au corps a corps, en blocs. */
	protected abstract double portee();

	/** Part des degats infliges qu'il recupere en vie. */
	protected float soif() {
		return 0.35F;
	}

	/** Il voit ses proies ; le Rampant, aveugle, a sa propre facon de les trouver. */
	protected boolean chasseALaVue() {
		return true;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.goalSelector.addGoal(2, new MeleeSur(this, 1.2, true) {
			@Override
			protected double getAttackReachSqr(LivingEntity cible) {
				return portee() * portee() + cible.getWidth();
			}
		});
		this.goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.7));
		this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 12F));
		this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, ExsangueEntity.class).setCallsForHelp());
		if (chasseALaVue())
			this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(ETAT, (byte) 0);
		this.dataManager.register(COMBAT, false);
	}

	/** 0 : il va et vient. Les autres valeurs appartiennent a chaque espece. */
	public int getEtat() {
		return this.dataManager.get(ETAT);
	}

	protected void setEtat(int etat) {
		this.dataManager.set(ETAT, (byte) etat);
	}

	/** Peut-il lancer ses attaques annoncees ? */
	public boolean pretAuCombat() {
		return getEtat() == 0 && this.leve <= 0;
	}

	@Override
	protected boolean isMovementBlocked() {
		return super.isMovementBlocked() || this.leve > 0;
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	public CreatureAttribute getCreatureAttribute() {
		return CreatureAttribute.UNDEAD;
	}

	@Override
	public boolean isOnSameTeam(Entity autre) {
		return autre instanceof ExsangueEntity || super.isOnSameTeam(autre);
	}

	/** Une proie possible pour les recherches faites a la main. */
	static boolean proie(LivingEntity c) {
		return c != null && c.isAlive() && !(c instanceof PlayerEntity && (((PlayerEntity) c).isCreative() || c.isSpectator()));
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote)
			return;
		if (this.leve > 0)
			this.leve--;
		if (this.retenu > 0)
			this.retenu--;
		LivingEntity cible = this.getAttackTarget();
		this.dataManager.set(COMBAT, cible != null && cible.isAlive());
	}

	void retenir(int ticks) {
		this.retenu = ticks;
	}

	/** Retenu, il ne s'en prend qu'au joueur qui l'a frappe. */
	@Override
	public void setAttackTarget(@Nullable LivingEntity cible) {
		super.setAttackTarget(this.retenu > 0 && cible instanceof PlayerEntity && cible != this.getRevengeTarget() ? null : cible);
	}

	/** Vrai si le soleil le touche en ce moment. */
	protected boolean auSoleil() {
		return this.world.isDaytime() && !this.world.isRaining() && this.getBrightness() > 0.5F && this.world.canSeeSky(this.getPosition().up((int) this.getHeight()));
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float degats) {
		if (source == DamageSource.FALL || source == DamageSource.IN_WALL)
			return false;
		return super.attackEntityFrom(source, source.isFireDamage() ? degats * 1.5F : degats);
	}

	@Override
	public boolean attackEntityAsMob(Entity cible) {
		boolean touche = super.attackEntityAsMob(cible);
		if (touche && cible instanceof LivingEntity && !((LivingEntity) cible).isEntityUndead())
			boire((LivingEntity) cible, (float) this.getAttributeValue(net.minecraft.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * soif());
		return touche;
	}

	/** Le sang va de la victime au vampire. */
	public void boire(LivingEntity victime, float soin) {
		this.heal(soin);
		if (!(this.world instanceof ServerWorld))
			return;
		ServerWorld sw = (ServerWorld) this.world;
		for (int i = 0; i <= 6; i++) {
			double f = i / 6.0;
			sw.spawnParticle(SANG, victime.getPosX() + (this.getPosX() - victime.getPosX()) * f, victime.getPosYHeight(0.7) + (this.getPosYHeight(0.7) - victime.getPosYHeight(0.7)) * f,
					victime.getPosZ() + (this.getPosZ() - victime.getPosZ()) * f, 2, 0.1, 0.1, 0.1, 0);
		}
	}

	@Override
	public boolean onLivingFall(float distance, float multiplicateur) {
		return false;
	}

	@Override
	public int getTalkInterval() {
		return 160;
	}

	// ------------------------------------------------------------------ animations
	private String speciale = "";
	private int specialeFin;
	private boolean relancer;

	/** Le geste en cours cote client (vide s'il n'y en a pas) : le rendu en a besoin pour ouvrir les ailes. */
	public String geste() {
		return this.ticksExisted < this.specialeFin ? this.speciale : "";
	}

	/** Ticks restants du geste en cours. */
	public int resteDuGeste() {
		return Math.max(0, this.specialeFin - this.ticksExisted);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void handleStatusUpdate(byte id) {
		String nom = id == REVEIL ? "reveil" : id == PHASE ? "phase" : id == SALUT ? "salut" : LemopeBossMMO.nomAnimation(id);
		if (nom == null) {
			super.handleStatusUpdate(id);
			return;
		}
		this.speciale = nom;
		this.specialeFin = this.ticksExisted + (id == REVEIL ? DUREE_REVEIL : id == PHASE ? DUREE_PHASE : id == SALUT ? DUREE_SALUT : LemopeBossMMO.dureeAnimation(id));
		this.relancer = true;
	}

	/** Les ailes et les grands bras depassent largement la boite de collision. */
	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(5, 3, 5);
	}

	protected int dureeMort() {
		return 50;
	}

	/** Le temps de jouer l'animation de mort. */
	@Override
	protected void onDeathUpdate() {
		if (++this.deathTime < dureeMort())
			return;
		this.remove();
		for (int i = 0; i < 30; i++)
			this.world.addParticle(i % 2 == 0 ? SANG : ParticleTypes.ASH, this.getPosXRandom(1), this.getPosYRandom(), this.getPosZRandom(1), 0, 0.05, 0);
	}

	/** Animation de fond selon l'etat ; null : marche, course ou repos. */
	protected String fond() {
		return null;
	}

	/** La duree d'un coup ordinaire, en ticks. */
	protected int dureeCoup() {
		return 16;
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		if (this.getHealth() <= 0) {
			event.getController().setAnimation(new AnimationBuilder().addAnimation("death", EDefaultLoopTypes.HOLD_ON_LAST_FRAME));
			return PlayState.CONTINUE;
		}
		String nom = fond();
		if (nom == null)
			nom = event.isMoving() ? this.dataManager.get(COMBAT) ? "run" : "walk" : "idle";
		event.getController().setAnimation(new AnimationBuilder().addAnimation(nom, EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState coups(AnimationEvent<E> event) {
		AnimationController<?> c = event.getController();
		if (this.getHealth() <= 0) {
			c.markNeedsReload();
			return PlayState.STOP;
		}
		if (this.ticksExisted < this.specialeFin) {
			if (this.relancer) {
				this.relancer = false;
				c.markNeedsReload();
			}
			c.setAnimation(new AnimationBuilder().addAnimation(this.speciale, EDefaultLoopTypes.PLAY_ONCE));
			return PlayState.CONTINUE;
		}
		if (this.isSwingInProgress && fond() == null) {
			this.speciale = "attack";
			this.specialeFin = this.ticksExisted + dureeCoup();
			this.relancer = true;
			return PlayState.CONTINUE;
		}
		c.markNeedsReload();
		return PlayState.STOP;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 5, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, OrdreAnimations.ATTAQUE, 3, this::coups));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
