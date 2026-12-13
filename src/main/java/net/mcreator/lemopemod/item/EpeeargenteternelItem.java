
package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.SwordItem;
import net.minecraft.item.Item;
import net.minecraft.item.IItemTier;

import net.mcreator.lemopemod.itemgroup.MajbiomeItemGroup;
import net.mcreator.lemopemod.itemgroup.EquipementItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class EpeeargenteternelItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:epeeargenteternel")
	public static final Item block = null;

	public EpeeargenteternelItem(Lemopemodv2ModElements instance) {
		super(instance, 199);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new SwordItem(new IItemTier() {
			public int getMaxUses() {
				return 2500;
			}

			public float getEfficiency() {
				return 4f;
			}

			public float getAttackDamage() {
				return 15.5f;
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
		}, 3, -2.7999999999999998f, new Item.Properties().group(EquipementItemGroup.tab)) {
		}.setRegistryName("epeeargenteternel"));
	}
}
