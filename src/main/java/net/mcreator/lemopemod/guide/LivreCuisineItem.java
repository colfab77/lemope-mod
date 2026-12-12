package net.mcreator.lemopemod.guide;

import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.agriculture.Agriculture;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.List;

/**
 * Le livre de cuisine : un deuxieme livre, comme le Guide de Lemope, mais tout sur la cuisine
 * (ingredients, machines, plats, fromages, boissons, conservation).
 * Ses pages sont dans assets/lemopemodv2/guide/livre_cuisine.json et guide/cuisine_livre/*.json.
 * Craft : livre + pain + bol (data/lemopemodv2/recipes/livre_cuisine.json).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class LivreCuisineItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:livre_cuisine")
	public static final Item block = null;

	public LivreCuisineItem(Lemopemodv2ModElements instance) {
		super(instance, 9625);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new ItemCustom());
	}

	public static class ItemCustom extends Item {
		public ItemCustom() {
			super(new Item.Properties().group(Agriculture.tab).maxStackSize(1).rarity(Rarity.UNCOMMON));
			setRegistryName("livre_cuisine");
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity entity, Hand hand) {
			ItemStack stack = entity.getHeldItem(hand);
			if (world.isRemote) {
				DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GuideScreen.ouvrir("livre_cuisine", "Livre de cuisine"));
			}
			return new ActionResult<>(ActionResultType.SUCCESS, stack);
		}

		@Override
		public void addInformation(ItemStack stack, World world, List<ITextComponent> list, ITooltipFlag flag) {
			super.addInformation(stack, world, list, flag);
			list.add(new TranslationTextComponent("item.lemopemodv2.livre_cuisine.aide"));
		}
	}
}
