package net.mcreator.lemopemod.stockage;

import net.minecraft.world.World;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.state.StateContainer;
import net.minecraft.state.DirectionProperty;
import net.minecraft.loot.LootParameters;
import net.minecraft.loot.LootContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import javax.annotation.Nullable;

import java.util.List;
import java.util.ArrayList;

/**
 * Tiroir (1, 2 ou 4 cases). Chaque case garde un seul type d'objet, mais beaucoup. Face avant :
 * clic droit = ranger ce qu'on tient ; double clic droit = ranger tous les memes de l'inventaire ;
 * clic gauche = prendre une pile (accroupi : un seul). Clic droit avec une amelioration pour l'installer ;
 * accroupi main vide : on recupere les ameliorations.
 */
public class TiroirBlock extends Block {
	public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
	public final int cases;

	public TiroirBlock(int cases, String nom) {
		super(Block.Properties.create(Material.WOOD).hardnessAndResistance(2.5f, 4f).sound(SoundType.WOOD));
		this.cases = cases;
		setDefaultState(stateContainer.getBaseState().with(FACING, Direction.NORTH));
		setRegistryName(nom);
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
		return new TiroirTE(cases);
	}

	@Override
	public void onBlockPlacedBy(World w, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack s) {
		TileEntity t = w.getTileEntity(pos);
		if (t instanceof TiroirTE) {
			((TiroirTE) t).bois = Bois.de(s);
			restaurer((TiroirTE) t, s);
			((TiroirTE) t).changer();
		}
	}

	/** Quelle case est visee sur la face avant (ou -1). */
	public static int caseVisee(BlockState state, BlockPos pos, Vector3d hit, Direction face, int cases) {
		Direction f = state.get(FACING);
		if (face != f)
			return -1;
		double x = hit.x - pos.getX(), y = hit.y - pos.getY(), z = hit.z - pos.getZ();
		double u;
		switch (f) {
			case NORTH :
				u = 1 - x;
				break;
			case SOUTH :
				u = x;
				break;
			case EAST :
				u = 1 - z;
				break;
			default :
				u = z;
		}
		boolean haut = y >= 0.5, droite = u >= 0.5;
		if (cases == 1)
			return 0;
		if (cases == 2)
			return haut ? 0 : 1;
		return (haut ? 0 : 2) + (droite ? 1 : 0);
	}

	@Override
	public ActionResultType onBlockActivated(BlockState state, World w, BlockPos pos, PlayerEntity j, Hand main, BlockRayTraceResult hit) {
		TileEntity t = w.getTileEntity(pos);
		if (!(t instanceof TiroirTE) || main != Hand.MAIN_HAND)
			return ActionResultType.PASS;
		TiroirTE te = (TiroirTE) t;
		ItemStack tenu = j.getHeldItem(main);
		if (tenu.getItem() instanceof AmeliorationItem) {
			if (!w.isRemote)
				te.installer(j, tenu);
			return ActionResultType.func_233537_a_(w.isRemote);
		}
		if (j.isSneaking() && tenu.isEmpty()) {
			if (!w.isRemote)
				te.retirerAmeliorations(j);
			return ActionResultType.func_233537_a_(w.isRemote);
		}
		int c = caseVisee(state, pos, hit.getHitVec(), hit.getFace(), cases);
		if (c < 0)
			return ActionResultType.PASS;
		if (!w.isRemote)
			te.clicDroit(j, c);
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	@Override
	public void onBlockClicked(BlockState state, World w, BlockPos pos, PlayerEntity j) {
		if (w.isRemote)
			return;
		TileEntity t = w.getTileEntity(pos);
		if (!(t instanceof TiroirTE))
			return;
		RayTraceResult r = j.pick(6, 1f, false);
		if (!(r instanceof BlockRayTraceResult) || !((BlockRayTraceResult) r).getPos().equals(pos))
			return;
		BlockRayTraceResult b = (BlockRayTraceResult) r;
		int c = caseVisee(state, pos, b.getHitVec(), b.getFace(), cases);
		if (c >= 0)
			((TiroirTE) t).prendre(j, c, j.isSneaking());
	}

	@Override
	public float getPlayerRelativeBlockHardness(BlockState state, PlayerEntity j, IBlockReader w, BlockPos pos) {
		// on ne casse pas un tiroir plein en voulant prendre des objets : il faut viser un cote
		RayTraceResult r = j.pick(6, 1f, false);
		if (!j.isSneaking() && r instanceof BlockRayTraceResult && ((BlockRayTraceResult) r).getFace() == state.get(FACING)) {
			TileEntity t = w.getTileEntity(pos);
			if (t instanceof TiroirTE && !((TiroirTE) t).vide())
				return 0f;
		}
		return super.getPlayerRelativeBlockHardness(state, j, w, pos);
	}

	/** Casse : le tiroir garde son contenu, son bois et ses ameliorations. */
	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		List<ItemStack> l = new ArrayList<>();
		ItemStack s = new ItemStack(this);
		TileEntity t = builder.get(LootParameters.BLOCK_ENTITY);
		if (t instanceof TiroirTE) {
			TiroirTE te = (TiroirTE) t;
			if (!te.bois.isEmpty())
				s.getOrCreateTag().putString("bois", te.bois);
			if (!te.vide() || te.multiplicateur > 1 || te.verrou || te.videTout || te.fermier)
				s.getOrCreateTag().put("contenu", te.ecrireContenu(new net.minecraft.nbt.CompoundNBT()));
		}
		l.add(s);
		return l;
	}

	public static void restaurer(TiroirTE te, ItemStack s) {
		if (s.hasTag() && s.getTag().contains("contenu"))
			te.lireContenu(s.getTag().getCompound("contenu"));
	}

	public static String info(ItemStack s) {
		return TextFormatting.GRAY + "Bois : " + Bois.nom(Bois.de(s));
	}

	static void dire(PlayerEntity j, String t) {
		j.sendStatusMessage(new StringTextComponent(t), true);
	}
}
