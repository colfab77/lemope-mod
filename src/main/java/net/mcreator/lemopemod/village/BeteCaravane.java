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
 * Le scarabee de bat du Comptoir caravanier : il attend dans sa cour et suit le Fennec quand il voyage. Ce n'est pas la bete sauvage du
 * desert (un monstre, que tout le monde fuirait). Jamais sauvegarde : Caravane en refait un.
 */
public class BeteCaravane extends CreatureEntity implements IAnimatable {
	private final AnimationFactory factory = new AnimationFactory(this);
	private Territoires.Cite cite;
	private BlockPos etable;
	private Entity guide;

	public BeteCaravane(EntityType<? extends BeteCaravane> type, World world) {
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

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new SwimGoal(this));
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (world.isRemote || ticksExisted % 10 != 0)
			return;
		if (cite == null || cite.registre.caravane.bete() != this || cite.registre.caravane.enVoyage() || Territoires.citeDe(world.getServer(), cite.proprietaire) != cite
				|| Habitants.trouver(cite, Batiment.COMPTOIR) == null) {
			if (ticksExisted > 20)
				remove();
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
			Caravane.ouvrir((ServerPlayerEntity) p, cite);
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
		return SoundEvents.ENTITY_SPIDER_AMBIENT;
	}

	@Override
	protected float getSoundVolume() {
		return 0.3F;
	}

	@Override
	protected float getSoundPitch() {
		return 0.4F;
	}

	private PlayState animer(AnimationEvent<BeteCaravane> event) {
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
