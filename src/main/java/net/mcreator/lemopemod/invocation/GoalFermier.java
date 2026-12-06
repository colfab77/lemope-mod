package net.mcreator.lemopemod.invocation;

import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.CapabilityItemHandler;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BoneMealItem;
import net.minecraft.item.BlockItem;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.MobEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.outils.Cultures;

import java.util.List;
import java.util.EnumSet;
import java.util.ArrayList;

/**
 * Le squelette fermier, un vrai fermier qui ne s'arrête jamais. Dans son champ (9 × 9 autour du totem),
 * il parcourt les rangs un par un, comme une imprimante, et fait dans l'ordre :
 *  1. récolter ce qui est mûr, puis replanter aussitôt la même culture ;
 *  2. nettoyer (herbes, fleurs) et bêcher la terre et l'herbe ;
 *  3. semer les graines de son sac (ou du coffre) sur la terre bêchée vide ;
 *  4. faire pousser : poudre d'os s'il en a, sinon il arrose (la terre reste humide, la pousse accélère).
 * Graines dans son sac, récolte dans le coffre du champ (ou dans son sac, sinon par terre).
 */
public class GoalFermier extends Goal {
	public static final int RAYON = 4;
	private static final int RECOLTER = 0, BECHER = 1, SEMER = 2, POUSSER = 3;
	private final MobEntity mob;
	private BlockPos travail;
	private int type, attente, bloque, depotBloque;
	private BlockPos depot;
	private long dernierDepot;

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

	/** Il a toujours un champ : il ne lâche jamais son travail. */
	@Override
	public boolean shouldExecute() {
		return zone() != null;
	}

	@Override
	public boolean shouldContinueExecuting() {
		return zone() != null;
	}

	@Override
	public void resetTask() {
		travail = null;
		depot = null;
		mob.getNavigator().clearPath();
	}

	@Override
	public void tick() {
		BlockPos z = zone();
		if (z == null || !(mob.world instanceof ServerWorld))
			return;
		ServerWorld w = (ServerWorld) mob.world;
		if (mob.getPosition().distanceSq(z) > 40 * 40) {
			mob.setPositionAndUpdate(z.getX() + 1.5, z.getY(), z.getZ() + 0.5);
			return;
		}
		if (depot != null) {
			allerAuCoffre(w, z);
			return;
		}
		if (travail == null || !aFaire(w, travail, type)) {
			if (--attente > 0)
				return;
			attente = 5;
			ramasser(w, z);
			if (doitDeposer(w, z))
				return;
			choisir(w, z);
			bloque = 0;
			if (travail == null) { // rien à faire : il fait sa ronde dans le champ
				if (mob.getNavigator().noPath() && mob.getRNG().nextInt(4) == 0)
					mob.getNavigator().tryMoveToXYZ(z.getX() + 0.5 + mob.getRNG().nextInt(2 * RAYON + 1) - RAYON, z.getY(),
							z.getZ() + 0.5 + mob.getRNG().nextInt(2 * RAYON + 1) - RAYON, 0.8);
				return;
			}
		}
		mob.getLookController().setLookPosition(travail.getX() + 0.5, travail.getY() + 0.5, travail.getZ() + 0.5);
		if (mob.getDistanceSq(travail.getX() + 0.5, travail.getY() + 0.5, travail.getZ() + 0.5) > 2.8 * 2.8) {
			if (++bloque > 160) { // chemin impossible : on passe à la suite
				travail = null;
				return;
			}
			if (mob.getNavigator().noPath() || mob.ticksExisted % 10 == 0)
				mob.getNavigator().tryMoveToXYZ(travail.getX() + 0.5, travail.getY() + 1, travail.getZ() + 0.5, 1.2);
			return;
		}
		mob.getNavigator().clearPath();
		travailler(w, travail, type);
		travail = null;
		attente = 4; // petit temps entre deux gestes, pour qu'on le voie travailler
	}

	/**
	 * Parcourt le champ rang par rang (en zigzag, comme une imprimante) et prend la première tâche
	 * de la plus haute priorité : récolter, puis bêcher, puis semer, puis faire pousser.
	 */
	private void choisir(ServerWorld w, BlockPos z) {
		CoffreCarrosse sac = CoffreCarrosse.de(mob);
		boolean graines = trouverGraine(sac) >= 0 || reprendreGraines(w, z, sac);
		travail = null;
		for (int t = RECOLTER; t <= POUSSER && travail == null; t++) {
			if (t == SEMER && !graines)
				continue;
			for (int dz = -RAYON; dz <= RAYON && travail == null; dz++)
				for (int i = 0; i <= 2 * RAYON && travail == null; i++) {
					int dx = (dz + RAYON) % 2 == 0 ? -RAYON + i : RAYON - i;
					for (int dy = 1; dy >= -2 && travail == null; dy--) {
						BlockPos p = z.add(dx, dy, dz);
						if (aFaire(w, p, t)) {
							travail = p;
							type = t;
						}
					}
				}
		}
	}

