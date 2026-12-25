
package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.IItemTier;
import net.minecraft.item.HoeItem;

import net.mcreator.lemopemod.itemgroup.MajbiomeItemGroup;
import net.mcreator.lemopemod.itemgroup.EquipementItemGroup;
import net.mcreator.lemopemod.equilibre.Givrelithe;
import net.mcreator.lemopemod.chevalier.ObjetsChevaliers;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class GivrelithethinksHoeItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:givrelithethinks_hoe")
	public static final Item block = null;

	public GivrelithethinksHoeItem(Lemopemodv2ModElements instance) {
		super(instance, 181);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new HoeItem(new IItemTier() {
			public int getMaxUses() {
				return Givrelithe.SOLIDITE;
			}

			public float getEfficiency() {
				return 12f;
			}

			public float getAttackDamage() {
				return 0f;
			}

			public int getHarvestLevel() {
				return 6;
			}

			public int getEnchantability() {
				return 42;
			}

			public Ingredient getRepairMaterial() {
				return Ingredient.fromStacks(new ItemStack(GivrelitheitemItem.block));
			}
		}, 0, -3f, ObjetsChevaliers.enPieces(new Item.Properties().group(EquipementItemGroup.tab))) {
		}.setRegistryName("givrelithethinks_hoe"));
	}
}
