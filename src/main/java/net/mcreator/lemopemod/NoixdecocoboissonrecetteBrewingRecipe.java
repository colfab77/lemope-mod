
package net.mcreator.lemopemod;

import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.common.brewing.IBrewingRecipe;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;

import net.minecraft.item.ItemStack;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.item.NoixdecocoouverteItem;
import net.mcreator.lemopemod.item.NoixdecocoboissonItem;

@Lemopemodv2ModElements.ModElement.Tag
public class NoixdecocoboissonrecetteBrewingRecipe extends Lemopemodv2ModElements.ModElement {
	public NoixdecocoboissonrecetteBrewingRecipe(Lemopemodv2ModElements instance) {
		super(instance, 480);
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		BrewingRecipeRegistry.addRecipe(new CustomBrewingRecipe());
	}

	public static class CustomBrewingRecipe implements IBrewingRecipe {
		@Override
		public boolean isInput(ItemStack input) {
			return input.getItem() == NoixdecocoouverteItem.block;
		}

		@Override
		public boolean isIngredient(ItemStack ingredient) {
			return ingredient.getItem() == Blocks.BAMBOO.asItem();
		}

		@Override
		public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
			if (isInput(input) && isIngredient(ingredient)) {
				return new ItemStack(NoixdecocoboissonItem.block);
			}
			return ItemStack.EMPTY;
		}
	}
}
