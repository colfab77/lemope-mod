
package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.SwordItem;
import net.minecraft.item.Item;
import net.minecraft.item.IItemTier;

import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class EpeesqueletiqueItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:epeesqueletique")
	public static final Item block = null;

	public EpeesqueletiqueItem(Lemopemodv2ModElements instance) {
		super(instance, 296);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new SwordItem(new IItemTier() {
			public int getMaxUses() {
				return 1200;
			}

			public float getEfficiency() {
				return 4f;
			}

			public float getAttackDamage() {
				return 4f;
			}

			public int getHarvestLevel() {
				return 1;
			}

			public int getEnchantability() {
				return 2;
			}

			public Ingredient getRepairMaterial() {
				return Ingredient.EMPTY;
			}
		}, 3, -2.4f, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
		}.setRegistryName("epeesqueletique"));
	}
}