	/** La case du totem (pilier d'os + crâne) ne se cultive jamais. */
	private boolean estTotem(BlockPos p) {
		if (!mob.getPersistentData().contains(Totem.TOTEM))
			return false;
		BlockPos t = BlockPos.fromLong(mob.getPersistentData().getLong(Totem.TOTEM));
		return p.getX() == t.getX() && p.getZ() == t.getZ();
	}

	private boolean aFaire(World w, BlockPos p, int t) {
		if (estTotem(p))
			return false;
		BlockState s = w.getBlockState(p);
		Block b = s.getBlock();
		switch (t) {
			case RECOLTER :
				return b instanceof CropsBlock && ((CropsBlock) b).isMaxAge(s) || Cultures.recoltable(s);
			case BECHER :
				return (b == Blocks.GRASS_BLOCK || b == Blocks.DIRT || b == Blocks.GRASS_PATH || b == Blocks.COARSE_DIRT) && libreAuDessus(w, p.up());
			case SEMER :
				return b instanceof FarmlandBlock && w.isAirBlock(p.up());
			case POUSSER :
				// la pousse : une fois sur 3 par passage, pour ne pas vider la poudre d'os d'un coup
				return (b instanceof CropsBlock && !((CropsBlock) b).isMaxAge(s) || Cultures.prochaine(b) != null) && mob.getRNG().nextInt(3) == 0;
		}
		return false;
	}

	/** Au-dessus : de l'air, ou une herbe/fleur qu'il arrachera avant de bêcher. */
	private static boolean libreAuDessus(World w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		return s.isAir() || (s.getMaterial() == Material.PLANTS || s.getMaterial() == Material.TALL_PLANTS) && !(s.getBlock() instanceof CropsBlock)
				&& !Cultures.estCulture(s);
	}

	private void travailler(ServerWorld w, BlockPos p, int t) {
		BlockState s = w.getBlockState(p);
		CoffreCarrosse sac = CoffreCarrosse.de(mob);
		mob.swingArm(Hand.MAIN_HAND);
		switch (t) {
			case RECOLTER : {
				List<ItemStack> recolte = new ArrayList<>(Block.getDrops(s, w, p, w.getTileEntity(p)));
				w.playEvent(2001, p, Block.getStateId(s));
				// replante aussitôt la même culture, avec une graine prise dans la récolte
				ItemStack graine = new ItemStack(s.getBlock().getPickBlock(s, null, w, p, null).getItem());
				for (ItemStack it : recolte)
					if (!graine.isEmpty() && it.getItem() == graine.getItem() && !it.isEmpty()) {
						it.shrink(1);
						break;
					}
				if (s.getBlock() instanceof CropsBlock)
					w.setBlockState(p, ((CropsBlock) s.getBlock()).withAge(0), 3);
				else
					w.setBlockState(p, Cultures.premiere(s.getBlock()).getDefaultState(), 3);
				ranger(w, recolte, p);
				break;
			}
			case BECHER : {
				BlockPos haut = p.up();
				if (!w.isAirBlock(haut))
					w.destroyBlock(haut, true); // arrache herbes et fleurs (elles tombent, il les ramassera)
				w.setBlockState(p, Blocks.FARMLAND.getDefaultState().with(FarmlandBlock.MOISTURE, 7), 3);
				w.playSound(null, p, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1f, 1f);
				break;
			}
			case SEMER : {
				int i = trouverGraine(sac);
				if (i < 0)
					break;
				ItemStack graine = sac.getStackInSlot(i);
				Block bloc = Cultures.blocDeGraine(graine.getItem());
				BlockState plante = (bloc != null ? bloc : ((BlockItem) graine.getItem()).getBlock()).getDefaultState();
				w.setBlockState(p.up(), plante, 3);
				graine.shrink(1);
				sac.markDirty();
				w.playSound(null, p, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 1f, 1f);
				break;
			}
			case POUSSER : {
				int i = trouver(sac, Items.BONE_MEAL);
				if (i >= 0 && Cultures.prochaine(s.getBlock()) != null) {
					w.setBlockState(p, Cultures.prochaine(s.getBlock()).getDefaultState(), 3);
					sac.getStackInSlot(i).shrink(1);
					w.playEvent(2005, p, 0);
					sac.markDirty();
				} else if (i >= 0 && BoneMealItem.applyBonemeal(sac.getStackInSlot(i), w, p)) {
					w.playEvent(2005, p, 0);
					sac.markDirty();
				} else {
					// l'arrosoir : la terre reste humide et la plante pousse un peu
					BlockPos sol = p.down();
					if (w.getBlockState(sol).getBlock() instanceof FarmlandBlock)
						w.setBlockState(sol, w.getBlockState(sol).with(FarmlandBlock.MOISTURE, 7), 3);
					s.randomTick(w, p, w.rand);
					s.randomTick(w, p, w.rand);
					w.spawnParticle(ParticleTypes.SPLASH, p.getX() + 0.5, p.getY() + 0.6, p.getZ() + 0.5, 12, 0.3, 0.1, 0.3, 0.05);
					w.playSound(null, p, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 0.3f, 1.6f);
				}
				break;
			}
		}
	}

