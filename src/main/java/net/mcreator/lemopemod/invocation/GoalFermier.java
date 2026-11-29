package net.mcreator.lemopemod.invocation;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.CapabilityItemHandler;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.MobEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.List;
import java.util.EnumSet;

/**
 * Le squelette fermier travaille dans sa zone (fixée par accroupi + clic droit main vide) :
 * il récolte les cultures mûres, replante aussitôt la même graine, laboure la terre près de l'eau,
 * sème la terre labourée vide, et range la récolte dans un coffre de la zone s'il y en a un.
 */
public class GoalFermier extends Goal {
	public static final int RAYON = 6;
	private final MobEntity mob;
	private BlockPos travail;
	private int recherche, bloque;

	public GoalFermier(MobEntity mob) {
		this.mob = mob;
		this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	private BlockPos zone() {
		return mob.getPersistentData().contains(Invocations.ZONE) ? BlockPos.fromLong(mob.getPersistentData().getLong(Invocations.ZONE)) : null;
	}

	@Override
	public boolean shouldExecute() {
		BlockPos z = zone();
		if (z == null)
			return false;
		if (mob.getPosition().distanceSq(z) > (RAYON + 3) * (RAYON + 3))
			return true; // revenir au champ
		if (--recherche > 0)
			return false;
		recherche = 20;
		travail = chercherTravail(z);
		return travail != null;
	}

	@Override
	public boolean shouldContinueExecuting() {
		return zone() != null && (travail != null || mob.getPosition().distanceSq(zone()) > 9) && bloque < 200;
	}

	@Override
	public void startExecuting() {
		bloque = 0;
	}

	@Override
	public void resetTask() {
		travail = null;
		mob.getNavigator().clearPath();
	}

	@Override
	public void tick() {
		BlockPos z = zone();
		if (z == null)
			return;
		bloque++;
		BlockPos but = travail != null ? travail : z;
		if (mob.getPosition().distanceSq(z) > 40 * 40) {
			mob.setPositionAndUpdate(z.getX() + 0.5, z.getY(), z.getZ() + 0.5);
			return;
		}
		mob.getLookController().setLookPosition(but.getX() + 0.5, but.getY() + 0.5, but.getZ() + 0.5);
		if (mob.getDistanceSq(but.getX() + 0.5, but.getY(), but.getZ() + 0.5) > 2.5 * 2.5) {
			if (mob.ticksExisted % 10 == 0)
				mob.getNavigator().tryMoveToXYZ(but.getX() + 0.5, but.getY(), but.getZ() + 0.5, 1.0);
			return;
		}
		if (travail != null) {
			travailler(travail);
			travail = chercherTravail(z);
			bloque = 0;
		}
	}

	/** Cherche, dans la zone, la tâche la plus proche : récolter, semer ou labourer. */
	private BlockPos chercherTravail(BlockPos z) {
		World w = mob.world;
		BlockPos meilleur = null;
		double dMin = Double.MAX_VALUE;
		for (BlockPos p : BlockPos.getAllInBoxMutable(z.add(-RAYON, -2, -RAYON), z.add(RAYON, 2, RAYON))) {
			if (aFaire(w, p)) {
				double d = mob.getPosition().distanceSq(p);
				if (d < dMin) {
					dMin = d;
					meilleur = p.toImmutable();
				}
			}
		}
		return meilleur;
	}

	private static boolean aFaire(World w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		if (s.getBlock() instanceof CropsBlock)
			return ((CropsBlock) s.getBlock()).isMaxAge(s);
		if (s.getBlock() instanceof FarmlandBlock)
			return w.isAirBlock(p.up());
		if ((s.getBlock() == Blocks.GRASS_BLOCK || s.getBlock() == Blocks.DIRT) && w.isAirBlock(p.up()))
			return presDeLEau(w, p);
		return false;
	}

	private static boolean presDeLEau(World w, BlockPos p) {
		for (BlockPos q : BlockPos.getAllInBoxMutable(p.add(-4, 0, -4), p.add(4, 1, 4)))
			if (w.getFluidState(q).getFluid().isEquivalentTo(net.minecraft.fluid.Fluids.WATER))
				return true;
		return false;
	}

	private void travailler(BlockPos p) {
		World w = mob.world;
		if (!(w instanceof ServerWorld))
			return;
		ServerWorld sw = (ServerWorld) w;
		BlockState s = w.getBlockState(p);
		mob.swingArm(net.minecraft.util.Hand.MAIN_HAND);
		if (s.getBlock() instanceof CropsBlock && ((CropsBlock) s.getBlock()).isMaxAge(s)) {
			List<ItemStack> recolte = Block.getDrops(s, sw, p, null);
			w.playEvent(2001, p, Block.getStateId(s));
			w.setBlockState(p, ((CropsBlock) s.getBlock()).withAge(0), 3); // replanté aussitôt
			ranger(sw, recolte, p);
		} else if (s.getBlock() instanceof FarmlandBlock && w.isAirBlock(p.up())) {
			w.setBlockState(p.up(), Blocks.WHEAT.getDefaultState(), 3);
			w.playSound(null, p, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 1f, 1f);
		} else if ((s.getBlock() == Blocks.GRASS_BLOCK || s.getBlock() == Blocks.DIRT) && w.isAirBlock(p.up())) {
			w.setBlockState(p, Blocks.FARMLAND.getDefaultState(), 3);
			w.playSound(null, p, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1f, 1f);
		}
	}

	/** Met la récolte dans un coffre de la zone, sinon la pose par terre. */
	private void ranger(ServerWorld w, List<ItemStack> recolte, BlockPos p) {
		BlockPos z = zone();
		IItemHandler coffre = null;
		if (z != null) {
			for (BlockPos q : BlockPos.getAllInBoxMutable(z.add(-RAYON, -2, -RAYON), z.add(RAYON, 2, RAYON))) {
				if (w.getBlockState(q).getMaterial() == Material.AIR)
					continue;
				TileEntity te = w.getTileEntity(q);
				if (te != null) {
					coffre = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.UP).orElse(null);
					if (coffre != null)
						break;
				}
			}
		}
		for (ItemStack it : recolte) {
			ItemStack reste = coffre != null ? ItemHandlerHelper.insertItemStacked(coffre, it, false) : it;
			if (!reste.isEmpty())
				w.addEntity(new ItemEntity(w, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, reste));
		}
	}
}
