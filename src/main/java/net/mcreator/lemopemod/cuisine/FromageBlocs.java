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
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.state.StateContainer;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.DirectionProperty;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.network.NetworkManager;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.loot.LootContext;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.agriculture.Recettes;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

/** Les blocs du fromage : baratte, chaudron a fromage, etagere d'affinage et meule des nains (8 parts). */
public final class FromageBlocs {
	private FromageBlocs() {
	}

	static void dire(PlayerEntity j, String t) {
		j.sendStatusMessage(new StringTextComponent(t), true);
	}

	static void donner(PlayerEntity j, ItemStack s) {
		if (!s.isEmpty() && !j.inventory.addItemStackToInventory(s))
			j.dropItem(s, false);
	}

	static Item it(String id) {
		return Recettes.item(id);
	}

	static ItemStack pile(String id, int n) {
		return Recettes.pile(id, n);
	}

	private static List<ItemStack> soi(Block b) {
		List<ItemStack> l = new ArrayList<>();
		l.add(new ItemStack(b));
		return l;
	}

	// ------------------------------------------------------------------ baratte

	/**
	 * Baratte : un seau de lait, puis clic droit main vide pour baratter. Apres 5 tours, la creme est prete
	 * (a prendre avec une fiole) ; 1 tour de plus et c'est du beurre.
	 */
	public static class Baratte extends Block {
		public static final IntegerProperty ETAPE = IntegerProperty.create("etape", 0, 7);
		private static final VoxelShape FORME = Block.makeCuboidShape(4, 0, 4, 12, 16, 12);

		public Baratte() {
			super(Block.Properties.create(Material.WOOD).hardnessAndResistance(1.5f).sound(SoundType.WOOD).notSolid());
			setDefaultState(stateContainer.getBaseState().with(ETAPE, 0));
			setRegistryName("baratte");
		}

		@Override
		protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
			b.add(ETAPE);
		}