	private static int trouver(CoffreCarrosse sac, net.minecraft.item.Item item) {
		for (int i = 0; i < sac.getSizeInventory(); i++)
			if (sac.getStackInSlot(i).getItem() == item)
				return i;
		return -1;
	}

	/** Une graine qui se plante sur la terre bêchée (blé, carottes, pommes de terre, betteraves, cultures du mod...). */
	static boolean estGraine(ItemStack it) {
		return !it.isEmpty() && (it.getItem() instanceof BlockItem && ((BlockItem) it.getItem()).getBlock() instanceof CropsBlock
				|| Cultures.blocDeGraine(it.getItem()) != null);
	}

	private static int trouverGraine(CoffreCarrosse sac) {
		for (int i = 0; i < sac.getSizeInventory(); i++)
			if (estGraine(sac.getStackInSlot(i)))
				return i;
		return -1;
	}

	/** Plus de graines dans le sac : il en prend dans le coffre du champ. */
	private boolean reprendreGraines(ServerWorld w, BlockPos z, CoffreCarrosse sac) {
		IItemHandler coffre = coffre(w, z);
		if (coffre == null)
			return false;
		for (int i = 0; i < coffre.getSlots(); i++)
			if (estGraine(coffre.getStackInSlot(i))) {
				ItemStack pris = coffre.extractItem(i, 32, false);
				ItemStack reste = ItemHandlerHelper.insertItemStacked(new InvWrapper(sac), pris, false);
				if (!reste.isEmpty())
					ItemHandlerHelper.insertItemStacked(coffre, reste, false);
				sac.markDirty();
				return true;
			}
		return false;
	}

	/** Il ramasse ce qui traîne par terre dans son champ. */
	private void ramasser(ServerWorld w, BlockPos z) {
		List<ItemEntity> objets = w.getEntitiesWithinAABB(ItemEntity.class, new AxisAlignedBB(z).grow(RAYON + 1, 2, RAYON + 1),
				e -> e.isAlive() && !e.cannotPickup());
		if (objets.isEmpty())
			return;
		List<ItemStack> l = new ArrayList<>();
		for (ItemEntity e : objets) {
			l.add(e.getItem().copy());
			e.remove();
		}
		ranger(w, l, mob.getPosition());
	}

	/** Les blocs qui ne sont pas un coffre de stockage (pas question d'y vider le sac). */
	private static boolean pasUnCoffre(TileEntity te) {
		return te instanceof net.minecraft.tileentity.HopperTileEntity || te instanceof net.minecraft.tileentity.DispenserTileEntity
				|| te instanceof net.minecraft.tileentity.AbstractFurnaceTileEntity || te instanceof net.minecraft.tileentity.BrewingStandTileEntity;
	}

