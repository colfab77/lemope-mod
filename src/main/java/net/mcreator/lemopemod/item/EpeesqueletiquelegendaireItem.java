
package net.mcreator.lemopemod.item;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.client.util.ITooltipFlag;
import javax.annotation.Nullable;
import java.util.List;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.world.World;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.IItemTier;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.sort.forge.MarcheReine;
import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;


@Lemopemodv2ModElements.ModElement.Tag
public class EpeesqueletiquelegendaireItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:epeesqueletiquelegendaire")
	public static final Item block = null;

	public EpeesqueletiquelegendaireItem(Lemopemodv2ModElements instance) {
		super(instance, 302);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new SwordItem(new IItemTier() {
			public int getMaxUses() {
				return 3000;
			}

			public float getEfficiency() {
				return 4f;
			}

			public float getAttackDamage() {
				return 13.5f;
			}

			public int getHarvestLevel() {
				return 1;
			}

			public int getEnchantability() {
				return 10;
			}

			public Ingredient getRepairMaterial() {
				return Ingredient.EMPTY;
			}
		}, 3, -2.2f, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity entity, Hand hand) {
				ItemStack itemstack = entity.getHeldItem(hand);
				if (entity instanceof ServerPlayerEntity) {
					if (!MarcheReine.lancer((ServerPlayerEntity) entity))
						return ActionResult.resultFail(itemstack);
					entity.getCooldownTracker().setCooldown(itemstack.getItem(), 100);
					itemstack.damageItem(2, entity, e -> e.sendBreakAnimation(hand));
				}
				return ActionResult.resultSuccess(itemstack);
			}

			@Override
			@OnlyIn(Dist.CLIENT)
			public void addInformation(ItemStack pile, @Nullable World monde, List<ITextComponent> lignes, ITooltipFlag f) {
				super.addInformation(pile, monde, lignes, f);
				lignes.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : une vague de pics d'os court devant toi."));
				lignes.add(new StringTextComponent(TextFormatting.GRAY + "Chaque ennemi touché te rend un cœur."));
			}
		}.setRegistryName("epeesqueletiquelegendaire"));
	}
}
