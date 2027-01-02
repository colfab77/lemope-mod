package net.mcreator.lemopemod.compagnon;

import net.minecraftforge.common.Tags;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItem;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

/**
 * Se deplacer comme un joueur : ouvrir (et refermer) les portillons, creuser a travers la terre et la pierre du monde,
 * poser des blocs pour faire un pont au-dessus de l'eau, de la lave ou d'un trou. Les portes en bois, elle les ouvre
 * avec le chemin normal (navigateur « portes »).
 *
 * Elle ne casse que des blocs naturels (terre, herbe, pierre, sable, gravier, feuilles, neige, netherrack...) : jamais
 * une construction de joueur (planches, pierre taillee, briques, verre...). Pour les ponts, elle prend dans son sac de la
 * terre, de la pierre, de la roche ou des planches (elle garde un stack quand elle vide son sac au coffre).
 */
public final class Terrain {
	private Terrain() {
	}

	/** Les portillons qu'elle a ouverts, a refermer derriere elle. */
	static final class Portillons {
		private final List<BlockPos> ouverts = new ArrayList<>();
	}

	// ====================================================================== blocs
	/** Un bloc du monde qu'elle peut creuser sans abimer une construction. */
	static boolean naturel(World w, BlockPos p, BlockState s) {
		if (s.isAir(w, p) || w.getTileEntity(p) != null)
			return false;
		float h = s.getBlockHardness(w, p);
		if (h < 0 || h > 3.5F)
			return false;
		Block b = s.getBlock();
		return Tags.Blocks.STONE.contains(b) || Tags.Blocks.DIRT.contains(b) || Tags.Blocks.SAND.contains(b) || Tags.Blocks.GRAVEL.contains(b)
				|| Tags.Blocks.NETHERRACK.contains(b) || BlockTags.LEAVES.contains(b) || b == Blocks.GRASS_BLOCK || b == Blocks.PODZOL
				|| b == Blocks.MYCELIUM || b == Blocks.COARSE_DIRT || b == Blocks.SNOW_BLOCK || b == Blocks.CLAY || b == Blocks.TERRACOTTA
				|| b == Blocks.SOUL_SAND || b == Blocks.SOUL_SOIL || b == Blocks.END_STONE || b == Blocks.ICE || b == Blocks.PACKED_ICE
				|| net.mcreator.lemopemod.deco.SolsBiomes.naturel(s);
	}

	static boolean minerai(BlockState s) {
		return Tags.Blocks.ORES.contains(s.getBlock());
	}

	/** Une construction tout pres : coffre ou machine, planches, porte, lit, laine, barriere. Le coffre qu'on lui a montre ne compte pas. */
	static boolean construit(World w, BlockPos centre, BlockPos sonCoffre, int r) {
		for (BlockPos p : BlockPos.getAllInBoxMutable(centre.add(-r, -Math.min(r, 2), -r), centre.add(r, r, r))) {
			BlockState s = w.getBlockState(p);
			Block b = s.getBlock();
			if (b == Blocks.AIR || b == Blocks.STONE || b == Blocks.SPAWNER || sonCoffre != null && p.distanceSq(sonCoffre) < 2.5)
				continue;
			if (s.hasTileEntity() || BlockTags.PLANKS.contains(b) || BlockTags.DOORS.contains(b) || BlockTags.BEDS.contains(b) || BlockTags.WOOL.contains(b)
					|| BlockTags.FENCES.contains(b) || BlockTags.STONE_BRICKS.contains(b))
				return true;
		}
		return false;
	}

	/** Un objet de son sac qui fait un bon bloc de pont (plein, qui ne tombe pas). */
	static boolean blocDePont(ItemStack st) {
		if (st.isEmpty() || !(st.getItem() instanceof BlockItem))
			return false;
		Block b = ((BlockItem) st.getItem()).getBlock();
		if (b instanceof FallingBlock)
			return false;
		return Tags.Items.COBBLESTONE.contains(st.getItem()) || Tags.Items.STONE.contains(st.getItem()) || Tags.Items.NETHERRACK.contains(st.getItem())
				|| ItemTags.PLANKS.contains(st.getItem()) || st.getItem() == Items.DIRT || st.getItem() == Items.COARSE_DIRT
				|| st.getItem() == Items.GRASS_BLOCK || st.getItem() == Items.END_STONE;
	}

	private static boolean solide(World w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		return s.isSolid() && !(s.getBlock() instanceof FenceGateBlock);
	}

	// ====================================================================== portillons
	private static boolean ouvrir(Compagnon c, BlockPos p) {
		BlockState s = c.world.getBlockState(p);
		if (!(s.getBlock() instanceof FenceGateBlock) || s.get(BlockStateProperties.OPEN))
			return false;
		c.world.setBlockState(p, s.with(BlockStateProperties.OPEN, true), 10);
		c.world.playEvent(null, 1008, p, 0);
		c.portillons.ouverts.add(p.toImmutable());
		return true;
	}

