package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.BlockState;

import javax.annotation.Nullable;

import java.util.List;

/** Graine d'une nouvelle plante : garde ses qualites ; se plante sur une terre labouree ou sur un tuteur simple. */
public class GraineItem extends Item {
	public final Espece espece;

	public GraineItem(Espece e, Item.Properties p) {
		super(p);
		this.espece = e;
		setRegistryName("graine_" + e.id);
	}

	@Override
	public ActionResultType onItemUse(ItemUseContext ctx) {
		World w = ctx.getWorld();
		BlockState s = w.getBlockState(ctx.getPos());
		if (s.getBlock() instanceof TuteurBlock && s.get(TuteurBlock.CROISE))
			return ActionResultType.FAIL; // on ne seme pas sur un tuteur croise : il attend un croisement
		if (!peutPlanter(w, ctx.getPos(), ctx.getFace()))
			return ActionResultType.PASS;
		if (!w.isRemote) {
			planter(w, ctx.getPos(), ctx.getFace(), ctx.getItem());
			if (ctx.getPlayer() == null || !ctx.getPlayer().abilities.isCreativeMode)
				ctx.getItem().shrink(1);
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	/** On peut semer en cliquant sur une terre labouree (face du haut, air au-dessus) ou sur un tuteur simple. */
	public static boolean peutPlanter(World w, BlockPos pos, Direction face) {
		BlockState s = w.getBlockState(pos);
		if (s.getBlock() instanceof TuteurBlock)
			return !s.get(TuteurBlock.CROISE);
		return s.getBlock() instanceof FarmlandBlock && face == Direction.UP && w.isAirBlock(pos.up());
	}

	/** Seme la graine (sans la retirer de la pile). Vrai si la plante a ete posee. */
	public static boolean planter(World w, BlockPos pos, Direction face, ItemStack graine) {
		Espece e = Espece.parGraine(graine.getItem());
		if (e == null || e.bloc() == null || !peutPlanter(w, pos, face))
			return false;
		boolean tuteur = w.getBlockState(pos).getBlock() instanceof TuteurBlock;
		BlockPos cible = tuteur ? pos : pos.up();
		if (!tuteur && e.blocVanille() != null && Stats.de(graine).total() <= 3) { // graine ordinaire de Minecraft, a plat : sa culture normale
			w.setBlockState(cible, e.blocVanille().getDefaultState(), 3);
			w.playSound(null, cible, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 1f, 1f);
			return true;
		}
		w.setBlockState(cible, e.bloc().getDefaultState().with(PlanteBlock.TUTEUR, tuteur), 3);
		TileEntity te = w.getTileEntity(cible);
		if (te instanceof PlanteTE) {
			((PlanteTE) te).stats = Stats.de(graine);
			te.markDirty();
		}
		w.playSound(null, cible, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 1f, 1f);
		return true;
	}

	@Override
	public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
		qualites(stack, tooltip);
		if (espece.palier > 1)
			tooltip.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + (espece.palier == 3 ? "Plante rare (croisement)" : "Plante hybride (croisement)")));
	}

	public static void qualites(ItemStack stack, List<ITextComponent> tooltip) {
		Stats st = Stats.de(stack);
		tooltip.add(new StringTextComponent(TextFormatting.GREEN + "Vigueur " + barre(st.vigueur)));
		tooltip.add(new StringTextComponent(TextFormatting.GOLD + "Récolte " + barre(st.recolte)));
		tooltip.add(new StringTextComponent(TextFormatting.AQUA + "Résistance " + barre(st.resistance)));
	}

	static String barre(int v) {
		StringBuilder b = new StringBuilder();
		for (int i = 1; i <= Stats.MAX; i++)
			b.append(i <= v ? "|" : TextFormatting.DARK_GRAY + "|");
		return b.toString() + TextFormatting.GRAY + " " + v;
	}
}
