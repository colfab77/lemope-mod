package net.mcreator.lemopemod.fennec;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ActionResultType;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.ClanFennecsItemGroup;

import javax.annotation.Nullable;

import java.util.List;

/** Le char a voile replie : clic droit au sol pour le monter. */
public class CharAVoileObjet extends Item {
	public CharAVoileObjet() {
		super(new Item.Properties().group(ClanFennecsItemGroup.tab).maxStackSize(1));
		setRegistryName("char_a_voile");
	}

	@Override
	public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
		tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit au sol pour le monter. Très rapide sur le sable, lent ailleurs."));
		tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Colorant rouge, bleu, jaune ou blanc : change la voile. Coffre : cargaison + 2e place."));
		tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Un coup (à pied) pour le replier."));
	}

	@Override
	public ActionResultType onItemUse(ItemUseContext ctx) {
		World w = ctx.getWorld();
		if (ctx.getPlayer() == null)
			return ActionResultType.PASS;
		if (!w.isRemote) {
			BlockPos p = ctx.getPos().offset(ctx.getFace());
			DesertBetes.CharAVoile.placer(w, p, ctx.getPlayer());
			if (!ctx.getPlayer().abilities.isCreativeMode)
				ctx.getItem().shrink(1);
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}
}
