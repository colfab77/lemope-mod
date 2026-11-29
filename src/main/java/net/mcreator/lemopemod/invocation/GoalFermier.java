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
	public static final int RAYON = 4;
	private final MobEntity mob;
	private BlockPos travail;
	private int recherche, bloque;

	public GoalFermier(MobEntity mob) {
		this.mob = mob;
		this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	private BlockPos zone() {
		if (!mob.getPersistentData().contains(Invocations.ZONE))
			return null;
		if (!Totem.intact(mob)) { // totem cassé : plus de champ
			mob.getPersistentData().remove(Invocations.ZONE);
			mob.getPersistentData().remove(Totem.TOTEM);
			return null;
		}
		return BlockPos.fromLong(mob.getPersistentData().getLong(Invocations.ZONE));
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
		recherche = 8;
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
		if (mob.getDistanceSq(but.getX() + 0.5, but.getY(), but.getZ() + 0.5) > 3.0 * 3.0) {
			if (mob.ticksExisted % 6 == 0)
				mob.getNavigator().tryMoveToXYZ(but.getX() + 0.5, but.getY(), but.getZ() + 0.5, 1.25);
			return;
		}
		if (travail != null) {
			travailler(travail);
			travail = chercherTravail(z);
			bloque = 0;
		}
	}

	/** Cherche, dans la zone, la tâche la plus proche : récolter, semer ou labourer. */
	private boolean aDesGraines, aDeLaPoudre;

	private BlockPos chercherTravail(BlockPos z) {
		World w = mob.world;
		ramasser(z);
		CoffreCarrosse sac = CoffreCarrosse.de(mob);
		aDesGraines = trouverGraine(sac) >= 0 || reprendreGraines(z, sac);
		aDeLaPoudre = trouver(sac, net.minecraft.item.Items.BONE_MEAL) >= 0 && mob.getRNG().nextInt(4) == 0;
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

	private boolean aFaire(World w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		if (s.getBlock() instanceof CropsBlock)
			return ((CropsBlock) s.getBlock()).isMaxAge(s) || (aDeLaPoudre && !((CropsBlock) s.getBlock()).isMaxAge(s));
		if (s.getBlock() instanceof FarmlandBlock)
			return aDesGraines && w.isAirBlock(p.up());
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
		CoffreCarrosse sac = CoffreCarrosse.de(mob);
		if (s.getBlock() instanceof CropsBlock && ((CropsBlock) s.getBlock()).isMaxAge(s)) {
			List<ItemStack> recolte = Block.getDrops(s, sw, p, null);
			w.playEvent(2001, p, Block.getStateId(s));
			w.setBlockState(p, ((CropsBlock) s.getBlock()).withAge(0), 3); // replanté aussitôt (une graine de la récolte)
			ranger(sw, recolte, p);
		} else if (s.getBlock() instanceof CropsBlock) {
			int i = trouver(sac, net.minecraft.item.Items.BONE_MEAL);
			if (i >= 0 && net.minecraft.item.BoneMealItem.applyBonemeal(sac.getStackInSlot(i), w, p)) {
				w.playEvent(2005, p, 0);
				sac.markDirty();
			}
		} else if (s.getBlock() instanceof FarmlandBlock && w.isAirBlock(p.up())) {
			int i = trouverGraine(sac);
			if (i >= 0) {
				ItemStack graine = sac.getStackInSlot(i);
				w.setBlockState(p.up(), ((net.minecraft.item.BlockItem) graine.getItem()).getBlock().getDefaultState(), 3);
				graine.shrink(1);
				sac.markDirty();
				w.playSound(null, p, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 1f, 1f);
			}
		} else if ((s.getBlock() == Blocks.GRASS_BLOCK || s.getBlock() == Blocks.DIRT) && w.isAirBlock(p.up())) {
			w.setBlockState(p, Blocks.FARMLAND.getDefaultState(), 3);
			w.playSound(null, p, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1f, 1f);
		}
	}

	private static int trouver(CoffreCarrosse sac, net.minecraft.item.Item item) {
		for (int i = 0; i < sac.getSizeInventory(); i++)
			if (sac.getStackInSlot(i).getItem() == item)
				return i;
		return -1;
	}

	/** Une graine qui pousse sur la terre labourée (blé, carottes, pommes de terre, betteraves, graines du mod...). */
	static boolean estGraine(ItemStack it) {
		return !it.isEmpty() && it.getItem() instanceof net.minecraft.item.BlockItem
				&& ((net.minecraft.item.BlockItem) it.getItem()).getBlock() instanceof CropsBlock;
	}

	private static int trouverGraine(CoffreCarrosse sac) {
		for (int i = 0; i < sac.getSizeInventory(); i++)
			if (estGraine(sac.getStackInSlot(i)))
				return i;
		return -1;
	}

	/** Plus de graines dans le sac : il va en chercher dans le coffre du champ. */
	private boolean reprendreGraines(BlockPos z, CoffreCarrosse sac) {
		IItemHandler coffre = coffre(z);
		if (coffre == null)
			return false;
		for (int i = 0; i < coffre.getSlots(); i++)
			if (estGraine(coffre.getStackInSlot(i))) {
				ItemStack pris = coffre.extractItem(i, 16, false);
				ItemStack reste = ItemHandlerHelper.insertItemStacked(new net.minecraftforge.items.wrapper.InvWrapper(sac), pris, false);
				if (!reste.isEmpty())
					ItemHandlerHelper.insertItemStacked(coffre, reste, false);
				sac.markDirty();
				return true;
			}
		return false;
	}

	/** Il ramasse ce qui traîne par terre dans son champ. */
	private void ramasser(BlockPos z) {
		if (!(mob.world instanceof ServerWorld))
			return;
		List<ItemEntity> objets = mob.world.getEntitiesWithinAABB(ItemEntity.class,
				new net.minecraft.util.math.AxisAlignedBB(z).grow(RAYON, 2, RAYON), e -> e.isAlive() && !e.cannotPickup());
		if (objets.isEmpty())
			return;
		java.util.List<ItemStack> l = new java.util.ArrayList<>();
		for (ItemEntity e : objets) {
			l.add(e.getItem().copy());
			e.remove();
		}
		ranger((ServerWorld) mob.world, l, mob.getPosition());
	}

	/** Le coffre du champ : dans la zone, ou juste au bord (1 bloc de plus). */
	private IItemHandler coffre(BlockPos z) {
		for (BlockPos q : BlockPos.getAllInBoxMutable(z.add(-RAYON - 1, -2, -RAYON - 1), z.add(RAYON + 1, 2, RAYON + 1))) {
			if (mob.world.getBlockState(q).getMaterial() == Material.AIR)
				continue;
			TileEntity te = mob.world.getTileEntity(q);
			if (te != null) {
				IItemHandler h = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.UP).orElse(null);
				if (h != null)
					return h;
			}
		}
		return null;
	}

	/** Range la récolte : d'abord dans le coffre du champ, sinon dans son sac, sinon par terre. */
	private void ranger(ServerWorld w, List<ItemStack> recolte, BlockPos p) {
		BlockPos z = zone();
		IItemHandler coffre = z != null ? coffre(z) : null;
		CoffreCarrosse sac = CoffreCarrosse.de(mob);
		IItemHandler hSac = new net.minecraftforge.items.wrapper.InvWrapper(sac);
		for (ItemStack it : recolte) {
			ItemStack reste = it;
			// les graines restent dans le sac pour replanter, le reste va au coffre
			if (estGraine(reste))
				reste = ItemHandlerHelper.insertItemStacked(hSac, reste, false);
			if (coffre != null && !reste.isEmpty())
				reste = ItemHandlerHelper.insertItemStacked(coffre, reste, false);
			if (!reste.isEmpty())
				reste = ItemHandlerHelper.insertItemStacked(hSac, reste, false);
			if (!reste.isEmpty())
				w.addEntity(new ItemEntity(w, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, reste));
		}
		sac.markDirty();
	}
}
