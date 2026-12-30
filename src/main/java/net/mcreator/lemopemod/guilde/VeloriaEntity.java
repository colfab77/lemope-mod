package net.mcreator.lemopemod.guilde;

import net.mcreator.lemopemod.village.Habitants;
import net.mcreator.lemopemod.village.Chantier;
import net.mcreator.lemopemod.village.Batiment;
import net.mcreator.lemopemod.village.Aventures;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureEntity;

import java.util.List;

/**
 * Veloria, l'hotesse de la maison de guilde du joueur. Elle s'y installe quand le batiment est fini, propose et recoit les
 * quetes comme la maitresse de la Grande Guilde, et ouvre la fenetre des missions. Sans maison de guilde, elle s'en va. Elle ne peut pas etre blessee (sauf en creatif).
 */
public class VeloriaEntity extends CreatureEntity implements IAnimatable {
	private final AnimationFactory factory = new AnimationFactory(this);
	private BlockPos hotel;

	public VeloriaEntity(EntityType<? extends CreatureEntity> type, World world) {
		super(type, world);
		enablePersistence();
		setCustomName(new StringTextComponent(TextFormatting.GOLD + "Véloria"));
	}

	/** Des que la maison de guilde de la cite est finie, Veloria s'y installe ; elle y revient si elle a disparu. */
	public static void accueillir(ServerWorld w, Territoires.Cite c) {
		Chantier g = Habitants.trouver(c, Batiment.GUILDE);
		if (g == null || !w.isAreaLoaded(g.coin, 24))
			return;
		for (VeloriaEntity v : w.getEntitiesWithinAABB(VeloriaEntity.class, new AxisAlignedBB(g.devant()).grow(40)))
			if (c.pos.equals(v.hotel))
				return;
		VeloriaEntity v = GuildeModule.veloria.create(w);
		if (v == null)
			return;
		v.hotel = c.pos.toImmutable();
		v.installer(w, g);
		w.addEntity(v);
	}

	private void installer(ServerWorld w, Chantier g) {
		BlockPos p = Aventures.accueil(w, g);
		setHomePosAndDistance(p, 5);
		setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, rand.nextFloat() * 360f, 0f);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new LookAtGoal(this, PlayerEntity.class, 8f, 0.8f));
		this.goalSelector.addGoal(2, new MoveTowardsRestrictionGoal(this, 0.6));
		this.goalSelector.addGoal(3, new WaterAvoidingRandomWalkingGoal(this, 0.5, 0.004f));
		this.goalSelector.addGoal(4, new LookRandomlyGoal(this));
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (world.isRemote() || hotel == null || ticksExisted % 100 != 0 || !world.isBlockLoaded(hotel))
			return;
		Territoires.Cite c = Territoires.citeA(world, hotel);
		Chantier g = c == null ? null : Habitants.trouver(c, Batiment.GUILDE);
		if (g == null)
			remove(); // elle est l'hotesse de la guilde : sans maison de guilde, elle attend ailleurs
		else if (world.isBlockLoaded(g.coin) && g.devant().distanceSq(getPosition()) > 30 * 30)
			installer((ServerWorld) world, g);
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (main != Hand.MAIN_HAND)
			return ActionResultType.PASS;
		if (!world.isRemote() && joueur instanceof ServerPlayerEntity) {
			net.mcreator.lemopemod.quete.QuetesServeur.parler((ServerPlayerEntity) joueur, this); // les memes quetes qu'a la Grande Guilde
		}
		return ActionResultType.func_233537_a_(world.isRemote());
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		if (hotel != null)
			nbt.putLong("hotel", hotel.toLong());
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		if (nbt.contains("hotel")) {
			hotel = BlockPos.fromLong(nbt.getLong("hotel"));
			setHomePosAndDistance(getPosition(), 5);
		}
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (source.getTrueSource() instanceof PlayerEntity && ((PlayerEntity) source.getTrueSource()).isCreative())
			return super.attackEntityFrom(source, amount);
		if (source == DamageSource.OUT_OF_WORLD)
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
