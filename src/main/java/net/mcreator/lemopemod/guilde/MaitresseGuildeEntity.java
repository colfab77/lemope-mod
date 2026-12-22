package net.mcreator.lemopemod.guilde;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraft.world.World;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureEntity;

import net.mcreator.lemopemod.quete.QuetesServeur;

/**
 * La maitresse de guilde, derriere son comptoir de la Grande Guilde.
 * Clic droit : on lui parle (accueil, quetes a rendre). Elle ne bouge pas et ne peut pas etre blessee.
 * Modele GeckoLib : bourgeoise victorienne en violet, petit chapeau (outils/hotesses).
 */
public class MaitresseGuildeEntity extends CreatureEntity implements IAnimatable {
	private final AnimationFactory factory = new AnimationFactory(this);

	public MaitresseGuildeEntity(EntityType<? extends CreatureEntity> type, World world) {
		super(type, world);
		enablePersistence();
		setCustomName(new StringTextComponent(TextFormatting.GOLD + "Maîtresse de guilde"));
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new LookAtGoal(this, PlayerEntity.class, 10f, 1f));
		this.goalSelector.addGoal(2, new LookRandomlyGoal(this));
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		// seule une personne en mode creatif peut la retirer
		if (source.getTrueSource() instanceof PlayerEntity && ((PlayerEntity) source.getTrueSource()).isCreative())
			return super.attackEntityFrom(source, amount);
		return false;
	}

	@Override
	public boolean canBePushed() {
		return false;
	}

	@Override
	protected void collideWithEntity(Entity e) {
	}

	@Override
	public boolean canBeLeashedTo(PlayerEntity p) {
		return false;
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (main != Hand.MAIN_HAND)
			return ActionResultType.PASS;
		if (!world.isRemote() && joueur instanceof ServerPlayerEntity)
			QuetesServeur.parler((ServerPlayerEntity) joueur, this);
		return ActionResultType.func_233537_a_(world.isRemote());
	}

	@Override
	public void livingTick() {
		super.livingTick();
		// elle reste a son comptoir
		setMotion(0, getMotion().y, 0);
	}

	private <E extends IAnimatable> PlayState corps(AnimationEvent<E> event) {
		String a = event.isMoving() ? "walk" : "idle";
		event.getController().setAnimation(new AnimationBuilder().addAnimation(a, EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "corps", 5, this::corps));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
