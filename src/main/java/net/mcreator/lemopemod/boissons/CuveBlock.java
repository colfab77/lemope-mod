package net.mcreator.lemopemod.boissons;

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
import net.minecraft.state.StateContainer;
import net.minecraft.state.IntegerProperty;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.StringNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.loot.LootContext;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * Cuve de brassage : un seau d'eau, puis les ingredients un par un (clic droit). Quand le melange forme une recette, ca fermente
 * 5 minutes ; ensuite 3 fioles vides a remplir. Accroupi main vide : vider la cuve (on recupere les ingredients).
 * ETAT : 0 vide, 1 eau, 2 fermente, 3 pret.
 */
public class CuveBlock extends Block {
	public static final IntegerProperty ETAT = IntegerProperty.create("etat", 0, 3);
	public static final int DUREE = 6000;
	private static final VoxelShape FORME = Block.makeCuboidShape(1, 0, 1, 15, 14, 15);

	public CuveBlock() {
		super(Block.Properties.create(Material.WOOD).hardnessAndResistance(2f).sound(SoundType.WOOD).notSolid());
		setDefaultState(stateContainer.getBaseState().with(ETAT, 0));
		setRegistryName("cuve_brassage");
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		b.add(ETAT);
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
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		List<ItemStack> l = new ArrayList<>();
		l.add(new ItemStack(this));
		return l;
	}

	static void dire(PlayerEntity j, String t) {
		j.sendStatusMessage(new StringTextComponent(t), true);
	}

	static void donner(PlayerEntity j, ItemStack s) {
		if (!s.isEmpty() && !j.inventory.addItemStackToInventory(s))
			j.dropItem(s, false);
	}

	private static String nom(String id) {
		Item i = Brassage.item(id);
		return i == null ? id : new ItemStack(i).getDisplayName().getString();
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		TileEntity t = w.getTileEntity(pos);
		if (!(t instanceof TE) || main != Hand.MAIN_HAND)
			return ActionResultType.PASS;
		if (w.isRemote)
			return ActionResultType.SUCCESS;
		TE te = (TE) t;
		int etat = state.get(ETAT);
		ItemStack tenu = j.getHeldItemMainhand();
		if (j.isSneaking() && tenu.isEmpty()) {
			if (etat == 1)
				for (String c : te.contenu) {
					Item i = Brassage.item(c);
					if (i != null)
						donner(j, new ItemStack(i));
				}
			te.vider();
			w.setBlockState(pos, state.with(ETAT, 0), 3);
			w.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 0.8f, 0.8f);
			dire(j, TextFormatting.GRAY + "Cuve vidée.");
			return ActionResultType.SUCCESS;
		}
		switch (etat) {
			case 0 :
				if (tenu.getItem() == Items.WATER_BUCKET) {
					if (!j.abilities.isCreativeMode)
						j.setHeldItem(Hand.MAIN_HAND, new ItemStack(Items.BUCKET));
					w.setBlockState(pos, state.with(ETAT, 1), 3);
					w.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 0.8f, 1f);
				} else
					dire(j, TextFormatting.GRAY + "Verse d'abord un seau d'eau.");
				break;
			case 1 :
				String id = Brassage.id(tenu);
				if (tenu.isEmpty() || !Brassage.ingredient(id)) {
					StringBuilder s = new StringBuilder(TextFormatting.GRAY + "Dans la cuve : ");
					if (te.contenu.isEmpty())
						s.append("de l'eau. Ajoute orge, houblon, miel, pommes, raisin, riz, racines...");
					else
						for (Map.Entry<String, Integer> e : Brassage.compter(te.contenu).entrySet())
							s.append(e.getValue()).append(" ").append(nom(e.getKey())).append("  ");
					dire(j, s.toString());
					break;
				}
				te.contenu.add(id);
				if (!Brassage.possible(te.contenu)) {
					te.contenu.remove(te.contenu.size() - 1);
					dire(j, TextFormatting.RED + "Ce mélange ne donne aucune boisson. (accroupi main vide : vider)");
					break;
				}
				if (!j.abilities.isCreativeMode)
					tenu.shrink(1);
				w.playSound(null, pos, SoundEvents.ENTITY_GENERIC_SPLASH, SoundCategory.BLOCKS, 0.4f, 1.3f);
				String r = Brassage.recette(te.contenu);
				if (r != null) {
					te.resultat = r;
					te.progres = 0;
					w.setBlockState(pos, state.with(ETAT, 2), 3);
					dire(j, TextFormatting.GREEN + nom(r) + " : ça fermente (5 min)...");
				}
				te.markDirty();
				break;
			case 2 :
				dire(j, TextFormatting.GRAY + nom(te.resultat) + " : fermentation " + (100 * te.progres / DUREE) + " %");
				break;
			default :
				if (tenu.getItem() != Items.GLASS_BOTTLE && tenu.getItem() != net.mcreator.lemopemod.item.FiolevideItem.block
						&& tenu.getItem() != net.mcreator.lemopemod.item.BouteillevideItem.block) {
					dire(j, TextFormatting.GREEN + nom(te.resultat) + " prêt : remplis " + te.bouteilles + " bouteilles ou fioles vides.");
					break;
				}
				Item b = Brassage.item(te.resultat);
				if (b != null) {
					tenu.shrink(1);
					donner(j, new ItemStack(b));
					w.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 0.8f, 1f);
				}
				if (--te.bouteilles <= 0) {
					te.vider();
					w.setBlockState(pos, state.with(ETAT, 0), 3);
				}
				te.markDirty();
		}
		return ActionResultType.SUCCESS;
	}

	public static class TE extends TileEntity implements ITickableTileEntity {
		public final List<String> contenu = new ArrayList<>();
		public String resultat = "";
		public int progres, bouteilles;

		public TE() {
			super(Boissons.cuveTE);
		}

		void vider() {
			contenu.clear();
			resultat = "";
			progres = 0;
			bouteilles = 0;
			markDirty();
		}

		@Override
		public void tick() {
			if (world == null || world.isRemote || world.getGameTime() % 20 != 0)
				return;
			BlockState s = getBlockState();
			if (!(s.getBlock() instanceof CuveBlock) || s.get(ETAT) != 2)
				return;
			progres += 20;
			if (world.rand.nextInt(4) == 0)
				((ServerWorld) world).spawnParticle(ParticleTypes.BUBBLE_POP, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 2, 0.3, 0, 0.3, 0);
			if (progres >= DUREE) {
				bouteilles = 3;
				world.setBlockState(pos, s.with(ETAT, 3), 3);
			}
			markDirty();
		}

		@Override
		public void read(BlockState state, CompoundNBT n) {
			super.read(state, n);
			contenu.clear();
			ListNBT l = n.getList("contenu", 8);
			for (int i = 0; i < l.size(); i++)
				contenu.add(l.getString(i));
			resultat = n.getString("resultat");
			progres = n.getInt("progres");
			bouteilles = n.getInt("bouteilles");
		}

		@Override
		public CompoundNBT write(CompoundNBT n) {
			super.write(n);
			ListNBT l = new ListNBT();
			for (String c : contenu)
				l.add(StringNBT.valueOf(c));
			n.put("contenu", l);
			n.putString("resultat", resultat);
			n.putInt("progres", progres);
			n.putInt("bouteilles", bouteilles);
			return n;
		}
	}
}