	/** Position du coffre le plus proche du champ (jusqu'a 8 blocs du totem). */
	private BlockPos coffrePos(ServerWorld w, BlockPos z) {
		BlockPos meilleur = null;
		double dmin = Double.MAX_VALUE;
		int r = RAYON + 4;
		for (BlockPos q : BlockPos.getAllInBoxMutable(z.add(-r, -3, -r), z.add(r, 3, r))) {
			if (w.getBlockState(q).getMaterial() == Material.AIR)
				continue;
			TileEntity te = w.getTileEntity(q);
			if (te == null || pasUnCoffre(te))
				continue;
			if (!te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.UP).isPresent())
				continue;
			double d = q.distanceSq(z);
			if (d < dmin) {
				dmin = d;
				meilleur = q.toImmutable();
			}
		}
		return meilleur;
	}

	private IItemHandler coffre(ServerWorld w, BlockPos z) {
		BlockPos q = coffrePos(w, z);
		if (q == null)
			return null;
		TileEntity te = w.getTileEntity(q);
		return te == null ? null : te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.UP).orElse(null);
	}

	/** Dans le sac, il garde graines et poudre d'os : tout le reste est a deposer. */
	private static boolean aDeposer(ItemStack it) {
		return !it.isEmpty() && !estGraine(it) && it.getItem() != Items.BONE_MEAL;
	}

	/** Quand le sac se remplit (ou qu'il n'a plus rien a faire), il va vider sa recolte au coffre, en marchant. */
	private boolean doitDeposer(ServerWorld w, BlockPos z) {
		CoffreCarrosse sac = CoffreCarrosse.de(mob);
		int pleins = 0, libres = 0;
		for (int i = 0; i < sac.getSizeInventory(); i++) {
			ItemStack it = sac.getStackInSlot(i);
			if (it.isEmpty())
				libres++;
			else if (aDeposer(it))
				pleins++;
		}
		if (pleins == 0 || w.getGameTime() - dernierDepot < 100)
			return false;
		if (libres > 2 && pleins < 6 && travail != null)
			return false;
		BlockPos c = coffrePos(w, z);
		if (c == null)
			return false;
		// sans rien d'autre a faire, ou le sac bien rempli : on y va
		if (libres <= 2 || pleins >= 6 || !troveTache(w, z)) {
			depot = c;
			depotBloque = 0;
			return true;
		}
		return false;
	}

	private boolean troveTache(ServerWorld w, BlockPos z) {
		BlockPos ancien = travail;
		int t = type;
		choisir(w, z);
		boolean oui = travail != null;
		travail = ancien;
		type = t;
		return oui;
	}

	private void allerAuCoffre(ServerWorld w, BlockPos z) {
		TileEntity te = w.getTileEntity(depot);
		IItemHandler h = te == null ? null : te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.UP).orElse(null);
		if (h == null) {
			depot = null;
			return;
		}
		mob.getLookController().setLookPosition(depot.getX() + 0.5, depot.getY() + 0.5, depot.getZ() + 0.5);
		if (mob.getDistanceSq(depot.getX() + 0.5, depot.getY() + 0.5, depot.getZ() + 0.5) > 3.2 * 3.2) {
			if (++depotBloque > 200) { // il n'arrive pas jusqu'au coffre : il le vide a distance
				viderDansCoffre(w, h);
				return;
			}
			if (mob.getNavigator().noPath() || mob.ticksExisted % 10 == 0)
				mob.getNavigator().tryMoveToXYZ(depot.getX() + 0.5, depot.getY(), depot.getZ() + 0.5, 1.2);
			return;
		}
		mob.getNavigator().clearPath();
		viderDansCoffre(w, h);
	}

	private void viderDansCoffre(ServerWorld w, IItemHandler h) {
		CoffreCarrosse sac = CoffreCarrosse.de(mob);
		mob.swingArm(Hand.MAIN_HAND);
		for (int i = 0; i < sac.getSizeInventory(); i++) {
			ItemStack it = sac.getStackInSlot(i);
			if (!aDeposer(it))
				continue;
			ItemStack reste = ItemHandlerHelper.insertItemStacked(h, it.copy(), false);
			sac.setInventorySlotContents(i, reste);
		}
		sac.markDirty();
		w.playSound(null, depot, SoundEvents.BLOCK_CHEST_CLOSE, SoundCategory.BLOCKS, 0.6f, 1.0f);
		dernierDepot = w.getGameTime();
		depot = null;
		attente = 4;
	}

	/** Range : graines dans le sac (pour replanter), le reste au coffre, sinon dans le sac, sinon par terre. */
	private void ranger(ServerWorld w, List<ItemStack> objets, BlockPos p) {
		BlockPos z = zone();
		IItemHandler coffre = z != null ? coffre(w, z) : null;
		CoffreCarrosse sac = CoffreCarrosse.de(mob);
		IItemHandler hSac = new InvWrapper(sac);
		for (ItemStack it : objets) {
			if (it.isEmpty())
				continue;
			ItemStack reste = it;
			// tout va dans son sac : il ira le vider au coffre en marchant (voir doitDeposer)
			reste = ItemHandlerHelper.insertItemStacked(hSac, reste, false);
			if (coffre != null && !reste.isEmpty())
				reste = ItemHandlerHelper.insertItemStacked(coffre, reste, false);
			if (!reste.isEmpty()) {
				ItemEntity ie = new ItemEntity(w, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, reste);
				ie.setPickupDelay(200); // pour qu'il ne la reprenne pas aussitôt
				w.addEntity(ie);
			}
		}
		sac.markDirty();
	}
}
