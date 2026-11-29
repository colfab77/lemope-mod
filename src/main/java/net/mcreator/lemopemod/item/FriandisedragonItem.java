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

import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/** Friandises pour faire grandir ton dragon plus vite (clic droit dessus). */
@Lemopemodv2ModElements.ModElement.Tag
public class FriandisedragonItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:friandise_os")
	public static final Item biscuit = null;
	@ObjectHolder("lemopemodv2:friandise_ame")
	public static final Item bonbon = null;
	@ObjectHolder("lemopemodv2:friandise_royale")
	public static final Item festin = null;

	public FriandisedragonItem(Lemopemodv2ModElements instance) {
		super(instance, 1145);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new Friandise("friandise_os", 6000, Rarity.COMMON));
		elements.items.add(() -> new Friandise("friandise_ame", 24000, Rarity.UNCOMMON));
		elements.items.add(() -> new Friandise("friandise_royale", 72000, Rarity.RARE));
	}

	/** Croissance donnee (en ticks d'age), 0 si ce n'est pas une friandise. */
	public static int croissance(ItemStack stack) {
		return stack.getItem() instanceof Friandise ? ((Friandise) stack.getItem()).gain : 0;
	}

	public static class Friandise extends Item {
		final int gain;

		Friandise(String nom, int gain, Rarity rarete) {
			super(new Item.Properties().group(SquelettetabsItemGroup.tab).maxStackSize(64).rarity(rarete));
			this.gain = gain;
			setRegistryName(nom);
		}

		@Override
		public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
			int minutes = this.gain / 1200;
			tooltip.add(new StringTextComponent(TextFormatting.DARK_AQUA + "Donne-la à ton dragon : " + minutes + " min de croissance."));
		}
	}
}
