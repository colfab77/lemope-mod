package net.mcreator.lemopemod.compagnon;

import net.minecraft.world.World;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.PierresMagiquesItemGroup;

import java.util.List;

/**
 * Noyau d'aptitude : butin des boss. Clic droit pres d'un de ses compagnons : il gagne un point d'aptitude
 * (a placer dans le menu du Ligavox : Vigueur, Force, Carapace, Vivacite).
 */
public class NoyauAptitude extends Item {
	private static NoyauAptitude instance;

	public NoyauAptitude() {
		super(new Item.Properties().group(PierresMagiquesItemGroup.tab).maxStackSize(16).rarity(Rarity.EPIC));
		instance = this;
	}

	public static Item objet() {
		return instance;
	}

	@Override
	public boolean hasEffect(ItemStack st) {
		return true;
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity p, Hand main) {
		ItemStack st = p.getHeldItem(main);
		if (w.isRemote)
			return ActionResult.resultSuccess(st);
		Compagnon proche = null;
		for (Compagnon c : Ligavox.mesCompagnons(p))
			if (p.getDistanceSq(c) < 16 * 16 && (proche == null || p.getDistanceSq(c) < p.getDistanceSq(proche)))
				proche = c;
		if (proche == null) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Aucun compagnon assez proche pour absorber le noyau."), true);
			return ActionResult.resultFail(st);
		}
		proche.gagnerPoint();
		if (!p.abilities.isCreativeMode)
			st.shrink(1);
		return ActionResult.resultSuccess(st);
	}

	@Override
	public void addInformation(ItemStack st, World w, List<ITextComponent> l, ITooltipFlag f) {
		l.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit près de ton compagnon :"));
		l.add(new StringTextComponent(TextFormatting.BLUE + "+1 point d'aptitude (menu du Ligavox)"));
	}
}
