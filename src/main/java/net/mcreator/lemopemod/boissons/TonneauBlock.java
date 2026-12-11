package net.mcreator.lemopemod.boissons;

import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.state.StateContainer;
import net.minecraft.state.DirectionProperty;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.List;
import java.util.ArrayList;

/**
 * Tonneau de garde : jusqu'a 16 bouteilles d'une meme boisson. Elles vieillissent : vieux a 3 jours de jeu, legendaire a 10.
 * Clic droit avec la boisson pour la mettre (le compte repart de zero), main vide pour en reprendre une (accroupi : tout).
 */
public class TonneauBlock extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;

	public TonneauBlock() {
		super(Block.Properties.create(Material.WOOD).hardnessAndResistance(2f).sound(SoundType.WOOD));
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
		setRegistryName("tonneau_garde");
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockItemUseContext ctx) {
		return getDefaultState().with(FACING, ctx.getPlacementHorizontalFacing().getOpposite());
	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(BlockState state, IBlockReader world) {
		return new TE();
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		List<ItemStack> l = new ArrayList<>();
		l.add(new ItemStack(this));
		return l;
	}

	@Override
	public void onReplaced(BlockState state, World w, BlockPos pos, BlockState nouveau, boolean moving) {
		if (state.getBlock() != nouveau.getBlock()) {
			TileEntity t = w.getTileEntity(pos);
			if (t instanceof TE && !((TE) t).boisson.isEmpty())
				InventoryHelper.spawnItemStack(w, pos.getX(), pos.getY(), pos.getZ(), ((TE) t).sortir(64));
		}
		super.onReplaced(state, w, pos, nouveau, moving);
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		TileEntity t = w.getTileEntity(pos);
		if (!(t instanceof TE) || main != Hand.MAIN_HAND)
			return ActionResultType.PASS;
		if (w.isRemote)
			return ActionResultType.SUCCESS;
		TE te = (TE) t;
		ItemStack tenu = j.getHeldItemMainhand();
		if (tenu.getItem() instanceof AlcoolItem) {
			if (!te.boisson.isEmpty() && (te.boisson.getItem() != tenu.getItem() || te.boisson.getCount() >= 16)) {
				CuveBlock.dire(j, TextFormatting.RED + "Le tonneau contient déjà autre chose, ou il est plein (16).");
				return ActionResultType.SUCCESS;
			}
			int n = Math.min(tenu.getCount(), 16 - (te.boisson.isEmpty() ? 0 : te.boisson.getCount()));
			int g = AlcoolItem.garde(tenu);
			if (te.boisson.isEmpty()) {
				te.boisson = new ItemStack(tenu.getItem(), n);
				te.gardeDepart = g;
			} else {
				te.boisson.grow(n);
				te.gardeDepart = Math.min(te.gardeDepart, g);
			}
			te.debut = jour(w);
			tenu.shrink(n);
			te.markDirty();
			w.playSound(null, pos, SoundEvents.BLOCK_BARREL_CLOSE, SoundCategory.BLOCKS, 0.7f, 1f);
			CuveBlock.dire(j, TextFormatting.GREEN + "" + te.boisson.getCount() + " bouteilles au tonneau. Vieux dans 3 jours, légendaire dans 10.");
			return ActionResultType.SUCCESS;
		}
		if (tenu.isEmpty() && !te.boisson.isEmpty()) {
			CuveBlock.donner(j, te.sortir(j.isSneaking() ? 16 : 1));
			w.playSound(null, pos, SoundEvents.BLOCK_BARREL_OPEN, SoundCategory.BLOCKS, 0.7f, 1f);
			return ActionResultType.SUCCESS;
		}
		if (te.boisson.isEmpty())
			CuveBlock.dire(j, TextFormatting.GRAY + "Mets-y des bouteilles de bière, vin, hydromel... pour les faire vieillir.");
		else
			CuveBlock.dire(j, TextFormatting.GRAY + "" + te.boisson.getCount() + " × " + te.boisson.getDisplayName().getString() + " : "
					+ te.jours() + " jour(s), " + AlcoolItem.AGES[te.garde()]);
		return ActionResultType.SUCCESS;
	}

	static long jour(World w) {
		return w.getDayTime() / 24000L;
	}

	public static class TE extends TileEntity {
		public ItemStack boisson = ItemStack.EMPTY;
		public long debut;
		public int gardeDepart;

		public TE() {
			super(Boissons.tonneauTE);
		}

		long jours() {
			return world == null ? 0 : Math.max(0, jour(world) - debut);
		}

		int garde() {
			long d = jours();
			return Math.max(gardeDepart, d >= 10 ? 2 : d >= 3 ? 1 : 0);
		}

		ItemStack sortir(int n) {
			n = Math.min(n, boisson.getCount());
			ItemStack s = AlcoolItem.avecGarde(new ItemStack(boisson.getItem(), n), garde());
			boisson.shrink(n);
			if (boisson.isEmpty())
				boisson = ItemStack.EMPTY;
			markDirty();
			return s;
		}

		@Override
		public void read(BlockState state, CompoundNBT n) {
			super.read(state, n);
			boisson = ItemStack.read(n.getCompound("boisson"));
			debut = n.getLong("debut");
			gardeDepart = n.getInt("gardeDepart");
		}

		@Override
		public CompoundNBT write(CompoundNBT n) {
			super.write(n);
			n.put("boisson", boisson.write(new CompoundNBT()));
			n.putLong("debut", debut);
			n.putInt("gardeDepart", gardeDepart);
			return n;
		}
	}
}
