
package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.itemgroup.PierresMagiquesItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.stream.Stream;
import java.util.Map;
import java.util.HashMap;
import java.util.AbstractMap;

@Lemopemodv2ModElements.ModElement.Tag
public class PierredepassageItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:pierredepassage")
	public static final Item block = null;

	public PierredepassageItem(Lemopemodv2ModElements instance) {
		super(instance, 1060);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new ItemCustom());
	}

	public static class ItemCustom extends Item {
		public ItemCustom() {
			super(new Item.Properties().group(PierresMagiquesItemGroup.tab).maxStackSize(1).isImmuneToFire().rarity(Rarity.EPIC));
			setRegistryName("pierredepassage");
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
		public boolean hasEffect(ItemStack itemstack) {
			return true;
		}

		// Clic droit : la pierre s'active 15 s (ou se coupe). Tant qu'elle est en main et active,
		// les blocs devant le regard deviennent traversables : on fuit ou on traverse sans cliquer en boucle.
		@Override
		public net.minecraft.util.ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity player, net.minecraft.util.Hand hand) {
			ItemStack stack = player.getHeldItem(hand);
			if (!world.isRemote()) {
				long fin = stack.getOrCreateTag().getLong("passage_fin");
				if (fin > world.getGameTime()) {
					stack.getOrCreateTag().putLong("passage_fin", 0);
					player.getCooldownTracker().setCooldown(this, 60);
					player.sendStatusMessage(new net.minecraft.util.text.StringTextComponent("\u00a77Passage refermé."), true);
				} else {
					stack.getOrCreateTag().putLong("passage_fin", world.getGameTime() + 300);
					player.sendStatusMessage(new net.minecraft.util.text.StringTextComponent("\u00a7dPassage ouvert : regarde où tu veux aller (15 s)."), true);
				}
			}
			return net.minecraft.util.ActionResult.resultSuccess(stack);
		}

		@Override
		public void inventoryTick(ItemStack stack, World world, net.minecraft.entity.Entity entity, int slot, boolean selected) {
			super.inventoryTick(stack, world, entity, slot, selected);
			if (world.isRemote() || !(entity instanceof PlayerEntity) || !stack.hasTag())
				return;
			long fin = stack.getTag().getLong("passage_fin");
			if (fin == 0)
				return;
			PlayerEntity p = (PlayerEntity) entity;
			if (world.getGameTime() >= fin) {
				stack.getTag().putLong("passage_fin", 0);
				p.getCooldownTracker().setCooldown(this, 100);
				p.sendStatusMessage(new net.minecraft.util.text.StringTextComponent("\u00a77La pierre de passage s'éteint."), true);
				return;
			}
			if (selected || p.getHeldItemOffhand() == stack)
				net.mcreator.lemopemod.outils.PierrePassage.creuser(p, (int) world.getGameTime());
		}
		}
	}
}
