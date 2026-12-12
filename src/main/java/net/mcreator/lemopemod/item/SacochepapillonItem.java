package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.MajbiomeItemGroup;
import net.mcreator.lemopemod.itemgroup.EquipementItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/** Sacoches de papillon : clic droit sur ton papillon sellé pour les poser. Maj + clic droit à main vide : les ouvrir (27 cases). */
@Lemopemodv2ModElements.ModElement.Tag
public class SacochepapillonItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:sacochepapillon")
	public static final Item block = null;

	public SacochepapillonItem(Lemopemodv2ModElements instance) {
		super(instance, 1162);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new ItemCustom());
	}

	public static class ItemCustom extends Item {
		public ItemCustom() {
			super(new Item.Properties().group(EquipementItemGroup.tab).maxStackSize(1).rarity(Rarity.UNCOMMON));
			setRegistryName("sacochepapillon");
		}

		@Override
		public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
			tooltip.add(new StringTextComponent(TextFormatting.DARK_AQUA + "Clic droit sur ton papillon sellé : pose les sacoches."));
			tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Maj + clic droit à main vide : les ouvre (27 cases)."));
		}
	}
}
