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
		BlockPos pos = ctx.getPos();
		BlockState s = w.getBlockState(pos);
		BlockPos cible;
		boolean tuteur;
		if (s.getBlock() instanceof TuteurBlock) {
			if (s.get(TuteurBlock.CROISE))
				return ActionResultType.FAIL; // on ne seme pas sur un tuteur croise : il attend un croisement
			cible = pos;
			tuteur = true;
		} else if (s.getBlock() instanceof FarmlandBlock && ctx.getFace() == Direction.UP && w.isAirBlock(pos.up())) {
			cible = pos.up();
			tuteur = false;
		} else
			return ActionResultType.PASS;
		if (espece.bloc() == null)
			return ActionResultType.PASS;
		if (!w.isRemote) {
			w.setBlockState(cible, espece.bloc().getDefaultState().with(PlanteBlock.TUTEUR, tuteur), 3);
			TileEntity te = w.getTileEntity(cible);
			if (te instanceof PlanteTE) {
				((PlanteTE) te).stats = Stats.de(ctx.getItem());
				te.markDirty();
			}
			w.playSound(null, cible, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 1f, 1f);
			if (ctx.getPlayer() == null || !ctx.getPlayer().abilities.isCreativeMode)
				ctx.getItem().shrink(1);
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}

	@Override
	public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
		Stats st = Stats.de(stack);
		tooltip.add(new StringTextComponent(TextFormatting.GREEN + "Vigueur " + barre(st.vigueur)));
		tooltip.add(new StringTextComponent(TextFormatting.GOLD + "Récolte " + barre(st.recolte)));
		tooltip.add(new StringTextComponent(TextFormatting.AQUA + "Résistance " + barre(st.resistance)));
		if (espece.palier > 1)
			tooltip.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + (espece.palier == 3 ? "Plante rare (croisement)" : "Plante hybride (croisement)")));
	}

	static String barre(int v) {
		StringBuilder b = new StringBuilder();
		for (int i = 1; i <= Stats.MAX; i++)
			b.append(i <= v ? "|" : TextFormatting.DARK_GRAY + "|");
		return b.toString() + TextFormatting.GRAY + " " + v;
	}
}
