
package net.mcreator.lemopemod.item;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.world.World;
import javax.annotation.Nullable;
import java.util.List;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

@Lemopemodv2ModElements.ModElement.Tag
public class LivresortdetransmutationnecromancienItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:livresortdetransmutationnecromancien")
	public static final Item block = null;

	public LivresortdetransmutationnecromancienItem(Lemopemodv2ModElements instance) {
		super(instance, 280);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new ItemCustom());
	}

	public static class ItemCustom extends Item {
		public ItemCustom() {
			super(new Item.Properties().group(SquelettetabsItemGroup.tab).maxStackSize(1).rarity(Rarity.COMMON));
			setRegistryName("livresortdetransmutationnecromancien");
		}

		@Override
		public int getItemEnchantability() {
			return 0;
		}

		@Override
		public float getDestroySpeed(ItemStack par1ItemStack, BlockState par2Block) {
			return 1F;
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World monde, List<ITextComponent> lignes, ITooltipFlag f) {
			super.addInformation(pile, monde, lignes, f);
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Lie-le au bâton, à l'autel nécromancien."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : une vague change les blocs et les bêtes (300 mana)."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Accroupi : change seulement le bloc visé (40 mana)."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "La liste est dans le guide des crafts (touche K)."));
		}
	}
}
