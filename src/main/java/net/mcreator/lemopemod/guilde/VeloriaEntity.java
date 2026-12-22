package net.mcreator.lemopemod.guilde;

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
 * Veloria, l'hotesse (et intendante) de la cite du joueur. Elle apparait quand on fonde la cite,
 * se promene doucement autour de l'hotel de ville et, au clic droit, ouvre la fenetre de la cite.
 * Si l'hotel de ville disparait, elle s'en va. Elle ne peut pas etre blessee (sauf en creatif).
 */
public class VeloriaEntity extends CreatureEntity implements IAnimatable {
	private final AnimationFactory factory = new AnimationFactory(this);
	private BlockPos hotel;

	public VeloriaEntity(EntityType<? extends CreatureEntity> type, World world) {
		super(type, world);
		enablePersistence();
		setCustomName(new StringTextComponent(TextFormatting.GOLD + "Véloria"));
	}

	/** Fait apparaitre Veloria pres de l'hotel de ville, si elle n'y est pas deja. */
	public static void accueillir(ServerWorld w, BlockPos hotel) {
		List<VeloriaEntity> l = w.getEntitiesWithinAABB(VeloriaEntity.class, new AxisAlignedBB(hotel).grow(48));
		for (VeloriaEntity v : l)
			if (hotel.equals(v.hotel))
				return;
		VeloriaEntity v = GuildeModule.veloria.create(w);
		if (v == null)
			return;
		BlockPos ici = hotel.up();
		boolean trouve = false;
		int[][] essais = {{2, 0}, {-2, 0}, {0, 2}, {0, -2}, {2, 2}, {-2, -2}};
		for (int[] e : essais) {
			BlockPos p = hotel.add(e[0], 0, e[1]);
			for (int dy = 2; dy >= -2; dy--) {
				BlockPos q = p.up(dy);
				if (w.isAirBlock(q) && w.isAirBlock(q.up()) && w.getBlockState(q.down()).isSolid()) {
					ici = q;
					trouve = true;
					break;
				}
			}
			if (trouve)
				break;
		}
		v.hotel = hotel.toImmutable();
		v.setHomePosAndDistance(hotel, 8);
		v.setLocationAndAngles(ici.getX() + 0.5, ici.getY(), ici.getZ() + 0.5, w.rand.nextFloat() * 360f, 0f);
		w.addEntity(v);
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
		// l'hotel de ville a disparu : elle quitte la cite
		if (!world.isRemote() && hotel != null && ticksExisted % 100 == 0 && world.isBlockLoaded(hotel)
				&& !(world.getBlockState(hotel).getBlock() instanceof HotelDeVilleBlock))
			remove();
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (main != Hand.MAIN_HAND)
			return ActionResultType.PASS;
		if (!world.isRemote() && joueur instanceof ServerPlayerEntity) {
			ServerPlayerEntity p = (ServerPlayerEntity) joueur;
			if (hotel != null && world.getBlockState(hotel).getBlock() instanceof HotelDeVilleBlock)
				Territoires.ouvrir(p, hotel);
			else
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Véloria : " + TextFormatting.WHITE
						+ "Bonjour ! Pose un hôtel de ville et je tiendrai ta cité."), true);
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
			setHomePosAndDistance(hotel, 8);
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
