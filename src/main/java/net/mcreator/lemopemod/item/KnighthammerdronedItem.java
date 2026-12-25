
package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.IItemTier;

import net.mcreator.lemopemod.itemgroup.EquipementItemGroup;
import net.mcreator.lemopemod.chevalier.ObjetsChevaliers;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class KnighthammerdronedItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:knighthammerdroned")
	public static final Item block = null;

	public KnighthammerdronedItem(Lemopemodv2ModElements instance) {
		super(instance, 131);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new PickaxeItem(new IItemTier() {
			public int getMaxUses() {
				return 2200;
			}

			public float getEfficiency() {
				return 4f;
			}

			public float getAttackDamage() {
				return 5f;
			}

			public int getHarvestLevel() {
				return 1;
			}

			public int getEnchantability() {
				return 2;
			}

			public Ingredient getRepairMaterial() {
				return Ingredient.fromItems(net.minecraft.item.Items.IRON_INGOT);
			}
		}, 1, -3.2f, ObjetsChevaliers.enPieces(new Item.Properties().group(EquipementItemGroup.tab))) {
		}.setRegistryName("knighthammerdroned"));
	}
}
