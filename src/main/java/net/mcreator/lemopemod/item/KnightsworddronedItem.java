
package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.SwordItem;
import net.minecraft.item.Item;
import net.minecraft.item.IItemTier;

import net.mcreator.lemopemod.itemgroup.EquipementItemGroup;
import net.mcreator.lemopemod.chevalier.ObjetsChevaliers;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class KnightsworddronedItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:knightsworddroned")
	public static final Item block = null;

	public KnightsworddronedItem(Lemopemodv2ModElements instance) {
		super(instance, 132);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new SwordItem(new IItemTier() {
			public int getMaxUses() {
				return 1800;
			}

			public float getEfficiency() {
				return 2f;
			}

			public float getAttackDamage() {
				return 3.5f;
			}

			public int getHarvestLevel() {
				return 0;
			}

			public int getEnchantability() {
				return 2;
			}

			public Ingredient getRepairMaterial() {
				return Ingredient.fromItems(net.minecraft.item.Items.IRON_INGOT);
			}
		}, 3, -2.5f, ObjetsChevaliers.enPieces(new Item.Properties().group(EquipementItemGroup.tab))) {
		}.setRegistryName("knightsworddroned"));
	}
}