	/** Toutes les secondes : referme les portillons qu'elle a ouverts une fois passee. */
	static void refermer(Compagnon c) {
		Iterator<BlockPos> it = c.portillons.ouverts.iterator();
		while (it.hasNext()) {
			BlockPos p = it.next();
			if (c.getDistanceSq(p.getX() + 0.5, p.getY(), p.getZ() + 0.5) < 2.5 * 2.5)
				continue;
			BlockState s = c.world.getBlockState(p);
			if (s.getBlock() instanceof FenceGateBlock && s.get(BlockStateProperties.OPEN)) {
				c.world.setBlockState(p, s.with(BlockStateProperties.OPEN, false), 10);
				c.world.playEvent(null, 1014, p, 0);
			}
			it.remove();
		}
	}

	// ====================================================================== aide au deplacement
	/**
	 * Appele 4 fois par seconde quand elle veut aller quelque part. Si le chemin normal ne passe pas (ou qu'elle ne
	 * bouge plus) : portillon devant elle = elle l'ouvre ; terre ou pierre devant = elle creuse ; trou, eau ou lave
	 * devant = elle pose un bloc et avance dessus.
	 */
	static void aider(Compagnon c, BlockPos but, boolean coince) {
		if (c.isPassenger() || but == null)
			return;
		Vector3d ici = c.getPositionVec();
		double dx = but.getX() + 0.5 - ici.x, dz = but.getZ() + 0.5 - ici.z;
		double h = Math.sqrt(dx * dx + dz * dz);
		if (h < 2.0)
			return;
		dx /= h;
		dz /= h;
		World w = c.world;
		BlockPos devant = new BlockPos(ici.x + dx * 0.9, ici.y + 0.3, ici.z + dz * 0.9);
		// portillons sur sa route : toujours
		for (BlockPos p : BlockPos.getAllInBoxMutable(devant.add(-1, 0, -1), devant.add(1, 1, 1)))
			if (ouvrir(c, p))
				return;
		if (!coince || !c.isOnGround() && !c.isInWater() || Math.abs(but.getY() - ici.y) > 4)
			return; // pas de pont ni de tunnel vers une cible en l'air
		// 1. creuser la terre ou la pierre du monde (d'abord la tete, puis les pieds)
		BlockPos[] trou = {devant.up(), devant};
		for (BlockPos p : trou) {
			BlockState s = w.getBlockState(p);
			if (solide(w, p) && naturel(w, p, s)) {
				// une simple marche : on la monte au lieu de la casser
				if (p.equals(devant) && !solide(w, devant.up()) && !solide(w, devant.up(2)) && !solide(w, c.getPosition().up(2))) {
					c.getJumpController().setJumping();
					c.getMoveHelper().setMoveTo(devant.getX() + 0.5, devant.getY() + 1, devant.getZ() + 0.5, 1.0);
					return;
				}
				casser(c, p, s);
				return;
			}
		}
		if (solide(w, devant) || solide(w, devant.up()))
			return; // un mur de joueur : on ne casse pas (elle finira par se teleporter)
		// 2. pont au-dessus d'un trou, de l'eau ou de la lave
		BlockPos dessous = devant.down();
		BlockState d = w.getBlockState(dessous);
		if (!solide(w, dessous)) {
			boolean liquide = !d.getFluidState().isEmpty();
			boolean vide = !liquide && !solide(w, dessous.down());
			if (!liquide && !vide)
				return; // une simple descente d'un bloc : le chemin normal s'en charge
			if (!d.isAir(w, dessous) && !d.getMaterial().isReplaceable() && !liquide)
				return;
			ItemStack bloc = c.prendreDuSac(Terrain::blocDePont);
			if (bloc.isEmpty()) {
				if (c.ticksExisted % 200 == 0)
					c.dire("pasdebloc");
				return;
			}
			w.setBlockState(dessous, ((BlockItem) bloc.getItem()).getBlock().getDefaultState());
			c.swingArm(Hand.MAIN_HAND);
			w.playSound(null, dessous, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 0.8F, 1.0F);
		}
		c.getMoveHelper().setMoveTo(devant.getX() + 0.5, devant.getY(), devant.getZ() + 0.5, 1.0);
	}

	private static void casser(Compagnon c, BlockPos p, BlockState s) {
		if (c.world instanceof ServerWorld)
			for (ItemStack st : Block.getDrops(s, (ServerWorld) c.world, p, null, c, new ItemStack(Items.IRON_PICKAXE)))
				c.ranger(st, true);
		c.swingArm(Hand.MAIN_HAND);
		c.world.destroyBlock(p, false, c);
	}
}
