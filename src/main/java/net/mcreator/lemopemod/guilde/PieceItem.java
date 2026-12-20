package net.mcreator.lemopemod.guilde;

import net.minecraftforge.items.ItemHandlerHelper;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.itemgroup.GuildeItemGroup;

import java.util.List;

/**
 * Pieces de la guilde : cuivre, argent, or, mithril. 10 pieces = 1 piece du metal suivant.
 * Clic droit avec 10 pieces ou plus : les echange contre 1 piece superieure.
 * Accroupi + clic droit : casse 1 piece en 10 pieces du metal inferieur.
 */
public class PieceItem extends Item {
	public static final String[] IDS = {"piece_cuivre", "piece_argent", "piece_or", "piece_mithril"};
	public static final String[] NOMS = {"cuivre", "argent", "or", "mithril"};
	public final int metal;

	/** « de cuivre », « d'argent », « d'or », « de mithril ». */
	public static String de(int metal) {
		return metal == 1 || metal == 2 ? "d'" + NOMS[metal] : "de " + NOMS[metal];
	}

	public PieceItem(int metal) {
		super(new Item.Properties().group(GuildeItemGroup.tab).maxStackSize(64)
				.rarity(metal == 3 ? Rarity.EPIC : metal == 2 ? Rarity.UNCOMMON : Rarity.COMMON));
		this.metal = metal;
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity p, Hand main) {
		ItemStack s = p.getHeldItem(main);
		if (w.isRemote())
			return ActionResult.resultSuccess(s);
		if (p.isSneaking()) {
			if (metal == 0)
				return ActionResult.resultPass(s);
			s.shrink(1);
			ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(GuildeModule.pieces[metal - 1], 10));
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "1 pièce " + de(metal) + " → 10 pièces " + de(metal - 1)), true);
		} else {
			if (metal == 3 || s.getCount() < 10) {
				if (metal < 3)
					p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Il faut 10 pièces pour les échanger contre 1 pièce " + de(metal + 1)
							+ ". Accroupi : casser une pièce."), true);
				return ActionResult.resultPass(s);
			}
			s.shrink(10);
			ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(GuildeModule.pieces[metal + 1], 1));
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "10 pièces " + de(metal) + " → 1 pièce " + de(metal + 1)), true);
		}
		w.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), SoundEvents.BLOCK_NOTE_BLOCK_BELL, SoundCategory.PLAYERS, 0.8f, 1.4f + metal * 0.1f);
		return ActionResult.resultSuccess(s);
	}

	@Override
	public void addInformation(ItemStack s, World w, List<ITextComponent> l, ITooltipFlag f) {
		l.add(new StringTextComponent(TextFormatting.GRAY + "Monnaie de la Grande Guilde."));
		if (metal < 3)
			l.add(new StringTextComponent(TextFormatting.DARK_GRAY + "10 pièces = 1 pièce " + de(metal + 1) + " (clic droit)"));
		if (metal > 0)
			l.add(new StringTextComponent(TextFormatting.DARK_GRAY + "Accroupi + clic droit : 10 pièces " + de(metal - 1)));
	}
}
