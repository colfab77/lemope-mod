
package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.SwordItem;
import net.minecraft.item.Item;
import net.minecraft.item.IItemTier;

import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class Epeesquelettique4Item extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:epeesquelettique_4")
	public static final Item block = null;

	public Epeesquelettique4Item(Lemopemodv2ModElements instance) {
		super(instance, 299);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new SwordItem(new IItemTier() {
			public int getMaxUses() {
				return 2200;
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
				return 2;
			}

			public Ingredient getRepairMaterial() {
				return Ingredient.EMPTY;
			}
		}, 3, -2.4f, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
		}.setRegistryName("epeesquelettique_4"));
	}
}
