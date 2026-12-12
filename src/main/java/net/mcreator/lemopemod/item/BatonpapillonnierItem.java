package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.MajbiomeItemGroup;
import net.mcreator.lemopemod.itemgroup.EquipementItemGroup;
import net.mcreator.lemopemod.papillon.client.PapillonMenu;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Bâton du Papillonnier : gère tes papillons géants un par un, comme le Bâton du Dompteur gère le dragon.
 * Clic droit sur un papillon : son menu. Clic droit dans le vide : le menu du papillon que tu vises (sinon le plus proche).
 * Dans le menu, les flèches passent d'un papillon à l'autre.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class BatonpapillonnierItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:batonpapillonnier")
	public static final Item block = null;

	public BatonpapillonnierItem(Lemopemodv2ModElements instance) {
		super(instance, 1161);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new ItemCustom());
	}

	public static class ItemCustom extends Item {
		public ItemCustom() {
			super(new Item.Properties().group(EquipementItemGroup.tab).maxStackSize(1).rarity(Rarity.RARE));
			setRegistryName("batonpapillonnier");
		}

		@Override
		public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
			tooltip.add(new StringTextComponent(TextFormatting.DARK_AQUA + "Clic droit sur un papillon : son menu d'ordres."));
			tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Dans le vide : le papillon que tu vises, sinon le plus proche."));
			tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Les flèches du menu passent de l'un à l'autre."));
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity joueur, Hand main) {
			if (world.isRemote)
				DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> PapillonMenu.ouvrirPourLePlusProche());
			return ActionResult.resultSuccess(joueur.getHeldItem(main));
		}
	}
}
