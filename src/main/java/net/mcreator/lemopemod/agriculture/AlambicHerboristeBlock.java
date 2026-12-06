package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.state.StateContainer;
import net.minecraft.state.DirectionProperty;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.loot.LootParameters;
import net.minecraft.loot.LootContext;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.List;
import java.util.ArrayList;

/**
 * Alambic d'herboriste : sur un feu, il distille les plantes en essences (vie, feu, givre, arcane, ombre),
 * les ingredients de la magie. Clic droit avec des plantes pour le charger, avec une fiole vide pour recuperer une essence.
 */
public class AlambicHerboristeBlock extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	private static final VoxelShape FORME = Block.makeCuboidShape(2, 0, 2, 14, 15, 14);
	public static final int DUREE = 200; // 10 secondes par plante
	public static final int MAX = 16;

	public AlambicHerboristeBlock() {
		super(Block.Properties.create(Material.IRON).hardnessAndResistance(2f).sound(SoundType.METAL).notSolid());
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
		setRegistryName("alambic_herboriste");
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
	public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
		return FORME;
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
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		TileEntity t = w.getTileEntity(pos);
		if (!(t instanceof TE))
			return ActionResultType.PASS;
		TE te = (TE) t;
		ItemStack tenu = j.getHeldItem(main);
		String id = Recettes.id(tenu.getItem());
		String essence = Recettes.ALAMBIC.get(id);
		if (w.isRemote)
			return tenu.isEmpty() || essence != null || tenu.getItem() == Items.GLASS_BOTTLE ? ActionResultType.SUCCESS : ActionResultType.PASS;
		if (essence != null) {
			if (!te.entree.isEmpty() && !te.entree.getItem().equals(tenu.getItem()) || te.essences > 0 && !essence.equals(te.essence)) {
				j.sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "L'alambic contient déjà autre chose : vide-le d'abord."), true);
				return ActionResultType.SUCCESS;
			}
			int place = MAX - te.entree.getCount();
			int n = Math.min(place, tenu.getCount());
			if (n > 0) {
				if (te.entree.isEmpty())
					te.entree = new ItemStack(tenu.getItem(), n);
				else
					te.entree.grow(n);
				if (!j.abilities.isCreativeMode)
					tenu.shrink(n);
				te.markDirty();
				w.playSound(null, pos, SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.BLOCKS, 0.6f, 1.2f);
			}
			return ActionResultType.SUCCESS;
		}
		if (tenu.getItem() == Items.GLASS_BOTTLE && te.essences > 0) {
			ItemStack e = Recettes.pile(te.essence, 1);
			if (!j.abilities.isCreativeMode)
				tenu.shrink(1);
			if (!j.inventory.addItemStackToInventory(e))
				j.dropItem(e, false);
			te.essences--;
			te.markDirty();
			w.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 1f, 1f);
			return ActionResultType.SUCCESS;
		}
		if (tenu.isEmpty()) {
			if (j.isSneaking() && !te.entree.isEmpty()) {
				if (!j.inventory.addItemStackToInventory(te.entree))
					j.dropItem(te.entree, false);
				te.entree = ItemStack.EMPTY;
				te.markDirty();
			}
			String s = TextFormatting.GOLD + "Alambic : " + TextFormatting.GRAY + (te.entree.isEmpty() ? "vide" : te.entree.getCount() + " plante(s)") + ", "
					+ te.essences + " essence(s) prête(s)" + (Recettes.chaud(w, pos) ? "" : TextFormatting.YELLOW + " - il faut un feu dessous");
			j.sendStatusMessage(new StringTextComponent(s), true);
			return ActionResultType.SUCCESS;
		}
		return ActionResultType.PASS;
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		List<ItemStack> l = new ArrayList<>();
		l.add(new ItemStack(this));
		TileEntity te = builder.get(LootParameters.BLOCK_ENTITY);
		if (te instanceof TE && !((TE) te).entree.isEmpty())
			l.add(((TE) te).entree.copy());
		return l;
	}

	public static class TE extends TileEntity implements ITickableTileEntity {
		public ItemStack entree = ItemStack.EMPTY;
		public String essence = "";
		public int essences;
		public int progres;

		public TE() {
			super(Potager.alambicTE);
		}

		@Override
		public void tick() {
			if (world == null || world.isRemote || entree.isEmpty() || essences >= MAX)
				return;
			if (!Recettes.chaud(world, pos)) {
				progres = 0;
				return;
			}
			if (++progres % 40 == 0)
				((ServerWorld) world).spawnParticle(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 1, 0.05, 0.05, 0.05, 0.01);
			if (progres >= DUREE) {
				progres = 0;
				String e = Recettes.ALAMBIC.get(Recettes.id(entree.getItem()));
				if (e != null && (essences == 0 || e.equals(essence))) {
					essence = e;
					essences++;
					entree.shrink(1);
					world.playSound(null, pos, SoundEvents.BLOCK_BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundCategory.BLOCKS, 0.6f, 1.4f);
				}
				markDirty();
			}
		}

		@Override
		public void read(BlockState state, CompoundNBT n) {
			super.read(state, n);
			entree = ItemStack.read(n.getCompound("entree"));
			essence = n.getString("essence");
			essences = n.getInt("essences");
			progres = n.getInt("progres");
		}

		@Override
		public CompoundNBT write(CompoundNBT n) {
			super.write(n);
			n.put("entree", entree.write(new CompoundNBT()));
			n.putString("essence", essence);
			n.putInt("essences", essences);
			n.putInt("progres", progres);
			return n;
		}
	}
}