		@Override
		public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
			return FORME;
		}

		@Override
		public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
			return soi(this);
		}

		@Override
		public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
			if (main != Hand.MAIN_HAND)
				return ActionResultType.PASS;
			if (w.isRemote)
				return ActionResultType.SUCCESS;
			int e = state.get(ETAPE);
			ItemStack tenu = j.getHeldItemMainhand();
			if (e == 0) {
				if (tenu.getItem() == Items.MILK_BUCKET || tenu.getItem() == it("lait_brebis")) {
					if (!j.abilities.isCreativeMode)
						j.setHeldItem(Hand.MAIN_HAND, new ItemStack(Items.BUCKET));
					w.setBlockState(pos, state.with(ETAPE, 1), 3);
					w.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 0.8f, 1f);
				} else
					dire(j, TextFormatting.GRAY + "Verse un seau de lait, puis baratte (clic droit main vide).");
				return ActionResultType.SUCCESS;
			}
			if (e == 6 && tenu.getItem() == Items.GLASS_BOTTLE) {
				tenu.shrink(1);
				donner(j, pile("creme", 1));
				w.setBlockState(pos, state.with(ETAPE, 0), 3);
				return ActionResultType.SUCCESS;
			}
			if (e == 7) {
				donner(j, pile("beurre", 1));
				w.setBlockState(pos, state.with(ETAPE, 0), 3);
				w.playSound(null, pos, SoundEvents.BLOCK_HONEY_BLOCK_PLACE, SoundCategory.BLOCKS, 0.8f, 1f);
				return ActionResultType.SUCCESS;
			}
			w.setBlockState(pos, state.with(ETAPE, e + 1), 3);
			w.playSound(null, pos, SoundEvents.BLOCK_WOOD_HIT, SoundCategory.BLOCKS, 0.6f, 0.8f + w.rand.nextFloat() * 0.3f);
			if (e + 1 == 6)
				dire(j, TextFormatting.YELLOW + "La crème est prête : prends-la avec une fiole, ou baratte encore pour du beurre.");
			else if (e + 1 == 7)
				dire(j, TextFormatting.YELLOW + "Du beurre ! Clic droit pour le prendre.");
			else
				dire(j, TextFormatting.GRAY + "Barattage... " + (e + 1) + "/5");
			return ActionResultType.SUCCESS;
		}
	}

	// ------------------------------------------------------------------ chaudron a fromage

	/**
	 * Chaudron a fromage, sur un feu : lait (vache ou brebis) + presure = caille. Main vide : on prend le caille (2).
	 * 0 vide, 1 lait de vache, 2 lait de brebis, 3 caille, 4 caille de brebis.
	 */
	public static class Chaudron extends Block {
		public static final IntegerProperty CONTENU = IntegerProperty.create("contenu", 0, 4);
		private static final VoxelShape FORME = Block.makeCuboidShape(1, 0, 1, 15, 12, 15);

		public Chaudron() {
			super(Block.Properties.create(Material.IRON).hardnessAndResistance(2f).sound(SoundType.METAL).notSolid());
			setDefaultState(stateContainer.getBaseState().with(CONTENU, 0));
			setRegistryName("chaudron_fromage");
		}

		@Override
		protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
			b.add(CONTENU);
		}

		@Override
		public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
			return FORME;
		}

		@Override
		public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
			return soi(this);
		}

		@Override
		public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
			if (main != Hand.MAIN_HAND)
				return ActionResultType.PASS;
			if (w.isRemote)
				return ActionResultType.SUCCESS;
			int c = state.get(CONTENU);
			ItemStack tenu = j.getHeldItemMainhand();
			if (c == 0) {
				boolean vache = tenu.getItem() == Items.MILK_BUCKET, brebis = tenu.getItem() == it("lait_brebis");
				if (vache || brebis) {
					if (!j.abilities.isCreativeMode)
						j.setHeldItem(Hand.MAIN_HAND, new ItemStack(Items.BUCKET));
					w.setBlockState(pos, state.with(CONTENU, vache ? 1 : 2), 3);
					w.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 0.8f, 1f);
				} else
					dire(j, TextFormatting.GRAY + "Sur un feu : verse du lait (vache ou brebis), puis ajoute de la présure.");
				return ActionResultType.SUCCESS;
			}
			if (c <= 2) {
				if (tenu.getItem() != it("presure")) {
					dire(j, TextFormatting.GRAY + "Ajoute de la présure (veau, ou 2 feuilles d'ortie dans une fiole).");
					return ActionResultType.SUCCESS;
				}
				if (!Recettes.chaud(w, pos)) {
					dire(j, TextFormatting.RED + "Le lait doit être chaud : mets un feu sous le chaudron.");
					return ActionResultType.SUCCESS;
				}
				if (!j.abilities.isCreativeMode)
					tenu.shrink(1);
				w.setBlockState(pos, state.with(CONTENU, c + 2), 3);
				((ServerWorld) w).spawnParticle(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 5, 0.2, 0.05, 0.2, 0.01);
				return ActionResultType.SUCCESS;
			}
			donner(j, pile(c == 3 ? "caille" : "caille_brebis", 2));
			w.setBlockState(pos, state.with(CONTENU, 0), 3);
			w.playSound(null, pos, SoundEvents.BLOCK_SLIME_BLOCK_BREAK, SoundCategory.BLOCKS, 0.6f, 1.2f);
			return ActionResultType.SUCCESS;
		}
	}

	// ------------------------------------------------------------------ meule des nains

	/** Grosse meule des nains posee : 8 parts. */
	public static class Meule extends Block {
		public static final IntegerProperty PARTS = IntegerProperty.create("parts_mangees", 0, 7);
		public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;

		public Meule() {
			super(Block.Properties.create(Material.CAKE).hardnessAndResistance(0.6f).sound(SoundType.CLOTH).notSolid());
			setDefaultState(stateContainer.getBaseState().with(PARTS, 0).with(FACING, Direction.NORTH));
			setRegistryName("meule_naine");
		}

		@Override
		protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
			b.add(PARTS, FACING);
		}

		@Override
		public BlockState getStateForPlacement(BlockItemUseContext ctx) {
			return getDefaultState().with(FACING, ctx.getPlacementHorizontalFacing().getOpposite());
		}

		@Override
		public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
			return Block.makeCuboidShape(1, 0, 1, 15, 9, 15);
		}

		@Override
		public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
			return state.get(PARTS) == 0 ? soi(this) : new ArrayList<>();
		}

		@Override
		public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
			if (!j.canEat(false))
				return ActionResultType.PASS;
			if (!w.isRemote) {
				j.getFoodStats().addStats(4, 0.8f);
				int p = state.get(PARTS);
				if (p >= 7)
					w.removeBlock(pos, false);
				else
					w.setBlockState(pos, state.with(PARTS, p + 1), 3);
				w.playSound(null, pos, SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.PLAYERS, 0.8f, 1f);
			}
			return ActionResultType.func_233537_a_(w.isRemote);
		}
	}

	// ------------------------------------------------------------------ etagere d'affinage

	/** Ce que devient chaque fromage jeune, et en combien de jours. */
	public static final Map<String, Object[]> AFFINAGE = new HashMap<>();
	static {
		AFFINAGE.put("fromage_frais", new Object[]{"tomme", 2});
		AFFINAGE.put("camembert_jeune", new Object[]{"camenbert", 3});
		AFFINAGE.put("bleu_jeune", new Object[]{"bleu_cavernes", 5});
		AFFINAGE.put("fromage_brebis_frais", new Object[]{"fromage_brebis", 2});
		AFFINAGE.put("meule_jeune", new Object[]{"meule_naine", 7});
	}

	static Object[] affinage(ItemStack s) {
		if (s.isEmpty() || s.getItem().getRegistryName() == null || !"lemopemodv2".equals(s.getItem().getRegistryName().getNamespace()))
			return null;
		return AFFINAGE.get(s.getItem().getRegistryName().getPath());
	}

	/**
	 * Etagere d'affinage : on y pose 4 fromages jeunes (clic droit), main vide pour reprendre. Ils s'affinent en quelques jours de jeu
	 * dans une cave : sous terre (pas de ciel), sombre, au frais. Trop chaud, ou en plein jour au soleil : ils gatent (fromage moisi).
	 */
	public static class Etagere extends Block {
		public Etagere() {
			super(Block.Properties.create(Material.WOOD).hardnessAndResistance(1.5f).sound(SoundType.WOOD).notSolid());
			setRegistryName("etagere_affinage");
		}

		@Override
		public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
			return Block.makeCuboidShape(0, 0, 0, 16, 12, 16);
		}

		@Override
		public boolean hasTileEntity(BlockState state) {
			return true;
		}

		@Override
		public TileEntity createTileEntity(BlockState state, IBlockReader world) {
			return new EtagereTE();
		}

		@Override
		public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
			return soi(this);
		}

		@Override
		public void onReplaced(BlockState state, World w, BlockPos pos, BlockState nouveau, boolean moving) {
			if (state.getBlock() != nouveau.getBlock()) {
				TileEntity t = w.getTileEntity(pos);
				if (t instanceof EtagereTE)
					for (int i = 0; i < 4; i++)
						InventoryHelper.spawnItemStack(w, pos.getX(), pos.getY(), pos.getZ(), ((EtagereTE) t).inv.getStackInSlot(i));
			}
			super.onReplaced(state, w, pos, nouveau, moving);
		}

		@Override
		public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
			TileEntity t = w.getTileEntity(pos);
			if (!(t instanceof EtagereTE) || main != Hand.MAIN_HAND)
				return ActionResultType.PASS;
			if (w.isRemote)
				return ActionResultType.SUCCESS;
			EtagereTE te = (EtagereTE) t;
			ItemStack tenu = j.getHeldItemMainhand();
			if (affinage(tenu) != null) {
				for (int i = 0; i < 4; i++)
					if (te.inv.getStackInSlot(i).isEmpty()) {
						te.inv.setStackInSlot(i, new ItemStack(tenu.getItem()));
						te.progres[i] = 0;
						if (!j.abilities.isCreativeMode)
							tenu.shrink(1);
						te.changer();
						dire(j, TextFormatting.GRAY + "Cave : " + te.etat());
						return ActionResultType.SUCCESS;
					}
				return ActionResultType.SUCCESS;
			}
			for (int i = 3; i >= 0; i--)
				if (!te.inv.getStackInSlot(i).isEmpty()) {
					donner(j, te.inv.getStackInSlot(i).copy());
					te.inv.setStackInSlot(i, ItemStack.EMPTY);
					te.progres[i] = 0;
					te.changer();
					return ActionResultType.SUCCESS;
				}
			dire(j, TextFormatting.GRAY + "Pose un fromage jeune (fromage frais, camembert jeune, bleu jeune...). " + te.etat());
			return ActionResultType.SUCCESS;
		}
	}

	public static class EtagereTE extends TileEntity implements ITickableTileEntity, Presentoir {
		public final ItemStackHandler inv = new ItemStackHandler(4);
		public final int[] progres = new int[4];
		private int gate;

		public EtagereTE() {
			super(Cuisine.etagereTE);
		}

		@Override
		public ItemStackHandler objets() {
			return inv;
		}

		@Override
		public double hauteur() {
			return 0.76;
		}

		/** 2 = bonne cave, 1 = moyen (affine moitie moins vite), 0 = gate. */
		int qualite() {
			boolean ciel = world.canSeeSky(pos.up());
			float t = world.getBiome(pos).getTemperature(pos);
			if (Recettes.chaud(world, pos) || t >= 1.5f || ciel && world.isDaytime() && !world.isRaining())
				return 0;
			if (!ciel && world.getLightSubtracted(pos.up(), 0) <= 7)
				return 2;
			return 1;
		}

		String etat() {
			int q = qualite();
			return q == 2 ? TextFormatting.GREEN + "bonne cave (sombre, fraîche, sous terre)"
					: q == 1 ? TextFormatting.YELLOW + "pas idéale : ça affine lentement" : TextFormatting.RED + "trop chaud ou au soleil : le fromage va gâter !";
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
			boolean rien = true;
			for (int i = 0; i < 4; i++)
				if (affinage(inv.getStackInSlot(i)) != null)
					rien = false;
			if (rien)
				return;
			int q = qualite();
			boolean change = false;
			if (q == 0) {
				if (++gate >= 60) { // une minute de mauvaises conditions
					gate = 0;
					for (int i = 0; i < 4; i++)
						if (affinage(inv.getStackInSlot(i)) != null) {
							inv.setStackInSlot(i, pile("fromage_moisi", 1));
							progres[i] = 0;
							change = true;
						}
				}
			} else {
				gate = 0;
				for (int i = 0; i < 4; i++) {
					Object[] a = affinage(inv.getStackInSlot(i));
					if (a == null)
						continue;
					progres[i] += q == 2 ? 20 : 10;
					if (progres[i] >= (Integer) a[1] * 24000) {
						inv.setStackInSlot(i, pile((String) a[0], 1));
						progres[i] = 0;
						change = true;
					}
				}
			}
			if (change)
				changer();
			else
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
