package net.mcreator.lemopemod.village;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureEntity;

import net.mcreator.lemopemod.guilde.Territoires;

/**
 * Le sanglier de trait du Fumoir : il suit le Porcin pendant ses tournees, dort dans son enclos, et charge les gobelins pendant un raid.
 * Jamais sauvegarde : Fumoir en refait un.
 */
public class SanglierTrait extends CreatureEntity implements IAnimatable {
	private final AnimationFactory factory = new AnimationFactory(this);
	private Territoires.Cite cite;
	private BlockPos etable;
	private Entity guide;

	public SanglierTrait(EntityType<? extends SanglierTrait> type, World world) {
		super(type, world);
		this.stepHeight = 1.1F;
		this.experienceValue = 0;
		setInvulnerable(true);
		enablePersistence();
	}

	void adopter(Territoires.Cite c, BlockPos etable) {
		this.cite = c;
		this.etable = etable;
	}

	/** Suit ce marchand ; null : rentre dans sa cour. */
	void suivre(Entity e) {
		this.guide = e;
	}

	/** Ce Porcin n'a plus besoin de lui (l'autre, peut-etre). */
	void lacher(Entity e) {
		if (guide == e)
			guide = null;
	}

	private void charger(net.minecraft.world.server.ServerWorld w) {
		net.minecraft.entity.LivingEntity but = null;
		boolean murs = Murs.fermes(cite);
		for (net.minecraft.entity.LivingEntity m : cite.registre.raids.ennemis(w))
			if (getDistanceSq(m) < 40 * 40 && (!murs || cite.registre.raids.entre(cite, m)) && (but == null || getDistanceSq(m) < getDistanceSq(but)))
				but = m;
		if (but == null) {
			if (getDistanceSq(etable.getX() + 0.5, etable.getY(), etable.getZ() + 0.5) > 9 && getNavigator().noPath())
				getNavigator().tryMoveToXYZ(etable.getX() + 0.5, etable.getY(), etable.getZ() + 0.5, 1.4);
			return;
		}
		getLookController().setLookPositionWithEntity(but, 60, 60);
		if (getDistanceSq(but) > 7) {
			getNavigator().tryMoveToEntityLiving(but, 1.9);
			return;
		}
		if (ticksExisted % 20 != 0)
			return;
		if (but.attackEntityFrom(DamageSource.causeMobDamage(this), 6)) {
			double dx = getPosX() - but.getPosX(), dz = getPosZ() - but.getPosZ();
			but.applyKnockback(1.2F, dx, dz);
			playSound(SoundEvents.ENTITY_HOGLIN_ATTACK, 1, 0.9F);
		}
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new SwimGoal(this));
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (world.isRemote || ticksExisted % 10 != 0)
			return;
		if (cite == null || cite.registre.fumoir.bete() != this || Territoires.citeDe(world.getServer(), cite.proprietaire) != cite || Habitants.trouver(cite, Batiment.FUMOIR) == null) {
			if (ticksExisted > 20)
				remove();
			return;
		}
		if (cite.registre.raids.combat()) {
			charger((net.minecraft.world.server.ServerWorld) world);
			return;
		}
		if (guide != null && !guide.isAlive())
			guide = null;
		if (guide != null) {
			double d = getDistanceSq(guide);
			if (d > 18 * 18)
				setPositionAndUpdate(guide.getPosX(), guide.getPosY(), guide.getPosZ());
			else if (d > 3.5 * 3.5)
				getNavigator().tryMoveToXYZ(guide.getPosX(), guide.getPosY(), guide.getPosZ(), d > 64 ? 1.4 : 1.05);
			else
				getNavigator().clearPath();
			return;
		}
		double d = getDistanceSq(etable.getX() + 0.5, etable.getY(), etable.getZ() + 0.5);
		if (d > 4 && (getNavigator().noPath() || ticksExisted % 60 == 0)) {
			if (!getNavigator().tryMoveToXYZ(etable.getX() + 0.5, etable.getY(), etable.getZ() + 0.5, 1) || ticksExisted % 1200 == 0)
				setPositionAndUpdate(etable.getX() + 0.5, etable.getY(), etable.getZ() + 0.5);
		}
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity p, Hand main) {
		if (main != Hand.MAIN_HAND)
			return ActionResultType.PASS;
		if (!world.isRemote && cite != null)
			Fumoir.ouvrir((ServerPlayerEntity) p, cite);
		return ActionResultType.func_233537_a_(world.isRemote);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float n) {
		return source == DamageSource.OUT_OF_WORLD && super.attackEntityFrom(source, n);
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	public boolean canBeLeashedTo(PlayerEntity p) {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_HOGLIN_AMBIENT;
	}

	@Override
	protected float getSoundVolume() {
		return 0.3F;
	}

	@Override
	protected float getSoundPitch() {
		return 1.1F;
	}

	private PlayState animer(AnimationEvent<SanglierTrait> event) {
		event.getController().setAnimation(new AnimationBuilder().addAnimation(event.isMoving() ? "walk" : "idle", EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 5, this::animer));
	}

	@Override
	public AnimationFactory getFactory() {
		return factory;
	}
}
