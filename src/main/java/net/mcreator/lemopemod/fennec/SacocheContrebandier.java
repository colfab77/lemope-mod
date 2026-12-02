package net.mcreator.lemopemod.fennec;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.ClanFennecsItemGroup;

import javax.annotation.Nullable;

import java.util.List;

/** Sacoche du contrebandier : tant qu'elle est dans l'inventaire, les fennecs ne voient pas tes richesses (pas d'embuscade, pas de vol). */
public class SacocheContrebandier extends Item {
	public SacocheContrebandier() {
		super(new Item.Properties().group(ClanFennecsItemGroup.tab).maxStackSize(1));
		setRegistryName("sacoche_contrebandier");
	}

	@Override
	public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
		tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Garde-la dans ton inventaire : les fennecs ne flairent plus tes richesses."));
		tooltip.add(new StringTextComponent(TextFormatting.DARK_AQUA + "Pas d'embuscade, pas de vol. Mais attention si tu les attaques !"));
	}
}
