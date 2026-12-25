package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.IItemTier;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.List;

/**
 * La dague des tortues reveillee par ses sacrifices. Elle devient la Reine des Os quand la reine des squelettes tombe
 * (voir ProceduresacrificelancesquelettiqueProcedure).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class LameDesSacrifiesItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:lame_des_sacrifies")
	public static final Item block = null;

	public LameDesSacrifiesItem(Lemopemodv2ModElements instance) {
		super(instance, 9471);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new SwordItem(new IItemTier() {
			public int getMaxUses() {
				return 1700;
			}

			public float getEfficiency() {
				return 4f;
			}

			public float getAttackDamage() {
				return 8f;
			}

			public int getHarvestLevel() {
				return 1;
			}

			public int getEnchantability() {
				return 10;
			}

			public Ingredient getRepairMaterial() {
				return Ingredient.EMPTY;
			}
		}, 3, -2f, new Item.Properties().group(TributdestortuetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public void addInformation(ItemStack stack, World world, List<ITextComponent> lignes, ITooltipFlag flag) {
				super.addInformation(stack, world, lignes, flag);
				lignes.add(new StringTextComponent("Chaque victime te rend un peu de vie.").mergeStyle(TextFormatting.GRAY));
				lignes.add(new StringTextComponent("Elle réclame la mort d'une reine...").mergeStyle(TextFormatting.DARK_RED, TextFormatting.ITALIC));
			}
		}.setRegistryName("lame_des_sacrifies"));
	}
}
