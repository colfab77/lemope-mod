package net.mcreator.lemopemod.utilitaires;

import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.fml.hooks.BasicEventHooks;
import net.minecraftforge.common.ForgeHooks;

import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.NonNullList;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.state.StateContainer;
import net.minecraft.state.DirectionProperty;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.network.NetworkManager;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ICraftingRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.ui.LemopeMenu;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Collections;

/**
 * Etabli d'artisan : les objets poses dedans y restent, visibles sur le plateau. Etabli relie : pareil, et il se sert aussi dans les coffres
 * voisins. La grille et le resultat sont dans le bloc, communs a tous les joueurs qui l'ouvrent : personne n'a sa propre copie des objets.
 */
public class Etabli extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	private static final VoxelShape FORME = VoxelShapes.or(Block.makeCuboidShape(0, 11, 0, 16, 16, 16), Block.makeCuboidShape(1, 0, 1, 15, 11, 15));
	public final boolean relie;

	public Etabli(String id, boolean relie) {
		super(Block.Properties.create(Material.WOOD).hardnessAndResistance(2.5f, 6f).sound(SoundType.WOOD).notSolid());
		this.relie = relie;
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
		setRegistryName(id);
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
	public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext c) {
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
		if (!w.isRemote && j instanceof ServerPlayerEntity && w.getTileEntity(pos) instanceof TE) {
			LemopeMenu.open((ServerPlayerEntity) j, new StringTextComponent(relie ? "Établi relié" : "Établi d'artisan"), pos, EtabliMenu::new);
			if (j.openContainer instanceof EtabliMenu)
				((EtabliMenu) j.openContainer).envoyerStock((ServerPlayerEntity) j);
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	@Override
	public void onReplaced(BlockState state, World w, BlockPos pos, BlockState nouveau, boolean moving) {
		if (state.getBlock() != nouveau.getBlock()) {
			TileEntity t = w.getTileEntity(pos);
			if (t instanceof TE)
				Utilitaires.repandre(w, pos, ((TE) t).cases);
		}
		super.onReplaced(state, w, pos, nouveau, moving);
	}

	/** La grille. Elle n'est pas montree aux entonnoirs ni aux autres machines. */
	public static class TE extends TileEntity {
		public final ItemStackHandler cases = new ItemStackHandler(9) {
			@Override
			protected void onContentsChanged(int slot) {
				aRecalculer = true;
				markDirty();
				if (world != null && !world.isRemote)
					world.notifyBlockUpdate(pos, getBlockState(), getBlockState(), 2);
			}
		};
		/** Cote joueur, seul le serveur le remplit. */
		private ItemStack resultat = ItemStack.EMPTY;
		private ICraftingRecipe recette;
		private boolean aRecalculer = true;

		public TE() {
			super(Utilitaires.etabliTE);
		}

		/** Une copie de la grille, comme les recettes l'attendent. */
		private CraftingInventory photo() {
			CraftingInventory g = new CraftingInventory(new Container(null, -1) {
				@Override
				public boolean canInteractWith(PlayerEntity p) {
					return true;
				}
			}, 3, 3);
			for (int i = 0; i < 9; i++)
				g.setInventorySlotContents(i, cases.getStackInSlot(i).copy());
			return g;
		}

		/** Toujours celui de la grille telle qu'elle est maintenant, quel que soit le joueur qui y a touche. */
		ItemStack resultat() {
			if (aRecalculer && world != null && !world.isRemote) {
				aRecalculer = false;
				CraftingInventory g = photo();
				if (g.isEmpty())
					recette = null;
				else if (recette == null || !recette.matches(g, world))
					recette = world.getRecipeManager().getRecipe(IRecipeType.CRAFTING, g, world).orElse(null);
				resultat = recette == null ? ItemStack.EMPTY : recette.getCraftingResult(g).copy();
			}
			return resultat;
		}

		void resultat(ItemStack s) {
			resultat = s;
		}

		ItemStack sortir() {
			ItemStack s = resultat();
			resultat = ItemStack.EMPTY;
			return s;
		}

		ICraftingRecipe recette() {
			resultat();
			return recette;
		}

		/** Le joueur vient de prendre le resultat : un objet part de chaque case. Avec des coffres, les cases videes se remplissent. */
		void consommer(PlayerEntity p, ItemStack pris, @Nullable List<Voisins.Rangement> coffres) {
			ICraftingRecipe r = recette;
			if (r == null)
				return;
			pris.onCrafting(world, p, pris.getCount());
			BasicEventHooks.firePlayerCraftingEvent(p, pris, photo());
			if (!r.isDynamic())
				p.unlockRecipes(Collections.<IRecipe<?>>singleton(r));
			ForgeHooks.setCraftingPlayer(p);
			NonNullList<ItemStack> restes = r.getRemainingItems(photo());
			ForgeHooks.setCraftingPlayer(null);
			Map<Integer, ItemStack> videes = new LinkedHashMap<>();
			for (int i = 0; i < 9; i++) {
				ItemStack avant = cases.getStackInSlot(i).copy();
				if (!avant.isEmpty())
					cases.extractItem(i, 1, false);
				ItemStack reste = i < restes.size() ? restes.get(i) : ItemStack.EMPTY;
				boolean videe = cases.getStackInSlot(i).isEmpty();
				if (!reste.isEmpty()) {
					if (videe)
						cases.setStackInSlot(i, reste);
					else
						Utilitaires.donner(p, reste);
				} else if (videe && !avant.isEmpty())
					videes.put(i, avant);
			}
			if (coffres != null)
				Voisins.remplir(coffres, cases, videes);
			aRecalculer = true;
		}

		@Override
		public void read(BlockState state, CompoundNBT n) {
			super.read(state, n);
			cases.deserializeNBT(n.getCompound("cases"));
			aRecalculer = true;
		}

		@Override
		public CompoundNBT write(CompoundNBT n) {
			super.write(n);
			n.put("cases", cases.serializeNBT());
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
