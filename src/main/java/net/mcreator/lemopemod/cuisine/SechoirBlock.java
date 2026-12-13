package net.mcreator.lemopemod.cuisine;

import net.minecraftforge.items.ItemStackHandler;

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
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.network.NetworkManager;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.agriculture.Recettes;

import java.util.List;
import java.util.ArrayList;

/**
 * Sechoir : petite grille sur pieds. Clic droit avec un champignon (ou raisin, tomate, viande, poisson) pour l'y poser
 * (4 places) ; clic droit main vide pour reprendre. Seche en 2 minutes, plus vite au soleil ou au-dessus d'un feu,
 * pas sous la pluie. Les aliments seches ne pourrissent pas.
 */
public class SechoirBlock extends Block {
	private static final VoxelShape FORME = Block.makeCuboidShape(0, 0, 0, 16, 8, 16);
	public static final int DUREE = 2400;

	public SechoirBlock() {
		super(Block.Properties.create(Material.WOOD).hardnessAndResistance(1f).sound(SoundType.WOOD).notSolid());
		setRegistryName("sechoir");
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
		if (!tenu.isEmpty() && Cuisine.seche(tenu) != null) {
			for (int i = 0; i < 4; i++)
				if (te.inv.getStackInSlot(i).isEmpty()) {
					if (!w.isRemote) {
						te.inv.setStackInSlot(i, new ItemStack(tenu.getItem()));
						te.progres[i] = 0;
						if (!j.abilities.isCreativeMode)
							tenu.shrink(1);
						w.playSound(null, pos, SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.BLOCKS, 0.6f, 1.4f);
						te.changer();
					}
					return ActionResultType.func_233537_a_(w.isRemote);
				}
			return ActionResultType.PASS;
		}
		if (main != Hand.MAIN_HAND)
			return ActionResultType.PASS;
		// reprendre : d'abord ce qui est sec, sinon le dernier pose
		int pris = -1;
		for (int i = 0; i < 4 && pris < 0; i++)
			if (!te.inv.getStackInSlot(i).isEmpty() && Cuisine.seche(te.inv.getStackInSlot(i)) == null)
				pris = i;
		for (int i = 3; i >= 0 && pris < 0; i--)
			if (!te.inv.getStackInSlot(i).isEmpty())
				pris = i;
		if (pris < 0) {
			if (!w.isRemote)
				j.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY
						+ "Pose des champignons, du raisin, des tomates, de la viande ou du poisson : ils sèchent en 2 min (plus vite au soleil ou sur un feu)."), true);
			return ActionResultType.func_233537_a_(w.isRemote);
		}
		if (!w.isRemote) {
			ItemStack s = te.inv.getStackInSlot(pris).copy();
			te.inv.setStackInSlot(pris, ItemStack.EMPTY);
			te.progres[pris] = 0;
			if (!j.inventory.addItemStackToInventory(s))
				j.dropItem(s, false);
			te.changer();
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	@Override
	public void onReplaced(BlockState state, World w, BlockPos pos, BlockState nouveau, boolean moving) {
		if (state.getBlock() != nouveau.getBlock()) {
			TileEntity t = w.getTileEntity(pos);
			if (t instanceof TE)
				for (int i = 0; i < 4; i++)
					InventoryHelper.spawnItemStack(w, pos.getX(), pos.getY(), pos.getZ(), ((TE) t).inv.getStackInSlot(i));
		}
		super.onReplaced(state, w, pos, nouveau, moving);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		List<ItemStack> l = new ArrayList<>();
		l.add(new ItemStack(this));
		return l;
	}

	public static class TE extends TileEntity implements ITickableTileEntity, Presentoir {
		@Override
		public ItemStackHandler objets() {
			return inv;
		}

		@Override
		public double hauteur() {
			return 0.47;
		}

		public final ItemStackHandler inv = new ItemStackHandler(4);
		public final int[] progres = new int[4];

		public TE() {
			super(Cuisine.sechoirTE);
		}

		void changer() {
			markDirty();
			if (world != null)
				world.notifyBlockUpdate(pos, getBlockState(), getBlockState(), 3);
		}

		@Override
		public void tick() {
			if (world == null || world.isRemote || world.getGameTime() % 20 != 0)
				return;
			boolean ciel = world.canSeeSky(pos.up());
			if (ciel && world.isRaining())
				return;
			int vitesse = 20 * (1 + (ciel && world.isDaytime() ? 1 : 0) + (Recettes.chaud(world, pos) ? 2 : 0) + (Recettes.rapide(world, pos) ? 2 : 0));
			boolean fini = false;
			for (int i = 0; i < 4; i++) {
				ItemStack s = inv.getStackInSlot(i);
				ItemStack r = s.isEmpty() ? null : Cuisine.seche(s);
				if (r == null)
					continue;
				progres[i] += vitesse;
				if (progres[i] >= DUREE) {
					inv.setStackInSlot(i, r.copy());
					progres[i] = 0;
					fini = true;
				}
			}
			if (fini) {
				((ServerWorld) world).spawnParticle(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 3, 0.2, 0.05, 0.2, 0.01);
				changer();
			} else
				markDirty();
		}

		@Override
		public void read(BlockState state, CompoundNBT n) {
			super.read(state, n);
			inv.deserializeNBT(n.getCompound("inv"));
			int[] p = n.getIntArray("progres");
			for (int i = 0; i < 4 && i < p.length; i++)
				progres[i] = p[i];
		}

		@Override
		public CompoundNBT write(CompoundNBT n) {
			super.write(n);
			n.put("inv", inv.serializeNBT());
			n.putIntArray("progres", progres);
			return n;
		}

		@Override
		public CompoundNBT getUpdateTag() {
			return write(new CompoundNBT());
		}

		@Override
		public SUpdateTileEntityPacket getUpdatePacket() {
			return new SUpdateTileEntityPacket(pos, 0, getUpdateTag());
		}

		@Override
		public void onDataPacket(NetworkManager net, SUpdateTileEntityPacket pkt) {
			read(getBlockState(), pkt.getNbtCompound());
		}
	}
}
